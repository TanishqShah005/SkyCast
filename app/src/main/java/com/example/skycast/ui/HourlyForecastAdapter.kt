package com.example.skycast.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.skycast.R
import com.example.skycast.data.model.HourlyForecast
import com.example.skycast.data.mapper.WeatherIconMapper
import com.example.skycast.databinding.ItemHourlyForecastBinding

class HourlyForecastAdapter :
    RecyclerView.Adapter<HourlyForecastAdapter.HourlyViewHolder>() {

    private var items =
        emptyList<HourlyForecast>()

    fun submitList(
        newItems: List<HourlyForecast>
    ) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HourlyViewHolder {

        val binding =
            ItemHourlyForecastBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return HourlyViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: HourlyViewHolder,
        position: Int
    ) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int =
        items.size

    class HourlyViewHolder(
        private val binding: ItemHourlyForecastBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    ) {

        fun bind(
            item: HourlyForecast
        ) {

            binding.tvHourlyTime.text =
                item.time

            binding.tvHourlyTemperature.text =
                "${item.temperature.toInt()}°"

            binding.ivHourlyWeatherIcon.setImageResource(
                WeatherIconMapper.getIconResource(
                    item.icon
                )
            )

            if (item.rainProbability > 0) {

                binding.tvHourlyRain.text =
                    "${item.rainProbability}%"

                binding.tvHourlyRain.visibility =
                    android.view.View.VISIBLE

            } else {

                binding.tvHourlyRain.visibility =
                    android.view.View.GONE
            }
        }
    }
}