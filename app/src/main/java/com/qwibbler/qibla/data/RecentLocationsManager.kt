package com.qwibbler.qibla.data

import android.content.Context
import androidx.preference.PreferenceManager
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

data class RecentLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

class RecentLocationsManager(context: Context) {

    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val key = "key_recent_locations"

    fun getRecentLocations(): List<RecentLocation> {
        val list = mutableListOf<RecentLocation>()
        val jsonStr = prefs.getString(key, null) ?: return list

        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("name")
                val lat = obj.getDouble("lat")
                val lon = obj.getDouble("lon")
                list.add(RecentLocation(name, lat, lon))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun addRecentLocation(location: RecentLocation) {
        val current = getRecentLocations().toMutableList()
        current.removeAll {
            it.name.equals(
                location.name,
                ignoreCase = true
            ) || (it.latitude == location.latitude && it.longitude == location.longitude)
        }
        current.add(0, location)

        if (current.size > 10) {
            current.removeAt(current.size - 1)
        }

        val array = JSONArray()
        for (item in current) {
            val obj = JSONObject()
            obj.put("name", item.name)
            obj.put("lat", item.latitude)
            obj.put("lon", item.longitude)
            array.put(obj)
        }

        prefs.edit { putString(key, array.toString()) }
    }

    fun clearRecentLocations() {
        prefs.edit { remove(key) }
    }
}
