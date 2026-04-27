package ru.yandex.buggyweatherapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherApiModel(
    val id: Long,
    val main: MainDataApiModel,
    @SerialName("dt")
    val timestamp: Long? = null,
    @SerialName("sys")
    val systemData: SystemDataApiModel? = null,
    @SerialName("coord")
    val coordinates: CoordinatesApiModel? = null,
    @SerialName("name")
    val cityName: String? = null,
    @SerialName("weather")
    val weatherData: List<WeatherItemApiModel>? = null,
    val wind: WindApiModel? = null,
    val rain: RainApiModel? = null,
    val snow: SnowApiModel? = null,
    val clouds: CloudsApiModel? = null,
    val visibility: Int? = null,
    val base: String? = null,
    val cod: Int? = null,
    val timezone: Int? = null,
)

@Serializable
data class CloudsApiModel(
    val all: Int? = null,
)

@Serializable
data class CoordinatesApiModel(
    @SerialName("lat")
    val latitude: Double? = null,
    @SerialName("lon")
    val longitude: Double? = null,
)

@Serializable
data class MainDataApiModel(
    @SerialName("feels_like")
    val feelsLike: Double? = null,
    @SerialName("grnd_level")
    val groundLevel: Int? = null,
    val humidity: Int? = null,
    val pressure: Int? = null,
    @SerialName("sea_level")
    val seaLevel: Int? = null,
    @SerialName("temp")
    val temperature: Double? = null,
    @SerialName("temp_max")
    val maxTemp: Double? = null,
    @SerialName("temp_min")
    val minTemp: Double? = null,
)

@Serializable
data class RainApiModel(
    @SerialName("1h")
    val value: Double? = null,
)

@Serializable
data class SnowApiModel(
    @SerialName("1h")
    val value: Double? = null,
)

@Serializable
data class SystemDataApiModel(
    val country: String? = null,
    @SerialName("sunrise")
    val sunriseTime: Long? = null,
    @SerialName("sunset")
    val sunsetTime: Long? = null,
    val type: Int? = null,
)

@Serializable
data class WeatherItemApiModel(
    val id: Long,
    val description: String? = null,
    val icon: String? = null,
    val main: String? = null,
) {}

@Serializable
data class WindApiModel(
    @SerialName("deg")
    val direction: Int? = null,
    val speed: Double? = null,
    val gust: Double? = null,
)