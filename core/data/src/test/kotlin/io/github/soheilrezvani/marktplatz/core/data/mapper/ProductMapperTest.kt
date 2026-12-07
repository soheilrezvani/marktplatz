package io.github.soheilrezvani.marktplatz.core.data.mapper

import com.google.auto.value.AutoValue
import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.core.data.mapper.parseAvailability
import io.github.soheilrezvani.core.data.mapper.toDomain
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.marktplatz.core.model.Availability
import io.github.soheilrezvani.marktplatz.core.model.Discount
import io.github.soheilrezvani.marktplatz.core.model.Money
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.model.Rating
import io.github.soheilrezvani.marktplatz.core.network.model.ProductDto
import org.junit.Test

class ProductMapperTest {
    private val dto = ProductDto(
        id = 1,
        title = "Phone",
        description = "A phone",
        category = "smartphones",
        price = 9.99,
        discountPercentage = 10.0,
        rating = 4.5,
        brand = "Brand",
        availabilityStatus = "Low Stock",
        thumbnail = "https://example.com/t.jpg",
        images = listOf("https://example.com/1.jpg", "https://example.com/2.jpg")
    )

    @Test
    fun `dto to domain keeps all values through the database model`() {
        val product = dto.toEntity(position = 0, now = 0).toDomain()

        assertThat(product.id).isEqualTo(ProductId(1))
        assertThat(product.price).isEqualTo(Money(amountMinor = 999))
        assertThat(product.finalPrice).isEqualTo(Money(amountMinor = 899))
        assertThat(product.availability).isEqualTo(Availability.LOW_STOCK)
        assertThat(
            product.imageUrls
        ).containsExactly("https://example.com/1.jpg", "https://example.com/2.jpg").inOrder()
    }

    @Test
    fun `out of range values from API are clamped instead of crashing`() {
        val product = dto.copy(rating = 5.1, discountPercentage = -3.0).toEntity(0, 0).toDomain()

        assertThat(product.rating).isEqualTo(Rating(5.0))
        assertThat(product.discount).isEqualTo(Discount.NONE)
    }

    @Test
    fun `blank brand become null`() {
        val product = dto.copy(brand = " ").toEntity(0, 0).toDomain()

        assertThat(product.brand).isNull()
    }

    @Test
    fun `empty image list stays empty`() {
        val product = dto.copy(images = emptyList()).toEntity(0, 0).toDomain()

        assertThat(product.imageUrls).isEmpty()
    }

    @Test
    fun `availability text is parsed case-insensitively with a safe fallback`() {
        assertThat(parseAvailability("Out of stock")).isEqualTo(Availability.OUT_OF_STOCK)
        assertThat(parseAvailability("IN STOCK")).isEqualTo(Availability.IN_STOCK)
        assertThat(parseAvailability(null)).isEqualTo(Availability.IN_STOCK)
        assertThat(parseAvailability("something new")).isEqualTo(Availability.IN_STOCK)
    }
}
