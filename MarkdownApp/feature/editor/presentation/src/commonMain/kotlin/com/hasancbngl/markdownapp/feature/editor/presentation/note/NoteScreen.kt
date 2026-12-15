package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.markdownapp.core.designsystem.component.EmptyIllustration
import com.hasancbngl.markdownapp.core.designsystem.component.MarkdownFormat
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButton
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButtonSize
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyButtonVariant
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyEmptyState
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyFormattingToolbar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyDialog
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyMarkdownEditor
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyMenuDivider
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyMenuItem
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyNoteMode
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyNoteTopBar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyOverflowMenu
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyPinnedChip
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySavedIndicator
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySnackbar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyText
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyTitleField
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.markdown.MarkdownParser
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.core.presentation.time.editedLabel
import com.hasancbngl.markdownapp.core.presentation.util.ObserveAsEvents
import com.hasancbngl.markdownapp.feature.editor.domain.export.exportBytes
import com.hasancbngl.markdownapp.feature.editor.domain.export.exportFileName
import com.hasancbngl.markdownapp.feature.editor.domain.format.FormatAction
import com.hasancbngl.markdownapp.feature.editor.presentation.export.rememberMarkdownFileExporter
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_delete
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_delete_body
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_delete_cancel
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_delete_confirm
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_delete_title
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_export
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_export_error
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_pin
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_preview_empty_body
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_preview_empty_title
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_start_writing
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_unpin
import com.hasancbngl.markdownapp.feature.editor.presentation.generated.resources.note_untitled
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteRoot(
    onBack: () -> Unit,
    viewModel: NoteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val exporter = rememberMarkdownFileExporter { result -> viewModel.onAction(NoteAction.OnExportResult(result)) }
    val untitled = stringResource(Res.string.note_untitled)
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            NoteEvent.NoteGone -> onBack()
            is NoteEvent.Export -> exporter.export(exportFileName(event.title, untitled), exportBytes(event.content))
        }
    }

    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    NoteScreen(
        state = state,
        title = viewModel.title,
        body = viewModel.body,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        onCopyCode = { code -> scope.launch { clipboard.setClipEntry(plainTextClipEntry(code)) } },
    )
}

