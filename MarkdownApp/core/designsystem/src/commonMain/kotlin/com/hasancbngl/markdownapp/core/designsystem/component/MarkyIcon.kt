package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

/**
 * Draws one of the [com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons].
 * Sizes from the design: 24 (app bars, menus), 20 (toolbar, fields), 16 (segment, card pin),
 * 12 (chips). Pass `contentDescription = null` for decorative icons.
 */
@Composable
fun MarkyIcon(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MarkyTheme.colors.ink,
    size: Dp = 24.dp,
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}
