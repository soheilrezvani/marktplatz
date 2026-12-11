package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import io.github.soheilrezvani.marktplatz.core.ui.text.UiText

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: ProductDetailUi) : ProductDetailUiState
    data class Error(val message: UiText) : ProductDetailUiState
}
