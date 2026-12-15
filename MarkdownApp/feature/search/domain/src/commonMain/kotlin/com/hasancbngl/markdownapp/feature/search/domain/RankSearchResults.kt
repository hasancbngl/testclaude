package com.hasancbngl.markdownapp.feature.search.domain

import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.markdown.plainText

/** A note found by a search, with where its title and its snippet match. */
data class SearchHit(
    val note: Note,
    val titleRanges: List<IntRange>,
    val snippet: String,
    val snippetRanges: List<IntRange>,
)

/** Title matches rank above text matches (spec → Search). */
data class SearchResults(
    val titleMatches: List<SearchHit>,
    val textMatches: List<SearchHit>,
) {
    val isEmpty: Boolean get() = titleMatches.isEmpty() && textMatches.isEmpty()
}

/**
 * Groups the notes the database matched for [query] (designs → `search()`, `snippet()`):
 * - a **title match** has every query word in its title; every other note is a **text match**;
 * - both groups keep the given order (the database returns newest edit first);
 * - the snippet is the note's plain text, starting about [LEAD] characters before the first
 *   match at a word boundary with a leading "…", and is at most [LENGTH] characters long.
 *   Without a match in the text it is the start of the text.
 */
class RankSearchResults {

    operator fun invoke(notes: List<Note>, query: String): SearchResults {
        val terms = searchTerms(query)
        if (terms.isEmpty()) return SearchResults(emptyList(), emptyList())
        val (byTitle, byText) = notes.partition { containsAll(it.title, terms) }
        return SearchResults(
            titleMatches = byTitle.map { it.toHit(terms) },
            textMatches = byText.map { it.toHit(terms) },
        )
    }

    private fun Note.toHit(terms: List<String>): SearchHit {
        val plain = plainText(content)
        val matches = matchRanges(plain, terms)
        val first = matches.firstOrNull()?.first
        val start = if (first == null) 0 else snippetStart(plain, first)
        val end = snippetEnd(plain, start)
        val prefix = if (start > 0) ELLIPSIS else ""
        val shift = prefix.length - start
        return SearchHit(
            note = this,
            titleRanges = matchRanges(title, terms),
            snippet = prefix + plain.substring(start, end),
            snippetRanges = matches
                .filter { it.first < end && it.last >= start }
                .map { maxOf(it.first, start) + shift..minOf(it.last, end - 1) + shift },
        )
    }

    private fun snippetStart(text: String, match: Int): Int {
        var start = maxOf(0, match - LEAD)
        if (start > 0) {
            val space = text.indexOf(' ', start)
            if (space in start until match) start = space + 1
        }
        // Never begin in the middle of an emoji.
        if (start in 1 until text.length && text[start].isLowSurrogate()) start--
        return start
    }

    private fun snippetEnd(text: String, start: Int): Int {
        var end = minOf(text.length, start + LENGTH)
        if (end < text.length && text[end - 1].isHighSurrogate()) end--
        return end
    }

    companion object {
        const val LEAD = 26
        const val LENGTH = 120
        const val ELLIPSIS = "…"
    }
}
