package io.github.soheilrezvani.marktplatz.testing.productlist

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.feature.ui.toItemUi
import io.github.soheilrezvani.marktplatz.core.model.Discount
import io.github.soheilrezvani.marktplatz.core.model.Money
import io.github.soheilrezvani.marktplatz.core.testing.data.aProduct
import java.util.Locale
import org.junit.Test

class ProductMappingTest {

    @Test
    fun `discounted product shows final and original price`() {
        val product = aProduct(price = Money(amountMinor = 1_000), discount = Discount(10.0))

        val card = product.toItemUi(isFavorite = false, locale = Locale.US).card

        assertThat(card.price).isEqualTo("$9.00")
        assertThat(card.originalPrice).isEqualTo("$10.00")
    }

    @Test
    fun `product without discount has no original price`() {
        val card = aProduct(discount = Discount.NONE).toItemUi(isFavorite = false, locale = Locale.US).card

        assertThat(card.originalPrice).isNull()
    }

    @Test
    fun `favorite state is past through`() {
        assertThat(aProduct().toItemUi(isFavorite = true).card.isFavorite).isTrue()
    }
}
