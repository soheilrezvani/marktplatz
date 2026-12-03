package io.github.soheilrezvani.marktplatz.core.domain.repository

import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavoriteIds(): Flow<Set<ProductId>>
    fun observeIsFavorite(id: ProductId): Flow<Boolean>
    suspend fun toggle(id: ProductId): Outcome<Unit>
}
