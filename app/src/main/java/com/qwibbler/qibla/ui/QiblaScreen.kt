package com.qwibbler.qibla.ui

import android.content.Context
import android.content.res.Configuration
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.qwibbler.qibla.R
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    uiState: QiblaUiState,
    onToggleMapMode: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onSetMapOrientationOffset: (Float) -> Unit = {}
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
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings)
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
                .swipeUpFromBottomToOpenSettings(onOpenSettings = onOpenLocationSettings)
        ) {
            if (uiState.latitude == null || uiState.longitude == null) {
                NoLocationStateView(
                    onRequestPermission = onRequestLocationPermission,
                    onOpenLocationSettings = onOpenLocationSettings
                )
            } else {
                MainCompassContent(
                    uiState = uiState,
                    onToggleMapMode = onToggleMapMode,
                    onReturnToCurrentLocation = onReturnToCurrentLocation,
                    onMapCenterChanged = onMapCenterChanged,
                    onSetMapOrientationOffset = onSetMapOrientationOffset
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .width(48.dp)
                    .height(4.dp)
                    .clickable { onOpenLocationSettings() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            ) {}
        }
    }
}

fun Modifier.swipeUpFromBottomToOpenSettings(
    swipeThreshold: Float = 70f,
    onOpenSettings: () -> Unit
): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val down = awaitFirstDown(requireUnconsumed = false)
            val initialY = down.position.y
            val containerHeight = size.height
            val isBottomRegion = initialY >= containerHeight * 0.70f

            var totalDragX = 0f
            var totalDragY = 0f
            val pointerId = down.id
            var tracking = true

            while (tracking) {
                val event = awaitPointerEvent()
                val pointerChange = event.changes.find { it.id == pointerId }
                if (pointerChange == null || !pointerChange.pressed) {
                    tracking = false
                    if (isBottomRegion && totalDragY < -swipeThreshold && abs(totalDragY) > abs(
                            totalDragX
                        )
                    ) {
                        onOpenSettings()
                    }
                } else {
                    val dragAmountX = pointerChange.position.x - pointerChange.previousPosition.x
                    val dragAmountY = pointerChange.position.y - pointerChange.previousPosition.y
                    totalDragX += dragAmountX
                    totalDragY += dragAmountY
                    if (isBottomRegion && totalDragY < -10f && abs(totalDragY) > abs(totalDragX)) {
                        pointerChange.consume()
                    }
                }
            }
        }
    }
}

fun Modifier.swipeToSwitchMode(
    swipeThreshold: Float = 80f,
    onToggle: () -> Unit
): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val down = awaitFirstDown(requireUnconsumed = false)
            var totalDrag = 0f
            val pointerId = down.id
            val initialX = down.position.x
            var tracking = true

            while (tracking) {
                val event = awaitPointerEvent()
                val pointerChange = event.changes.find { it.id == pointerId }
                if (pointerChange == null || !pointerChange.pressed) {
                    tracking = false
                    if (abs(totalDrag) > swipeThreshold) {
                        onToggle()
                    }
                } else {
                    val dragAmount = pointerChange.position.x - pointerChange.previousPosition.x
                    totalDrag += dragAmount
                    if (abs(pointerChange.position.x - initialX) > 10f) {
                        pointerChange.consume()
                    }
                }
            }
        }
    }
}

