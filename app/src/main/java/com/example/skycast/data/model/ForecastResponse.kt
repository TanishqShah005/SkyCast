package com.example.skycast.data.model

data class ForecastResponse(
    val city: ForecastCity,
    val list: List<ForecastItem>
)

data class ForecastCity(
    val name: String,
    val country: String,
    val timezone: Long
)

data class ForecastItem(
    val dt: Long,
    val main: ForecastMain,
    val weather: List<Weather>,
    val pop: Double
)

data class ForecastMain(
    val temp: Double,
    val temp_min: Double,
    val temp_max: Double,
    val feels_like: Double,
    val humidity: Int
)