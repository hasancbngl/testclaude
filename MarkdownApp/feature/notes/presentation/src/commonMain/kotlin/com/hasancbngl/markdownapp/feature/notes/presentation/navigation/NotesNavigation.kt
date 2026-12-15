package com.hasancbngl.markdownapp.feature.notes.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hasancbngl.markdownapp.feature.notes.presentation.list.NotesListRoot
import kotlinx.serialization.Serializable

@Serializable
data object NotesListRoute

/** The notes list. Opening a note and Search belong to other features, so they are callbacks. */
fun NavGraphBuilder.notesGraph(
    onOpenNote: (id: Long, startInEdit: Boolean) -> Unit,
    onSearchClick: () -> Unit,
) {
    composable<NotesListRoute> {
        NotesListRoot(onOpenNote = onOpenNote, onSearchClick = onSearchClick)
    }
}
