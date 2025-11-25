package com.khaga.mobile.bakikhata.api



import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await


class FusedLocationRepository {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        val location = fusedClient.lastLocation.await()
        return if (location != null) {
            Pair(location.latitude, location.longitude)
        } else null
    }
}
