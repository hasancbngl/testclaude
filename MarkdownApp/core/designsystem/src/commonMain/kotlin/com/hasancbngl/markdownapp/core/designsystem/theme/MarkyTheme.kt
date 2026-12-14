package com.hasancbngl.markdownapp.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownInlineStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawMarkdownStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.markdownInlineStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.rawMarkdownStyles

private val LocalMarkyColors = staticCompositionLocalOf { LightMarkyColors }
private val LocalMarkyTypography = staticCompositionLocalOf<MarkyTypography> {
    error("MarkyTypography is not provided. Wrap the content in MarkyTheme { }.")
}
private val LocalMarkdownInlineStyles = staticCompositionLocalOf<MarkdownInlineStyles> {
    error("MarkdownInlineStyles is not provided. Wrap the content in MarkyTheme { }.")
}
private val LocalRawMarkdownStyles = staticCompositionLocalOf<RawMarkdownStyles> {
    error("RawMarkdownStyles is not provided. Wrap the content in MarkyTheme { }.")
}

/** Accessors for the current Marky tokens. */
object MarkyTheme {
    val colors: MarkyColors
        @Composable @ReadOnlyComposable get() = LocalMarkyColors.current

    val typography: MarkyTypography
        @Composable @ReadOnlyComposable get() = LocalMarkyTypography.current

    /** Span styles for rendered (preview) Markdown. */
    val markdown: MarkdownInlineStyles
        @Composable @ReadOnlyComposable get() = LocalMarkdownInlineStyles.current

    /** Span styles for raw Markdown in edit mode. */
    val rawMarkdown: RawMarkdownStyles
        @Composable @ReadOnlyComposable get() = LocalRawMarkdownStyles.current
}

/**
 * The Marky theme. It follows the system light/dark setting by default.
 *
 * Material 3 is configured underneath only so the M3 bases that design-system components wrap
 * pick up Marky tokens. Ripples are switched off: every component draws its own pressed state
 * exactly as designed. Layouts are not padded out to 48 dp; Compose still extends the touch
 * area of small targets to the platform minimum.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkMarkyColors else LightMarkyColors
    val typography = rememberMarkyTypography()
    val inlineStyles = remember(colors, typography) { markdownInlineStyles(colors, typography) }
    val rawStyles = remember(colors) { rawMarkdownStyles(colors) }
    val selectionColors = remember(colors) {
        TextSelectionColors(handleColor = colors.accent, backgroundColor = colors.selection)
    }

    MaterialTheme(
        colorScheme = remember(colors) { colors.toColorScheme() },
        typography = remember(typography) { typography.toMaterialTypography() },
    ) {
        CompositionLocalProvider(
            LocalMarkyColors provides colors,
            LocalMarkyTypography provides typography,
            LocalMarkdownInlineStyles provides inlineStyles,
            LocalRawMarkdownStyles provides rawStyles,
            LocalTextSelectionColors provides selectionColors,
            LocalRippleConfiguration provides null,
            LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
            content = content,
        )
    }
}

private fun MarkyColors.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = onAccentSoft,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accentSoft,
        onSecondaryContainer = onAccentSoft,
        background = bg,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surface2,
        onSurfaceVariant = ink2,
        surfaceContainer = surface,
        surfaceContainerLow = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface2,
        surfaceContainerLowest = surface,
        inverseSurface = inverse,
        inverseOnSurface = onInverse,
        inversePrimary = inverseAccent,
        error = danger,
        onError = onDanger,
        errorContainer = dangerSoft,
        onErrorContainer = danger,
        outline = outline,
        outlineVariant = outline,
        scrim = scrim,
    )
}

private fun MarkyTypography.toMaterialTypography() = Typography(
    displayLarge = display,
    displayMedium = display,
    displaySmall = display,
    headlineLarge = titleL,
    headlineMedium = headline,
    headlineSmall = titleM,
    titleLarge = titleM,
    titleMedium = titleS,
    titleSmall = titleS,
    bodyLarge = bodyL,
    bodyMedium = bodyM,
    bodySmall = bodyS,
    labelLarge = labelL,
    labelMedium = labelM,
    labelSmall = labelS,
)
