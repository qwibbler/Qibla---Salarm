package com.qwibbler.qibla.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.NominatimClient
import com.qwibbler.qibla.data.OfflineCitiesRepository
import com.qwibbler.qibla.data.OfflineMapItem
import com.qwibbler.qibla.data.OfflineMapState
import com.qwibbler.qibla.data.RecentLocation
import com.qwibbler.qibla.data.SearchCityResult
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadMapDialog(
    currentLatitude: Double?,
    currentLongitude: Double?,
    currentCityName: String?,
    recentLocations: List<RecentLocation>,
    offlineMaps: List<OfflineMapItem>,
    isInternetEnabled: Boolean = true,
    onDismissRequest: () -> Unit,
    onDownloadMap: (latitude: Double, longitude: Double, locationName: String) -> Unit,
    onPauseDownload: (OfflineMapItem) -> Unit,
    onResumeDownload: (OfflineMapItem) -> Unit,
    onCancelDownload: (OfflineMapItem) -> Unit,
    onToggleInternet: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { OfflineCitiesRepository(context) }

    var query by remember { mutableStateOf("") }
    var offlineResults by remember { mutableStateOf(repository.searchCities("")) }
    var onlineResults by remember { mutableStateOf<List<SearchCityResult>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var hasSearchedOnline by remember { mutableStateOf(false) }

    var showManualInput by remember { mutableStateOf(false) }
    var latText by remember { mutableStateOf("") }
    var lonText by remember { mutableStateOf("") }
    var coordError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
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

                Spacer(modifier = Modifier.height(12.dp))

                // Current Location Card
                if (currentLatitude != null && currentLongitude != null) {
                    val locale = LocalConfiguration.current.locales.get(0)
                    val locationLabel = currentCityName ?: String.format(
                        locale,
                        "%.2f, %.2f",
                        currentLatitude,
                        currentLongitude
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.use_current_location),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            CityDownloadItemRow(
                                cityName = locationLabel,
                                latitude = currentLatitude,
                                longitude = currentLongitude,
                                offlineMaps = offlineMaps,
                                isInternetEnabled = isInternetEnabled,
                                onDownloadMap = onDownloadMap,
                                onPauseDownload = onPauseDownload,
                                onResumeDownload = onResumeDownload,
                                onCancelDownload = onCancelDownload
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Recent Locations chips if available
                if (recentLocations.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.recent_locations),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentLocations) { recent ->
                            val matched = findMatchingOfflineMap(
                                offlineMaps,
                                recent.name,
                                recent.latitude,
                                recent.longitude
                            )
                            val isActionEnabled = if (matched == null || matched.state == OfflineMapState.PAUSED || matched.state == OfflineMapState.ERROR) isInternetEnabled else true
                            SuggestionChip(
                                onClick = {
                                    if (matched == null) {
                                        if (isInternetEnabled) {
                                            onDownloadMap(recent.latitude, recent.longitude, recent.name)
                                        }
                                    } else {
                                        when (matched.state) {
                                            OfflineMapState.DOWNLOADING -> onPauseDownload(matched)
                                            OfflineMapState.PAUSED, OfflineMapState.ERROR -> if (isInternetEnabled) onResumeDownload(matched)
                                            OfflineMapState.COMPLETED -> {}
                                        }
                                    }
                                },
                                enabled = isActionEnabled,
                                label = {
                                    val text = if (matched != null && (matched.state == OfflineMapState.DOWNLOADING || matched.state == OfflineMapState.PAUSED)) {
                                        "${recent.name} (${matched.progressPercent.toInt()}%)"
                                    } else {
                                        recent.name
                                    }
                                    Text(text)
                                },
                                icon = {
                                    val iconVector = when {
                                        matched == null -> Icons.Default.Download
                                        matched.state == OfflineMapState.DOWNLOADING -> Icons.Default.PauseCircle
                                        matched.state == OfflineMapState.PAUSED -> Icons.Default.PlayArrow
                                        matched.state == OfflineMapState.COMPLETED -> Icons.Default.CheckCircle
                                        else -> Icons.Default.Refresh
                                    }
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Search Box
                OutlinedTextField(
                    value = query,
                    onValueChange = { newQuery ->
                        query = newQuery
                        onlineResults = emptyList()
                        hasSearchedOnline = false
                        offlineResults = repository.searchCities(newQuery)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_city_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Toggle manual coordinates input
                OutlinedButton(
                    onClick = { showManualInput = !showManualInput },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.enter_coordinates))
                }

                if (showManualInput) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text(stringResource(R.string.latitude_label)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = lonText,
                            onValueChange = { lonText = it },
                            label = { Text(stringResource(R.string.longitude_label)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (coordError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            coordError?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val lat = latText.toDoubleOrNull()
                                val lon = lonText.toDoubleOrNull()
                                if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                                    val name = String.format(Locale.US, "Map (%.2f, %.2f)", lat, lon)
                                    onDownloadMap(lat, lon, name)
                                    coordError = null
                                } else {
                                    coordError = "Enter valid coordinates (-90 to 90, -180 to 180)"
                                }
                            },
                            enabled = isInternetEnabled,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.download_map))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isSearchingOnline) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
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
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
                                )
                            }
                            items(offlineResults) { city ->
                                val nameWithCountry = if (city.country.isNotEmpty()) "${city.name}, ${city.country}" else city.name
                                CityDownloadItemRow(
                                    cityName = city.name,
                                    subtitle = city.country.ifEmpty { null },
                                    latitude = city.latitude,
                                    longitude = city.longitude,
                                    offlineMaps = offlineMaps,
                                    isInternetEnabled = isInternetEnabled,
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
                            item {
                                Surface(
                                    onClick = {
                                        if (!isInternetEnabled) {
                                            onToggleInternet(true)
                                        }
                                        isSearchingOnline = true
                                        scope.launch {
                                            onlineResults = NominatimClient.searchCity(query.trim())
                                            isSearchingOnline = false
                                            hasSearchedOnline = true
                                        }
                                    },
                                    color = if (isInternetEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = if (isInternetEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = if (isInternetEnabled) {
                                                stringResource(
                                                    R.string.search_online_prompt,
                                                    query.trim()
                                                )
                                            } else {
                                                stringResource(R.string.enable_internet_to_search)
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isInternetEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer,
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
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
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
                                    modifier = Modifier.padding(16.dp)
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
    onDownloadMap: (lat: Double, lon: Double, name: String) -> Unit,
    onPauseDownload: (OfflineMapItem) -> Unit,
    onResumeDownload: (OfflineMapItem) -> Unit,
    onCancelDownload: (OfflineMapItem) -> Unit
) {
    val matchedItem = remember(offlineMaps, cityName, latitude, longitude) {
        findMatchingOfflineMap(offlineMaps, cityName, latitude, longitude)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 8.dp)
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
                    enabled = isInternetEnabled
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = stringResource(R.string.download_map),
                        tint = if (isInternetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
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
                                enabled = isInternetEnabled
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Resume",
                                    tint = if (isInternetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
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
                                modifier = Modifier.padding(end = 4.dp)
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
                                enabled = isInternetEnabled
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    tint = if (isInternetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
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
                    Spacer(modifier = Modifier.height(4.dp))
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
                    Spacer(modifier = Modifier.height(4.dp))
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
        val nameMatch = item.name.equals(name, ignoreCase = true) ||
                (name.isNotBlank() && item.name.contains(name, ignoreCase = true)) ||
                (item.name.isNotBlank() && name.contains(item.name, ignoreCase = true))
        val coordMatch = if (lat != null && lon != null && item.centerLat != null && item.centerLon != null) {
            abs(item.centerLat - lat) < 0.05 && abs(item.centerLon - lon) < 0.05
        } else false
        nameMatch || coordMatch
    }
}
