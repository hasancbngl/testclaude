package com.hasancbngl.markdownapp.core.domain.note

import kotlin.time.Instant

/**
 * A note. [content] is raw Markdown. Titles are not unique; [id] is the identity.
 * [updatedAt] is "last edited" and drives the list order; pinning does not change it.
 */
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
)
