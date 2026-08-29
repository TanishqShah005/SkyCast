package com.example.skycast.data.mapper

import com.example.skycast.R

object WeatherIconMapper {

    fun getIconResource(iconCode: String): Int {

        return when (iconCode) {

            "01d" -> R.drawable.ic_weather_sunny
            "01n" -> R.drawable.ic_weather_night

            "02d" -> R.drawable.ic_weather_partly_cloudy
            "02n" -> R.drawable.ic_weather_partly_cloudy_night

            "03d", "03n" ->
                R.drawable.ic_weather_cloudy

            "04d", "04n" ->
                R.drawable.ic_weather_overcast

            "09d", "09n" ->
                R.drawable.ic_weather_shower_rain

            "10d" ->
                R.drawable.ic_weather_rain

            "10n" ->
                R.drawable.ic_weather_rain_night

            "11d", "11n" ->
                R.drawable.ic_weather_thunderstorm

            "13d", "13n" ->
                R.drawable.ic_weather_snow

            "50d", "50n" ->
                R.drawable.ic_weather_mist

            else ->
                R.drawable.ic_weather_cloudy
        }
    }
}