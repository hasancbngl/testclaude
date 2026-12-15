package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.runtime.Stable
import com.hasancbngl.markdownapp.core.markdown.MarkdownDocument
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction
import com.hasancbngl.markdownapp.feature.editor.presentation.export.ExportResult

enum class NoteMode { Edit, Preview }

/** The title and text themselves live in the ViewModel's `title` and `body` TextFieldStates. */
@Stable
data class NoteState(
    val mode: NoteMode = NoteMode.Preview,
    val isLoaded: Boolean = false,
    val isPinned: Boolean = false,
    val edited: RelativeTime? = null,
    /** The parsed text for Preview. */
    val document: MarkdownDocument = MarkdownDocument(emptyList()),
    val activeFormats: Set<FormatAction> = emptySet(),
    val isTitleFocused: Boolean = false,
    val isMenuOpen: Boolean = false,
    /** Increases each time the text field should take focus (new note, switching to Edit). */
    val bodyFocusRequest: Int = 0,
    /** The title of the note whose export failed, while that snackbar shows. */
    val exportFailedTitle: String? = null,
    val isDeleteDialogOpen: Boolean = false,
)

sealed interface NoteAction {
    data class OnModeChange(val mode: NoteMode) : NoteAction
    data class OnFormatClick(val action: FormatAction) : NoteAction
    data class OnChecklistToggle(val checkboxOffset: Int) : NoteAction
    data class OnTitleFocusChange(val isFocused: Boolean) : NoteAction
    data object OnMoreClick : NoteAction
    data object OnMenuDismiss : NoteAction
    data object OnPinClick : NoteAction
    data object OnExportClick : NoteAction
    data class OnExportResult(val result: ExportResult) : NoteAction
    data object OnSnackbarDismiss : NoteAction
    data object OnDeleteClick : NoteAction
    data object OnDeleteDismiss : NoteAction
    data object OnDeleteConfirm : NoteAction
}

sealed interface NoteEvent {
    /** The note doesn't exist (any more), or the user deleted it; leave the screen. Sent once. */
    data object NoteGone : NoteEvent

    /** Hand the note, as last saved, to the system exporter. */
    data class Export(val title: String, val content: String) : NoteEvent
}
