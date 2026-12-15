package com.hasancbngl.markdownapp.core.designsystem.markdown

/** What a highlighted run of raw Markdown is (marky.css → `.raw .mk/.hd/b/i/.cd/.ur`). */
internal enum class RawKind { Syntax, Heading, Bold, Italic, Code, Url }

internal data class RawHighlight(val start: Int, val end: Int, val kind: RawKind)

private val HeadingLine = Regex("""^(#{1,6}\s)(.*)$""")
private val ListMarker = Regex("""^(\s*)(- \[[ xX]]|[-*+]|\d+\.)(\s)""")
private val QuoteMarker = Regex("""^>\s?""")
private val InlineCode = Regex("""`([^`]+)`""")
private val Bold = Regex("""\*\*([^*]+)\*\*""")
private val Italic = Regex("""(^|[^*\w])\*([^*\s][^*]*?)\*(?!\*)""")
private val Link = Regex("""\[([^\]]+)]\(([^)\s]+)\)""")
private const val FENCE = "```"

/**
 * The syntax highlighting of edit mode (designs → `rawHL`), as ranges into [text]:
 * syntax characters dimmed, heading and bold text bold, italic text italic, inline and
 * fenced code in accent, link URLs in ink-2. Ranges never overlap within one kind.
 */
internal fun rawMarkdownHighlights(text: String): List<RawHighlight> {
    val out = mutableListOf<RawHighlight>()
    var inFence = false
    var lineStart = 0
    while (lineStart <= text.length) {
        val newline = text.indexOf('\n', lineStart)
        val lineEnd = if (newline < 0) text.length else newline
        val line = text.substring(lineStart, lineEnd).removeSuffix("\r")
        if (line.startsWith(FENCE)) {
            inFence = !inFence
            out.addRun(lineStart, line.length, RawKind.Syntax)
        } else if (inFence) {
            out.addRun(lineStart, line.length, RawKind.Code)
        } else {
            highlightLine(line, lineStart, out)
        }
        if (newline < 0) break
        lineStart = newline + 1
    }
    return out
}

private fun MutableList<RawHighlight>.addRun(start: Int, length: Int, kind: RawKind) {
    if (length > 0) add(RawHighlight(start, start + length, kind))
}

private fun highlightLine(line: String, offset: Int, out: MutableList<RawHighlight>) {
    // Inline code first; its contents are masked so no other rule applies inside it.
    val masked = StringBuilder(line)
    for (match in InlineCode.findAll(line)) {
        val r = match.range
        out.addRun(offset + r.first, 1, RawKind.Syntax)
        out.addRun(offset + r.first + 1, r.last - r.first - 1, RawKind.Code)
        out.addRun(offset + r.last, 1, RawKind.Syntax)
        for (i in r) masked[i] = ' '
    }

    HeadingLine.find(masked)?.let { match ->
        val marker = match.groups[1]!!.range
        out.addRun(offset + marker.first, marker.last - marker.first + 1, RawKind.Syntax)
        val rest = match.groups[2]!!.range
        if (!rest.isEmpty()) out.addRun(offset + rest.first, rest.last - rest.first + 1, RawKind.Heading)
    }
    ListMarker.find(masked)?.let { match ->
        val marker = match.groups[2]!!.range
        out.addRun(offset + marker.first, marker.last - marker.first + 1, RawKind.Syntax)
    }
    QuoteMarker.find(masked)?.let { match ->
        out.addRun(offset, match.value.length, RawKind.Syntax)
    }

    for (match in Bold.findAll(masked)) {
        val r = match.range
        out.addRun(offset + r.first, 2, RawKind.Syntax)
        out.addRun(offset + r.first + 2, r.last - r.first - 3, RawKind.Bold)
        out.addRun(offset + r.last - 1, 2, RawKind.Syntax)
        for (i in r) masked[i] = ' '
    }
    for (match in Italic.findAll(masked)) {
        val inner = match.groups[2]!!.range
        out.addRun(offset + inner.first - 1, 1, RawKind.Syntax)
        out.addRun(offset + inner.first, inner.last - inner.first + 1, RawKind.Italic)
        out.addRun(offset + inner.last + 1, 1, RawKind.Syntax)
    }
    for (match in Link.findAll(masked)) {
        val r = match.range
        val label = match.groups[1]!!.range
        val url = match.groups[2]!!.range
        out.addRun(offset + r.first, 1, RawKind.Syntax)
        out.addRun(offset + label.last + 1, 2, RawKind.Syntax)
        out.addRun(offset + url.first, url.last - url.first + 1, RawKind.Url)
        out.addRun(offset + r.last, 1, RawKind.Syntax)
    }
}
