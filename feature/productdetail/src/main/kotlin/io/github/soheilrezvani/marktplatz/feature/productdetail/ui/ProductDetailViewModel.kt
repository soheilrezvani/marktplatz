package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.soheilrezvani.marktplatz.core.domain.error.onFailure
import io.github.soheilrezvani.marktplatz.core.domain.repository.FavoritesRepository
import io.github.soheilrezvani.marktplatz.core.domain.usecase.ObserveProductDetailUseCase
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.core.ui.R as UiR
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModel(
    private val productId: ProductId,
    observeProductDetail: ObserveProductDetailUseCase,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val retryTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    private val _userMessage = MutableStateFlow<UiText?>(null)
    val userMessage: StateFlow<UiText?> = _userMessage.asStateFlow()

    val uiState: StateFlow<ProductDetailUiState> = retryTrigger
        .flatMapLatest {
            observeProductDetail(productId)
                .map { it.toUiState() }
                .onStart { emit(ProductDetailUiState.Loading) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProductDetailUiState.Loading
        )

    fun onAction(action: ProductDetailAction) {
        when (action) {
            ProductDetailAction.ToggleFavorite -> viewModelScope.launch {
                favoritesRepository.toggle(productId).onFailure {
                    _userMessage.value = UiText.Resource(UiR.string.favorite_update_failed)
                }
            }

            ProductDetailAction.Retry -> retryTrigger.tryEmit(Unit)

            ProductDetailAction.UserMessageShown -> _userMessage.value = null
        }
    }
}
