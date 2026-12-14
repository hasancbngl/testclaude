package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkyDecoration
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

/**
 * The design system's text primitive. Feature code uses this instead of foundation/M3 text.
 * It also draws the decorations rendered Markdown needs: rounded inline-code and search
 * highlight backgrounds (r-xs) and the soft underline under links.
 */
@Composable
fun MarkyText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = MarkyTheme.typography.bodyL,
    color: Color = MarkyTheme.colors.ink,
    textAlign: TextAlign = TextAlign.Unspecified,
    textDecoration: TextDecoration? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    val styles = MarkyTheme.markdown
    val hasDecorations = remember(text) {
        text.hasStringAnnotations(MarkyDecoration.TAG, 0, text.length) ||
            text.getLinkAnnotations(0, text.length).isNotEmpty()
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val fontSize = if (style.fontSize.isSpecified) style.fontSize else 16.sp

    BasicText(
        text = text,
        modifier = if (!hasDecorations) modifier else modifier.drawBehind {
            val result = layout ?: return@drawBehind
            drawDecorations(text, result, fontSize, styles.codeBackground, styles.highlightBackground, styles.linkUnderline)
        },
        style = style.merge(color = color, textAlign = textAlign, textDecoration = textDecoration),
        onTextLayout = { layout = it },
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        inlineContent = DecorationPadding,
    )
}

@Composable
fun MarkyText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MarkyTheme.typography.bodyL,
    color: Color = MarkyTheme.colors.ink,
    textAlign: TextAlign = TextAlign.Unspecified,
    textDecoration: TextDecoration? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(color = color, textAlign = textAlign, textDecoration = textDecoration),
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
    )
}

/** Empty placeholders that give decorated runs their CSS side padding. */
private val DecorationPadding = mapOf(
    // inline code: padding 0 6px
    MarkyDecoration.PAD_CODE to InlineTextContent(
        Placeholder(6.sp, 1.sp, PlaceholderVerticalAlign.TextCenter),
    ) {},
    // mark: padding 0 2px, margin 0 -1px → 1px of layout each side
    MarkyDecoration.PAD_HIGHLIGHT to InlineTextContent(
        Placeholder(1.sp, 1.sp, PlaceholderVerticalAlign.TextCenter),
    ) {},
)

// Content-area heights relative to font size (ascent + descent of each font).
private const val MANROPE_CONTENT_RATIO = 1.366f
private const val MONO_CONTENT_RATIO = 1.32f
private const val INLINE_CODE_FONT_SP = 13f
private const val LINK_UNDERLINE_FRACTION = 0.38f

private fun DrawScope.drawDecorations(
    text: AnnotatedString,
    layout: TextLayoutResult,
    fontSize: TextUnit,
    codeBackground: Color,
    highlightBackground: Color,
    linkUnderline: Color,
) {
    val radius = CornerRadius(6.dp.toPx())
    val bodyContent = fontSize.toPx() * MANROPE_CONTENT_RATIO

    text.getStringAnnotations(MarkyDecoration.TAG, 0, text.length).forEach { annotation ->
        when (annotation.item) {
            MarkyDecoration.CODE -> {
                // mono 13 content box + 2px vertical padding
                val height = INLINE_CODE_FONT_SP.sp.toPx() * MONO_CONTENT_RATIO + 4.dp.toPx()
                forEachLineSegment(layout, annotation.start, annotation.end) { left, right, top, bottom ->
                    val y = (top + bottom - height) / 2
                    drawRoundRect(codeBackground, Offset(left, y), Size(right - left, height), radius)
                }
            }
            MarkyDecoration.HIGHLIGHT -> {
                val outset = 1.dp.toPx()
                forEachLineSegment(layout, annotation.start, annotation.end) { left, right, top, bottom ->
                    val y = (top + bottom - bodyContent) / 2
                    drawRoundRect(
                        highlightBackground,
                        Offset(left - outset, y),
                        Size(right - left + outset * 2, bodyContent),
                        radius,
                    )
                }
            }
        }
    }

    text.getLinkAnnotations(0, text.length).forEach { range ->
        forEachLineSegment(layout, range.start, range.end) { left, right, top, bottom ->
            // linear-gradient covering the bottom 38% of the content box
            val contentBottom = (top + bottom + bodyContent) / 2
            val height = bodyContent * LINK_UNDERLINE_FRACTION
            drawRect(linkUnderline, Offset(left, contentBottom - height), Size(right - left, height))
        }
    }
}

private inline fun forEachLineSegment(
    layout: TextLayoutResult,
    start: Int,
    end: Int,
    draw: (left: Float, right: Float, top: Float, bottom: Float) -> Unit,
) {
    val textLength = layout.layoutInput.text.length
    if (start >= end || start >= textLength) return
    val last = (end - 1).coerceAtMost(textLength - 1)
    val firstLine = layout.getLineForOffset(start)
    val lastLine = layout.getLineForOffset(last)
    for (line in firstLine..lastLine) {
        if (line >= layout.lineCount) break
        val segStart = maxOf(start, layout.getLineStart(line))
        val segEnd = minOf(end, layout.getLineEnd(line, visibleEnd = true))
        if (segStart >= segEnd) continue
        val a = layout.getHorizontalPosition(segStart, usePrimaryDirection = true)
        val b = layout.getHorizontalPosition(segEnd, usePrimaryDirection = true)
        draw(minOf(a, b), maxOf(a, b), layout.getLineTop(line), layout.getLineBottom(line))
    }
}
