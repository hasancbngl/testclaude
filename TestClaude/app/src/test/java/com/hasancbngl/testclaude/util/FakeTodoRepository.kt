package com.hasancbngl.testclaude.util

import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.domain.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory stand-in for the Room-backed repository, mirroring its id and update semantics. */
class FakeTodoRepository(initial: List<Todo> = emptyList()) : TodoRepository {

    private val todos = MutableStateFlow(initial)
    private var nextId: Long = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    val current: List<Todo> get() = todos.value

    override fun observeTodos(): Flow<List<Todo>> = todos.asStateFlow()

    override suspend fun getTodo(id: Long): Todo? = todos.value.firstOrNull { it.id == id }

    override suspend fun insert(todo: Todo): Long {
        val id = nextId++
        todos.update { it + todo.copy(id = id) }
        return id
    }

    override suspend fun restore(todo: Todo) {
        todos.update { (it + todo).sortedBy(Todo::id) }
    }

    override suspend fun updateContent(id: Long, title: String, description: String) {
        todos.update { list ->
            list.map { if (it.id == id) it.copy(title = title, description = description) else it }
        }
    }

    override suspend fun setDone(id: Long, isDone: Boolean) {
        todos.update { list -> list.map { if (it.id == id) it.copy(isDone = isDone) else it } }
    }

    override suspend fun delete(id: Long) {
        todos.update { list -> list.filterNot { it.id == id } }
    }
}
