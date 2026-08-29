package com.example.skycast.data.mapper

import com.example.skycast.R

object WeatherThemeMapper {

    fun getBackground(iconCode: String): Int {

        return when (iconCode) {

            "01d" ->
                R.drawable.bg_weather_clear_day

            "01n" ->
                R.drawable.bg_weather_clear_night

            "02d", "03d", "04d" ->
                R.drawable.bg_weather_cloudy_day

            "02n", "03n", "04n" ->
                R.drawable.bg_weather_cloudy_night

            "09d", "10d" ->
                R.drawable.bg_weather_rain

            "09n", "10n" ->
                R.drawable.bg_weather_rain_night

            "11d", "11n" ->
                R.drawable.bg_weather_storm

            "13d", "13n" ->
                R.drawable.bg_weather_snow

            "50d", "50n" ->
                R.drawable.bg_weather_mist

            else ->
                R.drawable.bg_weather_cloudy_day
        }
    }
}