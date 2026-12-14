package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

/** The empty-state illustrations (designs/design-system/app.js → ILLUS). */
enum class EmptyIllustration {
    /** No notes yet. */
    Notes,
    /** Search: start typing. */
    Search,
    /** Search: no results. */
    NoResults,
    /** Nothing to preview yet. */
    Preview,
}

/**
 * An empty state (marky.css → `.empty`): a 160 × 120 illustration built only from tokens,
 * a title-m title, a body-m body in ink-2 (use bold spans for emphasis) and an optional
 * [action], typically a small tonal [MarkyButton].
 */
@Composable
fun MarkyEmptyState(
    illustration: EmptyIllustration,
    title: String,
    body: AnnotatedString,
    modifier: Modifier = Modifier,
    action: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmptyIllustrationImage(illustration, colors, Modifier.padding(bottom = 18.dp))
        MarkyText(text = title, style = typography.titleM, textAlign = TextAlign.Center)
        MarkyText(
            text = body,
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            style = typography.bodyM,
            color = colors.ink2,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = action,
            )
        }
    }
}

@Composable
private fun EmptyIllustrationImage(kind: EmptyIllustration, colors: MarkyColors, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(160.dp, 120.dp)) {
        // Draw in the illustration's 160 × 120 viewBox units.
        scale(1.dp.toPx(), pivot = Offset.Zero) {
            when (kind) {
                EmptyIllustration.Notes -> drawNotes(colors)
                EmptyIllustration.Search -> drawSearch(colors)
                EmptyIllustration.NoResults -> drawNoResults(colors)
                EmptyIllustration.Preview -> drawPreview(colors)
            }
        }
    }
}

private fun DrawScope.roundRect(
    x: Float, y: Float, w: Float, h: Float, rx: Float,
    fill: Color? = null,
    stroke: Color? = null,
    strokeWidth: Float = 1.5f,
    dashed: Boolean = false,
    alpha: Float = 1f,
) {
    if (fill != null) {
        drawRoundRect(fill, Offset(x, y), Size(w, h), CornerRadius(rx), alpha = alpha)
    }
    if (stroke != null) {
        drawRoundRect(
            stroke, Offset(x, y), Size(w, h), CornerRadius(rx),
            style = Stroke(
                width = strokeWidth,
                pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(5f, 5f)) else null,
            ),
            alpha = alpha,
        )
    }
}

private fun DrawScope.ring(cx: Float, cy: Float, r: Float, fill: Color, stroke: Color? = null, strokeWidth: Float = 0f) {
    drawCircle(fill, r, Offset(cx, cy))
    if (stroke != null) drawCircle(stroke, r, Offset(cx, cy), style = Stroke(strokeWidth))
}

