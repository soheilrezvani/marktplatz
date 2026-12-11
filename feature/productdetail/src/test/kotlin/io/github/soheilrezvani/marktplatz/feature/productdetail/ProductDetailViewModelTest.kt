package io.github.soheilrezvani.marktplatz.feature.productdetail

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ObserveProductDetailUseCase
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.testing.MainDispatcherRule
import io.github.soheilrezvani.marktplatz.core.testing.data.aProduct
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeFavoritesRepository
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeProductRepository
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailAction
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailUiState
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val products = FakeProductRepository()
    private val favorites = FakeFavoritesRepository()
    private val productId = ProductId(1)

    private fun createViewModel() = ProductDetailViewModel(
        productId = productId,
        observeProductDetail = ObserveProductDetailUseCase(products, favorites),
        favoritesRepository = favorites
    )

    @Test
    fun `shows the product with its favorite state`() = runTest {
        products.setProduct(aProduct(id = 1, title = "Phone"))

        createViewModel().uiState.test {
            val state = awaitNotLoading() as ProductDetailUiState.Success
            assertThat(state.product.title).isEqualTo("Phone")
            assertThat(state.product.isFavorite).isFalse()
        }
    }

    @Test
    fun `toggling the favorite updates the state`() = runTest {
        products.setProduct(aProduct(id = 1))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitNotLoading()

            viewModel.onAction(ProductDetailAction.ToggleFavorite)

            assertThat((awaitItem() as ProductDetailUiState.Success).product.isFavorite).isTrue()
        }
    }

    @Test
    fun `error shows a user message`() = runTest {
        products.setError(productId, AppError.Network)

        createViewModel().uiState.test {
            assertThat(awaitNotLoading()).isEqualTo(ProductDetailUiState.Error(AppError.Network.toUiText()))
        }
    }

    @Test
    fun `retry subscribes to the product again`() = runTest {
        products.setError(productId, AppError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitNotLoading()

            viewModel.onAction(ProductDetailAction.Retry)
            awaitNotLoading()

            assertThat(products.observeProductCalls).isEqualTo(2)
        }
    }
}

/** Skips Loading states, which may or may not appear depending on timing. */
private suspend fun ReceiveTurbine<ProductDetailUiState>.awaitNotLoading(): ProductDetailUiState {
    var item = awaitItem()
    while (item is ProductDetailUiState.Loading) item = awaitItem()
    return item
}
