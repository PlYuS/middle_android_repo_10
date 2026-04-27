package ru.yandex.buggyweatherapp.domain

import ru.yandex.buggyweatherapp.data.model.WeatherApiModel
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import javax.inject.Inject

class WeatherDataMapper @Inject constructor() {

    fun mapFromApiModel(data: WeatherApiModel): WeatherData {
        return WeatherData(
            id = data.id,
            cityName = data.cityName ?: "",
            latitude = data.coordinates?.latitude ?: 0.0,
            longitude = data.coordinates?.longitude ?: 0.0,
            temperature = data.main.temperature ?: 0.0,
            feelsLike = data.main.feelsLike ?: 0.0,
            minTemp = data.main.minTemp ?: 0.0,
            maxTemp = data.main.maxTemp ?: 0.0,
            humidity = data.main.humidity ?: 0,
            pressure = data.main.pressure ?: 0,
            windSpeed = data.wind?.speed ?: 0.0,
            description = data.weatherData?.firstOrNull()?.description ?: "",
            icon = data.weatherData?.firstOrNull()?.icon ?: "",
            sunriseTimestamp = data.systemData?.sunriseTime ?: 0L,
            sunsetTimestamp = data.systemData?.sunsetTime ?: 0L,
            timestamp = data.timestamp ?: (System.currentTimeMillis() / 1000),
        )
    }
}