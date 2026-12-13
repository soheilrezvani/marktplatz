package io.github.soheilrezvani.marktplatz.testing.productlist

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToLog
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductItemUi
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListAction
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListScreen
import io.github.soheilrezvani.marktplatz.core.feature.ui.ProductListUiState
import io.github.soheilrezvani.marktplatz.core.feature.ui.sampleProductItems
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.feature.productlist.R
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ProductListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mutableListOf<ProductListAction>()


    private fun setScreen(
        pagingData: PagingData<ProductItemUi>,
        state: ProductListUiState = ProductListUiState(),
        onProductClick: (ProductId) -> Unit = {},
    ) {
        composeRule.setContent {
            val items = flowOf(pagingData).collectAsLazyPagingItems()
            MarktplatzTheme {
                ProductListScreen(
                    state = state,
                    items = items,
                    onProductClick = onProductClick,
                    onAction = { actions += it },
                )
            }
        }
    }

    @Test
    fun `tapping a product opens it`(){
        var clicked: ProductId? = null
        setScreen(PagingData.from(sampleProductItems), onProductClick = { clicked = it})

        composeRule.onNodeWithText(sampleProductItems.first().card.title).performClick()

        assertThat(clicked).isEqualTo(sampleProductItems.first().id)
    }

    @Test
    fun `typing in the search field sends query`(){
        setScreen(PagingData.from(sampleProductItems))

        composeRule.onNode(hasSetTextAction()).performTextInput("pho")

        assertThat(actions).contains(ProductListAction.QueryChanged("pho"))
    }

    @Test
    fun `search without result show a specific message`(){
        ShadowLog.stream = System.out
        setScreen(PagingData.empty(endOfListLoadStates), state = ProductListUiState(query = "xyz"))

        composeRule.onNodeWithText(context.getString(R.string.search_no_results, "xyz")).assertIsDisplayed()

    }

    @Test
    fun `failed first load shows the error message`(){
        setScreen(PagingData.empty(failedRefreshLoadStates))

        composeRule.onNodeWithText(context.getString(UiR.string.error_network)).assertIsDisplayed()
    }
}

internal val endOfListLoadStates = LoadStates(
    refresh = LoadState.NotLoading(endOfPaginationReached = false),
    prepend = LoadState.NotLoading(endOfPaginationReached = true),
    append = LoadState.NotLoading(endOfPaginationReached = true),
)

internal val failedRefreshLoadStates = LoadStates(
    refresh = LoadState.Error(AppException(AppError.Network)),
    prepend = LoadState.NotLoading(endOfPaginationReached = false),
    append = LoadState.NotLoading(endOfPaginationReached = false),
)
