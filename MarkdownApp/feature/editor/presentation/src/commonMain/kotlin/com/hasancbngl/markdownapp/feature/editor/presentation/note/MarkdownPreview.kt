package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownBlock
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownBulletItem
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownChecklist
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownChecklistItem
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownCodeBlock
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownHeading
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownInlineStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownList
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownNumberedItem
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownParagraph
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownQuote
import com.hasancbngl.markdownapp.core.designsystem.markdown.appendInlineCode
import com.hasancbngl.markdownapp.core.designsystem.markdown.appendLink
import com.hasancbngl.markdownapp.core.designsystem.markdown.markdownBlockGap
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.markdown.MarkdownDocument
import com.hasancbngl.markdownapp.core.markdown.MdBlock
import com.hasancbngl.markdownapp.core.markdown.MdInline

/** Which designed node (and so which vertical margins) a parsed block uses. */
internal fun MdBlock.designBlock(): MarkdownBlock = when (this) {
    is MdBlock.Heading -> when (level) {
        1 -> MarkdownBlock.Heading1
        2 -> MarkdownBlock.Heading2
        else -> MarkdownBlock.Heading3
    }
    is MdBlock.Paragraph -> MarkdownBlock.Paragraph
    is MdBlock.BulletList, is MdBlock.OrderedList -> MarkdownBlock.List
    is MdBlock.Checklist -> MarkdownBlock.Checklist
    is MdBlock.Quote -> MarkdownBlock.Quote
    is MdBlock.CodeBlock -> MarkdownBlock.CodeBlock
}

/**
 * A note rendered for reading, built only from the design's Markdown nodes. Ticking a
 * checklist item reports its marker offset; links open in the browser through their
 * `LinkAnnotation.Url`.
 */
@Composable
internal fun MarkdownPreview(
    document: MarkdownDocument,
    onChecklistToggle: (checkboxOffset: Int) -> Unit,
    onCopyCode: (code: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val styles = MarkyTheme.markdown
    Column(modifier = modifier.fillMaxWidth()) {
        var previous: MarkdownBlock? = null
        document.blocks.forEach { block ->
            val kind = block.designBlock()
            val gap = markdownBlockGap(previous, kind)
            if (previous != null) Spacer(Modifier.height(gap))
            previous = kind
            PreviewBlock(block, styles, onChecklistToggle, onCopyCode)
        }
    }
}

@Composable
private fun PreviewBlock(
    block: MdBlock,
    styles: MarkdownInlineStyles,
    onChecklistToggle: (Int) -> Unit,
    onCopyCode: (String) -> Unit,
) {
    when (block) {
        is MdBlock.Heading -> MarkdownHeading(text = inlineText(block.inlines, styles), level = block.level)
        is MdBlock.Paragraph -> MarkdownParagraph(text = inlineText(block.inlines, styles))
        is MdBlock.Quote -> MarkdownQuote(text = inlineText(block.inlines, styles))
        is MdBlock.CodeBlock -> MarkdownCodeBlock(
            code = block.code,
            language = block.language,
            onCopyClick = { onCopyCode(block.code) },
        )
        is MdBlock.BulletList -> MarkdownList {
            block.items.forEach { item ->
                MarkdownBulletItem(
                    text = inlineText(item.inlines, styles),
                    children = nestedBullets(item.children, styles),
                )
            }
        }
        is MdBlock.OrderedList -> MarkdownList {
            block.items.forEachIndexed { index, item ->
                MarkdownNumberedItem(
                    number = block.start + index,
                    text = inlineText(item.inlines, styles),
                    children = nestedBullets(item.children, styles),
                )
            }
        }
        is MdBlock.Checklist -> MarkdownChecklist {
            block.items.forEachIndexed { index, item ->
                MarkdownChecklistItem(
                    text = inlineText(item.inlines, styles),
                    checked = item.checked,
                    onCheckedChange = { onChecklistToggle(item.checkboxOffset) },
                    showDivider = index != block.items.lastIndex,
                    children = nestedBullets(item.children, styles),
                )
            }
        }
    }
}

private fun nestedBullets(
    children: List<List<MdInline>>,
    styles: MarkdownInlineStyles,
): (@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit)? {
    if (children.isEmpty()) return null
    return {
        children.forEach { child -> MarkdownBulletItem(text = inlineText(child, styles), nested = true) }
    }
}

@Composable
private fun inlineText(inlines: List<MdInline>, styles: MarkdownInlineStyles): AnnotatedString =
    remember(inlines, styles) { buildInlines(inlines, styles) }

internal fun buildInlines(inlines: List<MdInline>, styles: MarkdownInlineStyles): AnnotatedString =
    buildAnnotatedString { appendInlines(inlines, styles) }

private fun AnnotatedString.Builder.appendInlines(inlines: List<MdInline>, styles: MarkdownInlineStyles) {
    for (inline in inlines) {
        when (inline) {
            is MdInline.Text -> append(inline.text)
            is MdInline.Bold -> withStyle(styles.bold) { appendInlines(inline.children, styles) }
            is MdInline.Italic -> withStyle(styles.italic) { appendInlines(inline.children, styles) }
            is MdInline.Code -> appendInlineCode(inline.text, styles)
            is MdInline.Link -> appendLink(inline.url, styles) { appendInlines(inline.children, styles) }
        }
    }
}
