package com.example.skycast.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.skycast.R
import kotlinx.coroutines.launch
import com.example.skycast.data.local.FavoritesManager
import com.example.skycast.data.mapper.WeatherIconMapper
import com.example.skycast.data.mapper.WeatherThemeMapper
import com.example.skycast.data.model.WeatherResponse
import com.example.skycast.databinding.ActivityMainBinding
import com.example.skycast.data.location.LocationProvider

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val forecastAdapter = ForecastAdapter()

    private lateinit var favoriteAdapter: FavoriteAdapter
    private lateinit var favoritesManager: FavoritesManager

    private val viewModel: WeatherViewModel by viewModels()

    private lateinit var locationProvider: LocationProvider

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocationGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseLocationGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineLocationGranted || coarseLocationGranted) {

                getUserLocation()

            } else {

                binding.tvError.text =
                    "Location permission was denied. You can search for a city manually."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationProvider = LocationProvider(this)

        favoritesManager = FavoritesManager(this)

        setupListeners()
        observeUiState()
        setupForecastRecyclerView()
        setupFavoritesRecyclerView()
        loadFavorites()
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

        binding.cityInputLayout.setEndIconOnClickListener {
            requestLocationPermission()
        }

        // Favorite current city
        binding.btnFavorite.setOnClickListener {

            val city = binding.tvCity.text
                ?.toString()
                ?.trim()
                .orEmpty()

            if (city.isBlank()) {
                return@setOnClickListener
            }

            if (favoritesManager.isFavorite(city)) {

                favoritesManager.removeFavorite(city)

            } else {

                favoritesManager.addFavorite(city)
            }

            loadFavorites()
            updateFavoriteButton(city)
        }
    }

    private fun observeUiState() {

        viewModel.uiState.observe(this) { state ->

            when (state) {

                WeatherUiState.Idle ->
                    handleIdleState()

                WeatherUiState.Loading ->
                    handleLoadingState()

                is WeatherUiState.Success ->
                    handleSuccessState(
                        weather = state.weather,
                        searchedCity = state.searchedCity,
                        forecast = state.forecast
                    )

                is WeatherUiState.Error ->
                    handleErrorState(state)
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

        // Update favorite button
        updateFavoriteButton(searchedCity)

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

    private fun handleErrorState(
        state: WeatherUiState.Error
    ) {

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

    private fun setupFavoritesRecyclerView() {

        favoriteAdapter = FavoriteAdapter(
            onCityClick = { city ->

                binding.etCity.setText(city)

                viewModel.getWeather(city)
            }
        )

        binding.rvFavorites.apply {

            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )

            adapter = favoriteAdapter

            setHasFixedSize(true)

            isNestedScrollingEnabled = false
        }
    }

    private fun loadFavorites() {

        val favorites = favoritesManager.getFavorites()

        favoriteAdapter.submitList(favorites)

        if (favorites.isEmpty()) {

            binding.tvFavoritesTitle.visibility = View.GONE
            binding.rvFavorites.visibility = View.GONE

        } else {

            binding.tvFavoritesTitle.visibility = View.VISIBLE
            binding.rvFavorites.visibility = View.VISIBLE
        }
    }

    private fun updateFavoriteButton(city: String) {

        if (favoritesManager.isFavorite(city)) {

            binding.btnFavorite.setImageResource(
                R.drawable.ic_star_filled
            )

            binding.btnFavorite.alpha = 1.0f

            binding.btnFavorite.contentDescription =
                "Remove from favorites"

        } else {

            binding.btnFavorite.setImageResource(
                R.drawable.ic_star_outline
            )

            binding.btnFavorite.alpha = 0.55f

            binding.btnFavorite.contentDescription =
                "Add to favorites"
        }
    }

    private fun requestLocationPermission() {

        binding.tvError.text = ""

        val fineGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {

            getUserLocation()

        } else {

            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getUserLocation() {

        lifecycleScope.launch {

            binding.progressBar.visibility = View.VISIBLE
            binding.tvError.text = ""

            val location =
                locationProvider.getCurrentLocation()

            if (location == null) {

                binding.progressBar.visibility = View.GONE

                binding.tvError.text =
                    "Unable to determine your current location"

                return@launch
            }

            val city =
                locationProvider.getCityName(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

            binding.progressBar.visibility = View.GONE

            if (city != null) {

                binding.etCity.setText(city)

                viewModel.getWeather(city)

            } else {

                binding.tvError.text =
                    "Unable to determine your city"
            }
        }
    }
}