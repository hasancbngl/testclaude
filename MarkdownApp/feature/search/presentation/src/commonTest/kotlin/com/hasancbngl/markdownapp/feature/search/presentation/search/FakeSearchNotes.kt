package com.hasancbngl.markdownapp.feature.search.presentation.search

import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import com.hasancbngl.markdownapp.feature.search.domain.matchRanges
import com.hasancbngl.markdownapp.feature.search.domain.searchTerms
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory search that matches like the database: every word as a word prefix in the title
 * or the text. A query in [slow] is answered only when the test emits on its flow.
 */
class FakeSearchNotes(initial: List<Note>) : NoteLocalDataSource {

    val notes = MutableStateFlow(initial)
    val slow = mutableMapOf<String, MutableSharedFlow<List<Note>>>()
    val queries = mutableListOf<String>()

    override fun searchNotes(query: String): Flow<List<Note>> {
        queries += query
        slow[query]?.let { return it }
        val terms = searchTerms(query)
        return notes.map { all ->
            all.filter { note -> terms.all { matchRanges(note.title + " " + note.content, listOf(it)).isNotEmpty() } }
        }
    }

    override fun observeNotes(): Flow<List<Note>> = notes
    override fun observeNote(id: Long): Flow<Note?> = notes.map { all -> all.find { it.id == id } }
    override suspend fun getNote(id: Long): Result<Note, DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
    override suspend fun createNote(title: String, content: String): Result<Long, DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
    override suspend fun insertNotes(notes: List<NoteDraft>): EmptyResult<DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
    override suspend fun updateNote(id: Long, title: String, content: String): EmptyResult<DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
    override suspend fun setPinned(id: Long, isPinned: Boolean): EmptyResult<DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
    override suspend fun deleteNote(id: Long): EmptyResult<DataError.Local> = Result.Error(DataError.Local.UNKNOWN)
}
