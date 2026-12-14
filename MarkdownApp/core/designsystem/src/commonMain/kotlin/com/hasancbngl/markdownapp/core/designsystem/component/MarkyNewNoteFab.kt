package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_new_note
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import org.jetbrains.compose.resources.stringResource

private const val PRESSED_SCALE = 0.97f
private const val PRESS_MS = 120
private const val COLLAPSE_MS = 200

/**
 * The new-note button (marky.css → `.fab`): the one-tap way to start writing. It is
 * [expanded] at the top of the list and collapses to a 56 × 56 icon once the list scrolls.
 */
@Composable
fun MarkyNewNoteFab(
    onClick: () -> Unit,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.lg
    val label = stringResource(Res.string.ds_new_note)

    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, tween(PRESS_MS))
    // Extended: 16 start / 20 end. Collapsed: icon centred in 56.
    val startPadding by animateDpAsState(if (expanded) 16.dp else 17.dp, tween(COLLAPSE_MS))
    val endPadding by animateDpAsState(if (expanded) 20.dp else 17.dp, tween(COLLAPSE_MS))

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .focusRing(focused, shape, colors.accent)
            .markyElevation(MarkyElevation.E3, shape, colors)
            .height(56.dp)
            .semantics { contentDescription = label },
        shape = shape,
        containerColor = if (pressed) colors.accentPressed else colors.accent,
        contentColor = colors.onAccent,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.horizontalPadding({ startPadding }, { endPadding }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarkyIcon(MarkyIcons.Edit, contentDescription = null, tint = colors.onAccent, size = 22.dp)
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(COLLAPSE_MS)) + expandHorizontally(tween(COLLAPSE_MS)),
                exit = fadeOut(tween(COLLAPSE_MS)) + shrinkHorizontally(tween(COLLAPSE_MS)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    MarkyText(text = label, style = MarkyTheme.typography.labelL, color = colors.onAccent, maxLines = 1)
                }
            }
        }
    }
}

/** Horizontal padding read in the layout phase, so animating it doesn't recompose. */
private fun Modifier.horizontalPadding(start: () -> Dp, end: () -> Dp): Modifier = layout { measurable, constraints ->
    val horizontal = (start() + end()).roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = -horizontal))
    val width = constraints.constrainWidth(placeable.width + horizontal)
    layout(width, placeable.height) {
        placeable.placeRelative(start().roundToPx(), 0)
    }
}

@Preview(name = "Extended")
@Composable
private fun FabExtendedPreview() {
    PreviewBothThemes { MarkyNewNoteFab(onClick = {}, expanded = true) }
}

@Preview(name = "Collapsed")
@Composable
private fun FabCollapsedPreview() {
    PreviewBothThemes { MarkyNewNoteFab(onClick = {}, expanded = false) }
}

@Preview(name = "Both, aligned end", widthDp = 240)
@Composable
private fun FabBothPreview() {
    PreviewBothThemes {
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MarkyNewNoteFab(onClick = {}, expanded = true)
            MarkyNewNoteFab(onClick = {}, expanded = false)
        }
    }
}
