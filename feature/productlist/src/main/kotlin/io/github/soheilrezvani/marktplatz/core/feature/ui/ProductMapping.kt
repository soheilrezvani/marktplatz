package io.github.soheilrezvani.marktplatz.core.feature.ui

import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.ui.format.format
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCardModel
import java.util.Locale

internal fun Product.toItemUi(isFavorite: Boolean, locale: Locale = Locale.getDefault()) = ProductItemUi(
    id = id,
    card = ProductCardModel(
        title = title,
        imageUrl = thumbnailUrl,
        price = finalPrice.format(locale),
        originalPrice = if (hasDiscount) price.format(locale) else null,
        rating = rating.value.toFloat(),
        isFavorite = isFavorite
    )
)
