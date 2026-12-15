package com.hasancbngl.markdownapp.feature.search.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.markdownapp.core.designsystem.animation.MarkySharedElement
import com.hasancbngl.markdownapp.core.designsystem.animation.markySharedBounds
import com.hasancbngl.markdownapp.core.designsystem.component.EmptyIllustration
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyEmptyState
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySearchResult
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySearchTopBar
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySectionHeader
import com.hasancbngl.markdownapp.core.designsystem.component.MarkySectionHeaderDefaults
import com.hasancbngl.markdownapp.core.designsystem.markdown.highlightMatches
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.core.presentation.time.shortLabel
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_none_body
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_none_title
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_start_body
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_start_title
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_text_matches
import com.hasancbngl.markdownapp.feature.search.presentation.generated.resources.search_title_matches
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchRoot(
    onBack: () -> Unit,
    onOpenNote: (Long) -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(state = state, query = viewModel.query, onBackClick = onBack, onResultClick = onOpenNote)
}

@Composable
fun SearchScreen(
    state: SearchState,
    query: TextFieldState,
    onBackClick: () -> Unit,
    onResultClick: (Long) -> Unit,
) {
    val focus = remember { FocusRequester() }
    // The field is focused when Search opens, not again on coming back from a note.
    var focusedOnOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focusedOnOpen) {
            focus.requestFocus()
            focusedOnOpen = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MarkyTheme.colors.bg)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
    ) {
        // The field and its magnifier morph in from the notes list (see MarkySharedElement).
        MarkySearchTopBar(
            state = query,
            onBackClick = onBackClick,
            fieldModifier = Modifier
                .markySharedBounds(MarkySharedElement.SearchField, MarkyShapes.md)
                .focusRequester(focus),
            iconModifier = Modifier.markySharedBounds(MarkySharedElement.SearchIcon, CircleShape),
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state) {
                SearchState.Idle -> CenteredEmptyState(
                    illustration = EmptyIllustration.Search,
                    title = stringResource(Res.string.search_start_title),
                    body = stringResource(Res.string.search_start_body),
                )
                is SearchState.NoResults -> CenteredEmptyState(
                    illustration = EmptyIllustration.NoResults,
                    title = stringResource(Res.string.search_none_title, state.query),
                    body = stringResource(Res.string.search_none_body),
                )
                is SearchState.Results -> Results(state, onResultClick)
            }
        }
    }
}

/** designs → `.scr__body--center`: centred, 40 bottom padding. */
@Composable
private fun CenteredEmptyState(illustration: EmptyIllustration, title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 40.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        MarkyEmptyState(illustration = illustration, title = title, body = AnnotatedString(body))
    }
}

/** designs → `.results`: padding 0 16 24, 8 gap; "Title matches" above "Text matches". */
@Composable
private fun Results(state: SearchState.Results, onResultClick: (Long) -> Unit) {
    val titleHeader = stringResource(Res.string.search_title_matches)
    val textHeader = stringResource(Res.string.search_text_matches)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        group(key = "title", header = titleHeader, results = state.titleMatches, onResultClick = onResultClick)
        group(key = "text", header = textHeader, results = state.textMatches, onResultClick = onResultClick)
    }
}

private fun LazyListScope.group(
    key: String,
    header: String,
    results: List<SearchResultUi>,
    onResultClick: (Long) -> Unit,
) {
    if (results.isEmpty()) return
    item(key = "$key-header") {
        MarkySectionHeader(text = header, count = results.size, contentPadding = MarkySectionHeaderDefaults.ResultsPadding)
    }
    items(items = results, key = { "$key-${it.id}" }) { result -> ResultCard(result, onResultClick) }
}

@Composable
private fun ResultCard(result: SearchResultUi, onResultClick: (Long) -> Unit) {
    val styles = MarkyTheme.markdown
    val title = remember(result.title, result.titleRanges, styles) {
        highlightMatches(result.title, result.titleRanges, styles)
    }
    val snippet = remember(result.snippet, result.snippetRanges, styles) {
        highlightMatches(result.snippet, result.snippetRanges, styles)
    }
    MarkySearchResult(
        title = title,
        snippet = snippet,
        time = result.edited.shortLabel(),
        onClick = { onResultClick(result.id) },
    )
}

// ---- Previews ----

private val previewResults = SearchState.Results(
    titleMatches = listOf(
        SearchResultUi(3, "Trip to Lisbon", listOf(0..3), "Packing · Passport · Charger · Sunscreen · Day 1 · Alfama walk", emptyList(), RelativeTime.Hours(3)),
    ),
    textMatches = listOf(
        SearchResultUi(
            6, "Weekend plans", emptyList(),
            "…the long weekend. Book the trip to the coast before prices go up.", listOf(29..32), RelativeTime.Yesterday,
        ),
    ),
)

@Composable
private fun SearchPreview(state: SearchState, query: String, darkTheme: Boolean = false) {
    MarkyTheme(darkTheme = darkTheme) {
        SearchScreen(state = state, query = rememberTextFieldState(query), onBackClick = {}, onResultClick = {})
    }
}

@Preview(name = "Start", widthDp = 360, heightDp = 760)
@Composable
private fun SearchStartPreview() = SearchPreview(SearchState.Idle, "")

@Preview(name = "Typing", widthDp = 360, heightDp = 760)
@Composable
private fun SearchTypingPreview() = SearchPreview(previewResults, "trip")

@Preview(name = "No results", widthDp = 360, heightDp = 760)
@Composable
private fun SearchNoResultsPreview() = SearchPreview(SearchState.NoResults("kiwi"), "kiwi")

@Preview(name = "Dark · typing", widthDp = 360, heightDp = 760)
@Composable
private fun SearchDarkTypingPreview() = SearchPreview(previewResults, "trip", darkTheme = true)

@Preview(name = "Dark · no results", widthDp = 360, heightDp = 760)
@Composable
private fun SearchDarkNoResultsPreview() = SearchPreview(SearchState.NoResults("kiwi"), "kiwi", darkTheme = true)
