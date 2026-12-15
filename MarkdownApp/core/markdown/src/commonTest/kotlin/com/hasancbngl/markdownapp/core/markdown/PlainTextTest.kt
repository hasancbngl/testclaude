package com.hasancbngl.markdownapp.core.markdown

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PlainTextTest {

    @Test
    fun `blank notes have no preview`() {
        listOf("", "  ", "\n\n", "```\n```").forEach { source ->
            assertThat(plainText(source), name = "source=\"$source\"").isEqualTo("")
        }
    }

    @Test
    fun `list items are joined with a middle dot and markers are stripped`() {
        assertThat(plainText("- [ ] Call the landlord\n- [x] Buy coffee filters\n1. Book dentist\n* star"))
            .isEqualTo("Call the landlord · Buy coffee filters · Book dentist · star")
    }

    @Test
    fun `headings separate like list items while paragraph lines join with a space`() {
        assertThat(plainText("A plant reminder\nthat checks weather.\n\n## Other ideas\n- Recipe scaler"))
            .isEqualTo("A plant reminder that checks weather. · Other ideas · Recipe scaler")
    }

    @Test
    fun `inline syntax and quotes and link targets are removed`() {
        assertThat(plainText("> **Attention** is *rare*, see `x` and [the book](https://a.b)"))
            .isEqualTo("Attention is rare, see x and the book")
    }

    @Test
    fun `code fence lines are kept trimmed without the fences`() {
        assertThat(plainText("Intro\n```kotlin\n   fun greet() = 1\n```")).isEqualTo("Intro fun greet() = 1")
    }

    @Test
    fun `windows line endings and emoji survive`() {
        assertThat(plainText("- 🧴 Sunscreen\r\n- 👨‍👩‍👧‍👦 Family\r\n")).isEqualTo("🧴 Sunscreen · 👨‍👩‍👧‍👦 Family")
    }
}
