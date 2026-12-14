package com.hasancbngl.markdownapp.core.data.note

import com.hasancbngl.markdownapp.core.database.dao.NoteDao
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory [NoteDao] mirroring the real queries' contracts. */
class FakeNoteDao : NoteDao {

    val notes = MutableStateFlow<List<NoteEntity>>(emptyList())

    /** Thrown by every suspend function when set. */
    var failure: Throwable? = null

    /** Returned by [observeFtsMatches]; the expressions it received are recorded. */
    var ftsMatches: List<NoteEntity> = emptyList()
    val ftsExpressions = mutableListOf<String>()

    private var nextId = 1L

    override fun observeNotes(): Flow<List<NoteEntity>> = notes.map { list ->
        list.sortedWith(
            compareByDescending<NoteEntity> { it.isPinned }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.id }
        )
    }

    override fun observeNote(id: Long): Flow<NoteEntity?> =
        notes.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getNote(id: Long): NoteEntity? {
        failIfRequested()
        return notes.value.firstOrNull { it.id == id }
    }

    override suspend fun insertNote(note: NoteEntity): Long {
        failIfRequested()
        val id = nextId++
        notes.update { it + note.copy(id = id) }
        return id
    }

    override suspend fun insertNotes(notes: List<NoteEntity>): List<Long> =
        notes.map { insertNote(it) }

    override suspend fun updateNote(id: Long, title: String, content: String, updatedAt: Long): Int =
        updateWhere(id) { it.copy(title = title, content = content, updatedAt = updatedAt) }

    override suspend fun setPinned(id: Long, isPinned: Boolean): Int =
        updateWhere(id) { it.copy(isPinned = isPinned) }

    override suspend fun deleteNote(id: Long): Int {
        failIfRequested()
        val before = notes.value.size
        notes.update { list -> list.filterNot { it.id == id } }
        return before - notes.value.size
    }

    override fun observeFtsMatches(matchExpression: String): Flow<List<NoteEntity>> {
        ftsExpressions += matchExpression
        return MutableStateFlow(ftsMatches)
    }

    private fun updateWhere(id: Long, transform: (NoteEntity) -> NoteEntity): Int {
        failIfRequested()
        var count = 0
        notes.update { list ->
            list.map { if (it.id == id) transform(it).also { count++ } else it }
        }
        return count
    }

    private fun failIfRequested() {
        failure?.let { throw it }
    }
}
