package com.hasancbngl.markdownapp.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hasancbngl.markdownapp.core.database.MarkyDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val coreDatabasePlatformModule: Module = module {
    single { markyDatabaseBuilder(androidContext()) }
}

private fun markyDatabaseBuilder(context: Context): RoomDatabase.Builder<MarkyDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath(MarkyDatabase.FILE_NAME)
    return Room.databaseBuilder<MarkyDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
