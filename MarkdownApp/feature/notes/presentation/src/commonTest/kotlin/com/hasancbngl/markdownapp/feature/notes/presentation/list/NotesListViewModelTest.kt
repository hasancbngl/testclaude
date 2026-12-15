package com.hasancbngl.markdownapp.feature.notes.presentation.list

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.markdownapp.core.domain.locale.AppLanguage
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.preferences.FirstLaunchPreferences
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNote
import com.hasancbngl.markdownapp.feature.notes.domain.samples.SeedSampleNotes
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_generic
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_not_markdown
import com.hasancbngl.markdownapp.feature.notes.presentation.importnote.PickedFile
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

class NotesListViewModelTest {

    private val now = Instant.parse("2026-12-15T12:00:00Z")
    private val clock = MutableStateFlow(now)
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun note(id: Long, title: String, content: String = "", pinned: Boolean = false, editedAgo: Duration = 1.hours) =
        Note(id, title, content, pinned, createdAt = now - editedAgo, updatedAt = now - editedAgo)

    /** Sample notes already seeded, unless a test says otherwise. */
    private class FakePreferences(var seeded: Boolean = true, val suspendOnRead: Boolean = false) : FirstLaunchPreferences {
        override suspend fun areSampleNotesSeeded(): Result<Boolean, DataError.Local> {
            // Real DataStore reads suspend on I/O, letting other collectors start meanwhile.
            if (suspendOnRead) kotlinx.coroutines.yield()
            return Result.Success(seeded)
        }
        override suspend fun setSampleNotesSeeded(): EmptyResult<DataError.Local> {
            seeded = true
            return Result.Success(Unit)
        }
    }

    private fun viewModel(data: FakeNoteLocalDataSource, preferences: FakePreferences = FakePreferences()) = NotesListViewModel(
        notes = data,
        importNote = ImportNote(data),
        seedSampleNotes = SeedSampleNotes(data, preferences, object : Clock {
            override fun now() = now
        }, deviceLanguage = { AppLanguage.English }),
        ticker = NowTicker { clock },
        timeZone = TimeZone.UTC,
        previewDispatcher = dispatcher,
    )

    /** Keeps the state subscribed (it is shared WhileSubscribed) for the rest of the test. */
    private fun TestScope.subscribe(vm: NotesListViewModel) {
        backgroundScope.launch(dispatcher) { vm.state.collect {} }
    }

