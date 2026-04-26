package ru.yandex.buggyweatherapp.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import ru.yandex.buggyweatherapp.BuildConfig
import ru.yandex.buggyweatherapp.data.model.WeatherApiModel

interface WeatherApiService {

    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<WeatherApiModel>
    
    @GET("weather")
    suspend fun getWeatherForCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<WeatherApiModel>

    companion object {
        const val API_KEY = BuildConfig.WEATHER_API_KEY
        const val BASE_URL = BuildConfig.BASE_URL
    }
}