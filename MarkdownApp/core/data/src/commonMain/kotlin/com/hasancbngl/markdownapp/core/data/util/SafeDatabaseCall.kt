package com.hasancbngl.markdownapp.core.data.util

import androidx.sqlite.SQLiteException
import co.touchlab.kermit.Logger
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a database operation and turns its exceptions into [DataError.Local].
 * Cancellation is rethrown so structured concurrency keeps working.
 */
internal suspend inline fun <T> safeDatabaseCall(
    crossinline block: suspend () -> Result<T, DataError.Local>,
): Result<T, DataError.Local> {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: SQLiteException) {
        Logger.e(e) { "Database operation failed" }
        Result.Error(sqliteErrorFromMessage(e.message))
    } catch (e: Exception) {
        Logger.e(e) { "Database operation failed" }
        Result.Error(DataError.Local.UNKNOWN)
    }
}

/** SQLite result code for "database or disk is full". */
private const val SQLITE_FULL = 13

private val ERROR_CODE = Regex("""^Error code: (\d+)(?!\d)""")

/**
 * Maps a bundled-driver exception message (`"Error code: <n>, message: <text>"`) to an error.
 * Extended result codes are reduced to their primary code (the low 8 bits).
 */
internal fun sqliteErrorFromMessage(message: String?): DataError.Local {
    val code = message
        ?.let { ERROR_CODE.find(it) }
        ?.groupValues?.get(1)
        ?.toIntOrNull()
        ?: return DataError.Local.UNKNOWN
    return if (code and 0xFF == SQLITE_FULL) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN
}
