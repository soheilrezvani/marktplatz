package io.github.soheilrezvani.marktplatz.core.feature.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import io.github.soheilrezvani.marktplatz.core.domain.error.asAppError
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import io.github.soheilrezvani.marktplatz.core.ui.component.EmptyView
import io.github.soheilrezvani.marktplatz.core.ui.component.ErrorView
import io.github.soheilrezvani.marktplatz.core.ui.component.LoadingView
import io.github.soheilrezvani.marktplatz.core.ui.component.UserMessageEffect
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import io.github.soheilrezvani.marktplatz.core.ui.text.asString
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCard
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCardModel
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.spacing
import io.github.soheilrezvani.marktplatz.feature.productlist.R
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductListScreen(
    state: ProductListUiState,
    items: LazyPagingItems<ProductItemUi>,
    onProductClick: (ProductId) -> Unit,
    onAction: (ProductListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshState = items.loadState.refresh
    val refreshFailedMessage = stringResource(R.string.product_list_refresh_failed)

    LaunchedEffect(refreshState) {
        if (refreshState is LoadState.Error && items.itemCount > 0) {
            snackbarHostState.showSnackbar(refreshFailedMessage)
        }
    }

    UserMessageEffect(
        message = state.userMessage,
        snackbarHostState = snackbarHostState,
        onMessageShown = { onAction(ProductListAction.UserMessageShown) }
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(title = { Text(stringResource(R.string.product_list_title)) })
                SearchField(
                    query = state.query,
                    onQueryChange = { onAction(ProductListAction.QueryChanged(it)) },
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.lg,
                        vertical = MaterialTheme.spacing.sm
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        val isEmpty = items.itemCount == 0

        when {
            isEmpty && refreshState is LoadState.Loading ->
                LoadingView(contentModifier)

            isEmpty && refreshState is LoadState.Error ->
                ErrorView(
                    message = refreshState.error.asAppError().toUiText(),
                    onRetry = items::retry,
                    modifier = contentModifier
                )

            isEmpty && refreshState is LoadState.NotLoading && items.loadState.append.endOfPaginationReached ->
                EmptyView(message = emptyMessage(state.query), modifier = contentModifier)

            else ->
                PullToRefreshBox(
                    isRefreshing = refreshState is LoadState.Loading,
                    onRefresh = items::refresh,
                    modifier = contentModifier
                ) {
                    ProductGrid(items = items, onProductClick = onProductClick, onAction = onAction)
                }
        }
    }
}
private fun emptyMessage(query: String): UiText {
    val trimmed = query.trim()
    return if (trimmed.isEmpty()) {
        UiText.Resource(R.string.product_list_empty)
    } else {
        UiText.Resource(R.string.search_no_results, listOf(trimmed))
    }
}

@Composable
fun ProductGrid(
    items: LazyPagingItems<ProductItemUi>,
    onProductClick: (ProductId) -> Unit,
    onAction: (ProductListAction) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(MaterialTheme.spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        modifier = Modifier.fillMaxSize().testTag("product_grid")
    ) {
        items(
            count = items.itemCount,
            key = items.itemKey { it.id.value },
            contentType = items.itemContentType { "product" }
        ) { index ->
            val item = items[index]
            if (item != null) {
                ProductCard(
                    model = item.card,
                    onClick = { onProductClick(item.id) },
                    onFavoriteClick = { onAction(ProductListAction.ToggleFavorite(item.id)) }
                )
            }
        }
        if (items.loadState.append !is LoadState.NotLoading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                AppendFooter(state = items.loadState.append, onRetry = items::retry)
            }
        }
    }
}

@Composable
fun AppendFooter(state: LoadState, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.lg),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is LoadState.Loading -> CircularProgressIndicator(Modifier.size(32.dp))

            is LoadState.Error -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = state.error.asAppError().toUiText().asString(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRetry) { Text(stringResource(UiR.string.action_retry)) }
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@PreviewLightDark
@Composable
private fun ProductListScreenPreview() {
    val items = flowOf(PagingData.from(previewItems)).collectAsLazyPagingItems()
    MarktplatzTheme {
        ProductListScreen(state = ProductListUiState(), items = items, onProductClick = {}, onAction = {})
    }
}

private val previewItems = List(6) { index ->
    ProductItemUi(
        id = ProductId(index),
        card = ProductCardModel(
            title = "Product $index",
            imageUrl = "",
            price = "$${index + 9}.99",
            originalPrice = if (index % 2 == 0) "$${index + 12}.99" else null,
            rating = 4.2f,
            isFavorite = index == 1
        )
    )
}
