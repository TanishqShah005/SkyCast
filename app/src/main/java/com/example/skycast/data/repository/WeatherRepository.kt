package com.example.skycast.data.repository

import com.example.skycast.data.api.RetrofitInstance
import com.example.skycast.data.model.WeatherResponse

class WeatherRepository {

    private val api = RetrofitInstance.api

    suspend fun getCurrentWeather(
        city: String,
        apiKey: String
    ): WeatherResponse {
        return api.getCurrentWeather(
            city = city,
            apiKey = apiKey
        )
    }
}