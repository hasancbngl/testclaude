package com.hasancbngl.markdownapp.feature.notes.presentation.importnote

import androidx.compose.runtime.Composable

/** A file the user picked in the system file picker. */
sealed interface PickedFile {
    val name: String

    /** The file was read completely. */
    class Content(override val name: String, val bytes: ByteArray) : PickedFile

    /** The file was picked but its contents could not be read. */
    data class Unreadable(override val name: String) : PickedFile
}

/** Opens the system picker for a single Markdown/text file. */
fun interface MarkdownFilePicker {
    fun launch()
}

/**
 * Remembers a picker that offers Markdown and plain-text files and reports the picked
 * file to [onPicked] on the main thread. Cancelling the picker reports nothing.
 *
 * Android: Storage Access Framework (`OpenDocument`, `text/…`).
 * iOS: `UIDocumentPickerViewController` (plain text and `.md`).
 */
@Composable
expect fun rememberMarkdownFilePicker(onPicked: (PickedFile) -> Unit): MarkdownFilePicker
