package com.hasancbngl.markdownapp.core.domain.preferences

import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result

/** Facts about the first launch that must survive restarts. */
interface FirstLaunchPreferences {
    suspend fun areSampleNotesSeeded(): Result<Boolean, DataError.Local>
    suspend fun setSampleNotesSeeded(): EmptyResult<DataError.Local>
}
