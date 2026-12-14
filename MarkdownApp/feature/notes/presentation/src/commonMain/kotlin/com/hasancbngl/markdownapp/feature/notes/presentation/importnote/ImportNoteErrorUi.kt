package com.hasancbngl.markdownapp.feature.notes.presentation.importnote

import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNoteError
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_generic
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_not_markdown

/** Snackbar text for a failed import of [fileName]. */
fun ImportNoteError.toUiText(fileName: String): UiText = when (this) {
    ImportNoteError.NOT_MARKDOWN -> UiText.Resource(Res.string.import_error_not_markdown, arrayOf(fileName))
    ImportNoteError.UNREADABLE,
    ImportNoteError.SAVE_FAILED -> UiText.Resource(Res.string.import_error_generic, arrayOf(fileName))
}
