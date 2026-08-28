package com.example.skycast.data.repository

import com.example.skycast.BuildConfig
import com.example.skycast.data.api.RetrofitInstance
import retrofit2.HttpException
import java.io.IOException

class WeatherRepository {

    private val api = RetrofitInstance.api

    suspend fun getCurrentWeather(
        city: String,
    ): WeatherResult {

        return try {

            val response = api.getCurrentWeather(
                city = city,
                apiKey = BuildConfig.OPENWEATHER_API_KEY
            )

            WeatherResult.Success(response)

        } catch (e: HttpException) {

            val message = when (e.code()) {
                401 -> "Invalid API key"
                404 -> "City not found"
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
}