@Composable
fun NoteScreen(
    state: NoteState,
    title: TextFieldState,
    body: TextFieldState,
    onAction: (NoteAction) -> Unit,
    onBackClick: () -> Unit,
    onCopyCode: (String) -> Unit,
) {
    val colors = MarkyTheme.colors
    val isEdit = state.mode == NoteMode.Edit
    val bodyFocus = remember { FocusRequester() }

    LaunchedEffect(state.bodyFocusRequest) {
        if (state.bodyFocusRequest > 0 && isEdit) bodyFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
    ) {
        MarkyNoteTopBar(
            mode = if (isEdit) MarkyNoteMode.Edit else MarkyNoteMode.Preview,
            onModeChange = { mode ->
                onAction(NoteAction.OnModeChange(if (mode == MarkyNoteMode.Edit) NoteMode.Edit else NoteMode.Preview))
            },
            onBackClick = onBackClick,
            menuExpanded = state.isMenuOpen,
            onMoreClick = { onAction(NoteAction.OnMoreClick) },
            menu = {
                MarkyOverflowMenu(expanded = state.isMenuOpen, onDismissRequest = { onAction(NoteAction.OnMenuDismiss) }) {
                    MarkyMenuItem(
                        text = stringResource(if (state.isPinned) Res.string.note_unpin else Res.string.note_pin),
                        icon = if (state.isPinned) MarkyIcons.PinOff else MarkyIcons.Pin,
                        onClick = { onAction(NoteAction.OnPinClick) },
                    )
                    MarkyMenuItem(
                        text = stringResource(Res.string.note_export),
                        icon = MarkyIcons.Export,
                        onClick = { onAction(NoteAction.OnExportClick) },
                    )
                    MarkyMenuDivider()
                    MarkyMenuItem(
                        text = stringResource(Res.string.note_delete),
                        icon = MarkyIcons.Trash,
                        onClick = { onAction(NoteAction.OnDeleteClick) },
                        danger = true,
                    )
                }
            },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                MarkyTitleField(
                    state = title,
                    modifier = Modifier
                        .padding(start = 20.dp, top = 10.dp, end = 20.dp, bottom = 2.dp)
                        .onFocusChanged { onAction(NoteAction.OnTitleFocusChange(it.isFocused)) },
                )
                NoteMeta(isPinned = state.isPinned, isEdit = isEdit, edited = state.edited)
                when {
                    isEdit -> MarkyMarkdownEditor(
                        state = body,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 40.dp).focusRequester(bodyFocus),
                    )
                    state.isLoaded && state.document.blocks.isEmpty() -> EmptyPreview(
                        onStartWritingClick = { onAction(NoteAction.OnModeChange(NoteMode.Edit)) },
                    )
                    else -> MarkdownPreview(
                        document = state.document,
                        onChecklistToggle = { onAction(NoteAction.OnChecklistToggle(it)) },
                        onCopyCode = onCopyCode,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 120.dp),
                    )
                }
            }
            state.exportFailedTitle?.let { failedTitle ->
                MarkySnackbar(
                    text = stringResource(
                        Res.string.note_export_error,
                        failedTitle.ifBlank { stringResource(Res.string.note_untitled) },
                    ),
                    // designs → `.scr__bottom`: 12 left, 16 right.
                    modifier = Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }

        if (isEdit) {
            MarkyFormattingToolbar(
                activeFormats = state.activeFormats.mapTo(mutableSetOf()) { it.toDesign() },
                onFormatClick = { onAction(NoteAction.OnFormatClick(it.toDomain())) },
                enabled = !state.isTitleFocused,
                modifier = Modifier.padding(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 8.dp),
            )
        }
    }

    if (state.isDeleteDialogOpen) {
        DeleteDialog(noteTitle = title.text.toString(), onAction = onAction)
    }
}

/** designs → `dialog()`: names the note, with "Untitled" for a blank title. */
@Composable
private fun DeleteDialog(noteTitle: String, onAction: (NoteAction) -> Unit) {
    MarkyDialog(
        title = stringResource(Res.string.note_delete_title, noteTitle.ifBlank { stringResource(Res.string.note_untitled) }),
        body = stringResource(Res.string.note_delete_body),
        dismissText = stringResource(Res.string.note_delete_cancel),
        confirmText = stringResource(Res.string.note_delete_confirm),
        onDismissRequest = { onAction(NoteAction.OnDeleteDismiss) },
        onConfirm = { onAction(NoteAction.OnDeleteConfirm) },
    )
}

@Composable
private fun NoteMeta(isPinned: Boolean, isEdit: Boolean, edited: RelativeTime?) {
    Row(
        modifier = Modifier.padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isPinned) MarkyPinnedChip()
        if (isEdit) {
            MarkySavedIndicator()
        } else if (edited != null) {
            MarkyText(text = edited.editedLabel(), style = MarkyTheme.typography.bodyS, color = MarkyTheme.colors.ink2)
        }
    }
}

@Composable
private fun EmptyPreview(onStartWritingClick: () -> Unit) {
    MarkyEmptyState(
        illustration = EmptyIllustration.Preview,
        title = stringResource(Res.string.note_preview_empty_title),
        body = AnnotatedString(stringResource(Res.string.note_preview_empty_body)),
        modifier = Modifier.padding(top = 24.dp),
    ) {
        MarkyButton(
            text = stringResource(Res.string.note_start_writing),
            onClick = onStartWritingClick,
            variant = MarkyButtonVariant.Tonal,
            size = MarkyButtonSize.Small,
            icon = MarkyIcons.Edit,
        )
    }
}

internal fun FormatAction.toDesign(): MarkdownFormat = MarkdownFormat.valueOf(name)

internal fun MarkdownFormat.toDomain(): FormatAction = FormatAction.valueOf(name)

