package io.github.soheilrezvani.marktplatz.feature.productdetail

import android.content.Context
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.designsystem.R as DsR
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailAction
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailScreen
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailUiState
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.sampleProductDetailUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProductDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mutableListOf<ProductDetailAction>()

    private fun setScreen(state: ProductDetailUiState, onBack: () -> Unit = {}) {
        composeRule.setContent {
            MarktplatzTheme {
                ProductDetailScreen(
                    state = state,
                    userMessage = null,
                    onAction = { actions += it },
                    onBack = onBack
                )
            }
        }
    }

    @Test
    fun `loading state shows a progress indicator`() {
        setScreen(ProductDetailUiState.Loading)

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun `error state shows the message and retries on click`() {
        setScreen(ProductDetailUiState.Error(AppError.Network.toUiText()))

        composeRule.onNodeWithText(context.getString(UiR.string.error_network)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(UiR.string.action_retry)).performClick()

        assertThat(actions).containsExactly(ProductDetailAction.Retry)
    }

    @Test
    fun `success state shows the product and toggles the favorite`() {
        setScreen(ProductDetailUiState.Success(sampleProductDetailUi.copy(isFavorite = false)))

        composeRule.onNodeWithText(sampleProductDetailUi.title).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(DsR.string.favorite_add)).performClick()

        assertThat(actions).containsExactly(ProductDetailAction.ToggleFavorite)
    }

    @Test
    fun `discounted price is announced with the original price`() {
        setScreen(ProductDetailUiState.Success(sampleProductDetailUi))

        val expected = context.getString(DsR.string.price_discounted_content_description, "$89.99", "$119.99")
        composeRule.onNodeWithContentDescription(expected).assertIsDisplayed()
    }

    @Test
    fun `back arrow calls onBack`() {
        var backClicked = false
        setScreen(ProductDetailUiState.Loading, onBack = { backClicked = true })

        composeRule.onNodeWithContentDescription(context.getString(R.string.navigate_back)).performClick()

        assertThat(backClicked).isTrue()
    }
}
