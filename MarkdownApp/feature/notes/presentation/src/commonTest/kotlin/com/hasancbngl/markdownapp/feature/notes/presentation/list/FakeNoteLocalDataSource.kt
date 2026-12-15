package com.hasancbngl.markdownapp.feature.notes.presentation.list

import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory notes, ordered like the real storage (pinned first, newest edit first).
 * [createGate], when set, suspends [createNote] until it is completed.
 */
class FakeNoteLocalDataSource(initial: List<Note> = emptyList()) : NoteLocalDataSource {

    private val notes = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    var createError: DataError.Local? = null
    var createGate: CompletableDeferred<Unit>? = null
    var now: Instant = Instant.fromEpochSeconds(1_700_000_000)

    val stored: List<Note> get() = notes.value

    private fun sorted(all: List<Note>) =
        all.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt })

    override fun observeNotes(): Flow<List<Note>> = notes.map(::sorted)

    override fun observeNote(id: Long): Flow<Note?> = notes.map { all -> all.find { it.id == id } }

    override fun searchNotes(query: String): Flow<List<Note>> = notes

    override suspend fun getNote(id: Long): Result<Note, DataError.Local> =
        notes.value.find { it.id == id }?.let { Result.Success(it) } ?: Result.Error(DataError.Local.NOT_FOUND)

    override suspend fun createNote(title: String, content: String): Result<Long, DataError.Local> {
        createGate?.await()
        createError?.let { return Result.Error(it) }
        val id = nextId++
        notes.value += Note(id, title, content, isPinned = false, createdAt = now, updatedAt = now)
        return Result.Success(id)
    }

    override suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local> {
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
