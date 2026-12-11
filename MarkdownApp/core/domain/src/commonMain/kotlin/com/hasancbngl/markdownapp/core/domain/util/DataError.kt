package com.hasancbngl.markdownapp.core.domain.util

/**
 * Errors from the data layer. Marky is fully offline, so only local storage errors exist.
 */
sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        UNKNOWN
    }
}
