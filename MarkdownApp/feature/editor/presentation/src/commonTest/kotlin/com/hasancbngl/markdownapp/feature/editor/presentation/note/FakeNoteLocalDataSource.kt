package com.hasancbngl.markdownapp.feature.editor.presentation.note

import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory notes that record every write. Set an error to make that write fail. */
class FakeNoteLocalDataSource(initial: List<Note>) : NoteLocalDataSource {

    private val notes = MutableStateFlow(initial)

    var editedAt: Instant = Instant.parse("2026-12-15T12:00:00Z")
    var updateError: DataError.Local? = null
    var pinError: DataError.Local? = null
    var deleteError: DataError.Local? = null

    val updates = mutableListOf<Pair<String, String>>()
    val deleted = mutableListOf<Long>()

    fun note(id: Long): Note? = notes.value.find { it.id == id }

    fun deleteExternally(id: Long) {
        notes.value = notes.value.filterNot { it.id == id }
    }

    override fun observeNotes(): Flow<List<Note>> = notes

    override fun observeNote(id: Long): Flow<Note?> = notes.map { all -> all.find { it.id == id } }

    override fun searchNotes(query: String): Flow<List<Note>> = notes

    override suspend fun getNote(id: Long): Result<Note, DataError.Local> =
        note(id)?.let { Result.Success(it) } ?: Result.Error(DataError.Local.NOT_FOUND)

    override suspend fun createNote(title: String, content: String): Result<Long, DataError.Local> =
        Result.Error(DataError.Local.UNKNOWN)

    override suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local> =
        Result.Error(DataError.Local.UNKNOWN)

    override suspend fun updateNote(id: Long, title: String, content: String): EmptyResult<DataError.Local> {
        updateError?.let { return Result.Error(it) }
        updates += title to content
        notes.value = notes.value.map { if (it.id == id) it.copy(title = title, content = content, updatedAt = editedAt) else it }
        return Result.Success(Unit)
    }

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> {
        pinError?.let { return Result.Error(it) }
        notes.value = notes.value.map { if (it.id == id) it.copy(isPinned = isPinned) else it }
        return Result.Success(Unit)
    }

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> {
        deleteError?.let { return Result.Error(it) }
        deleted += id
        notes.value = notes.value.filterNot { it.id == id }
        return Result.Success(Unit)
    }
}
