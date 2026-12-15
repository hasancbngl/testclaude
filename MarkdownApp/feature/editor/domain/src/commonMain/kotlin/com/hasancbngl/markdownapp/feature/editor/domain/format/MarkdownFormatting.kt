package com.hasancbngl.markdownapp.feature.editor.domain.format

/** The formatting toolbar's actions (designs → toolbar), in toolbar order. */
enum class FormatAction { Heading, Bold, Italic, BulletedList, NumberedList, Checklist, Quote, Code, Link }

/** A selection in the note text; [start] == [end] is a caret. Reversed input is normalised. */
data class TextSelection(val start: Int, val end: Int) {
    val min get() = minOf(start, end)
    val max get() = maxOf(start, end)
    val isCollapsed get() = start == end
}

/** The text and selection after applying a format. */
data class TextEdit(val text: String, val selection: TextSelection)

private val BoldRun = Regex("""\*\*([^*\n]+)\*\*""")
private val ItalicRun = Regex("""(^|[^*\w])\*([^*\s][^*\n]*?)\*(?!\*)""")
private val CodeRun = Regex("""`([^`\n]+)`""")
private val LinkRun = Regex("""\[([^\]\n]+)]\(([^)\s]+)\)""")

private val HeadingPrefix = Regex("""^#{1,6}\s+""")
private val ChecklistPrefix = Regex("""^(\s*)[-*+]\s+\[[ xX]]\s+""")
private val BulletPrefix = Regex("""^(\s*)[-*+]\s+(?!\[[ xX]]\s)""")
private val NumberPrefix = Regex("""^(\s*)\d+\.\s+""")
private val AnyListPrefix = Regex("""^(\s*)([-*+]\s+\[[ xX]]\s+|[-*+]\s+|\d+\.\s+)""")
private val QuotePrefix = Regex("""^>\s?""")

private const val TEXT_PLACEHOLDER = "text"
private const val CODE_PLACEHOLDER = "code"
private const val LINK_PLACEHOLDER = "link"
private const val LINK_URL = "https://"
private const val FENCE = "```"

/**
 * The formats the selection already has: it sits inside a bold, italic, code or link run,
 * inside a code fence, or every selected line starts with that block prefix.
 */
fun activeFormats(text: String, selection: TextSelection): Set<FormatAction> {
    val sel = selection.clampedTo(text)
    val active = mutableSetOf<FormatAction>()
    if (inlineRunAround(text, sel, BoldRun) != null) active += FormatAction.Bold
    if (inlineRunAround(text, sel, ItalicRun, group = 2, masks = listOf(BoldRun)) != null) active += FormatAction.Italic
    if (inlineRunAround(text, sel, CodeRun) != null || fenceAround(text, sel) != null) active += FormatAction.Code
    if (inlineRunAround(text, sel, LinkRun, group = 0) != null) active += FormatAction.Link
    val lines = selectedLines(text, sel).map { it.text }
    fun all(prefix: Regex) = lines.all { prefix.containsMatchIn(it) }
    if (all(HeadingPrefix)) active += FormatAction.Heading
    if (all(BulletPrefix)) active += FormatAction.BulletedList
    if (all(NumberPrefix)) active += FormatAction.NumberedList
    if (all(ChecklistPrefix)) active += FormatAction.Checklist
    if (all(QuotePrefix)) active += FormatAction.Quote
    return active
}

/**
 * Applies [action] like typing the Markdown by hand (designs → prototype `applyFmt`):
 * bold/italic wrap the selection (or a "text" placeholder) and select it; block formats
 * prefix every selected line and leave the caret after them; code wraps one line in
 * backticks and anything else in a fence; link inserts `[selection](https://)` with the URL
 * selected. When the selection already has the format, the format is removed instead.
 */
fun applyFormat(text: String, selection: TextSelection, action: FormatAction): TextEdit {
    val sel = selection.clampedTo(text)
    return when (action) {
        FormatAction.Bold -> toggleInline(text, sel, BoldRun, "**")
        FormatAction.Italic -> toggleInline(text, sel, ItalicRun, "*", group = 2, masks = listOf(BoldRun))
        FormatAction.Code -> toggleCode(text, sel)
        FormatAction.Link -> toggleLink(text, sel)
        FormatAction.Heading -> togglePrefix(text, sel, HeadingPrefix) { "## " }
        FormatAction.Quote -> togglePrefix(text, sel, QuotePrefix) { "> " }
        FormatAction.BulletedList -> toggleList(text, sel, BulletPrefix) { "- " }
        FormatAction.NumberedList -> toggleList(text, sel, NumberPrefix) { "${it + 1}. " }
        FormatAction.Checklist -> toggleList(text, sel, ChecklistPrefix) { "- [ ] " }
    }
}

