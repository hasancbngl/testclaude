package com.hasancbngl.markdownapp.core.presentation.di

import com.hasancbngl.markdownapp.core.presentation.time.ClockNowTicker
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import org.koin.dsl.module

val corePresentationModule = module {
    single<NowTicker> { ClockNowTicker() }
}
