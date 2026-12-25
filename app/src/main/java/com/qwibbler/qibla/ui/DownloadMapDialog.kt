package com.qwibbler.qibla.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.NominatimClient
import com.qwibbler.qibla.data.OfflineCitiesRepository
import com.qwibbler.qibla.data.OfflineMapItem
import com.qwibbler.qibla.data.OfflineMapState
import com.qwibbler.qibla.data.QiblaUtils
import com.qwibbler.qibla.data.RecentLocation
import com.qwibbler.qibla.data.SearchCityResult
import com.qwibbler.qibla.ui.components.buttons.QiblaOutlinedButton
import com.qwibbler.qibla.ui.components.buttons.QiblaPrimaryButton
import com.qwibbler.qibla.ui.components.cards.QiblaCard
import com.qwibbler.qibla.ui.components.cards.QiblaInteractiveCard
import com.qwibbler.qibla.ui.components.chips.QiblaSuggestionChip
import com.qwibbler.qibla.ui.components.feedback.QiblaLoadingView
import com.qwibbler.qibla.ui.components.inputs.QiblaCoordinateTextField
import com.qwibbler.qibla.ui.components.inputs.QiblaSearchTextField
import com.qwibbler.qibla.ui.theme.QiblaSpacing
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadMapDialog(
    currentLatitude: Double?,
    currentLongitude: Double?,
    currentCityName: String?,
    hasGpsPermission: Boolean = false,
    locationMode: String = "",
    recentLocations: List<RecentLocation>,
    offlineMaps: List<OfflineMapItem>,
    isInternetEnabled: Boolean = true,
    isNetworkConnected: Boolean = true,
    languageTag: String = "",
    onDismissRequest: () -> Unit,
    onDownloadMap: (latitude: Double, longitude: Double, locationName: String) -> Unit,
    onPauseDownload: (OfflineMapItem) -> Unit,
    onResumeDownload: (OfflineMapItem) -> Unit,
    onCancelDownload: (OfflineMapItem) -> Unit,
    onToggleInternet: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember(languageTag) { OfflineCitiesRepository(context) }

    var query by remember { mutableStateOf("") }
    var offlineResults by remember { mutableStateOf(repository.searchCities("")) }

    LaunchedEffect(languageTag, query) {
        offlineResults = repository.searchCities(query)
    }
    var onlineResults by remember { mutableStateOf<List<SearchCityResult>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var hasSearchedOnline by remember { mutableStateOf(false) }

    var showManualInput by remember { mutableStateOf(false) }
    var latText by remember(currentLatitude) { mutableStateOf(currentLatitude?.toString() ?: "") }
    var lonText by remember(currentLongitude) { mutableStateOf(currentLongitude?.toString() ?: "") }
    var coordError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(QiblaSpacing.normal)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(QiblaSpacing.normal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.download_map),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = stringResource(R.string.download_map_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(QiblaSpacing.medium))

                if (!isInternetEnabled) {
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = QiblaSpacing.extraSmall,
                                vertical = 2.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.enable_internet_to_download),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                } else if (!isNetworkConnected) {
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = QiblaSpacing.extraSmall,
                                vertical = 2.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.no_internet_to_download),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                }

                // Current Location Card / GPS Warning Card
                if ((!hasGpsPermission) && (locationMode == QiblaUtils.LOCATION_MODE_AUTO)) {
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = QiblaSpacing.extraSmall,
                                vertical = 2.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.gps_permission_required_download_warning),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                } else if (currentLatitude != null && currentLongitude != null) {
                    val locale = LocalConfiguration.current.locales[0]
                    val isGpsMode = locationMode == QiblaUtils.LOCATION_MODE_AUTO
                    val cardTitle =
                        if (isGpsMode) stringResource(R.string.use_current_location) else stringResource(
                            R.string.salarm_current_location
                        )
                    val locationLabel = currentCityName ?: String.format(
                        locale,
                        "%.2f, %.2f",
                        currentLatitude,
                        currentLongitude
                    )
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = QiblaSpacing.extraSmall,
                                vertical = 2.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = cardTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))

                        CityDownloadItemRow(
                            cityName = locationLabel,
                            latitude = currentLatitude,
                            longitude = currentLongitude,
                            offlineMaps = offlineMaps,
                            isInternetEnabled = isInternetEnabled,
                            isNetworkConnected = isNetworkConnected,
                            onDownloadMap = onDownloadMap,
                            onPauseDownload = onPauseDownload,
                            onResumeDownload = onResumeDownload,
                            onCancelDownload = onCancelDownload
                        )
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                }

                // Recent Locations chips if available
                if (recentLocations.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.recent_locations),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(QiblaSpacing.small - 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentLocations) { recent ->
                            val matched = findMatchingOfflineMap(
                                offlineMaps,
                                recent.name,
                                recent.latitude,
                                recent.longitude
                            )
                            val canAction = isInternetEnabled && isNetworkConnected
                            val isActionEnabled =
                                if (matched == null || matched.state == OfflineMapState.PAUSED || matched.state == OfflineMapState.ERROR) canAction else true
                            val chipText =
                                if (matched != null && (matched.state == OfflineMapState.DOWNLOADING || matched.state == OfflineMapState.PAUSED)) {
                                    "${recent.name} (${matched.progressPercent.toInt()}%)"
                                } else {
                                    recent.name
                                }
                            val iconVector = when {
                                matched == null -> Icons.Default.Download
                                matched.state == OfflineMapState.DOWNLOADING -> Icons.Default.PauseCircle
                                matched.state == OfflineMapState.PAUSED -> Icons.Default.PlayArrow
                                matched.state == OfflineMapState.COMPLETED -> Icons.Default.CheckCircle
                                else -> Icons.Default.Refresh
                            }
                            QiblaSuggestionChip(
                                text = chipText,
                                onClick = {
                                    if (matched == null) {
                                        if (canAction) {
                                            onDownloadMap(
                                                recent.latitude,
                                                recent.longitude,
                                                recent.name
                                            )
                                        }
                                    } else {
                                        when (matched.state) {
                                            OfflineMapState.DOWNLOADING -> onPauseDownload(matched)
                                            OfflineMapState.PAUSED, OfflineMapState.ERROR -> if (canAction) onResumeDownload(
                                                matched
                                            )

                                            OfflineMapState.COMPLETED -> {}
                                        }
                                    }
                                },
                                enabled = isActionEnabled,
                                icon = iconVector
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                }

                // Search Box
                QiblaSearchTextField(
                    value = query,
                    onValueChange = { newQuery ->
                        query = newQuery
                        onlineResults = emptyList()
                        hasSearchedOnline = false
                        offlineResults = repository.searchCities(newQuery)
                    },
                    placeholderText = stringResource(R.string.search_city_hint)
                )

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                // Toggle manual coordinates input
                QiblaOutlinedButton(
                    text = stringResource(R.string.enter_coordinates),
                    onClick = { showManualInput = !showManualInput },
                    icon = Icons.Default.Edit
                )

                if (showManualInput) {
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = QiblaSpacing.extraSmall)
                    ) {
                        QiblaCoordinateTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = stringResource(R.string.latitude_label)
                        )
                        Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                        QiblaCoordinateTextField(
                            value = lonText,
                            onValueChange = { lonText = it },
                            label = stringResource(R.string.longitude_label)
                        )
                        if (coordError != null) {
                            Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                            coordError?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(QiblaSpacing.small))

                        val manualLat = latText.trim().toDoubleOrNull()
                        val manualLon = lonText.trim().toDoubleOrNull()
                        val isValidManualCoord =
                            manualLat != null && manualLon != null && manualLat in -90.0..90.0 && manualLon in -180.0..180.0
                        val manualMatchedItem = if (isValidManualCoord) {
                            findMatchingOfflineMap(offlineMaps, "", manualLat, manualLon)
                        } else null

                        if (isValidManualCoord && manualMatchedItem != null) {
                            CityDownloadItemRow(
                                cityName = manualMatchedItem.name,
                                latitude = manualLat,
                                longitude = manualLon,
                                offlineMaps = offlineMaps,
                                isInternetEnabled = isInternetEnabled,
                                isNetworkConnected = isNetworkConnected,
                                onDownloadMap = onDownloadMap,
                                onPauseDownload = onPauseDownload,
                                onResumeDownload = onResumeDownload,
                                onCancelDownload = onCancelDownload
                            )
                        } else {
                            QiblaPrimaryButton(
                                text = stringResource(R.string.download_map),
                                onClick = {
                                    if (isValidManualCoord) {
                                        val name =
                                            String.format(
                                                Locale.US,
                                                "Map (%.2f, %.2f)",
                                                manualLat,
                                                manualLon
                                            )
                                        onDownloadMap(manualLat, manualLon, name)
                                        coordError = null
                                    } else {
                                        coordError =
                                            "Enter valid coordinates (-90 to 90, -180 to 180)"
                                    }
                                },
                                enabled = isInternetEnabled,
                                icon = Icons.Default.Download
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                if (isSearchingOnline) {
                    QiblaLoadingView()
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        if (offlineResults.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.offline_cities),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(
                                        vertical = QiblaSpacing.extraSmall,
                                        horizontal = QiblaSpacing.small
                                    )
                                )
                            }
                            items(offlineResults) { city ->
                                val nameWithCountry =
                                    if (city.country.isNotEmpty()) "${city.name}, ${city.country}" else city.name
                                CityDownloadItemRow(
                                    cityName = city.name,
                                    subtitle = city.country.ifEmpty { null },
                                    latitude = city.latitude,
                                    longitude = city.longitude,
                                    offlineMaps = offlineMaps,
                                    isInternetEnabled = isInternetEnabled,
                                    isNetworkConnected = isNetworkConnected,
                                    onDownloadMap = { lat, lon, _ ->
                                        onDownloadMap(lat, lon, nameWithCountry)
                                    },
                                    onPauseDownload = onPauseDownload,
                                    onResumeDownload = onResumeDownload,
                                    onCancelDownload = onCancelDownload
                                )
                                HorizontalDivider()
                            }
                        }

                        if (query.trim().length >= 2) {
                            val isOnlineAvailable = isInternetEnabled && isNetworkConnected
                            item {
                                QiblaInteractiveCard(
                                    onClick = {
                                        if (!isInternetEnabled) {
                                            onToggleInternet(true)
                                        }
                                        if (isNetworkConnected) {
                                            isSearchingOnline = true
                                            scope.launch {
                                                onlineResults =
                                                    NominatimClient.searchCity(query.trim())
                                                isSearchingOnline = false
                                                hasSearchedOnline = true
                                            }
                                        } else {
                                            hasSearchedOnline = true
                                        }
                                    },
                                    containerColor = if (isOnlineAvailable) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.padding(vertical = QiblaSpacing.extraSmall)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = if (isOnlineAvailable) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.width(QiblaSpacing.medium))
                                        val promptText = when {
                                            !isNetworkConnected -> stringResource(R.string.error_no_internet_available)
                                            !isInternetEnabled -> stringResource(R.string.enable_internet_to_search)
                                            else -> stringResource(
                                                R.string.search_online_prompt,
                                                query.trim()
                                            )
                                        }
                                        Text(
                                            text = promptText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isOnlineAvailable) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        if (onlineResults.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.online_cities),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(
                                        vertical = QiblaSpacing.extraSmall,
                                        horizontal = QiblaSpacing.small
                                    )
                                )
                            }
                            items(onlineResults) { item ->
                                CityDownloadItemRow(
                                    cityName = item.cityName,
                                    subtitle = item.displayName.ifEmpty { null },
                                    latitude = item.latitude,
                                    longitude = item.longitude,
                                    offlineMaps = offlineMaps,
                                    isInternetEnabled = isInternetEnabled,
                                    onDownloadMap = onDownloadMap,
                                    onPauseDownload = onPauseDownload,
                                    onResumeDownload = onResumeDownload,
                                    onCancelDownload = onCancelDownload
                                )
                                HorizontalDivider()
                            }
                        } else if (hasSearchedOnline && offlineResults.isEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.no_offline_cities_found),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(QiblaSpacing.normal)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityDownloadItemRow(
    cityName: String,
    subtitle: String? = null,
    latitude: Double,
    longitude: Double,
    offlineMaps: List<OfflineMapItem>,
    isInternetEnabled: Boolean = true,
    isNetworkConnected: Boolean = true,
    onDownloadMap: (lat: Double, lon: Double, name: String) -> Unit,
    onPauseDownload: (OfflineMapItem) -> Unit,
    onResumeDownload: (OfflineMapItem) -> Unit,
    onCancelDownload: (OfflineMapItem) -> Unit
) {
    val matchedItem = remember(offlineMaps, cityName, latitude, longitude) {
        findMatchingOfflineMap(offlineMaps, cityName, latitude, longitude)
    }
    val canAction = isInternetEnabled && isNetworkConnected

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = QiblaSpacing.extraSmall + 2.dp, horizontal = QiblaSpacing.small)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (matchedItem == null) {
                IconButton(
                    onClick = { onDownloadMap(latitude, longitude, cityName) },
                    enabled = canAction
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = stringResource(R.string.download_map),
                        tint = if (canAction) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                            alpha = 0.38f
                        )
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when (matchedItem.state) {
                        OfflineMapState.DOWNLOADING -> {
                            IconButton(onClick = { onPauseDownload(matchedItem) }) {
                                Icon(
                                    imageVector = Icons.Default.PauseCircle,
                                    contentDescription = "Pause",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(onClick = { onCancelDownload(matchedItem) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        OfflineMapState.PAUSED -> {
                            IconButton(
                                onClick = { onResumeDownload(matchedItem) },
                                enabled = canAction
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Resume",
                                    tint = if (canAction) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                        alpha = 0.38f
                                    )
                                )
                            }
                            IconButton(onClick = { onCancelDownload(matchedItem) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        OfflineMapState.COMPLETED -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Downloaded",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = QiblaSpacing.extraSmall)
                            )
                            IconButton(onClick = { onCancelDownload(matchedItem) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        OfflineMapState.ERROR -> {
                            IconButton(
                                onClick = { onResumeDownload(matchedItem) },
                                enabled = canAction
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    tint = if (canAction) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                        alpha = 0.38f
                                    )
                                )
                            }
                            IconButton(onClick = { onCancelDownload(matchedItem) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        if (matchedItem != null) {
            when (matchedItem.state) {
                OfflineMapState.DOWNLOADING -> {
                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                    LinearProgressIndicator(
                        progress = { (matchedItem.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Downloading (${matchedItem.progressPercent.toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OfflineMapState.PAUSED -> {
                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                    LinearProgressIndicator(
                        progress = { (matchedItem.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Paused (${matchedItem.progressPercent.toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OfflineMapState.ERROR -> {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = matchedItem.errorMessage ?: "Download failed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OfflineMapState.COMPLETED -> {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Downloaded (${matchedItem.completedTiles} tiles)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun findMatchingOfflineMap(
    offlineMaps: List<OfflineMapItem>,
    name: String,
    lat: Double?,
    lon: Double?
): OfflineMapItem? {
    return offlineMaps.firstOrNull { item ->
        val nameMatch = name.isNotBlank() && (
                item.name.equals(name, ignoreCase = true) ||
                        item.name.contains(name, ignoreCase = true) ||
                        name.contains(item.name, ignoreCase = true)
                )
        val coordMatch =
            if (lat != null && lon != null && item.centerLat != null && item.centerLon != null) {
                abs(item.centerLat - lat) < 0.05 && abs(item.centerLon - lon) < 0.05
            } else false
        if (name.isBlank()) coordMatch else (nameMatch || coordMatch)
    }
}
