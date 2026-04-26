package ru.yandex.buggyweatherapp.domain.network

import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.ui.model.WeatherData

interface NetworkDataSource {
    suspend fun getWeatherData(location: Location): Result<WeatherData>
    suspend fun getWeatherForCity(cityName: String): Result<WeatherData>
}