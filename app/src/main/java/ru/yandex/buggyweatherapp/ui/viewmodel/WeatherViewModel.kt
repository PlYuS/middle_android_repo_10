package ru.yandex.buggyweatherapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import ru.yandex.buggyweatherapp.ui.state.WeatherUiState
import ru.yandex.buggyweatherapp.ui.utils.UiMessage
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

    private var autoRefreshJob: Job? = null
    private var weatherRequestJob: Job? = null

    init {
        getCurrentLocationWeather()
        startAutoRefresh()
    }

    override fun onCleared() {
        super.onCleared()

        autoRefreshJob?.cancel()
        weatherRequestJob?.cancel()
        locationRepository.stopLocationUpdates()
    }

    fun getCurrentLocationWeather() {
        val cachedData = weatherRepository.getLastCachedData()
        _weatherUiState.update {
            cachedData?.let { WeatherUiState.Success(it) } ?: WeatherUiState.Loading
        }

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

                        _weatherUiState.update {
                            WeatherUiState.Error(
                                message = UiMessage.StringResource(R.string.location_error),
                                data = cachedData,
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "fetchCurrentLocationWeather: Error getting current location weather", e)

                _weatherUiState.update {
                    WeatherUiState.Error(
                        message = UiMessage.StringResource(R.string.weather_location_error),
                        data = cachedData,
                    )
                }
            }
        }
    }

    fun getWeatherForCity(cityName: String) {
        val cachedData = weatherRepository.getLastCachedData()
        if (cityName.isBlank()) {
            _weatherUiState.update {
                WeatherUiState.Error(
                    message = UiMessage.StringResource(R.string.empty_search_error),
                    data = cachedData,
                )
            }
            return
        }

        weatherRequestJob?.cancel()
        weatherRequestJob = viewModelScope.launch {
            _weatherUiState.update {
                cachedData?.let { WeatherUiState.Success(it) } ?: WeatherUiState.Loading
            }

            try {
                weatherRepository.getWeatherForCity(cityName).fold(
                    onSuccess = { data ->
                        _weatherUiState.update { WeatherUiState.Success(data) }
                        _cityNameState.update { data.cityName }
                        _locationState.update {
                            Location(
                                data.latitude,
                                data.longitude,
                                data.cityName
                            )
                        }
                    },
                    onFailure = { exception ->
                        Log.e(
                            TAG,
                            "searchWeatherForCity: Error getting weather for the city",
                            exception
                        )

                        _weatherUiState.update {
                            WeatherUiState.Error(
                                message = UiMessage.StringResource(
                                    resId = R.string.weather_error,
                                    args = arrayOf(cityName),
                                ),
                                data = cachedData,
                            )
                        }
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "searchWeatherForCity: Error getting weather for the city", e)

                _weatherUiState.update {
                    WeatherUiState.Error(
                        message = UiMessage.StringResource(
                            resId = R.string.weather_error,
                            args = arrayOf(cityName),
                        ),
                        data = cachedData,
                    )
                }
            }
        }
    }

    fun refreshWeatherData() {
        _locationState.value?.let { location ->
            getWeatherForLocation(location)
        }
    }

    fun clearErrorMessage() {
        if (_weatherUiState.value is WeatherUiState.Error) {
            _weatherUiState.update {
                (_weatherUiState.value as WeatherUiState.Error).copy(message = null)
            }
        }
    }

    private fun getWeatherForLocation(location: Location) {
        weatherRequestJob?.cancel()
        weatherRequestJob = viewModelScope.launch {
            val cachedData = weatherRepository.getLastCachedData()
            _weatherUiState.update {
                cachedData?.let { WeatherUiState.Success(it) } ?: WeatherUiState.Loading
            }

            try {
                weatherRepository.getWeatherData(location).fold(
                    onSuccess = { data ->
                        if (_cityNameState.value.isNullOrEmpty()) {
                            _cityNameState.update { data.cityName }
                        }
                        _weatherUiState.update { WeatherUiState.Success(data) }
                    },
                    onFailure = { exception ->
                        Log.e(
                            TAG,
                            "getWeatherForLocation: Error getting weather for location",
                            exception
                        )

                        _weatherUiState.update {
                            WeatherUiState.Error(
                                message = UiMessage.StringResource(
                                    resId = R.string.weather_error,
                                    args = arrayOf(_cityNameState.value ?: ""),
                                ),
                                data = cachedData,
                            )
                        }
                    },
                )
            } catch (e: Exception) {
                Log.e(TAG, "getWeatherForLocation: Error getting weather for location", e)

                _weatherUiState.update {
                    WeatherUiState.Error(
                        message = UiMessage.StringResource(
                            resId = R.string.weather_error,
                            args = arrayOf(_cityNameState.value ?: ""),
                        ),
                        data = cachedData,
                    )
                }
            }
        }
    }

    private fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(REFRESH_INTERVAL)
                refreshWeatherData()
            }
        }
    }

    companion object {
        private const val TAG = "WeatherViewModel"
        private const val REFRESH_INTERVAL = 60_000L
    }

}