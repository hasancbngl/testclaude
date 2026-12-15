package com.hasancbngl.markdownapp.core.data.di

import com.hasancbngl.markdownapp.core.data.preferences.PREFERENCES_FILE_NAME
import com.hasancbngl.markdownapp.core.data.preferences.createPreferencesDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val coreDataPlatformModule: Module = module {
    single { createPreferencesDataStore { "${documentDirectory()}/$PREFERENCES_FILE_NAME" } }
}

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
