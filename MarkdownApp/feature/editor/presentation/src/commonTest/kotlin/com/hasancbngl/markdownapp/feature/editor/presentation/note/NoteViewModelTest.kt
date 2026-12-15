package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.markdownapp.core.designsystem.component.MarkdownFormat
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.markdown.MdBlock
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction
import com.hasancbngl.markdownapp.feature.editor.presentation.export.ExportResult
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

class NoteViewModelTest {

    private val now = Instant.parse("2026-12-15T12:00:00Z")
    private val clock = MutableStateFlow(now)
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun note(title: String = "Trip", content: String = "## Packing\n- [ ] Passport", pinned: Boolean = false) =
        Note(1, title, content, pinned, createdAt = now - 3.minutes, updatedAt = now - 3.minutes)

    private fun viewModel(
        data: FakeNoteLocalDataSource,
        handle: SavedStateHandle = SavedStateHandle(mapOf(NoteViewModel.KEY_ID to 1L)),
    ) = NoteViewModel(
        savedStateHandle = handle,
        notes = data,
        ticker = NowTicker { clock },
        timeZone = TimeZone.UTC,
        applicationScope = CoroutineScope(dispatcher),
        parseDispatcher = dispatcher,
    )

    /** Types like the keyboard would; Compose sends snapshot notifications every frame. */
    private fun TestScope.type(field: TextFieldState, text: String) {
        field.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    private fun TestScope.select(field: TextFieldState, start: Int, end: Int) {
        field.edit { selection = TextRange(start, end) }
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    /** Clears the ViewModel the way leaving the screen does. */
    private fun leave(vm: NoteViewModel) {
        ViewModelStore().apply { put("note", vm) }.clear()
    }

    @Test
    fun `a note that does not exist closes the screen`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(emptyList()))
        vm.events.test { assertThat(awaitItem()).isEqualTo(NoteEvent.NoteGone) }
        assertThat(vm.state.value.isLoaded).isFalse()
    }

