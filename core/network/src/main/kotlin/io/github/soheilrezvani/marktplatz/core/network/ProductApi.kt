package io.github.soheilrezvani.marktplatz.core.network

import io.github.soheilrezvani.marktplatz.core.network.model.ProductDto
import io.github.soheilrezvani.marktplatz.core.network.model.ProductPageDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

interface ProductApi {
    suspend fun getProducts(limit: Int, skip: Int): ProductPageDto
    suspend fun getProduct(id: Int): ProductDto
    suspend fun searchProducts(query: String, limit: Int, skip: Int): ProductPageDto
}

internal class KtorProductApi(private val client: HttpClient) : ProductApi {
    override suspend fun getProducts(limit: Int, skip: Int): ProductPageDto = client.get("products") {
        parameter("limit", limit)
        parameter("skip", skip)
    }.body()

    override suspend fun getProduct(id: Int): ProductDto = client.get("product/$id").body()

    override suspend fun searchProducts(query: String, limit: Int, skip: Int): ProductPageDto =
        client.get("products/search") {
            parameter("q", query)
            parameter("limit", limit)
            parameter("skip", skip)
        }.body()
}
