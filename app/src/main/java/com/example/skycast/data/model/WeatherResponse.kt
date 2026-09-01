package com.example.skycast.data.model

data class WeatherResponse(
    val coord: Coordinates,
    val name: String,
    val main: MainWeather,
    val weather: List<Weather>,
    val wind: Wind,
    val visibility: Int,
    val clouds: Clouds,
    val sys: SystemWeather,
    val timezone: Long
)

data class Coordinates(
    val lat: Double,
    val lon: Double
)

data class MainWeather(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int,
    val pressure: Int
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

data class Wind(
    val speed: Double,
    val deg: Int
)

data class Clouds(
    val all: Int
)

data class SystemWeather(
    val sunrise: Long,
    val sunset: Long
)