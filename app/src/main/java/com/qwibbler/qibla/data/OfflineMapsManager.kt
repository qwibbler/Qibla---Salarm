package com.qwibbler.qibla.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import java.util.concurrent.ConcurrentHashMap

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
    val region: OfflineRegion
)

class OfflineMapsManager(private val context: Context) {

    private val offlineManager = OfflineManager.getInstance(context)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val itemsMap = ConcurrentHashMap<Long, OfflineMapItem>()
    private val activeObservers = ConcurrentHashMap<Long, OfflineRegion.OfflineRegionObserver>()

    private var onMapsUpdatedListener: ((List<OfflineMapItem>) -> Unit)? = null

    fun setOnMapsUpdatedListener(listener: (List<OfflineMapItem>) -> Unit) {
        this.onMapsUpdatedListener = listener
        val currentList = getSortedItems()
        if (currentList.isNotEmpty()) {
            mainHandler.post { listener(currentList) }
        }
    }

    private fun getSortedItems(): List<OfflineMapItem> {
        return itemsMap.values.toList().sortedByDescending { it.id }
    }

    private fun notifyUpdated() {
        val list = getSortedItems()
        mainHandler.post {
            onMapsUpdatedListener?.invoke(list)
        }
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
                for (region in offlineRegions) {
                    region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                        override fun onStatus(status: OfflineRegionStatus?) {
                            val metadata = parseMetadata(region.metadata)
                            val completed = status?.completedResourceCount ?: 0
                            val required = status?.requiredResourceCount ?: 0
                            val completedSize = status?.completedResourceSize ?: 0L
                            val isComplete = status?.isComplete ?: true
                            val downloadState =
                                status?.downloadState ?: OfflineRegion.STATE_INACTIVE

                            val mapState = when {
                                isComplete -> OfflineMapState.COMPLETED
                                downloadState == OfflineRegion.STATE_ACTIVE -> OfflineMapState.DOWNLOADING
                                else -> OfflineMapState.PAUSED
                            }

                            val progress = if (required > 0) {
                                (completed.toFloat() / required.toFloat()) * 100f
                            } else if (isComplete) 100f else 0f

                            val item = OfflineMapItem(
                                id = region.id,
                                name = metadata.name,
                                centerLat = metadata.lat,
                                centerLon = metadata.lon,
                                completedTiles = completed,
                                requiredTiles = required,
                                completedSize = completedSize,
                                state = mapState,
                                progressPercent = progress,
                                region = region
                            )

                            itemsMap[region.id] = item

                            if (!isComplete) {
                                attachObserverIfNeeded(
                                    region,
                                    metadata.name,
                                    metadata.lat,
                                    metadata.lon
                                )
                            }

                            synchronized(this) {
                                remaining--
                                if (remaining == 0) {
                                    notifyUpdated()
                                    onResult?.let { callback ->
                                        val currentList = getSortedItems()
                                        mainHandler.post { callback(currentList) }
                                    }
                                }
                            }
                        }

                        override fun onError(error: String?) {
                            synchronized(this) {
                                remaining--
                                if (remaining == 0) {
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
        if (activeObservers.containsKey(region.id)) return

        val observer = object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: OfflineRegionStatus) {
                val completed = status.completedResourceCount
                val required = status.requiredResourceCount
                val completedSize = status.completedResourceSize
                val isComplete = status.isComplete
                val downloadState = status.downloadState
                val progress =
                    if (required > 0) (completed.toFloat() / required.toFloat()) * 100f else 0f

                val mapState = when {
                    isComplete -> OfflineMapState.COMPLETED
                    downloadState == OfflineRegion.STATE_ACTIVE -> OfflineMapState.DOWNLOADING
                    else -> OfflineMapState.PAUSED
                }

                val item = OfflineMapItem(
                    id = region.id,
                    name = name,
                    centerLat = centerLat,
                    centerLon = centerLon,
                    completedTiles = completed,
                    requiredTiles = required,
                    completedSize = completedSize,
                    state = mapState,
                    progressPercent = progress,
                    region = region
                )

                itemsMap[region.id] = item
                notifyUpdated()

                if (isComplete) {
                    region.setObserver(null)
                    activeObservers.remove(region.id)
                }
            }

            override fun onError(error: OfflineRegionError) {
                val current = itemsMap[region.id]
                if (current != null) {
                    itemsMap[region.id] = current.copy(
                        state = OfflineMapState.ERROR,
                        errorMessage = error.message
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

    fun downloadMapArea(
        name: String,
        centerLat: Double,
        centerLon: Double
    ) {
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
                    val initialItem = OfflineMapItem(
                        id = offlineRegion.id,
                        name = name,
                        centerLat = centerLat,
                        centerLon = centerLon,
                        completedTiles = 0,
                        requiredTiles = 0,
                        state = OfflineMapState.DOWNLOADING,
                        progressPercent = 0f,
                        region = offlineRegion
                    )
                    itemsMap[offlineRegion.id] = initialItem
                    notifyUpdated()

                    attachObserverIfNeeded(offlineRegion, name, centerLat, centerLon)
                    offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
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
        attachObserverIfNeeded(item.region, item.name, item.centerLat, item.centerLon)
        item.region.setDownloadState(OfflineRegion.STATE_ACTIVE)
        val updated = item.copy(state = OfflineMapState.DOWNLOADING)
        itemsMap[item.id] = updated
        notifyUpdated()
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

    fun deleteRegion(region: OfflineRegion, onDeleted: () -> Unit, onError: (String) -> Unit) {
        activeObservers.remove(region.id)
        region.setObserver(null)
        region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                itemsMap.remove(region.id)
                notifyUpdated()
                mainHandler.post { onDeleted() }
            }

            override fun onError(error: String) {
                mainHandler.post { onError(error) }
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
