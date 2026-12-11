package io.github.soheilrezvani.marktplatz.feature.productdetail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailRoute

fun EntryProviderScope<NavKey>.productDetailEntry(onBack: () -> Unit) {
    entry<ProductDetailKey> { key ->
        ProductDetailRoute(productId = ProductId(key.productId), onBack = onBack)
    }
}
