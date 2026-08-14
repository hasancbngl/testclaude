package com.hasancbngl.testclaude.domain

/**
 * A single to-do item.
 *
 * [id] is [NEW_TODO_ID] for an item that has not been persisted yet; Room assigns the real id on
 * insert.
 */
data class Todo(
    val id: Long = NEW_TODO_ID,
    val title: String,
    val description: String,
    val isDone: Boolean = false,
)

/** Sentinel id for a to-do that does not exist in the database yet. */
const val NEW_TODO_ID: Long = -1L
