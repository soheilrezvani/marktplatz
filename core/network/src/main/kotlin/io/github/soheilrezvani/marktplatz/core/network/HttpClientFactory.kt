package io.github.soheilrezvani.marktplatz.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal const val BASE_URL = "https://dummyjson.com/"

internal fun createHttpClient(engine: HttpClientEngine, enableLogging: Boolean): HttpClient = HttpClient(engine) {
    expectSuccess = true
    defaultRequest { url(BASE_URL) }
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }
        )
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 15_000
    }

    if (enableLogging) {
        install(Logging) { level = LogLevel.INFO }
    }
}
