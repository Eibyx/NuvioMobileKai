@file:OptIn(UnstableApi::class)

package com.nuvio.app.features.player

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.SharedMemory
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import java.io.File
import java.io.IOException
import java.io.InterruptedIOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

private const val MB = 1024L * 1024L
private const val READ_AHEAD_BLOCK_BYTES = 16 shl 20

internal fun isProgressivePlaybackSource(
    url: String,
    responseHeaders: Map<String, String>,
    streamType: String?,
): Boolean = Util.inferContentTypeForUriAndMimeType(
    Uri.parse(url),
    playbackMediaItemFromUrl(url, responseHeaders, streamType).localConfiguration?.mimeType,
) == C.CONTENT_TYPE_OTHER

/**
 * The libmpv buffer (Playback > Buffer and cache) also sizes ExoPlayer's, unless ExoPlayer's own
 * custom buffers are on: those were set for ExoPlayer on purpose and win.
 */
internal val PlayerSettingsUiState.exoUsesLibmpvBuffer: Boolean
    get() = libmpvCustomBufferEnabled && libmpvBufferAppliesToExo && !customPlaybackBuffersEnabled

internal fun PlayerSettingsUiState.buildPlaybackLoadControl(localFileSource: Boolean = false): DefaultLoadControl {
    val heapLimitBytes = PlaybackMemoryInfo.javaHeapBufferLimitMb() * MB
    val builder = DefaultLoadControl.Builder()
    when {
        // Downloaded files are read from disk, so a long buffer only wastes memory: keep it small
        // and let the byte cap win over the time thresholds (upstream offline playback fix).
        localFileSource && !customPlaybackBuffersEnabled -> builder
            .setBackBuffer(0, false)
            .setBufferDurationsMs(
                LOCAL_FILE_MIN_BUFFER_MS,
                LOCAL_FILE_MAX_BUFFER_MS,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
            )
            .setTargetBufferBytes(minOf(LOCAL_FILE_TARGET_BUFFER_MB * MB, heapLimitBytes).toInt())
            .setPrioritizeTimeOverSizeThresholds(false)
        customPlaybackBuffersEnabled -> {
            val startMs = playbackStartBufferSeconds * 1000
            val rebufferMs = playbackRebufferSeconds * 1000
            val minMs = maxOf(playbackMinBufferSeconds * 1000, startMs, rebufferMs)
            val maxMs = maxOf(playbackMaxBufferSeconds * 1000, minMs)
            builder
                .setBackBuffer(playbackBackBufferSeconds * 1000, true)
                .setBufferDurationsMs(minMs, maxMs, startMs, rebufferMs)
                .setTargetBufferBytes(minOf(playbackTargetBufferMb * MB, heapLimitBytes).toInt())
        }
        // The libmpv buffer's time ahead is what ExoPlayer keeps loaded; the bytes ahead are read
        // by the read-ahead below (RAM or storage), so the heap only holds what is about to play.
        // The time behind follows the libmpv sizes: the same share of the time ahead as MB behind to MB ahead.
        exoUsesLibmpvBuffer -> {
            val aheadMs = libmpvForwardBufferSeconds.coerceIn(LibmpvBufferLimits.forwardSecondsRange) * 1000
            val forwardMb = libmpvForwardBufferMaxMb.coerceAtLeast(1)
            val backMs = (aheadMs.toLong() * libmpvBackBufferMb.coerceAtLeast(0) / forwardMb)
                .coerceIn(0L, aheadMs.toLong()).toInt()
            builder
                .setBackBuffer(backMs, true)
                .setBufferDurationsMs(
                    aheadMs,
                    aheadMs,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
                )
                .setTargetBufferBytes(heapLimitBytes.toInt())
                .setPrioritizeTimeOverSizeThresholds(false)
        }
        exoNativeMemoryEnabled -> builder
            .setBackBuffer(10_000, true)
            .setBufferDurationsMs(
                120_000,
                600_000,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            )
            .setTargetBufferBytes(heapLimitBytes.toInt())
        else -> builder
            .setBackBuffer(10_000, true)
            .setBufferDurationsMs(
                DefaultLoadControl.DEFAULT_MIN_BUFFER_MS,
                50_000,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            )
    }
    return builder.build()
}

/** Bytes read ahead of ExoPlayer, and whether they live on storage instead of RAM. */
private data class ReadAhead(val bytes: Long, val onDisk: Boolean)

