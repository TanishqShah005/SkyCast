package com.example.skycast.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skycast.BuildConfig
import com.example.skycast.data.repository.WeatherRepository
import com.example.skycast.data.repository.WeatherResult
import kotlinx.coroutines.launch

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

            when (
                val result = repository.getCurrentWeather(
                    city = city.trim(),
                    apiKey = BuildConfig.OPENWEATHER_API_KEY
                )
            ) {

                is WeatherResult.Success -> {
                    _uiState.value =
                        WeatherUiState.Success(result.data)
                }

                is WeatherResult.Error -> {
                    _uiState.value =
                        WeatherUiState.Error(result.message)
                }
            }
        }
    }
}