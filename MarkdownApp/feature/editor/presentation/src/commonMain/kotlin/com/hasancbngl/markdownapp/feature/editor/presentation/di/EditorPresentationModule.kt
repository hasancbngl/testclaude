package com.hasancbngl.markdownapp.feature.editor.presentation.di

import com.hasancbngl.markdownapp.core.presentation.util.ApplicationScope
import com.hasancbngl.markdownapp.feature.editor.presentation.note.NoteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val editorPresentationModule = module {
    // Lambda form: the time zone and parse dispatcher are values, not Koin definitions.
    viewModel {
        NoteViewModel(
            savedStateHandle = get(),
            notes = get(),
            ticker = get(),
            timeZone = TimeZone.currentSystemDefault(),
            applicationScope = get<ApplicationScope>(),
            parseDispatcher = Dispatchers.Default,
        )
    }
}
