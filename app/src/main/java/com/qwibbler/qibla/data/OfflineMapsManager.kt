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

data class OfflineMapItem(
    val id: Long,
    val name: String,
    val completedTiles: Long,
    val requiredTiles: Long,
    val isDownloading: Boolean,
    val progressPercent: Float,
    val region: OfflineRegion
)

class OfflineMapsManager(private val context: Context) {

    private val offlineManager = OfflineManager.getInstance(context)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun fetchOfflineRegions(onResult: (List<OfflineMapItem>) -> Unit) {
        offlineManager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                val items = mutableListOf<OfflineMapItem>()
                if (offlineRegions != null) {
                    var remaining = offlineRegions.size
                    if (remaining == 0) {
                        mainHandler.post { onResult(emptyList()) }
                        return
                    }

                    for (region in offlineRegions) {
                        region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                            override fun onStatus(status: OfflineRegionStatus?) {
                                val name = parseName(region.metadata)
                                val completed = status?.completedResourceCount ?: 0
                                val required = status?.requiredResourceCount ?: 0
                                val isComplete = status?.isComplete ?: true
                                val state = status?.downloadState ?: OfflineRegion.STATE_INACTIVE
                                val isDownloading = !isComplete && state == OfflineRegion.STATE_ACTIVE
                                val progress = if (required > 0) (completed.toFloat() / required.toFloat()) * 100f else 100f

                                synchronized(items) {
                                    items.add(
                                        OfflineMapItem(
                                            id = region.id,
                                            name = name,
                                            completedTiles = completed,
                                            requiredTiles = required,
                                            isDownloading = isDownloading,
                                            progressPercent = progress,
                                            region = region
                                        )
                                    )
                                    remaining--
                                    if (remaining == 0) {
                                        val resultList = ArrayList(items)
                                        mainHandler.post { onResult(resultList) }
                                    }
                                }
                            }

                            override fun onError(error: String?) {
                                synchronized(items) {
                                    remaining--
                                    if (remaining == 0) {
                                        val resultList = ArrayList(items)
                                        mainHandler.post { onResult(resultList) }
                                    }
                                }
                            }
                        })
                    }
                } else {
                    mainHandler.post { onResult(emptyList()) }
                }
            }

            override fun onError(error: String) {
                mainHandler.post { onResult(emptyList()) }
            }
        })
    }

    fun downloadMapArea(
        name: String,
        centerLat: Double,
        centerLon: Double,
        onProgress: (OfflineMapItem) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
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
            put("timestamp", System.currentTimeMillis())
        }
        val metadata = metadataJson.toString().toByteArray(Charsets.UTF_8)

        offlineManager.createOfflineRegion(
            definition,
            metadata,
            object : OfflineManager.CreateOfflineRegionCallback {
                override fun onCreate(offlineRegion: OfflineRegion) {
                    offlineRegion.setObserver(object : OfflineRegion.OfflineRegionObserver {
                        override fun onStatusChanged(status: OfflineRegionStatus) {
                            val completed = status.completedResourceCount
                            val required = status.requiredResourceCount
                            val isComplete = status.isComplete
                            val progress = if (required > 0) (completed.toFloat() / required.toFloat()) * 100f else 0f

                            val item = OfflineMapItem(
                                id = offlineRegion.id,
                                name = name,
                                completedTiles = completed,
                                requiredTiles = required,
                                isDownloading = !isComplete,
                                progressPercent = progress,
                                region = offlineRegion
                            )

                            mainHandler.post {
                                onProgress(item)

                                if (isComplete) {
                                    offlineRegion.setObserver(null)
                                    onComplete()
                                }
                            }
                        }

                        override fun onError(error: OfflineRegionError) {
                            mainHandler.post {
                                onError(error.message)
                            }
                        }

                        override fun mapboxTileCountLimitExceeded(limit: Long) {
                            mainHandler.post {
                                onError("Tile count limit exceeded ($limit)")
                            }
                        }
                    })

                    offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                }

                override fun onError(error: String) {
                    mainHandler.post {
                        onError(error)
                    }
                }
            }
        )
    }

    fun deleteRegion(region: OfflineRegion, onDeleted: () -> Unit, onError: (String) -> Unit) {
        region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                mainHandler.post { onDeleted() }
            }

            override fun onError(error: String) {
                mainHandler.post { onError(error) }
            }
        })
    }

    private fun parseName(metadata: ByteArray?): String {
        if (metadata == null || metadata.isEmpty()) return "Offline Map"
        return try {
            val jsonStr = String(metadata, Charsets.UTF_8)
            val json = JSONObject(jsonStr)
            json.optString("name", "Offline Map")
        } catch (_: Exception) {
            "Offline Map"
        }
    }
}
