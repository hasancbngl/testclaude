package com.hasancbngl.markdownapp.feature.notes.presentation.importnote

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNoteError
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_generic
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_not_markdown
import kotlin.test.Test

class ImportNoteErrorUiTest {

    private val fileName = "notes 👍🏽 “q” %s.pdf"

    @Test
    fun `a wrong file type uses the designed only-md message with the file name`() {
        assertThat(ImportNoteError.NOT_MARKDOWN.toUiText(fileName))
            .isEqualTo(UiText.Resource(Res.string.import_error_not_markdown, arrayOf(fileName)))
    }

    @Test
    fun `read and save failures use the generic message with the file name`() {
        listOf(ImportNoteError.UNREADABLE, ImportNoteError.SAVE_FAILED).forEach { error ->
            assertThat(error.toUiText(fileName), name = "error=$error")
                .isEqualTo(UiText.Resource(Res.string.import_error_generic, arrayOf(fileName)))
        }
    }
}
