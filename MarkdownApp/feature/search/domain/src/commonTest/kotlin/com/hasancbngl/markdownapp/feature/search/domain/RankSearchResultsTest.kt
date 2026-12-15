package com.hasancbngl.markdownapp.feature.search.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import assertk.assertions.startsWith
import com.hasancbngl.markdownapp.core.domain.note.Note
import kotlin.test.Test
import kotlin.time.Instant

class RankSearchResultsTest {

    private val rank = RankSearchResults()
    private val at = Instant.parse("2026-12-15T12:00:00Z")

    private fun note(id: Long, title: String, content: String = "") = Note(id, title, content, false, at, at)

    private fun SearchHit.highlighted(): List<String> = snippetRanges.map { snippet.substring(it.first, it.last + 1) }

    @Test
    fun `title matches come before text matches and each group keeps the given order`() {
        val notes = listOf(
            note(1, "Packing", "for the trip"),
            note(2, "Trip to Lisbon"),
            note(3, "Ideas", "Trip ideas"),
            note(4, "Road trip"),
        )
        val results = rank(notes, "trip")
        assertThat(results.titleMatches.map { it.note.id }).containsExactly(2L, 4L)
        assertThat(results.textMatches.map { it.note.id }).containsExactly(1L, 3L)
    }

    @Test
    fun `a title match needs every word in the title`() {
        val results = rank(listOf(note(1, "Trip", "to Lisbon")), "trip lisbon")
        assertThat(results.titleMatches).isEmpty()
        assertThat(results.textMatches.single().titleRanges).containsExactly(0..3)
    }

    @Test
    fun `a query without words gives no results whatever the notes`() {
        assertThat(rank(listOf(note(1, "!!")), "!!").isEmpty).isTrue()
    }

    @Test
    fun `a match at the very start gives the snippet without an ellipsis`() {
        val hit = rank(listOf(note(1, "x", "Trip day one")), "trip").textMatches.single()
        assertThat(hit.snippet).isEqualTo("Trip day one")
        assertThat(hit.highlighted()).containsExactly("Trip")
    }

    @Test
    fun `a deep match starts about 26 chars before it at a word boundary with an ellipsis`() {
        val text = "Some long intro words that go on and on before the Lisbon part"
        val hit = rank(listOf(note(1, "x", text)), "lisbon").textMatches.single()
        // Match at 51 → start 25 ("t|hat") → snaps past the next space.
        assertThat(hit.snippet).isEqualTo("…go on and on before the Lisbon part")
        assertThat(hit.highlighted()).containsExactly("Lisbon")
    }

    @Test
    fun `the snippet is at most 120 characters plus the ellipsis`() {
        val text = "a ".repeat(30) + "trip " + "b".repeat(300)
        val hit = rank(listOf(note(1, "x", text)), "trip").textMatches.single()
        assertThat(hit.snippet.length).isEqualTo(121)
        assertThat(hit.highlighted()).containsExactly("trip")
    }

    @Test
    fun `a title-only match shows the start of the text with nothing highlighted`() {
        val hit = rank(listOf(note(1, "Trip", "c".repeat(200))), "trip").titleMatches.single()
        assertThat(hit.snippet).isEqualTo("c".repeat(120))
        assertThat(hit.snippetRanges).isEmpty()
    }

    @Test
    fun `the snippet is the plain text and so Markdown syntax is gone before cutting`() {
        val hit = rank(listOf(note(1, "x", "## Packing\n- [x] **Passport** for the [trip](https://a.b)")), "trip")
            .textMatches.single()
        // Plain text is "Packing · Passport for the trip"; the match at 27 starts the cut at 1.
        assertThat(hit.snippet).isEqualTo("…· Passport for the trip")
        assertThat(hit.highlighted()).containsExactly("trip")
    }

    @Test
    fun `a match only in the raw Markdown still lists the note and with the start as snippet`() {
        // The database also searches link targets, which plain text drops.
        val hit = rank(listOf(note(1, "x", "See [the site](https://trip.example)")), "trip").textMatches.single()
        assertThat(hit.snippet).isEqualTo("See the site")
        assertThat(hit.snippetRanges).isEmpty()
    }

    @Test
    fun `the snippet never splits an emoji at either end`() {
        val emoji = "👍🏽"
        // The start (match - 26) lands inside an emoji pair, and so does the 120-char end.
        val text = "x".repeat(3) + emoji.repeat(6) + " trip " + emoji.repeat(60)
        val hit = rank(listOf(note(1, "x", text)), "trip").textMatches.single()
        val body = hit.snippet.removePrefix("…")
        assertThat(body.first().isLowSurrogate()).isEqualTo(false)
        assertThat(body.last().isHighSurrogate()).isEqualTo(false)
        assertThat(hit.highlighted()).containsExactly("trip")
    }

    @Test
    fun `every match inside the snippet is highlighted and those past the end are not`() {
        val text = "trip " + "y".repeat(130) + " trip"
        val hit = rank(listOf(note(1, "x", text)), "trip").textMatches.single()
        assertThat(hit.snippet).startsWith("trip ")
        assertThat(hit.snippetRanges).containsExactly(0..3)
    }
}
