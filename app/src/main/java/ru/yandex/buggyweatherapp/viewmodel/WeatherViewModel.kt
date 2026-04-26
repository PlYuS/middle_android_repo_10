package ru.yandex.buggyweatherapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import ru.yandex.buggyweatherapp.utils.ImageLoader
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
) : ViewModel() {

    val weatherData = MutableLiveData<WeatherData>()
    val currentLocation = MutableLiveData<Location>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String>()
    val cityName = MutableLiveData<String>()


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
        isLoading.value = true
        error.value = null

        viewModelScope.launch {
            try {
                locationRepository.getCurrentLocation().fold(
                    onSuccess = { location ->
                        currentLocation.value = location

                        locationRepository.getCityNameFromLocation(location).fold(
                            onSuccess = { cityName ->
                                this@WeatherViewModel.cityName.value = cityName
                            },
                            onFailure = {

                            },
                        )
                        getWeatherForLocation(location)
                    },
                    onFailure = {
                        isLoading.value = false
                        error.value = "Unable to get current location"
                    }
                )
            } catch (e: Exception) {

            }
        }

    }

    fun getWeatherForLocation(location: Location) {
        isLoading.value = true
        error.value = null

        viewModelScope.launch {
            try {
                weatherRepository.getWeatherData(location).fold(
                    onSuccess = { data ->
                        weatherData.value = data
                    },
                    onFailure = { exception ->
                        error.value = exception.localizedMessage
                    },
                )

            } catch (e: Exception) {
                error.value = e.localizedMessage
            }

            isLoading.value = false
        }

    }

    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            error.value = "City name cannot be empty"
            return
        }

        isLoading.value = true
        error.value = null

        viewModelScope.launch {
            try {
                weatherRepository.getWeatherForCity(city).fold(
                    onSuccess = { data ->
                        weatherData.value = data
                        cityName.value = data.cityName
                        currentLocation.value = Location(0.0, 0.0, data.cityName)
                    },
                    onFailure = { exception ->
                        error.value = exception.localizedMessage
                    },
                )

            } catch (e: Exception) {
                error.value = e.localizedMessage
            }

            isLoading.value = false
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
                currentLocation.value?.let { location ->
                    getWeatherForLocation(location)
                }
            }
        }, 60000, 60000)
    }


    fun toggleFavorite() {
        weatherData.value?.let {
            it.isFavorite = !it.isFavorite

            weatherData.value = it
        }
    }

}