    @Test
    fun `before the first emission the list is loading and not shown as empty`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        assertThat(vm.state.value.isLoading).isTrue()
        assertThat(vm.state.value.isEmpty).isFalse()
    }

    @Test
    fun `on first launch the list opens with the sample notes and never shows the empty state`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(), FakePreferences(seeded = false))
        val seen = mutableListOf<NotesListState>()
        backgroundScope.launch(dispatcher) { vm.state.collect { seen += it } }
        assertThat(seen.none { it.isEmpty }).isTrue()
        assertThat(seen.last().pinned.map { it.title }).containsExactly("Welcome to Marky", "To-do")
        assertThat(seen.last().recent).hasSize(6)
    }

    @Test
    fun `seeded notes show their designed age even though seeding takes time`() = runTest {
        var current = now
        val data = FakeNoteLocalDataSource()
        val vm = NotesListViewModel(
            notes = data,
            importNote = ImportNote(data),
            // Reading the clock to seed takes a second; the ticker reads the time when subscribed.
            seedSampleNotes = SeedSampleNotes(data, FakePreferences(seeded = false, suspendOnRead = true), object : Clock {
                override fun now(): Instant {
                    current += 1.seconds
                    return current
                }
            }, deviceLanguage = { AppLanguage.English }),
            ticker = NowTicker { kotlinx.coroutines.flow.flow { emit(current) } },
            timeZone = TimeZone.UTC,
            previewDispatcher = dispatcher,
        )
        subscribe(vm)
        assertThat(vm.state.value.pinned.first().edited).isEqualTo(RelativeTime.Minutes(2))
    }

    @Test
    fun `no notes shows the empty state`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        assertThat(vm.state.value.isEmpty).isTrue()
    }

    @Test
    fun `pinned and recent notes are split keeping the storage order`() = runTest {
        val data = FakeNoteLocalDataSource(
            listOf(
                note(1, "Old pinned", pinned = true, editedAgo = 5.hours),
                note(2, "Recent", editedAgo = 2.minutes),
                note(3, "New pinned", pinned = true, editedAgo = 1.hours),
                note(4, "Older", editedAgo = 3.hours),
            ),
        )
        val vm = viewModel(data)
        subscribe(vm)
        assertThat(vm.state.value.pinned.map { it.title }).containsExactly("New pinned", "Old pinned")
        assertThat(vm.state.value.recent.map { it.title }).containsExactly("Recent", "Older")
        assertThat(vm.state.value.isEmpty).isFalse()
    }

    @Test
    fun `cards show the text without Markdown syntax and the time since the edit`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(1, "To-do", "- [ ] Call **landlord**\n- [x] Buy filters", editedAgo = 2.minutes))))
        subscribe(vm)
        assertThat(vm.state.value.recent.single()).isEqualTo(
            NoteCardUi(1, "To-do", "Call landlord · Buy filters", RelativeTime.Minutes(2)),
        )
    }

    @Test
    fun `times move on with each tick without the notes changing`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(1, "a", editedAgo = 30.seconds))))
        subscribe(vm)
        assertThat(vm.state.value.recent.single().edited).isEqualTo(RelativeTime.JustNow)
        clock.value = now + 5.minutes
        assertThat(vm.state.value.recent.single().edited).isEqualTo(RelativeTime.Minutes(5))
    }

    @Test
    fun `new note creates one empty note and opens it for writing`() = runTest {
        val data = FakeNoteLocalDataSource()
        val vm = viewModel(data)
        vm.events.test {
            vm.onAction(NotesListAction.OnNewNoteClick)
            assertThat(awaitItem()).isEqualTo(NotesListEvent.OpenNewNote(1))
        }
        assertThat(data.stored.single().let { it.title to it.content }).isEqualTo("" to "")
    }

    @Test
    fun `a double tap while the note is being created creates only one note`() = runTest {
        val data = FakeNoteLocalDataSource().apply { createGate = CompletableDeferred() }
        val vm = viewModel(data)
        vm.events.test {
            vm.onAction(NotesListAction.OnNewNoteClick)
            vm.onAction(NotesListAction.OnNewNoteClick)
            data.createGate!!.complete(Unit)
            assertThat(awaitItem()).isEqualTo(NotesListEvent.OpenNewNote(1))
            expectNoEvents()
        }
        assertThat(data.stored).hasSize(1)
    }

    @Test
    fun `a failed create opens nothing and a later tap can try again`() = runTest {
        val data = FakeNoteLocalDataSource().apply { createError = DataError.Local.DISK_FULL }
        val vm = viewModel(data)
        vm.events.test {
            vm.onAction(NotesListAction.OnNewNoteClick)
            expectNoEvents()
            data.createError = null
            vm.onAction(NotesListAction.OnNewNoteClick)
            assertThat(awaitItem()).isEqualTo(NotesListEvent.OpenNewNote(1))
        }
    }

    @Test
    fun `an imported file becomes a note on the list without a snackbar`() = runTest {
        val data = FakeNoteLocalDataSource()
        val vm = viewModel(data)
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Content("Meeting notes.md", "## Q1".encodeToByteArray())))
        assertThat(vm.state.value.recent.map { it.title }).containsExactly("Meeting notes")
        assertThat(vm.state.value.importError).isNull()
    }

    @Test
    fun `a non-markdown file shows the designed snackbar naming the file`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Content("notes.pdf", byteArrayOf(1))))
        assertThat(vm.state.value.importError).isEqualTo(UiText.Resource(Res.string.import_error_not_markdown, arrayOf("notes.pdf")))
    }

    @Test
    fun `an unreadable file and a failed save show the generic snackbar`() = runTest {
        val data = FakeNoteLocalDataSource()
        val vm = viewModel(data)
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("locked.md")))
        assertThat(vm.state.value.importError).isEqualTo(UiText.Resource(Res.string.import_error_generic, arrayOf("locked.md")))

        data.createError = DataError.Local.DISK_FULL
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Content("full.md", byteArrayOf(65))))
        assertThat(vm.state.value.importError).isEqualTo(UiText.Resource(Res.string.import_error_generic, arrayOf("full.md")))
    }

    @Test
    fun `the snackbar hides exactly four seconds after it appears`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("a.md")))
        advanceTimeBy(4.seconds - 1.milliseconds)
        runCurrent()
        assertThat(vm.state.value.importError).isNotNull()
        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertThat(vm.state.value.importError).isNull()
    }

    @Test
    fun `a second failure restarts the four seconds`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("a.md")))
        advanceTimeBy(3.seconds)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("b.md")))
        advanceTimeBy(2.seconds)
        runCurrent()
        assertThat(vm.state.value.importError).isEqualTo(UiText.Resource(Res.string.import_error_generic, arrayOf("b.md")))
        advanceTimeBy(2.seconds)
        runCurrent()
        assertThat(vm.state.value.importError).isNull()
    }

    @Test
    fun `dismissing hides the snackbar at once and a stale timer does not hide a later one`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("a.md")))
        advanceTimeBy(3.seconds)
        vm.onAction(NotesListAction.OnSnackbarDismiss)
        assertThat(vm.state.value.importError).isNull()
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("b.md")))
        advanceTimeBy(1500.milliseconds)
        runCurrent()
        assertThat(vm.state.value.importError).isNotNull()
    }

    @Test
    fun `picking another file clears the previous error first`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource())
        subscribe(vm)
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Unreadable("a.md")))
        vm.onAction(NotesListAction.OnFilePicked(PickedFile.Content("ok.md", "x".encodeToByteArray())))
        assertThat(vm.state.value.importError).isNull()
        assertThat(vm.state.value.recent).hasSize(1)
        assertThat(vm.state.value.pinned).isEmpty()
    }
}
