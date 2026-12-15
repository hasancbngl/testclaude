package com.hasancbngl.markdownapp.core.data.di

import com.hasancbngl.markdownapp.core.data.preferences.PREFERENCES_FILE_NAME
import com.hasancbngl.markdownapp.core.data.preferences.createPreferencesDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val coreDataPlatformModule: Module = module {
    single {
        val context = androidContext().applicationContext
        createPreferencesDataStore { context.filesDir.resolve(PREFERENCES_FILE_NAME).absolutePath }
    }
}
