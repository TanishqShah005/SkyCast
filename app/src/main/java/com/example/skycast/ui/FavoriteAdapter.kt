package com.example.skycast.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.skycast.R

class FavoriteAdapter(
    private val onCityClick: (String) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    private val cities = mutableListOf<String>()

    fun submitList(newCities: List<String>) {
        cities.clear()
        cities.addAll(newCities)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FavoriteViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_favorite_city,
                parent,
                false
            )

        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: FavoriteViewHolder,
        position: Int
    ) {
        holder.bind(cities[position])
    }

    override fun getItemCount(): Int {
        return cities.size
    }

    inner class FavoriteViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvFavoriteCity: TextView =
            itemView.findViewById(R.id.tvFavoriteCity)

        fun bind(city: String) {

            tvFavoriteCity.text = city

            itemView.setOnClickListener {
                onCityClick(city)
            }
        }
    }
}