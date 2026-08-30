package com.example.skycast.data.local

import android.content.Context

class FavoritesManager(context: Context) {

    private val preferences =
        context.getSharedPreferences(
            "skycast_favorites",
            Context.MODE_PRIVATE
        )

    private val favoritesKey = "favorite_cities"

    fun addFavorite(city: String) {

        val cleanCity = city.trim()

        if (cleanCity.isBlank()) return

        val favorites = getFavorites().toMutableList()

        if (
            favorites.none {
                it.equals(cleanCity, ignoreCase = true)
            }
        ) {
            favorites.add(cleanCity)

            preferences.edit()
                .putString(
                    favoritesKey,
                    favorites.joinToString("|")
                )
                .apply()
        }
    }

    fun removeFavorite(city: String) {

        val updatedFavorites =
            getFavorites()
                .filterNot {
                    it.equals(city.trim(), ignoreCase = true)
                }

        preferences.edit()
            .putString(
                favoritesKey,
                updatedFavorites.joinToString("|")
            )
            .apply()
    }

    fun isFavorite(city: String): Boolean {

        return getFavorites().any {
            it.equals(city.trim(), ignoreCase = true)
        }
    }

    fun getFavorites(): List<String> {

        val stored =
            preferences.getString(
                favoritesKey,
                null
            )

        return stored
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }
}