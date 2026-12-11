package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

sealed interface ProductDetailAction {
    data object ToggleFavorite : ProductDetailAction
    data object Retry : ProductDetailAction
}
