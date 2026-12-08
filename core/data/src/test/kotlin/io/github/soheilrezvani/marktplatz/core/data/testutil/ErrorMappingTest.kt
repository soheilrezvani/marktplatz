package io.github.soheilrezvani.marktplatz.core.data.testutil

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.core.data.error.outcomeOf
import io.github.soheilrezvani.core.data.error.toAppError
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.junit.Test

class ErrorMappingTest {

    private suspend fun exceptionFor(status: HttpStatusCode): Throwable {
        val client = HttpClient(MockEngine { respond(content = "", status = status) }) {
            expectSuccess = true
        }
        val result = runCatching { client.get("https://example.com") }
        return requireNotNull(result.exceptionOrNull()) {
            "Expected an exception for $status, but the request succeeded with ${result.getOrNull()?.status}"
        }
    }

    @Test
    fun `404 maps to notFound`() = runTest {
        assertThat(exceptionFor(HttpStatusCode.NotFound).toAppError()).isEqualTo(AppError.NotFound)
    }

    @Test
    fun `5xx maps to Server with status code`() = runTest {
        assertThat(exceptionFor(HttpStatusCode.ServiceUnavailable).toAppError()).isEqualTo(AppError.Server(503))
    }

    @Test
    fun `IOException maps to network`() = runTest {
        assertThat(IOException("offline").toAppError()).isEqualTo(AppError.Network)
    }

    @Test(expected = CancellationException::class)
    fun `outcomeOf rethrows cancellation`() = runTest {
        outcomeOf { throw CancellationException("cancelled") }
    }
}
