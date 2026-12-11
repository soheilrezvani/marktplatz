package io.github.soheilrezvani.marktplatz.core.feature.ui

import io.github.soheilrezvani.marktplatz.core.model.ProductId

sealed interface ProductListAction {
    data class QueryChanged(val query: String) : ProductListAction
    data class ToggleFavorite(val id: ProductId) : ProductListAction
    data object UserMessageShown : ProductListAction
}
