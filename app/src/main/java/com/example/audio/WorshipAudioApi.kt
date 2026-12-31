package com.example.audio

import android.content.Context
import com.example.data.prefs.WorshipVocalMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WorshipTrackItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val sourceType: String, // "РАДИО", "ПЕСНЯ", "ПОЛНАЯ", "ОФЛАЙН", "LOCAL", "SAVED_URL"
    val isLiveStream: Boolean = false,
    val isDownloadable: Boolean = false,
    val remoteUrl: String = "",
    val localFilePath: String = ""
) {
    val isSavedOffline: Boolean
        get() = localFilePath.isNotBlank() && File(localFilePath).exists()

    val effectivePlaybackUrl: String
        get() = if (isSavedOffline) File(localFilePath).toURI().toString() else url
}

/**
 * Open, zero-key Christian worship & praise discovery:
 * 1. Internet Archive (full-length free worship/hymn/choir/instrumental MP3s — stream or download offline!)
 * 2. Radio Browser API (live RU/UK/EN Christian & worship radio streams)
 * 3. iTunes Search API (song discovery with 30-sec previews, clearly labeled)
 * No API keys or cloud database required.
 */
object WorshipAudioApi {

    private const val MAX_DOWNLOAD_BYTES = 30L * 1024L * 1024L // 30 MB safety limit

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val curatedPresets: List<WorshipTrackItem> = listOf(
        WorshipTrackItem(
            id = "preset_vera",
            title = "Радио ВЕРА",
            subtitle = "RU • Тихая музыка и слово • HTTPS",
            url = "https://radiovera.hostingradio.ru:8007/radiovera_128",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiomv_worship",
            title = "RadioMV — Прославление",
            subtitle = "RU/UK • Христианская музыка 24/7",
            url = "https://stream.radiomv.com/slavic-music/stream.mp3",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_ruworship_piano",
            title = "Piano Worship — Тихое пиано",
            subtitle = "Инструментал • Для молитвы и покоя",
            url = "https://s.ruworship.ru:4045/stream",
            sourceType = "ПИАНО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_ruworship_psalm",
            title = "RuWorship — Псалмы",
            subtitle = "RU • Поклонение и псалмы 24/7",
            url = "https://s.ruworship.ru:8035/radio",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_svitle_uk",
            title = "Світле Радіо «Еммануїл»",
            subtitle = "UK • Мир, музика і Слово (HLS)",
            url = "https://online.svitle.org/hls/svitle/default.m3u8",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiom_uk",
            title = "Радіо М",
            subtitle = "UK • Християнське радіо для родини",
            url = "https://live.radiom.ua/stream_mp3",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_hope_uk",
            title = "Голос Надії",
            subtitle = "UK/RU • Християнське радіо • HTTPS",
            url = "https://stream.hope.ua/golos/128",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_svitanok_uk",
            title = "Радіо Світанок",
            subtitle = "UK • Ранкова християнська музика",
            url = "https://online.radiosvitanok.org.ua/live",
            sourceType = "РАДІО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_blagodat_uk",
            title = "Канал Благодаті (РКБ)",
            subtitle = "UK • Християнські пісні та слово",
            url = "https://a5.asurahosting.com:9340/radio.mp3",
            sourceType = "ХВАЛА",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radioslovo_instr",
            title = "Открытое Слово — Инструментал",
            subtitle = "Спокойная музыка без слов",
            url = "https://rt.radioslovo.net:4275/stream",
            sourceType = "ПИАНО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radonezh",
            title = "Радио «Радонеж»",
            subtitle = "RU • Беседы и песнопения • HTTPS",
            url = "https://icecast-radonezh.cdnvideo.ru/rad128",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_grad_petrov",
            title = "Радио «Град Петров»",
            subtitle = "RU • Санкт-Петербург • AAC+",
            url = "https://stream.grad-petrov.ru:8094/aac",
            sourceType = "РАДИО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_slovo_blagodati",
            title = "Слово Благодати",
            subtitle = "RU • Пение и чтение Писания",
            url = "https://c13.radioboss.fm:18516/stream",
            sourceType = "СЛОВО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiomv_nt",
            title = "RadioMV — Новый Завет",
            subtitle = "RU • Аудиочтение Нового Завета 24/7",
            url = "https://ice.radiomv.co:8440/russian_new_testament.mp3",
            sourceType = "СЛОВО",
            isLiveStream = true
        ),
        WorshipTrackItem(
            id = "preset_radiomv_ot",
            title = "RadioMV — Ветхий Завет",
            subtitle = "RU • Аудиочтение Ветхого Завета 24/7",
            url = "https://ice.radiomv.co:8440/russian_old_testament.mp3",
            sourceType = "СЛОВО",
            isLiveStream = true
        )
    )

