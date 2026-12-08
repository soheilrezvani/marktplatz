package io.github.soheilrezvani.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.core.data.mapper.toDomain
import io.github.soheilrezvani.core.data.mapper.toEntity
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.github.soheilrezvani.marktplatz.core.model.Product
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.github.soheilrezvani.marktplatz.core.network.model.ProductPageDto
import io.ktor.utils.io.CancellationException

internal class SearchPagingSource(private val api: ProductApi, private val query: String) :
    PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val skip = params.key ?: 0
        return when (
            val outcome = outcomeOf {
                api.searchProducts(query = query, limit = params.loadSize, skip = skip)
            }
        ) {
            is Outcome.Success -> outcome.data.toLoadResult(skip)
            is Outcome.Failure -> LoadResult.Error(AppException(outcome.error))
        }
    }

    private fun ProductPageDto.toLoadResult(skip: Int): LoadResult.Page<Int, Product> {
        val nextSkip = skip + products.size
        return LoadResult.Page(
            data = products.mapIndexed { index, dto -> dto.toEntity(position = skip + index, now = 0).toDomain() },
            prevKey = null,
            nextKey = if (products.isEmpty() || nextSkip >= total) null else nextSkip
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null
}
