package com.example.skycast.data.model

data class WeatherResponse(
    val coord: Coordinates,
    val name: String,
    val main: MainWeather,
    val weather: List<Weather>
)

data class Coordinates(
    val lat: Double,
    val lon: Double
)

data class MainWeather(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)