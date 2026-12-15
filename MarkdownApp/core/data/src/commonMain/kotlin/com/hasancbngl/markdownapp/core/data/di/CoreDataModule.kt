package com.hasancbngl.markdownapp.core.data.di

import com.hasancbngl.markdownapp.core.data.note.RoomNoteDataSource
import com.hasancbngl.markdownapp.core.data.preferences.DataStoreFirstLaunchPreferences
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.preferences.FirstLaunchPreferences
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Provides the preferences `DataStore`, whose file lives in a platform-specific directory. */
internal expect val coreDataPlatformModule: Module

val coreDataModule = module {
    includes(coreDataPlatformModule)
    single<Clock> { Clock.System }
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
    singleOf(::DataStoreFirstLaunchPreferences) { bind<FirstLaunchPreferences>() }
}
