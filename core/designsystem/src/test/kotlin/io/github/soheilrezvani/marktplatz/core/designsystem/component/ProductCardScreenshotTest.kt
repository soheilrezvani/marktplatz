package io.github.soheilrezvani.marktplatz.core.designsystem.component

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.soheilrezvani.marktplatz.core.designsystem.captureThemed
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCard
import io.github.soheilrezvani.marktplatz.designsystem.core.component.sampleProductCardModel
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProductCardScreenshotTest {

    @Test
    fun `product card with discount and favorite`() {
        captureThemed("product_card_discount") {
            ProductCard(
                model = sampleProductCardModel,
                onClick = {},
                onFavoriteClick = {},
                modifier = Modifier.width(180.dp)
            )
        }
    }

    @Test
    fun `product card without discount, not favorite`() {
        captureThemed("product_radc_regular") {
            ProductCard(
                model = sampleProductCardModel.copy(originalPrice = null, isFavorite = false),
                onClick = {},
                onFavoriteClick = {},
                modifier = Modifier.width(180.dp)
            )
        }
    }
}
