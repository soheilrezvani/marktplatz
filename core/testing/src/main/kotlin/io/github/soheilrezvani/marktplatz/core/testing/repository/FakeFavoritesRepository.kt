package io.github.soheilrezvani.marktplatz.core.testing.repository

import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeFavoritesRepository : FavoritesRepository {

    private val favoriteIds = MutableStateFlow<Set<ProductId>>(emptySet())
    var failNextToggle: AppError? = null

    override fun observeFavoriteIds(): Flow<Set<ProductId>> = favoriteIds

    override fun observeIsFavorite(id: ProductId): Flow<Boolean> = favoriteIds.map { id in it }.distinctUntilChanged()

    override suspend fun toggle(id: ProductId): Outcome<Unit> {
        failNextToggle?.let { error ->
            failNextToggle = null
            return Outcome.Failure(error)
        }
        favoriteIds.update { if (id in it) it - id else it + id }
        return Outcome.Success(Unit)
    }
}
