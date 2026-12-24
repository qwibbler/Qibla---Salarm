package com.qwibbler.qibla.ui

import android.content.res.Configuration
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.qwibbler.qibla.R
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    uiState: QiblaUiState,
    onToggleMapMode: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onRequestLocationPermission: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (!uiState.cityName.isNullOrEmpty()) {
                            Text(
                                text = uiState.cityName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onToggleMapMode) {
                        Icon(
                            imageVector = if (uiState.isAdvancedMapMode) Icons.Default.CompassCalibration else Icons.Default.Map,
                            contentDescription = stringResource(if (uiState.isAdvancedMapMode) R.string.qibla_mode_standard else R.string.qibla_mode_advanced)
                        )
                    }
                    IconButton(onClick = onOpenLocationSettings) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = stringResource(R.string.label_set_location)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.latitude == null || uiState.longitude == null) {
                NoLocationStateView(
                    onRequestPermission = onRequestLocationPermission,
                    onOpenLocationSettings = onOpenLocationSettings
                )
            } else if (uiState.isAdvancedMapMode) {
                AdvancedMapView(
                    uiState = uiState,
                    onReturnToCurrentLocation = onReturnToCurrentLocation,
                    onMapCenterChanged = onMapCenterChanged
                )
            } else {
                StandardCompassView(uiState = uiState)
            }
        }
    }
}

@Composable
fun StandardCompassView(uiState: QiblaUiState) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side: Compass
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                CompassWidget(
                    uiState = uiState,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                )
            }

            // Right side: Everything else
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                StatsBanner(uiState = uiState)
                Spacer(modifier = Modifier.height(16.dp))
                BottomInfoSection(uiState = uiState)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            StatsBanner(uiState = uiState)
            CompassWidget(
                uiState = uiState,
                modifier = Modifier.size(320.dp)
            )
            BottomInfoSection(uiState = uiState)
        }
    }
}

@Composable
fun StatsBanner(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.qibla_bearing_format, uiState.qiblaBearing),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Qibla Direction",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            VerticalDivider(modifier = Modifier.height(36.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val azimuthStr = uiState.deviceAzimuth?.let { String.format("%.1f°", it) } ?: "---"
                Text(
                    text = azimuthStr,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Device Heading",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun CompassWidget(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Rotated Compass Rose Dial Background
        Image(
            painter = painterResource(id = R.drawable.compass_bg),
            contentDescription = "Compass Background",
            modifier = Modifier
                .fillMaxSize()
                .rotate(uiState.animatedCompassBgRotation),
            contentScale = ContentScale.Fit
        )

        // Rotated Qibla Pointer Needle Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(uiState.animatedNeedleRotation),
            contentAlignment = Alignment.Center
        ) {
            // Needle pointer body (theme colored)
            Image(
                painter = painterResource(id = R.drawable.qibla_needle),
                contentDescription = "Qibla Needle Pointer",
                modifier = Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                contentScale = ContentScale.Fit
            )

            // Kaaba icon on the needle (black)
            Image(
                painter = painterResource(id = R.drawable.qibla_kaaba),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun BottomInfoSection(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.distance_to_kaaba, uiState.distanceToKaabaKm),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (!uiState.isSensorAvailable) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.qibla_sensors_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            val (labelRes, isTooLow) = when (uiState.sensorAccuracy) {
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> Pair(R.string.qibla_accuracy_high, false)
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> Pair(R.string.qibla_accuracy_medium, false)
                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> Pair(R.string.qibla_accuracy_low, true)
                SensorManager.SENSOR_STATUS_UNRELIABLE -> Pair(R.string.qibla_accuracy_unreliable, true)
                else -> Pair(R.string.qibla_accuracy_unreliable, true)
            }

            val accuracyLabel = stringResource(labelRes)
            val accuracyText = if (isTooLow) {
                stringResource(R.string.qibla_accuracy_with_calibration, accuracyLabel)
            } else {
                stringResource(R.string.qibla_accuracy_format, accuracyLabel)
            }

            Text(
                text = accuracyText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AdvancedMapView(
    uiState: QiblaUiState,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val initialLat = uiState.latitude ?: 21.422487
    val initialLon = uiState.longitude ?: 39.826206

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            map.setStyle(
                Style.Builder()
                    .fromUri("https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json")
            ) { _ ->
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(initialLat, initialLon))
                    .zoom(15.0)
                    .bearing(uiState.mapOrientationOffset.toDouble())
                    .build()
            }
            map.addOnCameraMoveListener {
                val target = map.cameraPosition.target
                if (target != null) {
                    onMapCenterChanged(target.latitude, target.longitude)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Circular / Full-screen MapLibre Container with Crosshair Overlay
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize()
            )

            // Crosshairs Grid Overlay View drawn over map center
            QiblaGridOverlayCanvas(
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top info card showing dynamic Qibla bearing from Map Center
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(
                    alpha = 0.9f
                )
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.qibla_bearing_format, uiState.qiblaBearing),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.qibla_map_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Floating Action Buttons for Location & Zoom
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    mapView.getMapAsync { map ->
                        map.animateCamera(CameraUpdateFactory.zoomIn())
                    }
                },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom In")
            }

            FloatingActionButton(
                onClick = {
                    mapView.getMapAsync { map ->
                        map.animateCamera(CameraUpdateFactory.zoomOut())
                    }
                },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
            }

            FloatingActionButton(
                onClick = {
                    onReturnToCurrentLocation()
                    if (uiState.latitude != null && uiState.longitude != null) {
                        mapView.getMapAsync { map ->
                            map.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    LatLng(uiState.latitude, uiState.longitude),
                                    16.0
                                )
                            )
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = stringResource(R.string.qibla_return_to_location)
                )
            }
        }
    }
}

@Composable
fun QiblaGridOverlayCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.4f

        // Draw outer crosshair circle
        drawCircle(
            color = Color.Red.copy(alpha = 0.6f),
            radius = radius,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw inner target dot
        drawCircle(
            color = Color.Red,
            radius = 6.dp.toPx(),
            center = center
        )

        // Vertical crosshair line
        drawLine(
            color = Color.Red.copy(alpha = 0.7f),
            start = Offset(center.x, center.y - radius * 1.2f),
            end = Offset(center.x, center.y + radius * 1.2f),
            strokeWidth = 2.dp.toPx()
        )

        // Horizontal crosshair line
        drawLine(
            color = Color.Red.copy(alpha = 0.7f),
            start = Offset(center.x - radius * 1.2f, center.y),
            end = Offset(center.x + radius * 1.2f, center.y),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun NoLocationStateView(
    onRequestPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.LocationOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.qibla_location_not_set),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onRequestPermission) {
            Text(stringResource(R.string.qibla_precise_location_action_enable))
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(onClick = onOpenLocationSettings) {
            Text(stringResource(R.string.label_set_location))
        }
    }
}
