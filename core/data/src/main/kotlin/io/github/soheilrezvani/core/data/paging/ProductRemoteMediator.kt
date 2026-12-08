package io.github.soheilrezvani.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room3.Transactor
import androidx.room3.useWriterConnection
import io.github.soheilrezvani.MarktplatzDatabase
import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.entity.ProductEntity
import io.github.soheilrezvani.entity.RemoteKeyEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.ktor.utils.io.CancellationException

@OptIn(ExperimentalPagingApi::class)
internal class ProductRemoteMediator(
    private val api: ProductApi,
    private val db: MarktplatzDatabase,
    private val time: TimeProvider,
    private val cacheTimeoutMillis: Long = DEFAULT_CACHE_TIMEOUT_MILLIS
) : RemoteMediator<Int, ProductEntity>() {

    private val productDao = db.productDao()
    private val remoteKeyDao = db.remoteKeyDao()

    override suspend fun initialize(): InitializeAction {
        val oldestUpdate = productDao.oldestUpdate() ?: return InitializeAction.LAUNCH_INITIAL_REFRESH
        val isFresh = time.nowMillis() - oldestUpdate < cacheTimeoutMillis
        return if (isFresh) InitializeAction.SKIP_INITIAL_REFRESH else InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(loadType: LoadType, state: PagingState<Int, ProductEntity>): MediatorResult {
        val skip = skipFor(loadType) ?: return MediatorResult.Success(endOfPaginationReached = true)

        return when (val outcome = outcomeOf { fetchAndStore(loadType, skip, state.config.pageSize) }) {
            is Outcome.Success -> MediatorResult.Success(endOfPaginationReached = outcome.data)
            is Outcome.Failure -> MediatorResult.Error(AppException(outcome.error))
        }
    }

    /** The offset to load, or null if there is nothing more to load in this direction. */
    private suspend fun skipFor(loadType: LoadType): Int? = when (loadType) {
        LoadType.REFRESH -> 0
        LoadType.PREPEND -> null
        LoadType.APPEND -> remoteKeyDao.get(LABEL)?.nextSkip
    }

    /** Loads one page and stores it. Returns true if the end of the list was reached. */
    private suspend fun fetchAndStore(loadType: LoadType, skip: Int, pageSize: Int): Boolean {
        val page = api.getProducts(limit = pageSize, skip = skip)
        val nextSkip = skip + page.products.size
        val endReached = page.products.isEmpty() || nextSkip >= page.total
        val now = time.nowMillis()

        db.useWriterConnection { transactor ->
            transactor.withTransaction(Transactor.SQLiteTransactionType.IMMEDIATE) {
                if (loadType == LoadType.REFRESH) {
                    productDao.clearAll()
                    remoteKeyDao.delete(LABEL)
                }
                remoteKeyDao.upsert(RemoteKeyEntity(label = LABEL, nextSkip = if (endReached) null else nextSkip))
                productDao.upsertAll(
                    page.products.mapIndexed { index, dto -> dto.toEntity(position = skip + index, now = now) }
                )
            }
        }
        return endReached
    }

    companion object {
        internal const val LABEL = "products"
        internal const val DEFAULT_CACHE_TIMEOUT_MILLIS = 60 * 60 * 1000L
    }
}
