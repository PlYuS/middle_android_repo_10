package ru.yandex.buggyweatherapp.domain

import ru.yandex.buggyweatherapp.data.model.WeatherApiModel
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import javax.inject.Inject

class WeatherDataMapper @Inject constructor() {

    fun mapFromApiModel(data: WeatherApiModel): WeatherData {
        return WeatherData(
            id = data.id,
            cityName = data.cityName ?: "",
            country = data.systemData?.country ?: "",
            temperature = data.main.temperature ?: 0.0,
            feelsLike = data.main.feelsLike ?: 0.0,
            minTemp = data.main.minTemp ?: 0.0,
            maxTemp = data.main.maxTemp ?: 0.0,
            humidity = data.main.humidity ?: 0,
            pressure = data.main.pressure ?: 0,
            windSpeed = data.wind?.speed ?: 0.0,
            windDirection = data.wind?.direction ?: 0,
            description = data.weatherData?.firstOrNull()?.description ?: "",
            icon = data.weatherData?.firstOrNull()?.icon ?: "",
            cloudiness = data.clouds?.all ?: 0,
            sunriseTime = data.systemData?.sunriseTime ?: 0L,
            sunsetTime = data.systemData?.sunsetTime ?: 0L,
            timezone = data.timezone ?: 0,
            timestamp = data.timestamp ?: (System.currentTimeMillis() / 1000),
            rain = data.rain?.value ?: 0.0,
            snow = data.snow?.value ?: 0.0,
        )
    }
}