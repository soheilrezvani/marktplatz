package io.github.soheilrezvani.marktplatz.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val brand: String?,
    val priceMinor: Long,
    val currencyCode: String,
    val discountPercent: Double,
    val rating: Double,
    val availability: String,
    val thumbnailUrl: String,
    val imageUrls: String,
    val position: Int,
    val lastUpdated: Long
)
