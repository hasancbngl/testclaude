package com.hasancbngl.markdownapp.core.markdown

private val ListItemPrefix = Regex("""^\s*([-*+]|\d+\.)\s+(\[( |x|X)]\s+)?""")
private val ListItemLine = Regex("""^\s*([-*+]|\d+\.)\s+.*$""")
private val HeadingLine = Regex("""^#{1,6}\s""")
private val HeadingPrefix = Regex("""^#{1,6}\s+""")
private val QuotePrefix = Regex("""^>\s?""")
private val Link = Regex("""\[([^\]]+)]\([^)]+\)""")
private val InlineSyntax = Regex("""[*_`]""")
private const val FENCE = "```"

/**
 * The note text with the Markdown syntax stripped, for note cards and search snippets
 * (designs → `plain()`). Headings and list items are separated by " · ", other lines by a
 * space. Code inside fences is kept (trimmed); the fences themselves are dropped.
 */
fun plainText(source: String): String {
    val segments = mutableListOf<Pair<String, Boolean>>()
    var fence = false
    for (rawLine in source.lineSequence()) {
        val line = rawLine.removeSuffix("\r")
        if (line.startsWith(FENCE)) {
            fence = !fence
            continue
        }
        if (line.isBlank()) continue
        val isItem = !fence && (ListItemLine.matches(line) || HeadingLine.containsMatchIn(line))
        val text = if (fence) {
            line.trim()
        } else {
            line.replaceFirst(HeadingPrefix, "")
                .replaceFirst(ListItemPrefix, "")
                .replaceFirst(QuotePrefix, "")
                .replace(Link, "$1")
                .replace(InlineSyntax, "")
                .trim()
        }
        if (text.isNotEmpty()) segments += text to isItem
    }
    return buildString {
        segments.forEachIndexed { i, (text, isItem) ->
            if (i > 0) append(if (isItem || segments[i - 1].second) " · " else " ")
            append(text)
        }
    }
}
