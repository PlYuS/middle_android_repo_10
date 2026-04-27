package ru.yandex.buggyweatherapp.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.yandex.buggyweatherapp.ui.components.CitySearchView
import ru.yandex.buggyweatherapp.ui.components.MessageView
import ru.yandex.buggyweatherapp.ui.components.WeatherCard
import ru.yandex.buggyweatherapp.ui.model.WeatherData
import ru.yandex.buggyweatherapp.ui.preview.WeatherDataDummy
import ru.yandex.buggyweatherapp.ui.state.WeatherUiState
import ru.yandex.buggyweatherapp.ui.theme.BuggyWeatherAppTheme
import ru.yandex.buggyweatherapp.ui.theme.Size
import ru.yandex.buggyweatherapp.ui.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreenRoot(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = hiltViewModel(),
) {
    val weatherUiState by viewModel.weatherUiState.collectAsStateWithLifecycle()
    val cityName by viewModel.cityNameState.collectAsStateWithLifecycle()

    WeatherScreen(
        modifier = modifier,
        weatherUiState = weatherUiState,
        cityName = cityName,
        onCurrentLocationClick = viewModel::getCurrentLocationWeather,
        onSearchClick = viewModel::getWeatherForCity,
        onRefresh = viewModel::refreshWeatherData,
    )

    if (weatherUiState is WeatherUiState.Error) {
        MessageView(
            message = (weatherUiState as WeatherUiState.Error).message
        ) {
            viewModel.clearErrorMessage()
        }
    }

}

@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    weatherUiState: WeatherUiState,
    cityName: String?,
    onCurrentLocationClick: () -> Unit,
    onSearchClick: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    val pullRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        modifier = modifier,
        state = pullRefreshState,
        isRefreshing = weatherUiState is WeatherUiState.Loading,
        onRefresh = {
            onRefresh()
        },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Size.SpaceNormal)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Size.SpaceNormal),
        ) {
            CitySearchView(
                modifier = Modifier.fillMaxWidth(),
                onSearchClick = onSearchClick,
                onCurrentLocationClick = onCurrentLocationClick,
            )

            when (weatherUiState) {
                is WeatherUiState.Success -> {
                    WeatherCard(
                        weatherData = weatherUiState.data,
                        cityName = cityName ?: "",
                    )
                }

                is WeatherUiState.Error -> {
                    weatherUiState.data?.let { data ->
                        WeatherCard(
                            weatherData = data,
                            cityName = cityName ?: "",
                        )
                    }
                }

                else -> Unit
            }
        }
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
private fun WeatherScreenPreview(
    @PreviewParameter(WeatherDataDummy::class)
    weatherData: WeatherData
) {
    BuggyWeatherAppTheme {
        WeatherScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(Size.SpaceNormal),
            weatherUiState = WeatherUiState.Success(data = weatherData),
            cityName = "Москва",
            onCurrentLocationClick = {},
            onSearchClick = {},
            onRefresh = {},
        )
    }
}