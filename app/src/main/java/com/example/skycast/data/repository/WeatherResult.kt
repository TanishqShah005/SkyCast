package com.example.skycast.data.repository

import com.example.skycast.data.model.AirQualityResponse
import com.example.skycast.data.model.ForecastResponse
import com.example.skycast.data.model.WeatherAlert
import com.example.skycast.data.model.WeatherResponse

sealed interface WeatherResult {

    data class Success(
        val data: WeatherResponse
    ) : WeatherResult

    data class ForecastSuccess(
        val data: ForecastResponse
    ) : WeatherResult

    data class AirQualitySuccess(
        val data: AirQualityResponse
    ) : WeatherResult

    data class WeatherAlertsSuccess(
        val data: List<WeatherAlert>
    ) : WeatherResult

    data class Error(
        val message: String
    ) : WeatherResult
}