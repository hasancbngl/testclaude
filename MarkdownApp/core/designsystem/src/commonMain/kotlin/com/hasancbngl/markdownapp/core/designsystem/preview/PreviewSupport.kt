package com.hasancbngl.markdownapp.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

/**
 * Renders [content] twice, in the light and in the dark theme, so every state preview shows
 * both themes at once.
 */
@Composable
internal fun PreviewBothThemes(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        PreviewTheme(darkTheme = false, content = content)
        PreviewTheme(darkTheme = true, content = content)
    }
}

@Composable
internal fun PreviewTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MarkyTheme(darkTheme = darkTheme) {
        Box(Modifier.background(MarkyTheme.colors.bg).padding(16.dp)) {
            content()
        }
    }
}
