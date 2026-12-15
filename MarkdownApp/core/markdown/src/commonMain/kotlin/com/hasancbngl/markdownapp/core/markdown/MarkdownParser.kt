package com.hasancbngl.markdownapp.core.markdown

import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.parser.MarkdownParser as JetBrainsParser

/** Parses note Markdown (GitHub flavour, for checklists) into a [MarkdownDocument]. */
object MarkdownParser {

    private val flavour = GFMFlavourDescriptor()

    fun parse(source: String): MarkdownDocument {
        if (source.isBlank()) return MarkdownDocument(emptyList())
        val root = JetBrainsParser(flavour).buildMarkdownTreeFromString(source)
        return MarkdownDocument(TreeMapper(source).blocks(root))
    }
}

private class TreeMapper(private val source: String) {

    fun blocks(root: ASTNode): List<MdBlock> = root.children.flatMap(::block)

    private fun block(node: ASTNode): List<MdBlock> = when (node.type) {
        MarkdownTokenTypes.EOL, MarkdownTokenTypes.WHITE_SPACE -> emptyList()
        MarkdownElementTypes.PARAGRAPH -> listOf(MdBlock.Paragraph(inlines(node.children)))
        MarkdownElementTypes.ATX_1, MarkdownElementTypes.SETEXT_1 -> heading(node, 1)
        MarkdownElementTypes.ATX_2, MarkdownElementTypes.SETEXT_2 -> heading(node, 2)
        MarkdownElementTypes.ATX_3, MarkdownElementTypes.ATX_4,
        MarkdownElementTypes.ATX_5, MarkdownElementTypes.ATX_6 -> heading(node, 3)
        MarkdownElementTypes.UNORDERED_LIST, MarkdownElementTypes.ORDERED_LIST -> list(node)
        MarkdownElementTypes.BLOCK_QUOTE -> listOf(MdBlock.Quote(quoteInlines(node)))
        MarkdownElementTypes.CODE_FENCE -> listOf(codeFence(node))
        MarkdownElementTypes.CODE_BLOCK -> listOf(MdBlock.CodeBlock(null, indentedCode(node)))
        else -> listOf(sourceParagraph(node))
    }

    private fun sourceParagraph(node: ASTNode) =
        MdBlock.Paragraph(listOf(MdInline.Text(text(node).trimEnd())))

    private fun heading(node: ASTNode, level: Int): List<MdBlock> {
        val content = node.children.firstOrNull {
            it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT
        }
        return listOf(MdBlock.Heading(level, inlines(content?.children.orEmpty()).trimmed()))
    }

    // ---- Lists ----

    private fun list(node: ASTNode): List<MdBlock> {
        val ordered = node.type == MarkdownElementTypes.ORDERED_LIST
        val items = node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }
        val start = items.firstOrNull()?.let(::listNumber) ?: 1

