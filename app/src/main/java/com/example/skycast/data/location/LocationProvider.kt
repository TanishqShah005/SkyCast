package com.example.skycast.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.Geocoder
import java.util.Locale
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProvider(
    private val context: Context
) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {

        return suspendCancellableCoroutine { continuation ->

            fusedLocationClient
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    null
                )
                .addOnSuccessListener { location ->

                    continuation.resume(location)
                }
                .addOnFailureListener {

                    continuation.resume(null)
                }
        }
    }

    suspend fun getCityName(
        latitude: Double,
        longitude: Double
    ): String? {

        return try {

            val geocoder = Geocoder(
                context,
                Locale.getDefault()
            )

            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(
                latitude,
                longitude,
                1
            )

            addresses
                ?.firstOrNull()
                ?.locality

        } catch (e: Exception) {

            null
        }
    }
}