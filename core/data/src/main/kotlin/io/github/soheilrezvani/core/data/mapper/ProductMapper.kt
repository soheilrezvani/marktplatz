package io.github.soheilrezvani.core.data.mapper

import io.github.soheilrezvani.marktplatz.core.database.entity.ProductEntity
import io.github.soheilrezvani.marktplatz.core.model.Availability
import io.github.soheilrezvani.marktplatz.core.model.Discount
import io.github.soheilrezvani.marktplatz.core.model.Money
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.model.Rating
import io.github.soheilrezvani.marktplatz.core.network.model.ProductDto

private const val IMAGE_SEPARATOR = "\n"

fun ProductDto.toEntity(position: Int, now: Long): ProductEntity = ProductEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    brand = brand?.takeIf { it.isNotBlank() },
    priceMinor = Money.ofMajor(price).amountMinor,
    currencyCode = Money.DEFAULT_CURRENCY,
    discountPercent = discountPercentage.coerceIn(Discount.MIN_PERCENT, Discount.MAX_PERCENT),
    rating = rating.coerceIn(Rating.MIN, Rating.MAX),
    availability = parseAvailability(availabilityStatus).name,
    thumbnailUrl = thumbnail,
    imageUrls = images.joinToString(IMAGE_SEPARATOR),
    position = position,
    lastUpdated = now
)

fun ProductEntity.toDomain(): Product = Product(
    id = ProductId(id),
    title = title,
    description = description,
    category = category,
    brand = brand,
    price = Money(amountMinor = priceMinor, currencyCode = currencyCode),
    discount = Discount(discountPercent),
    rating = Rating(rating),
    availability = Availability.entries.firstOrNull { it.name == availability } ?: Availability.IN_STOCK,
    thumbnailUrl = thumbnailUrl,
    imageUrls = imageUrls.split(IMAGE_SEPARATOR).filter { it.isNotBlank() }
)

internal fun parseAvailability(status: String?): Availability {
    val normalized = status?.lowercase().orEmpty()
    return when {
        "out" in normalized -> Availability.OUT_OF_STOCK
        "low" in normalized -> Availability.LOW_STOCK
        else -> Availability.IN_STOCK
    }
}
