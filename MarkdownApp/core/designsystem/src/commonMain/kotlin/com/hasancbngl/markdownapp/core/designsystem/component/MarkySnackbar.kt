package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay

/**
 * The snackbar (marky.css → `.snack`) that reports a failed import without blocking the user:
 * an alert icon, the message and an optional action. The screen decides when it shows.
 *
 * A Row rather than the M3 Snackbar, whose fixed paddings and minimum height don't match.
 */
@Composable
fun MarkySnackbar(
    text: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: () -> Unit = {},
) {
    val colors = MarkyTheme.colors
    val shape = MarkyShapes.md
    Row(
        modifier = modifier
            .markyElevation(MarkyElevation.E2, shape, colors)
            .fillMaxWidth()
            .background(colors.inverse, shape)
            .padding(start = 14.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkyIcon(MarkyIcons.Alert, contentDescription = null, tint = colors.inverseDanger, size = 20.dp)
        MarkyText(
            text = text,
            modifier = Modifier.weight(1f).padding(vertical = 4.dp),
            style = MarkyTheme.typography.bodyM,
            color = colors.onInverse,
        )
        if (actionText != null) {
            SnackbarAction(text = actionText, onClick = onActionClick)
        }
    }
}

@Composable
private fun SnackbarAction(text: String, onClick: () -> Unit) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    Surface(
        onClick = onClick,
        shape = MarkyShapes.sm,
        color = Color.Transparent.withOverlay(colors.inversePressed, pressed),
        contentColor = colors.inverseAccent,
        interactionSource = interactionSource,
    ) {
        MarkyText(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            style = MarkyTheme.typography.labelM,
            color = colors.inverseAccent,
            maxLines = 1,
        )
    }
}

@Preview(name = "Import error with action", widthDp = 360)
@Composable
private fun SnackbarActionPreview() {
    PreviewBothThemes {
        Box(Modifier.widthIn(max = 336.dp)) {
            MarkySnackbar(
                text = "Couldn’t import “notes.pdf”. Only .md files are supported.",
                actionText = "Try again",
            )
        }
    }
}

@Preview(name = "Without action", widthDp = 360)
@Composable
private fun SnackbarPlainPreview() {
    PreviewBothThemes {
        MarkySnackbar(text = "Couldn’t import “notes.pdf”. Only .md files are supported.")
    }
}
