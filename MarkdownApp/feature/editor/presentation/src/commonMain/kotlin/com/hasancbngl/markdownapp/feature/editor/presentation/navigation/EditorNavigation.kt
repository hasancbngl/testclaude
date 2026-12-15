package com.hasancbngl.markdownapp.feature.editor.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hasancbngl.markdownapp.feature.editor.presentation.note.NoteRoot
import kotlinx.serialization.Serializable

/**
 * The note screen. [startInEdit] opens a new note in Edit; existing notes open in Preview.
 * Property names are the ViewModel's SavedStateHandle keys.
 */
@Serializable
data class NoteRoute(val id: Long, val startInEdit: Boolean = false)

fun NavGraphBuilder.editorGraph(onBack: () -> Unit) {
    composable<NoteRoute> {
        NoteRoot(onBack = onBack)
    }
}
