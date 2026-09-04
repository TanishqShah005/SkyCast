package com.example.skycast.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skycast.data.mapper.ForecastMapper
import com.example.skycast.data.repository.WeatherRepository
import com.example.skycast.data.repository.WeatherResult
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _uiState =
        MutableLiveData<WeatherUiState>(WeatherUiState.Idle)

    val uiState: LiveData<WeatherUiState> =
        _uiState

    fun getWeather(city: String) {

        val searchedCity =
            city.trim()

        if (searchedCity.isBlank()) {

            _uiState.value =
                WeatherUiState.Error(
                    "Please enter a city name"
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                WeatherUiState.Loading

            when (
                val result =
                    repository.getCurrentWeather(
                        city = searchedCity
                    )
            ) {

                is WeatherResult.Success -> {

                    val currentWeather =
                        result.data

                    /*
                     * Show current weather immediately.
                     *
                     * Forecast, air quality and weather alerts
                     * are loaded separately so a failure in any
                     * one of them does not hide current weather.
                     */
                    _uiState.value =
                        WeatherUiState.Success(
                            weather = currentWeather,
                            searchedCity = searchedCity
                        )

                    /*
                     * Feature 7 + existing forecast
                     */
                    getForecast(
                        searchedCity
                    )

                    /*
                     * Feature 9
                     */
                    getAirQuality(
                        latitude =
                            currentWeather.coord.lat,

                        longitude =
                            currentWeather.coord.lon
                    )

                    /*
                     * Feature 10
                     */
                    getWeatherAlerts(
                        searchedCity
                    )
                }

                is WeatherResult.Error -> {

                    _uiState.value =
                        WeatherUiState.Error(
                            result.message
                        )
                }

                is WeatherResult.ForecastSuccess -> {
                    // Not expected from getCurrentWeather()
                }

                is WeatherResult.AirQualitySuccess -> {
                    // Not expected from getCurrentWeather()
                }

                is WeatherResult.WeatherAlertsSuccess -> {
                    // Not expected from getCurrentWeather()
                }
            }
        }
    }

    private fun getForecast(
        city: String
    ) {

        viewModelScope.launch {

            when (
                val result =
                    repository.getForecast(
                        city = city
                    )
            ) {

                is WeatherResult.ForecastSuccess -> {

                    val dailyForecast =
                        ForecastMapper
                            .mapToDailyForecast(
                                result.data
                            )

                    val hourlyForecast =
                        ForecastMapper
                            .mapToHourlyForecast(
                                result.data
                            )

                    val currentState =
                        _uiState.value

                    if (
                        currentState
                                is WeatherUiState.Success
                    ) {

                        _uiState.value =
                            currentState.copy(
                                forecast =
                                    dailyForecast,

                                hourlyForecast =
                                    hourlyForecast
                            )
                    }
                }

                is WeatherResult.Error -> {
                    /*
                     * Keep current weather visible
                     * if forecast loading fails.
                     */
                }

                is WeatherResult.Success -> {
                    // Not expected from getForecast()
                }

                is WeatherResult.AirQualitySuccess -> {
                    // Not expected from getForecast()
                }

                is WeatherResult.WeatherAlertsSuccess -> {
                    // Not expected from getForecast()
                }
            }
        }
    }

    private fun getAirQuality(
        latitude: Double,
        longitude: Double
    ) {

        viewModelScope.launch {

            when (
                val result =
                    repository.getAirQuality(
                        latitude = latitude,
                        longitude = longitude
                    )
            ) {

                is WeatherResult.AirQualitySuccess -> {

                    val currentState =
                        _uiState.value

                    if (
                        currentState
                                is WeatherUiState.Success
                    ) {

                        _uiState.value =
                            currentState.copy(
                                airQuality =
                                    result.data
                            )
                    }
                }

                is WeatherResult.Error -> {
                    /*
                     * Keep all existing weather,
                     * forecast and hourly information
                     * visible if AQI fails.
                     */
                }

                is WeatherResult.Success -> {
                    // Not expected from getAirQuality()
                }

                is WeatherResult.ForecastSuccess -> {
                    // Not expected from getAirQuality()
                }

                is WeatherResult.WeatherAlertsSuccess -> {
                    // Not expected from getAirQuality()
                }
            }
        }
    }

    private fun getWeatherAlerts(
        city: String
    ) {

        viewModelScope.launch {

            when (
                val result =
                    repository.getWeatherAlerts(
                        city = city
                    )
            ) {

                is WeatherResult.WeatherAlertsSuccess -> {

                    val currentState =
                        _uiState.value

                    if (
                        currentState
                                is WeatherUiState.Success
                    ) {

                        _uiState.value =
                            currentState.copy(
                                weatherAlerts =
                                    result.data
                            )
                    }
                }

                is WeatherResult.Error -> {
                    /*
                     * Keep all existing weather information
                     * visible if alert detection fails.
                     */
                }

                is WeatherResult.Success -> {
                    // Not expected from getWeatherAlerts()
                }

                is WeatherResult.ForecastSuccess -> {
                    // Not expected from getWeatherAlerts()
                }

                is WeatherResult.AirQualitySuccess -> {
                    // Not expected from getWeatherAlerts()
                }
            }
        }
    }
}