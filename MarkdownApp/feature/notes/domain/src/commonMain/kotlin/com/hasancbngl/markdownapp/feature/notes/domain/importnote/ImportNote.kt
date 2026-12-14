package com.hasancbngl.markdownapp.feature.notes.domain.importnote

import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.Result

/**
 * Turns one picked `.md` file into a new note.
 *
 * - The title is the file name without its `.md` extension, kept exactly as written
 *   (no trimming). Titles need not be unique: every import creates a new note and
 *   never overwrites an existing one.
 * - The body is the file decoded as UTF-8. A leading byte-order mark is dropped;
 *   nothing else is changed.
 * - The note counts as created and edited now, so it tops the unpinned notes.
 *
 * Returns the new note's id.
 */
class ImportNote(
    private val notes: NoteLocalDataSource,
) {
    suspend operator fun invoke(fileName: String, bytes: ByteArray): Result<Long, ImportNoteError> {
        if (!fileName.endsWith(MARKDOWN_EXTENSION, ignoreCase = true)) {
            return Result.Error(ImportNoteError.NOT_MARKDOWN)
        }
        val title = fileName.dropLast(MARKDOWN_EXTENSION.length)

        val content = try {
            bytes.decodeToString(throwOnInvalidSequence = true).removePrefix(BYTE_ORDER_MARK)
        } catch (_: CharacterCodingException) {
            return Result.Error(ImportNoteError.UNREADABLE)
        }

        return when (val created = notes.createNote(title = title, content = content)) {
            is Result.Success -> created
            is Result.Error -> Result.Error(ImportNoteError.SAVE_FAILED)
        }
    }

    private companion object {
        const val MARKDOWN_EXTENSION = ".md"
        const val BYTE_ORDER_MARK = "﻿"
    }
}
