package com.hasancbngl.markdownapp.feature.notes.domain.importnote

import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

/** In-memory notes. Set [createError] to make [createNote] fail like the real storage. */
class FakeNoteLocalDataSource : NoteLocalDataSource {

    private val now = Instant.fromEpochSeconds(1_700_000_000)
    private val notes = MutableStateFlow<List<Note>>(emptyList())
    private var nextId = 1L

    var createError: DataError.Local? = null

    val storedNotes: List<Note> get() = notes.value

    /** Removes a note directly, as if the user had deleted it. */
    fun forceDelete(id: Long) {
        notes.value = notes.value.filterNot { it.id == id }
    }

    override fun observeNotes(): Flow<List<Note>> = notes

    override fun observeNote(id: Long): Flow<Note?> = notes.map { all -> all.find { it.id == id } }

    override fun searchNotes(query: String): Flow<List<Note>> = notes

    override suspend fun getNote(id: Long): Result<Note, DataError.Local> =
        notes.value.find { it.id == id }?.let { Result.Success(it) }
            ?: Result.Error(DataError.Local.NOT_FOUND)

    override suspend fun createNote(title: String, content: String): Result<Long, DataError.Local> {
        createError?.let { return Result.Error(it) }
        val id = nextId++
        notes.value += Note(
            id = id,
            title = title,
            content = content,
            isPinned = false,
            createdAt = now,
            updatedAt = now,
        )
        return Result.Success(id)
    }

    var insertError: DataError.Local? = null

    override suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local> {
        insertError?.let { return Result.Error(it) }
        this.notes.value += notes.map {
            Note(nextId++, it.title, it.content, it.isPinned, it.createdAt, it.updatedAt)
        }
        return Result.Success(Unit)
    }

    override suspend fun updateNote(id: Long, title: String, content: String): EmptyResult<DataError.Local> =
        Result.Error(DataError.Local.UNKNOWN)

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> =
        Result.Error(DataError.Local.UNKNOWN)

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> =
        Result.Error(DataError.Local.UNKNOWN)
}
