package com.qwibbler.qibla.data

import android.content.Context
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaUtils {
    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206

    const val KEY_LATITUDE = "salah_latitude"
    const val KEY_LONGITUDE = "salah_longitude"
    const val KEY_CITY_NAME = "salah_city_name"
    const val KEY_LOCATION_MODE = "salah_location_mode"
    const val KEY_USE_INTERNET = "salah_use_internet"
    const val KEY_MAP_STYLE = "salah_map_style"
    const val KEY_ADVANCED_MAP_MODE = "salah_advanced_map_mode"
    const val KEY_THEME = "salah_theme"
    const val KEY_LANGUAGE = "salah_language"
    const val KEY_ACCENT_COLOR = "salah_accent_color"

    const val LOCATION_MODE_AUTO = "auto"
    const val LOCATION_MODE_MANUAL = "manual"

    /**
     * Calculates Qibla direction in degrees (0 to 360) clockwise from True North.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val coordinates = Coordinates(latitude, longitude)
        return Qibla(coordinates).direction
    }

    /**
     * Calculates distance between two coordinates in meters.
     */
    fun calculateDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusMeters = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val lat1Rad = Math.toRadians(lat1)
        val lat2Rad = Math.toRadians(lat2)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                sin(dLon / 2) * sin(dLon / 2) * cos(lat1Rad) * cos(lat2Rad)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadiusMeters * c
    }

    /**
     * Calculates distance to Kaaba in kilometers using the Haversine formula.
     */
    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LATITUDE - latitude)
        val dLon = Math.toRadians(KAABA_LONGITUDE - longitude)
        val lat1Rad = Math.toRadians(latitude)
        val lat2Rad = Math.toRadians(KAABA_LATITUDE)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                sin(dLon / 2) * sin(dLon / 2) * cos(lat1Rad) * cos(lat2Rad)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadiusKm * c
    }

    /**
     * Calculates minimal rotational delta to prevent 360 flip artifacts.
     */
    fun getShortestAngleDelta(currentRotation: Float, targetAngle: Float): Float {
        var diff = (targetAngle - currentRotation) % 360f
        if (diff > 180f) diff -= 360f
        else if (diff < -180f) diff += 360f
        return diff
    }

    /**
     * Normalizes an angle in degrees to the range (-180, 180].
     */
    fun normalizeAngle180(angle: Float): Float {
        var a = (angle + 180f) % 360f
        if (a < 0f) a += 360f
        return a - 180f
    }

    fun getSavedCoordinates(context: Context): Pair<Double, Double>? {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val latStr = prefs.getString(KEY_LATITUDE, null)
        val lonStr = prefs.getString(KEY_LONGITUDE, null)
        if (latStr != null && lonStr != null) {
            val lat = latStr.toDoubleOrNull()
            val lon = lonStr.toDoubleOrNull()
            if (lat != null && lon != null) {
                return Pair(lat, lon)
            }
        }
        return null
    }

    fun saveLocation(
        context: Context,
        latitude: Double,
        longitude: Double,
        cityName: String?,
        mode: String
    ) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putString(KEY_LATITUDE, latitude.toString())
            putString(KEY_LONGITUDE, longitude.toString())
            putString(KEY_CITY_NAME, cityName ?: "")
            putString(KEY_LOCATION_MODE, mode)
        }
    }

    fun getSavedCityName(context: Context): String? {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(KEY_CITY_NAME, null)
    }

    fun getLocationMode(context: Context): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(KEY_LOCATION_MODE, LOCATION_MODE_AUTO) ?: LOCATION_MODE_AUTO
    }

    fun getUseInternet(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getBoolean(KEY_USE_INTERNET, true)
    }

    fun saveUseInternet(context: Context, enabled: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putBoolean(KEY_USE_INTERNET, enabled)
        }
    }

    fun getSavedMapStyle(context: Context): MapStyleType {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val styleName = prefs.getString(KEY_MAP_STYLE, MapStyleType.STANDARD.name)
        return try {
            MapStyleType.valueOf(styleName ?: MapStyleType.STANDARD.name)
        } catch (_: Exception) {
            MapStyleType.STANDARD
        }
    }

    fun saveMapStyle(context: Context, style: MapStyleType) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putString(KEY_MAP_STYLE, style.name)
        }
    }

    fun getSavedAdvancedMapMode(context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getBoolean(KEY_ADVANCED_MAP_MODE, false)
    }

    fun saveAdvancedMapMode(context: Context, isAdvanced: Boolean) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putBoolean(KEY_ADVANCED_MAP_MODE, isAdvanced)
        }
    }

    fun getSavedTheme(context: Context): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(KEY_THEME, "system") ?: "system"
    }

    fun saveTheme(context: Context, theme: String) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putString(KEY_THEME, theme)
        }
    }

    fun getSavedLanguage(context: Context): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(KEY_LANGUAGE, "") ?: ""
    }

    fun saveLanguage(context: Context, language: String) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putString(KEY_LANGUAGE, language)
        }
    }

    fun getSavedAccentColor(context: Context): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(KEY_ACCENT_COLOR, "darkGreen") ?: "darkGreen"
    }

    fun saveAccentColor(context: Context, accent: String) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        prefs.edit {
            putString(KEY_ACCENT_COLOR, accent)
        }
    }
}
