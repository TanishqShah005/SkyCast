package com.example.skycast.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skycast.BuildConfig
import com.example.skycast.data.repository.WeatherRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _uiState =
        MutableLiveData<WeatherUiState>(WeatherUiState.Idle)

    val uiState: LiveData<WeatherUiState> = _uiState

    fun getWeather(city: String) {

        if (city.isBlank()) {
            _uiState.value =
                WeatherUiState.Error("Please enter a city name")
            return
        }

        viewModelScope.launch {

            _uiState.value = WeatherUiState.Loading

            try {
                val response = repository.getCurrentWeather(
                    city = city.trim(),
                    apiKey = BuildConfig.OPENWEATHER_API_KEY
                )

                _uiState.value =
                    WeatherUiState.Success(response)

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

                _uiState.value =
                    WeatherUiState.Error(message)

            } catch (e: IOException) {

                _uiState.value =
                    WeatherUiState.Error(
                        "Please check your internet connection"
                    )

            } catch (e: Exception) {

                _uiState.value =
                    WeatherUiState.Error(
                        "Something went wrong. Please try again."
                    )
            }
        }
    }
}