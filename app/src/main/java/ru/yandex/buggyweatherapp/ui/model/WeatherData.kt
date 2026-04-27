package ru.yandex.buggyweatherapp.ui.model

import ru.yandex.buggyweatherapp.domain.usecase.GetDateTimeStringFromTimestampUseCase
import ru.yandex.buggyweatherapp.domain.usecase.GetIconUrlFromCodeUseCase
import ru.yandex.buggyweatherapp.domain.usecase.GetTimeStringFromTimestampUseCase

data class WeatherData(
    val id: Long,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val feelsLike: Double,
    val minTemp: Double,
    val maxTemp: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val description: String,
    val icon: String,
    val sunriseTimestamp: Long,
    val sunsetTimestamp: Long,
    val timestamp: Long,

    var isFavorite: Boolean = false,
    var isSelected: Boolean = false
) {
    val iconUrl: String
        get() = getIconUrlFromCodeUseCase(icon)

    val weatherTime: String
        get() = getDateTimeStringFromTimestampUseCase(timestamp)

    val sunriseTime: String
        get() = getTimeStringFromTimestampUseCase(sunriseTimestamp)

    val sunsetTime: String
        get() = getTimeStringFromTimestampUseCase(sunsetTimestamp)

    companion object {
        private val getIconUrlFromCodeUseCase = GetIconUrlFromCodeUseCase()
        private val getDateTimeStringFromTimestampUseCase = GetDateTimeStringFromTimestampUseCase()
        private val getTimeStringFromTimestampUseCase = GetTimeStringFromTimestampUseCase()
    }
}
