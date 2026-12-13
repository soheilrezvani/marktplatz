package io.github.soheilrezvani.marktplatz.testing.productlist

import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductItemUi
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListScreen
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListUiState
import io.github.soheilrezvani.marktplatz.core.feature.ui.sampleProductItems
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode


@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")// fixes size similar to Pixel
class ProductListScreenshotTest {

    @Test
    fun `list with products`() =
        captureList("list_products", PagingData.from(sampleProductItems))

    @Test
    fun `list search without results`() =
        captureList("list_search_empty", PagingData.empty(endOfListLoadStates), ProductListUiState(query = "qwe"))

    @Test
    fun `list error`() =
        captureList("list_error", PagingData.empty(failedRefreshLoadStates))

    private fun captureList(
        name: String,
        pagingData: PagingData<ProductItemUi>,
        state: ProductListUiState = ProductListUiState(),
    ) {
        captureThemed(name) {
            val items = flowOf(pagingData).collectAsLazyPagingItems()
            ProductListScreen(state = state, items = items, onProductClick = {}, onAction = {})
        }
    }

}
