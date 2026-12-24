package com.qwibbler.qibla.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

class LocationManagerHelper(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null

        var bestLocation: Location? = null

        val providers = locationManager.getProviders(true)
        for (provider in providers) {
            val l = locationManager.getLastKnownLocation(provider) ?: continue
            if (bestLocation == null) {
                bestLocation = l
            } else {
                val timeDiff = l.time - bestLocation.time
                if (timeDiff > 120_000) {
                    bestLocation = l
                } else if (timeDiff > -120_000 && l.accuracy < bestLocation.accuracy) {
                    bestLocation = l
                }
            }
        }
        return bestLocation
    }

    @SuppressLint("MissingPermission")
    fun requestSingleUpdate(onLocationResult: (Location?) -> Unit) {
        if (!hasLocationPermission()) {
            onLocationResult(null)
            return
        }

        val lastLocation = getLastKnownLocation()
        if (lastLocation != null && System.currentTimeMillis() - lastLocation.time < 30_000) {
            onLocationResult(lastLocation)
            return
        }

        val handler = Handler(Looper.getMainLooper())
        var listener: LocationListener? = null

        val timeoutRunnable = Runnable {
            listener?.let {
                try {
                    locationManager.removeUpdates(it)
                } catch (e: Exception) {
                    // Ignore
                }
            }
            onLocationResult(getLastKnownLocation())
        }

        listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                handler.removeCallbacks(timeoutRunnable)
                try {
                    locationManager.removeUpdates(this)
                } catch (e: Exception) {
                    // Ignore
                }
                onLocationResult(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        val provider = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }

        if (provider != null) {
            try {
                handler.postDelayed(timeoutRunnable, 10_000)
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (e: Exception) {
                handler.removeCallbacks(timeoutRunnable)
                onLocationResult(getLastKnownLocation())
            }
        } else {
            onLocationResult(getLastKnownLocation())
        }
    }
}
