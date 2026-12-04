package io.github.soheilrezvani.core.network

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.network.KtorProductApi
import io.github.soheilrezvani.marktplatz.core.network.ProductApi
import io.github.soheilrezvani.marktplatz.core.network.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class KtorProductApiTest {

    private var lastRequest: HttpRequestData? = null

    private fun apiRespondingWith(body: String, status: HttpStatusCode = HttpStatusCode.OK): ProductApi {
        val engine = MockEngine { request ->
            lastRequest = request
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        return KtorProductApi(createHttpClient(engine, enableLogging = false))
    }

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "Missing ficture $name" }.readText()

    @Test
    fun `getProduct parses a real page`() = runTest {
        val api = apiRespondingWith(fixture("products_page.json"))

        val page = api.getProducts(limit = 20, skip = 0)

        assertThat(page.products).hasSize(20)
        assertThat(page.total).isGreaterThan(0)
    }

    @Test
    fun `getProducts sends path, limit and skip`() = runTest {
        val api = apiRespondingWith(fixture("products_page.json"))

        api.getProducts(limit = 20, skip = 40)

        val url = requireNotNull(lastRequest).url

        assertThat(url.encodedPath).isEqualTo("/products")
        assertThat(url.parameters["limit"]).isEqualTo("20")
        assertThat(url.parameters["skip"]).isEqualTo("40")
    }

    @Test
    fun `getProduct parses a single product`() = runTest {
        val api = apiRespondingWith(fixture("product_1.json"))

        val product = api.getProduct(1)

        assertThat(product.id).isEqualTo(1)
        assertThat(product.images).isNotEmpty()
    }

    @Test
    fun `404 throws ClientRequestException`() = runTest {
        val api = apiRespondingWith(
            body = """ {"message":"product with id '999' not found"}""",
            status = HttpStatusCode.NotFound
        )
        val error = runCatching { api.getProduct(999) }.exceptionOrNull()

        assertThat(error).isInstanceOf(ClientRequestException::class.java)
    }
}
