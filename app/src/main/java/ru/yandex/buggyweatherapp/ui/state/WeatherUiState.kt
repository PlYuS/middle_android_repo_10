package ru.yandex.buggyweatherapp.ui.state

import ru.yandex.buggyweatherapp.ui.model.WeatherData
import ru.yandex.buggyweatherapp.ui.utils.UiMessage

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
    data class Error(val message: UiMessage? = null, val data: WeatherData? = null) : WeatherUiState
}