package com.example.skycast.data.repository

import com.example.skycast.data.model.WeatherResponse

sealed interface WeatherResult {

    data class Success(
        val data: WeatherResponse
    ) : WeatherResult

    data class Error(
        val message: String
    ) : WeatherResult
}