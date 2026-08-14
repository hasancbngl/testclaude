package com.hasancbngl.testclaude.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.domain.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodoListUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = true,
)

/** One-shot messages for the UI; kept out of [TodoListUiState] so they cannot re-fire on recomposition. */
sealed interface TodoListEvent {
    data class Deleted(val todo: Todo) : TodoListEvent
}

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val repository: TodoRepository,
) : ViewModel() {

    /**
     * [TodoListUiState.isLoading] starts true so the empty-state message does not flash before the
     * database has emitted for the first time.
     */
    val uiState: StateFlow<TodoListUiState> = repository.observeTodos()
        .map { todos -> TodoListUiState(todos = todos, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TodoListUiState(),
        )

    private val _events = Channel<TodoListEvent>(Channel.BUFFERED)
    val events: Flow<TodoListEvent> = _events.receiveAsFlow()

    fun onToggleDone(todo: Todo, isDone: Boolean) {
        viewModelScope.launch { repository.setDone(todo.id, isDone) }
    }

    fun onDelete(todo: Todo) {
        viewModelScope.launch {
            repository.delete(todo.id)
            _events.send(TodoListEvent.Deleted(todo))
        }
    }

    /** Re-inserts the deleted to-do with its original id, so it returns to its old position. */
    fun onUndoDelete(todo: Todo) {
        viewModelScope.launch { repository.restore(todo) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
