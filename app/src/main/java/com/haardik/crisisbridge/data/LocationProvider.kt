package com.haardik.crisisbridge.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.*

/**
 * Provides one-shot location for SOS packets.
 */
class LocationProvider(context: Context) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Attempts to fetch last known location.
     * Result may be null if unavailable or permission denied.
     */
    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(
        onResult: (Location?) -> Unit
    ) {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                onResult(location)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    /**
     * Requests a fresh location update (single shot).
     * Use only for SOS to save battery.
     */
    @SuppressLint("MissingPermission")
    fun requestSingleUpdate(
        onResult: (Location?) -> Unit
    ) {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        )
            .setMaxUpdates(1)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                fusedLocationClient.removeLocationUpdates(this)
                onResult(result.lastLocation)
            }
        }

        fusedLocationClient.requestLocationUpdates(
            request,
            callback,
            null
        )
    }
}