    suspend fun searchWorshipAudio(
        keywords: String,
        language: String,
        style: String,
        vocalMode: WorshipVocalMode
    ): Result<List<WorshipTrackItem>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<WorshipTrackItem>()
        val cleanKeywords = keywords.trim()
        val vocalTerm = when (vocalMode) {
            WorshipVocalMode.INSTRUMENTAL -> "christian instrumental"
            WorshipVocalMode.VOCAL -> "worship song"
            WorshipVocalMode.ANY -> "christian worship"
        }
        val styleTerm = when (style.lowercase()) {
            "piano" -> "piano"
            "choir" -> "choir hymns"
            "ambient" -> "ambient prayer"
            else -> "praise worship"
        }
        val queryBase = listOf(cleanKeywords, styleTerm, vocalTerm)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "christian worship" }

        // 1. Internet Archive — full-length free MP3 worship/hymn/choir/instrumental songs (downloadable offline!)
        val archiveQuery = buildArchiveQuery(cleanKeywords, style, vocalMode)
        results.addAll(searchInternetArchive(archiveQuery))

        // 2. iTunes Search API — modern Christian praise & worship songs (30s previews, clearly labeled)
        results.addAll(searchItunes(cleanKeywords, queryBase, language))

        // 3. Radio Browser — live Christian / Worship / Orthodox stations
        results.addAll(searchRadioBrowser(cleanKeywords, language, style, vocalMode))

        val distinct = results.distinctBy { it.url }
        if (distinct.isNotEmpty()) {
            Result.success(distinct)
        } else {
            Result.failure(IllegalStateException("Не удалось найти треки. Проверьте интернет или включите тихий фон."))
        }
    }

    private fun buildArchiveQuery(keywords: String, style: String, vocalMode: WorshipVocalMode): String {
        val styleWords = when (style.lowercase()) {
            "piano" -> "piano hymn OR piano worship"
            "choir" -> "choir hymn OR orthodox chant"
            "ambient" -> "prayer instrumental OR ambient worship"
            else -> "worship OR praise OR hymn"
        }
        val clean = keywords.replace("\"", " ").trim()
        val sanitizedKeywords = clean
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .trim()
        val core = when {
            sanitizedKeywords.isNotBlank() && !sanitizedKeywords.equals("christian worship ambient prayer", ignoreCase = true) ->
                "($sanitizedKeywords) AND (christian OR worship OR praise OR hymn OR gospel OR psalm OR прославление OR поклонение)"
            vocalMode == WorshipVocalMode.INSTRUMENTAL ->
                "($styleWords) AND (christian OR worship OR hymn) AND instrumental"
            else ->
                "($styleWords) AND (christian OR gospel OR psalm)"
        }
        return "$core AND mediatype:audio"
    }

    private fun searchInternetArchive(query: String): List<WorshipTrackItem> {
        val found = mutableListOf<WorshipTrackItem>()
        runCatching {
            val encQuery = URLEncoder.encode(query, "UTF-8")
            val searchUrl =
                "https://archive.org/advancedsearch.php?q=$encQuery&fl[]=identifier&fl[]=title&fl[]=creator&rows=6&page=1&sort[]=downloads+desc&output=json"
            val req = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "MorningBibleAndroid/2.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val body = resp.body?.string().orEmpty()
                val docs = JSONObject(body).optJSONObject("response")?.optJSONArray("docs") ?: JSONArray()
                for (i in 0 until docs.length()) {
                    if (found.size >= 8) break
                    val doc = docs.getJSONObject(i)
                    val identifier = doc.optString("identifier").trim()
                    if (identifier.isBlank()) continue
                    val fallbackTitle = doc.optString("title").trim().ifBlank { identifier }
                    val creator = doc.optString("creator").trim()
                    resolveArchiveAudioTracks(identifier, fallbackTitle, creator, limit = 2).forEach {
                        if (found.size < 8) found.add(it)
                    }
                }
            }
        }
        return found
    }

    private fun resolveArchiveAudioTracks(
        identifier: String,
        collectionTitle: String,
        creator: String,
        limit: Int
    ): List<WorshipTrackItem> {
        val tracks = mutableListOf<WorshipTrackItem>()
        runCatching {
            val metaUrl = "https://archive.org/metadata/${URLEncoder.encode(identifier, "UTF-8")}"
            val req = Request.Builder()
                .url(metaUrl)
                .header("User-Agent", "MorningBibleAndroid/2.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val body = resp.body?.string().orEmpty()
                val files = JSONObject(body).optJSONArray("files") ?: JSONArray()
                for (i in 0 until files.length()) {
                    if (tracks.size >= limit) break
                    val f = files.getJSONObject(i)
                    val name = f.optString("name").trim()
                    val lower = name.lowercase()
                    if (!lower.endsWith(".mp3") && !lower.endsWith(".m4a")) continue
                    val sizeBytes = f.optString("size").toLongOrNull() ?: 0L
                    if (sizeBytes > MAX_DOWNLOAD_BYTES || (sizeBytes in 1L..20_000L)) continue

                    val trackTitle = f.optString("title").trim()
                        .ifBlank { name.substringAfterLast('/').substringBeforeLast('.') }
                        .replace('_', ' ')
                        .ifBlank { collectionTitle }
                    val encodedPath = name.split("/").joinToString("/") { part ->
                        URLEncoder.encode(part, "UTF-8").replace("+", "%20")
                    }
                    val dlUrl = "https://archive.org/download/$identifier/$encodedPath"
                    val sizeLabel = if (sizeBytes > 0L) " • %.1f МБ".format(sizeBytes / (1024.0 * 1024.0)) else ""
                    val artistPart = creator.ifBlank { "Archive.org" }
                    tracks.add(
                        WorshipTrackItem(
                            id = "ia_${identifier}_${name.hashCode()}",
                            title = trackTitle,
                            subtitle = "$artistPart • Полный трек$sizeLabel",
                            url = dlUrl,
                            sourceType = "ПОЛНАЯ",
                            isLiveStream = false,
                            isDownloadable = true,
                            remoteUrl = dlUrl
                        )
                    )
                }
            }
        }
        return tracks
    }

    private fun searchItunes(cleanKeywords: String, queryBase: String, language: String): List<WorshipTrackItem> {
        val found = mutableListOf<WorshipTrackItem>()
        runCatching {
            val langSuffix = when (language) {
                "ru" -> if (cleanKeywords.any { it in 'а'..'я' || it in 'А'..'Я' }) "" else " прославление"
                "uk" -> if (cleanKeywords.any { it in 'а'..'я' || it in 'А'..'Я' || it == 'і' || it == 'ї' || it == 'є' }) "" else " прославлення"
                else -> ""
            }
            val termText = if (cleanKeywords.isNotBlank() &&
                !cleanKeywords.equals("christian worship ambient prayer", ignoreCase = true)
            ) {
                "$cleanKeywords$langSuffix".trim()
            } else {
                "$queryBase$langSuffix".trim()
            }
            val encodedTerm = URLEncoder.encode(termText, "UTF-8")
            val url = "https://itunes.apple.com/search?media=music&entity=song&limit=10&term=$encodedTerm"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MorningBibleAndroid/2.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val arr = JSONObject(body).optJSONArray("results") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        val previewUrl = item.optString("previewUrl", "")
                        val trackName = item.optString("trackName", "").trim()
                        val artistName = item.optString("artistName", "").trim()
                        if (previewUrl.startsWith("http") && trackName.isNotBlank()) {
                            found.add(
                                WorshipTrackItem(
                                    id = "itunes_${item.optLong("trackId", i.toLong())}",
                                    title = trackName,
                                    subtitle = "$artistName • Отрывок 30 сек",
                                    url = previewUrl,
                                    sourceType = "ПЕСНЯ",
                                    isLiveStream = false,
                                    isDownloadable = true,
                                    remoteUrl = previewUrl
                                )
                            )
                        }
                    }
                }
            }
        }
        return found
    }

    private fun searchRadioBrowser(
        cleanKeywords: String,
        language: String,
        style: String,
        vocalMode: WorshipVocalMode
    ): List<WorshipTrackItem> {
        val found = mutableListOf<WorshipTrackItem>()
        val langFilters = when (language.lowercase()) {
            "uk" -> listOf("ukrainian", "russian")
            "ru" -> listOf("russian", "ukrainian")
            else -> listOf("russian", "ukrainian", "")
        }
        val radioTags = when {
            style.equals("choir", ignoreCase = true) -> listOf("orthodox", "christian")
            language == "ru" || language == "uk" -> listOf("christian", "worship", "gospel", "orthodox")
            vocalMode == WorshipVocalMode.INSTRUMENTAL -> listOf("worship", "christian")
            else -> listOf("worship", "christian", "gospel")
        }
        val nameFilter = if (cleanKeywords.isNotBlank() &&
            !cleanKeywords.equals("christian worship ambient prayer", ignoreCase = true)
        ) {
            "&name=${URLEncoder.encode(cleanKeywords, "UTF-8")}"
        } else {
            ""
        }

        for (langFilter in langFilters) {
            for (tag in radioTags) {
                runCatching {
                    val encTag = URLEncoder.encode(tag, "UTF-8")
                    val langParam = if (langFilter.isNotBlank()) "&language=${URLEncoder.encode(langFilter, "UTF-8")}" else ""
                    val radioUrl =
                        "https://de1.api.radio-browser.info/json/stations/search?tag=$encTag$langParam$nameFilter&limit=6&hidebroken=true&order=votes&reverse=true"
                    val req = Request.Builder()
                        .url(radioUrl)
                        .header("User-Agent", "MorningBibleAndroid/2.0")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val arr = JSONArray(resp.body?.string().orEmpty())
                            for (i in 0 until arr.length()) {
                                val st = arr.getJSONObject(i)
                                val streamUrl = st.optString("url_resolved", "").ifBlank { st.optString("url", "") }.trim()
                                val lowerUrl = streamUrl.substringBefore('?').lowercase()
                                val unsupportedExt = lowerUrl.endsWith(".pls") || lowerUrl.endsWith(".asx") ||
                                    lowerUrl.endsWith(".wma") || lowerUrl.endsWith(".asf") || lowerUrl.endsWith(".m3u")
                                val name = st.optString("name", "").trim()
                                val country = st.optString("country", "").trim()
                                val stLang = st.optString("language", "").trim()
                                val tags = st.optString("tags", "").take(38)
                                val lastCheckOk = st.optInt("lastcheckok", 1) == 1
                                if (streamUrl.startsWith("http") && !unsupportedExt && lastCheckOk && name.isNotBlank()) {
                                    found.add(
                                        WorshipTrackItem(
                                            id = "radio_${st.optString("stationuuid", i.toString())}",
                                            title = name,
                                            subtitle = listOfNotNull(
                                                stLang.uppercase().takeIf { it.isNotBlank() },
                                                country.takeIf { it.isNotBlank() },
                                                tags.takeIf { it.isNotBlank() }
                                            ).joinToString(" • ").ifBlank { "Христианское радио" },
                                            url = streamUrl,
                                            sourceType = "РАДИО",
                                            isLiveStream = true,
                                            isDownloadable = false,
                                            remoteUrl = streamUrl
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                if (found.size >= 8) break
            }
            if (found.size >= 8) break
        }
        return found.sortedByDescending { it.url.startsWith("https://", ignoreCase = true) }
    }

    /**
     * Downloads a direct audio file (MP3/M4A) into app-internal storage for 100% offline listening.
     */
    suspend fun downloadTrackToOffline(
        context: Context,
        track: WorshipTrackItem
    ): Result<WorshipTrackItem> = withContext(Dispatchers.IO) {
        val url = track.remoteUrl.ifBlank { track.url }
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Некорректная ссылка на аудиофайл"))
        }
        if (track.isLiveStream) {
            return@withContext Result.failure(IllegalArgumentException("Прямой эфир можно сохранить как ссылку, но не скачать"))
        }
        val ext = url.substringBefore('?').substringAfterLast('.', "").lowercase()
            .takeIf { it in setOf("mp3", "m4a", "ogg", "wav", "aac") }
            ?: "mp3"
        val safeName = track.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "track_${url.hashCode()}" }
        val dir = SavedWorshipStore.offlineDir(context)
        val partFile = File(dir, "$safeName.$ext.part")
        val targetFile = File(dir, "$safeName.$ext")

        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MorningBibleAndroid/2.0")
                .build()
            downloadClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Сервер ответил кодом ${resp.code}")
                }
                val contentLength = resp.body?.contentLength() ?: -1L
                if (contentLength > MAX_DOWNLOAD_BYTES) {
                    throw IllegalStateException("Файл слишком большой (лимит 30 МБ)")
                }
                val body = resp.body ?: throw IllegalStateException("Пустой ответ от сервера")
                var total = 0L
                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_DOWNLOAD_BYTES) {
                                throw IllegalStateException("Превышен лимит размера (30 МБ)")
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }
                if (total < 4096L) {
                    throw IllegalStateException("Файл повреждён или недоступен")
                }
            }
            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            track.copy(
                url = targetFile.toURI().toString(),
                remoteUrl = url,
                localFilePath = targetFile.absolutePath,
                sourceType = "ОФЛАЙН",
                subtitle = track.subtitle
                    .replace(" • Полный трек", "")
                    .replace(" • Отрывок 30 сек", "")
                    .trim()
                    .let { if (it.isBlank()) "Сохранено в приложении" else "$it • Офлайн" }
            )
        }.onFailure {
            runCatching { partFile.delete() }
        }
    }

    private val probeClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun probeStationHealth(url: String): Boolean = withContext(Dispatchers.IO) {
        if (!url.startsWith("http")) return@withContext false
        runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MorningBible/3.0")
                .header("Range", "bytes=0-1024")
                .get()
                .build()
            probeClient.newCall(req).execute().use { resp ->
                resp.code in 200..399
            }
        }.getOrDefault(false)
    }
}
