package ru.yandex.buggyweatherapp.ui.model

data class WeatherData(
    val id: Long,
    val cityName: String,
    val country: String,
    val temperature: Double,
    val feelsLike: Double,
    val minTemp: Double,
    val maxTemp: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val description: String,
    val icon: String,
    val cloudiness: Int,
    val sunriseTime: Long,
    val sunsetTime: Long,
    val timezone: Int,
    val timestamp: Long,
    val rain: Double? = null,
    val snow: Double? = null,

    var isFavorite: Boolean = false,
    var isSelected: Boolean = false
)
