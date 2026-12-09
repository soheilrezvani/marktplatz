package io.github.soheilrezvani.marktplatz.core.feature.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListRoute
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.serialization.Serializable

fun EntryProviderScope<NavKey>.productListEntry(onProductClick: (ProductId) -> Unit) {
    entry<ProductListKey> {
        ProductListRoute(onProductClick = onProductClick)
    }
}
