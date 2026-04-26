package ru.yandex.buggyweatherapp.data.network

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import ru.yandex.buggyweatherapp.data.api.WeatherApiService
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.domain.WeatherDataMapper
import ru.yandex.buggyweatherapp.domain.network.NetworkDataSource
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkDataSourceImpl @Inject constructor(
    networkJson: Json,
    callFactory: Call.Factory,
) : NetworkDataSource {

    private val weatherDataMapper = WeatherDataMapper()

    private val networkApi = Retrofit.Builder()
        .baseUrl(WeatherApiService.Companion.BASE_URL)
        .callFactory(callFactory)
        .addConverterFactory(
            networkJson.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(WeatherApiService::class.java)

    override suspend fun getWeatherData(location: Location): Result<WeatherData> {
        val response = networkApi.getCurrentWeather(
            latitude = location.latitude,
            longitude = location.longitude,
        )
        val responseData = response.body()
        if (!response.isSuccessful || responseData == null) {
            return Result.failure(Exception("Error fetching weather data: ${response.code()}"))
        }

        return Result.success(weatherDataMapper.mapFromApiModel(responseData))
    }

    override suspend fun getWeatherForCity(cityName: String): Result<WeatherData> {
        val response = networkApi.getWeatherForCity(cityName)
        val responseData = response.body()
        if (!response.isSuccessful || responseData == null) {
            return Result.failure(Exception("Error fetching weather data: ${response.code()}"))
        }

        return Result.success(weatherDataMapper.mapFromApiModel(responseData))
    }
}