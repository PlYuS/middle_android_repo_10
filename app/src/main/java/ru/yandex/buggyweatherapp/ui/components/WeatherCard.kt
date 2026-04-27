package ru.yandex.buggyweatherapp.ui.components

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import ru.yandex.buggyweatherapp.ui.preview.WeatherDataDummy
import ru.yandex.buggyweatherapp.ui.theme.BuggyWeatherAppTheme
import ru.yandex.buggyweatherapp.ui.theme.Size

@Composable
fun WeatherCard(
    modifier: Modifier = Modifier,
    weatherData: WeatherData,
    cityName: String?,
) {
    val feelsLikeValue = stringResource(R.string.feels_like_value, weatherData.feelsLike.toInt())
    val minMaxTempValue = stringResource(
        R.string.min_max_temp_value,
        weatherData.minTemp.toInt(),
        weatherData.maxTemp.toInt()
    )
    val humidityValue = stringResource(R.string.humidity_value, weatherData.humidity)
    val pressureValue = stringResource(R.string.pressure_value, weatherData.pressure)
    val windValue = stringResource(R.string.wind_value, weatherData.windSpeed)
    val sunriseValue = stringResource(R.string.sunrise_value, weatherData.sunriseTime)
    val sunsetValue = stringResource(R.string.sunset_value, weatherData.sunsetTime)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(Size.SpaceNormal),
        elevation = CardDefaults.cardElevation(defaultElevation = Size.CardElevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Size.SpaceNormal),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = cityName ?: weatherData.cityName,
                style = MaterialTheme.typography.headlineMedium,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Size.SpaceSmall),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = weatherData.weatherTime,
                    style = MaterialTheme.typography.labelLarge,
                )
                AsyncImageWithPlaceholder(
                    modifier = Modifier.size(Size.WeatherIcon),
                    model = weatherData.iconUrl,
                    contentDescription = weatherData.description,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                )

                Text(
                    modifier = Modifier.padding(start = Size.SpaceTiny),
                    text = stringResource(R.string.temperature, weatherData.temperature.toInt()),
                    style = MaterialTheme.typography.headlineLarge,
                )
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(
                    R.string.description,
                    weatherData.description.replaceFirstChar { it.uppercase() }
                ),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(Size.SpaceNormal))

            Column(
                verticalArrangement = Arrangement.spacedBy(Size.SpaceSmall)
            ) {
                val items = listOf(
                    R.string.feels_like_label to feelsLikeValue,
                    R.string.min_max_temp_label to minMaxTempValue,
                    R.string.humidity_label to humidityValue,
                    R.string.pressure_label to pressureValue,
                    R.string.wind_label to windValue,
                    R.string.sunrise_label to sunriseValue,
                    R.string.sunset_label to sunsetValue,
                )

                items.forEach { (label, value) ->
                    WeatherDataRow(label, value)
                }
            }
        }
    }
}

@Composable
private fun WeatherDataRow(
    @StringRes labelId: Int,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(labelId),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    backgroundColor = 0xFF000000
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun WeatherCardPreview(
    @PreviewParameter(WeatherDataDummy::class)
    weatherData: WeatherData
) {
    BuggyWeatherAppTheme {
        WeatherCard(
            modifier = Modifier
                .padding(Size.SpaceNormal),
            weatherData = weatherData,
            cityName = "Санкт-Петербург",
        )
    }
}