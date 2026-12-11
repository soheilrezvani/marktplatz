package io.github.soheilrezvani.marktplatz.core.testing.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.testing.asPagingSourceFactory
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeProductRepository : ProductRepository {

    private val details = MutableStateFlow<Map<ProductId, Outcome<Product>>>(emptyMap())
    private var pagedItems: List<Product> = emptyList()

    var lastSearchedQuery: String? = null
        private set

    var pagedProductsCalls = 0
        private set

    var observeProductCalls = 0
        private set

    fun setProduct(product: Product) {
        details.update { it + (product.id to Outcome.Success(product)) }
    }

    fun setError(id: ProductId, error: AppError) {
        details.update { it + (id to Outcome.Failure(error)) }
    }

    fun setPagedItems(items: List<Product>) {
        pagedItems = items
    }

    override fun pagedProducts(): Flow<PagingData<Product>> {
        pagedProductsCalls++
        return pagerOf(pagedItems)
    }

    override fun search(query: String): Flow<PagingData<Product>> {
        lastSearchedQuery = query
        return pagerOf(pagedItems.filter { it.title.contains(query, ignoreCase = true) })
    }

    override fun observeProduct(id: ProductId): Flow<Outcome<Product>> {
        observeProductCalls++
        return details.map { it[id] }.filterNotNull()
    }

    private fun pagerOf(items: List<Product>): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(pageSize = 20),
        pagingSourceFactory = items.asPagingSourceFactory()
    ).flow
}
