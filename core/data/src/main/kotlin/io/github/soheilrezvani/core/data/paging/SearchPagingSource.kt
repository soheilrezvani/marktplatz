package io.github.soheilrezvani.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.core.data.mapper.toDomain
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.ktor.utils.io.CancellationException

internal class SearchPagingSource(
    private val api: ProductApi,
    private val query: String,
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val skip = params.key ?: 0
        return try {
            val page = api.searchProducts(query = query, limit = params.loadSize, skip = skip)
            val nextSkip = skip + page.products.size
            LoadResult.Page(
                data = page.products.mapIndexed { index, dto ->
                    dto.toEntity(position = skip + index, now = 0).toDomain()
                },
                prevKey = null,
                nextKey = if (page.products.isEmpty() || nextSkip >= page.total) null else nextSkip,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(AppException(e.toAppError()))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null
}
