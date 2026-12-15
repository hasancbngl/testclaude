package com.hasancbngl.markdownapp.feature.editor.domain.format

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Bold
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.BulletedList
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Checklist
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Code
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Heading
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Italic
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Link
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.NumberedList
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction.Quote
import kotlin.test.Test

/**
 * Inputs mark the selection with `[` and `]` replaced by `⟨` `⟩` (or a single `|` caret), so
 * cases read like the text on screen.
 */
class MarkdownFormattingTest {

    private fun parse(marked: String): Pair<String, TextSelection> {
        val caret = marked.indexOf('|')
        if (caret >= 0) return marked.removeRange(caret, caret + 1) to TextSelection(caret, caret)
        val start = marked.indexOf('⟨')
        val end = marked.indexOf('⟩') - 1
        return marked.replace("⟨", "").replace("⟩", "") to TextSelection(start, end)
    }

    private fun render(edit: TextEdit): String = with(edit) {
        if (selection.isCollapsed) {
            text.substring(0, selection.start) + "|" + text.substring(selection.start)
        } else {
            text.substring(0, selection.min) + "⟨" + text.substring(selection.min, selection.max) + "⟩" + text.substring(selection.max)
        }
    }

    private fun apply(marked: String, action: FormatAction): String {
        val (text, sel) = parse(marked)
        return render(applyFormat(text, sel, action))
    }

    private fun active(marked: String): Set<FormatAction> {
        val (text, sel) = parse(marked)
        return activeFormats(text, sel)
    }

    @Test
    fun `bold and italic wrap the selection and keep it selected`() {
        assertThat(apply("Write in ⟨Markdown⟩ now", Bold)).isEqualTo("Write in **⟨Markdown⟩** now")
        assertThat(apply("Write in ⟨Markdown⟩ now", Italic)).isEqualTo("Write in *⟨Markdown⟩* now")
    }

    @Test
    fun `wrapping at a caret inserts a selected placeholder`() {
        assertThat(apply("a |b", Bold)).isEqualTo("a **⟨text⟩**b")
        assertThat(apply("|", Italic)).isEqualTo("*⟨text⟩*")
    }

    @Test
    fun `an active bold run is unwrapped whether the caret is inside or the whole run is selected`() {
        assertThat(apply("a **bo|ld** b", Bold)).isEqualTo("a ⟨bold⟩ b")
        assertThat(apply("a ⟨**bold**⟩ b", Bold)).isEqualTo("a ⟨bold⟩ b")
    }

    @Test
    fun `bold then bold again restores the original text`() {
        val (text, sel) = parse("x ⟨👨‍👩‍👧‍👦 family⟩ y")
        val once = applyFormat(text, sel, Bold)
        val twice = applyFormat(once.text, once.selection, Bold)
        assertThat(twice).isEqualTo(TextEdit(text, sel))
    }

    @Test
    fun `bold is active inside a bold run and italic is not and vice versa`() {
        assertThat(active("**bo|ld**")).contains(Bold)
        assertThat(active("**bo|ld**")).doesNotContain(Italic)
        assertThat(active("*it|al*")).contains(Italic)
        assertThat(active("*it|al*")).doesNotContain(Bold)
        assertThat(active("plain| text")).isEqualTo(emptySet())
    }

    @Test
    fun `a selection crossing a line is never inside an inline run`() {
        assertThat(active("**a⟨b\nc⟩d**")).doesNotContain(Bold)
    }

    @Test
    fun `heading prefixes the caret line and leaves the caret after it`() {
        assertThat(apply("one\ntw|o\nthree", Heading)).isEqualTo("one\n## two|\nthree")
    }

    @Test
    fun `an active heading is removed`() {
        assertThat(active("### Ti|tle")).contains(Heading)
        assertThat(apply("### Ti|tle", Heading)).isEqualTo("Title|")
    }

    @Test
    fun `numbered list numbers every selected line`() {
        assertThat(apply("⟨a\nb\nc⟩", NumberedList)).isEqualTo("1. a\n2. b\n3. c|")
    }

