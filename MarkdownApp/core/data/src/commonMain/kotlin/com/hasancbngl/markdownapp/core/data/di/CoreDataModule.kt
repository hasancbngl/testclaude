package com.hasancbngl.markdownapp.core.data.di

import com.hasancbngl.markdownapp.core.data.note.RoomNoteDataSource
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import kotlin.time.Clock

val coreDataModule = module {
    single<Clock> { Clock.System }
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
}
