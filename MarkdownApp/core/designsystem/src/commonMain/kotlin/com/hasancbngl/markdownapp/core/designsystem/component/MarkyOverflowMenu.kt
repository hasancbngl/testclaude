package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay

/**
 * The overflow menu (marky.css → `.menu`), anchored below the overflow button and
 * right-aligned to the screen's 12 gutter. Place it next to the button inside
 * [MarkyNoteTopBar]'s `menu` slot.
 *
 * Built on a Popup rather than the M3 DropdownMenu, whose fixed 8 dp vertical padding and
 * width limits can't match the design; the items are M3 DropdownMenuItems.
 */
@Composable
fun MarkyOverflowMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val density = LocalDensity.current
    val positionProvider = remember(density) { MenuPositionProvider(density) }
    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        MenuContainer(modifier = modifier, content = content)
    }
}

@Composable
private fun MenuContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MarkyTheme.colors
    val shape = MarkyShapes.lg
    Column(
        modifier = modifier
            .markyElevation(MarkyElevation.E2, shape, colors)
            .width(IntrinsicSize.Max)
            .widthIn(min = 224.dp)
            .background(colors.surface, shape)
            .border(1.dp, colors.outline, shape)
            .padding(6.dp),
        content = content,
    )
}

/** Right edge 4 dp inside the anchor's right edge (8 → 12 gutter), top 6 dp below it (bar bottom). */
private class MenuPositionProvider(density: Density) : PopupPositionProvider {
    private val offsetX = with(density) { 4.dp.roundToPx() }
    private val offsetY = with(density) { 6.dp.roundToPx() }

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.right - offsetX - popupContentSize.width
        } else {
            anchorBounds.left + offsetX
        }
        return IntOffset(
            x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            anchorBounds.bottom + offsetY,
        )
    }
}

/** A menu item (marky.css → `.menu__item`). [danger] colours it as destructive. */
@Composable
fun MarkyMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val content = if (danger) colors.danger else colors.ink
    val iconTint = if (danger) colors.danger else colors.ink2

    DropdownMenuItem(
        text = { MarkyText(text = text, style = MarkyTheme.typography.labelL, color = content, maxLines = 1) },
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(MarkyShapes.sm)
            .background(Color.Transparent.withOverlay(colors.statePressed, pressed)),
        leadingIcon = { MarkyIcon(icon, contentDescription = null, tint = iconTint, size = 20.dp) },
        colors = MenuDefaults.itemColors(textColor = content, leadingIconColor = iconTint),
        contentPadding = PaddingValues(horizontal = 12.dp),
        interactionSource = interactionSource,
    )
}

/** The separator that sets Delete apart from the other actions. */
@Composable
fun MarkyMenuDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(MarkyTheme.colors.outline),
    )
}

@Preview(name = "Unpinned note")
@Composable
private fun MenuUnpinnedPreview() {
    PreviewBothThemes {
        MenuContainer {
            MarkyMenuItem("Pin to top", MarkyIcons.Pin, {})
            MarkyMenuItem("Export as .md", MarkyIcons.Export, {})
            MarkyMenuDivider()
            MarkyMenuItem("Delete note", MarkyIcons.Trash, {}, danger = true)
        }
    }
}

@Preview(name = "Pinned note")
@Composable
private fun MenuPinnedPreview() {
    PreviewBothThemes {
        MenuContainer {
            MarkyMenuItem("Unpin", MarkyIcons.PinOff, {})
            MarkyMenuItem("Export as .md", MarkyIcons.Export, {})
            MarkyMenuDivider()
            MarkyMenuItem("Delete note", MarkyIcons.Trash, {}, danger = true)
        }
    }
}
