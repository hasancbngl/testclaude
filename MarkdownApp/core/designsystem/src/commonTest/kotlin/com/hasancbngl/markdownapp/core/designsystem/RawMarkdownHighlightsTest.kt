package com.hasancbngl.markdownapp.core.designsystem

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Bold
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Code
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Heading
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Italic
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Syntax
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind.Url
import com.hasancbngl.markdownapp.core.designsystem.markdown.rawMarkdownHighlights
import kotlin.test.Test
import kotlin.test.assertTrue

class RawMarkdownHighlightsTest {

    /** Highlights as (highlighted text, kind) pairs, which reads better than offsets. */
    private fun runs(text: String): List<Pair<String, RawKind>> =
        rawMarkdownHighlights(text).map { text.substring(it.start, it.end) to it.kind }

    @Test
    fun `plain text and empty text have no highlights`() {
        assertThat(runs("")).isEmpty()
        assertThat(runs("just words\n\nand more")).isEmpty()
    }

    @Test
    fun `heading marker is dimmed and its text is bold`() {
        assertThat(runs("## Try it")).containsExactlyInAnyOrder("## " to Syntax, "Try it" to Heading)
    }

    @Test
    fun `list and checklist and quote markers are dimmed`() {
        assertThat(runs("- a\n  1. b\n- [ ] c\n> d")).containsExactlyInAnyOrder(
            "-" to Syntax, "1." to Syntax, "- [ ]" to Syntax, "> " to Syntax,
        )
    }

    @Test
    fun `bold asterisks are not also treated as italic`() {
        assertThat(runs("**bold** and *it*")).containsExactlyInAnyOrder(
            "**" to Syntax, "bold" to Bold, "**" to Syntax,
            "*" to Syntax, "it" to Italic, "*" to Syntax,
        )
    }

    @Test
    fun `no rule applies inside inline code`() {
        assertThat(runs("`**x** [a](b)`")).containsExactlyInAnyOrder(
            "`" to Syntax, "**x** [a](b)" to Code, "`" to Syntax,
        )
    }

    @Test
    fun `link brackets are dimmed and the url is ink-2`() {
        assertThat(runs("[site](https://a.b)")).containsExactlyInAnyOrder(
            "[" to Syntax, "](" to Syntax, "https://a.b" to Url, ")" to Syntax,
        )
    }

    @Test
    fun `fenced lines are code and fences are syntax and unclosed fences run to the end`() {
        assertThat(runs("```kotlin\n**not bold**\n```\n# H\n```\nopen")).containsExactlyInAnyOrder(
            "```kotlin" to Syntax, "**not bold**" to Code, "```" to Syntax,
            "# " to Syntax, "H" to Heading, "```" to Syntax, "open" to Code,
        )
    }

    @Test
    fun `offsets stay right after emoji and windows line endings`() {
        assertThat(runs("👨‍👩‍👧‍👦 **x**\r\n## 🧴")).containsExactlyInAnyOrder(
            "**" to Syntax, "x" to Bold, "**" to Syntax, "## " to Syntax, "🧴" to Heading,
        )
    }

    @Test
    fun `every range stays inside the text for awkward input`() {
        listOf("*", "**", "***", "`", "``", "[", "[](", "#", "# ", "-", "- [", "\n\n", "```", "> ").forEach { text ->
            rawMarkdownHighlights(text).forEach { h ->
                assertTrue(h.start in 0..<h.end && h.end <= text.length, "text=\"$text\" $h")
            }
        }
    }
}
