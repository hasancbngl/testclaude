package com.hasancbngl.markdownapp.core.designsystem.markdown

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors

/**
 * Span styles for raw Markdown in edit mode (marky.css → `.raw`). The text itself uses
 * `MarkyTheme.typography.monoM` in ink; the editor's visual transformation applies these spans.
 */
@Immutable
class RawMarkdownStyles internal constructor(
    /** Syntax characters (`#`, `**`, `- [ ]`, `>`, brackets): ink-3. */
    val syntax: SpanStyle,
    /** Heading text: weight 700. */
    val heading: SpanStyle,
    /** Bold text: weight 700. */
    val bold: SpanStyle,
    /** Italic text. */
    val italic: SpanStyle,
    /** Inline code and fenced code lines: accent. */
    val code: SpanStyle,
    /** Link URLs: ink-2. */
    val url: SpanStyle,
)

internal fun rawMarkdownStyles(colors: MarkyColors) = RawMarkdownStyles(
    syntax = SpanStyle(color = colors.ink3),
    heading = SpanStyle(fontWeight = FontWeight.Bold),
    bold = SpanStyle(fontWeight = FontWeight.Bold),
    italic = SpanStyle(fontStyle = FontStyle.Italic),
    code = SpanStyle(color = colors.accent),
    url = SpanStyle(color = colors.ink2),
)
