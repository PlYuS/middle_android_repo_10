package ru.yandex.buggyweatherapp.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import ru.yandex.buggyweatherapp.BuildConfig
import ru.yandex.buggyweatherapp.data.network.NetworkDataSourceImpl
import ru.yandex.buggyweatherapp.domain.network.NetworkDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideNetworkJson(): Json = Json {
        ignoreUnknownKeys = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): Call.Factory = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor()
                .apply {
                    if (BuildConfig.DEBUG) {
                        setLevel(HttpLoggingInterceptor.Level.BODY)
                    }
                }
        )
        .build()

    @Provides
    @Singleton
    fun provideNetworkDataSource(
        networkJson: Json,
        callFactory: Call.Factory,
    ): NetworkDataSource = NetworkDataSourceImpl(
        networkJson,
        callFactory,
    )

}