package com.hasancbngl.markdownapp.core.data.note

import app.cash.turbine.test
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Instant

class RoomNoteDataSourceTest {

    private class FixedClock(var now: Instant) : Clock {
        override fun now(): Instant = now
    }

    private val created = Instant.fromEpochMilliseconds(1_700_000_000_000)
    private val later = Instant.fromEpochMilliseconds(1_700_000_060_000)

    private val dao = FakeNoteDao()
    private val clock = FixedClock(created)
    private val dataSource = RoomNoteDataSource(dao, clock)

    private suspend fun createdNote(title: String = "Title", content: String = "Body"): Note {
        val id = (dataSource.createNote(title, content) as Result.Success).data
        return (dataSource.getNote(id) as Result.Success).data
    }

    @Test
    fun `createNote stores an unpinned note created and edited now and returns its id`() = runTest {
        val result = dataSource.createNote("Ideas", "- [ ] write")

        val id = (result as Result.Success).data
        assertThat(dataSource.getNote(id)).isEqualTo(
            Result.Success(
                Note(
                    id = id,
                    title = "Ideas",
                    content = "- [ ] write",
                    isPinned = false,
                    createdAt = created,
                    updatedAt = created,
                )
            )
        )
    }

    @Test
    fun `createNote keeps empty and non-Latin text exactly as given`() = runTest {
        listOf("" to "", "👨‍👩‍👧‍👦 İdea" to "café\n\n```\ncode\n```").forEach { (title, content) ->
            val note = createdNote(title, content)
            assertThat(note.title, name = "title").isEqualTo(title)
            assertThat(note.content, name = "content").isEqualTo(content)
        }
    }

    @Test
    fun `duplicate titles create separate notes`() = runTest {
        val first = createdNote(title = "Ideas")
        val second = createdNote(title = "Ideas")

        assertThat(dataSource.observeNotes().first().map { it.id })
            .containsExactly(second.id, first.id)
    }

    @Test
    fun `timestamps are truncated to whole milliseconds`() = runTest {
        clock.now = Instant.fromEpochSeconds(1_700_000_000, nanosecondAdjustment = 123_456_789)

        val note = createdNote()

        assertThat(note.createdAt).isEqualTo(Instant.fromEpochMilliseconds(1_700_000_000_123))
    }

    @Test
    fun `updateNote saves the text and marks the note edited now without touching other fields`() = runTest {
        val note = createdNote()
        dataSource.setPinned(note.id, true)
        clock.now = later

        val result = dataSource.updateNote(note.id, "New title", "New body")

        assertThat(result).isEqualTo(Result.Success(Unit))
        assertThat(dataSource.getNote(note.id)).isEqualTo(
            Result.Success(
                note.copy(title = "New title", content = "New body", isPinned = true, updatedAt = later)
            )
        )
    }

    @Test
    fun `updateNote of a missing note fails with NOT_FOUND and creates nothing`() = runTest {
        val result = dataSource.updateNote(id = 42, title = "t", content = "c")

        assertThat(result).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(dataSource.observeNotes().first()).isEmpty()
    }

    @Test
    fun `setPinned changes only the pin and never the last-edited time`() = runTest {
        val note = createdNote()
        clock.now = later

        assertThat(dataSource.setPinned(note.id, true)).isEqualTo(Result.Success(Unit))
        assertThat(dataSource.getNote(note.id)).isEqualTo(Result.Success(note.copy(isPinned = true)))

        assertThat(dataSource.setPinned(note.id, false)).isEqualTo(Result.Success(Unit))
        assertThat(dataSource.getNote(note.id)).isEqualTo(Result.Success(note))
    }

