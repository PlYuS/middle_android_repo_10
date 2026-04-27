package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import ru.yandex.buggyweatherapp.ui.state.LocalSnackbarHostState
import ru.yandex.buggyweatherapp.ui.utils.UiMessage

@Composable
fun MessageView(
    message: UiMessage?,
    onDismiss: () -> Unit
) {
    if (message == null) {
        return
    }

    val snackbarHostState = LocalSnackbarHostState.current
    val messageString = message.asString()
    LaunchedEffect(message) {
        snackbarHostState.showSnackbar(
            message = messageString,
            duration = SnackbarDuration.Long,
            withDismissAction = true,
        ).run {
            when (this) {
                SnackbarResult.Dismissed -> onDismiss()
                SnackbarResult.ActionPerformed -> Unit
            }
        }
    }
}