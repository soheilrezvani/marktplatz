package io.github.soheilrezvani.marktplatz.core.domain.error

class AppException(val error: AppError) : Exception(error.toString())

fun Throwable.asAppError(): AppError = (this as? AppException)?.error ?: AppError.Unknown(this)
