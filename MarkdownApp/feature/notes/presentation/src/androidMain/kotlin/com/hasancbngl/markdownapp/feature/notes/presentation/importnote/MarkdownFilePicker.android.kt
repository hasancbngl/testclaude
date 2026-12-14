package com.hasancbngl.markdownapp.feature.notes.presentation.importnote

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private val MIME_TYPES = arrayOf("text/*")

@Composable
actual fun rememberMarkdownFilePicker(onPicked: (PickedFile) -> Unit): MarkdownFilePicker {
    val contentResolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val currentOnPicked by rememberUpdatedState(onPicked)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val picked = withContext(Dispatchers.IO) { contentResolver.readPickedFile(uri) }
            currentOnPicked(picked)
        }
    }
    return remember(launcher) { MarkdownFilePicker { launcher.launch(MIME_TYPES) } }
}

private fun ContentResolver.readPickedFile(uri: Uri): PickedFile {
    val name = displayName(uri) ?: uri.lastPathSegment?.substringAfterLast('/').orEmpty()
    return try {
        val bytes = openInputStream(uri)?.use { it.readBytes() }
        if (bytes == null) PickedFile.Unreadable(name) else PickedFile.Content(name, bytes)
    } catch (_: IOException) {
        PickedFile.Unreadable(name)
    } catch (_: SecurityException) {
        PickedFile.Unreadable(name)
    }
}

private fun ContentResolver.displayName(uri: Uri): String? = try {
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (column >= 0 && cursor.moveToFirst()) cursor.getString(column) else null
    }
} catch (_: SecurityException) {
    null
}
