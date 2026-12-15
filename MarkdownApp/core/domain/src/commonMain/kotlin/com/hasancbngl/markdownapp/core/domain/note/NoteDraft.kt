package com.hasancbngl.markdownapp.core.domain.note

import kotlin.time.Instant

/** A note to insert with all of its values given, such as a sample note on first launch. */
data class NoteDraft(
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)
