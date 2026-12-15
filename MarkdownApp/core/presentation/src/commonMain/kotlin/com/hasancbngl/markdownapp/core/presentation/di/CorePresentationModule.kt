package com.hasancbngl.markdownapp.core.presentation.di

import com.hasancbngl.markdownapp.core.presentation.time.ClockNowTicker
import com.hasancbngl.markdownapp.core.presentation.time.NowTicker
import com.hasancbngl.markdownapp.core.presentation.util.ApplicationScope
import org.koin.dsl.module

val corePresentationModule = module {
    single<NowTicker> { ClockNowTicker() }
    single { ApplicationScope() }
}
