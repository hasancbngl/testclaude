package com.hasancbngl.markdownapp.di

import com.hasancbngl.markdownapp.core.data.di.coreDataModule
import com.hasancbngl.markdownapp.core.database.di.coreDatabaseModule
import com.hasancbngl.markdownapp.core.presentation.di.corePresentationModule
import com.hasancbngl.markdownapp.feature.editor.presentation.di.editorPresentationModule
import com.hasancbngl.markdownapp.feature.notes.domain.di.notesDomainModule
import com.hasancbngl.markdownapp.feature.notes.presentation.di.notesPresentationModule
import com.hasancbngl.markdownapp.feature.search.domain.di.searchDomainModule
import com.hasancbngl.markdownapp.feature.search.presentation.di.searchPresentationModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Starts Koin. Call exactly once per process: Android `Application`, iOS `App.init`. */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            // core
            coreDatabaseModule,
            coreDataModule,
            corePresentationModule,
            // features
            notesDomainModule,
            notesPresentationModule,
            editorPresentationModule,
            searchDomainModule,
            searchPresentationModule,
        )
    }
}