    @Test
    fun `setPinned of a missing note fails with NOT_FOUND`() = runTest {
        assertThat(dataSource.setPinned(id = 7, isPinned = true))
            .isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `deleteNote removes only that note and a second delete fails with NOT_FOUND`() = runTest {
        val keep = createdNote(title = "Keep")
        val gone = createdNote(title = "Gone")

        assertThat(dataSource.deleteNote(gone.id)).isEqualTo(Result.Success(Unit))
        assertThat(dataSource.deleteNote(gone.id)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(dataSource.observeNotes().first()).containsExactly(keep)
    }

    @Test
    fun `getNote of a missing note fails with NOT_FOUND`() = runTest {
        assertThat(dataSource.getNote(id = 0)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `every operation reports an unexpected database exception as UNKNOWN`() = runTest {
        val note = createdNote()
        dao.failure = IllegalStateException("database closed")

        mapOf(
            "getNote" to suspend { dataSource.getNote(note.id) },
            "createNote" to suspend { dataSource.createNote("t", "c") },
            "updateNote" to suspend { dataSource.updateNote(note.id, "t", "c") },
            "setPinned" to suspend { dataSource.setPinned(note.id, true) },
            "deleteNote" to suspend { dataSource.deleteNote(note.id) },
        ).forEach { (name, call) ->
            assertThat(call(), name = name).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        }
    }

    @Test
    fun `cancellation is rethrown instead of being reported as an error`() = runTest {
        dao.failure = CancellationException("screen closed")

        assertFailure { dataSource.createNote("t", "c") }.isInstanceOf<CancellationException>()
    }

    @Test
    fun `observeNotes re-emits mapped notes in the DAO order when notes change`() = runTest {
        dataSource.observeNotes().test {
            assertThat(awaitItem()).isEmpty()

            val old = createdNote(title = "Old")
            assertThat(awaitItem()).containsExactly(old)

            clock.now = later
            val new = createdNote(title = "New")
            assertThat(awaitItem()).containsExactly(new, old)

            dataSource.setPinned(old.id, true)
            assertThat(awaitItem()).containsExactly(old.copy(isPinned = true), new)
        }
    }

    @Test
    fun `observeNote emits null once the note is deleted`() = runTest {
        val note = createdNote()

        dataSource.observeNote(note.id).test {
            assertThat(awaitItem()).isEqualTo(note)
            dataSource.deleteNote(note.id)
            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun `searchNotes without a searchable word emits an empty list without querying`() = runTest {
        dao.ftsMatches = listOf(entity(id = 1))

        assertThat(dataSource.searchNotes("  ** - ").first()).isEmpty()
        assertThat(dao.ftsExpressions).isEmpty()
    }

    @Test
    fun `searchNotes queries the index with a safe expression and maps the matches`() = runTest {
        dao.ftsMatches = listOf(entity(id = 3, updatedAt = 2), entity(id = 5, updatedAt = 1))

        val result = dataSource.searchNotes("shop\" list").first()

        assertThat(dao.ftsExpressions).containsExactly("\"shop*\" \"list*\"")
        assertThat(result.map { it.id }).containsExactly(3L, 5L)
    }

    @Test
    fun `insertNotes keeps the given pins and times instead of the clock`() = runTest {
        val edited = Instant.fromEpochMilliseconds(1_600_000_000_000)
        val result = dataSource.insertNotes(
            listOf(
                NoteDraft("Welcome", "**hi**", isPinned = true, createdAt = edited, updatedAt = edited),
                NoteDraft("Gift ideas", "- Mum", isPinned = false, createdAt = created, updatedAt = later),
            ),
        )

        assertThat(result).isEqualTo(Result.Success(Unit))
        val stored = dataSource.observeNotes().first()
        assertThat(stored.map { Triple(it.title, it.isPinned, it.updatedAt) }).containsExactly(
            Triple("Welcome", true, edited),
            Triple("Gift ideas", false, later),
        )
    }

    @Test
    fun `a failed insertNotes reports an error and inserts nothing`() = runTest {
        dao.failure = IllegalStateException("database closed")

        val result = dataSource.insertNotes(listOf(NoteDraft("a", "b", false, created, created)))

        assertThat(result).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        dao.failure = null
        assertThat(dataSource.observeNotes().first()).isEmpty()
    }

    private fun entity(id: Long, updatedAt: Long = 0) = NoteEntity(
        id = id,
        title = "t$id",
        content = "c$id",
        isPinned = false,
        createdAt = 0,
        updatedAt = updatedAt,
    )
}
