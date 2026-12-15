package com.hasancbngl.markdownapp.feature.search.presentation.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.hasancbngl.markdownapp.core.domain.note.Note
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.time.RelativeTime
import com.hasancbngl.markdownapp.feature.search.domain.RankSearchResults
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

class SearchViewModelTest {

    private val now = Instant.parse("2026-12-15T12:00:00Z")
    private val clock = MutableStateFlow(now)
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun note(id: Long, title: String, content: String = "", edited: Instant = now - 5.minutes) =
        Note(id, title, content, false, edited, edited)

    private val lisbon = note(1, "Trip to Lisbon", "Packing list")
    private val ideas = note(2, "Ideas", "A road trip north", edited = now - 2.hours)

    private fun viewModel(data: FakeSearchNotes) = SearchViewModel(
        notes = data,
        rank = RankSearchResults(),
        ticker = NowTicker { clock },
        timeZone = TimeZone.UTC,
        rankDispatcher = dispatcher,
    )

    /** Types like the keyboard would; Compose sends snapshot notifications every frame. */
    private fun TestScope.type(field: TextFieldState, text: String) {
        field.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    private suspend fun ReceiveTurbine<SearchState>.awaitResults(): SearchState.Results {
        val item = awaitItem()
        assertThat(item).isInstanceOf(SearchState.Results::class)
        return item as SearchState.Results
    }

    @Test
    fun `search starts on the start-typing state without searching`() = runTest {
        val data = FakeSearchNotes(listOf(lisbon))
        viewModel(data).state.test { assertThat(awaitItem()).isEqualTo(SearchState.Idle) }
        assertThat(data.queries).isEmpty()
    }

    @Test
    fun `text without a searchable word keeps the start state and never queries`() = runTest {
        val data = FakeSearchNotes(listOf(lisbon))
        val vm = viewModel(data)
        vm.state.test {
            assertThat(awaitItem()).isEqualTo(SearchState.Idle)
            listOf("   ", "\n", "!!", "👍🏽", "\"*\"").forEach { type(vm.query, it) }
            expectNoEvents()
        }
        assertThat(data.queries).isEmpty()
    }

    @Test
    fun `typing shows title matches above text matches with their edit times and highlights`() = runTest {
        val vm = viewModel(FakeSearchNotes(listOf(ideas, lisbon)))
        vm.state.test {
            awaitItem()
            type(vm.query, "trip")
            val results = awaitResults()
            assertThat(results.titleMatches.map { it.id }).containsExactly(1L)
            assertThat(results.textMatches.map { it.id }).containsExactly(2L)
            with(results.titleMatches.single()) {
                assertThat(titleRanges).containsExactly(0..3)
                assertThat(edited).isEqualTo(RelativeTime.Minutes(5))
            }
            with(results.textMatches.single()) {
                assertThat(snippet.substring(snippetRanges.single().first, snippetRanges.single().last + 1)).isEqualTo("trip")
                assertThat(edited).isEqualTo(RelativeTime.Hours(2))
            }
        }
    }

    @Test
    fun `a word no note has shows no results for the trimmed query`() = runTest {
        val vm = viewModel(FakeSearchNotes(listOf(lisbon)))
        vm.state.test {
            awaitItem()
            type(vm.query, "  kiwi ")
            assertThat(awaitItem()).isEqualTo(SearchState.NoResults("kiwi"))
        }
    }

    @Test
    fun `clearing the field goes back to the start state`() = runTest {
        val vm = viewModel(FakeSearchNotes(listOf(lisbon)))
        vm.state.test {
            awaitItem()
            type(vm.query, "trip")
            awaitResults()
            vm.query.clearText()
            Snapshot.sendApplyNotifications()
            runCurrent()
            assertThat(awaitItem()).isEqualTo(SearchState.Idle)
        }
    }

    @Test
    fun `a late answer to an older query never replaces the newer results`() = runTest {
        val data = FakeSearchNotes(listOf(lisbon)).apply { slow["tr"] = MutableSharedFlow() }
        val vm = viewModel(data)
        vm.state.test {
            awaitItem()
            type(vm.query, "tr")
            type(vm.query, "trip")
            assertThat(awaitResults().titleMatches.map { it.id }).containsExactly(1L)
            data.slow.getValue("tr").emit(emptyList())
            expectNoEvents()
        }
    }

    @Test
    fun `results follow edits to the notes while searching`() = runTest {
        val data = FakeSearchNotes(listOf(lisbon))
        val vm = viewModel(data)
        vm.state.test {
            awaitItem()
            type(vm.query, "trip")
            awaitResults()
            data.notes.value = listOf(lisbon.copy(title = "Lisbon", content = "The trip"))
            assertThat(awaitResults().textMatches.map { it.id }).containsExactly(1L)
            data.notes.value = emptyList()
            assertThat(awaitItem()).isEqualTo(SearchState.NoResults("trip"))
        }
    }

    @Test
    fun `edit times move on as the clock ticks`() = runTest {
        val vm = viewModel(FakeSearchNotes(listOf(lisbon)))
        vm.state.test {
            awaitItem()
            type(vm.query, "lisbon")
            assertThat(awaitResults().titleMatches.single().edited).isEqualTo(RelativeTime.Minutes(5))
            clock.value = now + 1.hours
            assertThat(awaitResults().titleMatches.single().edited).isEqualTo(RelativeTime.Hours(1))
        }
    }
}
