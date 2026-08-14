package com.hasancbngl.testclaude.ui.list

import app.cash.turbine.test
import com.hasancbngl.testclaude.domain.Todo
import com.hasancbngl.testclaude.util.FakeTodoRepository
import com.hasancbngl.testclaude.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_startsLoadingThenEmitsTodos() = runTest {
        val repository = FakeTodoRepository(listOf(todo(1, "Buy milk")))
        val viewModel = TodoListViewModel(repository)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue(initial.isLoading)
            assertEquals(emptyList<Todo>(), initial.todos)

            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(listOf("Buy milk"), loaded.todos.map { it.title })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun uiState_reportsEmptyListOnlyAfterLoading() = runTest {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)

            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertTrue(loaded.todos.isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onToggleDone_writesThroughToTheRepository() = runTest {
        val repository = FakeTodoRepository(listOf(todo(1, "Buy milk")))
        val viewModel = TodoListViewModel(repository)

        viewModel.onToggleDone(repository.current.first(), isDone = true)
        runCurrent()

        assertTrue(repository.current.single().isDone)
    }

    @Test
    fun onToggleDone_leavesTextUntouched() = runTest {
        val repository = FakeTodoRepository(listOf(todo(1, "Buy milk", "2L oat")))
        val viewModel = TodoListViewModel(repository)

        viewModel.onToggleDone(repository.current.first(), isDone = true)
        runCurrent()

        val stored = repository.current.single()
        assertEquals("Buy milk", stored.title)
        assertEquals("2L oat", stored.description)
    }

    @Test
    fun onDelete_removesTodoAndEmitsDeletedEvent() = runTest {
        val target = todo(1, "Buy milk")
        val repository = FakeTodoRepository(listOf(target))
        val viewModel = TodoListViewModel(repository)

        viewModel.events.test {
            viewModel.onDelete(target)
            runCurrent()

            assertEquals(TodoListEvent.Deleted(target), awaitItem())
            assertTrue(repository.current.isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onUndoDelete_restoresTheTodoWithItsOriginalId() = runTest {
        val first = todo(1, "First")
        val second = todo(2, "Second")
        val repository = FakeTodoRepository(listOf(first, second))
        val viewModel = TodoListViewModel(repository)

        viewModel.onDelete(first)
        runCurrent()
        assertEquals(listOf("Second"), repository.current.map { it.title })

        viewModel.onUndoDelete(first)
        runCurrent()

        assertEquals(listOf("First", "Second"), repository.current.map { it.title })
        assertEquals(listOf(1L, 2L), repository.current.map { it.id })
    }

    private fun todo(id: Long, title: String, description: String = "") =
        Todo(id = id, title = title, description = description, isDone = false)
}
