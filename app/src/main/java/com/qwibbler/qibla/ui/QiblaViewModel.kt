package com.qwibbler.qibla.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qwibbler.qibla.data.LocationManagerHelper
import com.qwibbler.qibla.data.NominatimClient
import com.qwibbler.qibla.data.QiblaSensorManager
import com.qwibbler.qibla.data.QiblaUtils
import com.qwibbler.qibla.data.RecentLocation
import com.qwibbler.qibla.data.RecentLocationsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QiblaUiState(
    val isAdvancedMapMode: Boolean = false,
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
    val recentLocations: List<RecentLocation> = emptyList()
)

class QiblaViewModel(application: Application) : AndroidViewModel(application) {

    private val locationManagerHelper = LocationManagerHelper(application)
    private val sensorManager = QiblaSensorManager(application)
    private val recentLocationsManager = RecentLocationsManager(application)

    private val _uiState = MutableStateFlow(QiblaUiState())
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()

    init {
        loadSavedLocation()
        observeSensors()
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
                    val currentNeedle = _uiState.value.animatedNeedleRotation
                    val qibla = _uiState.value.qiblaBearing.toFloat()
                    val targetNeedleRotation = qibla - azimuth
                    val deltaNeedle = QiblaUtils.getShortestAngleDelta(currentNeedle, targetNeedleRotation)

                    val currentBg = _uiState.value.animatedCompassBgRotation
                    val targetBgRotation = -azimuth
                    val deltaBg = QiblaUtils.getShortestAngleDelta(currentBg, targetBgRotation)

                    _uiState.value = _uiState.value.copy(
                        deviceAzimuth = azimuth,
                        animatedNeedleRotation = currentNeedle + deltaNeedle,
                        animatedCompassBgRotation = currentBg + deltaBg
                    )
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
        } else {
            refreshLocationFromGps()
        }
        refreshRecentLocations()
    }

    fun refreshLocationFromGps() {
        _uiState.value = _uiState.value.copy(isDetectingLocation = true)
        locationManagerHelper.requestSingleUpdate { location ->
            _uiState.value = _uiState.value.copy(isDetectingLocation = false)
            if (location != null) {
                onGpsLocationRetrieved(location)
            }
        }
    }

    private fun onGpsLocationRetrieved(location: Location) {
        viewModelScope.launch {
            val city = NominatimClient.reverseGeocode(location.latitude, location.longitude)
            updateLocationState(location.latitude, location.longitude, city, QiblaUtils.LOCATION_MODE_AUTO)
            saveLocationToPrefs(location.latitude, location.longitude, city, QiblaUtils.LOCATION_MODE_AUTO)
        }
    }

    fun setManualLocation(latitude: Double, longitude: Double, cityName: String?) {
        updateLocationState(latitude, longitude, cityName, QiblaUtils.LOCATION_MODE_MANUAL)
        saveLocationToPrefs(latitude, longitude, cityName, QiblaUtils.LOCATION_MODE_MANUAL)
        val name = cityName ?: String.format("%.2f, %.2f", latitude, longitude)
        recentLocationsManager.addRecentLocation(RecentLocation(name, latitude, longitude))
        refreshRecentLocations()
    }

    fun updateMapCenterCoordinates(latitude: Double, longitude: Double) {
        val bearing = QiblaUtils.calculateQiblaBearing(latitude, longitude)
        val distance = QiblaUtils.calculateDistanceToKaabaKm(latitude, longitude)
        _uiState.value = _uiState.value.copy(
            qiblaBearing = bearing,
            distanceToKaabaKm = distance
        )
    }

    private fun updateLocationState(lat: Double, lon: Double, city: String?, mode: String) {
        val bearing = QiblaUtils.calculateQiblaBearing(lat, lon)
        val distance = QiblaUtils.calculateDistanceToKaabaKm(lat, lon)

        _uiState.value = _uiState.value.copy(
            latitude = lat,
            longitude = lon,
            cityName = city,
            locationMode = mode,
            qiblaBearing = bearing,
            distanceToKaabaKm = distance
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
        _uiState.value = _uiState.value.copy(isAdvancedMapMode = !_uiState.value.isAdvancedMapMode)
    }

    fun setMapOrientationOffset(offset: Float) {
        _uiState.value = _uiState.value.copy(mapOrientationOffset = offset)
    }

    fun setShowLocationSettings(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLocationSettings = show)
    }

    fun setShowCitySearch(show: Boolean) {
        _uiState.value = _uiState.value.copy(showCitySearch = show)
    }

    fun setShowManualLocationDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showManualLocationDialog = show)
    }
}
