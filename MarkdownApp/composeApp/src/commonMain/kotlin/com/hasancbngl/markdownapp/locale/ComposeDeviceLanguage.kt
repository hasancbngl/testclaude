package com.hasancbngl.markdownapp.locale

import androidx.compose.ui.text.intl.Locale
import com.hasancbngl.markdownapp.core.domain.locale.AppLanguage
import com.hasancbngl.markdownapp.core.domain.locale.DeviceLanguage

/** Reads the system locale on Android and iOS: Turkish when it is `tr`, otherwise English. */
internal class ComposeDeviceLanguage : DeviceLanguage {
    override fun current(): AppLanguage = appLanguageFor(Locale.current.language)
}

internal fun appLanguageFor(languageCode: String): AppLanguage =
    if (languageCode.equals("tr", ignoreCase = true)) AppLanguage.Turkish else AppLanguage.English
