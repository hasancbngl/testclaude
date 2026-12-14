package com.hasancbngl.markdownapp.core.designsystem.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** Elevation levels (designs/design-system/app.js → ELEV). */
enum class MarkyElevation {
    /** Cards, search field, checklist group, selected segment. */
    E1,
    /** Formatting toolbar, menu, snackbar. */
    E2,
    /** FAB (accent-coloured glow). */
    E3,
    /** Dialog. */
    E4,
}

private val ShadowInk = Color(red = 20, green = 16, blue = 60)
private val ShadowDeep = Color(red = 16, green = 14, blue = 32)

/**
 * Draws the CSS box-shadow of [elevation] behind the element. Shadows are the same in both
 * themes; in dark mode they mostly disappear against the dark background, as designed.
 * Apply it before any background or clip so the shadow is not clipped.
 */
fun Modifier.markyElevation(elevation: MarkyElevation, shape: Shape, colors: MarkyColors): Modifier =
    when (elevation) {
        // 0 1px 2px rgba(20,16,60,.06), 0 1px 1px rgba(20,16,60,.04)
        MarkyElevation.E1 -> this
            .dropShadow(shape, Shadow(radius = 2.dp, color = ShadowInk.copy(alpha = 0.06f), offset = DpOffset(0.dp, 1.dp)))
            .dropShadow(shape, Shadow(radius = 1.dp, color = ShadowInk.copy(alpha = 0.04f), offset = DpOffset(0.dp, 1.dp)))
        // 0 8px 24px -8px rgba(20,16,60,.24)
        MarkyElevation.E2 -> dropShadow(
            shape,
            Shadow(radius = 24.dp, spread = (-8).dp, color = ShadowInk.copy(alpha = 0.24f), offset = DpOffset(0.dp, 8.dp)),
        )
        // 0 12px 24px -10px accent 75%
        MarkyElevation.E3 -> dropShadow(
            shape,
            Shadow(radius = 24.dp, spread = (-10).dp, color = colors.accent.copy(alpha = 0.75f), offset = DpOffset(0.dp, 12.dp)),
        )
        // 0 24px 48px -12px rgba(16,14,32,.38)
        MarkyElevation.E4 -> dropShadow(
            shape,
            Shadow(radius = 48.dp, spread = (-12).dp, color = ShadowDeep.copy(alpha = 0.38f), offset = DpOffset(0.dp, 24.dp)),
        )
    }
