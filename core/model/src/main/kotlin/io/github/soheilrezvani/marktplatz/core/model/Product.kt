package io.github.soheilrezvani.marktplatz.core.model

import kotlin.math.roundToLong

@JvmInline
value class Rating(val value: Double) {
    init {
        require(value in MIN..MAX) { "Rating must be between &MIN and $MAX: $value" }
    }
    companion object {
        const val MIN = 0.0
        const val MAX = 5.0
    }
}

enum class Availability {
    IN_STOCK,
    LOW_STOCK,
    OUT_OF_STOCK
}

@JvmInline
value class ProductId(val value: Int)

data class Product(
    val id: ProductId,
    val title: String,
    val description: String,
    val category: String,
    val brand: String?,
    val price: Money,
    val discount: Discount,
    val rating: Rating,
    val availability: Availability,
    val thumbnailUrl: String,
    val imageUrls: List<String>
) {
    val finalPrice: Money get() = price.discountBy(discount)
    val hasDiscount: Boolean get() = discount != Discount.NONE
}
