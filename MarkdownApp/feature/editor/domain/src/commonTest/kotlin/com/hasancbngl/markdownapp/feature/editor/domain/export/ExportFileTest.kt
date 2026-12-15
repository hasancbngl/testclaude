package com.hasancbngl.markdownapp.feature.editor.domain.export

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ExportFileTest {

    private fun name(title: String) = exportFileName(title, untitled = "Untitled")

    @Test
    fun `the file is named after the title`() {
        assertThat(name("Trip to Lisbon")).isEqualTo("Trip to Lisbon.md")
    }

    @Test
    fun `blank titles use the untitled name`() {
        listOf("", " ", "\t\n ").forEach { title ->
            assertThat(name(title), name = "title='$title'").isEqualTo("Untitled.md")
        }
    }

    @Test
    fun `characters file systems reject become dashes`() {
        assertThat(name("a/b\\c:d*e?f\"g<h>i|j")).isEqualTo("a-b-c-d-e-f-g-h-i-j.md")
        assertThat(name("line\nbreak\u0000")).isEqualTo("line-break-.md")
    }

    @Test
    fun `emoji and other scripts and surrounding spaces are kept exactly`() {
        assertThat(name(" 👍🏽 Çay ☕ 日本 ")).isEqualTo(" 👍🏽 Çay ☕ 日本 .md")
    }

    @Test
    fun `a title already ending in md keeps it so import gives the same title back`() {
        assertThat(name("notes.md")).isEqualTo("notes.md.md")
        assertThat(name("notes.md").removeSuffix(".md")).isEqualTo("notes.md")
    }

    @Test
    fun `the bytes are UTF-8 without a byte-order mark`() {
        val text = "# Çay ☕\n- [x] 👍🏽"
        val bytes = exportBytes(text)
        assertThat(bytes.decodeToString()).isEqualTo(text)
        // No EF BB BF up front: the first byte is the "#".
        assertThat(bytes.first()).isEqualTo('#'.code.toByte())
        assertThat(exportBytes("").size).isEqualTo(0)
    }
}
