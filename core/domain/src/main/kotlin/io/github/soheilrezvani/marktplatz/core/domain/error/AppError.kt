package io.github.soheilrezvani.marktplatz.core.domain.error
sealed interface AppError {
    data object Network : AppError
    data object NotFound : AppError
    data class Server(val code: Int) : AppError
    data class Unknown(val cause: Throwable? = null) : AppError
}
