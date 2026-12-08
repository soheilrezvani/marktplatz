package io.github.soheilrezvani.core.data.repository

import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.dao.FavoriteDao
import io.github.soheilrezvani.entity.FavoritesEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class OfflineFirstFavoritesRepository(
    private val favoriteDao: FavoriteDao,
    private val time: TimeProvider,
) : FavoritesRepository {
    override fun observeFavoriteIds(): Flow<Set<ProductId>> =
        favoriteDao.observeIds().map { ids -> ids.map(::ProductId).toSet() }

    override fun observeIsFavorite(id: ProductId): Flow<Boolean> =
        favoriteDao.observeIsFavorite(id.value)

    override suspend fun toggle(id: ProductId): Outcome<Unit> = outcomeOf {
        if (favoriteDao.isFavorite(id.value)) {
            favoriteDao.remove(id.value)
        } else {
            favoriteDao.add(FavoritesEntity(productId = id.value, addedAt = time.nowMillis()))
        }
    }
}
