package com.nuvio.app.features.collection

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal actual fun rememberCollectionJsonFilePicker(
    onLoaded: (content: String) -> Unit,
    onError: (String) -> Unit,
): CollectionJsonFilePicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri) ?: error("Could not read the file.")
                    input.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
                }
            }.onSuccess(onLoaded).onFailure { error -> onError(error.message ?: "Could not read the file.") }
        }
    }
    return remember(launcher) {
        CollectionJsonFilePicker {
            // Some file managers report .json as text or octet-stream.
            launcher.launch(arrayOf("application/json", "text/plain", "text/json", "application/octet-stream"))
        }
    }
}
