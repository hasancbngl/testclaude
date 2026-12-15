package com.hasancbngl.markdownapp.core.domain.note

import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

/** On-device note storage, shared by every feature. */
interface NoteLocalDataSource {

    /** All notes: pinned first, then by last edited (newest first). */
    fun observeNotes(): Flow<List<Note>>

    /** The note with [id]; emits `null` once it is deleted or if it never existed. */
    fun observeNote(id: Long): Flow<Note?>

    /**
     * Notes whose title or text contain every word of [query] as a word prefix, newest edit
     * first. A query without any word emits an empty list. Ranking is left to the caller.
     */
    fun searchNotes(query: String): Flow<List<Note>>

    /** [DataError.Local.NOT_FOUND] if no note has [id]. */
    suspend fun getNote(id: Long): Result<Note, DataError.Local>

    /** Creates an unpinned note, created and edited now. Returns its new id. */
    suspend fun createNote(title: String, content: String): Result<Long, DataError.Local>

    /** Inserts all [notes] in one transaction, or none of them. */
    suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local>

    /** Saves an edit and marks the note as edited now. */
    suspend fun updateNote(id: Long, title: String, content: String): EmptyResult<DataError.Local>

    /** Pins or unpins a note without changing its last-edited time. */
    suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local>

    suspend fun deleteNote(id: Long): EmptyResult<DataError.Local>
}
