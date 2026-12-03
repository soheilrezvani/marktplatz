package io.github.soheilrezvani.marktplatz.core.domain.repository

import androidx.paging.PagingData
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun pagedProducts(): Flow<PagingData<Product>>
    fun search(query: String): Flow<PagingData<Product>>
    fun observeProduct(id: ProductId): Flow<Outcome<Product>>
}