// ---- Previews ----

private const val PREVIEW_BODY = """Write in **Markdown**, read it *formatted*. Switch to **Preview** to see this note the way it's meant to be read.

## Try it
- [x] Open this note
- [ ] Tick a box right here in preview

1. Lists start with `-` or `1.`
2. Nest them with two spaces
   - like this

### Good to know
> Formatting lives in the text, not in menus.

```kotlin
fun greet() = "Hello, Marky"
```

Learn more at [commonmark.org](https://commonmark.org)."""

@Composable
private fun NotePreviewContent(state: NoteState, titleText: String, bodyText: String, darkTheme: Boolean = false) {
    MarkyTheme(darkTheme = darkTheme) {
        NoteScreen(
            state = state.copy(document = MarkdownParser.parse(bodyText), isLoaded = true),
            title = rememberTextFieldState(titleText),
            body = rememberTextFieldState(bodyText),
            onAction = {},
            onBackClick = {},
            onCopyCode = {},
        )
    }
}

@Preview(name = "Preview", widthDp = 360, heightDp = 1100)
@Composable
private fun NotePreviewModePreview() {
    NotePreviewContent(NoteState(isPinned = true, edited = RelativeTime.Minutes(2)), "Welcome to Marky", PREVIEW_BODY)
}

@Preview(name = "Edit · selection is bold", widthDp = 360, heightDp = 760)
@Composable
private fun NoteEditPreview() {
    NotePreviewContent(
        NoteState(mode = NoteMode.Edit, isPinned = true, activeFormats = setOf(FormatAction.Bold)),
        "Welcome to Marky",
        PREVIEW_BODY,
    )
}

@Preview(name = "Edit · title focused", widthDp = 360, heightDp = 760)
@Composable
private fun NoteTitleFocusedPreview() {
    NotePreviewContent(NoteState(mode = NoteMode.Edit, isTitleFocused = true), "Trip to Lisbon", "## Packing\n- [x] Passport")
}

@Preview(name = "New note", widthDp = 360, heightDp = 760)
@Composable
private fun NoteNewPreview() {
    NotePreviewContent(NoteState(mode = NoteMode.Edit), "", "")
}

@Preview(name = "Empty preview", widthDp = 360, heightDp = 760)
@Composable
private fun NoteEmptyPreview() {
    NotePreviewContent(NoteState(edited = RelativeTime.JustNow), "", "")
}

@Preview(name = "Overflow menu", widthDp = 360, heightDp = 760)
@Composable
private fun NoteMenuPreview() {
    NotePreviewContent(NoteState(isPinned = true, isMenuOpen = true, edited = RelativeTime.Hours(1)), "Welcome to Marky", PREVIEW_BODY)
}

@Preview(name = "Export failed", widthDp = 360, heightDp = 760)
@Composable
private fun NoteExportFailedPreview() {
    NotePreviewContent(NoteState(edited = RelativeTime.Hours(1), exportFailedTitle = "Trip to Lisbon"), "Trip to Lisbon", PREVIEW_BODY)
}

@Preview(name = "Delete confirmation", widthDp = 360, heightDp = 760)
@Composable
private fun NoteDeletePreview() {
    NotePreviewContent(NoteState(edited = RelativeTime.Hours(3), isDeleteDialogOpen = true), "Trip to Lisbon", PREVIEW_BODY)
}

@Preview(name = "Dark · preview", widthDp = 360, heightDp = 1100)
@Composable
private fun NoteDarkPreview() {
    NotePreviewContent(NoteState(isPinned = true, edited = RelativeTime.Minutes(2)), "Welcome to Marky", PREVIEW_BODY, darkTheme = true)
}

@Preview(name = "Dark · edit", widthDp = 360, heightDp = 760)
@Composable
private fun NoteDarkEditPreview() {
    NotePreviewContent(NoteState(mode = NoteMode.Edit), "Welcome to Marky", PREVIEW_BODY, darkTheme = true)
}
