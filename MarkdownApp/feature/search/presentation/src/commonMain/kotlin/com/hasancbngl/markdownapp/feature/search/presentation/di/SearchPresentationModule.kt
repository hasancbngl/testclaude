package com.hasancbngl.markdownapp.feature.search.presentation.di

import com.hasancbngl.markdownapp.feature.search.presentation.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val searchPresentationModule = module {
    // Lambda form: the time zone and rank dispatcher are values, not Koin definitions.
    viewModel {
        SearchViewModel(
            notes = get(),
            rank = get(),
            ticker = get(),
            timeZone = TimeZone.currentSystemDefault(),
            rankDispatcher = Dispatchers.Default,
        )
    }
}
