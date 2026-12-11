package io.github.soheilrezvani.marktplatz.feature.productdetail.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// it's not productId due to: Navigation3 -> processDeath -> no serializer
// in core:model -> so Int here and will be ProductId again
@Serializable
data class ProductDetailKey(val productId: Int) : NavKey
