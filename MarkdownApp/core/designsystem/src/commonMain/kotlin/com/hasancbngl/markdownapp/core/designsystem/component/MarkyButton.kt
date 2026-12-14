package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed

enum class MarkyButtonVariant {
    /** The main action on a surface. */
    Primary,
    /** Secondary actions, such as those in empty states. */
    Tonal,
    /** Low-emphasis actions like dialog Cancel. */
    Text,
    /** Reserved for deleting. */
    Danger,
    /** Low-emphasis destructive action. */
    DangerText,
}

enum class MarkyButtonSize {
    /** 48 high, r-md, label-l, icon 20. */
    Medium,
    /** 36 high, r-sm, label-m, icon 18. */
    Small,
}

/** Buttons (marky.css → `.btn`). */
@Composable
fun MarkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MarkyButtonVariant = MarkyButtonVariant.Primary,
    size: MarkyButtonSize = MarkyButtonSize.Medium,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val small = size == MarkyButtonSize.Small
    val shape = if (small) MarkyShapes.sm else MarkyShapes.md
    val isTextVariant = variant == MarkyButtonVariant.Text || variant == MarkyButtonVariant.DangerText
    val (container, content) = buttonColors(variant, pressed, colors)
    val horizontalPadding = if (small || isTextVariant) 14.dp else 22.dp

    Button(
        onClick = onClick,
        modifier = modifier
            .focusRing(focused, shape, colors.accent)
            .height(if (small) 36.dp else 48.dp)
            .defaultMinSize(minWidth = if (small || isTextVariant) 64.dp else 88.dp),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = if (isTextVariant) Color.Transparent else colors.disabledBg,
            disabledContentColor = colors.disabledInk,
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        interactionSource = interactionSource,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val contentColor = if (enabled) content else colors.disabledInk
            if (icon != null) {
                MarkyIcon(icon, contentDescription = null, tint = contentColor, size = if (small) 18.dp else 20.dp)
            }
            MarkyText(
                text = text,
                style = if (small) typography.labelM else typography.labelL,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun buttonColors(variant: MarkyButtonVariant, pressed: Boolean, colors: MarkyColors): Pair<Color, Color> =
    when (variant) {
        MarkyButtonVariant.Primary ->
            (if (pressed) colors.accentPressed else colors.accent) to colors.onAccent
        MarkyButtonVariant.Tonal ->
            (if (pressed) colors.accentSoftPressed else colors.accentSoft) to colors.onAccentSoft
        MarkyButtonVariant.Text ->
            (if (pressed) colors.statePressed else Color.Transparent) to colors.accent
        MarkyButtonVariant.Danger ->
            (if (pressed) colors.dangerPressed else colors.danger) to colors.onDanger
        MarkyButtonVariant.DangerText ->
            (if (pressed) colors.dangerSoft else Color.Transparent) to colors.danger
    }

@Composable
private fun ButtonVariantPreview(variant: MarkyButtonVariant, label: String = "Button") {
    PreviewBothThemes {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MarkyButton(text = label, onClick = {}, variant = variant)
            MarkyButton(text = label, onClick = {}, variant = variant, enabled = false)
        }
    }
}

@Preview(name = "Primary")
@Composable
private fun PrimaryButtonPreview() = ButtonVariantPreview(MarkyButtonVariant.Primary)

@Preview(name = "Tonal")
@Composable
private fun TonalButtonPreview() = ButtonVariantPreview(MarkyButtonVariant.Tonal)

@Preview(name = "Text")
@Composable
private fun TextButtonPreview() = ButtonVariantPreview(MarkyButtonVariant.Text)

@Preview(name = "Danger")
@Composable
private fun DangerButtonPreview() = ButtonVariantPreview(MarkyButtonVariant.Danger, "Delete")

@Preview(name = "Danger text")
@Composable
private fun DangerTextButtonPreview() = ButtonVariantPreview(MarkyButtonVariant.DangerText, "Delete")

@Preview(name = "Sizes with icon")
@Composable
private fun ButtonSizesPreview() {
    PreviewBothThemes {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MarkyButton("Import .md file", {}, variant = MarkyButtonVariant.Tonal, icon = MarkyIcons.Import)
            MarkyButton("Start writing", {}, variant = MarkyButtonVariant.Tonal, size = MarkyButtonSize.Small, icon = MarkyIcons.Edit)
            MarkyButton(
                "Start writing", {},
                variant = MarkyButtonVariant.Tonal, size = MarkyButtonSize.Small, icon = MarkyIcons.Edit, enabled = false,
            )
        }
    }
}

@Preview(name = "Long label", widthDp = 200)
@Composable
private fun ButtonLongLabelPreview() {
    PreviewBothThemes {
        MarkyButton("Import a Markdown file from another app", {}, modifier = Modifier.width(180.dp))
    }
}
