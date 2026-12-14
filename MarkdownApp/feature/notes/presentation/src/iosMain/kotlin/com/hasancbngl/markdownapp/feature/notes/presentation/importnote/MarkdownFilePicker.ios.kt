package com.hasancbngl.markdownapp.feature.notes.presentation.importnote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypePlainText
import platform.darwin.NSObject
import platform.posix.memcpy

@Composable
actual fun rememberMarkdownFilePicker(onPicked: (PickedFile) -> Unit): MarkdownFilePicker {
    val viewController = LocalUIViewController.current
    val scope = rememberCoroutineScope()
    val currentOnPicked by rememberUpdatedState(onPicked)

    // UIDocumentPickerViewController holds its delegate weakly, so the composition keeps it alive.
    val delegate = remember(scope) {
        DocumentPickerDelegate(scope) { picked -> currentOnPicked(picked) }
    }
    return remember(viewController, delegate) {
        MarkdownFilePicker { viewController.presentMarkdownPicker(delegate) }
    }
}

private fun UIViewController.presentMarkdownPicker(delegate: DocumentPickerDelegate) {
    val contentTypes = listOfNotNull(UTTypePlainText, UTType.typeWithFilenameExtension("md"))
    val picker = UIDocumentPickerViewController(forOpeningContentTypes = contentTypes, asCopy = true)
    picker.allowsMultipleSelection = false
    picker.delegate = delegate
    presentViewController(picker, animated = true, completion = null)
}

private class DocumentPickerDelegate(
    private val scope: CoroutineScope,
    private val onPicked: (PickedFile) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL ?: return
        scope.launch {
            val picked = withContext(Dispatchers.IO) { url.readPickedFile() }
            onPicked(picked)
        }
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = Unit
}

private fun NSURL.readPickedFile(): PickedFile {
    val name = lastPathComponent.orEmpty()
    // asCopy = true hands us a copy inside the app sandbox; the scoped-access call is harmless
    // there and keeps reading working if a provider still returns a security-scoped URL.
    val accessing = startAccessingSecurityScopedResource()
    try {
        val data = NSData.dataWithContentsOfURL(this) ?: return PickedFile.Unreadable(name)
        return PickedFile.Content(name, data.toByteArray())
    } finally {
        if (accessing) stopAccessingSecurityScopedResource()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val bytes = ByteArray(size)
    if (size > 0) {
        bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), this.bytes, length) }
    }
    return bytes
}
