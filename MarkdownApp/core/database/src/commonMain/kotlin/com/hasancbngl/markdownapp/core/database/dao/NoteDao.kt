package com.hasancbngl.markdownapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hasancbngl.markdownapp.core.database.FtsQuery
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Dao
interface NoteDao {

    /** All notes: pinned first, then by last edited (newest first). Ties break by newest id. */
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC, id DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    /** Emits `null` once the note is deleted. */
    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeNote(id: Long): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNote(id: Long): NoteEntity?

    /** Inserts a new note (its [NoteEntity.id] must be 0) and returns the generated id. */
    @Insert
    suspend fun insertNote(note: NoteEntity): Long

    /** Inserts several new notes in one transaction (sample notes on first launch). */
    @Insert
    suspend fun insertNotes(notes: List<NoteEntity>): List<Long>

    /** Saves an edit. Returns the number of updated rows (0 if the note no longer exists). */
    @Query(
        "UPDATE notes SET title = :title, content = :content, updatedAt = :updatedAt " +
            "WHERE id = :id"
    )
    suspend fun updateNote(id: Long, title: String, content: String, updatedAt: Long): Int

    /** Pins or unpins a note without changing its last-edited time. Returns updated rows. */
    @Query("UPDATE notes SET isPinned = :isPinned WHERE id = :id")
    suspend fun setPinned(id: Long, isPinned: Boolean): Int

    /** Returns the number of deleted rows (0 if the note did not exist). */
    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long): Int

    /**
     * Notes whose title or content match [matchExpression], newest edit first.
     * Ranking and snippets are the search feature's job. Prefer [searchNotes], which builds a
     * safe expression from user input.
     */
    @Query(
        "SELECT notes.* FROM notes " +
            "JOIN notes_fts ON notes.id = notes_fts.rowid " +
            "WHERE notes_fts MATCH :matchExpression " +
            "ORDER BY notes.updatedAt DESC, notes.id DESC"
    )
    fun observeFtsMatches(matchExpression: String): Flow<List<NoteEntity>>
}

/**
 * Full-text search over titles and content for text typed by the user. Every word matches as a
 * prefix and all words must match. Input with no searchable word yields an empty list.
 */
fun NoteDao.searchNotes(userInput: String): Flow<List<NoteEntity>> {
    val expression = FtsQuery.from(userInput) ?: return flowOf(emptyList())
    return observeFtsMatches(expression)
}
