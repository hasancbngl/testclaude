package com.hasancbngl.markdownapp.feature.notes.presentation.list

import androidx.compose.runtime.Stable
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.presentation.importnote.PickedFile

/** A note on the list: [preview] is its text with the Markdown syntax stripped. */
data class NoteCardUi(
    val id: Long,
    val title: String,
    val preview: String,
    val edited: RelativeTime,
)

@Stable
data class NotesListState(
    val pinned: List<NoteCardUi> = emptyList(),
    val recent: List<NoteCardUi> = emptyList(),
    val isLoading: Boolean = true,
    /** The import error on the snackbar, if one is showing. */
    val importError: UiText? = null,
) {
    val isEmpty: Boolean get() = !isLoading && pinned.isEmpty() && recent.isEmpty()
}

sealed interface NotesListAction {
    data object OnNewNoteClick : NotesListAction
    data class OnFilePicked(val file: PickedFile) : NotesListAction
    data object OnSnackbarDismiss : NotesListAction
}

sealed interface NotesListEvent {
    /** A new, empty note was created; open it for writing. */
    data class OpenNewNote(val id: Long) : NotesListEvent
}
