package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import androidx.compose.runtime.Immutable
import io.github.soheilrezvani.marktplatz.core.model.Availability
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class ProductDetailUi(
    val title: String,
    val brand: String?,
    val description: String,
    val price: String,
    val originalPrice: String?,
    val rating: Float,
    val availability: Availability,
    val imageUrls: ImmutableList<String>, // for stability point
    val isFavorite: Boolean
)
