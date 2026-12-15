package com.hasancbngl.markdownapp.core.markdown

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ChecklistsTest {

    @Test
    fun `ticking an open item and unticking done items in either case`() {
        assertThat(toggleChecklistItem("- [ ] a", 2)).isEqualTo("- [x] a")
        assertThat(toggleChecklistItem("- [x] a", 2)).isEqualTo("- [ ] a")
        assertThat(toggleChecklistItem("- [X] a", 2)).isEqualTo("- [ ] a")
    }

    @Test
    fun `only the item at the offset changes`() {
        val source = "- [ ] a\n- [ ] b"
        assertThat(toggleChecklistItem(source, source.lastIndexOf('['))).isEqualTo("- [ ] a\n- [x] b")
    }

    @Test
    fun `offsets from the parser toggle items after emoji`() {
        val source = "😀👍🏽\n\n- [ ] 🧴"
        val offset = (MarkdownParser.parse(source).blocks.last() as MdBlock.Checklist).items.single().checkboxOffset
        assertThat(toggleChecklistItem(source, offset)).isEqualTo("😀👍🏽\n\n- [x] 🧴")
    }

    @Test
    fun `an offset that no longer points at a marker leaves the text unchanged`() {
        listOf(-1, 0, 1, 5, 6, 7, 100, Int.MAX_VALUE, Int.MIN_VALUE).forEach { offset ->
            assertThat(toggleChecklistItem("- [ ] a", offset), name = "offset=$offset").isEqualTo("- [ ] a")
        }
        assertThat(toggleChecklistItem("- [?] a", 2)).isEqualTo("- [?] a")
        assertThat(toggleChecklistItem("[ ", 0)).isEqualTo("[ ")
    }
}
