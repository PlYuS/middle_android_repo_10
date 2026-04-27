package ru.yandex.buggyweatherapp.ui.state

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.compositionLocalOf

val LocalSnackbarHostState = compositionLocalOf {
    SnackbarHostState()
}