package com.hasancbngl.markdownapp.feature.notes.domain.importnote

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.single
import assertk.assertions.prop
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ImportNoteTest {

    private val notes = FakeNoteLocalDataSource()
    private val importNote = ImportNote(notes)

    private suspend fun import(name: String, content: String = "body") =
        importNote(name, content.encodeToByteArray())

    @Test
    fun `md file becomes a note titled by the file name with the contents as text`() = runTest {
        val result = import("Ideas.md", "# Ideas\n- [ ] one")

        assertThat(result).isEqualTo(Result.Success(1L))
        assertThat(notes.storedNotes).single().given { note ->
            assertThat(note.title).isEqualTo("Ideas")
            assertThat(note.content).isEqualTo("# Ideas\n- [ ] one")
        }
    }

    @Test
    fun `extension matches in any letter case and the title keeps its own case`() = runTest {
        import("NOTES.MD")
        import("Mixed.Md")
        import("lower.mD")

        assertThat(notes.storedNotes.map(Note::title)).containsExactly("NOTES", "Mixed", "lower")
    }

    @Test
    fun `names that do not end in md are rejected and create no note`() = runTest {
        listOf("notes.txt", "notes.markdown", "notes.md.txt", "notes.md ", "md", "notesmd", "notes.m", "").forEach { name ->
            assertThat(import(name), name = "name=\"$name\"")
                .isEqualTo(Result.Error(ImportNoteError.NOT_MARKDOWN))
        }
        assertThat(notes.storedNotes).isEmpty()
    }

    @Test
    fun `only the final md is removed and the rest of the name is kept verbatim`() = runTest {
        val cases = listOf(
            ".md" to "",
            "a.md.md" to "a.md",
            "  spaced  .md" to "  spaced  ",
            "v1.2 release.md" to "v1.2 release",
            "👨‍👩‍👧‍👦 family 👍🏽.md" to "👨‍👩‍👧‍👦 family 👍🏽",
            "ملاحظات.md" to "ملاحظات",
            "%s {0} ../x.md" to "%s {0} ../x",
        )
        cases.forEach { (name, _) -> import(name) }

        assertThat(notes.storedNotes.map(Note::title)).isEqualTo(cases.map { it.second })
    }

    @Test
    fun `importing a title that already exists creates a second note`() = runTest {
        import("Ideas.md", "first")
        val second = import("Ideas.md", "second")

        assertThat(second).isEqualTo(Result.Success(2L))
        assertThat(notes.storedNotes.map { it.title to it.content })
            .containsExactly("Ideas" to "first", "Ideas" to "second")
    }

    @Test
    fun `an empty file becomes a note with empty text`() = runTest {
        import("Empty.md", "")

        assertThat(notes.storedNotes).single().prop(Note::content).isEqualTo("")
    }

    @Test
    fun `contents are kept byte for byte including line endings and non-latin text`() = runTest {
        val content = "line one\r\nline two\r\n\t- [x] done 👍🏽\n> مرحبا\n```\ncode\n```\n"
        import("Raw.md", content)

        assertThat(notes.storedNotes).single().prop(Note::content).isEqualTo(content)
    }

    @Test
    fun `a leading byte order mark is dropped but one inside the text is kept`() = runTest {
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        importNote("Bom.md", bom + "a﻿b".encodeToByteArray())

        assertThat(notes.storedNotes).single().prop(Note::content).isEqualTo("a﻿b")
    }

    @Test
    fun `bytes that are not valid UTF-8 are unreadable and create no note`() = runTest {
        listOf(
            byteArrayOf(0xC3.toByte(), 0x28),
            byteArrayOf(0xFF.toByte()),
            "ok".encodeToByteArray() + byteArrayOf(0xE2.toByte(), 0x82.toByte()),
        ).forEach { bytes ->
            assertThat(importNote("Bad.md", bytes), name = "bytes=${bytes.toList()}")
                .isEqualTo(Result.Error(ImportNoteError.UNREADABLE))
        }
        assertThat(notes.storedNotes).isEmpty()
    }

    @Test
    fun `a wrong extension is reported before the contents are decoded`() = runTest {
        assertThat(importNote("photo.pdf", byteArrayOf(0xFF.toByte())))
            .isEqualTo(Result.Error(ImportNoteError.NOT_MARKDOWN))
    }

    @Test
    fun `every storage failure is reported as save failed`() = runTest {
        DataError.Local.entries.forEach { error ->
            notes.createError = error
            assertThat(import("Ideas.md"), name = "error=$error")
                .isInstanceOf<Result.Error<ImportNoteError>>()
                .prop(Result.Error<ImportNoteError>::error)
                .isEqualTo(ImportNoteError.SAVE_FAILED)
        }
        assertThat(notes.storedNotes).isEmpty()
    }
}
