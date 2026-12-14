package com.hasancbngl.markdownapp.feature.notes.domain.importnote

import com.hasancbngl.markdownapp.core.domain.util.Error

/** Why a picked file could not become a note. */
enum class ImportNoteError : Error {
    /** The file name does not end in `.md` (any letter case). */
    NOT_MARKDOWN,

    /** The file could not be read, or its contents are not valid UTF-8 text. */
    UNREADABLE,

    /** The note could not be stored (for example, the disk is full). */
    SAVE_FAILED,
}
