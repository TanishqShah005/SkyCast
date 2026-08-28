package com.example.skycast.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Toast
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
        observeWeather()
    }

    private fun setupListeners() {

        binding.btnGetWeather.setOnClickListener {

            val city = binding.etCity.text?.toString()?.trim().orEmpty()

            viewModel.getWeather(city)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeWeather() {

        viewModel.weather.observe(this) { weather ->

            if (weather == null) {
                return@observe
            }

            binding.tvCity.text = weather.name

            binding.tvTemperature.text =
                "${weather.main.temp}°C"

            binding.tvHumidity.text =
                "Humidity: ${weather.main.humidity}%"

            binding.tvCondition.text =
                weather.weather.firstOrNull()?.description
                    ?.replaceFirstChar { it.uppercase() }
                    ?: "Unknown"
        }

        viewModel.isLoading.observe(this) { isLoading ->

            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE

            binding.btnGetWeather.isEnabled = !isLoading
        }

        viewModel.error.observe(this) { error ->

            binding.tvError.text = error ?: ""
        }
    }
}