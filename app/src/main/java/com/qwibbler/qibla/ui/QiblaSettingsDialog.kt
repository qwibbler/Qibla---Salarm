package com.qwibbler.qibla.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.OfflineMapItem
import com.qwibbler.qibla.data.OfflineMapState
import com.qwibbler.qibla.data.RecentLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaSettingsDialog(
    cityName: String?,
    recentLocations: List<RecentLocation>,
    hasGpsPermission: Boolean,
    isInternetEnabled: Boolean,
    offlineMaps: List<OfflineMapItem>,
    themeMode: String,
    accentColor: String,
    languageTag: String,
    onDismissRequest: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    onOpenSearchCity: () -> Unit,
    onOpenManualLocation: () -> Unit,
    onSelectRecentLocation: (RecentLocation) -> Unit,
    onClearRecentLocations: () -> Unit,
    onOpenDownloadMap: () -> Unit,
    onPauseOfflineMap: (OfflineMapItem) -> Unit,
    onResumeOfflineMap: (OfflineMapItem) -> Unit,
    onCancelOfflineMap: (OfflineMapItem) -> Unit,
    onDeleteOfflineMap: (OfflineMapItem) -> Unit,
    onOpenLocationPermissions: () -> Unit,
    onToggleInternet: (Boolean) -> Unit,
    onSelectTheme: (String) -> Unit,
    onSelectAccent: (String) -> Unit,
    onSelectLanguage: (String) -> Unit
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemeSettingsDialog(
            themeMode = themeMode,
            accentColor = accentColor,
            onSelectTheme = onSelectTheme,
            onSelectAccent = onSelectAccent,
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = languageTag,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest
    ) {
        val locale = LocalConfiguration.current.locales.get(0)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ================= 2. OFFLINE MAPS SECTION =================
            Text(
                text = stringResource(R.string.offline_maps),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (!isInternetEnabled) {
                Text(
                    text = stringResource(R.string.enable_internet_to_download),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Button(
                onClick = onOpenDownloadMap,
                enabled = isInternetEnabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.download_map))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (offlineMaps.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_offline_maps),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                offlineMaps.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Map,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    when (item.state) {
                                        OfflineMapState.DOWNLOADING -> {
                                            val sizeMb = item.completedSize / (1024.0 * 1024.0)
                                            Text(
                                                text = "Downloading (${item.progressPercent.toInt()}%) - ${
                                                    String.format(
                                                        locale,
                                                        "%.1f MB",
                                                        sizeMb
                                                    )
                                                }",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        OfflineMapState.PAUSED -> {
                                            val sizeMb = item.completedSize / (1024.0 * 1024.0)
                                            Text(
                                                text = "Paused (${item.progressPercent.toInt()}%) - ${
                                                    String.format(
                                                        locale,
                                                        "%.1f MB",
                                                        sizeMb
                                                    )
                                                }",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                        OfflineMapState.COMPLETED -> {
                                            val sizeMb = item.completedSize / (1024.0 * 1024.0)
                                            Text(
                                                text = "Tiles: ${item.completedTiles} (${
                                                    String.format(
                                                        locale,
                                                        "%.1f MB",
                                                        sizeMb
                                                    )
                                                })",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        OfflineMapState.ERROR -> {
                                            Text(
                                                text = item.errorMessage ?: "Download error",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    when (item.state) {
                                        OfflineMapState.DOWNLOADING -> {
                                            IconButton(onClick = { onPauseOfflineMap(item) }) {
                                                Icon(
                                                    imageVector = Icons.Default.PauseCircle,
                                                    contentDescription = "Pause",
                                                    tint = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                            IconButton(onClick = { onCancelOfflineMap(item) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Cancel",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }

                                        OfflineMapState.PAUSED -> {
                                            IconButton(
                                                onClick = { onResumeOfflineMap(item) },
                                                enabled = isInternetEnabled
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = "Resume",
                                                    tint = if (isInternetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.38f
                                                    )
                                                )
                                            }
                                            IconButton(onClick = { onCancelOfflineMap(item) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Cancel",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }

                                        OfflineMapState.COMPLETED -> {
                                            IconButton(onClick = { onDeleteOfflineMap(item) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.delete_offline_map),
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }

                                        OfflineMapState.ERROR -> {
                                            IconButton(
                                                onClick = { onResumeOfflineMap(item) },
                                                enabled = isInternetEnabled
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Retry",
                                                    tint = if (isInternetEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.38f
                                                    )
                                                )
                                            }
                                            IconButton(onClick = { onDeleteOfflineMap(item) }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.delete_offline_map),
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (item.state == OfflineMapState.DOWNLOADING || item.state == OfflineMapState.PAUSED) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (item.state == OfflineMapState.PAUSED) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // ================= 1. CURRENT LOCATION SECTION =================
            Text(
                text = stringResource(R.string.current_location_section),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )

            if (!cityName.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.salarm_currently_viewing_prefix, cityName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                onClick = onUseCurrentLocation,
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.use_gps_location),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onOpenSearchCity,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.select_city))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onOpenManualLocation,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.manual_coordinates))
            }

            if (recentLocations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recent_locations),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onClearRecentLocations) {
                        Text(stringResource(R.string.clear))
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(recentLocations) { recent ->
                        SuggestionChip(
                            onClick = { onSelectRecentLocation(recent) },
                            label = { Text(recent.name) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // ================= 3. APPEARANCE SECTION (THEME & LANGUAGE) =================
            Text(
                text = stringResource(R.string.appearance_section),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showThemeDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                val themeLabel = when (themeMode) {
                    "light" -> stringResource(R.string.theme_light)
                    "dark" -> stringResource(R.string.theme_dark)
                    else -> stringResource(R.string.theme_system)
                }
                Text("${stringResource(R.string.theme_section)}: $themeLabel")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showLanguageDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                val langLabel = when (languageTag) {
                    "en" -> "English"
                    "ar" -> "العربية"
                    "ur" -> "اردو"
                    else -> stringResource(R.string.language_system)
                }
                Text("${stringResource(R.string.language_section)}: $langLabel")
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // ================= 4. PERMISSIONS SECTION =================
            Text(
                text = stringResource(R.string.permissions_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // GPS Permission Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.35f
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.gps_permission_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Surface(
                            color = if (hasGpsPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (hasGpsPermission) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    modifier = Modifier.width(14.dp),
                                    tint = if (hasGpsPermission) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (hasGpsPermission) stringResource(R.string.gps_permission_granted) else stringResource(
                                        R.string.gps_permission_not_granted
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasGpsPermission) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.gps_permission_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onOpenLocationPermissions,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.open_location_permissions))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Internet Permission & Toggle Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(
                        alpha = 0.35f
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.internet_permission_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Surface(
                            color = if (isInternetEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isInternetEnabled) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    modifier = Modifier.width(14.dp),
                                    tint = if (isInternetEnabled) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onError
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isInternetEnabled) stringResource(R.string.online_mode) else stringResource(
                                        R.string.offline_mode
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isInternetEnabled) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onError
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.internet_permission_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isInternetEnabled) {
                        Button(
                            onClick = { onToggleInternet(false) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text(stringResource(R.string.switch_to_offline_mode))
                        }
                    } else {
                        Button(
                            onClick = { onToggleInternet(true) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text(stringResource(R.string.switch_to_online_mode))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsDialog(
    themeMode: String,
    accentColor: String,
    onSelectTheme: (String) -> Unit,
    onSelectAccent: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.theme_settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.theme_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "system" to stringResource(R.string.theme_system),
                        "light" to stringResource(R.string.theme_light),
                        "dark" to stringResource(R.string.theme_dark)
                    ).forEach { (key, label) ->
                        Button(
                            onClick = { onSelectTheme(key) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = if (themeMode == key) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                                        alpha = 0.5f
                                    ),
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.accent_color_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val accents = listOf(
                        "purple" to R.string.accent_purple,
                        "blue" to R.string.accent_blue,
                        "blueGray" to R.string.accent_blue_gray,
                        "teal" to R.string.accent_teal,
                        "green" to R.string.accent_green,
                        "brown" to R.string.accent_brown,
                        "amber" to R.string.accent_amber,
                        "orange" to R.string.accent_orange,
                        "rose" to R.string.accent_rose,
                        "pink" to R.string.accent_pink,
                        "indigo" to R.string.accent_indigo,
                        "red" to R.string.accent_red,
                        "yellow" to R.string.accent_yellow,
                        "black" to R.string.accent_black
                    )
                    items(accents) { (key, labelRes) ->
                        val isSelected = accentColor == key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onSelectAccent(key) }
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = when (key) {
                                    "purple" -> colorResource(R.color.purpleColorPrimary)
                                    "blue" -> colorResource(R.color.blueColorPrimary)
                                    "blueGray" -> colorResource(R.color.blueGrayColorPrimary)
                                    "brown" -> colorResource(R.color.brownColorPrimary)
                                    "teal" -> colorResource(R.color.greenColorPrimary)
                                    "green" -> colorResource(R.color.greenColorPrimary)
                                    "indigo" -> colorResource(R.color.indigoColorPrimary)
                                    "orange" -> colorResource(R.color.orangeColorPrimary)
                                    "amber" -> colorResource(R.color.yellowColorPrimary)
                                    "yellow" -> colorResource(R.color.yellowColorPrimary)
                                    "rose" -> colorResource(R.color.pinkColorPrimary)
                                    "pink" -> colorResource(R.color.pinkColorPrimary)
                                    "red" -> colorResource(R.color.redColorPrimary)
                                    "black" -> colorResource(R.color.blackColorPrimary)
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .padding(4.dp),
                                border = if (isSelected) BorderStroke(
                                    2.dp,
                                    MaterialTheme.colorScheme.onSurface
                                ) else null
                            ) {}
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.select_language_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val languages = listOf(
                    "" to stringResource(R.string.language_system), // System Default translated
                    "en" to "English",                               // Untranslated in own script
                    "ar" to "العربية",                              // Untranslated in own script
                    "ur" to "اردو"                                  // Untranslated in own script
                )

                languages.forEach { (tag, label) ->
                    val isSelected = currentLanguage == tag
                    Surface(
                        onClick = {
                            onSelectLanguage(tag)
                            onDismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
