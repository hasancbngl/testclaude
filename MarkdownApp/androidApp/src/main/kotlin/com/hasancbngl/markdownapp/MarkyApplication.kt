package com.hasancbngl.markdownapp

import android.app.Application
import com.hasancbngl.markdownapp.di.initKoin

class MarkyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(this)
    }
}
