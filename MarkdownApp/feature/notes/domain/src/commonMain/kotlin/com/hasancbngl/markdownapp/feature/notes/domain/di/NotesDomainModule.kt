package com.hasancbngl.markdownapp.feature.notes.domain.di

import com.hasancbngl.markdownapp.feature.notes.domain.importnote.ImportNote
import com.hasancbngl.markdownapp.feature.notes.domain.samples.SeedSampleNotes
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val notesDomainModule = module {
    factoryOf(::ImportNote)
    factoryOf(::SeedSampleNotes)
}
