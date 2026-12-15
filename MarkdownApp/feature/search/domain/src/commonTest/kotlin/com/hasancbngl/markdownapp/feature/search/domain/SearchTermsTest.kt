package com.hasancbngl.markdownapp.feature.search.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import kotlin.test.Test

class SearchTermsTest {

    @Test
    fun `words are split on anything that is not a letter digit or mark and lowercased`() {
        assertThat(searchTerms("  Trip-to LISBON_2026! ")).containsExactly("trip", "to", "lisbon", "2026")
    }

    @Test
    fun `input without a word gives no terms`() {
        listOf("", "   ", "\n\t", "!!", "\"*\"", "👍🏽", "-- ( ) :").forEach { query ->
            assertThat(searchTerms(query), name = "query=\"$query\"").isEmpty()
        }
    }

    @Test
    fun `FTS syntax is just separators and words`() {
        assertThat(searchTerms("NOT a OR b* \"c\" col:d")).containsExactly("not", "a", "or", "b", "c", "col", "d")
    }

    @Test
    fun `a combining accent stays inside its word`() {
        assertThat(searchTerms("Café au lait")).containsExactly("café", "au", "lait")
    }

    @Test
    fun `emoji separate words like the tokenizer`() {
        assertThat(searchTerms("coffee☕beans")).containsExactly("coffee", "beans")
    }
}
