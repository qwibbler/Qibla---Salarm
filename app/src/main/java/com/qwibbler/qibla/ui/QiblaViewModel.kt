package com.qwibbler.qibla.ui

import android.app.Application
import android.content.Context
import android.location.Location
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.LocationManagerHelper
import com.qwibbler.qibla.data.MapStyleType
import com.qwibbler.qibla.data.OfflineMapItem
import com.qwibbler.qibla.data.OfflineMapState
import com.qwibbler.qibla.data.OfflineMapsManager
import com.qwibbler.qibla.data.QiblaSensorManager
import com.qwibbler.qibla.data.QiblaUtils
import com.qwibbler.qibla.data.RecentLocation
import com.qwibbler.qibla.data.RecentLocationsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre
import org.maplibre.android.log.Logger
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.abs

data class QiblaUiState(
    val isAdvancedMapMode: Boolean = false,
    val isFullScreenMapMode: Boolean = false,
    val selectedMapStyle: MapStyleType = MapStyleType.STANDARD,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val cityName: String? = null,
    val locationMode: String = QiblaUtils.LOCATION_MODE_AUTO,
    val qiblaBearing: Double = 0.0,
    val distanceToKaabaKm: Double = 0.0,
    val deviceAzimuth: Float? = null,
    val animatedNeedleRotation: Float = 0f,
    val animatedCompassBgRotation: Float = 0f,
    val isSensorAvailable: Boolean = true,
    val sensorAccuracy: Int? = null,
    val mapOrientationOffset: Float = 0f,
    val isDetectingLocation: Boolean = false,
    val showLocationSettings: Boolean = false,
    val showCitySearch: Boolean = false,
    val showManualLocationDialog: Boolean = false,
    val showDownloadMapDialog: Boolean = false,
    val recentLocations: List<RecentLocation> = emptyList(),
    val isMapAtCurrentLocation: Boolean = true,
    val hasGpsPermission: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val gpsPermissionWarning: Boolean = false,
    val isInternetEnabled: Boolean = true,
    val isNetworkConnected: Boolean = true,
    val isOfflineMapAvailable: Boolean = false,
    val offlineMaps: List<OfflineMapItem> = emptyList(),
    val themeMode: String = "system",
    val accentColor: String = "darkGreen",
    val languageTag: String = "",
    val showCompassLines: Boolean = true
)

class QiblaViewModel(application: Application) : AndroidViewModel(application) {

    private val locationManagerHelper = LocationManagerHelper(application)
    private val sensorManager = QiblaSensorManager(application)
    private val recentLocationsManager = RecentLocationsManager(application)
    private val offlineMapsManager = OfflineMapsManager(application)

    private val _uiState = MutableStateFlow(QiblaUiState())
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()

    private var currentGpsRequestId = 0

    init {
        val isInternet = QiblaUtils.getUseInternet(application)
        val initialMapStyle = QiblaUtils.getSavedMapStyle(application)
        val initialAdvancedMapMode = QiblaUtils.getSavedAdvancedMapMode(application)
        val initialTheme = QiblaUtils.getSavedTheme(application)
        val initialAccent = QiblaUtils.getSavedAccentColor(application)
        val initialLanguage = QiblaUtils.getSavedLanguage(application)

        val nightMode = when (initialTheme) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)

        try {
            MapLibre.setConnected(isInternet)
            Logger.setVerbosity(Logger.DEBUG)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        setupNetworkMonitoring()
        testTileProviders()
        _uiState.value = _uiState.value.copy(
            isInternetEnabled = isInternet,
            selectedMapStyle = initialMapStyle,
            isAdvancedMapMode = initialAdvancedMapMode,
            themeMode = initialTheme,
            accentColor = initialAccent,
            languageTag = initialLanguage
        )
        checkPermissionsState()
        loadSavedLocation()
        observeSensors()
        offlineMapsManager.setOnMapsUpdatedListener { regions ->
            updateOfflineMapsState(regions)
        }
        loadOfflineMaps()
    }

