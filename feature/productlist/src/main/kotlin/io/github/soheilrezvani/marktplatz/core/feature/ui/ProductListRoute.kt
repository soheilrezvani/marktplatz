package io.github.soheilrezvani.marktplatz.core.feature.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun ProductListRoute(onProductClick: (ProductId) -> Unit, viewModel: ProductListViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val items = viewModel.products.collectAsLazyPagingItems()

    ProductListScreen(
        state = state,
        items = items,
        onProductClick = onProductClick,
        onAction = viewModel::onAction
    )
}
