package io.github.soheilrezvani.marktplatz.core.feature.ui

import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCardModel
import org.koin.core.definition.indexKey

internal val sampleProductItems = List(6) { index ->
    ProductItemUi(
        id = ProductId(index + 1),
        card = ProductCardModel(
            title = "Product ${index + 1}",
            imageUrl = "",
            price = "$${index + 9}.99",
            originalPrice = if (index % 2 == 0) "$${index + 12}.99" else null,
            rating = 4.2f,
            isFavorite = index == 1
        )
    )
}
