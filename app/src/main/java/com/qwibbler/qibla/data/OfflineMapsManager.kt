package com.qwibbler.qibla.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import com.qwibbler.qibla.R
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

enum class OfflineMapState {
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    ERROR
}

data class OfflineMapItem(
    val id: Long,
    val name: String,
    val centerLat: Double? = null,
    val centerLon: Double? = null,
    val completedTiles: Long = 0,
    val requiredTiles: Long = 0,
    val completedSize: Long = 0,
    val state: OfflineMapState = OfflineMapState.COMPLETED,
    val progressPercent: Float = 0f,
    val errorMessage: String? = null,
    val region: OfflineRegion,
)

class OfflineMapsManager(private val context: Context) {

    private val offlineManager = OfflineManager.getInstance(context)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val itemsMap = ConcurrentHashMap<Long, OfflineMapItem>()
    private val activeObservers = ConcurrentHashMap<Long, OfflineRegion.OfflineRegionObserver>()
    private val lock = Any()

    private var onMapsUpdatedListener: ((List<OfflineMapItem>) -> Unit)? = null

    private var isPolling = false
    private val pollRunnable = Runnable {
        if (isPolling) {
            pollDownloadingRegions()
        }
    }

    private fun startProgressPolling() {
        if (!isPolling) {
            isPolling = true
            mainHandler.removeCallbacks(pollRunnable)
            mainHandler.post(pollRunnable)
        }
    }

    private fun stopProgressPolling() {
        isPolling = false
        mainHandler.removeCallbacks(pollRunnable)
    }

    private fun pollDownloadingRegions() {
        val downloadingItems = itemsMap.values.filter { it.state == OfflineMapState.DOWNLOADING }
        if (downloadingItems.isEmpty()) {
            stopProgressPolling()
            return
        }

        for (item in downloadingItems) {
            try {
                item.region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                    override fun onStatus(status: OfflineRegionStatus?) {
                        status?.let {
                            updateItemFromStatus(
                                item.region,
                                item.name,
                                item.centerLat,
                                item.centerLon,
                                it
                            )
                        }
                    }

                    override fun onError(error: String?) {}
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (isPolling) {
            mainHandler.postDelayed(pollRunnable, 500L)
        }
    }

    fun setOnMapsUpdatedListener(listener: (List<OfflineMapItem>) -> Unit) {
        this.onMapsUpdatedListener = listener
        val currentList = getSortedItems()
        if (currentList.isNotEmpty()) {
            mainHandler.post { listener(currentList) }
        }
    }

    private fun getSortedItems(): List<OfflineMapItem> {
        return itemsMap.values.sortedByDescending { it.id }
    }

    private fun notifyUpdated() {
        val list = getSortedItems()
        mainHandler.post {
            onMapsUpdatedListener?.invoke(list)
        }
    }

    private fun updateItemFromStatus(
        region: OfflineRegion,
        name: String,
        centerLat: Double?,
        centerLon: Double?,
        status: OfflineRegionStatus
    ): OfflineMapItem {
        val completed = status.completedResourceCount
        val required = status.requiredResourceCount
        val completedSize = status.completedResourceSize
        val isComplete = status.isComplete
        val downloadState = status.downloadState

        val mapState = when {
            isComplete -> OfflineMapState.COMPLETED
            downloadState == OfflineRegion.STATE_ACTIVE -> OfflineMapState.DOWNLOADING
            else -> OfflineMapState.PAUSED
        }

        val progress = if (required > 0) {
            (completed.toFloat() / required.toFloat()) * 100f
        } else if (isComplete) 100f else 0f

        val currentItem = itemsMap[region.id]
        val finalState = if ((currentItem?.state == OfflineMapState.ERROR) && (mapState == OfflineMapState.PAUSED)) {
            OfflineMapState.ERROR
        } else {
            mapState
        }
        val errorMessage = if (finalState == OfflineMapState.ERROR) currentItem?.errorMessage else null

        val updatedItem = OfflineMapItem(
            id = region.id,
            name = name,
            centerLat = centerLat,
            centerLon = centerLon,
            completedTiles = completed,
            requiredTiles = required,
            completedSize = completedSize,
            state = finalState,
            progressPercent = progress,
            errorMessage = errorMessage,
            region = region
        )

        itemsMap[region.id] = updatedItem
        notifyUpdated()

        if (isComplete) {
            region.setObserver(null)
            activeObservers.remove(region.id)
        }

        return updatedItem
    }

    fun fetchOfflineRegions(onResult: ((List<OfflineMapItem>) -> Unit)? = null) {
        offlineManager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                if (offlineRegions.isNullOrEmpty()) {
                    itemsMap.clear()
                    notifyUpdated()
                    onResult?.let { callback -> mainHandler.post { callback(emptyList()) } }
                    return
                }

                var remaining = offlineRegions.size
                var hasDownloading = false
                for (region in offlineRegions) {
                    region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                        override fun onStatus(status: OfflineRegionStatus?) {
                            val metadata = parseMetadata(region.metadata)
                            if (status != null) {
                                val item = updateItemFromStatus(
                                    region,
                                    metadata.name,
                                    metadata.lat,
                                    metadata.lon,
                                    status
                                )
                                if (!status.isComplete) {
                                    attachObserverIfNeeded(
                                        region,
                                        metadata.name,
                                        metadata.lat,
                                        metadata.lon
                                    )
                                }
                                if (item.state == OfflineMapState.DOWNLOADING) {
                                    hasDownloading = true
                                }
                            }

                            synchronized(lock) {
                                remaining--
                                if (remaining == 0) {
                                    if (hasDownloading) {
                                        startProgressPolling()
                                    }
                                    notifyUpdated()
                                    onResult?.let { callback ->
                                        val currentList = getSortedItems()
                                        mainHandler.post { callback(currentList) }
                                    }
                                }
                            }
                        }

                        override fun onError(error: String?) {
                            synchronized(lock) {
                                remaining--
                                if (remaining == 0) {
                                    if (hasDownloading) {
                                        startProgressPolling()
                                    }
                                    notifyUpdated()
                                    onResult?.let { callback ->
                                        val currentList = getSortedItems()
                                        mainHandler.post { callback(currentList) }
                                    }
                                }
                            }
                        }
                    })
                }
            }

