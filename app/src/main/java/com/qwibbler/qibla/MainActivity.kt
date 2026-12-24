package com.qwibbler.qibla

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.qwibbler.qibla.ui.CitySearchDialog
import com.qwibbler.qibla.ui.DownloadMapDialog
import com.qwibbler.qibla.ui.ManualLocationDialog
import com.qwibbler.qibla.ui.QiblaScreen
import com.qwibbler.qibla.ui.QiblaSettingsDialog
import com.qwibbler.qibla.ui.QiblaViewModel
import com.qwibbler.qibla.ui.theme.QiblaTheme
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {

    private val viewModel: QiblaViewModel by viewModels()

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.any { it.value }
        viewModel.checkPermissionsState()
        if (granted) {
            viewModel.refreshLocationFromGps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize MapLibre Native SDK for Android
        MapLibre.getInstance(applicationContext)

        enableEdgeToEdge()

        requestLocationPermissions()

        setContent {
            QiblaTheme {
                val uiState by viewModel.uiState.collectAsState()

                QiblaScreen(
                    uiState = uiState,
                    onToggleMapMode = { viewModel.toggleAdvancedMapMode() },
                    onOpenLocationSettings = { viewModel.setShowLocationSettings(true) },
                    onReturnToCurrentLocation = { viewModel.returnToCurrentLocation() },
                    onMapCenterChanged = { lat, lon ->
                        viewModel.updateMapCenterCoordinates(
                            lat,
                            lon
                        )
                    },
                    onRequestLocationPermission = { requestLocationPermissions() },
                    onSetMapOrientationOffset = { viewModel.setMapOrientationOffset(it) }
                )

                if (uiState.showLocationSettings) {
                    QiblaSettingsDialog(
                        cityName = uiState.cityName,
                        recentLocations = uiState.recentLocations,
                        hasGpsPermission = uiState.hasGpsPermission,
                        offlineMaps = uiState.offlineMaps,
                        onDismissRequest = { viewModel.setShowLocationSettings(false) },
                        onUseCurrentLocation = {
                            viewModel.setShowLocationSettings(false)
                            requestLocationPermissions()
                            viewModel.refreshLocationFromGps()
                        },
                        onOpenSearchCity = {
                            viewModel.setShowCitySearch(true)
                        },
                        onOpenManualLocation = {
                            viewModel.setShowManualLocationDialog(true)
                        },
                        onSelectRecentLocation = { recent ->
                            viewModel.setManualLocation(
                                recent.latitude,
                                recent.longitude,
                                recent.name
                            )
                        },
                        onClearRecentLocations = {
                            viewModel.clearRecentLocations()
                        },
                        onOpenDownloadMap = {
                            viewModel.setShowDownloadMapDialog(true)
                        },
                        onPauseOfflineMap = { item ->
                            viewModel.pauseOfflineMap(item)
                        },
                        onResumeOfflineMap = { item ->
                            viewModel.resumeOfflineMap(item)
                        },
                        onCancelOfflineMap = { item ->
                            viewModel.cancelOrDeleteOfflineMap(item)
                        },
                        onDeleteOfflineMap = { item ->
                            viewModel.deleteOfflineMap(item)
                        },
                        onRequestLocationPermission = {
                            requestLocationPermissions()
                        }
                    )
                }

                if (uiState.showDownloadMapDialog) {
                    DownloadMapDialog(
                        currentLatitude = uiState.latitude,
                        currentLongitude = uiState.longitude,
                        currentCityName = uiState.cityName,
                        recentLocations = uiState.recentLocations,
                        offlineMaps = uiState.offlineMaps,
                        onDismissRequest = { viewModel.setShowDownloadMapDialog(false) },
                        onDownloadMap = { lat, lon, name ->
                            viewModel.downloadMapForLocation(lat, lon, name)
                        },
                        onPauseDownload = { item ->
                            viewModel.pauseOfflineMap(item)
                        },
                        onResumeDownload = { item ->
                            viewModel.resumeOfflineMap(item)
                        },
                        onCancelDownload = { item ->
                            viewModel.cancelOrDeleteOfflineMap(item)
                        }
                    )
                }

                if (uiState.showCitySearch) {
                    CitySearchDialog(
                        onDismissRequest = { viewModel.setShowCitySearch(false) },
                        onCitySelected = { lat, lon, city ->
                            viewModel.setManualLocation(lat, lon, city)
                            viewModel.setShowCitySearch(false)
                        }
                    )
                }

                if (uiState.showManualLocationDialog) {
                    ManualLocationDialog(
                        onDismissRequest = { viewModel.setShowManualLocationDialog(false) },
                        onSave = { lat, lon ->
                            viewModel.setManualLocation(lat, lon, null)
                            viewModel.setShowManualLocationDialog(false)
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.startSensorListening()
        viewModel.checkPermissionsState()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopSensorListening()
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}
