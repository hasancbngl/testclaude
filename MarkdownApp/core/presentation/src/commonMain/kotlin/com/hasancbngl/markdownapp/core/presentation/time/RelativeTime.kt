package com.hasancbngl.markdownapp.core.presentation.time

import androidx.compose.runtime.Composable
import com.hasancbngl.markdownapp.core.presentation.generated.resources.Res
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_hours_ago
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_just_now
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_minutes_ago
import com.hasancbngl.markdownapp.core.presentation.generated.resources.date_month_day
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_on_date
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_on_weekday
import com.hasancbngl.markdownapp.core.presentation.generated.resources.months_short
import com.hasancbngl.markdownapp.core.presentation.generated.resources.edited_yesterday
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_hours_ago_short
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_hours_short
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_just_now
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_minutes_ago_short
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_minutes_short
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_now
import com.hasancbngl.markdownapp.core.presentation.generated.resources.time_yesterday
import com.hasancbngl.markdownapp.core.presentation.generated.resources.weekdays_full
import com.hasancbngl.markdownapp.core.presentation.generated.resources.weekdays_short
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/**
 * How long ago a note was edited, bucketed as in the designs (app.js → `ago`): under a
 * minute, minutes, hours, under two days, the weekday within a week, else the date.
 */
sealed interface RelativeTime {
    data object JustNow : RelativeTime
    data class Minutes(val minutes: Int) : RelativeTime
    data class Hours(val hours: Int) : RelativeTime
    data object Yesterday : RelativeTime
    data class Weekday(val dayOfWeek: DayOfWeek) : RelativeTime
    data class Date(val month: Month, val day: Int) : RelativeTime
}

/**
 * Buckets [then] relative to [now]. A [then] in the future (the clock went backwards)
 * counts as just now. Weekday and date are read in [timeZone].
 */
fun relativeTime(then: Instant, now: Instant, timeZone: TimeZone): RelativeTime {
    val elapsed = now - then
    return when {
        elapsed < 1.minutes -> RelativeTime.JustNow
        elapsed < 1.hours -> RelativeTime.Minutes(elapsed.inWholeMinutes.toInt())
        elapsed < 1.days -> RelativeTime.Hours(elapsed.inWholeHours.toInt())
        elapsed < 2.days -> RelativeTime.Yesterday
        else -> {
            val date = then.toLocalDateTime(timeZone).date
            if (elapsed < 7.days) RelativeTime.Weekday(date.dayOfWeek) else RelativeTime.Date(date.month, date.day)
        }
    }
}

/** The note card chip: "Now", "5m", "3h", "Yesterday", "Mon", "Dec 3". */
@Composable
fun RelativeTime.shortLabel(): String = when (this) {
    RelativeTime.JustNow -> stringResource(Res.string.time_now)
    is RelativeTime.Minutes -> stringResource(Res.string.time_minutes_short, minutes)
    is RelativeTime.Hours -> stringResource(Res.string.time_hours_short, hours)
    else -> dayLabel()
}

/** The pinned card: "Just now", "5m ago", "3h ago", "Yesterday", "Mon", "Dec 3". */
@Composable
fun RelativeTime.pinnedLabel(): String = when (this) {
    RelativeTime.JustNow -> stringResource(Res.string.time_just_now)
    is RelativeTime.Minutes -> stringResource(Res.string.time_minutes_ago_short, minutes)
    is RelativeTime.Hours -> stringResource(Res.string.time_hours_ago_short, hours)
    else -> dayLabel()
}

/** The note meta line: "Edited just now", "Edited 5 min ago", …, "Edited on Monday", "Edited on Dec 3". */
@Composable
fun RelativeTime.editedLabel(): String = when (this) {
    RelativeTime.JustNow -> stringResource(Res.string.edited_just_now)
    is RelativeTime.Minutes -> stringResource(Res.string.edited_minutes_ago, minutes)
    is RelativeTime.Hours -> stringResource(Res.string.edited_hours_ago, hours)
    RelativeTime.Yesterday -> stringResource(Res.string.edited_yesterday)
    is RelativeTime.Weekday -> stringResource(Res.string.edited_on_weekday, weekdayLabel(dayOfWeek, short = false))
    is RelativeTime.Date -> stringResource(Res.string.edited_on_date, dateLabel(month, day))
}

@Composable
private fun RelativeTime.dayLabel(): String = when (this) {
    is RelativeTime.Weekday -> weekdayLabel(dayOfWeek, short = true)
    is RelativeTime.Date -> dateLabel(month, day)
    else -> stringResource(Res.string.time_yesterday)
}

/** The weekday in the device language: "Mon"/"Monday", "Pzt"/"Pazartesi". */
@Composable
private fun weekdayLabel(dayOfWeek: DayOfWeek, short: Boolean): String =
    weekdayName(dayOfWeek, stringArrayResource(if (short) Res.array.weekdays_short else Res.array.weekdays_full))

/** "Dec 3" in English, "3 Ara" in Turkish (designs → `toLocaleDateString(…, {month:'short', day:'numeric'})`). */
@Composable
private fun dateLabel(month: Month, day: Int): String =
    stringResource(Res.string.date_month_day, monthName(month, stringArrayResource(Res.array.months_short)), day)

/** Picks [dayOfWeek] from Monday-first [names]. */
internal fun weekdayName(dayOfWeek: DayOfWeek, names: List<String>): String = names[dayOfWeek.ordinal]

/** Picks [month] from January-first [names]. */
internal fun monthName(month: Month, names: List<String>): String = names[month.ordinal]
