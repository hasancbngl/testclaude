package com.hasancbngl.markdownapp

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.DefaultNavTransitions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hasancbngl.markdownapp.core.designsystem.animation.LocalMarkySharedTransitionScope
import com.hasancbngl.markdownapp.core.designsystem.animation.markySearchTransitionSpec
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
 *
 * The graph sits in a shared transition so the list's search entry can morph into the Search
 * field. Going to or from Search crossfades in step with that morph; every other screen change
 * keeps the navigation library's default transition.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App() {
    MarkyTheme {
        val navController = rememberNavController()
        SharedTransitionLayout {
            CompositionLocalProvider(LocalMarkySharedTransitionScope provides this) {
                NavHost(
                    navController = navController,
                    startDestination = NotesListRoute,
                    modifier = Modifier.fillMaxSize().background(MarkyTheme.colors.bg),
                    enterTransition = { if (involvesSearch()) searchFadeIn else DefaultNavTransitions.enterTransition(this) },
                    exitTransition = { if (involvesSearch()) searchFadeOut else DefaultNavTransitions.exitTransition(this) },
                    popEnterTransition = {
                        if (involvesSearch()) searchFadeIn else DefaultNavTransitions.popEnterTransition(DefaultNavTransitions.enterTransition)(this)
                    },
                    popExitTransition = {
                        if (involvesSearch()) searchFadeOut else DefaultNavTransitions.popExitTransition(DefaultNavTransitions.exitTransition)(this)
                    },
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
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.involvesSearch(): Boolean =
    initialState.destination.hasRoute<SearchRoute>() || targetState.destination.hasRoute<SearchRoute>()

private val searchFadeIn: EnterTransition = fadeIn(markySearchTransitionSpec())
private val searchFadeOut: ExitTransition = fadeOut(markySearchTransitionSpec())
