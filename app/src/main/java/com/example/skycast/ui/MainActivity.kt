package com.example.skycast.ui

import android.Manifest
import android.animation.ObjectAnimator
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.skycast.R
import com.example.skycast.data.local.FavoritesManager
import com.example.skycast.data.location.LocationProvider
import com.example.skycast.data.mapper.WeatherIconMapper
import com.example.skycast.data.mapper.WeatherThemeMapper
import com.example.skycast.data.model.AirQualityResponse
import com.example.skycast.data.model.ForecastDay
import com.example.skycast.data.model.WeatherAlert
import com.example.skycast.data.model.WeatherResponse
import com.example.skycast.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import androidx.core.graphics.toColorInt


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // =========================================================
    // ADAPTERS
    // =========================================================

    private val forecastAdapter =
        ForecastAdapter()

    private val hourlyForecastAdapter =
        HourlyForecastAdapter()

    private lateinit var favoriteAdapter: FavoriteAdapter
    private lateinit var favoritesManager: FavoritesManager


    // =========================================================
    // VIEW MODEL
    // =========================================================

    private val viewModel: WeatherViewModel by viewModels()


    // =========================================================
    // LOCATION
    // =========================================================

    private lateinit var locationProvider: LocationProvider


    // =========================================================
    // WEATHER ANIMATION CONTROLLERS
    // =========================================================

    private val rainAnimators =
        mutableListOf<ObjectAnimator>()

    private val snowAnimators =
        mutableListOf<ObjectAnimator>()

    private val cloudAnimators =
        mutableListOf<ObjectAnimator>()

    private val sunAnimators =
        mutableListOf<ObjectAnimator>()

    private val mistAnimators =
        mutableListOf<ObjectAnimator>()

    private val moonAnimators =
        mutableListOf<ObjectAnimator>()

    private var lightningAnimator: ObjectAnimator? =
        null

    private var currentEffect: String =
        ""


    // =========================================================
    // LOCATION PERMISSION
    // =========================================================

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocationGranted =
                permissions[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true

            val coarseLocationGranted =
                permissions[
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ] == true

            if (
                fineLocationGranted ||
                coarseLocationGranted
            ) {

                getUserLocation()

            } else {

                binding.tvError.text =
                    "Location permission was denied. You can search for a city manually."
            }
        }


    // =========================================================
    // ON CREATE
    // =========================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )

        binding =
            ActivityMainBinding.inflate(
                layoutInflater
            )

        setContentView(
            binding.root
        )


        locationProvider =
            LocationProvider(
                this
            )

        favoritesManager =
            FavoritesManager(
                this
            )


        setupListeners()

        setupForecastRecyclerView()

        setupHourlyForecastRecyclerView()

        setupFavoritesRecyclerView()

        observeUiState()

        loadFavorites()
    }


    // =========================================================
    // LISTENERS
    // =========================================================

    private fun setupListeners() {

        binding.etCity.setOnFocusChangeListener {
                _,
                hasFocus ->

            if (
                hasFocus &&
                binding.etCity.text
                    ?.isNotEmpty() == true
            ) {

                binding.etCity.selectAll()
            }
        }


        binding.etCity.setOnEditorActionListener {
                _,
                actionId,
                _ ->

            if (
                actionId ==
                EditorInfo.IME_ACTION_DONE
            ) {

                val city =
                    binding.etCity.text
                        ?.toString()
                        ?.trim()
                        .orEmpty()

                viewModel.getWeather(
                    city
                )

                true

            } else {

                false
            }
        }


        binding.btnGetWeather.setOnClickListener {

            val city =
                binding.etCity.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()

            viewModel.getWeather(
                city
            )
        }


        // =====================================================
        // USE MY LOCATION
        // =====================================================

        binding.cityInputLayout
            .setEndIconOnClickListener {

                requestLocationPermission()
            }


        // =====================================================
        // FAVORITE CURRENT CITY
        // =====================================================

        binding.btnFavorite.setOnClickListener {

            val city =
                binding.tvCity.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()

            if (
                city.isBlank()
            ) {

                return@setOnClickListener
            }


            if (
                favoritesManager.isFavorite(
                    city
                )
            ) {

                favoritesManager.removeFavorite(
                    city
                )

            } else {

                favoritesManager.addFavorite(
                    city
                )
            }


            loadFavorites()

            updateFavoriteButton(
                city
            )
        }
    }


    // =========================================================
    // UI STATE
    // =========================================================

    private fun observeUiState() {

        viewModel.uiState.observe(
            this
        ) { state ->

            when (state) {

                WeatherUiState.Idle ->
                    handleIdleState()


                WeatherUiState.Loading ->
                    handleLoadingState()


                is WeatherUiState.Success ->

                    handleSuccessState(
                        weather = state.weather,
                        searchedCity = state.searchedCity,
                        forecast = state.forecast,
                        hourlyForecast = state.hourlyForecast,
                        airQuality = state.airQuality,
                        weatherAlerts = state.weatherAlerts
                    )

                is WeatherUiState.Error ->
                    handleErrorState(
                        state
                    )
            }
        }
    }


    // =========================================================
    // IDLE
    // =========================================================

    private fun handleIdleState() {

        binding.progressBar.visibility =
            View.GONE

        binding.btnGetWeather.isEnabled =
            true

        binding.weatherDetailsCard.visibility =
            View.GONE

        binding.sunriseSunsetCard.visibility =
            View.GONE

        binding.tvHourlyForecastTitle.visibility =
            View.GONE

        binding.rvHourlyForecast.visibility =
            View.GONE
    }


    // =========================================================
    // LOADING
    // =========================================================

    private fun handleLoadingState() {

        binding.progressBar.visibility =
            View.VISIBLE

        binding.btnGetWeather.isEnabled =
            false

        binding.tvError.text =
            ""

        binding.weatherCard.visibility =
            View.GONE

        binding.weatherDetailsCard.visibility =
            View.GONE

        binding.sunriseSunsetCard.visibility =
            View.GONE


        binding.tvForecastTitle.visibility =
            View.GONE

        binding.rvForecast.visibility =
            View.GONE

        binding.airQualityCard.visibility =
            View.GONE

        binding.tvHourlyForecastTitle.visibility =
            View.GONE

        binding.rvHourlyForecast.visibility =
            View.GONE


        stopAllWeatherAnimations()
    }


    // =========================================================
    // SUCCESS
    // =========================================================

    private fun handleSuccessState(
        weather: WeatherResponse,
        searchedCity: String,
        forecast: List<ForecastDay>,
        hourlyForecast: List<com.example.skycast.data.model.HourlyForecast>,
        airQuality: AirQualityResponse?,
        weatherAlerts: List<WeatherAlert>
    ) {

        binding.progressBar.visibility =
            View.GONE

        binding.btnGetWeather.isEnabled =
            true

        binding.tvError.text =
            ""

        binding.weatherCard.visibility =
            View.VISIBLE


        // =====================================================
        // CITY
        // =====================================================

        binding.tvCity.text =
            searchedCity


        // =====================================================
        // FAVORITE BUTTON
        // =====================================================

        updateFavoriteButton(
            searchedCity
        )


        // =====================================================
        // TEMPERATURE
        // =====================================================

        binding.tvTemperature.text =
            "${weather.main.temp.toInt()}°"


        // =====================================================
        // WEATHER CONDITION
        // =====================================================

        val weatherCondition =
            weather.weather.firstOrNull()


        binding.tvCondition.text =
            weatherCondition
                ?.description
                ?.replaceFirstChar {
                    it.uppercase()
                }
                ?: "Unknown"


        // =====================================================
        // HUMIDITY
        // =====================================================

        binding.tvHumidity.text =
            "${weather.main.humidity}%"


        // =====================================================
        // FEELS LIKE
        // =====================================================

        binding.tvFeelsLike.text =
            "${weather.main.feels_like.toInt()}°"


        // =====================================================
        // WEATHER DETAILS - FEATURE 6
        // =====================================================

        updateWeatherDetails(
            weather
        )


        // =====================================================
        // SUNRISE & SUNSET - FEATURE 8
        // =====================================================

        updateSunriseSunset(
            weather
        )


        // =====================================================
        // WEATHER ICON + BACKGROUND
        // =====================================================

        weatherCondition?.let {

            binding.ivWeatherIcon.setImageResource(
                WeatherIconMapper.getIconResource(
                    it.icon
                )
            )


            val backgroundResource =
                WeatherThemeMapper.getBackground(
                    it.icon
                )


            binding.weatherCard.setBackgroundResource(
                backgroundResource
            )


            startWeatherAnimation(
                iconCode =
                    it.icon,

                weather =
                    weather
            )
        }


        // =====================================================
        // 5-DAY FORECAST
        // =====================================================

        if (
            forecast.isNotEmpty()
        ) {

            binding.tvForecastTitle.visibility =
                View.VISIBLE

            binding.rvForecast.visibility =
                View.VISIBLE

            forecastAdapter.submitList(
                forecast
            )

        } else {

            binding.tvForecastTitle.visibility =
                View.GONE

            binding.rvForecast.visibility =
                View.GONE
        }


        // =====================================================
        // HOURLY FORECAST - FEATURE 7
        // =====================================================

        if (
            hourlyForecast.isNotEmpty()
        ) {

            binding.tvHourlyForecastTitle.visibility =
                View.VISIBLE

            binding.rvHourlyForecast.visibility =
                View.VISIBLE

            hourlyForecastAdapter.submitList(
                hourlyForecast
            )

        } else {

            binding.tvHourlyForecastTitle.visibility =
                View.GONE

            binding.rvHourlyForecast.visibility =
                View.GONE
        }

        // =====================================================
        // AIR QUALITY - FEATURE 9
        // =====================================================

        if (airQuality != null) {

            updateAirQuality(
                airQuality
            )

        } else {

            binding.airQualityCard.visibility =
                View.GONE
        }

        // =====================================================
        // WEATHER ALERTS - FEATURE 10
        // =====================================================

        if (weatherAlerts.isNotEmpty()) {

            updateWeatherAlerts(
                weatherAlerts
            )

        } else {

            binding.weatherAlertsCard.visibility =
                View.GONE
        }
    }


    // =========================================================
    // WEATHER DETAILS - FEATURE 6
    // =========================================================

    private fun updateWeatherDetails(
        weather: WeatherResponse
    ) {

        binding.weatherDetailsCard.visibility =
            View.VISIBLE


        // -----------------------------------------------------
        // WIND SPEED
        // -----------------------------------------------------

        binding.tvWindSpeed.text =
            String.format(
                Locale.getDefault(),
                "%.1f m/s",
                weather.wind.speed
            )


        // -----------------------------------------------------
        // WIND DIRECTION
        // -----------------------------------------------------

        binding.tvWindDirection.text =
            getWindDirection(
                weather.wind.deg
            )


        // -----------------------------------------------------
        // PRESSURE
        // -----------------------------------------------------

        binding.tvPressure.text =
            "${weather.main.pressure} hPa"


        // -----------------------------------------------------
        // VISIBILITY
        // -----------------------------------------------------

        val visibilityKm =
            weather.visibility /
                    1000.0

        binding.tvVisibility.text =
            String.format(
                Locale.getDefault(),
                "%.1f km",
                visibilityKm
            )


        // -----------------------------------------------------
        // CLOUDS
        // -----------------------------------------------------

        binding.tvClouds.text =
            "${weather.clouds.all}%"


        // -----------------------------------------------------
        // DEW POINT
        // -----------------------------------------------------

        binding.tvDewPoint.text =
            calculateDewPoint(
                temperature =
                    weather.main.temp,

                humidity =
                    weather.main.humidity
            )
    }


    private fun getWindDirection(
        degrees: Int
    ): String {

        val normalized =
            ((degrees % 360) + 360) % 360

        return when (normalized) {

            in 0..22,
            in 338..359 ->
                "N"

            in 23..67 ->
                "NE"

            in 68..112 ->
                "E"

            in 113..157 ->
                "SE"

            in 158..202 ->
                "S"

            in 203..247 ->
                "SW"

            in 248..292 ->
                "W"

            else ->
                "NW"
        }
    }


    private fun calculateDewPoint(
        temperature: Double,
        humidity: Int
    ): String {

        val relativeHumidity =
            humidity
                .coerceIn(
                    1,
                    100
                ) / 100.0


        val a =
            17.27

        val b =
            237.7


        val gamma =
            (
                    a * temperature /
                            (b + temperature)
                    ) +
                    kotlin.math.ln(
                        relativeHumidity
                    )


        val dewPoint =
            b * gamma /
                    (a - gamma)


        return String.format(
            Locale.getDefault(),
            "%.1f°C",
            dewPoint
        )
    }


    // =========================================================
    // FEATURE 8
    // SUNRISE & SUNSET
    // =========================================================

    private fun updateSunriseSunset(
        weather: WeatherResponse
    ) {

        val sunrise =
            weather.sys.sunrise

        val sunset =
            weather.sys.sunset

        if (
            sunrise <= 0L ||
            sunset <= 0L ||
            sunset <= sunrise
        ) {

            binding.sunriseSunsetCard.visibility =
                View.GONE

            return
        }

        /*
         * OpenWeather provides the city's timezone
         * as an offset from UTC in seconds.
         *
         * Example:
         * India = +19800
         * New York = -14400
         */
        val timezoneOffsetSeconds =
            weather.timezone

        val timezone =
            TimeZone.getTimeZone(
                formatTimezoneOffset(
                    timezoneOffsetSeconds
                )
            )

        val timeFormatter =
            SimpleDateFormat(
                "h:mm a",
                Locale.getDefault()
            ).apply {

                this.timeZone =
                    timezone
            }

        // Sunrise

        binding.tvSunrise.text =
            timeFormatter.format(
                Date(
                    sunrise * 1000L
                )
            )

        // Sunset

        binding.tvSunset.text =
            timeFormatter.format(
                Date(
                    sunset * 1000L
                )
            )

        // Day length

        val dayLengthSeconds =
            sunset - sunrise

        binding.tvDayLength.text =
            formatDuration(
                dayLengthSeconds
            )

        // Current daylight status

        val now =
            System.currentTimeMillis() / 1000L

        binding.tvSunStatus.text =
            if (
                now in sunrise..<sunset
            ) {
                "Daylight"
            } else {
                "Night"
            }

        binding.sunriseSunsetCard.visibility =
            View.VISIBLE
    }

    private fun formatTimezoneOffset(
        offsetSeconds: Long
    ): String {

        val totalMinutes =
            offsetSeconds / 60L

        val sign =
            if (totalMinutes >= 0L) {
                "+"
            } else {
                "-"
            }

        val absoluteMinutes =
            kotlin.math.abs(
                totalMinutes
            )

        val hours =
            absoluteMinutes / 60L

        val minutes =
            absoluteMinutes % 60L

        return String.format(
            Locale.US,
            "GMT%s%02d:%02d",
            sign,
            hours,
            minutes
        )
    }


    private fun formatDuration(
        seconds: Long
    ): String {

        val totalMinutes =
            seconds / 60L

        val hours =
            totalMinutes / 60L

        val minutes =
            totalMinutes % 60L


        return if (
            minutes == 0L
        ) {

            "${hours}h"

        } else {

            "${hours}h ${minutes}m"
        }
    }


    // =========================================================
    // AIR QUALITY - FEATURE 9
    // =========================================================

    private fun updateAirQuality(
        airQuality: AirQualityResponse
    ) {

        val item =
            airQuality.list.firstOrNull()

        if (item == null) {

            binding.airQualityCard.visibility =
                View.GONE

            return
        }

        binding.airQualityCard.visibility =
            View.VISIBLE


        // =====================================================
        // AQI
        // =====================================================

        val aqi =
            item.main.aqi.coerceIn(1, 5)

        val aqiStatus: String
        val aqiDescription: String
        val aqiBackgroundColor: Int

        when (aqi) {

            1 -> {
                aqiStatus = "Good"
                aqiDescription = "Air quality is good"

                aqiBackgroundColor =
                    Color.parseColor("#E6F4E7")
            }

            2 -> {
                aqiStatus = "Fair"
                aqiDescription = "Air quality is fair"

                aqiBackgroundColor =
                    Color.parseColor("#EEF4D8")
            }

            3 -> {
                aqiStatus = "Moderate"
                aqiDescription = "Air quality is moderate"

                aqiBackgroundColor =
                    Color.parseColor("#FFF1C7")
            }

            4 -> {
                aqiStatus = "Poor"
                aqiDescription = "Air quality is poor"

                aqiBackgroundColor =
                    Color.parseColor("#F9DADA")
            }

            else -> {
                aqiStatus = "Very Poor"
                aqiDescription = "Air quality is very poor"

                aqiBackgroundColor =
                    Color.parseColor("#F3C5C5")
            }
        }


        // =====================================================
        // AQI TEXT
        // =====================================================

        binding.tvAqi.text =
            "AQI $aqi"

        binding.tvAirQualityStatus.text =
            aqiStatus

        binding.tvAqiDescription.text =
            aqiDescription


        // =====================================================
        // AQI CARD COLOR
        // =====================================================

        binding.aqiSummaryCard.setCardBackgroundColor(
            aqiBackgroundColor
        )


        // =====================================================
        // POLLUTANTS
        // =====================================================

        val components =
            item.components


        binding.tvPm25.text =
            String.format(
                Locale.getDefault(),
                "%.1f μg/m³",
                components.pm2_5
            )


        binding.tvPm10.text =
            String.format(
                Locale.getDefault(),
                "%.1f μg/m³",
                components.pm10
            )


        binding.tvCo.text =
            String.format(
                Locale.getDefault(),
                "%.1f μg/m³",
                components.co
            )


        binding.tvNo2.text =
            String.format(
                Locale.getDefault(),
                "%.1f μg/m³",
                components.no2
            )


        binding.tvO3.text =
            String.format(
                Locale.getDefault(),
                "%.1f μg/m³",
                components.o3
            )
    }


    // =========================================================
    // WEATHER ALERTS - FEATURE 10
    // =========================================================

    private fun updateWeatherAlerts(
        alerts: List<WeatherAlert>
    ) {

        binding.alertsContainer.removeAllViews()

        if (alerts.isEmpty()) {

            binding.weatherAlertsCard.visibility =
                View.GONE

            return
        }

        binding.weatherAlertsCard.visibility =
            View.VISIBLE


        alerts.forEach { alert ->

            val alertCard =
                com.google.android.material.card.MaterialCardView(
                    this
                ).apply {

                    layoutParams =
                        android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {

                            bottomMargin =
                                10.dp
                        }

                    radius =
                        18.dp.toFloat()

                    cardElevation =
                        0f

                    strokeWidth =
                        1.dp

                    setCardBackgroundColor(
                        getAlertBackgroundColor(
                            alert
                        )
                    )
                }


            val alertLayout =
                android.widget.LinearLayout(
                    this
                ).apply {

                    orientation =
                        android.widget.LinearLayout.HORIZONTAL

                    gravity =
                        Gravity.CENTER_VERTICAL

                    setPadding(
                        16.dp,
                        14.dp,
                        16.dp,
                        14.dp
                    )
                }


            val iconView =
                android.widget.TextView(
                    this
                ).apply {

                    text =
                        alert.icon

                    textSize =
                        28f

                    gravity =
                        Gravity.CENTER
                }


            val textLayout =
                android.widget.LinearLayout(
                    this
                ).apply {

                    orientation =
                        android.widget.LinearLayout.VERTICAL

                    layoutParams =
                        android.widget.LinearLayout.LayoutParams(
                            0,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        ).apply {

                            marginStart =
                                12.dp
                        }
                }


            val titleView =
                android.widget.TextView(
                    this
                ).apply {

                    text =
                        alert.title

                    textSize =
                        16f

                    setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                    )
                }


            val descriptionView =
                android.widget.TextView(
                    this
                ).apply {

                    text =
                        alert.description

                    textSize =
                        13f

                    setTextColor(
                        Color.DKGRAY
                    )

                    layoutParams =
                        android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {

                            topMargin =
                                4.dp
                        }
                }


            textLayout.addView(
                titleView
            )

            textLayout.addView(
                descriptionView
            )


            alertLayout.addView(
                iconView
            )

            alertLayout.addView(
                textLayout
            )


            alertCard.addView(
                alertLayout
            )

            binding.alertsContainer.addView(
                alertCard
            )
        }
    }

    private fun getAlertBackgroundColor(
        alert: WeatherAlert
    ): Int {

        return when (alert.severity) {

            com.example.skycast.data.model.AlertSeverity.INFO ->
                "#E8F1FB".toColorInt()

            com.example.skycast.data.model.AlertSeverity.WARNING ->
                "#FFF3CD".toColorInt()

            com.example.skycast.data.model.AlertSeverity.SEVERE ->
                "#F9DADA".toColorInt()
        }
    }


    private val Int.dp: Int
        get() =
            (this * resources.displayMetrics.density)
                .toInt()

    // =========================================================
    // ERROR
    // =========================================================

    private fun handleErrorState(
        state: WeatherUiState.Error
    ) {

        binding.progressBar.visibility =
            View.GONE

        binding.btnGetWeather.isEnabled =
            true


        binding.weatherCard.visibility =
            View.GONE

        binding.weatherDetailsCard.visibility =
            View.GONE

        binding.sunriseSunsetCard.visibility =
            View.GONE


        binding.tvForecastTitle.visibility =
            View.GONE

        binding.rvForecast.visibility =
            View.GONE

        binding.airQualityCard.visibility =
            View.GONE

        binding.tvHourlyForecastTitle.visibility =
            View.GONE

        binding.rvHourlyForecast.visibility =
            View.GONE


        binding.tvError.text =
            state.message


        stopAllWeatherAnimations()
    }


    // =========================================================
    // WEATHER ANIMATION SELECTOR
    // =========================================================

    private fun startWeatherAnimation(
        iconCode: String,
        weather: WeatherResponse
    ) {

        stopAllWeatherAnimations()


        when {

            // -------------------------------------------------
            // SUNRISE
            // -------------------------------------------------

            isNearSunrise(
                weather
            ) -> {

                currentEffect =
                    "sunrise"

                startSunriseAnimation()
            }


            // -------------------------------------------------
            // SUNSET
            // -------------------------------------------------

            isNearSunset(
                weather
            ) -> {

                currentEffect =
                    "sunset"

                startSunsetAnimation()
            }


            // -------------------------------------------------
            // CLEAR DAY
            // -------------------------------------------------

            iconCode == "01d" -> {

                currentEffect =
                    "sun"

                startSunRotationAnimation()
            }


            // -------------------------------------------------
            // PARTLY CLOUDY
            // -------------------------------------------------

            iconCode == "02d" -> {

                currentEffect =
                    "partly_cloudy"

                startSunHaloAnimation()

                startCloudAnimation(
                    amount = 1
                )
            }


            // -------------------------------------------------
            // CLOUDY
            // -------------------------------------------------

            iconCode == "03d" ||
                    iconCode == "03n" -> {

                currentEffect =
                    "cloud"

                startCloudAnimation(
                    amount = 1
                )
            }


            iconCode == "04d" ||
                    iconCode == "04n" -> {

                currentEffect =
                    "cloud"

                startCloudAnimation(
                    amount = 2
                )
            }


            // -------------------------------------------------
            // RAIN
            // -------------------------------------------------

            iconCode.startsWith("09") ||
                    iconCode.startsWith("10") -> {

                currentEffect =
                    "rain"

                startRainAnimation()
            }


            // -------------------------------------------------
            // THUNDERSTORM
            // -------------------------------------------------

            iconCode.startsWith("11") -> {

                currentEffect =
                    "storm"

                startRainAnimation()

                startLightningAnimation()
            }


            // -------------------------------------------------
            // SNOW
            // -------------------------------------------------

            iconCode.startsWith("13") -> {

                currentEffect =
                    "snow"

                startSnowAnimation()
            }


            // -------------------------------------------------
            // MIST
            // -------------------------------------------------

            iconCode.startsWith("50") -> {

                currentEffect =
                    "mist"

                startMistAnimation()
            }


            // -------------------------------------------------
            // CLEAR NIGHT
            // -------------------------------------------------

            iconCode == "01n" -> {

                currentEffect =
                    "moon"

                startMoonAnimation()
            }


            // -------------------------------------------------
            // FALLBACK
            // -------------------------------------------------

            else -> {

                currentEffect =
                    "none"
            }
        }
    }


    // =========================================================
    // RAIN
    // =========================================================

    private fun startRainAnimation() {

        stopRainAnimation()

        binding.rainOverlay.visibility =
            View.VISIBLE


        val rainCount =
            22


        repeat(
            rainCount
        ) { index ->

            val drop =
                View(this)


            val dropWidth =
                if (
                    index % 3 == 0
                ) {

                    3

                } else {

                    2
                }


            val dropHeight =
                if (
                    index % 4 == 0
                ) {

                    28

                } else {

                    20
                }


            val drawable =
                GradientDrawable().apply {

                    shape =
                        GradientDrawable.RECTANGLE

                    cornerRadius =
                        dropWidth.toFloat()

                    setColor(
                        Color.argb(
                            150,
                            255,
                            255,
                            255
                        )
                    )
                }


            drop.background =
                drawable


            val params =
                android.widget.FrameLayout.LayoutParams(
                    dropWidth,
                    dropHeight
                )


            params.gravity =
                Gravity.TOP or
                        Gravity.START


            binding.rainOverlay.addView(
                drop,
                params
            )


            drop.post {

                val overlayWidth =
                    binding.rainOverlay.width
                        .coerceAtLeast(
                            1
                        )


                val overlayHeight =
                    binding.rainOverlay.height


                params.leftMargin =
                    (
                            Math.random() *
                                    overlayWidth
                            ).toInt()


                params.topMargin =
                    -dropHeight


                drop.layoutParams =
                    params


                val randomDelay =
                    (
                            Math.random() *
                                    900
                            ).toLong()


                val randomDuration =
                    (
                            700L +
                                    Math.random() *
                                    600L
                            ).toLong()


                val animator =
                    ObjectAnimator.ofFloat(
                        drop,
                        View.TRANSLATION_Y,
                        -dropHeight.toFloat(),
                        overlayHeight.toFloat()
                    ).apply {

                        duration =
                            randomDuration

                        startDelay =
                            randomDelay

                        repeatCount =
                            ObjectAnimator.INFINITE

                        interpolator =
                            LinearInterpolator()
                    }


                rainAnimators.add(
                    animator
                )

                animator.start()
            }
        }
    }


    private fun stopRainAnimation() {

        rainAnimators.forEach {
            it.cancel()
        }

        rainAnimators.clear()

        binding.rainOverlay.removeAllViews()

        binding.rainOverlay.visibility =
            View.GONE
    }


    // =========================================================
    // SNOW
    // =========================================================

    private fun startSnowAnimation() {

        stopSnowAnimation()

        binding.rainOverlay.visibility =
            View.VISIBLE


        val snowCount =
            18


        repeat(
            snowCount
        ) { index ->

            val flake =
                View(this)


            val size =
                when {

                    index % 4 == 0 ->
                        14

                    index % 3 == 0 ->
                        11

                    else ->
                        8
                }


            val drawable =
                GradientDrawable().apply {

                    shape =
                        GradientDrawable.OVAL

                    setColor(
                        Color.argb(
                            145,
                            255,
                            255,
                            255
                        )
                    )
                }


            flake.background =
                drawable


            val params =
                android.widget.FrameLayout.LayoutParams(
                    size,
                    size
                )


            params.gravity =
                Gravity.TOP or
                        Gravity.START


            binding.rainOverlay.addView(
                flake,
                params
            )


            flake.post {

                val overlayWidth =
                    binding.rainOverlay.width
                        .coerceAtLeast(
                            1
                        )


                val overlayHeight =
                    binding.rainOverlay.height


                params.leftMargin =
                    (
                            Math.random() *
                                    overlayWidth
                            ).toInt()


                params.topMargin =
                    -size


                flake.layoutParams =
                    params


                val randomDelay =
                    (
                            Math.random() *
                                    1200
                            ).toLong()


                val randomDuration =
                    (
                            3500L +
                                    Math.random() *
                                    2500L
                            ).toLong()


                val animator =
                    ObjectAnimator.ofFloat(
                        flake,
                        View.TRANSLATION_Y,
                        -size.toFloat(),
                        overlayHeight.toFloat()
                    ).apply {

                        duration =
                            randomDuration

                        startDelay =
                            randomDelay

                        repeatCount =
                            ObjectAnimator.INFINITE

                        interpolator =
                            LinearInterpolator()
                    }


                snowAnimators.add(
                    animator
                )

                animator.start()
            }
        }
    }


    private fun stopSnowAnimation() {

        snowAnimators.forEach {
            it.cancel()
        }

        snowAnimators.clear()
    }


    // =========================================================
    // SUN HALO
    // =========================================================

    private fun startSunHaloAnimation() {

        stopSunAnimation()


        val scaleX =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_X,
                0.96f,
                1.04f
            )


        val scaleY =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_Y,
                0.96f,
                1.04f
            )


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.88f,
                1.0f
            )


        sunAnimators.addAll(
            listOf(
                scaleX,
                scaleY,
                alpha
            )
        )


        sunAnimators.forEach {

            it.duration =
                2200L

            it.repeatMode =
                ObjectAnimator.REVERSE

            it.repeatCount =
                ObjectAnimator.INFINITE

            it.interpolator =
                AccelerateDecelerateInterpolator()

            it.start()
        }
    }


    // =========================================================
    // SUN ROTATION
    // =========================================================

    private fun startSunRotationAnimation() {

        stopSunAnimation()


        val rotation =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ROTATION,
                0f,
                360f
            ).apply {

                duration =
                    18000L

                repeatCount =
                    ObjectAnimator.INFINITE

                interpolator =
                    LinearInterpolator()
            }


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.82f,
                1.0f
            ).apply {

                duration =
                    2500L

                repeatMode =
                    ObjectAnimator.REVERSE

                repeatCount =
                    ObjectAnimator.INFINITE

                interpolator =
                    AccelerateDecelerateInterpolator()
            }


        sunAnimators.addAll(
            listOf(
                rotation,
                alpha
            )
        )


        sunAnimators.forEach {
            it.start()
        }
    }


    private fun stopSunAnimation() {

        sunAnimators.forEach {
            it.cancel()
        }

        sunAnimators.clear()

        binding.ivWeatherIcon.alpha =
            1.0f

        binding.ivWeatherIcon.scaleX =
            1.0f

        binding.ivWeatherIcon.scaleY =
            1.0f

        binding.ivWeatherIcon.rotation =
            0f
    }


    // =========================================================
    // CLOUD
    // =========================================================

    private fun startCloudAnimation(
        amount: Int
    ) {

        stopCloudAnimation()


        repeat(
            amount
        ) { index ->

            val direction =
                if (
                    index % 2 == 0
                ) {

                    1f

                } else {

                    -1f
                }


            val animator =
                ObjectAnimator.ofFloat(
                    binding.ivWeatherIcon,
                    View.TRANSLATION_X,
                    -5f * direction,
                    5f * direction
                ).apply {

                    duration =
                        if (
                            amount == 1
                        ) {

                            4200L

                        } else {

                            5000L
                        }

                    repeatMode =
                        ObjectAnimator.REVERSE

                    repeatCount =
                        ObjectAnimator.INFINITE

                    interpolator =
                        LinearInterpolator()
                }


            cloudAnimators.add(
                animator
            )

            animator.start()
        }
    }


    private fun stopCloudAnimation() {

        cloudAnimators.forEach {
            it.cancel()
        }

        cloudAnimators.clear()

        binding.ivWeatherIcon.translationX =
            0f
    }


    // =========================================================
    // LIGHTNING
    // =========================================================

    private fun startLightningAnimation() {

        stopLightningAnimation()


        binding.rainOverlay.visibility =
            View.VISIBLE


        val flash =
            View(this)


        flash.setBackgroundColor(
            Color.WHITE
        )


        flash.alpha =
            0f


        val params =
            android.widget.FrameLayout.LayoutParams(
                -1,
                -1
            )


        binding.rainOverlay.addView(
            flash,
            params
        )


        lightningAnimator =
            ObjectAnimator.ofFloat(
                flash,
                View.ALPHA,
                0f,
                0.55f,
                0f,
                0f,
                0.35f,
                0f
            ).apply {

                duration =
                    650L

                startDelay =
                    3500L

                repeatCount =
                    ObjectAnimator.INFINITE

                interpolator =
                    LinearInterpolator()

                start()
            }
    }


    private fun stopLightningAnimation() {

        lightningAnimator?.cancel()

        lightningAnimator =
            null
    }


    // =========================================================
    // MIST
    // =========================================================

    private fun startMistAnimation() {

        stopMistAnimation()


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.72f,
                1.0f
            )


        val translation =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.TRANSLATION_X,
                -3f,
                3f
            )


        mistAnimators.addAll(
            listOf(
                alpha,
                translation
            )
        )


        mistAnimators.forEach {

            it.duration =
                4200L

            it.repeatMode =
                ObjectAnimator.REVERSE

            it.repeatCount =
                ObjectAnimator.INFINITE

            it.interpolator =
                AccelerateDecelerateInterpolator()

            it.start()
        }
    }


    private fun stopMistAnimation() {

        mistAnimators.forEach {
            it.cancel()
        }

        mistAnimators.clear()

        binding.ivWeatherIcon.alpha =
            1.0f

        binding.ivWeatherIcon.translationX =
            0f
    }


    // =========================================================
    // MOON
    // =========================================================

    private fun startMoonAnimation() {

        stopMoonAnimation()


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.78f,
                1.0f
            )


        val scale =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_X,
                0.98f,
                1.02f
            )


        moonAnimators.addAll(
            listOf(
                alpha,
                scale
            )
        )


        moonAnimators.forEach {

            it.duration =
                3000L

            it.repeatMode =
                ObjectAnimator.REVERSE

            it.repeatCount =
                ObjectAnimator.INFINITE

            it.interpolator =
                AccelerateDecelerateInterpolator()

            it.start()
        }
    }


    private fun stopMoonAnimation() {

        moonAnimators.forEach {
            it.cancel()
        }

        moonAnimators.clear()

        binding.ivWeatherIcon.alpha =
            1.0f

        binding.ivWeatherIcon.scaleX =
            1.0f

        binding.ivWeatherIcon.scaleY =
            1.0f
    }


    // =========================================================
    // SUNRISE ANIMATION
    // =========================================================

    private fun startSunriseAnimation() {

        stopSunAnimation()


        val scaleX =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_X,
                0.92f,
                1.08f
            )


        val scaleY =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_Y,
                0.92f,
                1.08f
            )


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.70f,
                1.0f
            )


        sunAnimators.addAll(
            listOf(
                scaleX,
                scaleY,
                alpha
            )
        )


        sunAnimators.forEach {

            it.duration =
                3000L

            it.repeatMode =
                ObjectAnimator.REVERSE

            it.repeatCount =
                ObjectAnimator.INFINITE

            it.interpolator =
                AccelerateDecelerateInterpolator()

            it.start()
        }
    }


    // =========================================================
    // SUNSET ANIMATION
    // =========================================================

    private fun startSunsetAnimation() {

        stopSunAnimation()


        val alpha =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.ALPHA,
                0.65f,
                0.95f
            )


        val scale =
            ObjectAnimator.ofFloat(
                binding.ivWeatherIcon,
                View.SCALE_X,
                0.96f,
                1.03f
            )


        sunAnimators.addAll(
            listOf(
                alpha,
                scale
            )
        )


        sunAnimators.forEach {

            it.duration =
                3500L

            it.repeatMode =
                ObjectAnimator.REVERSE

            it.repeatCount =
                ObjectAnimator.INFINITE

            it.interpolator =
                AccelerateDecelerateInterpolator()

            it.start()
        }
    }


    // =========================================================
    // SUNRISE / SUNSET DETECTION
    // =========================================================

    private fun isNearSunrise(
        weather: WeatherResponse
    ): Boolean {

        val sunrise =
            weather.sys.sunrise


        val now =
            System.currentTimeMillis() /
                    1000L


        val difference =
            abs(
                now - sunrise
            )


        return difference <=
                45 * 60
    }


    private fun isNearSunset(
        weather: WeatherResponse
    ): Boolean {

        val sunset =
            weather.sys.sunset


        val now =
            System.currentTimeMillis() /
                    1000L


        val difference =
            abs(
                now - sunset
            )


        return difference <=
                45 * 60
    }


    // =========================================================
    // STOP ALL WEATHER ANIMATIONS
    // =========================================================

    private fun stopAllWeatherAnimations() {

        stopRainAnimation()

        stopSnowAnimation()

        stopCloudAnimation()

        stopSunAnimation()

        stopMistAnimation()

        stopMoonAnimation()

        stopLightningAnimation()


        binding.ivWeatherIcon.alpha =
            1.0f

        binding.ivWeatherIcon.scaleX =
            1.0f

        binding.ivWeatherIcon.scaleY =
            1.0f

        binding.ivWeatherIcon.translationX =
            0f

        binding.ivWeatherIcon.rotation =
            0f


        currentEffect =
            ""
    }


    // =========================================================
    // 5-DAY FORECAST RECYCLER VIEW
    // =========================================================

    private fun setupForecastRecyclerView() {

        binding.rvForecast.apply {

            layoutManager =
                LinearLayoutManager(
                    this@MainActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )

            adapter =
                forecastAdapter

            setHasFixedSize(
                true
            )
        }
    }


    // =========================================================
    // HOURLY FORECAST - FEATURE 7
    // =========================================================

    private fun setupHourlyForecastRecyclerView() {

        binding.rvHourlyForecast.apply {

            layoutManager =
                LinearLayoutManager(
                    this@MainActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )

            adapter =
                hourlyForecastAdapter

            setHasFixedSize(
                true
            )

            isNestedScrollingEnabled =
                false
        }
    }


    // =========================================================
    // FAVORITES RECYCLER VIEW
    // =========================================================

    private fun setupFavoritesRecyclerView() {

        favoriteAdapter =
            FavoriteAdapter(
                onCityClick = { city ->

                    binding.etCity.setText(
                        city
                    )

                    viewModel.getWeather(
                        city
                    )
                }
            )


        binding.rvFavorites.apply {

            layoutManager =
                LinearLayoutManager(
                    this@MainActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )

            adapter =
                favoriteAdapter

            setHasFixedSize(
                true
            )

            isNestedScrollingEnabled =
                false
        }
    }


    // =========================================================
    // FAVORITES
    // =========================================================

    private fun loadFavorites() {

        val favorites =
            favoritesManager.getFavorites()


        favoriteAdapter.submitList(
            favorites
        )


        if (
            favorites.isEmpty()
        ) {

            binding.tvFavoritesTitle.visibility =
                View.GONE

            binding.rvFavorites.visibility =
                View.GONE

        } else {

            binding.tvFavoritesTitle.visibility =
                View.VISIBLE

            binding.rvFavorites.visibility =
                View.VISIBLE
        }
    }


    private fun updateFavoriteButton(
        city: String
    ) {

        if (
            favoritesManager.isFavorite(
                city
            )
        ) {

            binding.btnFavorite.setImageResource(
                R.drawable.ic_star_filled
            )

            binding.btnFavorite.alpha =
                1.0f

            binding.btnFavorite.contentDescription =
                "Remove from favorites"

        } else {

            binding.btnFavorite.setImageResource(
                R.drawable.ic_star_outline
            )

            binding.btnFavorite.alpha =
                0.55f

            binding.btnFavorite.contentDescription =
                "Add to favorites"
        }
    }


    // =========================================================
    // LOCATION PERMISSION
    // =========================================================

    private fun requestLocationPermission() {

        binding.tvError.text =
            ""


        val fineGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) ==
                    PackageManager.PERMISSION_GRANTED


        val coarseGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) ==
                    PackageManager.PERMISSION_GRANTED


        if (
            fineGranted ||
            coarseGranted
        ) {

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


    // =========================================================
    // GET USER LOCATION
    // =========================================================

    private fun getUserLocation() {

        lifecycleScope.launch {

            binding.progressBar.visibility =
                View.VISIBLE

            binding.tvError.text =
                ""


            val location =
                locationProvider
                    .getCurrentLocation()


            if (
                location == null
            ) {

                binding.progressBar.visibility =
                    View.GONE

                binding.tvError.text =
                    "Unable to determine your current location"

                return@launch
            }


            val city =
                locationProvider.getCityName(
                    latitude =
                        location.latitude,

                    longitude =
                        location.longitude
                )


            binding.progressBar.visibility =
                View.GONE


            if (
                city != null
            ) {

                binding.etCity.setText(
                    city
                )

                viewModel.getWeather(
                    city
                )

            } else {

                binding.tvError.text =
                    "Unable to determine your city"
            }
        }
    }


    // =========================================================
    // CLEANUP
    // =========================================================

    override fun onDestroy() {

        stopAllWeatherAnimations()

        super.onDestroy()
    }
}