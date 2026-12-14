package com.hasancbngl.markdownapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One note. The note body is stored as raw Markdown.
 *
 * Timestamps are epoch milliseconds (UTC). [updatedAt] is "last edited": it drives the list
 * order and the "time since last edit" label. Pinning is not an edit and does not touch it.
 * Titles are not unique; [id] is the identity of a note.
 */
@Entity(
    tableName = "notes",
    indices = [Index(value = ["isPinned", "updatedAt"])],
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
