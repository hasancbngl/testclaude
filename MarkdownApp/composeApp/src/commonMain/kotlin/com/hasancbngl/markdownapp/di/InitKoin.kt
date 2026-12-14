package com.hasancbngl.markdownapp.di

import com.hasancbngl.markdownapp.core.data.di.coreDataModule
import com.hasancbngl.markdownapp.core.database.di.coreDatabaseModule
import com.hasancbngl.markdownapp.feature.notes.domain.di.notesDomainModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Starts Koin. Call exactly once per process: Android `Application`, iOS `App.init`. */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            coreDatabaseModule,
            coreDataModule,
            notesDomainModule,
        )
    }
}
