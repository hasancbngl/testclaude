package com.hasancbngl.markdownapp.core.presentation.util

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Text for the UI that is either a dynamic string or a Compose Multiplatform string resource.
 * Use [asString] inside composition and [asStringAsync] outside it (e.g. for a snackbar).
 */
sealed interface UiText {

    data class DynamicString(val value: String) : UiText

    /**
     * Not a data class: `args` is an array, and arrays compare by identity. Equality is
     * implemented by content so that equal texts don't re-emit from a StateFlow.
     */
    class Resource(
        val id: StringResource,
        val args: Array<Any> = emptyArray()
    ) : UiText {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Resource) return false
            return id == other.id && args.contentEquals(other.args)
        }

        override fun hashCode(): Int = 31 * id.hashCode() + args.contentHashCode()

        override fun toString(): String = "Resource(id=${id.key}, args=${args.contentToString()})"
    }

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is Resource -> stringResource(id, *args)
    }

    suspend fun asStringAsync(): String = when (this) {
        is DynamicString -> value
        is Resource -> getString(id, *args)
    }
}
