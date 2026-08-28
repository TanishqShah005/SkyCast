package com.example.skycast.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skycast.BuildConfig
import com.example.skycast.data.model.WeatherResponse
import com.example.skycast.data.repository.WeatherRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _weather = MutableLiveData<WeatherResponse?>()
    val weather: LiveData<WeatherResponse?> = _weather

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun getWeather(city: String) {

        if (city.isBlank()) {
            _isLoading.value = false
            _error.value = "Please enter a city name"
            return
        }

        _weather.value = null
        _error.value = null

        viewModelScope.launch {

            _isLoading.value = true

            try {
                val response = repository.getCurrentWeather(
                    city = city.trim(),
                    apiKey = BuildConfig.OPENWEATHER_API_KEY
                )

                _weather.value = response

            } catch (e: HttpException) {

                _error.value = when (e.code()) {
                    401 -> "Invalid API key"
                    404 -> "City not found"
                    429 -> "Too many requests. Please try again later."
                    in 500..599 -> "Weather service is temporarily unavailable"
                    else -> "Unable to fetch weather data"
                }

            } catch (e: IOException) {

                _error.value = "Please check your internet connection"

            } catch (e: Exception) {

                _error.value = "Something went wrong. Please try again."

            } finally {
                _isLoading.value = false
            }
        }
    }
}