            override fun onError(error: String) {
                notifyUpdated()
                onResult?.let { callback -> mainHandler.post { callback(emptyList()) } }
            }
        })
    }

    private fun attachObserverIfNeeded(
        region: OfflineRegion,
        name: String,
        centerLat: Double?,
        centerLon: Double?
    ) {
        if (activeObservers.containsKey(region.id)) {
            val existing = activeObservers[region.id]
            if (existing != null) {
                region.setObserver(existing)
            }
            return
        }

        val observer = object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: OfflineRegionStatus) {
                val updated = updateItemFromStatus(region, name, centerLat, centerLon, status)
                if (updated.state == OfflineMapState.DOWNLOADING) {
                    startProgressPolling()
                }
            }

            override fun onError(error: OfflineRegionError) {
                val current = itemsMap[region.id]
                if (current != null) {
                    itemsMap[region.id] = current.copy(
                        state = OfflineMapState.ERROR,
                        errorMessage = formatErrorMessage(error.message)
                    )
                    notifyUpdated()
                }
            }

            override fun mapboxTileCountLimitExceeded(limit: Long) {
                val current = itemsMap[region.id]
                if (current != null) {
                    itemsMap[region.id] = current.copy(
                        state = OfflineMapState.ERROR,
                        errorMessage = "Tile limit exceeded ($limit)"
                    )
                    notifyUpdated()
                }
            }
        }

        activeObservers[region.id] = observer
        region.setObserver(observer)
    }

    private fun isNetworkConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun formatErrorMessage(rawError: String?): String {
        if (!isNetworkConnected()) {
            return context.getString(R.string.error_no_internet_available)
        }
        if (rawError.isNullOrBlank()) {
            return context.getString(R.string.error_download_failed)
        }
        val lower = rawError.lowercase(Locale.ROOT)
        return if (lower.contains("unable to resolve host") ||
            lower.contains("unknownhostexception") ||
            lower.contains("no address associated") ||
            lower.contains("failed to connect") ||
            lower.contains("connection refused") ||
            lower.contains("sockettimeout") ||
            lower.contains("connectexception") ||
            lower.contains("network")
        ) {
            context.getString(R.string.error_no_internet_available)
        } else {
            rawError
        }
    }

    fun downloadMapArea(
        name: String,
        centerLat: Double,
        centerLon: Double
    ) {
        val existingItem = itemsMap.values.firstOrNull { item ->
            item.centerLat != null && item.centerLon != null &&
                    abs(item.centerLat - centerLat) < 0.05 && abs(item.centerLon - centerLon) < 0.05
        }
        if (existingItem != null) {
            if (existingItem.state == OfflineMapState.PAUSED || existingItem.state == OfflineMapState.ERROR) {
                resumeDownload(existingItem)
            }
            return
        }

        val styleUrl = "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json"
        val delta = 0.08
        val north = (centerLat + delta).coerceIn(-85.0, 85.0)
        val south = (centerLat - delta).coerceIn(-85.0, 85.0)
        val east = (centerLon + delta).coerceIn(-180.0, 180.0)
        val west = (centerLon - delta).coerceIn(-180.0, 180.0)
        val bounds = LatLngBounds.from(north, east, south, west)
        val density = context.resources.displayMetrics.density

        val definition = OfflineTilePyramidRegionDefinition(
            styleUrl,
            bounds,
            10.0,
            16.0,
            density
        )

        val metadataJson = JSONObject().apply {
            put("name", name)
            put("lat", centerLat)
            put("lon", centerLon)
            put("timestamp", System.currentTimeMillis())
        }
        val metadata = metadataJson.toString().toByteArray(Charsets.UTF_8)

        offlineManager.createOfflineRegion(
            definition,
            metadata,
            object : OfflineManager.CreateOfflineRegionCallback {
                override fun onCreate(offlineRegion: OfflineRegion) {
                    val hasNetwork = isNetworkConnected()
                    val initialItem = OfflineMapItem(
                        id = offlineRegion.id,
                        name = name,
                        centerLat = centerLat,
                        centerLon = centerLon,
                        completedTiles = 0,
                        requiredTiles = 0,
                        state = if (hasNetwork) OfflineMapState.DOWNLOADING else OfflineMapState.ERROR,
                        errorMessage = if (hasNetwork) null else context.getString(R.string.error_no_internet_available),
                        progressPercent = 0f,
                        region = offlineRegion
                    )
                    itemsMap[offlineRegion.id] = initialItem
                    notifyUpdated()

                    attachObserverIfNeeded(offlineRegion, name, centerLat, centerLon)
                    if (hasNetwork) {
                        offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                        startProgressPolling()
                    } else {
                        offlineRegion.setDownloadState(OfflineRegion.STATE_INACTIVE)
                    }
                }

                override fun onError(error: String) {
                    // Handle error if needed
                }
            }
        )
    }

    fun pauseDownload(item: OfflineMapItem) {
        item.region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        val updated = item.copy(state = OfflineMapState.PAUSED)
        itemsMap[item.id] = updated
        notifyUpdated()
    }

    fun resumeDownload(item: OfflineMapItem) {
        if (!isNetworkConnected()) {
            val updated = item.copy(
                state = OfflineMapState.ERROR,
                errorMessage = context.getString(R.string.error_no_internet_available)
            )
            itemsMap[item.id] = updated
            notifyUpdated()
            return
        }
        activeObservers.remove(item.id)
        attachObserverIfNeeded(item.region, item.name, item.centerLat, item.centerLon)
        item.region.setDownloadState(OfflineRegion.STATE_ACTIVE)
        val updated = item.copy(state = OfflineMapState.DOWNLOADING, errorMessage = null)
        itemsMap[item.id] = updated
        notifyUpdated()
        startProgressPolling()

        item.region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
            override fun onStatus(status: OfflineRegionStatus?) {
                if (status != null) {
                    updateItemFromStatus(
                        item.region,
                        item.name,
                        item.centerLat,
                        item.centerLon,
                        status
                    )
                }
            }

            override fun onError(error: String?) {}
        })
    }

    fun cancelOrDeleteRegion(item: OfflineMapItem) {
        activeObservers.remove(item.id)
        item.region.setObserver(null)
        item.region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        item.region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                itemsMap.remove(item.id)
                notifyUpdated()
            }

            override fun onError(error: String) {
                fetchOfflineRegions()
            }
        })
    }

    private data class ParsedMetadata(val name: String, val lat: Double?, val lon: Double?)

    private fun parseMetadata(metadata: ByteArray?): ParsedMetadata {
        if (metadata == null || metadata.isEmpty()) return ParsedMetadata("Offline Map", null, null)
        return try {
            val jsonStr = String(metadata, Charsets.UTF_8)
            val json = JSONObject(jsonStr)
            val name = json.optString("name", "Offline Map")
            val lat = if (json.has("lat")) json.optDouble("lat") else null
            val lon = if (json.has("lon")) json.optDouble("lon") else null
            ParsedMetadata(name, lat, lon)
        } catch (_: Exception) {
            ParsedMetadata("Offline Map", null, null)
        }
    }
}

