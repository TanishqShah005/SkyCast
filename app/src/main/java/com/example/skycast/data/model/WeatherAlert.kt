package com.example.skycast.data.model

data class WeatherAlert(
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val icon: String
)

enum class AlertSeverity {
    INFO,
    WARNING,
    SEVERE
}