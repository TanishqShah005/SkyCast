package com.example.skycast.data.mapper

import com.example.skycast.data.model.ForecastDay
import com.example.skycast.data.model.ForecastResponse
import com.example.skycast.data.model.HourlyForecast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object ForecastMapper {

    fun mapToDailyForecast(
        forecast: ForecastResponse
    ): List<ForecastDay> {

        val timezone = TimeZone.getTimeZone(
            "GMT${formatTimezoneOffset(forecast.city.timezone)}"
        )

        val dateFormat =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

        dateFormat.timeZone = timezone

        val dayFormatter =
            SimpleDateFormat(
                "EEE",
                Locale.getDefault()
            )

        dayFormatter.timeZone = timezone

        val grouped =
            forecast.list.groupBy { item ->

                dateFormat.format(
                    Date(item.dt * 1000L)
                )
            }

        return grouped
            .entries
            .sortedBy { it.key }
            .take(5)
            .map { (dateString, entries) ->

                val high =
                    entries.maxOf {
                        it.main.temp_max
                    }

                val low =
                    entries.minOf {
                        it.main.temp_min
                    }

                val representativeEntry =
                    entries.minByOrNull { entry ->

                        val hourFormat =
                            SimpleDateFormat(
                                "HH",
                                Locale.getDefault()
                            )

                        hourFormat.timeZone = timezone

                        val hour =
                            hourFormat
                                .format(
                                    Date(entry.dt * 1000L)
                                )
                                .toInt()

                        abs(hour - 12)

                    } ?: entries.first()

                val rainProbability =
                    (
                            entries.maxOf {
                                it.pop
                            } * 100
                            )
                        .toInt()
                        .coerceIn(0, 100)

                val date =
                    dateFormat.parse(dateString)
                        ?: Date()

                ForecastDay(
                    date = dateString,

                    dayName =
                        dayFormatter.format(date),

                    temperatureHigh = high,

                    temperatureLow = low,

                    condition =
                        representativeEntry
                            .weather
                            .firstOrNull()
                            ?.description
                            ?.replaceFirstChar {
                                it.uppercase()
                            }
                            ?: "Unknown",

                    icon =
                        representativeEntry
                            .weather
                            .firstOrNull()
                            ?.icon
                            ?: "01d",

                    rainProbability =
                        rainProbability
                )
            }
    }

    private fun formatTimezoneOffset(
        offsetSeconds: Long
    ): String {

        val totalMinutes =
            offsetSeconds / 60

        val sign =
            if (totalMinutes >= 0) "+" else "-"

        val absoluteMinutes =
            abs(totalMinutes)

        val hours =
            absoluteMinutes / 60

        val minutes =
            absoluteMinutes % 60

        return String.format(
            Locale.US,
            "%s%02d:%02d",
            sign,
            hours,
            minutes
        )
    }

    fun mapToHourlyForecast(
        forecast: ForecastResponse
    ): List<HourlyForecast> {

        val timezone = TimeZone.getTimeZone(
            "GMT${formatTimezoneOffset(forecast.city.timezone)}"
        )

        val timeFormatter =
            SimpleDateFormat(
                "h a",
                Locale.getDefault()
            )

        timeFormatter.timeZone = timezone

        return forecast.list
            .take(8)
            .mapIndexed { index, item ->

                HourlyForecast(
                    time =
                        if (index == 0) {
                            "NOW"
                        } else {
                            timeFormatter.format(
                                Date(item.dt * 1000L)
                            )
                        },

                    temperature =
                        item.main.temp,

                    icon =
                        item.weather
                            .firstOrNull()
                            ?.icon
                            ?: "01d",

                    rainProbability =
                        (
                                item.pop * 100
                                )
                            .toInt()
                            .coerceIn(0, 100)
                )
            }
    }
}