private fun DrawScope.line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) {
    drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawNotes(c: MarkyColors) {
    rotate(-9f, Offset(62f, 67f)) { roundRect(26f, 24f, 72f, 86f, 14f, fill = c.tintAmber) }
    rotate(8f, Offset(98f, 63f)) { roundRect(62f, 20f, 72f, 86f, 14f, fill = c.tintMint) }
    roundRect(44f, 12f, 72f, 92f, 14f, fill = c.surface, stroke = c.outline)
    roundRect(56f, 28f, 36f, 7f, 3.5f, fill = c.ink)
    roundRect(56f, 44f, 48f, 5f, 2.5f, fill = c.outline)
    roundRect(56f, 56f, 44f, 5f, 2.5f, fill = c.outline)
    roundRect(56f, 68f, 28f, 5f, 2.5f, fill = c.outline)
    ring(118f, 92f, 17f, c.accent)
    line(118f, 85f, 118f, 99f, c.onAccent, 2.6f)
    line(111f, 92f, 125f, 92f, c.onAccent, 2.6f)
}

private fun DrawScope.drawSearch(c: MarkyColors) {
    roundRect(30f, 14f, 76f, 92f, 14f, fill = c.surface, stroke = c.outline)
    roundRect(42f, 30f, 36f, 7f, 3.5f, fill = c.ink)
    roundRect(42f, 46f, 22f, 5f, 2.5f, fill = c.outline)
    roundRect(66f, 45f, 24f, 7f, 2.5f, fill = c.highlight)
    roundRect(42f, 58f, 50f, 5f, 2.5f, fill = c.outline)
    roundRect(42f, 70f, 34f, 5f, 2.5f, fill = c.outline)
    ring(108f, 72f, 19f, c.accentSoft, c.accent, 6f)
    line(122f, 86f, 134f, 98f, c.accent, 8f)
}

private fun DrawScope.drawNoResults(c: MarkyColors) {
    roundRect(30f, 14f, 76f, 92f, 14f, fill = c.surface, stroke = c.outline, dashed = true)
    roundRect(42f, 30f, 36f, 7f, 3.5f, fill = c.outline)
    roundRect(42f, 46f, 48f, 5f, 2.5f, fill = c.outline)
    roundRect(42f, 58f, 40f, 5f, 2.5f, fill = c.outline)
    ring(108f, 72f, 19f, c.surface, c.ink2, 6f)
    line(122f, 86f, 134f, 98f, c.ink2, 8f)
    line(102f, 66f, 114f, 78f, c.ink2, 3f)
    line(114f, 66f, 102f, 78f, c.ink2, 3f)
}

private val PreviewEyePath = PathParser()
    .parsePathString("M106 90s4.5-7 12-7 12 7 12 7-4.5 7-12 7-12-7-12-7z")
    .toPath()

private fun DrawScope.drawPreview(c: MarkyColors) {
    roundRect(40f, 12f, 80f, 96f, 14f, fill = c.surface, stroke = c.outline)
    roundRect(52f, 28f, 40f, 7f, 3.5f, fill = c.outline)
    roundRect(52f, 44f, 56f, 5f, 2.5f, fill = c.outline, alpha = 0.7f)
    roundRect(52f, 56f, 46f, 5f, 2.5f, fill = c.outline, alpha = 0.7f)
    ring(118f, 90f, 18f, c.accentSoft)
    drawPath(PreviewEyePath, c.accent, style = Stroke(width = 2.2f, join = StrokeJoin.Round))
    ring(118f, 90f, 3f, c.accent)
}

@Composable
private fun boldSpan(before: String, bold: String, after: String) = buildAnnotatedString {
    append(before)
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
    append(after)
}

@Preview(name = "No notes", widthDp = 360)
@Composable
private fun EmptyNotesPreview() {
    PreviewBothThemes {
        MarkyEmptyState(
            illustration = EmptyIllustration.Notes,
            title = "No notes yet",
            body = boldSpan("Tap ", "New note", " to start writing, or bring one in from another app."),
        ) {
            MarkyButton(
                text = "Import .md file",
                onClick = {},
                variant = MarkyButtonVariant.Tonal,
                size = MarkyButtonSize.Small,
                icon = MarkyIcons.Import,
            )
        }
    }
}

@Preview(name = "Search: start typing", widthDp = 360)
@Composable
private fun EmptySearchPreview() {
    PreviewBothThemes {
        MarkyEmptyState(
            illustration = EmptyIllustration.Search,
            title = "Search all your notes",
            body = AnnotatedString("Type a word to look through every title and note. Title matches show first."),
        )
    }
}

@Preview(name = "Search: no results", widthDp = 360)
@Composable
private fun EmptyNoResultsPreview() {
    PreviewBothThemes {
        MarkyEmptyState(
            illustration = EmptyIllustration.NoResults,
            title = "No results for “kiwi”",
            body = AnnotatedString("Check the spelling or try a shorter word."),
        )
    }
}

@Preview(name = "Empty preview", widthDp = 360)
@Composable
private fun EmptyPreviewPreview() {
    PreviewBothThemes {
        MarkyEmptyState(
            illustration = EmptyIllustration.Preview,
            title = "Nothing to preview yet",
            body = AnnotatedString("Switch to Edit and write something. Headings, lists and checklists show up here."),
        ) {
            MarkyButton(
                text = "Start writing",
                onClick = {},
                variant = MarkyButtonVariant.Tonal,
                size = MarkyButtonSize.Small,
                icon = MarkyIcons.Edit,
            )
        }
    }
}
