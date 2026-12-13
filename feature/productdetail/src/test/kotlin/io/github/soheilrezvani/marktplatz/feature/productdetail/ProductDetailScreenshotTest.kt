package io.github.soheilrezvani.marktplatz.feature.productdetail

import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailScreen
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.ProductDetailUiState
import io.github.soheilrezvani.marktplatz.feature.productdetail.ui.sampleProductDetailUi
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi") // fixes size similar to Pixel
class ProductDetailScreenshotTest {

    @Test
    fun `detail success`() = captureState("detail_success", ProductDetailUiState.Success(sampleProductDetailUi))

    @Test
    fun `detail error`() = captureState("detail_error", ProductDetailUiState.Error(AppError.Network.toUiText()))

    @Test
    fun `detail loading`() = captureState("detail_loading", ProductDetailUiState.Loading)

    private fun captureState(name: String, state: ProductDetailUiState) {
        captureThemed(name) {
            ProductDetailScreen(state = state, userMessage = null, onAction = {}, onBack = {})
        }
    }
}
