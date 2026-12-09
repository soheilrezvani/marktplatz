package io.github.soheilrezvani.marktplatz.core.feature.ui

import androidx.compose.runtime.Immutable
import io.github.soheilrezvani.marktplatz.core.model.ProductId
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductCardModel

@Immutable
data class ProductItemUi(val id: ProductId, val card: ProductCardModel)
