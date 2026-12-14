package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_bold
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_bulleted_list
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_checklist
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_code
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_heading
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_italic
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_link
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_numbered_list
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_format_quote
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_toolbar_formatting
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The formatting toolbar's buttons, in the designed order. */
enum class MarkdownFormat {
    Heading,
    Bold,
    Italic,
    BulletedList,
    NumberedList,
    Checklist,
    Quote,
    Code,
    Link,
}

private val MarkdownFormat.icon: ImageVector
    get() = when (this) {
        MarkdownFormat.Heading -> MarkyIcons.Heading
        MarkdownFormat.Bold -> MarkyIcons.Bold
        MarkdownFormat.Italic -> MarkyIcons.Italic
        MarkdownFormat.BulletedList -> MarkyIcons.ListBullet
        MarkdownFormat.NumberedList -> MarkyIcons.ListOrdered
        MarkdownFormat.Checklist -> MarkyIcons.Checklist
        MarkdownFormat.Quote -> MarkyIcons.Quote
        MarkdownFormat.Code -> MarkyIcons.Code
        MarkdownFormat.Link -> MarkyIcons.Link
    }

private val MarkdownFormat.label: StringResource
    get() = when (this) {
        MarkdownFormat.Heading -> Res.string.ds_format_heading
        MarkdownFormat.Bold -> Res.string.ds_format_bold
        MarkdownFormat.Italic -> Res.string.ds_format_italic
        MarkdownFormat.BulletedList -> Res.string.ds_format_bulleted_list
        MarkdownFormat.NumberedList -> Res.string.ds_format_numbered_list
        MarkdownFormat.Checklist -> Res.string.ds_format_checklist
        MarkdownFormat.Quote -> Res.string.ds_format_quote
        MarkdownFormat.Code -> Res.string.ds_format_code
        MarkdownFormat.Link -> Res.string.ds_format_link
    }

/**
 * The formatting toolbar above the keyboard in edit mode (marky.css → `.tbar`).
 * [activeFormats] are the formats the selection already has. The whole toolbar is disabled
 * ([enabled] = false) while the title has focus.
 */
@Composable
fun MarkyFormattingToolbar(
    activeFormats: Set<MarkdownFormat>,
    onFormatClick: (MarkdownFormat) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MarkyTheme.colors
    val shape = MarkyShapes.xl
    val toolbarLabel = stringResource(Res.string.ds_toolbar_formatting)
    Row(
        modifier = modifier
            .markyElevation(MarkyElevation.E2, shape, colors)
            .fillMaxWidth()
            .background(colors.surface, shape)
            .padding(5.dp)
            .semantics { contentDescription = toolbarLabel },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkdownFormat.entries.forEach { format ->
            ToolbarButton(
                format = format,
                active = format in activeFormats,
                enabled = enabled,
                onClick = { onFormatClick(format) },
            )
        }
    }
}

@Composable
private fun ToolbarButton(
    format: MarkdownFormat,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val container = when {
        !enabled -> Color.Transparent
        active -> colors.accentSoft
        else -> Color.Transparent.withOverlay(colors.statePressed, pressed)
    }
    val content = when {
        !enabled -> colors.disabledInk
        active -> colors.onAccentSoft
        else -> colors.ink
    }

    IconToggleButton(
        checked = active,
        onCheckedChange = { onClick() },
        modifier = Modifier.size(36.dp),
        enabled = enabled,
        colors = IconButtonDefaults.iconToggleButtonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = colors.disabledInk,
            checkedContainerColor = container,
            checkedContentColor = content,
        ),
        interactionSource = interactionSource,
        shape = MarkyShapes.sm,
    ) {
        MarkyIcon(format.icon, contentDescription = stringResource(format.label), tint = content, size = 20.dp)
    }
}

@Preview(name = "Default", widthDp = 360)
@Composable
private fun ToolbarDefaultPreview() {
    PreviewBothThemes { MarkyFormattingToolbar(activeFormats = emptySet(), onFormatClick = {}) }
}

@Preview(name = "Selection is bold", widthDp = 360)
@Composable
private fun ToolbarBoldActivePreview() {
    PreviewBothThemes { MarkyFormattingToolbar(activeFormats = setOf(MarkdownFormat.Bold), onFormatClick = {}) }
}

@Preview(name = "Disabled (title focused)", widthDp = 360)
@Composable
private fun ToolbarDisabledPreview() {
    PreviewBothThemes {
        Column { MarkyFormattingToolbar(activeFormats = emptySet(), onFormatClick = {}, enabled = false) }
    }
}