// ---- Inline formats ----

private fun TextSelection.clampedTo(text: String) =
    TextSelection(min.coerceIn(0, text.length), max.coerceIn(0, text.length))

/** The run of [run] on the selection's line whose [group] contains the whole selection. */
private fun inlineRunAround(
    text: String,
    sel: TextSelection,
    run: Regex,
    group: Int = 1,
    masks: List<Regex> = emptyList(),
): MatchResult? {
    val lineStart = text.lastIndexOf('\n', sel.min - 1) + 1
    val lineEnd = text.indexOf('\n', sel.max).let { if (it < 0) text.length else it }
    if (text.substring(sel.min, sel.max).contains('\n')) return null
    var line = text.substring(lineStart, lineEnd)
    for (mask in masks) line = mask.replace(line) { " ".repeat(it.value.length) }
    return run.findAll(line).firstOrNull { match ->
        val range = match.groups[group]!!.range
        val outer = match.range
        val from = sel.min - lineStart
        val to = sel.max - lineStart
        (from >= range.first && to <= range.last + 1) || (from == outer.first && to == outer.last + 1)
    }
}

private fun toggleInline(
    text: String,
    sel: TextSelection,
    run: Regex,
    marker: String,
    group: Int = 1,
    masks: List<Regex> = emptyList(),
): TextEdit {
    val lineStart = text.lastIndexOf('\n', sel.min - 1) + 1
    val match = inlineRunAround(text, sel, run, group, masks)
    if (match != null) {
        val inner = match.groups[group]!!.range
        val innerStart = lineStart + inner.first
        val innerEnd = lineStart + inner.last + 1
        val newText = text.substring(0, innerStart - marker.length) +
            text.substring(innerStart, innerEnd) +
            text.substring(innerEnd + marker.length)
        val start = innerStart - marker.length
        return TextEdit(newText, TextSelection(start, start + (innerEnd - innerStart)))
    }
    return wrap(text, sel, marker, marker, TEXT_PLACEHOLDER)
}

private fun wrap(text: String, sel: TextSelection, before: String, after: String, placeholder: String): TextEdit {
    val inner = text.substring(sel.min, sel.max).ifEmpty { placeholder }
    val newText = text.substring(0, sel.min) + before + inner + after + text.substring(sel.max)
    val start = sel.min + before.length
    return TextEdit(newText, TextSelection(start, start + inner.length))
}

private fun toggleCode(text: String, sel: TextSelection): TextEdit {
    val lineStart = text.lastIndexOf('\n', sel.min - 1) + 1
    inlineRunAround(text, sel, CodeRun)?.let { match ->
        val inner = match.groups[1]!!.range
        val innerStart = lineStart + inner.first
        val innerEnd = lineStart + inner.last + 1
        val newText = text.substring(0, innerStart - 1) + text.substring(innerStart, innerEnd) + text.substring(innerEnd + 1)
        return TextEdit(newText, TextSelection(innerStart - 1, innerEnd - 1))
    }
    fenceAround(text, sel)?.let { fence -> return removeFence(text, sel, fence) }
    val selected = text.substring(sel.min, sel.max)
    return if (selected.isEmpty() || selected.contains('\n')) {
        wrap(text, sel, "$FENCE\n", "\n$FENCE", CODE_PLACEHOLDER)
    } else {
        wrap(text, sel, "`", "`", TEXT_PLACEHOLDER)
    }
}

/** Line ranges (start inclusive, end exclusive, without the newline) of an open fence and its close. */
private data class Fence(val open: IntRange, val close: IntRange?)

private fun lineRanges(text: String): List<IntRange> {
    val ranges = mutableListOf<IntRange>()
    var start = 0
    while (true) {
        val newline = text.indexOf('\n', start)
        val end = if (newline < 0) text.length else newline
        ranges += start until end
        if (newline < 0) return ranges
        start = newline + 1
    }
}

