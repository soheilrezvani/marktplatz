package io.github.soheilrezvani.marktplatz.core.domain.usecase

import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.error.map
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ProductDetail(val product: Product, val isFavorite: Boolean)

class ObserveProductDetailUseCase(private val products: ProductRepository, private val favorites: FavoritesRepository) {
    operator fun invoke(id: ProductId): Flow<Outcome<ProductDetail>> = combine(
        products.observeProduct(id),
        favorites.observeIsFavorite(id)
    ) { outcome, isFavorite ->
        outcome.map { products -> ProductDetail(products, isFavorite) }
    }
}