    @Test
    fun `an existing note opens in preview with its text parsed and its edit time`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        assertThat(vm.title.text.toString()).isEqualTo("Trip")
        with(vm.state.value) {
            assertThat(mode).isEqualTo(NoteMode.Preview)
            assertThat(document.blocks.map { it::class }).containsExactly(MdBlock.Heading::class, MdBlock.Checklist::class)
            assertThat(edited).isEqualTo(RelativeTime.Minutes(3))
            assertThat(bodyFocusRequest).isEqualTo(0)
        }
    }

    @Test
    fun `a new note opens in edit and asks for the caret in the text`() = runTest {
        val vm = viewModel(
            FakeNoteLocalDataSource(listOf(note("", ""))),
            SavedStateHandle(mapOf(NoteViewModel.KEY_ID to 1L, NoteViewModel.KEY_START_IN_EDIT to true)),
        )
        assertThat(vm.state.value.mode).isEqualTo(NoteMode.Edit)
        assertThat(vm.state.value.bodyFocusRequest).isEqualTo(1)
    }

    @Test
    fun `the mode chosen before process death wins over the route's start mode`() = runTest {
        val handle = SavedStateHandle(mapOf(NoteViewModel.KEY_ID to 1L, NoteViewModel.KEY_START_IN_EDIT to true))
        val beforeDeath = viewModel(FakeNoteLocalDataSource(listOf(note())), handle)
        assertThat(beforeDeath.state.value.mode).isEqualTo(NoteMode.Edit)
        beforeDeath.onAction(NoteAction.OnModeChange(NoteMode.Preview))

        val restored = viewModel(FakeNoteLocalDataSource(listOf(note())), handle)
        assertThat(restored.state.value.mode).isEqualTo(NoteMode.Preview)
    }

    @Test
    fun `opening a note never counts as an edit`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        viewModel(data)
        advanceTimeBy(5.minutes)
        assertThat(data.updates).isEmpty()
    }

    @Test
    fun `typing saves once 400 ms after the last keystroke`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        type(vm.body, "a")
        advanceTimeBy(300.milliseconds)
        type(vm.body, "ab")
        advanceTimeBy(399.milliseconds)
        runCurrent()
        assertThat(data.updates).isEmpty()
        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertThat(data.updates).containsExactly("Trip" to "ab")
    }

    @Test
    fun `typing back the saved text saves nothing`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note(content = "x")))
        val vm = viewModel(data)
        type(vm.body, "xy")
        type(vm.body, "x")
        advanceTimeBy(1.minutes)
        assertThat(data.updates).isEmpty()
    }

    @Test
    fun `a failed save is retried with the next change`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note())).apply { updateError = DataError.Local.DISK_FULL }
        val vm = viewModel(data)
        type(vm.title, "Lisbon")
        advanceTimeBy(1.minutes)
        data.updateError = null
        type(vm.body, "🧴 sunscreen")
        advanceTimeBy(1.minutes)
        assertThat(data.updates).containsExactly("Lisbon" to "🧴 sunscreen")
    }

    @Test
    fun `switching mode saves pending edits without waiting`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        type(vm.body, "new text")
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        assertThat(data.updates).containsExactly("Trip" to "new text")
    }

    @Test
    fun `switching to edit asks for the caret and to preview does not`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        assertThat(vm.state.value.bodyFocusRequest).isEqualTo(1)
        vm.onAction(NoteAction.OnModeChange(NoteMode.Preview))
        assertThat(vm.state.value.bodyFocusRequest).isEqualTo(1)
    }

    @Test
    fun `preview follows the text`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        type(vm.body, "> quote")
        assertThat(vm.state.value.document.blocks.single()::class).isEqualTo(MdBlock.Quote::class)
    }

    @Test
    fun `the toolbar shows the formats of the selection`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(content = "a **bold** b"))))
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        select(vm.body, 5, 5)
        assertThat(vm.state.value.activeFormats).isEqualTo(setOf(FormatAction.Bold))
        select(vm.body, 0, 0)
        assertThat(vm.state.value.activeFormats).isEmpty()
    }

    @Test
    fun `a format wraps the selection and keeps it selected`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(content = "make me bold"))))
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        select(vm.body, 8, 12)
        vm.onAction(NoteAction.OnFormatClick(FormatAction.Bold))
        assertThat(vm.body.text.toString()).isEqualTo("make me **bold**")
        assertThat(vm.body.selection).isEqualTo(TextRange(10, 14))
    }

    @Test
    fun `formats do nothing in preview or while the title is focused`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(content = "text"))))
        vm.onAction(NoteAction.OnFormatClick(FormatAction.Heading))
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.onAction(NoteAction.OnTitleFocusChange(true))
        vm.onAction(NoteAction.OnFormatClick(FormatAction.Heading))
        assertThat(vm.body.text.toString()).isEqualTo("text")
    }

    @Test
    fun `ticking a checklist item flips only its marker and gets saved`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note(content = "- [ ] 🧴 Sunscreen\n- [x] Hat")))
        val vm = viewModel(data)
        val items = (vm.state.value.document.blocks.single() as MdBlock.Checklist).items
        vm.onAction(NoteAction.OnChecklistToggle(items[0].checkboxOffset))
        vm.onAction(NoteAction.OnChecklistToggle(items[1].checkboxOffset))
        assertThat(vm.body.text.toString()).isEqualTo("- [x] 🧴 Sunscreen\n- [ ] Hat")
        Snapshot.sendApplyNotifications()
        advanceTimeBy(1.minutes)
        assertThat(data.updates).containsExactly("Trip" to "- [x] 🧴 Sunscreen\n- [ ] Hat")
    }

    @Test
    fun `a stale checklist offset leaves the text alone`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note(content = "- [ ] a"))))
        listOf(-1, 0, 3, 7, Int.MAX_VALUE).forEach { vm.onAction(NoteAction.OnChecklistToggle(it)) }
        assertThat(vm.body.text.toString()).isEqualTo("- [ ] a")
    }

    @Test
    fun `the menu opens and closes and pinning closes it`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.onAction(NoteAction.OnMoreClick)
        assertThat(vm.state.value.isMenuOpen).isTrue()
        vm.onAction(NoteAction.OnMenuDismiss)
        assertThat(vm.state.value.isMenuOpen).isFalse()
        vm.onAction(NoteAction.OnMoreClick)
        vm.onAction(NoteAction.OnPinClick)
        assertThat(vm.state.value.isMenuOpen).isFalse()
        assertThat(vm.state.value.isPinned).isTrue()
        assertThat(data.note(1)!!.updatedAt).isEqualTo(now - 3.minutes)
        vm.onAction(NoteAction.OnPinClick)
        assertThat(vm.state.value.isPinned).isFalse()
    }

    @Test
    fun `a failed pin keeps the note unpinned`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note())).apply { pinError = DataError.Local.UNKNOWN }
        val vm = viewModel(data)
        vm.onAction(NoteAction.OnPinClick)
        assertThat(vm.state.value.isPinned).isFalse()
    }

    @Test
    fun `the edit time moves on with the clock and after a save`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        clock.value = now + 7.minutes
        assertThat(vm.state.value.edited).isEqualTo(RelativeTime.Minutes(10))
        data.editedAt = now + 7.minutes
        type(vm.body, "changed")
        advanceTimeBy(1.minutes)
        assertThat(vm.state.value.edited).isEqualTo(RelativeTime.JustNow)
    }

    @Test
    fun `a note deleted elsewhere closes the screen`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.events.test {
            data.deleteExternally(1)
            assertThat(awaitItem()).isEqualTo(NoteEvent.NoteGone)
        }
    }

    @Test
    fun `leaving saves the last edit at once`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        type(vm.body, "last words")
        leave(vm)
        assertThat(data.updates).containsExactly("Trip" to "last words")
        assertThat(data.deleted).isEmpty()
    }

    @Test
    fun `leaving a note whose title and text are blank deletes it`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note("", "")))
        val vm = viewModel(data)
        type(vm.title, "  ")
        type(vm.body, "\n\t")
        leave(vm)
        assertThat(data.deleted).containsExactly(1L)
    }

    @Test
    fun `a note with only a title or only text is kept`() = runTest {
        listOf("Title" to "", "" to "text").forEach { (title, body) ->
            val data = FakeNoteLocalDataSource(listOf(note(title, body)))
            leave(viewModel(data))
            assertThat(data.deleted, name = "title=\"$title\" body=\"$body\"").isEmpty()
        }
    }

    @Test
    fun `leaving before the note loaded touches nothing`() = runTest {
        val data = FakeNoteLocalDataSource(emptyList())
        leave(viewModel(data))
        assertThat(data.deleted).isEmpty()
        assertThat(data.updates).isEmpty()
    }

    // ---- Export ----

    @Test
    fun `export hands over the text typed just now and stores the same text`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.events.test {
            type(vm.title, "Çay ☕ 👍🏽")
            type(vm.body, "# New\n- [x] done")
            vm.onAction(NoteAction.OnExportClick)
            assertThat(awaitItem()).isEqualTo(NoteEvent.Export("Çay ☕ 👍🏽", "# New\n- [x] done"))
        }
        assertThat(data.updates.last()).isEqualTo("Çay ☕ 👍🏽" to "# New\n- [x] done")
    }

    @Test
    fun `export still goes ahead when saving the text fails`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note())).apply { updateError = DataError.Local.DISK_FULL }
        val vm = viewModel(data)
        vm.events.test {
            type(vm.body, "unsaved")
            vm.onAction(NoteAction.OnExportClick)
            assertThat(awaitItem()).isEqualTo(NoteEvent.Export("Trip", "unsaved"))
        }
    }

    @Test
    fun `export closes the menu`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        vm.onAction(NoteAction.OnMoreClick)
        vm.events.test {
            vm.onAction(NoteAction.OnExportClick)
            awaitItem()
        }
        assertThat(vm.state.value.isMenuOpen).isFalse()
    }

    @Test
    fun `export before the note has loaded exports nothing`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(emptyList()))
        vm.events.test {
            assertThat(awaitItem()).isEqualTo(NoteEvent.NoteGone)
            vm.onAction(NoteAction.OnExportClick)
            expectNoEvents()
        }
    }

    @Test
    fun `a failed export shows the snackbar for 4 seconds with the note's current title`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        type(vm.title, "Renamed")
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        assertThat(vm.state.value.exportFailedTitle).isEqualTo("Renamed")
        advanceTimeBy(3_999.milliseconds)
        assertThat(vm.state.value.exportFailedTitle).isEqualTo("Renamed")
        advanceTimeBy(2.milliseconds)
        assertThat(vm.state.value.exportFailedTitle).isNull()
    }

    @Test
    fun `a second failure restarts the 4 seconds`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        advanceTimeBy(3.seconds)
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        advanceTimeBy(3.seconds)
        assertThat(vm.state.value.exportFailedTitle).isEqualTo("Trip")
        advanceTimeBy(1.seconds + 1.milliseconds)
        assertThat(vm.state.value.exportFailedTitle).isNull()
    }

    @Test
    fun `a finished or cancelled export shows no snackbar`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        listOf(ExportResult.Exported, ExportResult.Cancelled).forEach { result ->
            vm.onAction(NoteAction.OnExportResult(result))
            assertThat(vm.state.value.exportFailedTitle, name = "result=$result").isNull()
        }
    }

    @Test
    fun `dismissing hides the snackbar and a stale timeout does not matter`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        vm.onAction(NoteAction.OnSnackbarDismiss)
        assertThat(vm.state.value.exportFailedTitle).isNull()
        advanceTimeBy(2.seconds)
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        advanceTimeBy(3.seconds)
        assertThat(vm.state.value.exportFailedTitle).isEqualTo("Trip")
    }

    @Test
    fun `starting a new export hides the previous failure`() = runTest {
        val vm = viewModel(FakeNoteLocalDataSource(listOf(note())))
        vm.onAction(NoteAction.OnExportResult(ExportResult.Failed))
        vm.events.test {
            vm.onAction(NoteAction.OnExportClick)
            awaitItem()
        }
        assertThat(vm.state.value.exportFailedTitle).isNull()
    }

    // ---- Delete ----

    @Test
    fun `delete asks first and closes the menu without deleting`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.onAction(NoteAction.OnMoreClick)
        vm.onAction(NoteAction.OnDeleteClick)
        assertThat(vm.state.value.isDeleteDialogOpen).isTrue()
        assertThat(vm.state.value.isMenuOpen).isFalse()
        assertThat(data.deleted).isEmpty()
    }

    @Test
    fun `cancelling the dialog keeps the note`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.onAction(NoteAction.OnDeleteClick)
        vm.onAction(NoteAction.OnDeleteDismiss)
        assertThat(vm.state.value.isDeleteDialogOpen).isFalse()
        assertThat(data.deleted).isEmpty()
    }

    @Test
    fun `confirming deletes the note and leaves the screen exactly once`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.events.test {
            vm.onAction(NoteAction.OnDeleteClick)
            vm.onAction(NoteAction.OnDeleteConfirm)
            // The stored note disappearing must not send a second NoteGone (it would pop twice).
            assertThat(awaitItem()).isEqualTo(NoteEvent.NoteGone)
            expectNoEvents()
        }
        assertThat(data.deleted).containsExactly(1L)
    }

    @Test
    fun `a double tap on Delete deletes once`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        vm.onAction(NoteAction.OnDeleteClick)
        vm.onAction(NoteAction.OnDeleteConfirm)
        vm.onAction(NoteAction.OnDeleteConfirm)
        assertThat(data.deleted).containsExactly(1L)
    }

    @Test
    fun `a confirm without the dialog open deletes nothing`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        viewModel(data).onAction(NoteAction.OnDeleteConfirm)
        assertThat(data.deleted).isEmpty()
    }

    @Test
    fun `a failed delete closes the dialog and stays on the note and keeps saving`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note())).apply { deleteError = DataError.Local.UNKNOWN }
        val vm = viewModel(data)
        vm.events.test {
            vm.onAction(NoteAction.OnDeleteClick)
            vm.onAction(NoteAction.OnDeleteConfirm)
            expectNoEvents()
        }
        assertThat(vm.state.value.isDeleteDialogOpen).isFalse()
        type(vm.body, "still here")
        advanceTimeBy(401.milliseconds)
        assertThat(data.updates.last()).isEqualTo("Trip" to "still here")
    }

    @Test
    fun `an autosave still pending when the note is deleted writes nothing`() = runTest {
        val data = FakeNoteLocalDataSource(listOf(note()))
        val vm = viewModel(data)
        type(vm.body, "typed just before deleting")
        vm.onAction(NoteAction.OnDeleteClick)
        vm.onAction(NoteAction.OnDeleteConfirm)
        advanceTimeBy(1.seconds)
        assertThat(data.updates).isEmpty()
    }

    @Test
    fun `leaving after a delete neither saves nor deletes again`() = runTest {
        listOf("Trip" to "typed", "" to "").forEach { (title, body) ->
            val data = FakeNoteLocalDataSource(listOf(note()))
            val vm = viewModel(data)
            type(vm.title, title)
            type(vm.body, body)
            vm.onAction(NoteAction.OnDeleteClick)
            vm.onAction(NoteAction.OnDeleteConfirm)
            leave(vm)
            assertThat(data.updates, name = "title=\"$title\"").isEmpty()
            assertThat(data.deleted, name = "title=\"$title\"").containsExactly(1L)
        }
    }

    @Test
    fun `toolbar formats map one to one onto the design's buttons`() {
        FormatAction.entries.forEach { assertThat(it.toDesign().toDomain()).isEqualTo(it) }
        assertThat(MarkdownFormat.entries.map { it.name }).isEqualTo(FormatAction.entries.map { it.name })
    }
}
