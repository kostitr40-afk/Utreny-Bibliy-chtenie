package com.example.data.update

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val versionName: String,
        val versionCode: Int?,
        val apkDownloadUrl: String,
        val releasePageUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Lightweight, zero-permission update checker against GitHub Releases.
 * Never downloads or installs APKs silently (avoiding Play Protect blocks on Samsung/Android 13);
 * instead opens the direct MorningBible.apk link so Android updates cleanly in-place without uninstall.
 */
object AppUpdateChecker {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/kostitr40-afk/Utreny-Bibliy/releases/latest"
    private const val FALLBACK_PAGE =
        "https://github.com/kostitr40-afk/Utreny-Bibliy/releases/latest"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkLatestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "MorningBible/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error("HTTP ${response.code}")
                }
                val bodyStr = response.body?.string().orEmpty()
                val json = JSONObject(bodyStr)
                val releaseName = json.optString("name", "")
                val releaseBody = json.optString("body", "")
                val htmlUrl = json.optString("html_url", FALLBACK_PAGE).ifBlank { FALLBACK_PAGE }

                var apkUrl = htmlUrl
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name", "")
                        if (name.equals("MorningBible.apk", ignoreCase = true)) {
                            apkUrl = a.optString("browser_download_url", htmlUrl).ifBlank { htmlUrl }
                            break
                        }
                    }
                }

                val remoteVersionName = Regex("""v?(\d+\.\d+(?:\.\d+)?)""")
                    .find(releaseName)?.groupValues?.getOrNull(1)
                val remoteVersionCode = Regex("""код\s*`?(\d+)`?""", RegexOption.IGNORE_CASE)
                    .find(releaseBody)?.groupValues?.getOrNull(1)?.toIntOrNull()

                val isNewerByCode = remoteVersionCode != null && remoteVersionCode > BuildConfig.VERSION_CODE
                val isNewerByName = remoteVersionName != null &&
                    compareVersions(remoteVersionName, BuildConfig.VERSION_NAME) > 0

                if (isNewerByCode || isNewerByName) {
                    UpdateCheckResult.UpdateAvailable(
                        versionName = remoteVersionName ?: "новая",
                        versionCode = remoteVersionCode,
                        apkDownloadUrl = apkUrl,
                        releasePageUrl = htmlUrl
                    )
                } else {
                    UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
                }
            }
        }.getOrElse {
            UpdateCheckResult.Error(it.message ?: "network")
        }
    }

    private fun compareVersions(a: String, b: String): Int {
        val pa = a.split('.').map { it.toIntOrNull() ?: 0 }
        val pb = b.split('.').map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(pa.size, pb.size)
        for (i in 0 until maxLen) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
