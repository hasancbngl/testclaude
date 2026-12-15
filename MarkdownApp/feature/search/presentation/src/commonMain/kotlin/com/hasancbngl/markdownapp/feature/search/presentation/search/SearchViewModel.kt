package com.hasancbngl.markdownapp.feature.search.presentation.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.relativeTime
import com.hasancbngl.markdownapp.feature.search.domain.RankSearchResults
import com.hasancbngl.markdownapp.feature.search.domain.SearchHit
import com.hasancbngl.markdownapp.feature.search.domain.searchTerms
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone

/**
 * Live search: every change of [query] searches again, and a newer query replaces the
 * results of an older one still in flight. Results also follow edits to the notes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val notes: NoteLocalDataSource,
    private val rank: RankSearchResults,
    private val ticker: NowTicker,
    private val timeZone: TimeZone,
    /** Where results are ranked and snippets cut (off the main thread in the app). */
    private val rankDispatcher: CoroutineDispatcher,
) : ViewModel() {

    val query = TextFieldState()

    val state = snapshotFlow { query.text.toString() }
        .distinctUntilChanged()
        .flatMapLatest { text ->
            if (searchTerms(text).isEmpty()) flowOf(SearchState.Idle) else results(text)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchState.Idle)

    private fun results(text: String) = combine(
        notes.searchNotes(text).map { found -> rank(found, text) }.flowOn(rankDispatcher),
        ticker.ticks(),
    ) { results, now ->
        if (results.isEmpty) {
            SearchState.NoResults(text.trim())
        } else {
            SearchState.Results(
                titleMatches = results.titleMatches.map { it.toUi(now) },
                textMatches = results.textMatches.map { it.toUi(now) },
            )
        }
    }

    private fun SearchHit.toUi(now: Instant) = SearchResultUi(
        id = note.id,
        title = note.title,
        titleRanges = titleRanges,
        snippet = snippet,
        snippetRanges = snippetRanges,
        edited = relativeTime(note.updatedAt, now, timeZone),
    )
}
