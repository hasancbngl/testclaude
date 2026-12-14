package com.hasancbngl.markdownapp.di

import android.content.Context
import org.koin.android.ext.koin.androidContext

/** Android entry point for [initKoin], so `:androidApp` needs no Koin dependency of its own. */
fun initKoin(context: Context) = initKoin { androidContext(context.applicationContext) }
