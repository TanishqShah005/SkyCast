package com.example.skycast.data.repository

import com.example.skycast.data.model.AlertSeverity
import com.example.skycast.data.model.WeatherAlert
import com.example.skycast.data.model.WeatherResponse

object WeatherAlertDetector {

    fun detectAlerts(
        weather: WeatherResponse
    ): List<WeatherAlert> {

        val alerts = mutableListOf<WeatherAlert>()

        val weatherCondition =
            weather.weather.firstOrNull()?.main?.lowercase()
                ?: ""

        val weatherDescription =
            weather.weather.firstOrNull()?.description
                ?: ""

        val temperature =
            weather.main.temp

        val windSpeed =
            weather.wind.speed

        // 1. Thunderstorm alert
        if (weatherCondition == "thunderstorm") {

            alerts.add(
                WeatherAlert(
                    title = "Thunderstorm",
                    description =
                        "Thunderstorms are currently affecting this area. Stay indoors if possible.",
                    severity = AlertSeverity.SEVERE,
                    icon = "⛈️"
                )
            )
        }

        // 2. Heavy rain alert
        if (
            weatherCondition == "rain" &&
            (
                    weatherDescription.contains("heavy") ||
                            weatherDescription.contains("extreme")
                    )
        ) {

            alerts.add(
                WeatherAlert(
                    title = "Heavy Rain",
                    description =
                        "Heavy rainfall is currently affecting this area. Be careful when travelling.",
                    severity = AlertSeverity.WARNING,
                    icon = "🌧️"
                )
            )
        }

        // 3. Extreme heat alert
        if (temperature >= 40.0) {

            alerts.add(
                WeatherAlert(
                    title = "Extreme Heat",
                    description =
                        "The temperature is extremely high. Stay hydrated and avoid prolonged exposure to the sun.",
                    severity = AlertSeverity.WARNING,
                    icon = "🌡️"
                )
            )
        }

        // 4. Extreme cold alert
        if (temperature <= 0.0) {

            alerts.add(
                WeatherAlert(
                    title = "Extreme Cold",
                    description =
                        "The temperature is at or below freezing. Take precautions against the cold.",
                    severity = AlertSeverity.WARNING,
                    icon = "🥶"
                )
            )
        }

        // 5. Strong wind alert
        if (windSpeed >= 15.0) {

            alerts.add(
                WeatherAlert(
                    title = "Strong Winds",
                    description =
                        "Strong winds are currently affecting this area. Use caution outdoors.",
                    severity = AlertSeverity.WARNING,
                    icon = "💨"
                )
            )
        }

        return alerts
    }
}