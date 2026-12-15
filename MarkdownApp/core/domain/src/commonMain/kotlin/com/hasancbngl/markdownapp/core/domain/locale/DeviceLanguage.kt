package com.hasancbngl.markdownapp.core.domain.locale

/** The languages the app is translated into. Any other device language falls back to [English]. */
enum class AppLanguage { English, Turkish }

/** The device language, read when it is needed (for example to seed sample notes on first launch). */
fun interface DeviceLanguage {
    fun current(): AppLanguage
}
