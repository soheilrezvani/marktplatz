package io.github.soheilrezvani.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room3.Transactor
import androidx.room3.useWriterConnection
import io.github.soheilrezvani.MarktplatzDatabase
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.core.data.time.TimeProvider
import io.github.soheilrezvani.entity.ProductEntity
import io.github.soheilrezvani.entity.RemoteKeyEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.ktor.utils.io.CancellationException

@OptIn(ExperimentalPagingApi::class)
internal class ProductRemoteMediator(
    private val api: ProductApi,
    private val db: MarktplatzDatabase,
    private val time: TimeProvider,
    private val cacheTimeoutMillis: Long = DEFAULT_CACHE_TIMEOUT_MILLIS,
) : RemoteMediator<Int, ProductEntity>() {

    private val productDao = db.productDao()
    private val remoteKeyDao = db.remoteKeyDao()

    override suspend fun initialize(): InitializeAction {
        val oldestUpdate = productDao.oldestUpdate() ?: return InitializeAction.LAUNCH_INITIAL_REFRESH
        val isFresh = time.nowMillis() - oldestUpdate < cacheTimeoutMillis
        return if (isFresh) InitializeAction.SKIP_INITIAL_REFRESH else InitializeAction.LAUNCH_INITIAL_REFRESH
    }


    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ProductEntity>
    ): MediatorResult {
        val skip = when (loadType) {
            LoadType.REFRESH -> 0
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> remoteKeyDao.get(LABEL)?.nextSkip
                ?: return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val page = api.getProducts(limit = state.config.pageSize, skip = skip)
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
                        page.products.mapIndexed { index, dto -> dto.toEntity(position = skip + index, now = now) },
                    )
                }
            }
            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            MediatorResult.Error(AppException(e.toAppError()))
        }
    }


    companion object {
        internal const val LABEL = "products"
        internal const val DEFAULT_CACHE_TIMEOUT_MILLIS = 60 * 60 * 1000L
    }
}




