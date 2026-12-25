package com.qwibbler.qibla.ui

import android.content.res.Configuration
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
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.qwibbler.qibla.ui.components.buttons.QiblaContainerButton
import com.qwibbler.qibla.ui.components.buttons.QiblaOutlinedButton
import com.qwibbler.qibla.ui.components.buttons.QiblaPrimaryButton
import com.qwibbler.qibla.ui.components.buttons.QiblaSecondaryButton
import com.qwibbler.qibla.ui.components.cards.QiblaCard
import com.qwibbler.qibla.ui.components.cards.QiblaInfoCard
import com.qwibbler.qibla.ui.components.cards.QiblaInteractiveCard
import com.qwibbler.qibla.ui.components.chips.QiblaStatusBadge
import com.qwibbler.qibla.ui.components.chips.QiblaSuggestionChip
import com.qwibbler.qibla.ui.theme.QiblaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaSettingsDialog(
    cityName: String?,
    recentLocations: List<RecentLocation>,
    hasGpsPermission: Boolean,
    gpsPermissionWarning: Boolean = false,
    isInternetEnabled: Boolean,
    isNetworkConnected: Boolean = true,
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
        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val locale = configuration.locales[0]

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = QiblaSpacing.large)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(QiblaSpacing.normal))

            val offlineMapsContent: @Composable () -> Unit = {
                // ================= 2. OFFLINE MAPS SECTION =================
                Text(
                    text = stringResource(R.string.offline_maps),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                if (!isInternetEnabled) {
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.padding(bottom = QiblaSpacing.small)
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
                } else if (!isNetworkConnected) {
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.padding(bottom = QiblaSpacing.small)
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
                }

                if (offlineMaps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_offline_maps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = QiblaSpacing.extraSmall)
                    )
                } else {
                    offlineMaps.forEach { item ->
                        QiblaCard(
                            modifier = Modifier.padding(vertical = QiblaSpacing.extraSmall),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                                        Spacer(modifier = Modifier.width(QiblaSpacing.small))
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
                                            val canDownload = isInternetEnabled && isNetworkConnected
                                            IconButton(
                                                onClick = { onResumeOfflineMap(item) },
                                                enabled = canDownload
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = "Resume",
                                                    tint = if (canDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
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
                                            val canDownload = isInternetEnabled && isNetworkConnected
                                            IconButton(
                                                onClick = { onResumeOfflineMap(item) },
                                                enabled = canDownload
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Retry",
                                                    tint = if (canDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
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
                                Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall + 2.dp))
                                LinearProgressIndicator(
                                    progress = { (item.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (item.state == OfflineMapState.PAUSED) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                val canDownloadMap = isInternetEnabled && isNetworkConnected
                QiblaContainerButton(
                    text = stringResource(R.string.download_map),
                    onClick = onOpenDownloadMap,
                    enabled = canDownloadMap,
                    icon = Icons.Default.Download,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            val currentLocationContent: @Composable () -> Unit = {
                // ================= 1. CURRENT LOCATION SECTION =================
                Text(
                    text = stringResource(R.string.current_location_section),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )

                if (!cityName.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                    Text(
                        text = stringResource(R.string.salarm_currently_viewing_prefix, cityName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (gpsPermissionWarning || !hasGpsPermission) {
                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall))
                    QiblaCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = QiblaSpacing.extraSmall, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.gps_permission_required_warning),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.medium))

                QiblaInteractiveCard(
                    onClick = onUseCurrentLocation,
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(QiblaSpacing.normal))
                        Text(
                            text = stringResource(R.string.use_gps_location),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                QiblaContainerButton(
                    text = stringResource(R.string.select_city),
                    onClick = onOpenSearchCity,
                    icon = Icons.Default.Search,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                QiblaContainerButton(
                    text = stringResource(R.string.manual_coordinates),
                    onClick = onOpenManualLocation,
                    icon = Icons.Default.Edit,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )

                if (recentLocations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(QiblaSpacing.medium))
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
                        horizontalArrangement = Arrangement.spacedBy(QiblaSpacing.small),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentLocations) { recent ->
                            QiblaSuggestionChip(
                                text = recent.name,
                                onClick = { onSelectRecentLocation(recent) }
                            )
                        }
                    }
                }
            }

            val appearanceContent: @Composable () -> Unit = {
                // ================= 3. APPEARANCE SECTION (THEME & LANGUAGE) =================
                Text(
                    text = stringResource(R.string.appearance_section),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                val themeLabel = when (themeMode) {
                    "light" -> stringResource(R.string.theme_light)
                    "dark" -> stringResource(R.string.theme_dark)
                    else -> stringResource(R.string.theme_system)
                }
                QiblaContainerButton(
                    text = "${stringResource(R.string.theme_section)}: $themeLabel",
                    onClick = { showThemeDialog = true },
                    icon = Icons.Default.Palette,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                val langLabel = when (languageTag) {
                    "en" -> "English"
                    "ar" -> "العربية"
                    "ur" -> "اردو"
                    else -> stringResource(R.string.language_system)
                }
                QiblaContainerButton(
                    text = "${stringResource(R.string.language_section)}: $langLabel",
                    onClick = { showLanguageDialog = true },
                    icon = Icons.Default.Language,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            val permissionsContent: @Composable () -> Unit = {
                // ================= 4. PERMISSIONS SECTION =================
                Text(
                    text = stringResource(R.string.permissions_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                // GPS Permission Card
                QiblaInfoCard(isError = !hasGpsPermission) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.gps_permission_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        QiblaStatusBadge(
                            text = if (hasGpsPermission) stringResource(R.string.gps_permission_granted) else stringResource(
                                R.string.gps_permission_not_granted
                            ),
                            icon = if (hasGpsPermission) Icons.Default.CheckCircle else Icons.Default.Warning,
                            isSuccess = hasGpsPermission
                        )
                    }

                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall + 2.dp))
                    Text(
                        text = stringResource(R.string.gps_permission_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(QiblaSpacing.small))

                    if (hasGpsPermission) {
                        QiblaSecondaryButton(
                            text = stringResource(R.string.open_location_permissions),
                            onClick = onOpenLocationPermissions
                        )
                    } else {
                        QiblaPrimaryButton(
                            text = stringResource(R.string.open_location_permissions),
                            onClick = onOpenLocationPermissions
                        )
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                // Internet Permission & Toggle Card
                QiblaInfoCard(isError = !isInternetEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(QiblaSpacing.small))
                            Text(
                                text = stringResource(R.string.internet_permission_title),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        QiblaStatusBadge(
                            text = if (isInternetEnabled) stringResource(R.string.online_mode) else stringResource(
                                R.string.offline_mode
                            ),
                            icon = if (isInternetEnabled) Icons.Default.CheckCircle else Icons.Default.Warning,
                            isSuccess = isInternetEnabled
                        )
                    }

                    Spacer(modifier = Modifier.height(QiblaSpacing.extraSmall + 2.dp))
                    Text(
                        text = stringResource(R.string.internet_permission_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(QiblaSpacing.small))

                    if (isInternetEnabled) {
                        QiblaSecondaryButton(
                            text = stringResource(R.string.switch_to_offline_mode),
                            onClick = { onToggleInternet(false) }
                        )
                    } else {
                        QiblaPrimaryButton(
                            text = stringResource(R.string.switch_to_online_mode),
                            onClick = { onToggleInternet(true) }
                        )
                    }
                }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(QiblaSpacing.large)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
//                        verticalArrangement = Arrangement.spacedBy(QiblaSpacing.extraSmall)
                    ) {
                        offlineMapsContent()
                        Spacer(modifier = Modifier.height(QiblaSpacing.small))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(QiblaSpacing.small))
                        permissionsContent()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
//                        verticalArrangement = Arrangement.spacedBy(QiblaSpacing.extraSmall)
                    ) {
                        currentLocationContent()
                        Spacer(modifier = Modifier.height(QiblaSpacing.small))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(QiblaSpacing.small))
                        appearanceContent()
                    }
                }
            } else {
                offlineMapsContent()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                currentLocationContent()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                appearanceContent()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(QiblaSpacing.small))

                permissionsContent()
            }

            Spacer(modifier = Modifier.height(QiblaSpacing.normal))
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
                .padding(QiblaSpacing.normal)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(QiblaSpacing.large - 4.dp)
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

                Spacer(modifier = Modifier.height(QiblaSpacing.normal))

                Text(
                    text = stringResource(R.string.theme_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(QiblaSpacing.small)
                ) {
                    listOf(
                        "system" to stringResource(R.string.theme_system),
                        "light" to stringResource(R.string.theme_light),
                        "dark" to stringResource(R.string.theme_dark)
                    ).forEach { (key, label) ->
                        val isSelected = themeMode == key
                        if (isSelected) {
                            QiblaPrimaryButton(
                                text = label,
                                onClick = { onSelectTheme(key) },
                                icon = Icons.Default.Check
                            )
                        } else {
                            QiblaOutlinedButton(
                                text = label,
                                onClick = { onSelectTheme(key) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(QiblaSpacing.large))

                Text(
                    text = stringResource(R.string.accent_color_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(QiblaSpacing.small))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(QiblaSpacing.medium)
                ) {
                    val accents = listOf(
                        "darkGreen" to R.string.accent_dark_green,
                        "purple" to R.string.accent_purple,
                        "blue" to R.string.accent_blue,
                        "blueGray" to R.string.accent_blue_gray,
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
                                    "darkGreen" -> colorResource(R.color.darkGreenColorPrimary)
                                    "purple" -> colorResource(R.color.purpleColorPrimary)
                                    "blue" -> colorResource(R.color.blueColorPrimary)
                                    "blueGray" -> colorResource(R.color.blueGrayColorPrimary)
                                    "brown" -> colorResource(R.color.brownColorPrimary)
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
                                    .padding(QiblaSpacing.extraSmall),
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
                .padding(QiblaSpacing.normal)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(QiblaSpacing.large - 4.dp)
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

                Spacer(modifier = Modifier.height(QiblaSpacing.normal))

                val languages = listOf(
                    "" to stringResource(R.string.language_system),
                    "en" to "English",
                    "ar" to "العربية",
                    "ur" to "اردو"
                )

                languages.forEach { (tag, label) ->
                    val isSelected = currentLanguage == tag
                    if (isSelected) {
                        QiblaPrimaryButton(
                            text = label,
                            onClick = {
                                onSelectLanguage(tag)
                                onDismiss()
                            },
                            icon = Icons.Default.Check
                        )
                    } else {
                        QiblaOutlinedButton(
                            text = label,
                            onClick = {
                                onSelectLanguage(tag)
                                onDismiss()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(QiblaSpacing.small))
                }
            }
        }
    }
}
