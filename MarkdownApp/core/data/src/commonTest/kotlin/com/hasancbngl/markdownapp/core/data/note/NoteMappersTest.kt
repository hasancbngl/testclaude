package com.hasancbngl.markdownapp.core.data.note

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import com.hasancbngl.markdownapp.core.domain.note.Note
import kotlin.test.Test
import kotlin.time.Instant

class NoteMappersTest {

    @Test
    fun `toNote copies every field and reads timestamps as epoch milliseconds`() {
        val entity = NoteEntity(
            id = 9,
            title = "Ideas",
            content = "# Ideas",
            isPinned = true,
            createdAt = 1_700_000_000_123,
            updatedAt = 1_700_000_999_456,
        )

        assertThat(entity.toNote()).isEqualTo(
            Note(
                id = 9,
                title = "Ideas",
                content = "# Ideas",
                isPinned = true,
                createdAt = Instant.fromEpochSeconds(1_700_000_000, 123_000_000),
                updatedAt = Instant.fromEpochSeconds(1_700_000_999, 456_000_000),
            )
        )
    }

    @Test
    fun `timestamps before the epoch and at the epoch map exactly`() {
        listOf(-1L, 0L, -86_400_001L).forEach { millis ->
            val note = NoteEntity(0, "", "", false, createdAt = millis, updatedAt = millis).toNote()
            assertThat(note.createdAt.toEpochMilliseconds(), name = "millis=$millis").isEqualTo(millis)
        }
    }
}
