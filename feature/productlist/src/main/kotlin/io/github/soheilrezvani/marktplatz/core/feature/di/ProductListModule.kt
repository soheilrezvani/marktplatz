package io.github.soheilrezvani.marktplatz.core.feature.di

import io.github.soheilrezvani.marktplatz.core.domain.usecase.SearchProductsUseCase
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val productListModule = module {
    factoryOf(::SearchProductsUseCase)
    viewModelOf(::ProductListViewModel)
}