private fun PlayerSettingsUiState.readAhead(directory: File): ReadAhead {
    if (exoUsesLibmpvBuffer) {
        val forwardMb = libmpvForwardBufferMaxMb.toLong()
        if (libmpvBufferOnDisk) {
            val budgetMb = directory.usableSpace / MB - LibmpvBufferLimits.DISK_SPARE_MB
            if (budgetMb >= LibmpvBufferLimits.MIN_FORWARD_MB) {
                return ReadAhead(minOf(forwardMb, budgetMb) * MB, onDisk = true)
            }
        }
        return ReadAhead(minOf(forwardMb, PlaybackMemoryInfo.safeBufferLimitMb().toLong()) * MB, onDisk = false)
    }
    return ReadAhead(nativeReadAheadBytes(), onDisk = false)
}

private fun PlayerSettingsUiState.nativeReadAheadBytes(): Long = when {
    !exoNativeMemoryEnabled -> 0L
    customPlaybackBuffersEnabled ->
        playbackTargetBufferMb.coerceAtMost(PlaybackMemoryInfo.safeBufferLimitMb()) * MB
    else -> PlaybackMemoryInfo.safeBufferLimitMb() / 2 * MB
}

internal fun DataSource.Factory.withPlaybackBuffering(
    context: Context,
    settings: PlayerSettingsUiState,
    bufferedUrls: Set<String>,
): DataSource.Factory {
    if (
        bufferedUrls.isEmpty() ||
        (!settings.vodDiskCacheEnabled && !settings.exoNativeMemoryEnabled && !settings.exoUsesLibmpvBuffer)
    ) {
        return this
    }
    val plainFactory = this
    val cacheDirectory = context.cacheDir
    var bufferedFactory: DataSource.Factory = plainFactory
    if (settings.vodDiskCacheEnabled) {
        bufferedFactory = CacheDataSource.Factory()
            .setCache(PlaybackDiskCache.get(context, settings))
            .setUpstreamDataSourceFactory(plainFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
    val readAhead = settings.readAhead(cacheDirectory)
    if (readAhead.bytes > 0L) {
        val upstreamFactory = bufferedFactory
        val directory = if (readAhead.onDisk) {
            // Its own folder in the app cache; leftovers of an earlier session are cleared here.
            File(cacheDirectory, EXO_READ_AHEAD_DIR).apply {
                mkdirs()
                listFiles()?.forEach { it.delete() }
            }
        } else {
            cacheDirectory
        }
        com.nuvio.app.core.logging.InAppLogger.info(
            "Player/Buffer",
            "exo read-ahead ${readAhead.bytes / MB}MB ${if (readAhead.onDisk) "disk" else "ram"}" +
                if (settings.exoUsesLibmpvBuffer) " (libmpv buffer)" else "",
        )
        bufferedFactory = DataSource.Factory {
            NativeReadAheadDataSource(upstreamFactory.createDataSource(), readAhead.bytes, directory, readAhead.onDisk)
        }
    }
    val finalBufferedFactory = bufferedFactory
    return DataSource.Factory {
        SelectiveBufferedDataSource(
            plain = plainFactory.createDataSource(),
            buffered = finalBufferedFactory.createDataSource(),
            bufferedUrls = bufferedUrls,
        )
    }
}

private object PlaybackDiskCache {
    private var cache: SimpleCache? = null

    @Synchronized
    fun get(context: Context, settings: PlayerSettingsUiState): SimpleCache =
        cache ?: run {
            val directory = File(context.cacheDir, "vod_playback_cache").apply { mkdirs() }
            val maxBytes = if (settings.vodDiskCacheAutoSize) {
                (directory.usableSpace / 5L).coerceIn(256L * MB, 10_240L * MB)
            } else {
                settings.vodDiskCacheSizeMb * MB
            }
            SimpleCache(
                directory,
                LeastRecentlyUsedCacheEvictor(maxBytes),
                StandaloneDatabaseProvider(context.applicationContext),
            )
        }.also { cache = it }
}

private class SelectiveBufferedDataSource(
    private val plain: DataSource,
    private val buffered: DataSource,
    private val bufferedUrls: Set<String>,
) : DataSource {
    private var active: DataSource = plain

    override fun addTransferListener(transferListener: TransferListener) {
        plain.addTransferListener(transferListener)
        buffered.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        active = if (dataSpec.uri.toString() in bufferedUrls) buffered else plain
        return active.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        active.read(buffer, offset, length)

    override fun getUri(): Uri? = active.uri

    override fun getResponseHeaders(): Map<String, List<String>> = active.responseHeaders

    override fun close() {
        active.close()
    }
}

private class NativeBlock(val buffer: ByteBuffer, private val onFree: () -> Unit) {
    fun free() = onFree()
}

private const val EXO_READ_AHEAD_DIR = "exo_read_ahead"

private fun allocateNativeBlock(directory: File, onDisk: Boolean = false): NativeBlock {
    if (!onDisk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        val memory = SharedMemory.create("nuvio_read_ahead", READ_AHEAD_BLOCK_BYTES)
        val mapped = memory.mapReadWrite()
        return NativeBlock(mapped) {
            SharedMemory.unmap(mapped)
            memory.close()
        }
    }
    val file = File.createTempFile("read_ahead", ".bin", directory)
    val randomAccessFile = RandomAccessFile(file, "rw")
    val mapped = randomAccessFile.channel.map(FileChannel.MapMode.READ_WRITE, 0, READ_AHEAD_BLOCK_BYTES.toLong())
    file.delete()
    return NativeBlock(mapped) { runCatching { randomAccessFile.close() } }
}

private class NativeReadAheadDataSource(
    private val upstream: DataSource,
    private val capacityBytes: Long,
    private val directory: File,
    /** Blocks as files in [directory] (the storage) rather than shared memory (RAM). */
    private val onDisk: Boolean = false,
) : DataSource {
    private class Chunk(val block: NativeBlock) {
        var written = 0
        var consumed = 0
    }

    private class Session {
        val lock = Object()
        val chunks = ArrayDeque<Chunk>()
        val freeBlocks = ArrayDeque<NativeBlock>()
        @Volatile
        var queuedBytes = 0L
        /** Size of the whole file, when the server gave it (open position + length). */
        var fileBytes = C.LENGTH_UNSET.toLong()
        /** Where in the file the reader is: open position plus what it read. */
        var readerPosition = 0L
        var ended = false
        var failure: IOException? = null
        var readerDone = false
        var released = false

        @Volatile
        var closed = false

        fun releaseIfIdle() {
            if (!closed || !readerDone || released) return
            released = true
            chunks.forEach { it.block.free() }
            chunks.clear()
            freeBlocks.forEach { it.free() }
            freeBlocks.clear()
            queuedBytes = 0L
        }
    }

    private var session: Session? = null
    private var reader: Thread? = null
    private var openedUri: Uri? = null
    private var openedHeaders: Map<String, List<String>> = emptyMap()

    override fun addTransferListener(transferListener: TransferListener) {
        upstream.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        session?.let { previous ->
            PlaybackReadAheadStatus.clearIf(previous)
            synchronized(previous.lock) {
                previous.closed = true
                previous.lock.notifyAll()
                previous.releaseIfIdle()
            }
        }
        reader?.let { previousReader ->
            if (previousReader.isAlive) previousReader.join(READER_SHUTDOWN_TIMEOUT_MS)
            if (previousReader.isAlive) {
                throw IOException("Previous read-ahead reader is still shutting down")
            }
        }
        reader = null
        session = null
        val length = upstream.open(dataSpec)
        openedUri = upstream.uri
        openedHeaders = upstream.responseHeaders
        val current = Session()
        if (length != C.LENGTH_UNSET.toLong()) current.fileBytes = dataSpec.position + length
        current.readerPosition = dataSpec.position
        session = current
        PlaybackReadAheadStatus.active = PlaybackReadAheadStatus.Entry(current, current::queuedBytes, current.fileBytes)
        reader = Thread({ fill(current) }, "nuvio-native-read-ahead").apply {
            isDaemon = true
            start()
        }
        return length
    }

    private fun obtainBlock(current: Session): NativeBlock {
        synchronized(current.lock) { current.freeBlocks.removeLastOrNull() }?.let { return it }
        return try {
            allocateNativeBlock(directory, onDisk)
        } catch (error: Throwable) {
            throw IOException(error)
        }
    }

    private fun fill(current: Session) {
        val scratch = ByteArray(32 * 1024)
        var tail: Chunk? = null
        try {
            while (!current.closed) {
                synchronized(current.lock) {
                    while (!current.closed && current.queuedBytes >= capacityBytes) current.lock.wait()
                }
                if (current.closed) break
                val read = upstream.read(scratch, 0, scratch.size)
                if (read == C.RESULT_END_OF_INPUT) {
                    if (endedEarly(current.readerPosition, current.fileBytes)) {
                        // The server closed the connection before the end of the file: an error, so
                        // ExoPlayer opens it again from here instead of taking it as the end.
                        throw IOException(
                            "Connection ended at ${current.readerPosition} of ${current.fileBytes} bytes",
                        )
                    }
                    synchronized(current.lock) {
                        current.ended = true
                        current.lock.notifyAll()
                    }
                    break
                }
                var offset = 0
                while (offset < read) {
                    var chunk = tail
                    if (chunk == null || chunk.written == READ_AHEAD_BLOCK_BYTES) {
                        val block = obtainBlock(current)
                        val newChunk = Chunk(block)
                        val accepted = synchronized(current.lock) {
                            if (current.closed) {
                                false
                            } else {
                                current.chunks.addLast(newChunk)
                                true
                            }
                        }
                        if (!accepted) {
                            block.free()
                            return
                        }
                        chunk = newChunk
                        tail = newChunk
                    }
                    val target: Chunk = chunk
                    val count = minOf(read - offset, READ_AHEAD_BLOCK_BYTES - target.written)
                    target.block.buffer.duplicate().apply { position(target.written) }.put(scratch, offset, count)
                    synchronized(current.lock) {
                        target.written += count
                        current.queuedBytes += count
                        current.lock.notifyAll()
                    }
                    offset += count
                }
                current.readerPosition += read
            }
        } catch (_: InterruptedException) {
        } catch (error: Throwable) {
            synchronized(current.lock) {
                if (!current.closed) current.failure = error as? IOException ?: IOException(error)
                current.lock.notifyAll()
            }
        } finally {
            synchronized(current.lock) {
                current.readerDone = true
                current.lock.notifyAll()
                current.releaseIfIdle()
            }
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        val current = session ?: return C.RESULT_END_OF_INPUT
        return synchronized(current.lock) {
            var result = Int.MIN_VALUE
            while (result == Int.MIN_VALUE) {
                if (current.closed) throw IOException("Read-ahead source is closed")
                val head = current.chunks.firstOrNull()
                if (head != null && head.consumed < head.written) {
                    val count = minOf(length, head.written - head.consumed)
                    head.block.buffer.duplicate().apply { position(head.consumed) }.get(buffer, offset, count)
                    head.consumed += count
                    current.queuedBytes -= count
                    if (head.consumed == READ_AHEAD_BLOCK_BYTES) {
                        current.chunks.removeFirst()
                        current.freeBlocks.addLast(head.block)
                    }
                    current.lock.notifyAll()
                    result = count
                    continue
                }
                current.failure?.let { throw it }
                if (current.ended || current.readerDone) {
                    result = C.RESULT_END_OF_INPUT
                    continue
                }
                try {
                    current.lock.wait()
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw InterruptedIOException()
                }
            }
            result
        }
    }

    override fun getUri(): Uri? = openedUri

    override fun getResponseHeaders(): Map<String, List<String>> = openedHeaders

    override fun close() {
        session?.let { current ->
            PlaybackReadAheadStatus.clearIf(current)
            synchronized(current.lock) {
                current.closed = true
                current.lock.notifyAll()
                current.releaseIfIdle()
            }
        }
        runCatching { upstream.close() }
        reader?.let { if (it.isAlive) it.join(READER_CLOSE_WAIT_MS) }
    }

    private companion object {
        const val READER_SHUTDOWN_TIMEOUT_MS = 5_000L
        const val READER_CLOSE_WAIT_MS = 500L
    }
}

/** True when a source with a known size stopped before its end. */
internal fun endedEarly(readerPosition: Long, fileBytes: Long): Boolean =
    fileBytes != C.LENGTH_UNSET.toLong() && readerPosition < fileBytes

private const val LOCAL_FILE_MIN_BUFFER_MS = 5_000
private const val LOCAL_FILE_MAX_BUFFER_MS = 15_000
private const val LOCAL_FILE_TARGET_BUFFER_MB = 48

/**
 * What the read-ahead holds beyond ExoPlayer's own buffer, for the buffer bar: ExoPlayer only
 * reports what it keeps in its heap, so with a big read-ahead the bar seemed to freeze.
 */
internal object PlaybackReadAheadStatus {
    class Entry(val owner: Any, val queuedBytes: () -> Long, val fileBytes: Long)

    @Volatile
    var active: Entry? = null

    fun clearIf(owner: Any) {
        if (active?.owner === owner) active = null
    }

    /** [bufferedPositionMs] plus the read-ahead bytes, as time at the file's average bitrate. */
    fun bufferedPositionMs(bufferedPositionMs: Long, durationMs: Long): Long {
        val entry = active ?: return bufferedPositionMs
        if (durationMs <= 0L || entry.fileBytes <= 0L) return bufferedPositionMs
        val queued = entry.queuedBytes().coerceAtLeast(0L)
        if (queued == 0L) return bufferedPositionMs
        val extraMs = (queued.toDouble() * durationMs / entry.fileBytes).toLong()
        return (bufferedPositionMs + extraMs).coerceAtMost(durationMs)
    }
}
