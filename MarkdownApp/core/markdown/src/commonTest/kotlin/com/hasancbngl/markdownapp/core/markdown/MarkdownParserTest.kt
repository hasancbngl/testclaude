package com.hasancbngl.markdownapp.core.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.prop
import com.hasancbngl.markdownapp.core.markdown.MdInline.Bold
import com.hasancbngl.markdownapp.core.markdown.MdInline.Code
import com.hasancbngl.markdownapp.core.markdown.MdInline.Italic
import com.hasancbngl.markdownapp.core.markdown.MdInline.Link
import com.hasancbngl.markdownapp.core.markdown.MdInline.Text
import kotlin.test.Test

class MarkdownParserTest {

    private fun blocks(source: String) = MarkdownParser.parse(source).blocks

    private fun t(text: String) = Text(text)

    @Test
    fun `blank and whitespace-only notes have no blocks`() {
        listOf("", "   ", "\n\n\t\n").forEach { source ->
            assertThat(blocks(source), name = "source=\"$source\"").isEmpty()
        }
    }

    @Test
    fun `inline bold italic code and link are mapped and soft breaks become spaces`() {
        val source = "Write in **Markdown**, *read* it.\nUse `#` and [commonmark.org](https://commonmark.org)"
        assertThat(blocks(source)).containsExactly(
            MdBlock.Paragraph(
                listOf(
                    t("Write in "), Bold(listOf(t("Markdown"))), t(", "), Italic(listOf(t("read"))),
                    t(" it. Use "), Code("#"), t(" and "),
                    Link("https://commonmark.org", listOf(t("commonmark.org"))),
                ),
            ),
        )
    }

    @Test
    fun `underscore emphasis and nested styles inside a link label`() {
        assertThat(blocks("_a_ [**b**](https://x.y)")).containsExactly(
            MdBlock.Paragraph(listOf(Italic(listOf(t("a"))), t(" "), Link("https://x.y", listOf(Bold(listOf(t("b"))))))),
        )
    }

    @Test
    fun `bare web addresses become links`() {
        assertThat(blocks("see https://example.com")).containsExactly(
            MdBlock.Paragraph(listOf(t("see "), Link("https://example.com", listOf(t("https://example.com"))))),
        )
    }

    @Test
    fun `heading levels deeper than three fold into three and setext headings are supported`() {
        assertThat(blocks("# One\n## Two\n### Three\n#### Four\n###### Six\n\nSet\n===\n\nSub\n---")).containsExactly(
            MdBlock.Heading(1, listOf(t("One"))),
            MdBlock.Heading(2, listOf(t("Two"))),
            MdBlock.Heading(3, listOf(t("Three"))),
            MdBlock.Heading(3, listOf(t("Four"))),
            MdBlock.Heading(3, listOf(t("Six"))),
            MdBlock.Heading(1, listOf(t("Set"))),
            MdBlock.Heading(2, listOf(t("Sub"))),
        )
    }

    @Test
    fun `numbered list keeps its start number and nested bullets`() {
        assertThat(blocks("3. Alfama\n4. Tram\n   - like this")).containsExactly(
            MdBlock.OrderedList(
                start = 3,
                items = listOf(
                    ListItem(listOf(t("Alfama"))),
                    ListItem(listOf(t("Tram")), children = listOf(listOf(t("like this")))),
                ),
            ),
        )
    }

    @Test
    fun `list levels below the first nested one are flattened into it`() {
        assertThat(blocks("- a\n  - b\n    - c\n      - d")).containsExactly(
            MdBlock.BulletList(
                listOf(ListItem(listOf(t("a")), children = listOf(listOf(t("b")), listOf(t("c")), listOf(t("d"))))),
            ),
        )
    }

    @Test
    fun `checklist items carry their state and the offset of their marker`() {
        val source = "- [x] Passport\n- [ ] Sunscreen\n- [X] Charger"
        val list = blocks(source).single() as MdBlock.Checklist
        assertThat(list.items.map { it.checked }).containsExactly(true, false, true)
        assertThat(list.items.map { it.inlines }).containsExactly(listOf(t("Passport")), listOf(t("Sunscreen")), listOf(t("Charger")))
        list.items.forEach { item ->
            assertThat(source[item.checkboxOffset]).isEqualTo('[')
        }
        assertThat(list.items[1].checkboxOffset).isEqualTo(source.indexOf("[ ]"))
    }

