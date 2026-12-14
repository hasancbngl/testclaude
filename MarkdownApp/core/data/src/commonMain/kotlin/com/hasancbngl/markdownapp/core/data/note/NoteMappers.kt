package com.hasancbngl.markdownapp.core.data.note

import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import com.hasancbngl.markdownapp.core.domain.note.Note
import kotlin.time.Instant

fun NoteEntity.toNote(): Note = Note(
    id = id,
    title = title,
    content = content,
    isPinned = isPinned,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    updatedAt = Instant.fromEpochMilliseconds(updatedAt),
)
