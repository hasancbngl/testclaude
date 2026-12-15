package com.hasancbngl.markdownapp.core.presentation.time

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone

class RelativeTimeTest {

    // Tuesday 2026-12-15 12:00 UTC.
    private val now = Instant.parse("2026-12-15T12:00:00Z")

    private fun ago(elapsed: Duration, zone: TimeZone = TimeZone.UTC) = relativeTime(now - elapsed, now, zone)

    @Test
    fun `each bucket switches exactly at its boundary`() {
        val cases = listOf(
            Duration.ZERO to RelativeTime.JustNow,
            (1.minutes - 1.milliseconds) to RelativeTime.JustNow,
            1.minutes to RelativeTime.Minutes(1),
            (1.hours - 1.milliseconds) to RelativeTime.Minutes(59),
            1.hours to RelativeTime.Hours(1),
            (1.days - 1.milliseconds) to RelativeTime.Hours(23),
            1.days to RelativeTime.Yesterday,
            (2.days - 1.milliseconds) to RelativeTime.Yesterday,
            2.days to RelativeTime.Weekday(DayOfWeek.SUNDAY),
            (7.days - 1.milliseconds) to RelativeTime.Weekday(DayOfWeek.TUESDAY),
            7.days to RelativeTime.Date(Month.DECEMBER, 8),
        )
        cases.forEach { (elapsed, expected) ->
            assertThat(ago(elapsed), name = "elapsed=$elapsed").isEqualTo(expected)
        }
    }

    @Test
    fun `an edit in the future after a clock correction counts as just now`() {
        assertThat(ago((-3).hours)).isEqualTo(RelativeTime.JustNow)
    }

    @Test
    fun `weekday and date are read in the given time zone`() {
        // 2026-12-12 23:30 UTC is already Sunday the 13th in Tokyo.
        val then = Instant.parse("2026-12-12T23:30:00Z")
        assertThat(relativeTime(then, now, TimeZone.UTC)).isEqualTo(RelativeTime.Weekday(DayOfWeek.SATURDAY))
        assertThat(relativeTime(then, now, TimeZone.of("Asia/Tokyo"))).isEqualTo(RelativeTime.Weekday(DayOfWeek.SUNDAY))
    }

    @Test
    fun `dates across a year boundary and leap day keep month and day`() {
        val leap = Instant.parse("2024-02-29T10:00:00Z")
        assertThat(relativeTime(leap, now, TimeZone.UTC)).isEqualTo(RelativeTime.Date(Month.FEBRUARY, 29))
    }

    @Test
    fun `weekdays map onto a Monday-first name list`() {
        val names = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
        assertThat(weekdayName(DayOfWeek.MONDAY, names)).isEqualTo("Pzt")
        assertThat(weekdayName(DayOfWeek.SUNDAY, names)).isEqualTo("Paz")
    }

    @Test
    fun `months map onto a January-first name list`() {
        val names = listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara")
        assertThat(monthName(Month.JANUARY, names)).isEqualTo("Oca")
        assertThat(monthName(Month.DECEMBER, names)).isEqualTo("Ara")
    }
}
