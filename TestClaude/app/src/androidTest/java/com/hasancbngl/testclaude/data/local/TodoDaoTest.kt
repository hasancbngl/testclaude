package com.hasancbngl.testclaude.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class TodoDaoTest {

    private lateinit var database: TodoDatabase
    private lateinit var dao: TodoDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TodoDatabase::class.java,
        ).build()
        dao = database.todoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insert_assignsIdAndEmitsFromObserveAll() = runTest {
        val id = dao.insert(todo(title = "Buy milk"))

        assertTrue(id > 0)
        val stored = dao.getById(id)
        assertEquals("Buy milk", stored?.title)
        assertEquals(id, stored?.id)
    }

    @Test
    fun observeAll_emitsInsertionOrderAndReactsToChanges() = runTest {
        dao.observeAll().test {
            assertEquals(emptyList<TodoEntity>(), awaitItem())

            dao.insert(todo(title = "First"))
            assertEquals(listOf("First"), awaitItem().map { it.title })

            dao.insert(todo(title = "Second"))
            assertEquals(listOf("First", "Second"), awaitItem().map { it.title })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setDone_flipsOnlyTheTargetRow() = runTest {
        val first = dao.insert(todo(title = "First"))
        val second = dao.insert(todo(title = "Second"))

        dao.setDone(first, isDone = true)

        assertEquals(true, dao.getById(first)?.isDone)
        assertEquals(false, dao.getById(second)?.isDone)
    }

    @Test
    fun setDone_leavesTextUntouched() = runTest {
        val id = dao.insert(todo(title = "Buy milk", description = "2L oat"))

        dao.setDone(id, isDone = true)

        val stored = dao.getById(id)
        assertEquals("Buy milk", stored?.title)
        assertEquals("2L oat", stored?.description)
    }

    @Test
    fun updateContent_leavesDoneStateUntouched() = runTest {
        val id = dao.insert(todo(title = "Buy milk", isDone = true))

        dao.updateContent(id, title = "Buy oat milk", description = "2L")

        val stored = dao.getById(id)
        assertEquals("Buy oat milk", stored?.title)
        assertEquals("2L", stored?.description)
        assertEquals(true, stored?.isDone)
    }

    @Test
    fun updateContent_affectsOnlyTheTargetRow() = runTest {
        val first = dao.insert(todo(title = "First"))
        val second = dao.insert(todo(title = "Second"))

        dao.updateContent(first, title = "Edited", description = "")

        assertEquals("Edited", dao.getById(first)?.title)
        assertEquals("Second", dao.getById(second)?.title)
    }

    @Test
    fun deleteById_removesTheRow() = runTest {
        val id = dao.insert(todo(title = "Buy milk"))

        dao.deleteById(id)

        assertNull(dao.getById(id))
    }

    @Test
    fun insert_withExplicitId_restoresDeletedRowInItsOriginalPosition() = runTest {
        val first = dao.insert(todo(title = "First"))
        val second = dao.insert(todo(title = "Second"))
        val deleted = dao.getById(first)!!

        dao.deleteById(first)
        assertEquals(listOf("Second"), dao.observeAll().first().map { it.title })

        // Undo: re-inserting the entity as-is keeps its id, so ordering by id restores its place.
        dao.insert(deleted)

        val restored = dao.observeAll().first()
        assertEquals(listOf("First", "Second"), restored.map { it.title })
        assertEquals(listOf(first, second), restored.map { it.id })
    }

    private fun todo(
        title: String,
        description: String = "",
        isDone: Boolean = false,
    ) = TodoEntity(title = title, description = description, isDone = isDone)
}
