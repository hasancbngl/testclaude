package com.hasancbngl.markdownapp.core.designsystem.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyCheckbox
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyText
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_code_copied
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_code_copy
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_code_language_fallback
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyRadius
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Block-level Markdown nodes and their vertical margins (marky.css → `.md`).
 * Stack blocks in a Column and put [markdownBlockGap] between them: CSS margins collapse,
 * so the gap is the larger of the two neighbouring margins.
 */
enum class MarkdownBlock(val marginTop: Dp, val marginBottom: Dp) {
    Heading1(22.dp, 8.dp),
    Heading2(22.dp, 6.dp),
    Heading3(18.dp, 4.dp),
    Paragraph(8.dp, 8.dp),
    List(8.dp, 8.dp),
    Checklist(10.dp, 10.dp),
    Quote(14.dp, 14.dp),
    CodeBlock(14.dp, 14.dp),
}

/** The space between two stacked blocks. The first block ([previous] = null) gets none. */
fun markdownBlockGap(previous: MarkdownBlock?, next: MarkdownBlock): Dp =
    if (previous == null) 0.dp else maxOf(previous.marginBottom, next.marginTop)

private val ListItemGap = 6.dp

/** H1 (headline), H2 (title-m) or H3 (title-s in accent). Deeper levels render as H3. */
@Composable
fun MarkdownHeading(
    text: AnnotatedString,
    level: Int,
    modifier: Modifier = Modifier,
) {
    val typography = MarkyTheme.typography
    val colors = MarkyTheme.colors
    val (style, color) = when (level) {
        1 -> typography.headline to colors.ink
        2 -> typography.titleM to colors.ink
        else -> typography.titleS to colors.accent
    }
    MarkyText(text = text, modifier = modifier, style = style, color = color)
}

/** A paragraph in body-l. */
@Composable
fun MarkdownParagraph(text: AnnotatedString, modifier: Modifier = Modifier) {
    MarkyText(text = text, modifier = modifier, style = MarkyTheme.typography.bodyL)
}

/** A bulleted or numbered list: items stacked 6 apart. */
@Composable
fun MarkdownList(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ListItemGap), content = content)
}

/**
 * A bulleted item: a 6 accent dot, or a ring when [nested]. Nested items go in [children].
 */
@Composable
fun MarkdownBulletItem(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    nested: Boolean = false,
    children: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val accent = MarkyTheme.colors.accent
    ListItemLayout(
        indent = 22.dp,
        marker = {
            Box(
                Modifier
                    .padding(start = 6.dp, top = 10.dp)
                    .size(6.dp)
                    .then(
                        if (nested) Modifier.border(1.5.dp, accent, MarkyShapes.full)
                        else Modifier.background(accent, MarkyShapes.full),
                    ),
            )
        },
        text = text,
        modifier = modifier,
        children = children,
    )
}

/** A numbered item with a 22 accent-soft badge. Nested (bulleted) items go in [children]. */
@Composable
fun MarkdownNumberedItem(
    number: Int,
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    children: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = MarkyTheme.colors
    val badgeStyle = MarkyTheme.typography.labelS.copy(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    )
    ListItemLayout(
        indent = 32.dp,
        marker = {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
                    .background(colors.accentSoft, MarkyShapes.full),
                contentAlignment = Alignment.Center,
            ) {
                MarkyText(
                    text = number.toString(),
                    style = badgeStyle,
                    color = colors.onAccentSoft,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        },
        text = text,
        modifier = modifier,
        children = children,
    )
}

@Composable
private fun ListItemLayout(
    indent: Dp,
    marker: @Composable () -> Unit,
    text: AnnotatedString,
    modifier: Modifier,
    children: (@Composable ColumnScope.() -> Unit)?,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        marker()
        Column(modifier = Modifier.padding(start = indent)) {
            MarkdownParagraph(text = text)
            if (children != null) {
                Column(
                    modifier = Modifier.padding(top = ListItemGap),
                    verticalArrangement = Arrangement.spacedBy(ListItemGap),
                    content = children,
                )
            }
        }
    }
}

