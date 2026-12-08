package io.github.soheilrezvani.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import io.github.soheilrezvani.MarktplatzDatabase
import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.mapper.toDomain
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.core.data.paging.ProductRemoteMediator
import io.github.soheilrezvani.core.data.paging.SearchPagingSource
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

internal class OfflineFirstProductRepository(
    private val api: ProductApi,
    private val db: MarktplatzDatabase,
    private val time: TimeProvider,
) : ProductRepository {

    private val productDao = db.productDao()

    @OptIn(ExperimentalPagingApi::class)
    override fun pagedProducts(): Flow<PagingData<Product>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = ProductRemoteMediator(api, db, time),
            pagingSourceFactory = { productDao.pagingSource() }
        ).flow.map { page -> page.map { it.toDomain() } }


    override fun search(query: String): Flow<PagingData<Product>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            pagingSourceFactory = { SearchPagingSource(api, query) }
        ).flow

    override fun observeProduct(id: ProductId): Flow<Outcome<Product>> = flow {
        if (productDao.getById(id.value) != null) {
            emitAll(productDao.observeById(id.value).filterNotNull().map { Outcome.Success(it.toDomain()) })
        } else {
            emit(outcomeOf { api.getProduct(id.value).toEntity(position = -1, now = time.nowMillis()).toDomain() })
        }
    }


    private companion object {
        const val PAGE_SIZE = 20
    }
}
