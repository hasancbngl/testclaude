package com.hasancbngl.markdownapp.feature.notes.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.onFailure
import com.hasancbngl.markdownapp.core.domain.util.onSuccess
import com.hasancbngl.markdownapp.core.markdown.plainText
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.relativeTime
import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNote
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNoteError
import com.hasancbngl.markdownapp.feature.notes.domain.samples.SeedSampleNotes
import com.hasancbngl.markdownapp.feature.notes.presentation.importnote.PickedFile
import com.hasancbngl.markdownapp.feature.notes.presentation.importnote.toUiText
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone

class NotesListViewModel(
    private val notes: NoteLocalDataSource,
    private val importNote: ImportNote,
    private val seedSampleNotes: SeedSampleNotes,
    ticker: NowTicker,
    private val timeZone: TimeZone,
    /** Where note previews are computed (off the main thread in the app). */
    previewDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val importError = MutableStateFlow<UiText?>(null)
    private var snackbarTimeout: Job? = null
    private var isCreatingNote = false

    private val _events = Channel<NotesListEvent>()
    val events = _events.receiveAsFlow()

    private val previews = notes.observeNotes()
        .map { all -> all.map { it.toPreview() } }
        .flowOn(previewDispatcher)

    // Sample notes go in before anything is observed: first launch never flashes "No notes
    // yet", and the first tick is never older than the seeded edit times ("2m ago", not "1m").
    val state = flow {
        seedSampleNotes()
        emitAll(
            combine(previews, ticker.ticks(), importError) { all, now, error ->
                val (pinned, recent) = all.partition { it.isPinned }
                NotesListState(
                    pinned = pinned.map { it.toCardUi(now) },
                    recent = recent.map { it.toCardUi(now) },
                    isLoading = false,
                    importError = error,
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesListState())

    fun onAction(action: NotesListAction) {
        when (action) {
            NotesListAction.OnNewNoteClick -> createNote()
            is NotesListAction.OnFilePicked -> import(action.file)
            NotesListAction.OnSnackbarDismiss -> hideSnackbar()
        }
    }

    private fun createNote() {
        if (isCreatingNote) return
        isCreatingNote = true
        viewModelScope.launch {
            notes.createNote(title = "", content = "")
                .onSuccess { id -> _events.send(NotesListEvent.OpenNewNote(id)) }
            isCreatingNote = false
        }
    }

    private fun import(file: PickedFile) {
        hideSnackbar()
        viewModelScope.launch {
            when (file) {
                is PickedFile.Unreadable -> showSnackbar(ImportNoteError.UNREADABLE.toUiText(file.name))
                is PickedFile.Content -> importNote(file.name, file.bytes)
                    .onFailure { error -> showSnackbar(error.toUiText(file.name)) }
            }
        }
    }

    private fun showSnackbar(message: UiText) {
        importError.value = message
        snackbarTimeout?.cancel()
        snackbarTimeout = viewModelScope.launch {
            delay(SNACKBAR_DURATION)
            importError.value = null
        }
    }

    private fun hideSnackbar() {
        snackbarTimeout?.cancel()
        importError.value = null
    }

    private fun NotePreview.toCardUi(now: Instant) = NoteCardUi(
        id = id,
        title = title,
        preview = preview,
        edited = relativeTime(updatedAt, now, timeZone),
    )

    private companion object {
        val SNACKBAR_DURATION = 4.seconds
    }
}

/** A note with its plain-text preview, computed once per change of the notes. */
private class NotePreview(val id: Long, val title: String, val preview: String, val isPinned: Boolean, val updatedAt: Instant)

private fun Note.toPreview() = NotePreview(id, title, plainText(content), isPinned, updatedAt)
