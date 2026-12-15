package com.hasancbngl.markdownapp.feature.editor.presentation.export

import androidx.compose.runtime.Composable

/** How an export ended. Cancelling the system sheet is not an error. */
enum class ExportResult { Exported, Cancelled, Failed }

/** Hands one `.md` file to the system so the user can save or send it. */
fun interface MarkdownFileExporter {
    fun export(fileName: String, bytes: ByteArray)
}

/**
 * Remembers an exporter that reports how each export ended to [onResult] on the main thread.
 *
 * Android: Storage Access Framework (`CreateDocument`, `text/markdown`) with [fileName] suggested.
 * iOS: the file is written to a temporary folder and offered in `UIActivityViewController`
 * (Save to Files, AirDrop, …); the temporary copy is removed afterwards.
 */
@Composable
expect fun rememberMarkdownFileExporter(onResult: (ExportResult) -> Unit): MarkdownFileExporter
