package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_mode_edit
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_mode_preview
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIconShape
import com.hasancbngl.markdownapp.core.designsystem.icon.markyIcon
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay
import org.jetbrains.compose.resources.stringResource

/** The two modes of a note. */
enum class MarkyNoteMode { Edit, Preview }

private const val SEGMENT_ICON_STROKE = 2.2f

/** The mode switch (marky.css → `.seg`): a segmented control between Edit and Preview. */
@Composable
fun MarkyModeSwitch(
    mode: MarkyNoteMode,
    onModeChange: (MarkyNoteMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(MarkyTheme.colors.surface2, MarkyShapes.md)
            .padding(3.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ModeOption(
            label = stringResource(Res.string.ds_mode_edit),
            icon = markyIcon(MarkyIconShape.Edit, SEGMENT_ICON_STROKE),
            selected = mode == MarkyNoteMode.Edit,
            onClick = { onModeChange(MarkyNoteMode.Edit) },
        )
        ModeOption(
            label = stringResource(Res.string.ds_mode_preview),
            icon = markyIcon(MarkyIconShape.Eye, SEGMENT_ICON_STROKE),
            selected = mode == MarkyNoteMode.Preview,
            onClick = { onModeChange(MarkyNoteMode.Preview) },
        )
    }
}

@Composable
private fun ModeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.sm
    val container = if (selected) colors.surfaceRaised else Color.Transparent.withOverlay(colors.statePressed, pressed)
    val content = if (selected) colors.ink else colors.ink2

    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .focusRing(focused, shape, colors.accent)
            .then(if (selected) Modifier.markyElevation(MarkyElevation.E1, shape, colors) else Modifier)
            .semantics { role = Role.Tab },
        shape = shape,
        color = container,
        contentColor = content,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.height(34.dp).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarkyIcon(icon, contentDescription = null, tint = content, size = 16.dp)
            MarkyText(text = label, style = MarkyTheme.typography.labelM, color = content, maxLines = 1)
        }
    }
}

@Preview(name = "Edit selected")
@Composable
private fun ModeSwitchEditPreview() {
    PreviewBothThemes { MarkyModeSwitch(mode = MarkyNoteMode.Edit, onModeChange = {}) }
}

@Preview(name = "Preview selected")
@Composable
private fun ModeSwitchPreviewPreview() {
    PreviewBothThemes { MarkyModeSwitch(mode = MarkyNoteMode.Preview, onModeChange = {}) }
}
