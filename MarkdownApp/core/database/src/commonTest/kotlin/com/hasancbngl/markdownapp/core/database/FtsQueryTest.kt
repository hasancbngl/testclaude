package com.hasancbngl.markdownapp.core.database

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class FtsQueryTest {

    @Test
    fun `input without any word yields null`() {
        listOf("", "   ", "\n\t", "***", "- \" : ( ) ^", "😀👨‍👩‍👧‍👦", "​", "\u0000").forEach { input ->
            assertThat(FtsQuery.from(input), name = "input=\"$input\"").isNull()
        }
    }

    @Test
    fun `a single word becomes a quoted prefix term`() {
        assertThat(FtsQuery.from("markdown")).isEqualTo("\"markdown*\"")
    }

    @Test
    fun `surrounding whitespace and Markdown syntax are not part of a term`() {
        assertThat(FtsQuery.from("  **bold**  ")).isEqualTo("\"bold*\"")
    }

    @Test
    fun `several words become ANDed prefix terms in input order`() {
        assertThat(FtsQuery.from("shopping\tlist,\nweekly"))
            .isEqualTo("\"shopping*\" \"list*\" \"weekly*\"")
    }

    @Test
    fun `FTS operator keywords are searched literally`() {
        assertThat(FtsQuery.from("cats AND dogs NOT NEAR OR"))
            .isEqualTo("\"cats*\" \"AND*\" \"dogs*\" \"NOT*\" \"NEAR*\" \"OR*\"")
    }

    @Test
    fun `quotes and column filters and wildcards cannot escape the term`() {
        assertThat(FtsQuery.from("a\" OR title:b* -c"))
            .isEqualTo("\"a*\" \"OR*\" \"title*\" \"b*\" \"c*\"")
    }

    @Test
    fun `non-Latin letters are kept as typed`() {
        listOf("İstanbul", "ığdır", "Привет", "笔记", "مرحبا").forEach { word ->
            assertThat(FtsQuery.from(word), name = "word=\"$word\"").isEqualTo("\"$word*\"")
        }
    }

    @Test
    fun `combining marks stay inside their word`() {
        listOf("café", "हिन्दी").forEach { word ->
            assertThat(FtsQuery.from(word), name = "word=\"$word\"").isEqualTo("\"$word*\"")
        }
    }

    @Test
    fun `emoji and zero-width spaces and underscores separate words`() {
        assertThat(FtsQuery.from("to👍🏽do​list_v2"))
            .isEqualTo("\"to*\" \"do*\" \"list*\" \"v2*\"")
    }

    @Test
    fun `numbers split on decimal points like the tokenizer does`() {
        assertThat(FtsQuery.from("v1.5")).isEqualTo("\"v1*\" \"5*\"")
    }
}
