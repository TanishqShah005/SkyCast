package com.example.skycast.data.repository

import com.example.skycast.BuildConfig
import com.example.skycast.data.api.RetrofitInstance
import com.example.skycast.data.api.RetrofitInstance.api
import com.example.skycast.data.model.AirQualityResponse
import com.example.skycast.data.model.ForecastResponse
import retrofit2.HttpException
import java.io.IOException

class WeatherRepository {

    private val weatherApi = api
    private val geocodingApi = RetrofitInstance.geocodingApi

    suspend fun getCurrentWeather(
        city: String,
    ): WeatherResult {

        return try {

            // Step 1: Convert city name to coordinates
            val locations = geocodingApi.getCoordinates(
                city = city,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            if (locations.isEmpty()) {
                return WeatherResult.Error("City not found")
            }

            val location = locations.first()

            // Step 2: Fetch weather using coordinates
            val response = weatherApi.getCurrentWeather(
                latitude = location.lat,
                longitude = location.lon,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            WeatherResult.Success(response)

        } catch (e: HttpException) {

            val message = when (e.code()) {
                401 -> "Invalid API key"
                404 -> "Location not found"
                429 -> "Too many requests. Please try again later."
                in 500..599 ->
                    "Weather service is temporarily unavailable"

                else ->
                    "Unable to fetch weather data"
            }

            WeatherResult.Error(message)

        } catch (e: IOException) {

            WeatherResult.Error(
                "Please check your internet connection"
            )

        } catch (e: Exception) {

            WeatherResult.Error(
                "Something went wrong. Please try again."
            )
        }
    }

    suspend fun getWeatherAlerts(
        city: String
    ): WeatherResult {

        return try {

            val locations = geocodingApi.getCoordinates(
                city = city,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            if (locations.isEmpty()) {
                return WeatherResult.Error("City not found")
            }

            val location = locations.first()

            val response = weatherApi.getCurrentWeather(
                latitude = location.lat,
                longitude = location.lon,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            val alerts =
                WeatherAlertDetector.detectAlerts(response)

            WeatherResult.WeatherAlertsSuccess(alerts)

        } catch (e: HttpException) {

            val message = when (e.code()) {

                401 -> "Invalid API key"

                404 -> "Location not found"

                429 -> "Too many requests. Please try again later."

                in 500..599 ->
                    "Weather service is temporarily unavailable"

                else ->
                    "Unable to fetch weather alerts"
            }

            WeatherResult.Error(message)

        } catch (e: IOException) {

            WeatherResult.Error(
                "Please check your internet connection"
            )

        } catch (e: Exception) {

            WeatherResult.Error(
                "Something went wrong. Please try again."
            )
        }
    }

    suspend fun getForecast(
        city: String
    ): WeatherResult {

        return try {

            val response = api.getForecast(
                city = city,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            WeatherResult.ForecastSuccess(response)

        } catch (e: HttpException) {

            val message = when (e.code()) {

                401 -> "Invalid API key"

                404 -> "City not found"

                429 -> "Too many requests. Please try again later."

                in 500..599 ->
                    "Weather service is temporarily unavailable"

                else ->
                    "Unable to fetch forecast data"
            }

            WeatherResult.Error(message)

        } catch (e: IOException) {

            WeatherResult.Error(
                "Please check your internet connection"
            )

        } catch (e: Exception) {

            WeatherResult.Error(
                "Something went wrong. Please try again."
            )
        }
    }

    suspend fun getAirQuality(
        latitude: Double,
        longitude: Double
    ): WeatherResult {

        return try {

            val response =
                weatherApi.getAirQuality(
                    latitude = latitude,
                    longitude = longitude,
                    apiKey = BuildConfig.OPENWEATHER_API_KEY
                )

            WeatherResult.AirQualitySuccess(response)

        } catch (e: HttpException) {

            val message = when (e.code()) {

                401 -> "Invalid API key"

                404 -> "Air quality data not found"

                429 -> "Too many requests. Please try again later."

                in 500..599 ->
                    "Weather service is temporarily unavailable"

                else ->
                    "Unable to fetch air quality data"
            }

            WeatherResult.Error(message)

        } catch (e: IOException) {

            WeatherResult.Error(
                "Please check your internet connection"
            )

        } catch (e: Exception) {

            WeatherResult.Error(
                "Something went wrong. Please try again."
            )
        }
    }
}