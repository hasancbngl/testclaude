package com.hasancbngl.markdownapp.core.designsystem

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import androidx.compose.ui.text.AnnotatedString
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkyDecoration
import com.hasancbngl.markdownapp.core.designsystem.markdown.highlightMatches
import com.hasancbngl.markdownapp.core.designsystem.markdown.markdownInlineStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.normalizeRanges
import com.hasancbngl.markdownapp.core.designsystem.theme.LightMarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.markyTypography
import androidx.compose.ui.text.font.FontFamily
import kotlin.test.Test

class HighlightMatchesTest {

    private val styles = markdownInlineStyles(LightMarkyColors, markyTypography(FontFamily.SansSerif, FontFamily.Monospace))

    /** The visible text: highlight padding placeholders are zero-width alternate text. */
    private fun AnnotatedString.visibleText() = text.replace(MarkyDecoration.PAD_ALT_TEXT, "")

    /** The highlighted runs, with their padding placeholders removed. */
    private fun AnnotatedString.highlighted(): List<String> =
        getStringAnnotations(MarkyDecoration.TAG, 0, length)
            .filter { it.item == MarkyDecoration.HIGHLIGHT }
            .map { text.substring(it.start, it.end).replace(MarkyDecoration.PAD_ALT_TEXT, "") }

    @Test
    fun `no matches leaves the text unannotated`() {
        val result = highlightMatches("Trip to Lisbon", emptyList(), styles)
        assertThat(result.visibleText()).isEqualTo("Trip to Lisbon")
        assertThat(result.highlighted()).isEmpty()
    }

    @Test
    fun `highlights the matched run and keeps the text around it intact`() {
        val result = highlightMatches("Trip to Lisbon", listOf(8..13), styles)
        assertThat(result.visibleText()).isEqualTo("Trip to Lisbon")
        assertThat(result.highlighted()).containsExactly("Lisbon")
    }

    @Test
    fun `highlights every match in order`() {
        val result = highlightMatches("list, a list, lists", listOf(14..17, 0..3, 8..11), styles)
        assertThat(result.highlighted()).containsExactly("list", "list", "list")
        assertThat(result.visibleText()).isEqualTo("list, a list, lists")
    }

    @Test
    fun `empty text with ranges does not crash`() {
        val result = highlightMatches("", listOf(0..3), styles)
        assertThat(result.visibleText()).isEqualTo("")
        assertThat(result.highlighted()).isEmpty()
    }

    @Test
    fun `ranges are clamped to the text`() {
        assertThat(normalizeRanges("abcdef", listOf(-3..1, 4..99))).containsExactly(0..1, 4..5)
    }

    @Test
    fun `empty and reversed ranges are ignored`() {
        assertThat(normalizeRanges("abcdef", listOf(3..2, 5..1, IntRange.EMPTY))).isEmpty()
    }

    @Test
    fun `ranges entirely outside the text are ignored`() {
        assertThat(normalizeRanges("abc", listOf(10..12, -5..-1))).isEmpty()
    }

    @Test
    fun `overlapping ranges merge into one`() {
        assertThat(normalizeRanges("abcdefgh", listOf(1..4, 3..6))).containsExactly(1..6)
    }

    @Test
    fun `touching ranges merge so no padding is drawn between them`() {
        assertThat(normalizeRanges("abcdefgh", listOf(0..2, 3..5))).containsExactly(0..5)
    }

    @Test
    fun `a range inside another stays the outer range`() {
        assertThat(normalizeRanges("abcdefgh", listOf(0..7, 2..3))).containsExactly(0..7)
    }

    @Test
    fun `a range never splits an emoji surrogate pair`() {
        val text = "a👍🏽b" // a, thumbs-up (2 chars), skin tone (2 chars), b
        // Starts on the low half of the thumbs-up and ends on the high half of the tone.
        assertThat(normalizeRanges(text, listOf(2..3))).containsExactly(1..4)
        val result = highlightMatches(text, listOf(2..3), styles)
        assertThat(result.highlighted()).containsExactly("👍🏽")
        assertThat(result.visibleText()).isEqualTo(text)
    }

    @Test
    fun `combining characters and non-latin text are kept as given`() {
        val text = "café Привет 東京"
        val result = highlightMatches(text, listOf(5..10, 12..13), styles)
        assertThat(result.highlighted()).containsExactly("Привет", "東京")
        assertThat(result.visibleText()).isEqualTo(text)
    }
}
