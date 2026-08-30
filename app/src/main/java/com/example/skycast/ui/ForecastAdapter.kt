package com.example.skycast.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.skycast.R
import com.example.skycast.data.mapper.WeatherIconMapper
import com.example.skycast.data.model.ForecastDay

class ForecastAdapter :
    RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    private var forecastDays = emptyList<ForecastDay>()

    fun submitList(items: List<ForecastDay>) {
        forecastDays = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ForecastViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_forecast_day,
                parent,
                false
            )

        return ForecastViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ForecastViewHolder,
        position: Int
    ) {
        holder.bind(forecastDays[position])
    }

    override fun getItemCount(): Int {
        return forecastDays.size
    }

    class ForecastViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvDay =
            itemView.findViewById<TextView>(
                R.id.tvForecastDay
            )

        private val ivIcon =
            itemView.findViewById<ImageView>(
                R.id.ivForecastIcon
            )

        private val tvCondition =
            itemView.findViewById<TextView>(
                R.id.tvForecastCondition
            )

        private val tvHigh =
            itemView.findViewById<TextView>(
                R.id.tvForecastHigh
            )

        private val tvLow =
            itemView.findViewById<TextView>(
                R.id.tvForecastLow
            )

        private val tvRain =
            itemView.findViewById<TextView>(
                R.id.tvRainProbability
            )

        fun bind(forecast: ForecastDay) {

            tvDay.text =
                forecast.dayName.uppercase()

            tvCondition.text =
                forecast.condition

            tvHigh.text =
                "${forecast.temperatureHigh.toInt()}°"

            tvLow.text =
                "${forecast.temperatureLow.toInt()}°"

            tvRain.text =
                "☔ ${forecast.rainProbability}%"

            ivIcon.setImageResource(
                WeatherIconMapper.getIconResource(
                    forecast.icon
                )
            )
        }
    }
}