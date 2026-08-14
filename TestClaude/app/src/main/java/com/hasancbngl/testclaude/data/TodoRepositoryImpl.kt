package com.hasancbngl.testclaude.data

import com.hasancbngl.testclaude.data.local.TodoDao
import com.hasancbngl.testclaude.data.local.TodoEntity
import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.domain.TodoRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room already runs suspend and Flow DAO work off the main thread, so no dispatcher hopping is
 * needed here.
 */
@Singleton
class TodoRepositoryImpl @Inject constructor(
    private val dao: TodoDao,
) : TodoRepository {

    override fun observeTodos(): Flow<List<Todo>> =
        dao.observeAll().map { entities -> entities.map(TodoEntity::toDomain) }

    override suspend fun getTodo(id: Long): Todo? = dao.getById(id)?.toDomain()

    override suspend fun insert(todo: Todo): Long = dao.insert(todo.toEntity(generateId = true))

    override suspend fun restore(todo: Todo) {
        dao.insert(todo.toEntity(generateId = false))
    }

    override suspend fun updateContent(id: Long, title: String, description: String) {
        dao.updateContent(id, title, description)
    }

    override suspend fun setDone(id: Long, isDone: Boolean) {
        dao.setDone(id, isDone)
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}

private fun TodoEntity.toDomain() = Todo(
    id = id,
    title = title,
    description = description,
    isDone = isDone,
)

/**
 * @param generateId when true the id is zeroed so Room assigns a fresh one; when false the existing
 *   id is preserved, which is what undo-delete needs.
 */
private fun Todo.toEntity(generateId: Boolean) = TodoEntity(
    id = if (generateId) 0L else id,
    title = title,
    description = description,
    isDone = isDone,
)
