package com.hasancbngl.markdownapp.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import co.touchlab.kermit.Logger
import com.hasancbngl.markdownapp.core.domain.preferences.FirstLaunchPreferences
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import okio.Path.Companion.toPath

/** The app's one preferences file. */
internal const val PREFERENCES_FILE_NAME = "marky.preferences_pb"

internal fun createPreferencesDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { producePath().toPath() })

/** [FirstLaunchPreferences] in DataStore. */
class DataStoreFirstLaunchPreferences(
    private val dataStore: DataStore<Preferences>,
) : FirstLaunchPreferences {

    override suspend fun areSampleNotesSeeded(): Result<Boolean, DataError.Local> = safePreferencesCall {
        dataStore.data.first()[SAMPLE_NOTES_SEEDED] ?: false
    }

    override suspend fun setSampleNotesSeeded(): EmptyResult<DataError.Local> = safePreferencesCall {
        dataStore.edit { it[SAMPLE_NOTES_SEEDED] = true }.let { }
    }

    private inline fun <T> safePreferencesCall(block: () -> T): Result<T, DataError.Local> = try {
        Result.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e(e) { "Preferences operation failed" }
        Result.Error(DataError.Local.UNKNOWN)
    }

    private companion object {
        val SAMPLE_NOTES_SEEDED = booleanPreferencesKey("sample_notes_seeded")
    }
}
