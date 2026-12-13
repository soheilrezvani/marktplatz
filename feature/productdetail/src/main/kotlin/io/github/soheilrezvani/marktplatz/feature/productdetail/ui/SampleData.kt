package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import io.github.soheilrezvani.marktplatz.core.model.Availability
import kotlinx.collections.immutable.persistentListOf

internal val sampleProductDetailUi = ProductDetailUi(
    title = "Wireless Headphones",
    brand = "Soundly",
    description = "Noise-cancelling headphones with 30 hours of battery life.",
    price = "$89.99",
    originalPrice = "$119.99",
    rating = 4.6f,
    availability = Availability.LOW_STOCK,
    imageUrls = persistentListOf("", ""),
    isFavorite = true,
)