@Composable
fun MainCompassContent(
    uiState: QiblaUiState,
    onToggleMapMode: () -> Unit,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onSetMapOrientationOffset: (Float) -> Unit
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

    var currentMarker by remember { mutableStateOf<Marker?>(null) }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (uiState.isAdvancedMapMode) mapView.onStart()
                Lifecycle.Event.ON_RESUME -> if (uiState.isAdvancedMapMode) mapView.onResume()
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

    LaunchedEffect(uiState.isAdvancedMapMode) {
        if (uiState.isAdvancedMapMode) {
            mapView.onStart()
            mapView.onResume()
            mapView.requestLayout()
            mapView.invalidate()
            mapView.getMapAsync { map ->
                map.triggerRepaint()
            }
        } else {
            mapView.onPause()
            mapView.onStop()
        }
    }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            map.uiSettings.isRotateGesturesEnabled = false
            map.uiSettings.isTiltGesturesEnabled = false
            map.uiSettings.isZoomGesturesEnabled = true
            map.uiSettings.isDoubleTapGesturesEnabled = true
            map.uiSettings.isCompassEnabled = false
            map.uiSettings.isLogoEnabled = false
            map.uiSettings.isAttributionEnabled = false
            map.uiSettings.isScrollGesturesEnabled = true

            map.setStyle(
                Style.Builder()
                    .fromUri("https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json")
            ) { _ ->
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(initialLat, initialLon))
                    .zoom(17.0)
                    .bearing(uiState.mapOrientationOffset.toDouble())
                    .build()

                currentMarker = addMarkerSafely(map, initialLat, initialLon, context)
            }

            map.addOnCameraMoveListener {
                val target = map.cameraPosition.target
                if (target != null) {
                    onMapCenterChanged(target.latitude, target.longitude)
                }
            }
        }
    }

    LaunchedEffect(uiState.latitude, uiState.longitude) {
        val lat = uiState.latitude
        val lon = uiState.longitude
        if (lat != null && lon != null) {
            mapView.getMapAsync { map ->
                currentMarker?.remove()
                currentMarker = addMarkerSafely(map, lat, lon, context)
                map.animateCamera(
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(LatLng(lat, lon))
                            .zoom(17.0)
                            .bearing(uiState.mapOrientationOffset.toDouble())
                            .build()
                    ),
                    1000
                )
            }
        }
    }

    LaunchedEffect(uiState.mapOrientationOffset) {
        mapView.getMapAsync { map ->
            if (abs(map.cameraPosition.bearing - uiState.mapOrientationOffset.toDouble()) > 0.01) {
                val newPos = CameraPosition.Builder(map.cameraPosition)
                    .bearing(uiState.mapOrientationOffset.toDouble())
                    .build()
                map.moveCamera(CameraUpdateFactory.newCameraPosition(newPos))
            }
        }
    }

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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = uiState.isAdvancedMapMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300))
                            .togetherWith(fadeOut(animationSpec = tween(300)))
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f),
                    label = "LandscapeCompassTransition"
                ) { isAdvanced ->
                    if (isAdvanced) {
                        CompassMapWidget(
                            uiState = uiState,
                            mapView = mapView,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CompassWidget(
                            uiState = uiState,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                AnimatedContent(
                    targetState = uiState.isAdvancedMapMode,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(300)) { height -> if (targetState) height else -height } + fadeIn(
                            animationSpec = tween(300)
                        ))
                            .togetherWith(
                                slideOutVertically(animationSpec = tween(300)) { height -> if (targetState) -height else height } + fadeOut(
                                    animationSpec = tween(300)
                                )
                            )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "LandscapeBannerTransition"
                ) { isAdvanced ->
                    if (isAdvanced) {
                        MapTipBanner(
                            uiState = uiState,
                            modifier = Modifier.swipeToSwitchMode(onToggle = onToggleMapMode)
                        )
                    } else {
                        StatsBanner(
                            uiState = uiState,
                            modifier = Modifier.swipeToSwitchMode(onToggle = onToggleMapMode)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier
                        .height(16.dp)
                        .swipeToSwitchMode(onToggle = onToggleMapMode)
                )

                AnimatedContent(
                    targetState = uiState.isAdvancedMapMode,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(300)) { height -> if (targetState) height else -height } + fadeIn(
                            animationSpec = tween(300)
                        ))
                            .togetherWith(
                                slideOutVertically(animationSpec = tween(300)) { height -> if (targetState) -height else height } + fadeOut(
                                    animationSpec = tween(300)
                                )
                            )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "LandscapeFooterTransition"
                ) { isAdvanced ->
                    if (isAdvanced) {
                        AdvancedControlsPanel(
                            mapView = mapView,
                            orientationAngle = uiState.mapOrientationOffset,
                            onSetOrientation = onSetMapOrientationOffset,
                            isMapAtCurrentLocation = uiState.isMapAtCurrentLocation,
                            latitude = uiState.latitude,
                            longitude = uiState.longitude,
                            onReturnToCurrentLocation = onReturnToCurrentLocation
                        )
                    } else {
                        BottomInfoSection(uiState = uiState)
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = uiState.isAdvancedMapMode,
                transitionSpec = {
                    (slideInVertically(animationSpec = tween(300)) { height -> if (targetState) height else -height } + fadeIn(
                        animationSpec = tween(300)
                    ))
                        .togetherWith(
                            slideOutVertically(animationSpec = tween(300)) { height -> if (targetState) -height else height } + fadeOut(
                                animationSpec = tween(300)
                            )
                        )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                label = "PortraitBannerTransition"
            ) { isAdvanced ->
                if (isAdvanced) {
                    MapTipBanner(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .swipeToSwitchMode(onToggle = onToggleMapMode)
                    )
                } else {
                    StatsBanner(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .swipeToSwitchMode(onToggle = onToggleMapMode)
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth()
                    .swipeToSwitchMode(onToggle = onToggleMapMode)
            )

            AnimatedContent(
                targetState = uiState.isAdvancedMapMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300))
                        .togetherWith(fadeOut(animationSpec = tween(300)))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                label = "PortraitCompassTransition"
            ) { isAdvanced ->
                if (isAdvanced) {
                    CompassMapWidget(
                        uiState = uiState,
                        mapView = mapView,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CompassWidget(
                        uiState = uiState,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth()
                    .swipeToSwitchMode(onToggle = onToggleMapMode)
            )

            AnimatedContent(
                targetState = uiState.isAdvancedMapMode,
                transitionSpec = {
                    (slideInVertically(animationSpec = tween(300)) { height -> if (targetState) height else -height } + fadeIn(
                        animationSpec = tween(300)
                    ))
                        .togetherWith(
                            slideOutVertically(animationSpec = tween(300)) { height -> if (targetState) -height else height } + fadeOut(
                                animationSpec = tween(300)
                            )
                        )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "PortraitFooterTransition"
            ) { isAdvanced ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAdvanced) {
                        AdvancedControlsPanel(
                            mapView = mapView,
                            orientationAngle = uiState.mapOrientationOffset,
                            onSetOrientation = onSetMapOrientationOffset,
                            isMapAtCurrentLocation = uiState.isMapAtCurrentLocation,
                            latitude = uiState.latitude,
                            longitude = uiState.longitude,
                            onReturnToCurrentLocation = onReturnToCurrentLocation
                        )
                    } else {
                        BottomInfoSection(uiState = uiState)
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .swipeToSwitchMode(onToggle = onToggleMapMode)
            )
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                val azimuthStr =
                    uiState.deviceAzimuth?.let { String.format(Locale.getDefault(), "%.1f°", it) }
                        ?: "---"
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
    val animatedBgRotation by animateFloatAsState(
        targetValue = uiState.animatedCompassBgRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BgRotation"
    )
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = uiState.animatedNeedleRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "NeedleRotation"
    )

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
                .rotate(animatedBgRotation),
            contentScale = ContentScale.Fit
        )

        // Rotated Qibla Pointer Needle Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(animatedNeedleRotation),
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
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> Pair(
                    R.string.qibla_accuracy_high,
                    false
                )

                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> Pair(
                    R.string.qibla_accuracy_medium,
                    false
                )

                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> Pair(R.string.qibla_accuracy_low, true)
                SensorManager.SENSOR_STATUS_UNRELIABLE -> Pair(
                    R.string.qibla_accuracy_unreliable,
                    true
                )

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
fun CompassMapWidget(
    uiState: QiblaUiState,
    mapView: MapView,
    modifier: Modifier = Modifier
) {
    val animatedBgRotation by animateFloatAsState(
        targetValue = uiState.animatedCompassBgRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BgRotation"
    )
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = uiState.animatedNeedleRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "NeedleRotation"
    )

    Box(
        modifier = modifier.padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Bottom Layer: Rotated Compass Rose Dial Background
        Image(
            painter = painterResource(id = R.drawable.compass_bg),
            contentDescription = "Compass Background",
            modifier = Modifier
                .fillMaxSize()
                .rotate(animatedBgRotation),
            contentScale = ContentScale.Fit
        )

        // 2. Middle Layer: Rotated Qibla Pointer Needle Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(animatedNeedleRotation),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.qibla_needle),
                contentDescription = "Qibla Needle Pointer",
                modifier = Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                contentScale = ContentScale.Fit
            )
            Image(
                painter = painterResource(id = R.drawable.qibla_kaaba),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        // 3. Top Layer: Interactive Map Card Frame (Sized to 68% of compass inner circle)
        Card(
            shape = CircleShape,
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxSize(0.6f)
                .aspectRatio(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                QiblaGridOverlayCanvas(
                    modifier = Modifier.fillMaxSize()
                )

                if (!uiState.isInternetEnabled && !uiState.isOfflineMapAvailable) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.offline_map_needed_warning),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedControlsPanel(
    mapView: MapView,
    orientationAngle: Float,
    onSetOrientation: (Float) -> Unit,
    modifier: Modifier = Modifier,
    isMapAtCurrentLocation: Boolean = true,
    latitude: Double? = null,
    longitude: Double? = null,
    onReturnToCurrentLocation: () -> Unit = {}
) {
    var textValue by remember(orientationAngle) {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.0f",
                orientationAngle
            )
        )
    }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Control buttons row: [Zoom Out] [Rotate CCW] [Angle Text] [Rotate CW] [Zoom In] [My Location]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(
                onClick = {
                    mapView.getMapAsync { map ->
                        map.animateCamera(CameraUpdateFactory.zoomOut())
                    }
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_zoom_out),
                    contentDescription = "Zoom Out",
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedIconButton(
                onClick = {
                    val newAngle = (orientationAngle - 1f).coerceIn(-180f, 180f)
                    onSetOrientation(newAngle)
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rotate_ccw),
                    contentDescription = "Rotate CCW",
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = textValue,
                onValueChange = { newValue ->
                    textValue = newValue
                    val parsed = newValue.toFloatOrNull()
                    if (parsed != null) {
                        onSetOrientation(parsed.coerceIn(-180f, 180f))
                    }
                },
                modifier = Modifier
                    .width(72.dp)
                    .height(48.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() }
                ),
                suffix = { Text("°", fontSize = 13.sp) }
            )

            OutlinedIconButton(
                onClick = {
                    val newAngle = (orientationAngle + 1f).coerceIn(-180f, 180f)
                    onSetOrientation(newAngle)
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rotate_cw),
                    contentDescription = "Rotate CW",
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedIconButton(
                onClick = {
                    mapView.getMapAsync { map ->
                        map.animateCamera(CameraUpdateFactory.zoomIn())
                    }
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_zoom_in),
                    contentDescription = "Zoom In",
                    modifier = Modifier.size(20.dp)
                )
            }

            if (!isMapAtCurrentLocation) {
                OutlinedIconButton(
                    onClick = {
                        if (latitude != null && longitude != null) {
                            mapView.getMapAsync { map ->
                                map.animateCamera(
                                    CameraUpdateFactory.newCameraPosition(
                                        CameraPosition.Builder()
                                            .target(LatLng(latitude, longitude))
                                            .zoom(17.0)
                                            .bearing(orientationAngle.toDouble())
                                            .build()
                                    ),
                                    1000
                                )
                            }
                            onReturnToCurrentLocation()
                        }
                    },
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_my_location),
                        contentDescription = stringResource(R.string.qibla_return_to_location),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val markers = listOf(-180f, -135f, -90f, -45f, 0f, 45f, 90f, 135f, 180f)
        val sliderPadding = 20.dp

        Slider(
            value = orientationAngle,
            onValueChange = { newValue ->
                val snapped = snapToMarkers(newValue, markers, threshold = 2f)
                onSetOrientation(snapped)
            },
            valueRange = -180f..180f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sliderPadding)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sliderPadding),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            markers.forEach { angle ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSetOrientation(angle) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${angle.toInt()}°",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (angle == 0f) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

fun snapToMarkers(value: Float, markers: List<Float>, threshold: Float = 4f): Float {
    for (marker in markers) {
        if (abs(value - marker) <= threshold) {
            return marker
        }
    }
    return value
}

@Composable
fun MapTipBanner(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    val isWarning = !uiState.isInternetEnabled && !uiState.isOfflineMapAvailable
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isWarning) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.qibla_bearing_format, uiState.qiblaBearing),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isWarning)
                    stringResource(R.string.offline_map_needed_warning)
                else
                    stringResource(R.string.qibla_map_tip),
                style = MaterialTheme.typography.bodySmall,
                color = if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QiblaGridOverlayCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) / 2f

        clipPath(Path().apply { addOval(Rect(center = Offset(cx, cy), radius = radius)) }) {
            val step = 40.dp.toPx()
            val majorStrokeWidth = 0.75.dp.toPx()
            val minorStrokeWidth = 0.5.dp.toPx()
            val majorColor = Color.Black.copy(alpha = 0.75f)
            val minorColor = Color.Black.copy(alpha = 0.5f)

            var offset = step
            while (offset < radius) {
                drawLine(
                    color = minorColor,
                    start = Offset(cx - offset, 0f),
                    end = Offset(cx - offset, height),
                    strokeWidth = minorStrokeWidth
                )
                drawLine(
                    color = minorColor,
                    start = Offset(cx + offset, 0f),
                    end = Offset(cx + offset, height),
                    strokeWidth = minorStrokeWidth
                )

                drawLine(
                    color = minorColor,
                    start = Offset(0f, cy - offset),
                    end = Offset(width, cy - offset),
                    strokeWidth = minorStrokeWidth
                )
                drawLine(
                    color = minorColor,
                    start = Offset(0f, cy + offset),
                    end = Offset(width, cy + offset),
                    strokeWidth = minorStrokeWidth
                )

                offset += step
            }

            drawLine(
                color = majorColor,
                start = Offset(cx, 0f),
                end = Offset(cx, height),
                strokeWidth = majorStrokeWidth
            )
            drawLine(
                color = majorColor,
                start = Offset(0f, cy),
                end = Offset(width, cy),
                strokeWidth = majorStrokeWidth
            )
        }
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
            Text(stringResource(R.string.settings))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StandardCompassViewPreview() {
    MaterialTheme {
        StatsBanner(
            uiState = QiblaUiState(
                latitude = 21.422487,
                longitude = 39.826206,
                qiblaBearing = 260.5,
                deviceAzimuth = 239.4f,
                distanceToKaabaKm = 3601.0
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdvancedMapViewPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MapTipBanner(
                uiState = QiblaUiState(qiblaBearing = 260.5),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.compass_bg),
                    contentDescription = "Compass Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

/**
 * MapLibre SDK 13 core marker and icon factory APIs are deprecated in favor of the optional
 * Annotation Plugin. Since this app only requires a single static user location marker,
 * adding the annotation plugin dependency is unnecessary complexity.
 */
@Suppress("DEPRECATION")
private fun addMarkerSafely(
    map: MapLibreMap,
    lat: Double,
    lon: Double,
    context: Context
): Marker? {
    try {
        val iconFactory = IconFactory.getInstance(context)
        val userIcon = iconFactory.fromResource(R.drawable.ic_map_user_location)
        return map.addMarker(
            MarkerOptions()
                .position(LatLng(lat, lon))
                .icon(userIcon)
        )
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}
