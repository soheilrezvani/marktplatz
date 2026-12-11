package io.github.soheilrezvani.marktplatz.core.ui.error

import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.ui.R
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText

fun AppError.toUiText(): UiText = when (this) {
    AppError.Network -> UiText.Resource(R.string.error_network)
    AppError.NotFound -> UiText.Resource(R.string.error_not_found)
    is AppError.Server -> UiText.Resource(R.string.error_server, listOf(code))
    is AppError.Unknown -> UiText.Resource(R.string.error_unknown)
}
