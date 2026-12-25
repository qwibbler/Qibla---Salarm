package com.qwibbler.qibla

import com.qwibbler.qibla.data.QiblaUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL

class QiblaUtilsTest {

    @Test
    fun testQiblaBearingLondon() {
        // London coordinates: ~51.5074 N, -0.1278 W
        val bearing = QiblaUtils.calculateQiblaBearing(51.5074, -0.1278)
        // Expected Qibla bearing from London is ~118.9 degrees
        assertEquals(118.9, bearing, 1.0)
    }

    @Test
    fun testQiblaBearingNewYork() {
        // New York coordinates: ~40.7128 N, -74.0060 W
        val bearing = QiblaUtils.calculateQiblaBearing(40.7128, -74.0060)
        // Expected Qibla bearing from NY is ~58.5 degrees
        assertEquals(58.5, bearing, 1.0)
    }

    @Test
    fun testDistanceToKaabaInMecca() {
        val distance = QiblaUtils.calculateDistanceToKaabaKm(
            QiblaUtils.KAABA_LATITUDE,
            QiblaUtils.KAABA_LONGITUDE
        )
        assertEquals(0.0, distance, 0.1)
    }

    @Test
    fun testShortestAngleDelta() {
        // Test cross 360 boundary: current = 350, target = 10 -> delta should be +20
        val delta1 = QiblaUtils.getShortestAngleDelta(350f, 10f)
        assertEquals(20f, delta1, 0.001f)

        // Test reverse boundary: current = 10, target = 350 -> delta should be -20
        val delta2 = QiblaUtils.getShortestAngleDelta(10f, 350f)
        assertEquals(-20f, delta2, 0.001f)
    }

    @Test
    fun testCartoDarkTileProvider() {
        val url = URL("https://basemaps.cartocdn.com/rastertiles/dark_all/0/0/0.png")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val responseCode = connection.responseCode
        assertEquals(200, responseCode)
        connection.disconnect()
    }

    @Test
    fun testEsriSatelliteTileProvider() {
        val url = URL("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/0/0/0")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val responseCode = connection.responseCode
        assertEquals(200, responseCode)
        connection.disconnect()
    }

    @Test
    fun testEsriTopographicTileProvider() {
        val url = URL("https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/0/0/0")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val responseCode = connection.responseCode
        assertEquals(200, responseCode)
        connection.disconnect()
    }

    @Test
    fun testEsriReferenceTileProvider() {
        val url = URL("https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/0/0/0")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val responseCode = connection.responseCode
        assertEquals(200, responseCode)
        connection.disconnect()
    }
}
