package ru.yandex.buggyweatherapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import ru.yandex.buggyweatherapp.ui.state.WeatherUiState
import ru.yandex.buggyweatherapp.utils.ImageLoader
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
) : ViewModel() {

    private val _weatherUiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherUiState = _weatherUiState.asStateFlow()

    private val _locationState = MutableStateFlow<Location?>(null)
    val locationState = _locationState.asStateFlow()

    private val _cityNameState = MutableStateFlow<String?>(null)
    val cityNameState = _cityNameState.asStateFlow()

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())


    private var refreshTimer: Timer? = null


    init {
        fetchCurrentLocationWeather()
        startAutoRefresh()
    }

    override fun onCleared() {
        super.onCleared()

        locationRepository.stopLocationUpdates()
    }

    fun fetchCurrentLocationWeather() {
        _weatherUiState.update { WeatherUiState.Loading }

        viewModelScope.launch {
            try {
                locationRepository.getCurrentLocation().fold(
                    onSuccess = { location ->
                        _locationState.update { location }

                        locationRepository.getCityNameFromLocation(location).fold(
                            onSuccess = { cityName ->
                                _cityNameState.update { cityName }
                            },
                            onFailure = { exception ->
                                Log.e(
                                    TAG,
                                    "fetchCurrentLocationWeather: Error getting city name",
                                    exception
                                )
                            },
                        )
                        getWeatherForLocation(location)
                    },
                    onFailure = { exception ->
                        Log.e(
                            TAG,
                            "fetchCurrentLocationWeather: Error getting current location",
                            exception
                        )
                        _weatherUiState.update { WeatherUiState.Error(exception.message ?: "") }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "fetchCurrentLocationWeather: Error getting current location weather", e)
                _weatherUiState.update { WeatherUiState.Error(e.message ?: "") }
            }
        }
    }

    private fun getWeatherForLocation(location: Location) {
        _weatherUiState.update { WeatherUiState.Loading }

        viewModelScope.launch {
            try {
                weatherRepository.getWeatherData(location).fold(
                    onSuccess = { data ->
                        _weatherUiState.update { WeatherUiState.Success(data) }
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "getWeatherForLocation: Error getting weather for location", exception)
                        _weatherUiState.update { WeatherUiState.Error(exception.message ?: "") }
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "getWeatherForLocation: Error getting weather for location", e)
                _weatherUiState.update { WeatherUiState.Error(e.message ?: "") }
            }
        }
    }

    fun searchWeatherForCity(cityName: String) {
        if (cityName.isBlank()) {
            _weatherUiState.update { WeatherUiState.Error("City name cannot be empty") }
            return
        }

        _weatherUiState.update { WeatherUiState.Loading }

        viewModelScope.launch {
            try {
                weatherRepository.getWeatherForCity(cityName).fold(
                    onSuccess = { data ->
                        _weatherUiState.update { WeatherUiState.Success(data) }
                        _cityNameState.update { data.cityName }
                        _locationState.update { Location(0.0, 0.0, data.cityName) }
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "searchWeatherForCity: Error getting weather for the city", exception)
                        _weatherUiState.update { WeatherUiState.Error(exception.message ?: "") }
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "searchWeatherForCity: Error getting weather for the city", e)
                _weatherUiState.update { WeatherUiState.Error(e.message ?: "") }
            }
        }
    }


    fun formatTemperature(temp: Double): String {
        return "${temp.toInt()}°C"
    }


    fun loadWeatherIcon(iconCode: String) {
        coroutineScope.launch {
            val iconUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"
            ImageLoader.loadImage(iconUrl)
        }
    }


    private fun startAutoRefresh() {
        refreshTimer = Timer()
        refreshTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                _locationState.value?.let { location ->
                    getWeatherForLocation(location)
                }
            }
        }, 60000, 60000)
    }


    fun toggleFavorite() {
        if (_weatherUiState.value !is WeatherUiState.Success) return
        val weatherData = (_weatherUiState.value as WeatherUiState.Success).data

        _weatherUiState.update { WeatherUiState.Success(weatherData.copy(isFavorite = !weatherData.isFavorite)) }
    }

    companion object {
        private const val TAG = "WeatherViewModel"
    }

}