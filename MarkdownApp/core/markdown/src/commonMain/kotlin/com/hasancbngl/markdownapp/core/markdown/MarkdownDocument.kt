package com.hasancbngl.markdownapp.core.markdown

/**
 * A parsed note, reduced to the Markdown nodes the design system can show
 * (designs → "Markdown nodes"). Anything else becomes a [MdBlock.Paragraph] of its source text,
 * so nothing the user typed disappears from preview.
 */
data class MarkdownDocument(val blocks: List<MdBlock>)

sealed interface MdBlock {
    /** [level] is 1..3; deeper ATX levels are folded into 3. */
    data class Heading(val level: Int, val inlines: List<MdInline>) : MdBlock

    data class Paragraph(val inlines: List<MdInline>) : MdBlock

    data class BulletList(val items: List<ListItem>) : MdBlock

    /** Item `i` shows the number `start + i`. */
    data class OrderedList(val start: Int, val items: List<ListItem>) : MdBlock

    data class Checklist(val items: List<ChecklistItem>) : MdBlock

    /** Multi-line quotes are joined into one run of text, as designed. */
    data class Quote(val inlines: List<MdInline>) : MdBlock

    /** Fenced or indented code. [language] is null when the fence names none. */
    data class CodeBlock(val language: String?, val code: String) : MdBlock
}

/** A list item. Nested list levels are flattened into one level of [children] bullets. */
data class ListItem(
    val inlines: List<MdInline>,
    val children: List<List<MdInline>> = emptyList(),
)

/**
 * A checklist row. [checkboxOffset] is the index of the `[` of its `[ ]`/`[x]` marker in the
 * parsed source, for [toggleChecklistItem].
 */
data class ChecklistItem(
    val checked: Boolean,
    val inlines: List<MdInline>,
    val checkboxOffset: Int,
    val children: List<List<MdInline>> = emptyList(),
)

sealed interface MdInline {
    data class Text(val text: String) : MdInline
    data class Bold(val children: List<MdInline>) : MdInline
    data class Italic(val children: List<MdInline>) : MdInline
    data class Code(val text: String) : MdInline
    data class Link(val url: String, val children: List<MdInline>) : MdInline
}