    private fun setupNetworkMonitoring() {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm != null) {
            val isConnected = checkIsNetworkConnected(cm)
            _uiState.value = _uiState.value.copy(isNetworkConnected = isConnected)

            val networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val connected = checkIsNetworkConnected(cm)
                    _uiState.value = _uiState.value.copy(isNetworkConnected = connected)
                }

                override fun onLost(network: Network) {
                    val connected = checkIsNetworkConnected(cm)
                    _uiState.value = _uiState.value.copy(isNetworkConnected = connected)
                }
            }
            try {
                cm.registerDefaultNetworkCallback(networkCallback)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun checkIsNetworkConnected(cm: ConnectivityManager): Boolean {
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun testTileProviders() {
        viewModelScope.launch(Dispatchers.IO) {
            val urls = mapOf(
                "Carto Dark" to "https://basemaps.cartocdn.com/rastertiles/dark_all/0/0/0.png",
                "Esri Satellite" to "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/0/0/0",
                "Esri Topographic" to "https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/0/0/0"
            )
            for ((name, urlStr) in urls) {
                try {
                    val url = URL(urlStr)
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000
                    val responseCode = connection.responseCode
                    val contentType = connection.contentType
                    val contentLength = connection.contentLength
                    Log.d(
                        "QiblaTileTest",
                        "Provider [$name]: URL=$urlStr -> ResponseCode=$responseCode, ContentType=$contentType, ContentLength=$contentLength"
                    )
                    connection.disconnect()
                } catch (e: Exception) {
                    Log.e(
                        "QiblaTileTest",
                        "Provider [$name]: URL=$urlStr -> FAILED with exception",
                        e
                    )
                }
            }
        }
    }

    fun setMapStyle(style: MapStyleType) {
        QiblaUtils.saveMapStyle(getApplication(), style)
        _uiState.value = _uiState.value.copy(selectedMapStyle = style)
    }

    fun cycleMapStyle() {
        val current = _uiState.value.selectedMapStyle
        val entries = MapStyleType.entries
        val nextIndex = (entries.indexOf(current) + 1) % entries.size
        val nextStyle = entries[nextIndex]
        setMapStyle(nextStyle)
    }

    private fun isMapAvailableForLocation(
        lat: Double?,
        lon: Double?,
        maps: List<OfflineMapItem>
    ): Boolean {
        if (lat == null || lon == null) return false
        return maps.any { item ->
            item.state == OfflineMapState.COMPLETED &&
                    item.centerLat != null && item.centerLon != null &&
                    abs(item.centerLat - lat) < 0.15 &&
                    abs(item.centerLon - lon) < 0.15
        }
    }

    private fun updateOfflineMapsState(regions: List<OfflineMapItem>) {
        val lat = _uiState.value.latitude
        val lon = _uiState.value.longitude
        val available = isMapAvailableForLocation(lat, lon, regions)
        _uiState.value = _uiState.value.copy(
            offlineMaps = regions,
            isOfflineMapAvailable = available
        )
    }

    fun checkPermissionsState() {
        val hasPermission = locationManagerHelper.hasLocationPermission()
        val mode = _uiState.value.locationMode
        val isGpsOn = hasPermission && mode == QiblaUtils.LOCATION_MODE_AUTO
        _uiState.value = _uiState.value.copy(
            hasGpsPermission = hasPermission,
            isGpsEnabled = isGpsOn,
            gpsPermissionWarning = if (hasPermission) false else _uiState.value.gpsPermissionWarning
        )
    }

    fun toggleInternetUsage(enable: Boolean) {
        QiblaUtils.saveUseInternet(getApplication(), enable)
        _uiState.value = _uiState.value.copy(isInternetEnabled = enable)
        try {
            MapLibre.setConnected(enable)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun onPermissionGranted() {
        checkPermissionsState()
        _uiState.value = _uiState.value.copy(gpsPermissionWarning = false)
        if (_uiState.value.locationMode == QiblaUtils.LOCATION_MODE_AUTO ||
            _uiState.value.latitude == null ||
            _uiState.value.longitude == null
        ) {
            refreshLocationFromGps(force = false)
        }
    }

    private fun observeSensors() {
        viewModelScope.launch {
            sensorManager.isSensorAvailable.collect { available ->
                _uiState.value = _uiState.value.copy(isSensorAvailable = available)
            }
        }

        viewModelScope.launch {
            sensorManager.sensorAccuracy.collect { accuracy ->
                _uiState.value = _uiState.value.copy(sensorAccuracy = accuracy)
            }
        }

        viewModelScope.launch {
            sensorManager.azimuth.collect { azimuth ->
                if (azimuth != null) {
                    if (!_uiState.value.isAdvancedMapMode) {
                        val currentNeedle = _uiState.value.animatedNeedleRotation
                        val qibla = _uiState.value.qiblaBearing.toFloat()
                        val targetNeedleRotation = qibla - azimuth
                        val deltaNeedle =
                            QiblaUtils.getShortestAngleDelta(currentNeedle, targetNeedleRotation)

                        val currentBg = _uiState.value.animatedCompassBgRotation
                        val targetBgRotation = -azimuth
                        val deltaBg = QiblaUtils.getShortestAngleDelta(currentBg, targetBgRotation)

                        _uiState.value = _uiState.value.copy(
                            deviceAzimuth = azimuth,
                            animatedNeedleRotation = currentNeedle + deltaNeedle,
                            animatedCompassBgRotation = currentBg + deltaBg
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            deviceAzimuth = azimuth
                        )
                    }
                }
            }
        }
    }

    fun startSensorListening() {
        sensorManager.startListening()
    }

    fun stopSensorListening() {
        sensorManager.stopListening()
    }

    private fun loadSavedLocation() {
        val context = getApplication<Application>()
        val saved = QiblaUtils.getSavedCoordinates(context)
        val cityName = QiblaUtils.getSavedCityName(context)
        val mode = QiblaUtils.getLocationMode(context)

        if (saved != null) {
            updateLocationState(saved.first, saved.second, cityName, mode)
            if (mode == QiblaUtils.LOCATION_MODE_AUTO && locationManagerHelper.hasLocationPermission()) {
                refreshLocationFromGps(force = false)
            }
        } else {
            if (locationManagerHelper.hasLocationPermission()) {
                refreshLocationFromGps(force = false)
            }
        }
        refreshRecentLocations()
    }

    fun refreshLocationFromGps(force: Boolean = true) {
        val hasPermission = locationManagerHelper.hasLocationPermission()
        if (!hasPermission) {
            checkPermissionsState()
            if (force) {
                _uiState.value = _uiState.value.copy(
                    gpsPermissionWarning = true
                )
            }
            return
        }

        if (!force && _uiState.value.locationMode == QiblaUtils.LOCATION_MODE_MANUAL &&
            _uiState.value.latitude != null && _uiState.value.longitude != null
        ) {
            return
        }

        val requestId = ++currentGpsRequestId
        _uiState.value = _uiState.value.copy(gpsPermissionWarning = false)

        // Immediately update state with last known location if available so user gets instant feedback
        val lastKnown = locationManagerHelper.getLastKnownLocation()
        if (lastKnown != null) {
            onGpsLocationRetrieved(lastKnown)
        }

        _uiState.value = _uiState.value.copy(isDetectingLocation = true)
        locationManagerHelper.requestSingleUpdate { location ->
            _uiState.value = _uiState.value.copy(isDetectingLocation = false)
            if (requestId == currentGpsRequestId && location != null) {
                if (force || _uiState.value.locationMode != QiblaUtils.LOCATION_MODE_MANUAL) {
                    onGpsLocationRetrieved(location)
                }
            }
        }
    }

    private fun onGpsLocationRetrieved(location: Location) {
        val gpsCityName = getApplication<Application>().getString(R.string.gps_location)
        updateLocationState(
            location.latitude,
            location.longitude,
            gpsCityName,
            QiblaUtils.LOCATION_MODE_AUTO
        )
        saveLocationToPrefs(
            location.latitude,
            location.longitude,
            gpsCityName,
            QiblaUtils.LOCATION_MODE_AUTO
        )
    }

    fun setManualLocation(latitude: Double, longitude: Double, cityName: String?) {
        currentGpsRequestId++
        _uiState.value = _uiState.value.copy(gpsPermissionWarning = false)
        updateLocationState(latitude, longitude, cityName, QiblaUtils.LOCATION_MODE_MANUAL)
        saveLocationToPrefs(latitude, longitude, cityName, QiblaUtils.LOCATION_MODE_MANUAL)
        val name = cityName ?: String.format(Locale.getDefault(), "%.2f, %.2f", latitude, longitude)
        recentLocationsManager.addRecentLocation(RecentLocation(name, latitude, longitude))
        refreshRecentLocations()
    }

    fun updateMapCenterCoordinates(latitude: Double, longitude: Double) {
        val bearing = QiblaUtils.calculateQiblaBearing(latitude, longitude)
        val distance = QiblaUtils.calculateDistanceToKaabaKm(latitude, longitude)
        val azimuth = _uiState.value.deviceAzimuth ?: 0f

        val currentLat = _uiState.value.latitude
        val currentLon = _uiState.value.longitude
        val isAtCurrent = if (currentLat != null && currentLon != null) {
            QiblaUtils.calculateDistanceMeters(latitude, longitude, currentLat, currentLon) < 15.0
        } else {
            true
        }

        val targetNeedle = if (_uiState.value.isAdvancedMapMode) {
            -_uiState.value.mapOrientationOffset + bearing.toFloat()
        } else {
            bearing.toFloat() - azimuth
        }
        val currentNeedle = _uiState.value.animatedNeedleRotation
        val deltaNeedle = QiblaUtils.getShortestAngleDelta(currentNeedle, targetNeedle)

        _uiState.value = _uiState.value.copy(
            qiblaBearing = bearing,
            distanceToKaabaKm = distance,
            animatedNeedleRotation = currentNeedle + deltaNeedle,
            isMapAtCurrentLocation = isAtCurrent
        )
    }

    fun returnToCurrentLocation() {
        _uiState.value = _uiState.value.copy(isMapAtCurrentLocation = true)
    }

    private fun updateLocationState(lat: Double, lon: Double, city: String?, mode: String) {
        val bearing = QiblaUtils.calculateQiblaBearing(lat, lon)
        val distance = QiblaUtils.calculateDistanceToKaabaKm(lat, lon)
        val azimuth = _uiState.value.deviceAzimuth ?: 0f

        val targetNeedle = if (_uiState.value.isAdvancedMapMode) {
            -_uiState.value.mapOrientationOffset + bearing.toFloat()
        } else {
            bearing.toFloat() - azimuth
        }
        val currentNeedle = _uiState.value.animatedNeedleRotation
        val deltaNeedle = QiblaUtils.getShortestAngleDelta(currentNeedle, targetNeedle)

        val available = isMapAvailableForLocation(lat, lon, _uiState.value.offlineMaps)

        _uiState.value = _uiState.value.copy(
            latitude = lat,
            longitude = lon,
            cityName = city,
            locationMode = mode,
            qiblaBearing = bearing,
            distanceToKaabaKm = distance,
            animatedNeedleRotation = currentNeedle + deltaNeedle,
            isOfflineMapAvailable = available
        )
    }

    private fun saveLocationToPrefs(lat: Double, lon: Double, city: String?, mode: String) {
        QiblaUtils.saveLocation(getApplication(), lat, lon, city, mode)
    }

    fun refreshRecentLocations() {
        _uiState.value = _uiState.value.copy(
            recentLocations = recentLocationsManager.getRecentLocations()
        )
    }

    fun toggleAdvancedMapMode() {
        val newMode = !_uiState.value.isAdvancedMapMode
        QiblaUtils.saveAdvancedMapMode(getApplication(), newMode)
        val bearing = _uiState.value.qiblaBearing.toFloat()
        val azimuth = _uiState.value.deviceAzimuth ?: 0f

        val targetBg = if (newMode) -_uiState.value.mapOrientationOffset else -azimuth
        val currentBg = _uiState.value.animatedCompassBgRotation
        val deltaBg = QiblaUtils.getShortestAngleDelta(currentBg, targetBg)

        val targetNeedle =
            if (newMode) -_uiState.value.mapOrientationOffset + bearing else bearing - azimuth
        val currentNeedle = _uiState.value.animatedNeedleRotation
        val deltaNeedle = QiblaUtils.getShortestAngleDelta(currentNeedle, targetNeedle)

        _uiState.value = _uiState.value.copy(
            isAdvancedMapMode = newMode,
            animatedCompassBgRotation = currentBg + deltaBg,
            animatedNeedleRotation = currentNeedle + deltaNeedle,
            isFullScreenMapMode = if (!newMode) false else _uiState.value.isFullScreenMapMode
        )
    }

    fun toggleFullScreenMapMode() {
        val newMode = !_uiState.value.isFullScreenMapMode
        _uiState.value = _uiState.value.copy(isFullScreenMapMode = newMode)
    }

    fun toggleCompassLines() {
        val newMode = !_uiState.value.showCompassLines
        _uiState.value = _uiState.value.copy(showCompassLines = newMode)
    }

    fun clearRecentLocations() {
        recentLocationsManager.clearRecentLocations()
        refreshRecentLocations()
    }

    fun setMapOrientationOffset(offset: Float) {
        val clamped = offset.coerceIn(-180f, 180f)
        val bearing = _uiState.value.qiblaBearing.toFloat()
        val bgRotation = -clamped
        val needleRotation = -clamped + bearing
        val currentBg = _uiState.value.animatedCompassBgRotation
        val deltaBg = QiblaUtils.getShortestAngleDelta(currentBg, bgRotation)
        val currentNeedle = _uiState.value.animatedNeedleRotation
        val deltaNeedle = QiblaUtils.getShortestAngleDelta(currentNeedle, needleRotation)

        _uiState.value = _uiState.value.copy(
            mapOrientationOffset = clamped,
            animatedCompassBgRotation = currentBg + deltaBg,
            animatedNeedleRotation = currentNeedle + deltaNeedle
        )
    }

    fun loadOfflineMaps() {
        offlineMapsManager.fetchOfflineRegions { regions ->
            updateOfflineMapsState(regions)
        }
    }

    fun downloadMapForLocation(lat: Double, lon: Double, name: String) {
        offlineMapsManager.downloadMapArea(name = name, centerLat = lat, centerLon = lon)
    }

    fun pauseOfflineMap(item: OfflineMapItem) {
        offlineMapsManager.pauseDownload(item)
    }

    fun resumeOfflineMap(item: OfflineMapItem) {
        offlineMapsManager.resumeDownload(item)
    }

    fun cancelOrDeleteOfflineMap(item: OfflineMapItem) {
        offlineMapsManager.cancelOrDeleteRegion(item)
    }

    fun deleteOfflineMap(item: OfflineMapItem) {
        offlineMapsManager.cancelOrDeleteRegion(item)
    }

    fun setThemeMode(theme: String) {
        QiblaUtils.saveTheme(getApplication(), theme)
        _uiState.value = _uiState.value.copy(themeMode = theme)
        val nightMode = when (theme) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    fun setAccentColor(accent: String) {
        QiblaUtils.saveAccentColor(getApplication(), accent)
        _uiState.value = _uiState.value.copy(accentColor = accent)
    }

    fun setLanguage(lang: String) {
        QiblaUtils.saveLanguage(getApplication(), lang)
        _uiState.value = _uiState.value.copy(languageTag = lang)
        val locales = if (lang.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(lang)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun setShowLocationSettings(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLocationSettings = show)
        if (show) {
            checkPermissionsState()
            loadOfflineMaps()
        }
    }

    fun setShowCitySearch(show: Boolean) {
        _uiState.value = _uiState.value.copy(showCitySearch = show)
    }

    fun setShowManualLocationDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showManualLocationDialog = show)
    }

    fun setShowDownloadMapDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showDownloadMapDialog = show)
    }
}
