package com.hasancbngl.markdownapp.core.data.note

import com.hasancbngl.markdownapp.core.data.util.safeDatabaseCall
import com.hasancbngl.markdownapp.core.database.dao.NoteDao
import com.hasancbngl.markdownapp.core.database.dao.searchNotes
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

/** [NoteLocalDataSource] backed by the Room [NoteDao]. Timestamps come from [clock]. */
class RoomNoteDataSource(
    private val noteDao: NoteDao,
    private val clock: Clock,
) : NoteLocalDataSource {

    override fun observeNotes(): Flow<List<Note>> =
        noteDao.observeNotes().map { entities -> entities.map { it.toNote() } }

    override fun observeNote(id: Long): Flow<Note?> =
        noteDao.observeNote(id).map { it?.toNote() }

    override fun searchNotes(query: String): Flow<List<Note>> =
        noteDao.searchNotes(query).map { entities -> entities.map { it.toNote() } }

    override suspend fun getNote(id: Long): Result<Note, DataError.Local> = safeDatabaseCall {
        noteDao.getNote(id)
            ?.let { Result.Success(it.toNote()) }
            ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun createNote(
        title: String,
        content: String,
    ): Result<Long, DataError.Local> = safeDatabaseCall {
        val now = nowMillis()
        val id = noteDao.insertNote(
            NoteEntity(
                title = title,
                content = content,
                isPinned = false,
                createdAt = now,
                updatedAt = now,
            )
        )
        Result.Success(id)
    }

    override suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local> = safeDatabaseCall {
        noteDao.insertNotes(
            notes.map {
                NoteEntity(
                    title = it.title,
                    content = it.content,
                    isPinned = it.isPinned,
                    createdAt = it.createdAt.toEpochMilliseconds(),
                    updatedAt = it.updatedAt.toEpochMilliseconds(),
                )
            },
        )
        Result.Success(Unit)
    }

    override suspend fun updateNote(
        id: Long,
        title: String,
        content: String,
    ): EmptyResult<DataError.Local> = safeDatabaseCall {
        noteDao.updateNote(id, title, content, updatedAt = nowMillis()).toRowResult()
    }

    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> =
        safeDatabaseCall { noteDao.setPinned(id, isPinned).toRowResult() }

    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> =
        safeDatabaseCall { noteDao.deleteNote(id).toRowResult() }

    private fun nowMillis(): Long = clock.now().toEpochMilliseconds()

    private fun Int.toRowResult(): EmptyResult<DataError.Local> =
        if (this > 0) Result.Success(Unit) else Result.Error(DataError.Local.NOT_FOUND)
}
