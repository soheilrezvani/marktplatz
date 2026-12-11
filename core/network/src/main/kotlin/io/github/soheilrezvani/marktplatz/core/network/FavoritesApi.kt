package io.github.soheilrezvani.marktplatz.core.network

import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import okio.IOException

interface FavoritesApi {
    suspend fun setFavorite(productId: Int, isFavorite: Boolean)
}

internal class SimulatedFavoritesApi(private val failureRate: Double, private val random: Random = Random.Default) :
    FavoritesApi {
    override suspend fun setFavorite(productId: Int, isFavorite: Boolean) {
        delay(SIMULATED_LATENCY_MILLIS.milliseconds)
        if (random.nextDouble() < failureRate) {
            throw IOException("Simulated network failure")
        }
    }

    private companion object {
        const val SIMULATED_LATENCY_MILLIS = 400L
    }
}
