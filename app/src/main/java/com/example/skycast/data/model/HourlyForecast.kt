package com.example.skycast.data.model

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val icon: String,
    val rainProbability: Int
)