package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay

enum class MarkyIconButtonVariant {
    /** Transparent, ink icon. */
    Standard,
    /** accent-soft fill, on-accent-soft icon. */
    Tonal,
}

enum class MarkyIconButtonSize {
    /** 44 visual (48 touch), r-md, icon 24 ink. */
    Standard,
    /** 32, r-sm, icon 20 ink-2 (for example the search field's clear button). */
    Small,
}

/**
 * Icon buttons (marky.css → `.ibtn`), used in app bars, the search field and dialogs.
 * [selected] marks a toggled state, such as the overflow button while its menu is open.
 */
@Composable
fun MarkyIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MarkyIconButtonVariant = MarkyIconButtonVariant.Standard,
    size: MarkyIconButtonSize = MarkyIconButtonSize.Standard,
    selected: Boolean = false,
    enabled: Boolean = true,
    /** Applied to the icon glyph itself, e.g. to morph it into another screen's icon. */
    iconModifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val small = size == MarkyIconButtonSize.Small
    val shape = if (small) MarkyShapes.sm else MarkyShapes.md
    val tonal = variant == MarkyIconButtonVariant.Tonal || selected

    val container = when {
        !enabled -> Color.Transparent
        tonal -> if (pressed) colors.accentSoftPressed else colors.accentSoft
        else -> Color.Transparent.withOverlay(colors.statePressed, pressed)
    }
    val content = when {
        !enabled -> colors.disabledInk
        tonal -> colors.onAccentSoft
        small -> colors.ink2
        else -> colors.ink
    }

    IconButton(
        onClick = onClick,
        modifier = modifier
            .focusRing(focused, shape, colors.accent)
            .size(if (small) 32.dp else 44.dp),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = colors.disabledInk,
        ),
        interactionSource = interactionSource,
        shape = shape,
    ) {
        MarkyIcon(icon, contentDescription, tint = content, size = if (small) 20.dp else 24.dp, modifier = iconModifier)
    }
}

@Preview(name = "Standard: enabled, selected, disabled")
@Composable
private fun StandardIconButtonPreview() {
    PreviewBothThemes {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MarkyIconButton(MarkyIcons.More, "More actions", {})
            MarkyIconButton(MarkyIcons.More, "More actions", {}, selected = true)
            MarkyIconButton(MarkyIcons.More, "More actions", {}, enabled = false)
        }
    }
}

@Preview(name = "Tonal: enabled, disabled")
@Composable
private fun TonalIconButtonPreview() {
    PreviewBothThemes {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MarkyIconButton(MarkyIcons.Import, "Import .md file", {}, variant = MarkyIconButtonVariant.Tonal)
            MarkyIconButton(MarkyIcons.Import, "Import .md file", {}, variant = MarkyIconButtonVariant.Tonal, enabled = false)
        }
    }
}

@Preview(name = "Small")
@Composable
private fun SmallIconButtonPreview() {
    PreviewBothThemes {
        MarkyIconButton(MarkyIcons.XCircle, "Clear", {}, size = MarkyIconButtonSize.Small)
    }
}
