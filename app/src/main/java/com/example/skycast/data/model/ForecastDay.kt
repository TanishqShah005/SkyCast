package com.example.skycast.data.model

data class ForecastDay(
    val date: String,
    val dayName: String,
    val temperatureHigh: Double,
    val temperatureLow: Double,
    val condition: String,
    val icon: String,
    val rainProbability: Int
)