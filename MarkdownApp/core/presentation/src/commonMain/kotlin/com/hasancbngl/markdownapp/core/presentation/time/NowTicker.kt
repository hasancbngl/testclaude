package com.hasancbngl.markdownapp.core.presentation.time

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** The current time, re-emitted regularly so "5m ago" labels stay current on screen. */
fun interface NowTicker {
    fun ticks(): Flow<Instant>
}

/** Emits [clock]'s time now and then every [period]. */
class ClockNowTicker(
    private val clock: Clock = Clock.System,
    private val period: Duration = 1.minutes,
) : NowTicker {
    override fun ticks(): Flow<Instant> = flow {
        while (true) {
            emit(clock.now())
            delay(period)
        }
    }
}
