package ru.yandex.buggyweatherapp.domain.repository

import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.ui.model.WeatherData

interface WeatherRepository {
    suspend fun getWeatherData(location: Location): Result<WeatherData>
    suspend fun getWeatherForCity(cityName: String): Result<WeatherData>
    fun getLastCachedData(): WeatherData?
}