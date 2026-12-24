package com.qwibbler.qibla.data

import android.content.Context
import com.qwibbler.qibla.R
import org.json.JSONObject

data class OfflineCity(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

class OfflineCitiesRepository(private val context: Context) {

    private val citiesList: List<OfflineCity> by lazy {
        loadCities()
    }

    private fun loadCities(): List<OfflineCity> {
        val list = mutableListOf<OfflineCity>()
        try {
            val jsonStream = context.resources.openRawResource(R.raw.city_coordinates)
            val jsonText = jsonStream.bufferedReader().use { it.readText() }
            val rootObj = JSONObject(jsonText)

            val keys = rootObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val cityData = rootObj.getJSONObject(key)
                val lat = cityData.getDouble("lat")
                val lon = cityData.getDouble("lon")

                val resId = context.resources.getIdentifier(key, "string", context.packageName)
                if (resId != 0) {
                    val rawString = context.getString(resId)
                    val parsed = parseCityString(key, rawString, lat, lon)
                    if (parsed != null) {
                        list.add(parsed)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun parseCityString(id: String, rawString: String, lat: Double, lon: Double): OfflineCity? {
        var clean = rawString
        if (clean.contains("|")) {
            clean = clean.substringBefore("|")
        }
        if (clean.contains("=")) {
            clean = clean.substringAfter("=")
        }
        clean = clean.trim()
        if (clean.isEmpty()) return null

        val parts = clean.split(",")
        val cityName = parts[0].split(";")[0].trim()
        val countryName = if (parts.size > 1) parts[1].trim() else ""

        return OfflineCity(
            id = id,
            name = cityName,
            country = countryName,
            latitude = lat,
            longitude = lon
        )
    }

    fun searchCities(query: String): List<OfflineCity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return citiesList.sortedBy { it.name }
        }
        return citiesList.filter { city ->
            city.name.contains(trimmed, ignoreCase = true) ||
                    city.country.contains(trimmed, ignoreCase = true)
        }
    }
}
