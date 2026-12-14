package com.hasancbngl.markdownapp.core.database.di

import com.hasancbngl.markdownapp.core.database.MarkyDatabase
import com.hasancbngl.markdownapp.core.database.createMarkyDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides the platform-specific `RoomDatabase.Builder<MarkyDatabase>`. */
internal expect val coreDatabasePlatformModule: Module

val coreDatabaseModule = module {
    includes(coreDatabasePlatformModule)

    single { createMarkyDatabase(get()) }
    single { get<MarkyDatabase>().noteDao() }
}
