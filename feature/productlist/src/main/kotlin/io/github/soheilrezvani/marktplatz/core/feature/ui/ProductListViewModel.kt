package io.github.soheilrezvani.marktplatz.core.feature.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import io.github.soheilrezvani.marktplatz.core.domain.error.onFailure
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import io.github.soheilrezvani.marktplatz.core.domain.usecase.SearchProductsUseCase
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class ProductListViewModel(
    private val savedStateHandle: SavedStateHandle,
    searchProducts: SearchProductsUseCase,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")
    private val userMessage = MutableStateFlow<UiText?>(null)

    val uiState: StateFlow<ProductListUiState> =
        combine(query, userMessage, ::ProductListUiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, ProductListUiState())

    val products: Flow<PagingData<ProductItemUi>> =
        query
            .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
            .map { it.trim() }
            .flatMapLatest { searchProducts(it) }
            .cachedIn(viewModelScope)
            .combine(favoritesRepository.observeFavoriteIds()) { pagingData, favoriteIds ->
                pagingData.map { product -> product.toItemUi(isFavorite = product.id in favoriteIds) }
            }

    fun onAction(action: ProductListAction) {
        when (action) {
            is ProductListAction.QueryChanged -> savedStateHandle[KEY_QUERY] = action.query

            is ProductListAction.ToggleFavorite -> viewModelScope.launch {
                favoritesRepository.toggle(action.id).onFailure {
                    userMessage.value = UiText.Resource(UiR.string.favorite_update_failed)
                }
            }

            is ProductListAction.UserMessageShown -> userMessage.value = null
        }
    }

    private companion object {
        const val KEY_QUERY = "query"
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
