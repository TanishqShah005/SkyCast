package com.example.skycast.ui

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.skycast.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeUiState()
    }

    private fun setupListeners() {
        binding.btnGetWeather.setOnClickListener {
            val city = binding.etCity.text
                ?.toString()
                ?.trim()
                .orEmpty()

            viewModel.getWeather(city)
        }
    }

    private fun observeUiState() {
        viewModel.uiState.observe(this) { state ->

            when (state) {
                WeatherUiState.Idle -> handleIdleState()
                WeatherUiState.Loading -> handleLoadingState()
                is WeatherUiState.Success -> handleSuccessState(state)
                is WeatherUiState.Error -> handleErrorState(state)
            }
        }
    }

    private fun handleIdleState() {
        binding.progressBar.visibility = View.GONE
        binding.btnGetWeather.isEnabled = true
    }

    private fun handleLoadingState() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnGetWeather.isEnabled = false
        binding.tvError.text = ""

        binding.tvCity.text = "Loading..."
        binding.tvTemperature.text = "--°C"
        binding.tvCondition.text = "Weather condition"
        binding.tvHumidity.text = "Humidity: --%"
    }

    private fun handleSuccessState(state: WeatherUiState.Success) {

        binding.progressBar.visibility = View.GONE
        binding.btnGetWeather.isEnabled = true
        binding.tvError.text = ""

        val weather = state.weather

        binding.tvCity.text = weather.name

        binding.tvTemperature.text =
            "${weather.main.temp}°C"

        binding.tvHumidity.text =
            "Humidity: ${weather.main.humidity}%"

        binding.tvCondition.text =
            weather.weather
                .firstOrNull()
                ?.description
                ?.replaceFirstChar { it.uppercase() }
                ?: "Unknown"
    }

    private fun handleErrorState(state: WeatherUiState.Error) {
        binding.progressBar.visibility = View.GONE
        binding.btnGetWeather.isEnabled = true
        binding.tvError.text = state.message
    }
}