package io.github.soheilrezvani.marktplatz.core.network.di

import io.github.soheilrezvani.marktplatz.core.network.FavoritesApi
import io.github.soheilrezvani.marktplatz.core.network.KtorProductApi
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.github.soheilrezvani.marktplatz.core.network.SimulatedFavoritesApi
import io.github.soheilrezvani.marktplatz.core.network.createHttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun networkModule(enableLogging: Boolean, favoritesFailureRate: Double = 0.0) = module {
    single { createHttpClient(engine = OkHttp.create(), enableLogging = enableLogging) }
    singleOf(::KtorProductApi) bind ProductApi::class
    single<FavoritesApi> { SimulatedFavoritesApi(failureRate = favoritesFailureRate) }
}
