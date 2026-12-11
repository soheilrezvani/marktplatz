package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ProductDetailRoute(productId: ProductId, onBack: () -> Unit) {
    val viewModel: ProductDetailViewModel = koinViewModel(parameters = { parametersOf(productId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    ProductDetailScreen(
        state = state,
        userMessage = userMessage,
        onAction = viewModel::onAction,
        onBack = onBack
    )
}
