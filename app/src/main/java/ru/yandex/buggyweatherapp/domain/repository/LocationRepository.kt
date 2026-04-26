package ru.yandex.buggyweatherapp.domain.repository

import ru.yandex.buggyweatherapp.data.model.Location

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<Location>
    suspend fun getCityNameFromLocation(location: Location): Result<String?>

    fun stopLocationUpdates()
}