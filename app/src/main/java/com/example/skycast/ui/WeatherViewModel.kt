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

        val searchedCity = city.trim()

        if (searchedCity.isBlank()) {
            _uiState.value =
                WeatherUiState.Error("Please enter a city name")
            return
        }

        viewModelScope.launch {

            _uiState.value = WeatherUiState.Loading

            when (
                val result = repository.getCurrentWeather(
                    city = searchedCity
                )
            ) {

                is WeatherResult.Success -> {
                    _uiState.value =
                        WeatherUiState.Success(
                            weather = result.data,
                            searchedCity = searchedCity
                        )
                }

                is WeatherResult.Error -> {
                    _uiState.value =
                        WeatherUiState.Error(result.message)
                }
            }
        }
    }
}