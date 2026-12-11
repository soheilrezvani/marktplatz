package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ProductDetail
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.core.ui.format.format
import java.util.Locale
import kotlinx.collections.immutable.toImmutableList

internal fun ProductDetail.toUi(locale: Locale = Locale.getDefault()) = ProductDetailUi(
    title = product.title,
    brand = product.brand,
    description = product.description,
    price = product.finalPrice.format(locale),
    originalPrice = if (product.hasDiscount) product.price.format(locale) else null,
    rating = product.rating.value.toFloat(),
    availability = product.availability,
    imageUrls = product.imageUrls.ifEmpty { listOf(product.thumbnailUrl) }.toImmutableList(),
    isFavorite = isFavorite
)

internal fun Outcome<ProductDetail>.toUiState(): ProductDetailUiState = when (this) {
    is Outcome.Success -> ProductDetailUiState.Success(data.toUi())
    is Outcome.Failure -> ProductDetailUiState.Error(error.toUiText())
}
