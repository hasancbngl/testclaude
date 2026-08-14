package com.hasancbngl.testclaude.ui.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.hasancbngl.testclaude.domain.NEW_TODO_ID
import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.ui.navigation.TodoRoutes
import com.hasancbngl.testclaude.util.FakeTodoRepository
import com.hasancbngl.testclaude.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // --- New to-do mode -------------------------------------------------------------------

    @Test
    fun newTodo_startsEmptyWithSaveDisabled() = runTest {
        val viewModel = newViewModel(FakeTodoRepository())

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isNew)
            assertFalse(state.isLoading)
            assertEquals("", state.title)
            assertFalse(state.isDirty)
            assertFalse(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun newTodo_blankTitleKeepsSaveDisabledEvenWithADescription() = runTest {
        val viewModel = newViewModel(FakeTodoRepository())

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onDescriptionChange("2L oat")

            val state = awaitItem()
            assertTrue(state.isDirty)
            assertFalse(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun newTodo_typingATitleEnablesSave() = runTest {
        val viewModel = newViewModel(FakeTodoRepository())

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onTitleChange("Buy milk")

            val state = awaitItem()
            assertTrue(state.isDirty)
            assertTrue(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun newTodo_nothingIsWrittenBeforeSave() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = newViewModel(repository)

        viewModel.onTitleChange("Buy milk")
        viewModel.onDescriptionChange("2L oat")
        runCurrent()

        assertTrue(repository.current.isEmpty())
    }

    @Test
    fun newTodo_saveInsertsTrimmedContentAndEmitsSaved() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = newViewModel(repository)

        viewModel.events.test {
            viewModel.onTitleChange("  Buy milk  ")
            viewModel.onDescriptionChange("  2L oat  ")
            viewModel.onSave()
            runCurrent()

            assertEquals(TodoDetailEvent.Saved, awaitItem())
            val stored = repository.current.single()
            assertEquals("Buy milk", stored.title)
            assertEquals("2L oat", stored.description)
            assertFalse(stored.isDone)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun newTodo_saveWithBlankTitleDoesNothing() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = newViewModel(repository)

        viewModel.onDescriptionChange("2L oat")
        viewModel.onSave()
        runCurrent()

        assertTrue(repository.current.isEmpty())
    }

    // --- Existing to-do mode --------------------------------------------------------------

    @Test
    fun existingTodo_seedsFieldsFromTheRepositoryAndIsNotDirty() = runTest {
        val repository = FakeTodoRepository(listOf(existing()))
        val viewModel = editViewModel(repository, todoId = 1L)

        viewModel.uiState.test {
            // Initial state is the loading placeholder; the seeded state follows.
            val state = awaitLoaded()
            assertFalse(state.isNew)
            assertFalse(state.isLoading)
            assertEquals("Buy milk", state.title)
            assertEquals("2L oat", state.description)
            assertFalse(state.isDirty)
            assertFalse(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun existingTodo_revertingAnEditClearsDirty() = runTest {
        val repository = FakeTodoRepository(listOf(existing()))
        val viewModel = editViewModel(repository, todoId = 1L)

        viewModel.uiState.test {
            awaitLoaded()

            viewModel.onTitleChange("Buy oat milk")
            assertTrue(awaitItem().isDirty)

            viewModel.onTitleChange("Buy milk")
            val reverted = awaitItem()
            assertFalse(reverted.isDirty)
            assertFalse(reverted.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun existingTodo_saveUpdatesTextAndPreservesDoneState() = runTest {
        val repository = FakeTodoRepository(listOf(existing(isDone = true)))
        val viewModel = editViewModel(repository, todoId = 1L)
        runCurrent()

        viewModel.onTitleChange("Buy oat milk")
        viewModel.onSave()
        runCurrent()

        val stored = repository.current.single()
        assertEquals("Buy oat milk", stored.title)
        assertEquals("2L oat", stored.description)
        assertTrue("save must not clobber isDone", stored.isDone)
    }

    @Test
    fun existingTodo_missingRowEmitsNotFound() = runTest {
        val viewModel = editViewModel(FakeTodoRepository(), todoId = 404L)

        viewModel.events.test {
            runCurrent()
            assertEquals(TodoDetailEvent.NotFound, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Process death --------------------------------------------------------------------

    @Test
    fun processDeath_restoresDraftsAndKeepsThemDirty() = runTest {
        val repository = FakeTodoRepository(listOf(existing()))
        // A handle as the system would hand it back: the user's in-flight edit, already seeded.
        val restored = SavedStateHandle(
            mapOf(
                TodoRoutes.ARG_TODO_ID to 1L,
                "draft_title" to "Buy oat milk",
                "draft_description" to "2L oat",
                "seeded_from_database" to true,
            ),
        )
        val viewModel = TodoDetailViewModel(repository, restored)

        viewModel.uiState.test {
            val state = awaitLoaded()
            // The typed text survived, and the baseline came back from the database.
            assertEquals("Buy oat milk", state.title)
            assertTrue(state.isDirty)
            assertTrue(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun processDeath_unchangedDraftIsNotReportedDirty() = runTest {
        val repository = FakeTodoRepository(listOf(existing()))
        val restored = SavedStateHandle(
            mapOf(
                TodoRoutes.ARG_TODO_ID to 1L,
                "draft_title" to "Buy milk",
                "draft_description" to "2L oat",
                "seeded_from_database" to true,
            ),
        )
        val viewModel = TodoDetailViewModel(repository, restored)

        viewModel.uiState.test {
            val state = awaitLoaded()
            assertFalse("restored text matching the database is not an edit", state.isDirty)
            assertFalse(state.canSave)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Helpers --------------------------------------------------------------------------

    /** Consumes emissions until the row has been read from the repository. */
    private suspend fun app.cash.turbine.ReceiveTurbine<TodoDetailUiState>.awaitLoaded():
        TodoDetailUiState {
        var state = awaitItem()
        while (state.isLoading) state = awaitItem()
        return state
    }

    private fun TestScope.newViewModel(repository: FakeTodoRepository) = TodoDetailViewModel(
        repository,
        SavedStateHandle(mapOf(TodoRoutes.ARG_TODO_ID to NEW_TODO_ID)),
    )

    private fun TestScope.editViewModel(repository: FakeTodoRepository, todoId: Long) =
        TodoDetailViewModel(
            repository,
            SavedStateHandle(mapOf(TodoRoutes.ARG_TODO_ID to todoId)),
        )

    private fun existing(isDone: Boolean = false) =
        Todo(id = 1L, title = "Buy milk", description = "2L oat", isDone = isDone)
}
