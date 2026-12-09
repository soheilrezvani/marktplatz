package io.github.soheilrezvani.marktplatz.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorites")
data class FavoritesEntity(@PrimaryKey val productId: Int, val addedAt: Long)
