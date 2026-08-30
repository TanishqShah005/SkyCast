package com.example.skycast.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.skycast.data.mapper.WeatherIconMapper
import com.example.skycast.data.mapper.WeatherThemeMapper
import com.example.skycast.data.model.WeatherResponse
import com.example.skycast.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val forecastAdapter = ForecastAdapter()

    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeUiState()
        setupForecastRecyclerView()
    }

    private fun setupListeners() {

        binding.etCity.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etCity.text?.isNotEmpty() == true) {
                binding.etCity.selectAll()
            }
        }

        binding.etCity.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {

                val city = binding.etCity.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()

                viewModel.getWeather(city)

                true
            } else {
                false
            }
        }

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

                is WeatherUiState.Success -> handleSuccessState(
                    weather = state.weather,
                    searchedCity = state.searchedCity,
                    forecast = state.forecast
                )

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

        binding.weatherCard.visibility = View.GONE
        binding.tvForecastTitle.visibility = View.GONE
        binding.rvForecast.visibility = View.GONE
    }

    private fun handleSuccessState(
        weather: WeatherResponse,
        searchedCity: String,
        forecast: List<com.example.skycast.data.model.ForecastDay>
    ) {

        binding.progressBar.visibility = View.GONE
        binding.btnGetWeather.isEnabled = true
        binding.tvError.text = ""

        binding.weatherCard.visibility = View.VISIBLE

        // Display the city entered by the user
        binding.tvCity.text = searchedCity

        // Temperature
        binding.tvTemperature.text =
            "${weather.main.temp.toInt()}°"

        // Weather condition
        val weatherCondition = weather.weather.firstOrNull()

        binding.tvCondition.text =
            weatherCondition
                ?.description
                ?.replaceFirstChar { it.uppercase() }
                ?: "Unknown"

        binding.tvHumidity.text =
            "${weather.main.humidity}%"

        binding.tvFeelsLike.text =
            "${weather.main.feels_like.toInt()}°"

        // Weather icon + dynamic background
        weatherCondition?.let {

            binding.ivWeatherIcon.setImageResource(
                WeatherIconMapper.getIconResource(it.icon)
            )

            val backgroundResource =
                WeatherThemeMapper.getBackground(it.icon)

            binding.weatherCard.setBackgroundResource(
                backgroundResource
            )
        }

        if (forecast.isNotEmpty()) {

            binding.tvForecastTitle.visibility = View.VISIBLE
            binding.rvForecast.visibility = View.VISIBLE

            forecastAdapter.submitList(forecast)

        } else {

            binding.tvForecastTitle.visibility = View.GONE
            binding.rvForecast.visibility = View.GONE
        }
    }

    private fun handleErrorState(state: WeatherUiState.Error) {
        binding.progressBar.visibility = View.GONE
        binding.btnGetWeather.isEnabled = true
        binding.weatherCard.visibility = View.GONE
        binding.tvError.text = state.message

        binding.tvForecastTitle.visibility = View.GONE
        binding.rvForecast.visibility = View.GONE
    }

    private fun setupForecastRecyclerView() {

        binding.rvForecast.apply {

            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )

            adapter = forecastAdapter

            setHasFixedSize(true)
        }
    }
}