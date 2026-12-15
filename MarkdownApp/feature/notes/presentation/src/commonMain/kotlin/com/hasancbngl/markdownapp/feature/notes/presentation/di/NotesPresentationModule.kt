package com.hasancbngl.markdownapp.feature.notes.presentation.di

import com.hasancbngl.markdownapp.feature.notes.presentation.list.NotesListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val notesPresentationModule = module {
    // Lambda form: the time zone and preview dispatcher are values, not Koin definitions.
    viewModel {
        NotesListViewModel(
            notes = get(),
            importNote = get(),
            seedSampleNotes = get(),
            ticker = get(),
            timeZone = TimeZone.currentSystemDefault(),
            previewDispatcher = Dispatchers.Default,
        )
    }
}
