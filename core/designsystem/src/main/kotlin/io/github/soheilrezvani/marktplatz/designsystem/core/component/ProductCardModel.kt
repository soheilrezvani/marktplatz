package io.github.soheilrezvani.marktplatz.designsystem.core.component

import androidx.compose.runtime.Immutable

@Immutable
data class ProductCardModel(
    val title: String,
    val imageUrl: String,
    val price: String,
    val originalPrice: String?,
    val rating: Float,
    val isFavorite: Boolean
)
