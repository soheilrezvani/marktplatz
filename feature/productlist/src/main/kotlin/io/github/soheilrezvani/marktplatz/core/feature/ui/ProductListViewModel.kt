package io.github.soheilrezvani.marktplatz.core.feature.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ProductListViewModel(productRepository: ProductRepository, private val favoritesRepository: FavoritesRepository) :
    ViewModel() {

    val products: Flow<PagingData<ProductItemUi>> =
        productRepository.pagedProducts()
            .cachedIn(viewModelScope)
            .combine(favoritesRepository.observeFavoriteIds()) { pagingData, favoriteIds ->
                pagingData.map { product -> product.toItemUi(isFavorite = product.id in favoriteIds) }
            }

    fun onAction(action: ProductListAction) {
        when (action) {
            is ProductListAction.ToggleFavorite -> viewModelScope.launch {
                favoritesRepository.toggle(action.id)
            }
        }
    }
}
