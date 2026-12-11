package io.github.soheilrezvani.marktplatz.core.ui.error

import com.google.common.truth.Truth.assertThat
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.ui.R
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import org.junit.Test

class AppErrorTextTest {

    @Test
    fun `network error maps to the offline message`() {
        assertThat(AppError.Network.toUiText()).isEqualTo(UiText.Resource(R.string.error_network))
    }

    @Test
    fun `server error includes the status code`() {
        assertThat(AppError.Server(503).toUiText()).isEqualTo(UiText.Resource(R.string.error_server, listOf(503)))
    }
}
