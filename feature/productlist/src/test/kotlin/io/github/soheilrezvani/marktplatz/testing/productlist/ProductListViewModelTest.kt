package io.github.soheilrezvani.marktplatz.testing.productlist

import androidx.lifecycle.SavedStateHandle
import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.usecase.SearchProductsUseCase
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListAction
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListViewModel
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.testing.MainDispatcherRule
import io.github.soheilrezvani.marktplatz.core.testing.data.aProduct
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeFavoritesRepository
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeProductRepository
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val products = FakeProductRepository()
    private val favorites = FakeFavoritesRepository()

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = ProductListViewModel(
        savedStateHandle = savedStateHandle,
        searchProducts = SearchProductsUseCase(products),
        favoritesRepository = favorites
    )

    @Test
    fun `search waits until typing pauses`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.products.collect()
        }

        viewModel.onAction(ProductListAction.QueryChanged("phone"))

        advanceTimeBy(299.milliseconds)
        assertThat(products.lastSearchedQuery).isNull()

        advanceTimeBy(2.milliseconds)
        assertThat(products.lastSearchedQuery).isEqualTo("phone")
    }

    @Test
    fun `query is restored after process death`() = runTest {
        val viewModel = createViewModel(SavedStateHandle(mapOf("query" to "phone")))

        assertThat(viewModel.uiState.value.query).isEqualTo("phone")
    }

    @Test
    fun `failed favorite toggle shows a message until it is shown`() = runTest {
        favorites.failNextToggle = AppError.Network
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(awaitItem().userMessage).isNull()

            viewModel.onAction(ProductListAction.ToggleFavorite(ProductId(1)))
            assertThat(awaitItem().userMessage).isEqualTo(UiText.Resource(UiR.string.favorite_update_failed))

            viewModel.onAction(ProductListAction.UserMessageShown)
            assertThat(awaitItem().userMessage).isNull()
        }
    }

    @Test
    fun `products are combined with favorite state`() = runTest {
        products.setPagedItems(listOf(aProduct(id = 1), aProduct(id = 2)))
        favorites.toggle(ProductId(2))
        val viewmodel = createViewModel()

        val items = viewmodel.products.asSnapshot()

        assertThat(items.map { it.card.isFavorite }).containsExactly(false, true).inOrder()
    }

    @Test
    fun `toggle favorite action updates the item`() = runTest {
        products.setPagedItems(listOf(aProduct(id = 1)))
        val viewModel = createViewModel()

        viewModel.onAction(ProductListAction.ToggleFavorite(ProductId(1)))

        assertThat(viewModel.products.asSnapshot().single().card.isFavorite).isTrue()
    }
}
