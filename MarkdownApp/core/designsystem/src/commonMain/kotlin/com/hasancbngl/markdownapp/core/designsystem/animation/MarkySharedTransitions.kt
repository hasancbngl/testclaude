package com.hasancbngl.markdownapp.core.designsystem.animation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Shape

/**
 * Elements that morph from one screen into another. Features never depend on each other, so
 * the keys both sides use live here.
 */
enum class MarkySharedElement {
    /** The notes list's "Search notes" entry ↔ the Search screen's field. */
    SearchField,

    /** The magnifier: from the entry or the compact bar's search button into the field. */
    SearchIcon,
}

/** Duration of the search morph and of the screen fades around it. Not in the designs; chosen with the user. */
const val MARKY_SEARCH_TRANSITION_MS = 300

/** The spec for the search morph and the screen fades around it. */
fun <T> markySearchTransitionSpec(): FiniteAnimationSpec<T> =
    tween(durationMillis = MARKY_SEARCH_TRANSITION_MS, easing = FastOutSlowInEasing)

/** Provided once around the NavHost (`SharedTransitionLayout`). Null in previews. */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalMarkySharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** Provided per nav destination by [MarkyAnimatedDestination]. Null in previews. */
val LocalMarkyAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Wraps a nav destination so shared elements inside it can find its enter/exit animation. */
@Composable
fun MarkyAnimatedDestination(scope: AnimatedVisibilityScope, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMarkyAnimatedVisibilityScope provides scope, content = content)
}

/**
 * Makes this element morph into the element with the same [element] key on the next screen:
 * its bounds animate between the two, its contents re-lay out to the animating size, and the
 * overlay is clipped to [shape]. Does nothing when [element] is null or outside the shared
 * transition (previews), so components render the same everywhere.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun Modifier.markySharedBounds(element: MarkySharedElement?, shape: Shape): Modifier = composed {
    val sharedScope = LocalMarkySharedTransitionScope.current
    val visibilityScope = LocalMarkyAnimatedVisibilityScope.current
    if (element == null || sharedScope == null || visibilityScope == null) return@composed Modifier
    with(sharedScope) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(key = element),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = { _, _ -> markySearchTransitionSpec() },
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}
