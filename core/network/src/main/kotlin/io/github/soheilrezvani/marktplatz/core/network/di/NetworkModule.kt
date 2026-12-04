package io.github.soheilrezvani.marktplatz.core.network.di

import io.github.soheilrezvani.marktplatz.core.network.KtorProductApi
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.github.soheilrezvani.marktplatz.core.network.createHttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun networkModule(enableLogging: Boolean) = module {
    single { createHttpClient(engine = OkHttp.create(), enableLogging = enableLogging) }
    singleOf(::KtorProductApi) bind ProductApi::class
}
