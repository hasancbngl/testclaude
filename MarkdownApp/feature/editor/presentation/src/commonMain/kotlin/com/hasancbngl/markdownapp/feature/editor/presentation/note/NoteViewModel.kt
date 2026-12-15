package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.util.Result
import com.hasancbngl.markdownapp.core.domain.util.onSuccess
import com.hasancbngl.markdownapp.core.markdown.MarkdownParser
import com.hasancbngl.markdownapp.core.markdown.toggleChecklistItem
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.relativeTime
import com.hasancbngl.markdownapp.feature.editor.domain.format.TextSelection
import com.hasancbngl.markdownapp.feature.editor.domain.format.activeFormats
import com.hasancbngl.markdownapp.feature.editor.domain.format.applyFormat
import com.hasancbngl.markdownapp.feature.editor.presentation.export.ExportResult
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone

@OptIn(FlowPreview::class)
class NoteViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val notes: NoteLocalDataSource,
    private val ticker: NowTicker,
    private val timeZone: TimeZone,
    /** Outlives this ViewModel, to save the last edit after the screen is gone. */
    private val applicationScope: CoroutineScope,
    /** Where the text is parsed for Preview (off the main thread in the app). */
    private val parseDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val noteId: Long = checkNotNull(savedStateHandle[KEY_ID]) { "NoteRoute.id is missing" }

    val title = TextFieldState()
    val body = TextFieldState()

    private val _state = MutableStateFlow(NoteState(mode = initialMode()))
    val state = _state.asStateFlow()

    private val _events = Channel<NoteEvent>()
    val events = _events.receiveAsFlow()

    /** Title and text as last written to storage; null until the note has loaded. */
    private var saved: Pair<String, String>? = null
    private var editedAt: Instant? = null
    private var now: Instant? = null
    private var snackbarTimeout: Job? = null
    /** Set once the user confirmed deleting; nothing is saved after that. */
    private var isDeleted = false
    private var isGone = false

    init {
        viewModelScope.launch { load() }
    }

    private fun initialMode(): NoteMode {
        savedStateHandle.get<String>(KEY_MODE)?.let { saved -> return NoteMode.valueOf(saved) }
        return if (savedStateHandle.get<Boolean>(KEY_START_IN_EDIT) == true) NoteMode.Edit else NoteMode.Preview
    }

    private suspend fun load() {
        val note = when (val result = notes.getNote(noteId)) {
            is Result.Success -> result.data
            is Result.Error -> {
                leaveScreen()
                return
            }
        }
        title.setTextAndPlaceCursorAtEnd(note.title)
        body.setTextAndPlaceCursorAtEnd(note.content)
        saved = note.title to note.content
        editedAt = note.updatedAt
        _state.update {
            it.copy(
                isLoaded = true,
                isPinned = note.isPinned,
                // A new note opens with the caret in the text (designs → "New note").
                bodyFocusRequest = if (it.mode == NoteMode.Edit) it.bodyFocusRequest + 1 else it.bodyFocusRequest,
            )
        }
        observeNote()
        observeTicks()
        observeText()
    }

    private fun observeNote() = viewModelScope.launch {
        notes.observeNote(noteId).collect { note ->
            if (note == null) {
                leaveScreen()
                return@collect
            }
            editedAt = note.updatedAt
            _state.update { it.copy(isPinned = note.isPinned) }
            refreshEdited()
        }
    }

    private fun observeTicks() = viewModelScope.launch {
        ticker.ticks().collect { tick ->
            now = tick
            refreshEdited()
        }
    }

    private fun refreshEdited() {
        val at = editedAt ?: return
        val current = now ?: return
        _state.update { it.copy(edited = relativeTime(at, current, timeZone)) }
    }

    private fun observeText() {
        viewModelScope.launch {
            snapshotFlow { body.text.toString() }
                .distinctUntilChanged()
                .map(MarkdownParser::parse)
                .flowOn(parseDispatcher)
                .collect { document -> _state.update { it.copy(document = document) } }
        }
        viewModelScope.launch {
            snapshotFlow { activeFormats(body.text.toString(), body.selection.toTextSelection()) }
                .collect { formats -> _state.update { it.copy(activeFormats = formats) } }
        }
        viewModelScope.launch {
            snapshotFlow { title.text.toString() to body.text.toString() }
                .distinctUntilChanged()
                .debounce(AUTOSAVE_DELAY)
                .collect { save(it) }
        }
    }

    fun onAction(action: NoteAction) {
        when (action) {
            is NoteAction.OnModeChange -> changeMode(action.mode)
            is NoteAction.OnFormatClick -> format(action)
            is NoteAction.OnChecklistToggle -> toggleChecklist(action.checkboxOffset)
            is NoteAction.OnTitleFocusChange -> _state.update { it.copy(isTitleFocused = action.isFocused) }
            NoteAction.OnMoreClick -> _state.update { it.copy(isMenuOpen = !it.isMenuOpen) }
            NoteAction.OnMenuDismiss -> _state.update { it.copy(isMenuOpen = false) }
            NoteAction.OnPinClick -> togglePin()
            NoteAction.OnExportClick -> export()
            is NoteAction.OnExportResult -> onExportResult(action.result)
            NoteAction.OnSnackbarDismiss -> hideSnackbar()
            NoteAction.OnDeleteClick -> _state.update { it.copy(isMenuOpen = false, isDeleteDialogOpen = true) }
            NoteAction.OnDeleteDismiss -> _state.update { it.copy(isDeleteDialogOpen = false) }
            NoteAction.OnDeleteConfirm -> delete()
        }
    }

    private fun changeMode(mode: NoteMode) {
        savedStateHandle[KEY_MODE] = mode.name
        _state.update {
            if (it.mode == mode) return@update it.copy(isMenuOpen = false)
            it.copy(
                mode = mode,
                isMenuOpen = false,
                isTitleFocused = if (mode == NoteMode.Preview) false else it.isTitleFocused,
                bodyFocusRequest = if (mode == NoteMode.Edit) it.bodyFocusRequest + 1 else it.bodyFocusRequest,
            )
        }
        viewModelScope.launch { save(title.text.toString() to body.text.toString()) }
    }

    private fun format(action: NoteAction.OnFormatClick) {
        if (_state.value.mode != NoteMode.Edit || _state.value.isTitleFocused) return
        val edit = applyFormat(body.text.toString(), body.selection.toTextSelection(), action.action)
        body.edit {
            replace(0, length, edit.text)
            selection = TextRange(edit.selection.start, edit.selection.end)
        }
    }

    private fun toggleChecklist(offset: Int) {
        val text = body.text.toString()
        val toggled = toggleChecklistItem(text, offset)
        if (toggled == text) return
        // Only the marker character changes, so the rest of the text (and its undo) is untouched.
        body.edit { replace(offset + 1, offset + 2, toggled.substring(offset + 1, offset + 2)) }
    }

    private fun togglePin() {
        val pin = !_state.value.isPinned
        _state.update { it.copy(isMenuOpen = false) }
        viewModelScope.launch {
            notes.setPinned(noteId, pin).onSuccess { _state.update { it.copy(isPinned = pin) } }
        }
    }

    private fun export() {
        hideSnackbar()
        _state.update { it.copy(isMenuOpen = false) }
        if (saved == null) return
        val current = title.text.toString() to body.text.toString()
        viewModelScope.launch {
            // The exported file and the stored note are the same text.
            save(current)
            _events.send(NoteEvent.Export(title = current.first, content = current.second))
        }
    }

    private fun onExportResult(result: ExportResult) {
        if (result != ExportResult.Failed) return
        _state.update { it.copy(exportFailedTitle = title.text.toString()) }
        snackbarTimeout?.cancel()
        snackbarTimeout = viewModelScope.launch {
            delay(SNACKBAR_DURATION)
            _state.update { it.copy(exportFailedTitle = null) }
        }
    }

    private fun hideSnackbar() {
        snackbarTimeout?.cancel()
        _state.update { it.copy(exportFailedTitle = null) }
    }

    private fun delete() {
        if (!_state.value.isDeleteDialogOpen || isDeleted) return
        isDeleted = true
        viewModelScope.launch {
            when (notes.deleteNote(noteId)) {
                is Result.Success -> leaveScreen()
                is Result.Error -> {
                    // Nothing was deleted: the note stays open and keeps saving.
                    isDeleted = false
                    _state.update { it.copy(isDeleteDialogOpen = false) }
                }
            }
        }
    }

    /** Both a confirmed delete and the stored note disappearing end here; only the first counts. */
    private suspend fun leaveScreen() {
        if (isGone) return
        isGone = true
        _events.send(NoteEvent.NoteGone)
    }

    private suspend fun save(current: Pair<String, String>) {
        if (saved == null || current == saved || isDeleted) return
        notes.updateNote(noteId, title = current.first, content = current.second)
            .onSuccess { saved = current }
    }

    /**
     * Leaving the note: save the last edit, or delete the note when both its title and text
     * are blank (designs → prototype `leaveNote`). Runs in [applicationScope] because
     * [viewModelScope] is already cancelled.
     */
    override fun onCleared() {
        if (saved == null || isDeleted) return
        val current = title.text.toString() to body.text.toString()
        applicationScope.launch {
            if (current.first.isBlank() && current.second.isBlank()) {
                notes.deleteNote(noteId)
            } else {
                save(current)
            }
        }
    }

    private fun TextRange.toTextSelection() = TextSelection(start, end)

    companion object {
        /** Keys match [com.hasancbngl.markdownapp.feature.editor.presentation.navigation.NoteRoute]. */
        const val KEY_ID = "id"
        const val KEY_START_IN_EDIT = "startInEdit"
        private const val KEY_MODE = "mode"
        private val AUTOSAVE_DELAY = 400.milliseconds
        private val SNACKBAR_DURATION = 4.seconds
    }
}
