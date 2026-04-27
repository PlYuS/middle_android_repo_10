package ru.yandex.buggyweatherapp.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.yandex.buggyweatherapp.data.model.CloudsApiModel
import ru.yandex.buggyweatherapp.data.model.CoordinatesApiModel
import ru.yandex.buggyweatherapp.data.model.MainDataApiModel
import ru.yandex.buggyweatherapp.data.model.SnowApiModel
import ru.yandex.buggyweatherapp.data.model.SystemDataApiModel
import ru.yandex.buggyweatherapp.data.model.WeatherApiModel
import ru.yandex.buggyweatherapp.data.model.WeatherItemApiModel
import ru.yandex.buggyweatherapp.data.model.WindApiModel
import ru.yandex.buggyweatherapp.domain.WeatherDataMapper
import ru.yandex.buggyweatherapp.ui.model.WeatherData

class WeatherDataDummy: PreviewParameterProvider<WeatherData> {
    override val values: Sequence<WeatherData>
        get() = sequenceOf(data)

    companion object {
        val apiModel = WeatherApiModel(
            base = "stations",
            clouds = CloudsApiModel(
                all = 100,
            ),
            cod = 200,
            coordinates = CoordinatesApiModel(
                latitude = 60.0687,
                longitude = 30.4695,
            ),
            timestamp = 1777230121,
            id = 517577,
            main = MainDataApiModel(
                feelsLike = -4.47,
                groundLevel = 994,
                humidity = 95,
                pressure = 998,
                seaLevel = 998,
                temperature = 1.05,
                maxTemp = 1.05,
                minTemp = 1.05,
            ),
            cityName = "Novoye Devyatkino",
            snow = SnowApiModel(
                value = 0.9,
            ),
            systemData = SystemDataApiModel(
                country = "RU",
                sunriseTime = 1777169399,
                sunsetTime = 1777225298,
                type = 2,
            ),
            timezone = 10800,
            visibility = 34,
            weatherData = listOf(
                WeatherItemApiModel(
                    description = "snow",
                    icon = "13n",
                    id = 601,
                    main = "Snow",
                ),
            ),
            wind = WindApiModel(
                direction = 346,
                gust = 14.61,
                speed = 6.77,
            ),
        )

        val data = WeatherDataMapper().mapFromApiModel(apiModel)
    }
}