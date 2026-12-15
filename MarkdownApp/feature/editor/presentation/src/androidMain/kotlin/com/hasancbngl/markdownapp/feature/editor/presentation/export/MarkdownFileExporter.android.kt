package com.hasancbngl.markdownapp.feature.editor.presentation.export

import android.content.ContentResolver
import android.net.Uri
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

private const val MIME_TYPE = "text/markdown"

@Composable
actual fun rememberMarkdownFileExporter(onResult: (ExportResult) -> Unit): MarkdownFileExporter {
    val contentResolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    // The bytes wait here while the system "Save to" screen is open.
    val pending = remember { PendingExport() }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(MIME_TYPE)) { uri ->
        val bytes = pending.bytes
        pending.bytes = null
        if (uri == null || bytes == null) {
            currentOnResult(ExportResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val written = withContext(Dispatchers.IO) { contentResolver.write(uri, bytes) }
            currentOnResult(if (written) ExportResult.Exported else ExportResult.Failed)
        }
    }
    return remember(launcher) {
        MarkdownFileExporter { fileName, bytes ->
            pending.bytes = bytes
            launcher.launch(fileName)
        }
    }
}

private class PendingExport(var bytes: ByteArray? = null)

private fun ContentResolver.write(uri: Uri, bytes: ByteArray): Boolean = try {
    val stream = openOutputStream(uri, "wt")
    stream?.use { it.write(bytes) }
    stream != null
} catch (_: IOException) {
    false
} catch (_: SecurityException) {
    false
}
