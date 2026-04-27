package ru.yandex.buggyweatherapp.data.repository

import android.util.Log
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.data.model.WeatherApiModel
import ru.yandex.buggyweatherapp.domain.network.NetworkDataSource
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val networkDataSource: NetworkDataSource,
) : WeatherRepository {

    private var cachedWeatherData: WeatherData? = null

    override fun getLastCachedData(): WeatherData? = cachedWeatherData

    override suspend fun getWeatherData(location: Location): Result<WeatherData> {
        return withContext(Dispatchers.IO) {
            try {
                val networkResult = networkDataSource.getWeatherData(location)

                networkResult.fold(
                    onSuccess = { data ->
                        cachedWeatherData = data
                        Result.success(data)
                    },
                    onFailure = { exception ->
                        Result.failure(exception)
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching weather", e)

                Result.failure(e)
            }
        }
    }

    override suspend fun getWeatherForCity(cityName: String): Result<WeatherData> {
        return withContext(Dispatchers.IO) {
            try {
                val networkResult = networkDataSource.getWeatherForCity(cityName)

                networkResult.fold(
                    onSuccess = { data ->
                        cachedWeatherData = data
                        Result.success(data)
                    },
                    onFailure = { exception ->
                        Result.failure(exception)
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching weather", e)

                Result.failure(e)
            }
        }
    }

    companion object {
        private const val TAG = "WeatherRepository"
    }

}