/** The fence whose content lines contain the whole selection (an unclosed fence runs to the end). */
private fun fenceAround(text: String, sel: TextSelection): Fence? {
    var open: IntRange? = null
    for (line in lineRanges(text)) {
        if (!text.substring(line.first, line.last + 1).startsWith(FENCE)) continue
        val o = open
        if (o == null) {
            open = line
            continue
        }
        val contentStart = o.last + 2
        val contentEnd = maxOf(contentStart, line.first - 1)
        if (sel.min >= contentStart && sel.max <= contentEnd) return Fence(o, line)
        open = null
    }
    val o = open ?: return null
    return if (o.last + 2 <= text.length && sel.min >= o.last + 2) Fence(o, null) else null
}

private fun removeFence(text: String, sel: TextSelection, fence: Fence): TextEdit {
    // Remove the closing line (with the newline before it) first, then the opening line and its newline.
    var newText = text
    fence.close?.let { close -> newText = newText.removeRange(close.first - 1, close.last + 1) }
    val openEnd = (fence.open.last + 2).coerceAtMost(newText.length)
    newText = newText.removeRange(fence.open.first, openEnd)
    val removed = openEnd - fence.open.first
    return TextEdit(newText, TextSelection(sel.min - removed, sel.max - removed))
}

private fun toggleLink(text: String, sel: TextSelection): TextEdit {
    val lineStart = text.lastIndexOf('\n', sel.min - 1) + 1
    inlineRunAround(text, sel, LinkRun, group = 0)?.let { match ->
        val label = match.groups[1]!!.value
        val start = lineStart + match.range.first
        val newText = text.substring(0, start) + label + text.substring(lineStart + match.range.last + 1)
        return TextEdit(newText, TextSelection(start, start + label.length))
    }
    val label = text.substring(sel.min, sel.max).ifEmpty { LINK_PLACEHOLDER }
    val newText = text.substring(0, sel.min) + "[$label]($LINK_URL)" + text.substring(sel.max)
    val urlStart = sel.min + label.length + 3
    return TextEdit(newText, TextSelection(urlStart, urlStart + LINK_URL.length))
}

// ---- Block formats ----

private data class Line(val start: Int, val text: String)

/** Every line touched by the selection. */
private fun selectedLines(text: String, sel: TextSelection): List<Line> {
    val blockStart = text.lastIndexOf('\n', sel.min - 1) + 1
    val blockEnd = text.indexOf('\n', sel.max).let { if (it < 0) text.length else it }
    var start = blockStart
    return text.substring(blockStart, blockEnd).split('\n').map { line ->
        Line(start, line).also { start += line.length + 1 }
    }
}

private fun replaceBlock(text: String, sel: TextSelection, transform: (index: Int, line: String) -> String): TextEdit {
    val lines = selectedLines(text, sel)
    val blockStart = lines.first().start
    val blockEnd = lines.last().let { it.start + it.text.length }
    val block = lines.mapIndexed { i, line -> transform(i, line.text) }.joinToString("\n")
    val caret = blockStart + block.length
    return TextEdit(text.substring(0, blockStart) + block + text.substring(blockEnd), TextSelection(caret, caret))
}

private fun togglePrefix(text: String, sel: TextSelection, prefix: Regex, marker: (Int) -> String): TextEdit {
    val removing = selectedLines(text, sel).all { prefix.containsMatchIn(it.text) }
    return replaceBlock(text, sel) { i, line ->
        if (removing) line.replaceFirst(prefix, "") else marker(i) + line
    }
}

/** List formats replace each other's markers instead of stacking (`- 1. item`). */
private fun toggleList(text: String, sel: TextSelection, prefix: Regex, marker: (Int) -> String): TextEdit {
    val removing = selectedLines(text, sel).all { prefix.containsMatchIn(it.text) }
    return replaceBlock(text, sel) { i, line ->
        val indentAndRest = AnyListPrefix.find(line)
        val indent = indentAndRest?.groups?.get(1)?.value.orEmpty()
        val content = if (indentAndRest != null) line.substring(indentAndRest.range.last + 1) else line
        if (removing) indent + content else if (indentAndRest != null) indent + marker(i) + content else marker(i) + line
    }
}
