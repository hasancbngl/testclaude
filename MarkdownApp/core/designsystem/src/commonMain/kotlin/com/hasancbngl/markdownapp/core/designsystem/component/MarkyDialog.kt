package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation

/**
 * The confirmation dialog (marky.css → `.dialog`), used to confirm deleting a note. It draws
 * the designed scrim token itself (the platform dim is switched off); tapping the scrim or
 * pressing back calls [onDismissRequest].
 *
 * Built on the Compose `Dialog` window rather than the M3 AlertDialog, whose width limits and
 * fixed paddings can't host the full-screen scrim and the designed layout.
 */
@Composable
fun MarkyDialog(
    title: String,
    body: String,
    dismissText: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = MarkyIcons.Trash,
) {
    Dialog(onDismissRequest = onDismissRequest, properties = markyDialogProperties()) {
        DisablePlatformDialogDim()
        val noIndication = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MarkyTheme.colors.scrim)
                .clickable(interactionSource = noIndication, indication = null, onClick = onDismissRequest)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            DialogCard(
                title = title,
                body = body,
                dismissText = dismissText,
                confirmText = confirmText,
                onDismissRequest = onDismissRequest,
                onConfirm = onConfirm,
                icon = icon,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun DialogCard(
    title: String,
    body: String,
    dismissText: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    val shape = MarkyShapes.xxl
    val consumeClicks = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .markyElevation(MarkyElevation.E4, shape, colors)
            .widthIn(max = 312.dp)
            .fillMaxWidth()
            .background(colors.surface, shape)
            .clickable(interactionSource = consumeClicks, indication = null, onClick = {})
            .semantics { paneTitle = title }
            .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(44.dp)
                .background(colors.dangerSoft, MarkyShapes.md),
            contentAlignment = Alignment.Center,
        ) {
            MarkyIcon(icon, contentDescription = null, tint = colors.danger)
        }
        MarkyText(text = title, style = typography.titleM)
        MarkyText(
            text = body,
            modifier = Modifier.padding(top = 8.dp, bottom = 22.dp),
            style = typography.bodyM,
            color = colors.ink2,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            MarkyButton(text = dismissText, onClick = onDismissRequest, variant = MarkyButtonVariant.Text)
            MarkyButton(text = confirmText, onClick = onConfirm, variant = MarkyButtonVariant.Danger)
        }
    }
}

@Preview(name = "Delete confirmation")
@Composable
private fun DialogPreview() {
    PreviewBothThemes {
        DialogCard(
            title = "Delete “Trip to Lisbon”?",
            body = "This note will be permanently removed from this device. This can't be undone.",
            dismissText = "Cancel",
            confirmText = "Delete",
            onDismissRequest = {},
            onConfirm = {},
            icon = MarkyIcons.Trash,
        )
    }
}

@Preview(name = "Long note title")
@Composable
private fun DialogLongTitlePreview() {
    PreviewBothThemes {
        DialogCard(
            title = "Delete “Reading notes: Deep Work by Cal Newport, chapters 1–4”?",
            body = "This note will be permanently removed from this device. This can't be undone.",
            dismissText = "Cancel",
            confirmText = "Delete",
            onDismissRequest = {},
            onConfirm = {},
            icon = MarkyIcons.Trash,
        )
    }
}