/** A checklist: its items grouped on a surface card with outline dividers. */
@Composable
fun MarkdownChecklist(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MarkyTheme.colors
    val shape = MarkyShapes.lg
    Column(
        modifier = modifier
            .markyElevation(MarkyElevation.E1, shape, colors)
            .fillMaxWidth()
            .background(colors.surface, shape)
            .padding(horizontal = 14.dp, vertical = 2.dp),
        content = content,
    )
}

/**
 * A checklist row: tickable checkbox and text; done items are ink-2 and struck through.
 * Pass `showDivider = false` for the last item. Nested bullets go in [children].
 */
@Composable
fun MarkdownChecklistItem(
    text: AnnotatedString,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    children: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = MarkyTheme.colors
    val outline = colors.outline
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (showDivider) {
                        val stroke = 1.dp.toPx()
                        drawRect(outline, Offset(0f, size.height - stroke), Size(size.width, stroke))
                    }
                }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MarkyCheckbox(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.padding(top = 1.dp))
            MarkyText(
                text = text,
                modifier = Modifier.weight(1f),
                style = MarkyTheme.typography.bodyL,
                color = if (checked) colors.ink2 else colors.ink,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
            )
        }
        if (children != null) {
            // marky.css → `.md-chk + ul { margin: -4px 0 6px 36px }`
            Column(
                modifier = Modifier.padding(start = 36.dp, bottom = 6.dp).offset(y = (-4).dp),
                verticalArrangement = Arrangement.spacedBy(ListItemGap),
                content = children,
            )
        }
    }
}

private val QuoteShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = MarkyRadius.lg,
    bottomEnd = MarkyRadius.lg,
    bottomStart = 4.dp,
)

/** A block quote: accent-soft fill with a 4 accent bar, SemiBold text. */
@Composable
fun MarkdownQuote(text: AnnotatedString, modifier: Modifier = Modifier) {
    val colors = MarkyTheme.colors
    val bar = colors.accent
    MarkyText(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.accentSoft, QuoteShape)
            .drawBehind {
                drawRect(bar, Offset.Zero, Size(4.dp.toPx(), size.height))
            }
            .padding(start = 20.dp, top = 12.dp, end = 16.dp, bottom = 12.dp),
        style = MarkyTheme.typography.bodyL.copy(fontWeight = FontWeight.SemiBold),
    )
}

/**
 * A fenced code block: code-bg in both themes, language label, mono-s text that scrolls
 * sideways, and the Copy chip. Copying to the clipboard is up to [onCopyClick].
 */
@Composable
fun MarkdownCodeBlock(
    code: String,
    language: String?,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.codeBg, MarkyShapes.lg)
            .padding(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarkyText(
                text = language?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.ds_code_language_fallback),
                style = typography.labelS,
                color = colors.codeMuted,
                maxLines = 1,
            )
            CopyChip(onClick = onCopyClick)
        }
        MarkyText(
            text = code,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            style = typography.monoS,
            color = colors.codeInk,
            softWrap = false,
        )
    }
}

private const val COPIED_FEEDBACK_MS = 1_200L

@Composable
private fun CopyChip(onClick: () -> Unit) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    // Purely visual feedback (designs → prototype `copy`): "Copied" for 1.2 s after a tap.
    var copiedAt by remember { mutableIntStateOf(0) }
    LaunchedEffect(copiedAt) {
        if (copiedAt > 0) {
            delay(COPIED_FEEDBACK_MS)
            copiedAt = 0
        }
    }
    Surface(
        onClick = {
            onClick()
            copiedAt++
        },
        shape = MarkyShapes.full,
        color = colors.codeChip,
        contentColor = colors.codeAccent,
        interactionSource = interactionSource,
    ) {
        MarkyText(
            text = stringResource(if (copiedAt > 0) Res.string.ds_code_copied else Res.string.ds_code_copy),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = TextStyle(
                fontFamily = MarkyTheme.typography.labelS.fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
            ),
            color = colors.codeAccent,
            maxLines = 1,
        )
    }
}
