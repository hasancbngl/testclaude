package com.hasancbngl.testclaude.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Query("SELECT * FROM todos ORDER BY id ASC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getById(id: Long): TodoEntity?

    /** Room autogenerates the id only when it is 0, so this also restores a deleted row verbatim. */
    @Insert
    suspend fun insert(todo: TodoEntity): Long

    /**
     * Targeted update so a save from the details screen is structurally incapable of clobbering
     * [TodoEntity.isDone].
     */
    @Query("UPDATE todos SET title = :title, description = :description WHERE id = :id")
    suspend fun updateContent(id: Long, title: String, description: String)

    /** Targeted update, which avoids a read-modify-write race when toggling the checkbox. */
    @Query("UPDATE todos SET isDone = :isDone WHERE id = :id")
    suspend fun setDone(id: Long, isDone: Boolean)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Long)
}
