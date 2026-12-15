package com.hasancbngl.markdownapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.feature.editor.presentation.navigation.NoteRoute
import com.hasancbngl.markdownapp.feature.editor.presentation.navigation.editorGraph
import com.hasancbngl.markdownapp.feature.notes.presentation.navigation.NotesListRoute
import com.hasancbngl.markdownapp.feature.notes.presentation.navigation.notesGraph
import com.hasancbngl.markdownapp.feature.search.presentation.navigation.SearchRoute
import com.hasancbngl.markdownapp.feature.search.presentation.navigation.searchGraph

/**
 * App entry point shared by Android and iOS: the Marky theme (following the system light/dark
 * setting) around the navigation graph. The notes list is home.
 */
@Composable
fun App() {
    MarkyTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = NotesListRoute,
            modifier = Modifier.fillMaxSize().background(MarkyTheme.colors.bg),
        ) {
            notesGraph(
                onOpenNote = { id, startInEdit -> navController.navigate(NoteRoute(id, startInEdit)) },
                onSearchClick = { navController.navigate(SearchRoute) },
            )
            editorGraph(onBack = { navController.navigateUp() })
            searchGraph(
                onBack = { navController.navigateUp() },
                onOpenNote = { id -> navController.navigate(NoteRoute(id)) },
            )
        }
    }
}
