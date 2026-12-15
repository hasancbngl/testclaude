package com.hasancbngl.markdownapp.feature.search.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hasancbngl.markdownapp.core.designsystem.animation.MarkyAnimatedDestination
import com.hasancbngl.markdownapp.feature.search.presentation.search.SearchRoot
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

/** The Search screen. Opening a result belongs to the editor feature, so it is a callback. */
fun NavGraphBuilder.searchGraph(
    onBack: () -> Unit,
    onOpenNote: (id: Long) -> Unit,
) {
    composable<SearchRoute> {
        MarkyAnimatedDestination(this) {
            SearchRoot(onBack = onBack, onOpenNote = onOpenNote)
        }
    }
}
