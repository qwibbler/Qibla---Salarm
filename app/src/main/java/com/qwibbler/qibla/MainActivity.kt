package com.qwibbler.qibla

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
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

class MainActivity : AppCompatActivity() {

    private val viewModel: QiblaViewModel by viewModels()

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.any { it.value }
        if (granted) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.checkPermissionsState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize MapLibre Native SDK for Android
        MapLibre.getInstance(applicationContext)

        enableEdgeToEdge()

        requestLocationPermissions()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val darkTheme = when (uiState.themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            QiblaTheme(
                darkTheme = darkTheme,
                accentColorKey = uiState.accentColor
            ) {

                QiblaScreen(
                    uiState = uiState,
                    onToggleMapMode = { viewModel.toggleAdvancedMapMode() },
                    onToggleFullScreen = { viewModel.toggleFullScreenMapMode() },
                    onToggleCompassLines = { viewModel.toggleCompassLines() },
                    onOpenLocationSettings = { viewModel.setShowLocationSettings(true) },
                    onReturnToCurrentLocation = { viewModel.returnToCurrentLocation() },
                    onMapCenterChanged = { lat, lon ->
                        viewModel.updateMapCenterCoordinates(
                            lat,
                            lon
                        )
                    },
                    onRequestLocationPermission = { requestLocationPermissions() },
                    onSetMapOrientationOffset = { viewModel.setMapOrientationOffset(it) },
                    onSelectMapStyle = { viewModel.setMapStyle(it) },
                    onCycleMapStyle = { viewModel.cycleMapStyle() }
                )

                if (uiState.showLocationSettings) {
                    QiblaSettingsDialog(
                        cityName = uiState.cityName,
                        recentLocations = uiState.recentLocations,
                        hasGpsPermission = uiState.hasGpsPermission,
                        gpsPermissionWarning = uiState.gpsPermissionWarning,
                        isInternetEnabled = uiState.isInternetEnabled,
                        isNetworkConnected = uiState.isNetworkConnected,
                        offlineMaps = uiState.offlineMaps,
                        themeMode = uiState.themeMode,
                        accentColor = uiState.accentColor,
                        languageTag = uiState.languageTag,
                        onDismissRequest = { viewModel.setShowLocationSettings(false) },
                        onUseCurrentLocation = {
                            requestLocationPermissions()
                            viewModel.refreshLocationFromGps(force = true)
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
                        onOpenLocationPermissions = {
                            openLocationPermissionsSettings()
                        },
                        onToggleInternet = { enable ->
                            viewModel.toggleInternetUsage(enable)
                        },
                        onSelectTheme = { theme ->
                            viewModel.setThemeMode(theme)
                        },
                        onSelectAccent = { accent ->
                            viewModel.setAccentColor(accent)
                        },
                        onSelectLanguage = { lang ->
                            viewModel.setLanguage(lang)
                        }
                    )
                }

                if (uiState.showDownloadMapDialog) {
                    DownloadMapDialog(
                        currentLatitude = uiState.latitude,
                        currentLongitude = uiState.longitude,
                        currentCityName = uiState.cityName,
                        hasGpsPermission = uiState.hasGpsPermission,
                        locationMode = uiState.locationMode,
                        recentLocations = uiState.recentLocations,
                        offlineMaps = uiState.offlineMaps,
                        isInternetEnabled = uiState.isInternetEnabled,
                        isNetworkConnected = uiState.isNetworkConnected,
                        languageTag = uiState.languageTag,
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
                        },
                        onToggleInternet = { enable ->
                            viewModel.toggleInternetUsage(enable)
                        }
                    )
                }

                if (uiState.showCitySearch) {
                    CitySearchDialog(
                        isInternetEnabled = uiState.isInternetEnabled,
                        isNetworkConnected = uiState.isNetworkConnected,
                        languageTag = uiState.languageTag,
                        onDismissRequest = { viewModel.setShowCitySearch(false) },
                        onCitySelected = { lat, lon, city ->
                            viewModel.setManualLocation(lat, lon, city)
                            viewModel.setShowCitySearch(false)
                        },
                        onToggleInternet = { enable ->
                            viewModel.toggleInternetUsage(enable)
                        }
                    )
                }

                if (uiState.showManualLocationDialog) {
                    ManualLocationDialog(
                        initialLatitude = uiState.latitude,
                        initialLongitude = uiState.longitude,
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

    private fun openLocationPermissionsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
