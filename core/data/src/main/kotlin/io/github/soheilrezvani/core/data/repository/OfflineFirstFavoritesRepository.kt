package io.github.soheilrezvani.core.data.repository

import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.marktplatz.core.database.dao.FavoriteDao
import io.github.soheilrezvani.marktplatz.core.database.entity.FavoritesEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.error.onFailure
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.network.FavoritesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class OfflineFirstFavoritesRepository(
    private val favoriteDao: FavoriteDao,
    private val favoritesApi: FavoritesApi,
    private val time: TimeProvider
) : FavoritesRepository {

    private val toggleMutex = Mutex()

    override fun observeFavoriteIds(): Flow<Set<ProductId>> =
        favoriteDao.observeIds().map { ids -> ids.map(::ProductId).toSet() }

    override fun observeIsFavorite(id: ProductId): Flow<Boolean> = favoriteDao.observeIsFavorite(id.value)

    override suspend fun toggle(id: ProductId): Outcome<Unit> = toggleMutex.withLock {
        val wasFavorite = favoriteDao.isFavorite(id.value)

        setLocal(id, isFavorite = !wasFavorite) // 1.optimistic: UI updates now

        outcomeOf { favoritesApi.setFavorite(id.value, isFavorite = !wasFavorite) } // 2.talk to server
            .onFailure { setLocal(id, isFavorite = wasFavorite) } // 3.failed -> undo
    }

    private suspend fun setLocal(id: ProductId, isFavorite: Boolean) {
        if (isFavorite) {
            favoriteDao.add(FavoritesEntity(productId = id.value, addedAt = time.nowMillis()))
        } else {
            favoriteDao.remove(id.value)
        }
    }
}
