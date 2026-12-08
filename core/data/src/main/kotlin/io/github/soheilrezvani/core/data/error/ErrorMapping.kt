package io.github.soheilrezvani.core.data.error

import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.domain.error.AppException
import io.github.soheilrezvani.marktplatz.core.domain.error.Outcome
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.CancellationException
import kotlinx.io.IOException

internal fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error

    is ClientRequestException ->
        if (response.status == HttpStatusCode.NotFound) AppError.NotFound else AppError.Unknown(this)

    is ServerResponseException -> AppError.Server(response.status.value)

    is IOException -> AppError.Network

    else -> AppError.Unknown(this)
}

@Suppress("TooGenericExceptionCaught")
internal suspend inline fun <T> outcomeOf(block: () -> T): Outcome<T> = try {
    Outcome.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Outcome.Failure(e.toAppError())
}
