package com.hasancbngl.markdownapp.feature.search.domain.di

import com.hasancbngl.markdownapp.feature.search.domain.RankSearchResults
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val searchDomainModule = module {
    factoryOf(::RankSearchResults)
}
