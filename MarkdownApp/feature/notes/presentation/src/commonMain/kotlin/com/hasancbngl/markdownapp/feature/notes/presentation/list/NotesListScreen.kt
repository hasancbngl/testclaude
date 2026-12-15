package com.hasancbngl.markdownapp.feature.notes.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.markdownapp.core.designsystem.animation.MarkySharedElement
import com.hasancbngl.markdownapp.core.designsystem.animation.markySharedBounds
import com.hasancbngl.markdownapp.core.designsystem.component.EmptyIllustration
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButton
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButtonSize
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButtonVariant
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyCompactTopBar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyEmptyState
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyIconButton
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyLargeTitleBar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyNewNoteFab
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyNoteCard
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyPinnedCard
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySearchEntry
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySectionHeader
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySnackbar
import com.hasancbngl.markdownapp.core.designsystem.component.PinTint
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.core.presentation.time.pinnedLabel
import com.hasancbngl.markdownapp.core.presentation.time.shortLabel
import com.hasancbngl.markdownapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.markdownapp.core.presentation.util.UiText
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.import_error_not_markdown
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_empty_body
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_empty_new_note
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_empty_title
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_import
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_pinned
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_recent
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_search
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_title
import com.hasancbngl.markdownapp.feature.notes.presentation.generated.resources.notes_try_again
import com.hasancbngl.markdownapp.feature.notes.presentation.importnote.rememberMarkdownFilePicker
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The list scrolls this far before the compact bar appears and the FAB collapses (designs: 60 px). */
private val CompactBarThreshold = 60.dp

@Composable
fun NotesListRoot(
    onOpenNote: (id: Long, startInEdit: Boolean) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: NotesListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberMarkdownFilePicker { file -> viewModel.onAction(NotesListAction.OnFilePicked(file)) }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is NotesListEvent.OpenNewNote -> onOpenNote(event.id, true)
        }
    }

    NotesListScreen(
        state = state,
        onAction = viewModel::onAction,
        onNoteClick = { id -> onOpenNote(id, false) },
        onSearchClick = onSearchClick,
        onImportClick = picker::launch,
    )
}

