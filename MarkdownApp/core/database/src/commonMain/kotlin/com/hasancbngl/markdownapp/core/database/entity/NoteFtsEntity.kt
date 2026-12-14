package com.hasancbngl.markdownapp.core.database.entity

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions

/**
 * External-content FTS4 index over [NoteEntity.title] and [NoteEntity.content].
 *
 * Room keeps it in sync with the `notes` table through generated triggers, so it is never
 * written directly. Its `rowid` equals [NoteEntity.id]. The unicode61 tokenizer folds case
 * and diacritics for non-ASCII text too.
 */
@Fts4(
    contentEntity = NoteEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61,
)
@Entity(tableName = "notes_fts")
data class NoteFtsEntity(
    val title: String,
    val content: String,
)