    @Test
    fun `marker offsets stay exact after emoji and windows line endings`() {
        val source = "👨‍👩‍👧‍👦 family\r\n\r\n- [ ] 🧴 Sunscreen\r\n- [x] Hat"
        val list = blocks(source).last() as MdBlock.Checklist
        assertThat(list.items[0].checkboxOffset).isEqualTo(source.indexOf("[ ]"))
        assertThat(list.items[1].checkboxOffset).isEqualTo(source.indexOf("[x]"))
        assertThat(list.items[0].inlines).containsExactly(t("🧴 Sunscreen"))
    }

    @Test
    fun `a list mixing checklist and plain items splits into groups and numbering continues`() {
        assertThat(blocks("1. one\n2. [ ] two\n3. three")).containsExactly(
            MdBlock.OrderedList(1, listOf(ListItem(listOf(t("one"))))),
            MdBlock.Checklist(listOf(ChecklistItem(false, listOf(t("two")), checkboxOffset = 10))),
            MdBlock.OrderedList(3, listOf(ListItem(listOf(t("three"))))),
        )
    }

    @Test
    fun `nested bullets under a checklist item become its children`() {
        val item = (blocks("- [ ] Pack\n  - socks").single() as MdBlock.Checklist).items.single()
        assertThat(item.children).containsExactly(listOf(t("socks")))
    }

    @Test
    fun `multi-line quote is joined into one run of text`() {
        assertThat(blocks("> Formatting lives\n> in the **text**")).containsExactly(
            MdBlock.Quote(listOf(t("Formatting lives in the "), Bold(listOf(t("text"))))),
        )
    }

    @Test
    fun `fenced code keeps its lines and language`() {
        assertThat(blocks("```kotlin\nfun a() = 1\n  val b = 2\n```")).containsExactly(
            MdBlock.CodeBlock("kotlin", "fun a() = 1\n  val b = 2"),
        )
    }

    @Test
    fun `fence without language and empty and unclosed fences`() {
        assertThat(blocks("```\ncode block\n```")).containsExactly(MdBlock.CodeBlock(null, "code block"))
        assertThat(blocks("```\n```")).containsExactly(MdBlock.CodeBlock(null, ""))
        assertThat(blocks("```js\nlet a\nlet b")).containsExactly(MdBlock.CodeBlock("js", "let a\nlet b"))
    }

    @Test
    fun `indented code becomes a code block without language`() {
        assertThat(blocks("Text\n\n    line 1\n    line 2")).containsExactly(
            MdBlock.Paragraph(listOf(t("Text"))),
            MdBlock.CodeBlock(null, "line 1\nline 2"),
        )
    }

    @Test
    fun `unsupported blocks show their source text as a paragraph`() {
        assertThat(blocks("| a | b |\n|---|---|\n| 1 | 2 |\n\n***\n\n<div>x</div>")).containsExactly(
            MdBlock.Paragraph(listOf(t("| a | b |\n|---|---|\n| 1 | 2 |"))),
            MdBlock.Paragraph(listOf(t("***"))),
            MdBlock.Paragraph(listOf(t("<div>x</div>"))),
        )
    }

    @Test
    fun `unsupported inline syntax keeps its source text`() {
        assertThat(blocks("~~gone~~ ![img](a.png) <b>x</b>")).containsExactly(
            MdBlock.Paragraph(listOf(t("~~gone~~ ![img](a.png) <b>x</b>"))),
        )
    }

    @Test
    fun `the welcome sample note maps to the designed blocks in order`() {
        val kinds = blocks(WELCOME).map { it::class.simpleName }
        assertThat(kinds).containsExactly(
            "Paragraph", "Heading", "Checklist", "Heading", "Paragraph", "OrderedList",
            "Heading", "Quote", "CodeBlock", "Paragraph",
        )
        assertThat(blocks(WELCOME)[5]).isInstanceOf(MdBlock.OrderedList::class)
            .prop(MdBlock.OrderedList::items)
            .transform { it[1].children }
            .containsExactly(listOf(t("like this")))
    }

    private companion object {
        val WELCOME = """
            Write in **Markdown**, read it *formatted*. Switch to **Preview** to see this note the way it's meant to be read.

            ## Try it
            - [x] Open this note
            - [ ] Tick a box right here in preview
            - [ ] Create your first note

            ## Formatting
            Use `#` for headings, `**` for **bold** and `*` for *italic*.

            1. Lists start with `-` or `1.`
            2. Nest them with two spaces
               - like this

            ### Good to know
            > Formatting lives in the text, not in menus.

            ```kotlin
            fun greet() = "Hello, Marky"
            ```

            Learn more at [commonmark.org](https://commonmark.org).
        """.trimIndent()
    }
}
