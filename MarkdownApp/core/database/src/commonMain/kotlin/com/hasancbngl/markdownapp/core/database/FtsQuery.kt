package com.hasancbngl.markdownapp.core.database

/**
 * Turns free text typed by the user into a safe FTS4 `MATCH` expression.
 *
 * The input is split into words the same way the unicode61 tokenizer splits text (letters,
 * digits and combining marks form words; everything else separates them). Each word becomes a
 * quoted prefix term, and terms are ANDed: `"mark down"` → `"mark*" "down*"`. Because only
 * word characters survive, FTS syntax typed by the user (`AND`, `-`, `:`, `"`, `*`, `(`…)
 * is searched literally or dropped, never interpreted.
 */
object FtsQuery {

    /** Returns the MATCH expression, or `null` when the input contains no searchable word. */
    fun from(userInput: String): String? {
        val terms = buildList {
            val word = StringBuilder()
            for (char in userInput) {
                if (char.isWordChar()) {
                    word.append(char)
                } else if (word.isNotEmpty()) {
                    add(word.toString())
                    word.clear()
                }
            }
            if (word.isNotEmpty()) add(word.toString())
        }
        if (terms.isEmpty()) return null
        return terms.joinToString(separator = " ") { "\"$it*\"" }
    }

    private fun Char.isWordChar(): Boolean = isLetterOrDigit() || category in MARK_CATEGORIES

    private val MARK_CATEGORIES = setOf(
        CharCategory.NON_SPACING_MARK,
        CharCategory.COMBINING_SPACING_MARK,
        CharCategory.ENCLOSING_MARK,
    )
}