        // Consecutive checklist / plain items form separate groups (designs → renderList).
        val out = mutableListOf<MdBlock>()
        var plain = mutableListOf<ListItem>()
        var checks = mutableListOf<ChecklistItem>()
        var plainStart = start
        var index = 0
        fun flushPlain() {
            if (plain.isEmpty()) return
            out += if (ordered) MdBlock.OrderedList(plainStart, plain) else MdBlock.BulletList(plain)
            plain = mutableListOf()
        }
        fun flushChecks() {
            if (checks.isEmpty()) return
            out += MdBlock.Checklist(checks)
            checks = mutableListOf()
        }
        for (item in items) {
            val box = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }
            val content = itemInlines(item)
            val children = item.children.filter(::isList).flatMap(::flattenItems)
            if (box != null) {
                flushPlain()
                checks += ChecklistItem(
                    checked = text(box).contains('x', ignoreCase = true),
                    inlines = content,
                    checkboxOffset = box.startOffset,
                    children = children,
                )
            } else {
                flushChecks()
                if (plain.isEmpty()) plainStart = start + index
                plain += ListItem(content, children)
            }
            index++
        }
        flushPlain()
        flushChecks()
        return out
    }

    private fun isList(node: ASTNode) =
        node.type == MarkdownElementTypes.UNORDERED_LIST || node.type == MarkdownElementTypes.ORDERED_LIST

    /** Every item of a nested list, at any depth, as one flat level. */
    private fun flattenItems(list: ASTNode): List<List<MdInline>> =
        list.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.flatMap { item ->
            listOf(itemInlines(item)) + item.children.filter(::isList).flatMap(::flattenItems)
        }

    /** The item's own text: its paragraphs (and any other non-list blocks), joined by spaces. */
    private fun itemInlines(item: ASTNode): List<MdInline> {
        val parts = item.children.filter {
            it.type != MarkdownTokenTypes.LIST_BULLET &&
                it.type != MarkdownTokenTypes.LIST_NUMBER &&
                it.type != GFMTokenTypes.CHECK_BOX &&
                it.type != MarkdownTokenTypes.EOL &&
                it.type != MarkdownTokenTypes.WHITE_SPACE &&
                !isList(it)
        }
        return joinParts(parts)
    }

    private fun listNumber(item: ASTNode): Int? = item.children
        .firstOrNull { it.type == MarkdownTokenTypes.LIST_NUMBER }
        ?.let { text(it).trim().trimEnd('.', ')').toIntOrNull() }

    // ---- Quotes and code ----

    private fun quoteInlines(node: ASTNode): List<MdInline> =
        joinParts(node.children.filter { !isQuoteMarker(it) && !isBlank(it) })

    private fun isQuoteMarker(node: ASTNode) = node.type == MarkdownTokenTypes.BLOCK_QUOTE

    private fun joinParts(parts: List<ASTNode>): List<MdInline> {
        val out = mutableListOf<MdInline>()
        parts.forEachIndexed { i, part ->
            if (i > 0) out += MdInline.Text(" ")
            out += when (part.type) {
                MarkdownElementTypes.PARAGRAPH -> inlines(part.children)
                MarkdownElementTypes.BLOCK_QUOTE -> quoteInlines(part)
                else -> listOf(MdInline.Text(text(part).trim()))
            }
        }
        return out.trimmed()
    }

    private fun isBlank(node: ASTNode) =
        node.type == MarkdownTokenTypes.EOL || node.type == MarkdownTokenTypes.WHITE_SPACE

    private fun codeFence(node: ASTNode): MdBlock.CodeBlock {
        val language = node.children.firstOrNull { it.type == MarkdownTokenTypes.FENCE_LANG }
            ?.let { text(it).trim() }?.takeIf { it.isNotEmpty() }
        val content = node.children.filter { it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT }
        val code = if (content.isEmpty()) {
            ""
        } else {
            source.substring(content.first().startOffset, content.last().endOffset)
        }
        return MdBlock.CodeBlock(language, code.withoutCarriageReturns())
    }

    private fun indentedCode(node: ASTNode): String =
        text(node).withoutCarriageReturns().lines().joinToString("\n") { line ->
            when {
                line.startsWith("    ") -> line.drop(4)
                line.startsWith("\t") -> line.drop(1)
                else -> line.trimStart()
            }
        }.trimEnd()

    // ---- Inlines ----

    private fun inlines(nodes: List<ASTNode>): List<MdInline> {
        val out = mutableListOf<MdInline>()
        var afterQuoteMarker = false
        for (node in nodes) {
            val skipSpace = afterQuoteMarker && node.type == MarkdownTokenTypes.WHITE_SPACE
            afterQuoteMarker = isQuoteMarker(node)
            if (skipSpace || afterQuoteMarker) continue
            when (node.type) {
                MarkdownElementTypes.STRONG -> out += MdInline.Bold(inlines(node.children.withoutMarkers(MarkdownTokenTypes.EMPH)))
                MarkdownElementTypes.EMPH -> out += MdInline.Italic(inlines(node.children.withoutMarkers(MarkdownTokenTypes.EMPH)))
                MarkdownElementTypes.CODE_SPAN -> out += MdInline.Code(codeSpan(node))
                MarkdownElementTypes.INLINE_LINK -> out += inlineLink(node)
                MarkdownElementTypes.AUTOLINK -> {
                    val url = text(node).removePrefix("<").removeSuffix(">")
                    out += MdInline.Link(url, listOf(MdInline.Text(url)))
                }
                GFMTokenTypes.GFM_AUTOLINK -> {
                    val url = text(node)
                    out += MdInline.Link(url, listOf(MdInline.Text(url)))
                }
                // A soft line break reads as a space (designs → paragraphs are joined with " ").
                MarkdownTokenTypes.EOL -> out += MdInline.Text(" ")
                else -> out += MdInline.Text(text(node))
            }
        }
        return out.merged()
    }

    private fun codeSpan(node: ASTNode): String {
        val inner = node.children.withoutMarkers(MarkdownTokenTypes.BACKTICK)
        if (inner.isEmpty()) return ""
        return source.substring(inner.first().startOffset, inner.last().endOffset)
            .withoutCarriageReturns()
            .replace('\n', ' ')
    }

    private fun inlineLink(node: ASTNode): MdInline {
        val label = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
        val destination = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
        if (label == null || destination == null) return MdInline.Text(text(node))
        val labelInlines = inlines(
            label.children.filter { it.type != MarkdownTokenTypes.LBRACKET && it.type != MarkdownTokenTypes.RBRACKET },
        )
        val url = text(destination).trim().removePrefix("<").removeSuffix(">")
        return MdInline.Link(url, labelInlines)
    }

    private fun List<ASTNode>.withoutMarkers(marker: IElementType): List<ASTNode> {
        var from = 0
        var to = size
        while (from < to && this[from].type == marker) from++
        while (to > from && this[to - 1].type == marker) to--
        return subList(from, to)
    }

    private fun text(node: ASTNode): String =
        source.substring(node.startOffset, node.endOffset).withoutCarriageReturns()
}

private fun String.withoutCarriageReturns() = replace("\r", "")

/** Joins neighbouring text runs (so the UI gets one span per run). */
private fun List<MdInline>.merged(): List<MdInline> {
    val out = mutableListOf<MdInline>()
    for (inline in this) {
        val last = out.lastOrNull()
        if (inline is MdInline.Text && last is MdInline.Text) {
            out[out.lastIndex] = MdInline.Text(last.text + inline.text)
        } else {
            out += inline
        }
    }
    return out
}

/** Drops leading and trailing whitespace of the run. */
private fun List<MdInline>.trimmed(): List<MdInline> {
    val list = merged().toMutableList()
    (list.firstOrNull() as? MdInline.Text)?.let { first ->
        val t = first.text.trimStart()
        if (t.isEmpty()) list.removeAt(0) else list[0] = MdInline.Text(t)
    }
    (list.lastOrNull() as? MdInline.Text)?.let { last ->
        val t = last.text.trimEnd()
        if (t.isEmpty()) list.removeAt(list.lastIndex) else list[list.lastIndex] = MdInline.Text(t)
    }
    return list
}
