package com.mdy.shared.location

import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.util.Log
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mdy.shared.data.vo.RestaurantVo
import java.util.Locale

class LocationModel(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun fetchCurrentLocation(
        onSuccess: (Pair<Double,Double>) -> Unit,
        onFailure: (String) -> Unit) {
        if (ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            onFailure("permission denied")
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    onSuccess(Pair(location.latitude,location.longitude))
                } else {
                    onFailure("Please enable your location")
                }
            }
            .addOnFailureListener { exception ->
                exception.localizedMessage?.let { onFailure(it) }
            }
    }

    fun getNearestRestaurants(
        restaurants: List<RestaurantVo>,
        customerLat: Double,
        customerLng: Double
    ): List<RestaurantVo> {
        return restaurants
            .map { restaurant ->
                Pair(restaurant, calculateDistance(customerLat, customerLng, restaurant.latitude, restaurant.longitude))
            }
            .sortedBy { it.second }
            .take(10)
            .map { it.first }
    }

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0 // Radius of Earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c // Distance in km
    }

    fun getAddressFromLocation(latitude: Double, longitude: Double) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 2)

            Log.d("addresses",addresses.toString())
            if (!addresses.isNullOrEmpty()) {
                val address: Address = addresses[0]

                val streetAddress = address.getAddressLine(0) // street address
                val subLocality = address.subLocality
                val adminArea = address.adminArea // State or region
                val postalCode = address.postalCode // ZIP or postal code
                val country = address.countryName // Country

            } else {

            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

}