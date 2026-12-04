package io.github.soheilrezvani.marktplatz.core.domain.usecase

import androidx.paging.PagingData
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import io.github.soheilrezvani.marktplatz.core.model.Product
import kotlinx.coroutines.flow.Flow

class SearchProductsUseCase(private val products: ProductRepository) {
    operator fun invoke(query: String): Flow<PagingData<Product>> {
        val trimmed = query.trim()
        return if (trimmed.length < MIN_QUERY_LENGTH) {
            products.pagedProducts()
        } else {
            products.search(trimmed)
        }
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
