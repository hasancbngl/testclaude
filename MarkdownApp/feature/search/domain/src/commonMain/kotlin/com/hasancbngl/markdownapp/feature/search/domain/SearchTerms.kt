package com.hasancbngl.markdownapp.feature.search.domain

/**
 * The words of a search query, lowercased. Words are split exactly like the database's FTS
 * query (`core/database/FtsQuery.kt`) and its unicode61 tokenizer: letters, digits and combining
 * marks form words, everything else separates them. Text without any word yields no terms,
 * and the screen then shows "start typing".
 */
fun searchTerms(query: String): List<String> = buildList {
    val word = StringBuilder()
    for (char in query) {
        if (char.isWordChar()) {
            word.append(char.lowercaseChar())
        } else if (word.isNotEmpty()) {
            add(word.toString())
            word.clear()
        }
    }
    if (word.isNotEmpty()) add(word.toString())
}

/**
 * Where [terms] match in [text]: each term counts where a word of [text] starts with it,
 * ignoring case, which is the database's prefix matching ("lis" finds "Lisbon", "bon" doesn't).
 * At each word start the longest matching term wins. Ranges are in [text]'s own indices.
 */
fun matchRanges(text: String, terms: List<String>): List<IntRange> {
    if (terms.isEmpty()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    for (start in text.indices) {
        if (!text[start].isWordChar() || (start > 0 && text[start - 1].isWordChar())) continue
        val longest = terms.filter { text.startsWithAt(start, it) }.maxOfOrNull { it.length } ?: continue
        ranges += start until start + longest
    }
    return ranges
}

/** True when every one of [terms] matches somewhere in [text]. */
internal fun containsAll(text: String, terms: List<String>): Boolean =
    terms.all { term -> matchRanges(text, listOf(term)).isNotEmpty() }

/** Case-insensitive, char by char, so indices in [this] never shift (unlike String.lowercase). */
private fun String.startsWithAt(index: Int, lowercaseTerm: String): Boolean {
    if (index + lowercaseTerm.length > length) return false
    for (i in lowercaseTerm.indices) {
        if (this[index + i].lowercaseChar() != lowercaseTerm[i]) return false
    }
    return true
}

private fun Char.isWordChar(): Boolean = isLetterOrDigit() || category in MARK_CATEGORIES

private val MARK_CATEGORIES = setOf(
    CharCategory.NON_SPACING_MARK,
    CharCategory.COMBINING_SPACING_MARK,
    CharCategory.ENCLOSING_MARK,
)
