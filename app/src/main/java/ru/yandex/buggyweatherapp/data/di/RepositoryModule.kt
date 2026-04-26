package ru.yandex.buggyweatherapp.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import ru.yandex.buggyweatherapp.data.repository.LocationRepositoryImpl
import ru.yandex.buggyweatherapp.data.repository.WeatherRepositoryImpl
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindLocationRepository(
        locationRepository: LocationRepositoryImpl,
    ): LocationRepository

    @Binds
    fun bindWeatherRepository(
        weatherRepository: WeatherRepositoryImpl,
    ): WeatherRepository
}