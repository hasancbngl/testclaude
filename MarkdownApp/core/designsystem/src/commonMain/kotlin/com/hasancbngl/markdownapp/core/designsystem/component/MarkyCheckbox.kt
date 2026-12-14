package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_toggle_item
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIconShape
import com.hasancbngl.markdownapp.core.designsystem.icon.markyIcon
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import org.jetbrains.compose.resources.stringResource

private const val TICK_STROKE = 3.2f
private const val TOGGLE_MS = 150
private val HaloRadius = 22.dp
private val RingWidth = 2.dp

/**
 * The round checklist checkbox (marky.css → `.cbx`), ticked in place in preview mode.
 * 24 visual; Compose extends the touch area to the platform minimum. The pressed halo is
 * 44 in diameter.
 *
 * Built on `toggleable` rather than the M3 Checkbox, which is square and cannot take the
 * designed round shape.
 */
@Composable
fun MarkyCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val toggleLabel = stringResource(Res.string.ds_toggle_item)

    val ring = when {
        !enabled -> colors.disabledInk
        checked -> colors.accent
        else -> colors.ink2
    }
    val fill = when {
        !checked -> Color.Transparent
        enabled -> colors.accent
        else -> colors.disabledInk
    }
    val ringColor by animateColorAsState(ring, tween(TOGGLE_MS))
    val fillColor by animateColorAsState(fill, tween(TOGGLE_MS))
    val tickAlpha by animateFloatAsState(if (checked) 1f else 0f, tween(TOGGLE_MS))
    val halo = colors.statePressed

    Box(
        modifier = modifier
            .focusRing(focused, MarkyShapes.full, colors.accent)
            .size(24.dp)
            .drawBehind {
                if (pressed) drawCircle(halo, radius = HaloRadius.toPx())
                drawCircle(fillColor)
                val stroke = RingWidth.toPx()
                drawCircle(ringColor, radius = (size.minDimension - stroke) / 2, center = Offset(size.width / 2, size.height / 2), style = Stroke(stroke))
            }
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = null,
            )
            .semantics { contentDescription = toggleLabel },
        contentAlignment = Alignment.Center,
    ) {
        MarkyIcon(
            icon = markyIcon(MarkyIconShape.Check, TICK_STROKE),
            contentDescription = null,
            modifier = Modifier.graphicsLayer { alpha = tickAlpha },
            tint = colors.onAccent,
            size = 14.dp,
        )
    }
}

@Preview(name = "Unchecked, checked, disabled, disabled checked")
@Composable
private fun CheckboxStatesPreview() {
    PreviewBothThemes {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            MarkyCheckbox(checked = false, onCheckedChange = {})
            MarkyCheckbox(checked = true, onCheckedChange = {})
            MarkyCheckbox(checked = false, onCheckedChange = {}, enabled = false)
            MarkyCheckbox(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}
