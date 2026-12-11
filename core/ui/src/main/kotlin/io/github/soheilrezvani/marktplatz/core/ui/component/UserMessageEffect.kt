package io.github.soheilrezvani.marktplatz.core.ui.component

import android.os.Message
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import io.github.soheilrezvani.marktplatz.core.ui.text.asString

@Composable
fun UserMessageEffect(message: UiText?, snackbarHostState: SnackbarHostState, onMessageShown: () -> Unit) {
    val text = message?.asString()
    LaunchedEffect(text) {
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            onMessageShown()
        }
    }
}
