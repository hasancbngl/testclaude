package com.hasancbngl.markdownapp.core.designsystem.theme

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

@Composable
internal fun InteractionSource.isPressed(): Boolean = collectIsPressedAsState().value

@Composable
internal fun InteractionSource.isFocused(): Boolean = collectIsFocusedAsState().value

/** The CSS `inset 0 0 0 999px state-pressed` overlay: [overlay] composited over this colour. */
internal fun Color.withOverlay(overlay: Color, active: Boolean): Color =
    if (active) overlay.compositeOver(this) else this

private val FocusRingWidth = 2.dp
private val FocusRingOffset = 2.dp

/**
 * The focus ring: a 2 dp accent outline 2 dp outside the element (CSS `:focus-visible`).
 * It shows for hardware keyboard and accessibility focus.
 */
internal fun Modifier.focusRing(focused: Boolean, shape: Shape, color: Color): Modifier =
    if (!focused) this else drawWithContent {
        drawContent()
        val grow = (FocusRingOffset + FocusRingWidth / 2).toPx()
        val outline = shape.createOutline(
            Size(size.width + grow * 2, size.height + grow * 2),
            layoutDirection,
            this,
        )
        translate(-grow, -grow) {
            drawOutline(outline, color, style = Stroke(FocusRingWidth.toPx()))
        }
    }
