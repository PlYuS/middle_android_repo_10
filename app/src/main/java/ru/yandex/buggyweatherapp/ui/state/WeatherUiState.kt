package ru.yandex.buggyweatherapp.ui.state

import ru.yandex.buggyweatherapp.ui.model.WeatherData

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}