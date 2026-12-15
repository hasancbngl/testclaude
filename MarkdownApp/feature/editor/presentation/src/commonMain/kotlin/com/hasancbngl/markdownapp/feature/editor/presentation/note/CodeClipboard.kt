package com.hasancbngl.markdownapp.feature.editor.presentation.note

import androidx.compose.ui.platform.ClipEntry

/** A clipboard entry holding [text] as plain text. */
internal expect fun plainTextClipEntry(text: String): ClipEntry
