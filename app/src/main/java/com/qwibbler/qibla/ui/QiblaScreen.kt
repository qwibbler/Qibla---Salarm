package com.qwibbler.qibla.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.SensorManager
import android.util.Log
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Satellite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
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
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.MapStyleType
import com.qwibbler.qibla.ui.components.buttons.QiblaOutlinedButton
import com.qwibbler.qibla.ui.theme.QiblaSpacing
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.BackgroundLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.geojson.Point
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    uiState: QiblaUiState,
    onToggleMapMode: () -> Unit,
    onToggleFullScreen: () -> Unit = {},
    onToggleCompassLines: () -> Unit = {},
    onOpenLocationSettings: () -> Unit,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onSetMapOrientationOffset: (Float) -> Unit = {},
    onSelectMapStyle: (MapStyleType) -> Unit = {},
    onCycleMapStyle: () -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            if (!isLandscape) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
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
                                contentDescription = stringResource(if (uiState.isAdvancedMapMode) R.string.qibla_mode_standard else R.string.qibla_mode_advanced),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onOpenLocationSettings) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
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
                    onToggleFullScreen = onToggleFullScreen,
                    onToggleCompassLines = onToggleCompassLines,
                    onOpenLocationSettings = onOpenLocationSettings,
                    onReturnToCurrentLocation = onReturnToCurrentLocation,
                    onMapCenterChanged = onMapCenterChanged,
                    onSetMapOrientationOffset = onSetMapOrientationOffset,
                    onSelectMapStyle = onSelectMapStyle,
                    onCycleMapStyle = onCycleMapStyle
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
    onToggleFullScreen: () -> Unit = {},
    onToggleCompassLines: () -> Unit = {},
    onOpenLocationSettings: () -> Unit,
    onReturnToCurrentLocation: () -> Unit,
    onMapCenterChanged: (latitude: Double, longitude: Double) -> Unit,
    onSetMapOrientationOffset: (Float) -> Unit,
    onSelectMapStyle: (MapStyleType) -> Unit = {},
    onCycleMapStyle: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val initialLat = uiState.latitude ?: 21.422487
    val initialLon = uiState.longitude ?: 39.826206

    var showMapStyleDialog by remember { mutableStateOf(false) }

    val mapView = remember {
        MapView(context).apply {
            layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
            onCreate(null)
        }
    }

    var isMapInitialized by remember { mutableStateOf(false) }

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

    LaunchedEffect(uiState.isFullScreenMapMode) {
        mapView.requestLayout()
        mapView.invalidate()
        mapView.getMapAsync { map ->
            map.triggerRepaint()
        }
    }

    LaunchedEffect(uiState.isAdvancedMapMode) {
        if (uiState.isAdvancedMapMode) {
            mapView.requestLayout()
            mapView.invalidate()
            mapView.getMapAsync { map ->
                map.triggerRepaint()
            }
        }
    }

    LaunchedEffect(mapView, uiState.selectedMapStyle) {
        mapView.getMapAsync { map ->
            map.uiSettings.isRotateGesturesEnabled = false
            map.uiSettings.isTiltGesturesEnabled = false
            map.uiSettings.isZoomGesturesEnabled = true
            map.uiSettings.isDoubleTapGesturesEnabled = true
            map.uiSettings.isCompassEnabled = false
            map.uiSettings.isLogoEnabled = false
            map.uiSettings.isAttributionEnabled = false
            map.uiSettings.isScrollGesturesEnabled = true

            Log.d("QiblaMapDiag", "Loading map style type: ${uiState.selectedMapStyle}")
            val builder = when (uiState.selectedMapStyle) {
                MapStyleType.STANDARD -> Style.Builder()
                    .fromUri("https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json")

                MapStyleType.DARK -> Style.Builder()
                    .fromUri("https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json")

                MapStyleType.SATELLITE -> Style.Builder()
                    .withSource(
                        RasterSource(
                            "esri-satellite",
                            TileSet(
                                "2.1.0",
                                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
                            ),
                            256
                        )
                    )
                    .withLayer(
                        BackgroundLayer("bg").withProperties(
                            PropertyFactory.backgroundColor(
                                "#111111"
                            )
                        )
                    )
                    .withLayer(RasterLayer("esri-satellite-layer", "esri-satellite"))

                MapStyleType.TOPOGRAPHIC -> Style.Builder()
                    .withSource(
                        RasterSource(
                            "esri-topo",
                            TileSet(
                                "2.1.0",
                                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/{z}/{y}/{x}"
                            ),
                            256
                        )
                    )
                    .withLayer(
                        BackgroundLayer("bg").withProperties(
                            PropertyFactory.backgroundColor(
                                "#f0f0f0"
                            )
                        )
                    )
                    .withLayer(RasterLayer("esri-topo-layer", "esri-topo"))

                MapStyleType.HYBRID -> Style.Builder()
                    .withSource(
                        RasterSource(
                            "esri-satellite",
                            TileSet(
                                "2.1.0",
                                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
                            ),
                            256
                        )
                    )
                    .withSource(
                        RasterSource(
                            "esri-reference",
                            TileSet(
                                "2.1.0",
                                "https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/{z}/{y}/{x}"
                            ),
                            256
                        )
                    )
                    .withLayer(
                        BackgroundLayer("bg").withProperties(
                            PropertyFactory.backgroundColor(
                                "#111111"
                            )
                        )
                    )
                    .withLayer(RasterLayer("esri-satellite-layer", "esri-satellite"))
                    .withLayer(RasterLayer("esri-reference-layer", "esri-reference"))


            }

            map.setStyle(builder) { style ->
                Log.d(
                    "QiblaMapDiag",
                    "Style.OnStyleLoaded callback invoked for style: ${uiState.selectedMapStyle}"
                )
                val layers = style.layers
                val sources = style.sources
                Log.d(
                    "QiblaMapDiag",
                    "Loaded style layers count: ${layers.size}, sources count: ${sources.size}"
                )
                layers.forEach { layer ->
                    Log.d(
                        "QiblaMapDiag",
                        "Layer ID: ${layer.id}, type: ${layer.javaClass.simpleName}, minzoom: ${layer.minZoom}, maxzoom: ${layer.maxZoom}"
                    )
                }
                sources.forEach { source ->
                    Log.d(
                        "QiblaMapDiag",
                        "Source ID: ${source.id}, type: ${source.javaClass.simpleName}"
                    )
                }

                if (!isMapInitialized) {
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(initialLat, initialLon))
                        .zoom(17.0)
                        .bearing(uiState.mapOrientationOffset.toDouble())
                        .build()
                    isMapInitialized = true
                    map.addOnCameraMoveListener {
                        val target = map.cameraPosition.target
                        if (target != null) {
                            onMapCenterChanged(target.latitude, target.longitude)
                        }
                    }
                }

                val lat = uiState.latitude
                val lon = uiState.longitude
                updateLocationMarker(style, lat, lon, context)
            }
        }
    }

    LaunchedEffect(uiState.latitude, uiState.longitude) {
        val lat = uiState.latitude
        val lon = uiState.longitude
        mapView.getMapAsync { map ->
            map.style?.let { style ->
                updateLocationMarker(style, lat, lon, context)
            }
            if (lat != null && lon != null) {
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

    if (showMapStyleDialog) {
        MapStyleSelectionDialog(
            selectedStyle = uiState.selectedMapStyle,
            onSelectStyle = { style ->
                onSelectMapStyle(style)
                showMapStyleDialog = false
            },
            onDismissRequest = { showMapStyleDialog = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!uiState.cityName.isNullOrEmpty()) {
                                Text(
                                    text = uiState.cityName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = onToggleMapMode) {
                                Icon(
                                    imageVector = if (uiState.isAdvancedMapMode) Icons.Default.CompassCalibration else Icons.Default.Map,
                                    contentDescription = stringResource(if (uiState.isAdvancedMapMode) R.string.qibla_mode_standard else R.string.qibla_mode_advanced),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = onOpenLocationSettings) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.settings),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = uiState.isAdvancedMapMode,
                        transitionSpec = {
                            (slideInVertically(animationSpec = tween(700)) { height -> if (targetState) height else -height } + fadeIn(
                                animationSpec = tween(700)
                            ))
                                .togetherWith(
                                    slideOutVertically(animationSpec = tween(700)) { height -> if (targetState) -height else height } + fadeOut(
                                        animationSpec = tween(700)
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

                    AnimatedContent(
                        targetState = uiState.isAdvancedMapMode,
                        transitionSpec = {
                            (slideInVertically(animationSpec = tween(700)) { height -> if (targetState) height else -height } + fadeIn(
                                animationSpec = tween(700)
                            ))
                                .togetherWith(
                                    slideOutVertically(animationSpec = tween(700)) { height -> if (targetState) -height else height } + fadeOut(
                                        animationSpec = tween(700)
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
                                selectedMapStyle = uiState.selectedMapStyle,
                                onSetOrientation = onSetMapOrientationOffset,
                                onCycleMapStyle = onCycleMapStyle,
                                onOpenMapStyleDialog = { showMapStyleDialog = true },
                                isMapAtCurrentLocation = uiState.isMapAtCurrentLocation,
                                latitude = uiState.latitude,
                                longitude = uiState.longitude,
                                onReturnToCurrentLocation = onReturnToCurrentLocation,
                                uiState = uiState,
                                onToggleFullScreen = onToggleFullScreen,
                                onToggleCompassLines = onToggleCompassLines
                            )
                        } else {
                            BottomInfoSection(uiState = uiState)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = uiState.isAdvancedMapMode,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(700))
                                .togetherWith(fadeOut(animationSpec = tween(700)))
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "LandscapeCompassTransition"
                    ) { isAdvanced ->
                        if (isAdvanced) {
                            CompassMapWidget(
                                uiState = uiState,
                                mapView = mapView,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .fullScreenOverlayWhenEnabled(uiState.isFullScreenMapMode)
                            )
                        } else {
                            CompassWidget(
                                uiState = uiState,
                                modifier = Modifier.fillMaxSize()
                            )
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
                        (slideInVertically(animationSpec = tween(700)) { height -> if (targetState) height else -height } + fadeIn(
                            animationSpec = tween(700)
                        ))
                            .togetherWith(
                                slideOutVertically(animationSpec = tween(700)) { height -> if (targetState) -height else height } + fadeOut(
                                    animationSpec = tween(700)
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
                        .height(16.dp)
                        .fillMaxWidth()
                        .swipeToSwitchMode(onToggle = onToggleMapMode)
                )

                AnimatedContent(
                    targetState = uiState.isAdvancedMapMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(700))
                            .togetherWith(fadeOut(animationSpec = tween(700)))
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
                            modifier = Modifier
                                .fillMaxSize()
                                .fullScreenOverlayWhenEnabled(uiState.isFullScreenMapMode)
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
                        .height(16.dp)
                        .fillMaxWidth()
                        .swipeToSwitchMode(onToggle = onToggleMapMode)
                )

                AnimatedContent(
                    targetState = uiState.isAdvancedMapMode,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(700)) { height -> if (targetState) height else -height } + fadeIn(
                            animationSpec = tween(700)
                        ))
                            .togetherWith(
                                slideOutVertically(animationSpec = tween(700)) { height -> if (targetState) -height else height } + fadeOut(
                                    animationSpec = tween(700)
                                )
                            )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "PortraitFooterTransition"
                ) { isAdvanced ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAdvanced) {
                            AdvancedControlsPanel(
                                mapView = mapView,
                                orientationAngle = uiState.mapOrientationOffset,
                                selectedMapStyle = uiState.selectedMapStyle,
                                onSetOrientation = onSetMapOrientationOffset,
                                onCycleMapStyle = onCycleMapStyle,
                                onOpenMapStyleDialog = { showMapStyleDialog = true },
                                isMapAtCurrentLocation = uiState.isMapAtCurrentLocation,
                                latitude = uiState.latitude,
                                longitude = uiState.longitude,
                                onReturnToCurrentLocation = onReturnToCurrentLocation,
                                uiState = uiState,
                                onToggleFullScreen = onToggleFullScreen,
                                onToggleCompassLines = onToggleCompassLines
                            )
                        } else {
                            BottomInfoSection(uiState = uiState)
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .height(24.dp)
                        .fillMaxWidth()
                        .swipeToSwitchMode(onToggle = onToggleMapMode)
                )
            }
        }
    }
}

fun Modifier.fullScreenOverlayWhenEnabled(isFullScreen: Boolean): Modifier =
    this.layout { measurable, constraints ->
        if (isFullScreen) {
            val placeable = measurable.measure(
                constraints.copy(
                    minWidth = constraints.maxWidth,
                    maxWidth = constraints.maxWidth,
                    minHeight = constraints.maxHeight,
                    maxHeight = constraints.maxHeight
                )
            )
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeable.placeRelative(0, 0)
            }
        } else {
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.placeRelative(0, 0)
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
                .padding(horizontal = QiblaSpacing.normal, vertical = QiblaSpacing.medium),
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
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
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

    val fullscreenProgress by animateFloatAsState(
        targetValue = if (uiState.isFullScreenMapMode) 1f else 0f,
        animationSpec = tween(durationMillis = 1400),
        label = "FullscreenProgress"
    )

    val compassLinesProgress by animateFloatAsState(
        targetValue = if (uiState.showCompassLines) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "CompassLinesProgress"
    )

    val mapSizeFraction = 0.6f + 0.4f * fullscreenProgress
    val cornerPercent = ((1f - fullscreenProgress) * 50f).toInt().coerceIn(0, 50)
    val cardShape = RoundedCornerShape(percent = cornerPercent)
    val cardElevation = 6.dp * (1f - fullscreenProgress)
    val cardPadding = 8.dp * (1f - fullscreenProgress)

    Box(
        modifier = modifier.padding(cardPadding),
        contentAlignment = Alignment.Center
    ) {
        val bgAlpha by animateFloatAsState(
            targetValue = if (uiState.isFullScreenMapMode) 0f else 1f,
            animationSpec = tween(1400),
            label = "BgAlpha"
        )
        if (bgAlpha > 0.01f) {
            Image(
                painter = painterResource(id = R.drawable.compass_bg),
                contentDescription = "Compass Background",
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedBgRotation)
                    .alpha(bgAlpha),
                contentScale = ContentScale.Fit
            )
        }

        // ----------------------------------------------------
        // LAYER 1: UNDER-CARD NEEDLE (Visible only at t = 0 / Phase 1)
        // ----------------------------------------------------
        val underCardAlpha = (1f - fullscreenProgress * 4f).coerceIn(0f, 1f)
        if (underCardAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedNeedleRotation)
                    .alpha(underCardAlpha),
                contentAlignment = Alignment.Center
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.qibla_needle),
                        contentDescription = "Qibla Needle Pointer Under",
                        modifier = Modifier.fillMaxSize(),
                        colorFilter = ColorFilter.tint(primaryColor),
                        contentScale = ContentScale.Fit
                    )
                    Image(
                        painter = painterResource(id = R.drawable.qibla_kaaba),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        // ----------------------------------------------------
        // CARD (Map View)
        // ----------------------------------------------------
        val cardModifier = Modifier.fillMaxSize(mapSizeFraction)
        Card(
            shape = cardShape,
            elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
            modifier = cardModifier
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                QiblaGridOverlayCanvas(
                    modifier = Modifier.fillMaxSize(),
                    isFullScreen = uiState.isFullScreenMapMode,
                    rotationAngle = animatedBgRotation,
                    fullscreenProgress = fullscreenProgress,
                    compassLinesProgress = compassLinesProgress
                )

                val canLoadOnlineMap = uiState.isInternetEnabled && uiState.isNetworkConnected
                if (!canLoadOnlineMap && !uiState.isOfflineMapAvailable) {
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
                            val warningText = if (!uiState.isNetworkConnected) {
                                stringResource(R.string.no_internet_warning)
                            } else if (!uiState.isInternetEnabled) {
                                stringResource(R.string.enable_internet_to_download)
                            } else {
                                stringResource(R.string.offline_map_needed_warning)
                            }
                            Text(
                                text = warningText,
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

        // ----------------------------------------------------
        // LAYER 2: OVER-CARD NEEDLE & QIBLA LINE (Visible on top during Phase 2 & 3)
        // ----------------------------------------------------
        if (fullscreenProgress > 0.001f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedNeedleRotation)
                    .drawWithContent {
                        val progress = fullscreenProgress
                        if (progress < 0.99f) {
                            val cardWidth = size.width * mapSizeFraction
                            val cardHeight = size.height * mapSizeFraction
                            val hideWidth = cardWidth * (1f - progress)
                            val hideHeight = cardHeight * (1f - progress)
                            val hLeft = (size.width - hideWidth) / 2f
                            val hTop = (size.height - hideHeight) / 2f
                            val hideRect = Rect(hLeft, hTop, hLeft + hideWidth, hTop + hideHeight)
                            val cornerRadius = (cardWidth / 2f) * cornerPercent / 50f
                            val hideCornerRadius = cornerRadius * (1f - progress)

                            if (hideWidth > 1f) {
                                val hidePath = Path().apply {
                                    addRoundRect(
                                        RoundRect(
                                            hideRect,
                                            CornerRadius(hideCornerRadius, hideCornerRadius)
                                        )
                                    )
                                }
                                drawContext.canvas.save()
                                drawContext.canvas.clipPath(hidePath, clipOp = ClipOp.Difference)
                                drawContent()
                                drawContext.canvas.restore()
                            } else {
                                drawContent()
                            }
                        } else {
                            drawContent()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    val canvasScale = minOf(size.width / 3800f, size.height / 3800f)
                    val offsetX = (size.width - 3800f * canvasScale) / 2f
                    val offsetY = (size.height - 3800f * canvasScale) / 2f

                    fun transform(x: Float, y: Float): Offset {
                        val pivotX = 1900f
                        val pivotY = 3341.5f
                        val scaleX = 0.8f
                        val scaleY = 0.6f
                        val translateY = -1441.5f

                        val x1 = (x - pivotX) * scaleX + pivotX
                        val y1 = (y - pivotY) * scaleY + pivotY + translateY
                        return Offset(x1 * canvasScale + offsetX, y1 * canvasScale + offsetY)
                    }

                    // 1. Qibla Line connecting circle center to needle base
                    val scale = 1.0f - 0.75f * fullscreenProgress
                    val p1x = 1900f
                    val p1y = 158.6f // Tip

                    val p3x = 1900f
                    val p3y = 3341.5f
                    val p3xCurr = p1x + (p3x - p1x) * scale
                    val p3yCurr = p1y + (p3y - p1y) * scale
                    val pt3 = transform(p3xCurr, p3yCurr)

                    val lineStart = Offset(cx, cy)
                    val lineStrokeWidth = 1.5.dp.toPx()
                    val lineColor = Color.Black.copy(alpha = 0.75f)

                    drawLine(
                        color = lineColor,
                        start = lineStart,
                        end = pt3,
                        strokeWidth = lineStrokeWidth
                    )

                    // 2. Morphing Needle Path
                    val p2x = 1500.2f
                    val p2y = 3641.4f
                    val p2xCurr = p1x + (p2x - p1x) * scale
                    val p2yCurr = p1y + (p2y - p1y) * scale

                    val p4x = 2299.8f
                    val p4y = 3641.4f
                    val p4xCurr = p1x + (p4x - p1x) * scale
                    val p4yCurr = p1y + (p4y - p1y) * scale

                    val pt1 = transform(p1x, p1y)
                    val pt2 = transform(p2xCurr, p2yCurr)
                    val pt4 = transform(p4xCurr, p4yCurr)

                    val needlePath = Path().apply {
                        moveTo(pt1.x, pt1.y)
                        lineTo(pt2.x, pt2.y)
                        lineTo(pt3.x, pt3.y)
                        lineTo(pt4.x, pt4.y)
                        close()
                    }

                    drawPath(needlePath, color = primaryColor)
                }

                // Kaaba icon fading out as needle morphs
                val kaabaAlpha = (1f - fullscreenProgress * 2f).coerceIn(0f, 1f)
                if (kaabaAlpha > 0.01f) {
                    Image(
                        painter = painterResource(id = R.drawable.qibla_kaaba),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(kaabaAlpha),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdvancedControlsPanel(
    mapView: MapView,
    orientationAngle: Float,
    selectedMapStyle: MapStyleType,
    onSetOrientation: (Float) -> Unit,
    onCycleMapStyle: () -> Unit,
    onOpenMapStyleDialog: () -> Unit,
    modifier: Modifier = Modifier,
    isMapAtCurrentLocation: Boolean = true,
    latitude: Double? = null,
    longitude: Double? = null,
    onReturnToCurrentLocation: () -> Unit = {},
    uiState: QiblaUiState = QiblaUiState(),
    onToggleFullScreen: () -> Unit = {},
    onToggleCompassLines: () -> Unit = {}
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
        // Level 1: Upper Control Row (Map Style switcher, Full screen toggle & Return to location)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Map Style Switcher (Level 1: Tap to cycle, hold for dialog)
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Above
                    ),
                    tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_map_style)) } },
                    state = rememberTooltipState()
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(38.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .combinedClickable(
                                onClick = onCycleMapStyle,
                                onLongClick = onOpenMapStyleDialog
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val icon = when (selectedMapStyle) {
                                MapStyleType.STANDARD -> Icons.Default.Map
                                MapStyleType.SATELLITE -> Icons.Default.Satellite
                                MapStyleType.TOPOGRAPHIC -> Icons.Default.Terrain
                                MapStyleType.DARK -> Icons.Default.DarkMode
                                MapStyleType.HYBRID -> Icons.Default.Layers
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = stringResource(R.string.tooltip_map_style),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Full Screen Toggle Button
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Above
                    ),
                    tooltip = { PlainTooltip { Text(stringResource(if (uiState.isFullScreenMapMode) R.string.tooltip_exit_fullscreen else R.string.tooltip_fullscreen)) } },
                    state = rememberTooltipState()
                ) {
                    Surface(
                        onClick = onToggleFullScreen,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isFullScreenMapMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = stringResource(if (uiState.isFullScreenMapMode) R.string.tooltip_exit_fullscreen else R.string.tooltip_fullscreen),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Compass Lines Toggle Button (Visible in Full Screen Mode only)
                if (uiState.isFullScreenMapMode) {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            TooltipAnchorPosition.Above
                        ),
                        tooltip = { PlainTooltip { Text(stringResource(if (uiState.showCompassLines) R.string.tooltip_hide_compass_lines else R.string.tooltip_show_compass_lines)) } },
                        state = rememberTooltipState()
                    ) {
                        Surface(
                            onClick = onToggleCompassLines,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .height(38.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = stringResource(if (uiState.showCompassLines) R.string.tooltip_hide_compass_lines else R.string.tooltip_show_compass_lines),
                                    tint = if (uiState.showCompassLines) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Return to current location button (Level 1: Upper right when map is panned)
            if (!isMapAtCurrentLocation) {
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Above
                    ),
                    tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_my_location)) } },
                    state = rememberTooltipState()
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .height(38.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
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
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_my_location),
                                contentDescription = stringResource(R.string.qibla_return_to_location),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Level 2: Lower Control Row [Zoom Out] [Rotate CCW] [Angle Text] [Rotate CW] [Zoom In]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Zoom Out Button
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_zoom_out)) } },
                state = rememberTooltipState()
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
                        contentDescription = stringResource(R.string.tooltip_zoom_out),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Rotate CCW Button
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_rotate_ccw)) } },
                state = rememberTooltipState()
            ) {
                OutlinedIconButton(
                    onClick = {
                        val newAngle = (orientationAngle - 1f).coerceIn(-180f, 180f)
                        onSetOrientation(newAngle)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_rotate_ccw),
                        contentDescription = stringResource(R.string.tooltip_rotate_ccw),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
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

            // Rotate CW Button
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_rotate_cw)) } },
                state = rememberTooltipState()
            ) {
                OutlinedIconButton(
                    onClick = {
                        val newAngle = (orientationAngle + 1f).coerceIn(-180f, 180f)
                        onSetOrientation(newAngle)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_rotate_cw),
                        contentDescription = stringResource(R.string.tooltip_rotate_cw),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Zoom In Button
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    TooltipAnchorPosition.Above
                ),
                tooltip = { PlainTooltip { Text(stringResource(R.string.tooltip_zoom_in)) } },
                state = rememberTooltipState()
            ) {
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
                        contentDescription = stringResource(R.string.tooltip_zoom_in),
                        tint = MaterialTheme.colorScheme.primary,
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
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            ),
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
    val canLoadOnlineMap = uiState.isInternetEnabled && uiState.isNetworkConnected
    val isWarning = !canLoadOnlineMap && !uiState.isOfflineMapAvailable
    val containerColor =
        if (isWarning) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    val titleColor =
        if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
    val subtitleColor =
        if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = QiblaSpacing.normal, vertical = QiblaSpacing.medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.qibla_bearing_format, uiState.qiblaBearing),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = titleColor
            )
            val warningText = if (!uiState.isNetworkConnected) {
                stringResource(R.string.no_internet_warning)
            } else if (!uiState.isInternetEnabled) {
                stringResource(R.string.enable_internet_to_download)
            } else {
                stringResource(R.string.offline_map_needed_warning)
            }
            Text(
                text = if (isWarning)
                    warningText
                else
                    stringResource(R.string.qibla_map_tip),
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun QiblaGridOverlayCanvas(
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = false,
    rotationAngle: Float = 0f,
    fullscreenProgress: Float = 0f,
    compassLinesProgress: Float = 1f
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) / 2f
        val maxDim = maxOf(width, height) * 2f

        // 1. Stationary Grid Lines (Never rotate, unlabeled)
        val drawStationaryGrid = {
            val step = 40.dp.toPx()
            val majorStrokeWidth = 0.75.dp.toPx()
            val minorStrokeWidth = 0.5.dp.toPx()
            val majorColor = Color.Black.copy(alpha = 0.75f)
            val minorColor = Color.Black.copy(alpha = 0.5f)

            var offset = step
            while (offset < maxDim) {
                drawLine(
                    color = minorColor,
                    start = Offset(cx - offset, -maxDim),
                    end = Offset(cx - offset, maxDim * 2f),
                    strokeWidth = minorStrokeWidth
                )
                drawLine(
                    color = minorColor,
                    start = Offset(cx + offset, -maxDim),
                    end = Offset(cx + offset, maxDim * 2f),
                    strokeWidth = minorStrokeWidth
                )

                drawLine(
                    color = minorColor,
                    start = Offset(-maxDim, cy - offset),
                    end = Offset(maxDim * 2f, cy - offset),
                    strokeWidth = minorStrokeWidth
                )
                drawLine(
                    color = minorColor,
                    start = Offset(-maxDim, cy + offset),
                    end = Offset(maxDim * 2f, cy + offset),
                    strokeWidth = minorStrokeWidth
                )

                offset += step
            }

            drawLine(
                color = majorColor,
                start = Offset(cx, -maxDim),
                end = Offset(cx, maxDim * 2f),
                strokeWidth = majorStrokeWidth
            )
            drawLine(
                color = majorColor,
                start = Offset(-maxDim, cy),
                end = Offset(maxDim * 2f, cy),
                strokeWidth = majorStrokeWidth
            )
        }

        if (!isFullScreen) {
            clipPath(Path().apply { addOval(Rect(center = Offset(cx, cy), radius = radius)) }) {
                drawStationaryGrid()
            }
        } else {
            drawStationaryGrid()
        }

        // 2. Rotating Compass Lines & Labels (Rotated by rotationAngle, growing outward based on fullscreenProgress & compassLinesProgress)
        val effectiveProgress = fullscreenProgress * compassLinesProgress
        if (effectiveProgress > 0.001f) {
            val canvas = drawContext.canvas.nativeCanvas
            val saveId = canvas.save()
            canvas.rotate(rotationAngle, cx, cy)
            try {
                val compassStrokeWidth = 1.0.dp.toPx() // Thicker than major grid lines (0.75.dp)
                val compassColor = Color.Black.copy(alpha = 0.8f)
                val currentLength = maxDim * effectiveProgress

                // N-S line growing outward from center
                drawLine(
                    color = compassColor,
                    start = Offset(cx, cy),
                    end = Offset(cx, cy - currentLength),
                    strokeWidth = compassStrokeWidth
                )
                drawLine(
                    color = compassColor,
                    start = Offset(cx, cy),
                    end = Offset(cx, cy + currentLength),
                    strokeWidth = compassStrokeWidth
                )

                // E-W line growing outward from center
                drawLine(
                    color = compassColor,
                    start = Offset(cx, cy),
                    end = Offset(cx - currentLength, cy),
                    strokeWidth = compassStrokeWidth
                )
                drawLine(
                    color = compassColor,
                    start = Offset(cx, cy),
                    end = Offset(cx + currentLength, cy),
                    strokeWidth = compassStrokeWidth
                )

                // Compass Labels (N, S, W, E), fading in with effectiveProgress ("Leave the labels where they are though")
                if (effectiveProgress > 0.1f) {
                    val labelAlpha = ((effectiveProgress - 0.1f) / 0.9f).coerceIn(0f, 1f)
                    val textPaint = Paint().apply {
                        color = android.graphics.Color.argb((labelAlpha * 255).toInt(), 0, 0, 0)
                        textSize = 32f
                        isAntiAlias = true
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.DEFAULT_BOLD
                    }
                    val labelMargin = 36f
                    val labelRadius = minOf(cx, cy) - labelMargin

                    canvas.drawText("N", cx, cy - labelRadius + 12f, textPaint)
                    canvas.drawText("S", cx, cy + labelRadius + 12f, textPaint)
                    canvas.drawText("W", cx - labelRadius, cy + 10f, textPaint)
                    canvas.drawText("E", cx + labelRadius, cy + 10f, textPaint)
                }
            } finally {
                canvas.restoreToCount(saveId)
            }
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

        QiblaOutlinedButton(
            text = stringResource(R.string.settings),
            onClick = onOpenLocationSettings,
        )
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

private fun updateLocationMarker(
    style: Style,
    lat: Double?,
    lon: Double?,
    context: Context
) {
    val sourceId = "user-location-source"
    val layerId = "user-location-layer"
    val imageId = "user-location-icon"

    if (lat == null || lon == null) {
        val source = style.getSourceAs<GeoJsonSource>(sourceId)
        source?.setGeoJson(Point.fromLngLat(0.0, 0.0))
        return
    }

    if (style.getImage(imageId) == null) {
        try {
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_map_user_location)
            if (drawable != null) {
                val bitmap = createBitmap(
                    drawable.intrinsicWidth.coerceAtLeast(1),
                    drawable.intrinsicHeight.coerceAtLeast(1)
                )
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                style.addImage(imageId, bitmap)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val existingSource = style.getSourceAs<GeoJsonSource>(sourceId)
    if (existingSource != null) {
        existingSource.setGeoJson(Point.fromLngLat(lon, lat))
    } else {
        val source = GeoJsonSource(sourceId, Point.fromLngLat(lon, lat))
        style.addSource(source)
    }

    if (style.getLayer(layerId) == null) {
        val layer = SymbolLayer(layerId, sourceId).withProperties(
            PropertyFactory.iconImage(imageId),
            PropertyFactory.iconAllowOverlap(true),
            PropertyFactory.iconIgnorePlacement(true),
            PropertyFactory.iconAnchor(Property.ICON_ANCHOR_CENTER)
        )
        style.addLayer(layer)
    }
}

@Composable
fun MapStyleSelectionDialog(
    selectedStyle: MapStyleType,
    onSelectStyle: (MapStyleType) -> Unit,
    onDismissRequest: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(R.string.map_style_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapStyleType.entries.forEach { style ->
                    val isSelected = style == selectedStyle
                    Card(
                        onClick = { onSelectStyle(style) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val icon = when (style) {
                                    MapStyleType.STANDARD -> Icons.Default.Map
                                    MapStyleType.SATELLITE -> Icons.Default.Satellite
                                    MapStyleType.TOPOGRAPHIC -> Icons.Default.Terrain
                                    MapStyleType.DARK -> Icons.Default.DarkMode
                                    MapStyleType.HYBRID -> Icons.Default.Layers
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(style.labelResId),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSelected)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
