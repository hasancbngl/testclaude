package com.hasancbngl.testclaude.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.testclaude.domain.NEW_TODO_ID
import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.domain.TodoRepository
import com.hasancbngl.testclaude.ui.navigation.TodoRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodoDetailUiState(
    val title: String = "",
    val description: String = "",
    val isNew: Boolean = true,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDirty: Boolean = false,
    val canSave: Boolean = false,
)

sealed interface TodoDetailEvent {
    /** The to-do was written to the database; the screen should close. */
    data object Saved : TodoDetailEvent

    /** The to-do was deleted while this screen was open; the screen should close. */
    data object NotFound : TodoDetailEvent
}

/**
 * Nothing is written to the database until [onSave] is called.
 *
 * Both the in-flight text and the values it is compared against live in [SavedStateHandle], so a
 * configuration change or process death restores the editor exactly as the user left it — including
 * whether it counts as dirty.
 */
@HiltViewModel
class TodoDetailViewModel @Inject constructor(
    private val repository: TodoRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val todoId: Long = savedStateHandle[TodoRoutes.ARG_TODO_ID] ?: NEW_TODO_ID
    private val isNew: Boolean = todoId == NEW_TODO_ID

    private val title: StateFlow<String> = savedStateHandle.getStateFlow(KEY_TITLE, "")
    private val description: StateFlow<String> = savedStateHandle.getStateFlow(KEY_DESCRIPTION, "")
    private val originalTitle: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_ORIGINAL_TITLE, "")
    private val originalDescription: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_ORIGINAL_DESCRIPTION, "")

    private val isLoading = MutableStateFlow(!isNew)
    private val isSaving = MutableStateFlow(false)

    private val _events = Channel<TodoDetailEvent>(Channel.BUFFERED)
    val events: Flow<TodoDetailEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<TodoDetailUiState> = combine(
        combine(title, description, ::Pair),
        combine(originalTitle, originalDescription, ::Pair),
        combine(isLoading, isSaving, ::Pair),
    ) { draft, original, status ->
        val (currentTitle, currentDescription) = draft
        val (loading, saving) = status
        val dirty = draft != original
        TodoDetailUiState(
            title = currentTitle,
            description = currentDescription,
            isNew = isNew,
            isLoading = loading,
            isSaving = saving,
            isDirty = dirty,
            canSave = dirty && currentTitle.isNotBlank() && !loading && !saving,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TodoDetailUiState(isNew = isNew, isLoading = !isNew),
    )

    init {
        if (!isNew) loadExistingTodo()
    }

    private fun loadExistingTodo() {
        viewModelScope.launch {
            val todo = repository.getTodo(todoId)
            if (todo == null) {
                _events.send(TodoDetailEvent.NotFound)
                return@launch
            }
            // Always refresh the comparison baseline from the database.
            savedStateHandle[KEY_ORIGINAL_TITLE] = todo.title
            savedStateHandle[KEY_ORIGINAL_DESCRIPTION] = todo.description
            // Seed the editable fields only once, so a restore after process death is not
            // overwritten by the stored values.
            if (savedStateHandle.get<Boolean>(KEY_SEEDED) != true) {
                savedStateHandle[KEY_TITLE] = todo.title
                savedStateHandle[KEY_DESCRIPTION] = todo.description
                savedStateHandle[KEY_SEEDED] = true
            }
            isLoading.value = false
        }
    }

    fun onTitleChange(value: String) {
        savedStateHandle[KEY_TITLE] = value
    }

    fun onDescriptionChange(value: String) {
        savedStateHandle[KEY_DESCRIPTION] = value
    }

    fun onSave() {
        // Read the source flows rather than uiState, whose value is only current while collected.
        if (!canSaveNow()) return
        isSaving.value = true
        viewModelScope.launch {
            val newTitle = title.value.trim()
            val newDescription = description.value.trim()
            if (isNew) {
                repository.insert(Todo(title = newTitle, description = newDescription))
            } else {
                repository.updateContent(todoId, newTitle, newDescription)
            }
            _events.send(TodoDetailEvent.Saved)
        }
    }

    private fun canSaveNow(): Boolean {
        if (isLoading.value || isSaving.value) return false
        if (title.value.isBlank()) return false
        return title.value != originalTitle.value || description.value != originalDescription.value
    }

    private companion object {
        const val KEY_TITLE = "draft_title"
        const val KEY_DESCRIPTION = "draft_description"
        const val KEY_ORIGINAL_TITLE = "original_title"
        const val KEY_ORIGINAL_DESCRIPTION = "original_description"
        const val KEY_SEEDED = "seeded_from_database"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
