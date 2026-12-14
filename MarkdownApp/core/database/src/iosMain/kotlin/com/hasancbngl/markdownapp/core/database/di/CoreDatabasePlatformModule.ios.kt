package com.hasancbngl.markdownapp.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.hasancbngl.markdownapp.core.database.MarkyDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val coreDatabasePlatformModule: Module = module {
    single { markyDatabaseBuilder() }
}

private fun markyDatabaseBuilder(): RoomDatabase.Builder<MarkyDatabase> =
    Room.databaseBuilder<MarkyDatabase>(name = "${documentDirectory()}/${MarkyDatabase.FILE_NAME}")

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(directory?.path) { "iOS Documents directory is unavailable" }
}