    @Test
    fun `list formats replace each other and keep the indentation`() {
        assertThat(apply("  1. it|em", BulletedList)).isEqualTo("  - item|")
        assertThat(apply("- it|em", Checklist)).isEqualTo("- [ ] item|")
        assertThat(apply("- [x] it|em", NumberedList)).isEqualTo("1. item|")
    }

    @Test
    fun `checklist lines are not bullet lines and toggling a checklist removes its marker`() {
        assertThat(active("- [ ] it|em")).contains(Checklist)
        assertThat(active("- [ ] it|em")).doesNotContain(BulletedList)
        assertThat(apply("- [ ] it|em", Checklist)).isEqualTo("item|")
    }

    @Test
    fun `block formats are active only when every selected line has them`() {
        assertThat(active("⟨> a\nb⟩")).doesNotContain(Quote)
        assertThat(apply("⟨> a\nb⟩", Quote)).isEqualTo("> > a\n> b|")
        assertThat(apply("⟨> a\n> b⟩", Quote)).isEqualTo("a\nb|")
    }

    @Test
    fun `code wraps one line in backticks and a caret or several lines in a fence`() {
        assertThat(apply("use ⟨x⟩ now", Code)).isEqualTo("use `⟨x⟩` now")
        assertThat(apply("|", Code)).isEqualTo("```\n⟨code⟩\n```")
        assertThat(apply("⟨a\nb⟩", Code)).isEqualTo("```\n⟨a\nb⟩\n```")
    }

    @Test
    fun `inside a fence code is active and removes the fence lines`() {
        assertThat(active("```kotlin\nfun |a()\n```")).contains(Code)
        assertThat(apply("intro\n```kotlin\nfun |a()\n```\nend", Code)).isEqualTo("intro\nfun |a()\nend")
    }

    @Test
    fun `an unclosed fence counts to the end and removing it drops only the opening line`() {
        assertThat(apply("```\nlet |a", Code)).isEqualTo("let |a")
    }

    @Test
    fun `the fence line itself and text after a closed fence are not inside it`() {
        assertThat(active("``|`\nx\n```")).doesNotContain(Code)
        assertThat(active("```\nx\n```\nafte|r")).doesNotContain(Code)
    }

    @Test
    fun `inline code is unwrapped when active`() {
        assertThat(apply("a `co|de` b", Code)).isEqualTo("a ⟨code⟩ b")
    }

    @Test
    fun `link wraps the selection and selects the url or inserts a placeholder label`() {
        assertThat(apply("see ⟨the docs⟩", Link)).isEqualTo("see [the docs](⟨https://⟩)")
        assertThat(apply("see |", Link)).isEqualTo("see [link](⟨https://⟩)")
    }

    @Test
    fun `an active link is replaced by its label`() {
        assertThat(apply("see [do|cs](https://a.b) now", Link)).isEqualTo("see ⟨docs⟩ now")
    }

    @Test
    fun `reversed and out of range selections are clamped instead of crashing`() {
        assertThat(applyFormat("abc", TextSelection(3, 1), Bold)).isEqualTo(TextEdit("a**bc**", TextSelection(3, 5)))
        assertThat(applyFormat("abc", TextSelection(-5, 99), Italic)).isEqualTo(TextEdit("*abc*", TextSelection(1, 4)))
    }

    @Test
    fun `every action keeps the selection inside the new text for awkward input`() {
        val inputs = listOf("", "\n", "\n\n", "*", "**", "`", "```", "- ", "1.", "> ", "[", "🧴", "a\r\nb")
        for (text in inputs) for (action in FormatAction.entries) for (pos in listOf(0, text.length)) {
            val edit = applyFormat(text, TextSelection(pos, text.length), action)
            assertThat(edit.selection.max <= edit.text.length && edit.selection.min >= 0, name = "\"$text\" $action @$pos").isTrue()
        }
    }
}
