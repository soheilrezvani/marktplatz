package io.github.soheilrezvani.marktplatz.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ProductPageDto(val products: List<ProductDto>, val total: Int, val skip: Int, val limit: Int)

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val brand: String? = null,
    val availabilityStatus: String? = null,
    val thumbnail: String,
    val images: List<String> = emptyList()
)
