package com.hasancbngl.markdownapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

/**
 * App entry point shared by Android and iOS.
 *
 * Applies the Marky theme (following the system light/dark setting). The NavHost is wired in
 * once the feature screens exist.
 */
@Composable
fun App() {
    MarkyTheme {
        Box(modifier = Modifier.fillMaxSize().background(MarkyTheme.colors.bg))
    }
}
