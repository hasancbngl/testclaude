package com.hasancbngl.testclaude.domain

import kotlinx.coroutines.flow.Flow

interface TodoRepository {

    /** Emits the full list whenever it changes. */
    fun observeTodos(): Flow<List<Todo>>

    /**
     * One-shot read. Deliberately not a [Flow]: the details screen seeds its editable fields from
     * this once, and a stream would overwrite text the user is in the middle of typing.
     *
     * @return null if the row no longer exists.
     */
    suspend fun getTodo(id: Long): Todo?

    /** Inserts [todo] and returns the id assigned by the database. */
    suspend fun insert(todo: Todo): Long

    /** Re-inserts a previously deleted [todo], keeping its original id. Used by undo. */
    suspend fun restore(todo: Todo)

    /** Updates only the text of a to-do, leaving its done state untouched. */
    suspend fun updateContent(id: Long, title: String, description: String)

    /** Updates only the done state of a to-do, leaving its text untouched. */
    suspend fun setDone(id: Long, isDone: Boolean)

    suspend fun delete(id: Long)
}
