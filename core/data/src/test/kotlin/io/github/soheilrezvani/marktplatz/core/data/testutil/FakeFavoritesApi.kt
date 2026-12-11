package io.github.soheilrezvani.marktplatz.core.data.testutil

import io.github.soheilrezvani.marktplatz.core.network.FavoritesApi

internal class FakeFavoritesApi : FavoritesApi {

    var failWith: Exception? = null
    var onCall: suspend () -> Unit = {}
    val calls = mutableListOf<Pair<Int, Boolean>>()

    override suspend fun setFavorite(productId: Int, isFavorite: Boolean) {
        onCall()
        calls += productId to isFavorite
        failWith?.let { throw it }
    }
}
