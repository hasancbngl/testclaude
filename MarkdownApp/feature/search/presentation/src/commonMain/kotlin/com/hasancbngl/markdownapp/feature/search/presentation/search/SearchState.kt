package com.hasancbngl.markdownapp.feature.search.presentation.search

import androidx.compose.runtime.Immutable
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime

/** A result card: [titleRanges] and [snippetRanges] are the matches to highlight. */
@Immutable
data class SearchResultUi(
    val id: Long,
    val title: String,
    val titleRanges: List<IntRange>,
    val snippet: String,
    val snippetRanges: List<IntRange>,
    val edited: RelativeTime,
)

/** The query itself lives in the ViewModel's `query` TextFieldState. */
@Immutable
sealed interface SearchState {
    /** Nothing searchable typed yet: "Search all your notes". */
    data object Idle : SearchState

    data class NoResults(val query: String) : SearchState

    data class Results(
        val titleMatches: List<SearchResultUi>,
        val textMatches: List<SearchResultUi>,
    ) : SearchState
}
