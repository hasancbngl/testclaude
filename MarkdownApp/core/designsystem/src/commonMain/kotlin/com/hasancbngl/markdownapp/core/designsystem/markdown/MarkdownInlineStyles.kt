package com.hasancbngl.markdownapp.core.designsystem.markdown

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.sp
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTypography

/**
 * Span styles for rendered Markdown and search highlights (marky.css → `.md`, `mark`).
 * Read them through `MarkyTheme.markdown` and apply them with the builder helpers below,
 * so that [com.hasancbngl.markdownapp.core.designsystem.component.MarkyText] can draw the
 * rounded backgrounds and the soft link underline that a plain SpanStyle cannot.
 */
@Immutable
class MarkdownInlineStyles internal constructor(
    /** `**bold**`: weight 800. */
    val bold: SpanStyle,
    /** `*italic*`: synthesised oblique (Manrope has no italic). */
    val italic: SpanStyle,
    /** `` `inline code` ``: mono 13, on-accent-soft on an accent-soft r-xs background. */
    val code: SpanStyle,
    /** Web links: accent, bold, soft accent-soft underline. */
    val link: TextLinkStyles,
    /** Search matches: on-highlight on a highlight r-xs background. */
    val highlight: SpanStyle,
    internal val codeBackground: Color,
    internal val linkUnderline: Color,
    internal val highlightBackground: Color,
)

internal fun markdownInlineStyles(colors: MarkyColors, typography: MarkyTypography) = MarkdownInlineStyles(
    bold = SpanStyle(fontWeight = FontWeight.ExtraBold),
    italic = SpanStyle(fontStyle = FontStyle.Italic),
    code = SpanStyle(
        fontFamily = typography.monoS.fontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 13.sp,
        color = colors.onAccentSoft,
    ),
    link = TextLinkStyles(style = SpanStyle(color = colors.accent, fontWeight = FontWeight.Bold)),
    highlight = SpanStyle(color = colors.onHighlight),
    codeBackground = colors.accentSoft,
    linkUnderline = colors.accentSoft,
    highlightBackground = colors.highlight,
)

/** Annotation tag and values that [com.hasancbngl.markdownapp.core.designsystem.component.MarkyText] decorates. */
internal object MarkyDecoration {
    const val TAG = "marky.decoration"
    const val CODE = "code"
    const val HIGHLIGHT = "highlight"

    /** Inline-content ids for the horizontal padding of decorated runs. */
    const val PAD_CODE = "marky.pad.code"
    const val PAD_HIGHLIGHT = "marky.pad.highlight"
    const val PAD_ALT_TEXT = "​"
}

/** Appends [text] as inline code, with the designed 6 px side padding. */
fun AnnotatedString.Builder.appendInlineCode(text: String, styles: MarkdownInlineStyles) {
    pushStringAnnotation(MarkyDecoration.TAG, MarkyDecoration.CODE)
    appendInlineContent(MarkyDecoration.PAD_CODE, MarkyDecoration.PAD_ALT_TEXT)
    pushStyle(styles.code)
    append(text)
    pop()
    appendInlineContent(MarkyDecoration.PAD_CODE, MarkyDecoration.PAD_ALT_TEXT)
    pop()
}

/** Wraps the text appended in [block] in a web link that opens [url] in the browser. */
fun AnnotatedString.Builder.appendLink(
    url: String,
    styles: MarkdownInlineStyles,
    block: AnnotatedString.Builder.() -> Unit,
) {
    withLink(LinkAnnotation.Url(url, styles.link)) { block() }
}

/** Appends [text] as a highlighted search match. */
fun AnnotatedString.Builder.appendHighlight(text: String, styles: MarkdownInlineStyles) {
    pushStringAnnotation(MarkyDecoration.TAG, MarkyDecoration.HIGHLIGHT)
    appendInlineContent(MarkyDecoration.PAD_HIGHLIGHT, MarkyDecoration.PAD_ALT_TEXT)
    pushStyle(styles.highlight)
    append(text)
    pop()
    appendInlineContent(MarkyDecoration.PAD_HIGHLIGHT, MarkyDecoration.PAD_ALT_TEXT)
    pop()
}

/**
 * Builds [text] with every range in [matches] highlighted (search results).
 * Ranges are clamped to the text, sorted, and overlapping or touching ranges are merged.
 * Empty and out-of-bounds ranges are ignored.
 */
fun highlightMatches(
    text: String,
    matches: List<IntRange>,
    styles: MarkdownInlineStyles,
): AnnotatedString = AnnotatedString.Builder().apply {
    var cursor = 0
    for (range in normalizeRanges(text, matches)) {
        append(text, cursor, range.first)
        appendHighlight(text.substring(range.first, range.last + 1), styles)
        cursor = range.last + 1
    }
    append(text, cursor, text.length)
}.toAnnotatedString()

/**
 * Clamps, sorts and merges [ranges], and widens them so they never split a surrogate pair
 * (emoji), which would render as broken glyphs.
 */
internal fun normalizeRanges(text: CharSequence, ranges: List<IntRange>): List<IntRange> {
    val length = text.length
    val clamped = ranges
        .map { it.first.coerceAtLeast(0)..it.last.coerceAtMost(length - 1) }
        .filter { !it.isEmpty() }
        .map { range ->
            val start = if (range.first > 0 && text[range.first].isLowSurrogate() && text[range.first - 1].isHighSurrogate()) {
                range.first - 1
            } else {
                range.first
            }
            val end = if (range.last < length - 1 && text[range.last].isHighSurrogate() && text[range.last + 1].isLowSurrogate()) {
                range.last + 1
            } else {
                range.last
            }
            start..end
        }
        .sortedBy { it.first }
    val merged = mutableListOf<IntRange>()
    for (range in clamped) {
        val last = merged.lastOrNull()
        if (last != null && range.first <= last.last + 1) {
            merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
        } else {
            merged += range
        }
    }
    return merged
}
