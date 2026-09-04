package com.example.skycast.ui

import com.example.skycast.data.model.AirQualityResponse
import com.example.skycast.data.model.ForecastDay
import com.example.skycast.data.model.HourlyForecast
import com.example.skycast.data.model.WeatherAlert
import com.example.skycast.data.model.WeatherResponse

sealed interface WeatherUiState {

    data object Idle : WeatherUiState

    data object Loading : WeatherUiState

    data class Success(
        val weather: WeatherResponse,
        val searchedCity: String,
        val forecast: List<ForecastDay> = emptyList(),
        val hourlyForecast: List<HourlyForecast> = emptyList(),
        val airQuality: AirQualityResponse? = null,
        val weatherAlerts: List<WeatherAlert> = emptyList()
    ) : WeatherUiState

    data class Error(
        val message: String
    ) : WeatherUiState
}