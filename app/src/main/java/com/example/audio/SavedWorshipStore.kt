package com.example.audio

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Lightweight, 100% local persistence for user-saved Christian worship songs and radio streams.
 * Backed by SharedPreferences JSON (no cloud database, no Room migration needed).
 * Tracks downloaded via OkHttp store a local file:// URI in `localPath` for offline playback.
 */
object SavedWorshipStore {

    private const val PREFS_NAME = "saved_worship_tracks_prefs"
    private const val KEY_TRACKS = "tracks_json"

    private val _tracks = MutableStateFlow<List<WorshipTrackItem>>(emptyList())
    val tracks: StateFlow<List<WorshipTrackItem>> = _tracks.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context): List<WorshipTrackItem> {
        if (!loaded) {
            synchronized(this) {
                if (!loaded) {
                    val items = readFromPrefs(context.applicationContext)
                        .map { item ->
                            if (item.localFilePath.isNotBlank() && !File(item.localFilePath).exists()) {
                                item.copy(localFilePath = "")
                            } else {
                                item
                            }
                        }
                    _tracks.value = items
                    loaded = true
                }
            }
        }
        return _tracks.value
    }

    fun isSaved(urlOrId: String): Boolean =
        _tracks.value.any { it.id == urlOrId || it.url == urlOrId || it.remoteUrl == urlOrId }

    fun saveOrUpdate(context: Context, track: WorshipTrackItem) {
        ensureLoaded(context)
        val normalized = track.copy(
            remoteUrl = track.remoteUrl.ifBlank {
                if (track.url.startsWith("http", ignoreCase = true)) track.url else ""
            }
        )
        val current = _tracks.value.toMutableList()
        val existingIdx = current.indexOfFirst {
            it.id == normalized.id ||
                (normalized.remoteUrl.isNotBlank() && (it.remoteUrl == normalized.remoteUrl || it.url == normalized.remoteUrl)) ||
                (normalized.url.isNotBlank() && it.url == normalized.url)
        }
        if (existingIdx >= 0) {
            val prev = current[existingIdx]
            current[existingIdx] = normalized.copy(
                localFilePath = normalized.localFilePath.ifBlank { prev.localFilePath },
                remoteUrl = normalized.remoteUrl.ifBlank { prev.remoteUrl }
            )
        } else {
            current.add(0, normalized)
        }
        _tracks.value = current
        writeToPrefs(context.applicationContext, current)
    }

    fun remove(context: Context, track: WorshipTrackItem) {
        ensureLoaded(context)
        val removedItems = _tracks.value.filter { it.id == track.id || it.url == track.url }
        removedItems.forEach { item ->
            if (item.localFilePath.isNotBlank()) {
                runCatching { File(item.localFilePath).delete() }
            }
        }
        val remaining = _tracks.value.filterNot { it.id == track.id || it.url == track.url }
        _tracks.value = remaining
        writeToPrefs(context.applicationContext, remaining)
    }

    fun offlineDir(context: Context): File =
        File(context.filesDir, "worship_offline").apply { mkdirs() }

    private fun readFromPrefs(context: Context): List<WorshipTrackItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TRACKS, null)
            ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isBlank() || title.isBlank() || url.isBlank()) continue
                    add(
                        WorshipTrackItem(
                            id = id,
                            title = title,
                            subtitle = obj.optString("subtitle"),
                            url = url,
                            sourceType = obj.optString("sourceType", "ПЕСНЯ"),
                            isLiveStream = obj.optBoolean("isLiveStream", false),
                            isDownloadable = obj.optBoolean("isDownloadable", false),
                            remoteUrl = obj.optString("remoteUrl", ""),
                            localFilePath = obj.optString("localFilePath", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeToPrefs(context: Context, items: List<WorshipTrackItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("subtitle", item.subtitle)
                    put("url", item.url)
                    put("sourceType", item.sourceType)
                    put("isLiveStream", item.isLiveStream)
                    put("isDownloadable", item.isDownloadable)
                    put("remoteUrl", item.remoteUrl)
                    put("localFilePath", item.localFilePath)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TRACKS, arr.toString())
            .apply()
    }
}
