package com.nuvio.app.features.collection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerMode
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
internal actual fun rememberCollectionJsonFilePicker(
    onLoaded: (content: String) -> Unit,
    onError: (String) -> Unit,
): CollectionJsonFilePicker {
    val delegateHolder = remember { mutableStateOf<CollectionJsonPickerDelegate?>(null) }
    return CollectionJsonFilePicker {
        val presenter = topViewController() ?: run {
            onError("Unable to present file picker.")
            return@CollectionJsonFilePicker
        }
        val picker = UIDocumentPickerViewController(
            documentTypes = listOf("public.json", "public.text", "public.data"),
            inMode = UIDocumentPickerMode.UIDocumentPickerModeImport,
        )
        val delegate = CollectionJsonPickerDelegate(
            onPicked = { url ->
                val access = url.startAccessingSecurityScopedResource()
                try {
                    val text = NSString.stringWithContentsOfURL(url, NSUTF8StringEncoding, null)
                    if (text == null) onError("Could not read the file.") else onLoaded(text.removePrefix("\uFEFF"))
                } finally {
                    if (access) url.stopAccessingSecurityScopedResource()
                    delegateHolder.value = null
                }
            },
            onDismissed = { delegateHolder.value = null },
        )
        delegateHolder.value = delegate
        picker.delegate = delegate
        presenter.presentViewController(picker, animated = true, completion = null)
    }
}

private class CollectionJsonPickerDelegate(
    private val onPicked: (NSURL) -> Unit,
    private val onDismissed: () -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        (didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.let(onPicked) ?: onDismissed()
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = onDismissed()
}

private fun topViewController(): UIViewController? {
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) controller = controller.presentedViewController
    return controller
}
