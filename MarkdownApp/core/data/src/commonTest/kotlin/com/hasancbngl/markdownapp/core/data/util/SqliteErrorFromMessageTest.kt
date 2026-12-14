package com.hasancbngl.markdownapp.core.data.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.hasancbngl.markdownapp.core.domain.util.DataError
import kotlin.test.Test

class SqliteErrorFromMessageTest {

    @Test
    fun `SQLITE_FULL from the bundled driver maps to DISK_FULL`() {
        assertThat(sqliteErrorFromMessage("Error code: 13, message: database or disk is full"))
            .isEqualTo(DataError.Local.DISK_FULL)
    }

    @Test
    fun `an extended result code of SQLITE_FULL maps to DISK_FULL`() {
        assertThat(sqliteErrorFromMessage("Error code: 269, message: x"))
            .isEqualTo(DataError.Local.DISK_FULL)
    }

    @Test
    fun `other or unparsable messages map to UNKNOWN`() {
        listOf(
            null,
            "",
            "database or disk is full",
            "Error code: 1, message: SQL logic error",
            "Error code: 130, message: x",
            "Error code: 1300",
            "Error code: 99999999999, message: x",
            "message: Error code: 13",
            "Error code: -13",
        ).forEach { message ->
            assertThat(sqliteErrorFromMessage(message), name = "message=$message")
                .isEqualTo(DataError.Local.UNKNOWN)
        }
    }
}
