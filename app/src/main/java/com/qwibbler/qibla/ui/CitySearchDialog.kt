package com.qwibbler.qibla.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.qwibbler.qibla.R
import com.qwibbler.qibla.data.NominatimClient
import com.qwibbler.qibla.data.OfflineCitiesRepository
import com.qwibbler.qibla.data.SearchCityResult
import com.qwibbler.qibla.ui.components.feedback.QiblaLoadingView
import com.qwibbler.qibla.ui.components.inputs.QiblaSearchTextField
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchDialog(
    isInternetEnabled: Boolean = true,
    isNetworkConnected: Boolean = true,
    languageTag: String = "",
    onDismissRequest: () -> Unit,
    onCitySelected: (latitude: Double, longitude: Double, cityName: String) -> Unit,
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
                        text = stringResource(R.string.select_city),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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

                Spacer(modifier = Modifier.height(12.dp))

                if (isSearchingOnline) {
                    QiblaLoadingView()
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val nameWithCountry =
                                                if (city.country.isNotEmpty()) "${city.name}, ${city.country}" else city.name
                                            onCitySelected(
                                                city.latitude,
                                                city.longitude,
                                                nameWithCountry
                                            )
                                        }
                                        .padding(vertical = 8.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = city.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        if (city.country.isNotEmpty()) {
                                            Text(
                                                text = city.country,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }

                        if (query.trim().length >= 2) {
                            val isOnlineAvailable = isInternetEnabled && isNetworkConnected
                            item {
                                Surface(
                                    onClick = {
                                        if (!isInternetEnabled) {
                                            onToggleInternet(true)
                                        }
                                        if (isNetworkConnected) {
                                            isSearchingOnline = true
                                            scope.launch {
                                                onlineResults = NominatimClient.searchCity(query.trim())
                                                isSearchingOnline = false
                                                hasSearchedOnline = true
                                            }
                                        } else {
                                            hasSearchedOnline = true
                                        }
                                    },
                                    color = if (isOnlineAvailable) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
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
                                            tint = if (isOnlineAvailable) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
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
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
                                )
                            }
                            items(onlineResults) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onCitySelected(
                                                item.latitude,
                                                item.longitude,
                                                item.cityName
                                            )
                                        }
                                        .padding(vertical = 8.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = item.cityName,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        if (item.displayName.isNotEmpty()) {
                                            Text(
                                                text = item.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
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
