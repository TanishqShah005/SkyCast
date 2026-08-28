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

            val city =
                binding.etCity.text?.toString()?.trim().orEmpty()

            viewModel.getWeather(city)
        }
    }

    private fun observeUiState() {

        viewModel.uiState.observe(this) { state ->

            when (state) {

                WeatherUiState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                }

                WeatherUiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnGetWeather.isEnabled = false
                    binding.tvError.text = ""
                }

                is WeatherUiState.Success -> {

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

                is WeatherUiState.Error -> {

                    binding.progressBar.visibility = View.GONE
                    binding.btnGetWeather.isEnabled = true
                    binding.tvError.text = state.message
                }
            }
        }
    }
}