@Composable
fun NotesListScreen(
    state: NotesListState,
    onAction: (NotesListAction) -> Unit,
    onNoteClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
) {
    val colors = MarkyTheme.colors
    val listState = rememberLazyListState()
    val thresholdPx = with(LocalDensity.current) { CompactBarThreshold.roundToPx() }
    val isScrolled by remember(listState, thresholdPx) {
        derivedStateOf { listState.isScrolledPast(thresholdPx) }
    }
    val importLabel = stringResource(Res.string.notes_import)
    val title = stringResource(Res.string.notes_title)

    Box(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        NotesList(
            state = state,
            listState = listState,
            isScrolled = isScrolled,
            title = title,
            importLabel = importLabel,
            onNoteClick = onNoteClick,
            onSearchClick = onSearchClick,
            onImportClick = onImportClick,
        )

        // The status bar area keeps the screen background while the list scrolls under it.
        Column(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(colors.bg))
            MarkyCompactTopBar(title = title, visible = isScrolled) {
                MarkyIconButton(
                    icon = MarkyIcons.Search,
                    contentDescription = stringResource(Res.string.notes_search),
                    onClick = onSearchClick,
                    // Scrolled: the entry is gone, so this magnifier is the one that flies into Search.
                    iconModifier = Modifier.markySharedBounds(
                        MarkySharedElement.SearchIcon.takeIf { isScrolled },
                        CircleShape,
                    ),
                )
                MarkyIconButton(MarkyIcons.Import, importLabel, onImportClick)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(start = 12.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End,
        ) {
            MarkyNewNoteFab(onClick = { onAction(NotesListAction.OnNewNoteClick) }, expanded = !isScrolled)
            state.importError?.let { message ->
                MarkySnackbar(
                    text = message.asString(),
                    modifier = Modifier.fillMaxWidth(),
                    actionText = stringResource(Res.string.notes_try_again),
                    onActionClick = {
                        onAction(NotesListAction.OnSnackbarDismiss)
                        onImportClick()
                    },
                )
            }
        }
    }
}

private fun LazyListState.isScrolledPast(px: Int): Boolean =
    firstVisibleItemIndex > 0 || firstVisibleItemScrollOffset > px

@Composable
private fun NotesList(
    state: NotesListState,
    listState: LazyListState,
    /** Decides which element morphs into Search: the entry, or the compact bar's magnifier. */
    isScrolled: Boolean,
    title: String,
    importLabel: String,
    onNoteClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = WindowInsets.statusBars.asPaddingValues(),
    ) {
        item(key = "head") {
            MarkyLargeTitleBar(title = title) {
                MarkyIconButton(MarkyIcons.Import, importLabel, onImportClick)
            }
        }
        if (state.isEmpty) {
            item(key = "empty") { EmptyNotes(onImportClick = onImportClick) }
        } else if (!state.isLoading) {
            item(key = "search") {
                MarkySearchEntry(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, bottom = 18.dp)
                        .markySharedBounds(MarkySharedElement.SearchField.takeUnless { isScrolled }, MarkyShapes.md),
                    iconModifier = Modifier.markySharedBounds(
                        MarkySharedElement.SearchIcon.takeUnless { isScrolled },
                        CircleShape,
                    ),
                )
            }
            if (state.pinned.isNotEmpty()) {
                item(key = "pinned-header") { MarkySectionHeader(text = stringResource(Res.string.notes_pinned)) }
                item(key = "shelf") { PinnedShelf(notes = state.pinned, onNoteClick = onNoteClick) }
                if (state.recent.isNotEmpty()) {
                    item(key = "recent-header") { MarkySectionHeader(text = stringResource(Res.string.notes_recent)) }
                }
            }
            items(items = state.recent, key = { it.id }) { note ->
                MarkyNoteCard(
                    title = note.title,
                    preview = note.preview,
                    time = note.edited.shortLabel(),
                    onClick = { onNoteClick(note.id) },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
        }
        // Room for the FAB (designs → `.list__pad`).
        item(key = "pad") { Spacer(Modifier.navigationBarsPadding().height(120.dp)) }
    }
}

@Composable
private fun PinnedShelf(notes: List<NoteCardUi>, onNoteClick: (Long) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .height(IntrinsicSize.Max)
            .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        notes.forEachIndexed { index, note ->
            MarkyPinnedCard(
                title = note.title,
                preview = note.preview,
                time = note.edited.pinnedLabel(),
                tint = PinTint.forIndex(index),
                onClick = { onNoteClick(note.id) },
                modifier = Modifier.fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun EmptyNotes(onImportClick: () -> Unit) {
    MarkyEmptyState(
        illustration = EmptyIllustration.Notes,
        title = stringResource(Res.string.notes_empty_title),
        body = boldPlaceholder(
            template = stringResource(Res.string.notes_empty_body),
            bold = stringResource(Res.string.notes_empty_new_note),
        ),
        modifier = Modifier.padding(top = 40.dp),
    ) {
        MarkyButton(
            text = stringResource(Res.string.notes_import),
            onClick = onImportClick,
            variant = MarkyButtonVariant.Tonal,
            size = MarkyButtonSize.Small,
            icon = MarkyIcons.Import,
        )
    }
}

/** [template] with its `%1$s` replaced by [bold] in bold (designs → `<b>New note</b>`). */
private fun boldPlaceholder(template: String, bold: String): AnnotatedString = buildAnnotatedString {
    val at = template.indexOf(PLACEHOLDER)
    if (at < 0) {
        append(template)
        return@buildAnnotatedString
    }
    append(template.substring(0, at))
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
    append(template.substring(at + PLACEHOLDER.length))
}

private const val PLACEHOLDER = "%1\$s"

// ---- Previews ----

private val previewPinned = listOf(
    NoteCardUi(1, "Welcome to Marky", "Write in Markdown, read it formatted. Switch to Preview to see this note.", RelativeTime.Minutes(2)),
    NoteCardUi(2, "To-do", "Call the landlord · Renew passport · Buy coffee filters · Book dentist", RelativeTime.Hours(1)),
)
private val previewRecent = listOf(
    NoteCardUi(3, "Trip to Lisbon", "Packing · Passport · Charger · Sunscreen · Day 1 · Alfama walk", RelativeTime.Hours(3)),
    NoteCardUi(4, "Markdown cheat sheet", "Heading 1 · Heading 2 · Heading 3 · bold, italic, inline code, a link", RelativeTime.Hours(5)),
    NoteCardUi(5, "Reading notes: Deep Work", "Attention residue: when you switch tasks, part of your attention stays stuck.", RelativeTime.Yesterday),
)

@Composable
private fun NotesListPreview(state: NotesListState, darkTheme: Boolean = false) {
    MarkyTheme(darkTheme = darkTheme) {
        NotesListScreen(state = state, onAction = {}, onNoteClick = {}, onSearchClick = {}, onImportClick = {})
    }
}

@Preview(name = "Default", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListDefaultPreview() {
    NotesListPreview(NotesListState(pinned = previewPinned, recent = previewRecent, isLoading = false))
}

@Preview(name = "No pinned notes", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListNoPinnedPreview() {
    NotesListPreview(NotesListState(recent = previewRecent, isLoading = false))
}

@Preview(name = "Import failed", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListImportFailedPreview() {
    NotesListPreview(
        NotesListState(
            pinned = previewPinned,
            recent = previewRecent,
            isLoading = false,
            importError = UiText.Resource(Res.string.import_error_not_markdown, arrayOf("notes.pdf")),
        ),
    )
}

@Preview(name = "Empty", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListEmptyPreview() {
    NotesListPreview(NotesListState(isLoading = false))
}

@Preview(name = "Dark", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListDarkPreview() {
    NotesListPreview(NotesListState(pinned = previewPinned, recent = previewRecent, isLoading = false), darkTheme = true)
}

@Preview(name = "Dark · empty", widthDp = 360, heightDp = 760)
@Composable
private fun NotesListDarkEmptyPreview() {
    NotesListPreview(NotesListState(isLoading = false), darkTheme = true)
}
