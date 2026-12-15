@file:OptIn(ExperimentalForeignApi::class)

package com.hasancbngl.markdownapp.feature.editor.presentation.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberMarkdownFileExporter(onResult: (ExportResult) -> Unit): MarkdownFileExporter {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    return remember(viewController) {
        MarkdownFileExporter { fileName, bytes ->
            viewController.presentExport(fileName, bytes) { result -> currentOnResult(result) }
        }
    }
}

private fun UIViewController.presentExport(fileName: String, bytes: ByteArray, onResult: (ExportResult) -> Unit) {
    val folder = NSURL.fileURLWithPath(NSTemporaryDirectory()).URLByAppendingPathComponent(NSUUID().UUIDString)
    val file = folder?.URLByAppendingPathComponent(fileName)
    if (folder == null || file == null || !writeFile(folder, file, bytes)) {
        folder?.let { NSFileManager.defaultManager.removeItemAtURL(it, null) }
        onResult(ExportResult.Failed)
        return
    }

    val sheet = UIActivityViewController(activityItems = listOf(file), applicationActivities = null)
    sheet.popoverPresentationController?.sourceView = view
    sheet.completionWithItemsHandler = { _, completed, _, error ->
        NSFileManager.defaultManager.removeItemAtURL(folder, null)
        onResult(
            when {
                error != null -> ExportResult.Failed
                completed -> ExportResult.Exported
                else -> ExportResult.Cancelled
            },
        )
    }
    presentViewController(sheet, animated = true, completion = null)
}

private fun writeFile(folder: NSURL, file: NSURL, bytes: ByteArray): Boolean {
    val created = NSFileManager.defaultManager.createDirectoryAtURL(
        folder,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return created && bytes.toNSData().writeToURL(file, atomically = true)
}

@OptIn(BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData {
    if (isEmpty()) return NSData()
    return usePinned { pinned -> NSData.create(bytes = pinned.addressOf(0), length = size.toULong()) }
}
