package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.runtime.Stable
import com.hasancbngl.markdownapp.core.markdown.MarkdownDocument
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction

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
)

sealed interface NoteAction {
    data class OnModeChange(val mode: NoteMode) : NoteAction
    data class OnFormatClick(val action: FormatAction) : NoteAction
    data class OnChecklistToggle(val checkboxOffset: Int) : NoteAction
    data class OnTitleFocusChange(val isFocused: Boolean) : NoteAction
    data object OnMoreClick : NoteAction
    data object OnMenuDismiss : NoteAction
    data object OnPinClick : NoteAction
}

sealed interface NoteEvent {
    /** The note doesn't exist (any more); leave the screen. */
    data object NoteGone : NoteEvent
}
