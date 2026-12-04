package io.github.soheilrezvani.marktplatz.core.testing.data

import io.github.soheilrezvani.marktplatz.core.model.Availability
import io.github.soheilrezvani.marktplatz.core.model.Discount
import io.github.soheilrezvani.marktplatz.core.model.Money
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.model.Rating

fun aProduct(
    id: Int = 1,
    title: String = "Test product $id",
    price: Money = Money(amountMinor = 1_999),
    discount: Discount = Discount.NONE,
    availability: Availability = Availability.IN_STOCK
) = Product(
    id = ProductId(id),
    title = title,
    description = "Description of $title",
    category = "smartPhone",
    brand = "Brand",
    price = price,
    discount = discount,
    rating = Rating(4.5),
    availability = availability,
    thumbnailUrl = "https://example.com/$id.jpg",
    imageUrls = listOf("https://example.com/$id.jpg")
)
