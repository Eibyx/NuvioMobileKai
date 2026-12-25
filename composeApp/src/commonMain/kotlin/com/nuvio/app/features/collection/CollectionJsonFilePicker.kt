package com.nuvio.app.features.collection

import androidx.compose.runtime.Composable

/** Opens the system file picker for a collections .json file; [launch] does nothing when unsupported. */
internal class CollectionJsonFilePicker internal constructor(
    private val launchPicker: () -> Unit,
) {
    fun launch() = launchPicker()
}

@Composable
internal expect fun rememberCollectionJsonFilePicker(
    onLoaded: (content: String) -> Unit,
    onError: (String) -> Unit,
): CollectionJsonFilePicker
