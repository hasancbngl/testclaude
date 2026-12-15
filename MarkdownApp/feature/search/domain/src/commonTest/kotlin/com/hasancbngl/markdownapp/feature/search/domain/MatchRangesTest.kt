package com.hasancbngl.markdownapp.feature.search.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class MatchRangesTest {

    @Test
    fun `a term matches at the start of every word and ignoring case`() {
        assertThat(matchRanges("Trip to Lisbon. TRIPS tripod", listOf("trip"))).containsExactly(0..3, 16..19, 22..25)
    }

    @Test
    fun `a term inside a word is not a match and like the database prefix search`() {
        assertThat(matchRanges("Lisbon airstrip", listOf("bon", "strip"))).isEmpty()
    }

    @Test
    fun `the longest term wins where two start the same word`() {
        assertThat(matchRanges("Lisbon", listOf("li", "lisb"))).containsExactly(0..3)
    }

    @Test
    fun `a word after an emoji or punctuation counts as a word start`() {
        val text = "👍🏽trip (trip)"
        assertThat(matchRanges(text, listOf("trip"))).containsExactly(4..7, 10..13)
        assertThat(text.substring(4, 8)).isEqualTo("trip")
    }

    @Test
    fun `non-ASCII text matches case-insensitively without shifting indices`() {
        // "İ".lowercase() is two chars; matching char by char keeps ranges on the original text.
        val text = "İstanbul Ölçü"
        assertThat(matchRanges(text, listOf("öl"))).containsExactly(9..10)
        assertThat(matchRanges("ÇAY", searchTerms("çay"))).containsExactly(0..2)
    }

    @Test
    fun `no terms or no text give no ranges`() {
        assertThat(matchRanges("anything", emptyList())).isEmpty()
        assertThat(matchRanges("", listOf("a"))).isEmpty()
    }

    @Test
    fun `a term longer than what is left of the text does not match`() {
        assertThat(matchRanges("Lis", listOf("lisbon"))).isEmpty()
    }

    @Test
    fun `containsAll needs every term somewhere`() {
        assertThat(containsAll("Trip to Lisbon", listOf("lis", "tri"))).isTrue()
        assertThat(containsAll("Trip to Lisbon", listOf("lis", "porto"))).isFalse()
    }
}
