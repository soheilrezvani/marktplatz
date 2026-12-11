package io.github.soheilrezvani.marktplatz.feature.productdetail.di

import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ObserveProductDetailUseCase
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailViewModel
import org.koin.core.context.GlobalContext.get
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val productDetailModule = module {
    factoryOf(::ObserveProductDetailUseCase)
    viewModel { params ->
        ProductDetailViewModel(
            productId = params.get(),
            observeProductDetail = get(),
            favoritesRepository = get()
        )
    }
}
