package io.github.soheilrezvani.marktplatz.testing.productlist

import androidx.paging.testing.asSnapshot
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListAction
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListViewModel
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.testing.MainDispatcherRule
import io.github.soheilrezvani.marktplatz.core.testing.data.aProduct
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeFavoritesRepository
import io.github.soheilrezvani.marktplatz.core.testing.repository.FakeProductRepository
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val products = FakeProductRepository()
    private val favorites = FakeFavoritesRepository()

    @Test
    fun `products are combined with favorite state`() = runTest {
        products.setPagedItems(listOf(aProduct(id = 1), aProduct(id = 2)))
        favorites.toggle(ProductId(2))
        val viewmodel = ProductListViewModel(products, favorites)

        val items = viewmodel.products.asSnapshot()

        assertThat(items.map { it.card.isFavorite }).containsExactly(false, true).inOrder()
    }

    @Test
    fun `toggle favorite action updates the item`() = runTest {
        products.setPagedItems(listOf(aProduct(id = 1)))
        val viewModel = ProductListViewModel(products, favorites)

        viewModel.onAction(ProductListAction.ToggleFavorite(ProductId(1)))

        assertThat(viewModel.products.asSnapshot().single().card.isFavorite).isTrue()
    }
}
