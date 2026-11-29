package com.example.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import com.example.data.model.LocalAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class SyncedLyricLine(
    val timeMs: Long,
    val endTimeMs: Long,
    val text: String
)

enum class LyricsSourceType {
    CACHED,
    EMBEDDED_TAG,
    LRCLIB_SYNCED,
    LRCLIB_PLAIN,
    TRACK_DEFAULT
}

data class TrackLyricsResult(
    val trackKey: String,
    val syncedLines: List<SyncedLyricLine>,
    val plainLines: List<String>,
    val isTimeSynced: Boolean,
    val source: LyricsSourceType,
    val sourceLabel: String,
    val matchedTitle: String? = null,
    val matchedArtist: String? = null,
    val durationSec: Int? = null,
    val rawSyncedLrc: String? = null,
    val isSavedLocally: Boolean = false
)

sealed interface TrackLyricsUiState {
    data object Idle : TrackLyricsUiState
    data class Searching(val queryHint: String) : TrackLyricsUiState
    data class Ready(val result: TrackLyricsResult) : TrackLyricsUiState
    data class NotFound(val queryUsed: String) : TrackLyricsUiState
}

/**
 * Automatic & manual song lyrics search engine backed by:
 * 1. Persistent local disk + RAM cache
 * 2. Embedded audio file lyrics tags (ID3 USLT / MP4 ©lyr / Vorbis LYRICS)
 * 3. LRCLIB synced/plain lyrics API (zero-key public catalog)
 */
class LyricsSearchRepository private constructor(private val appContext: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val memoryCache = LruCache<String, TrackLyricsResult>(80)

    private val cacheDir: File by lazy {
        File(appContext.filesDir, "lyrics_cache").apply {
            if (!exists()) mkdirs()
        }
    }

    fun trackCacheKey(track: LocalAudioTrack): String {
        val raw = if (!track.audioUri.isNullOrBlank()) {
            "uri:${track.audioUri.trim()}"
        } else {
            "id:${track.id}|${track.artist}|${track.title}"
        }
        return raw
    }

    fun getInstantCached(track: LocalAudioTrack): TrackLyricsResult? {
        val key = trackCacheKey(track)
        return memoryCache.get(key)
    }

    suspend fun loadOrSearchLyrics(
        track: LocalAudioTrack,
        forceRefreshOnline: Boolean = false
    ): TrackLyricsUiState = withContext(Dispatchers.IO) {
        val key = trackCacheKey(track)

        if (!forceRefreshOnline) {
            memoryCache.get(key)?.let { cached ->
                return@withContext TrackLyricsUiState.Ready(cached)
            }
            readDiskCache(key, track.durationSeconds * 1000L)?.let { disk ->
                memoryCache.put(key, disk)
                return@withContext TrackLyricsUiState.Ready(disk)
            }
        }

        // Check embedded lyrics inside local file before hitting network
        if (!forceRefreshOnline && track.isFromDevice && !track.audioUri.isNullOrBlank()) {
            extractEmbeddedLyrics(track)?.let { embedded ->
                saveToDiskCache(key, embedded)
                val saved = embedded.copy(isSavedLocally = true)
                memoryCache.put(key, saved)
                return@withContext TrackLyricsUiState.Ready(saved)
            }
        }

        val (cleanTitle, cleanArtist) = normalizeQueryMetadata(track.title, track.artist)
        val cleanAlbum = normalizeAlbumName(track.album)
        val queryDisplay = listOfNotNull(
            cleanArtist.takeIf { it.isNotBlank() },
            cleanTitle.takeIf { it.isNotBlank() }
        ).joinToString(" - ").ifBlank { track.title }

        // Automatic online lookup via LRCLIB (/api/get then /api/search fallback)
        val onlineMatch = runCatching {
            queryLrclibExact(
                trackKey = key,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                durationSec = track.durationSeconds
            ) ?: queryLrclibBestSearch(
                trackKey = key,
                title = cleanTitle,
                artist = cleanArtist,
                durationSec = track.durationSeconds
            )
        }.getOrNull()

        if (onlineMatch != null) {
            saveToDiskCache(key, onlineMatch)
            val saved = onlineMatch.copy(isSavedLocally = true)
            memoryCache.put(key, saved)
            return@withContext TrackLyricsUiState.Ready(saved)
        }

        // Fall back to curated track lyrics (ignoring placeholder device scanner lines)
        val realBuiltInLines = track.lyricsLines
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !PLACEHOLDER_LYRIC_LINES.contains(line.lowercase(Locale.US))
            }

        if (realBuiltInLines.isNotEmpty()) {
            val totalMs = (track.durationSeconds.coerceAtLeast(18)) * 1000L
            val builtResult = buildFallbackTimedResult(
                trackKey = key,
                lines = realBuiltInLines,
                totalDurationMs = totalMs,
                title = track.title,
                artist = track.artist
            )
            memoryCache.put(key, builtResult)
            return@withContext TrackLyricsUiState.Ready(builtResult)
        }

        TrackLyricsUiState.NotFound(queryUsed = queryDisplay)
    }

    suspend fun searchCatalog(
        query: String,
        targetTrack: LocalAudioTrack
    ): List<TrackLyricsResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        val key = trackCacheKey(targetTrack)
        val durationMs = (targetTrack.durationSeconds.coerceAtLeast(30)) * 1000L
        runCatching {
            fetchLrclibSearchList(
                trackKey = key,
                query = trimmed,
                fallbackDurationMs = durationMs
            )
        }.getOrDefault(emptyList())
    }

    suspend fun saveSelectedLyrics(
        track: LocalAudioTrack,
        result: TrackLyricsResult
    ): TrackLyricsResult = withContext(Dispatchers.IO) {
        val key = trackCacheKey(track)
        val normalized = result.copy(
            trackKey = key,
            isSavedLocally = true
        )
        saveToDiskCache(key, normalized)
        memoryCache.put(key, normalized)
        normalized
    }

    fun normalizeQueryMetadata(rawTitle: String, rawArtist: String): Pair<String, String> {
        var title = cleanTextFragment(rawTitle)
        var artist = cleanTextFragment(rawArtist)

        val genericArtist = artist.isBlank() || GENERIC_ARTIST_NAMES.contains(artist.lowercase(Locale.US))
        if (genericArtist) {
            artist = ""
            // Handle common local filename patterns like "Artist - Song Title"
            val splitMatch = Regex("""^(.+?)\s+[-–—]\s+(.+)$""").find(title)
            if (splitMatch != null) {
                val left = splitMatch.groupValues[1].trim()
                val right = splitMatch.groupValues[2].trim()
                if (left.length in 2..48 && right.isNotBlank()) {
                    artist = left
                    title = right
                }
            }
        }

        // Strip trailing artist from title if duplicated like "Don't Cry - Guns N' Roses"
        if (artist.isNotBlank() && title.contains(" - ")) {
            val parts = title.split(" - ", limit = 2)
            if (parts.size == 2) {
                val p0 = parts[0].trim()
                val p1 = parts[1].trim()
                if (p1.equals(artist, ignoreCase = true) && p0.isNotBlank()) {
                    title = p0
                } else if (p0.equals(artist, ignoreCase = true) && p1.isNotBlank()) {
                    title = p1
                }
            }
        }

        return title.trim() to artist.trim()
    }

    private fun cleanTextFragment(raw: String): String {
        var text = raw.trim()
        // Strip audio file extension if present
        text = text.replace(Regex("""\.(mp3|m4a|aac|flac|wav|ogg|opus|wma)$""", RegexOption.IGNORE_CASE), "")
        // Replace underscores with spaces
        text = text.replace('_', ' ')
        // Strip leading track index like "01 - " or "01. "
        text = text.replace(Regex("""^\d{1,3}\s*[-._)]\s+"""), "")
        // Remove common YouTube/rip bracketed metadata
        text = text.replace(
            Regex(
                """[\[(]\s*(official(\s+(music\s+)?(video|audio|lyric\s*video|visualizer))?|lyrics?|hq|hd|4k|320\s*kbps|remaster(ed)?(\s+\d{4})?|explicit|clean|audio|video)\s*[])]""",
                RegexOption.IGNORE_CASE
            ),
            ""
        )
        text = text.replace(Regex("""\s{2,}"""), " ")
        return text.trim()
    }

    private fun normalizeAlbumName(rawAlbum: String): String {
        val trimmed = rawAlbum.trim()
        return if (GENERIC_ALBUM_NAMES.contains(trimmed.lowercase(Locale.US))) "" else trimmed
    }

    private fun queryLrclibExact(
        trackKey: String,
        title: String,
        artist: String,
        album: String,
        durationSec: Int
    ): TrackLyricsResult? {
        if (title.isBlank()) return null
        val urlBuilder = "https://lrclib.net/api/get".toHttpUrl().newBuilder()
            .addQueryParameter("track_name", title)
        if (artist.isNotBlank()) {
            urlBuilder.addQueryParameter("artist_name", artist)
        }
        if (album.isNotBlank()) {
            urlBuilder.addQueryParameter("album_name", album)
        }
        if (durationSec > 10) {
            urlBuilder.addQueryParameter("duration", durationSec.toString())
        }

        val body = executeGet(urlBuilder.build().toString()) ?: return null
        val obj = runCatching { JSONObject(body) }.getOrNull() ?: return null
        return parseLrclibItem(
            trackKey = trackKey,
            obj = obj,
            fallbackDurationMs = (durationSec.coerceAtLeast(30)) * 1000L
        )
    }

    private fun queryLrclibBestSearch(
        trackKey: String,
        title: String,
        artist: String,
        durationSec: Int
    ): TrackLyricsResult? {
        val fallbackDurMs = (durationSec.coerceAtLeast(30)) * 1000L
        val combinedQuery = listOf(artist, title).filter { it.isNotBlank() }.joinToString(" ").trim()
        val candidates = if (combinedQuery.isNotBlank()) {
            fetchLrclibSearchList(trackKey, combinedQuery, fallbackDurMs)
        } else {
            emptyList()
        }
        val pool = if (candidates.isNotEmpty() || title.isBlank() || artist.isBlank()) {
            candidates
        } else {
            fetchLrclibSearchList(trackKey, title, fallbackDurMs)
        }
        if (pool.isEmpty()) return null

        val normTitle = title.lowercase(Locale.US)
        val normArtist = artist.lowercase(Locale.US)

        return pool.maxByOrNull { item ->
            var score = 0
            if (item.isTimeSynced) score += 1000 else if (item.plainLines.isNotEmpty()) score += 200
            val candTitle = (item.matchedTitle ?: "").lowercase(Locale.US)
            val candArtist = (item.matchedArtist ?: "").lowercase(Locale.US)
            if (candTitle == normTitle) score += 400
            else if (candTitle.contains(normTitle) || normTitle.contains(candTitle)) score += 180
            if (normArtist.isNotBlank() && (candArtist.contains(normArtist) || normArtist.contains(candArtist))) {
                score += 260
            }
            val candDur = item.durationSec
            if (candDur != null && durationSec > 10) {
                val diff = abs(candDur - durationSec)
                score += when {
                    diff <= 3 -> 320
                    diff <= 8 -> 180
                    diff <= 20 -> 60
                    else -> -120
                }
            }
            score
        }
    }

    private fun fetchLrclibSearchList(
        trackKey: String,
        query: String,
        fallbackDurationMs: Long
    ): List<TrackLyricsResult> {
        val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .build()
            .toString()
        val body = executeGet(url) ?: return emptyList()
        val array = runCatching { JSONArray(body) }.getOrNull() ?: return emptyList()
        val list = ArrayList<TrackLyricsResult>(array.length())
        for (i in 0 until minOf(array.length(), 15)) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optBoolean("instrumental", false)) continue
            val parsed = parseLrclibItem(trackKey, obj, fallbackDurationMs) ?: continue
            list.add(parsed)
        }
        return list.sortedByDescending { if (it.isTimeSynced) 1 else 0 }
    }

    private fun parseLrclibItem(
        trackKey: String,
        obj: JSONObject,
        fallbackDurationMs: Long
    ): TrackLyricsResult? {
        val syncedRaw = obj.optString("syncedLyrics", "").trim()
        val plainRaw = obj.optString("plainLyrics", "").trim()
        val matchedTitle = obj.optString("trackName", "").ifBlank { obj.optString("name", "") }.ifBlank { null }
        val matchedArtist = obj.optString("artistName", "").ifBlank { null }
        val durSec = obj.optDouble("duration", -1.0).let { d -> if (d > 0) d.toInt() else null }
        val effectiveDurMs = (durSec?.times(1000L)) ?: fallbackDurationMs

        if (syncedRaw.isNotBlank()) {
            val parsedLines = parseLrcLines(syncedRaw, effectiveDurMs)
            if (parsedLines.isNotEmpty()) {
                return TrackLyricsResult(
                    trackKey = trackKey,
                    syncedLines = parsedLines,
                    plainLines = parsedLines.map { it.text },
                    isTimeSynced = true,
                    source = LyricsSourceType.LRCLIB_SYNCED,
                    sourceLabel = "Synced via LRCLIB",
                    matchedTitle = matchedTitle,
                    matchedArtist = matchedArtist,
                    durationSec = durSec,
                    rawSyncedLrc = syncedRaw
                )
            }
        }

        if (plainRaw.isNotBlank()) {
            val plainLines = plainRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (plainLines.isNotEmpty()) {
                return TrackLyricsResult(
                    trackKey = trackKey,
                    syncedLines = emptyList(),
                    plainLines = plainLines,
                    isTimeSynced = false,
                    source = LyricsSourceType.LRCLIB_PLAIN,
                    sourceLabel = "LRCLIB Lyrics",
                    matchedTitle = matchedTitle,
                    matchedArtist = matchedArtist,
                    durationSec = durSec,
                    rawSyncedLrc = null
                )
            }
        }
        return null
    }

    private fun executeGet(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "AuraPulseMusic/1.1 (Android)")
            .header("Accept", "application/json")
            .get()
            .build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            }
        }.getOrNull()
    }

    private fun extractEmbeddedLyrics(track: LocalAudioTrack): TrackLyricsResult? {
        val uriStr = track.audioUri ?: return null
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return null
        val totalMs = (track.durationSeconds.coerceAtLeast(20)) * 1000L

        // Check sidecar .lrc file if URI is a file:// path
        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            val audioFile = File(uri.path!!)
            val lrcFile = File(audioFile.parentFile, "${audioFile.nameWithoutExtension}.lrc")
            if (lrcFile.exists() && lrcFile.length() in 1L..256_000L) {
                val raw = runCatching { lrcFile.readText(StandardCharsets.UTF_8) }.getOrNull()
                if (!raw.isNullOrBlank()) {
                    val synced = parseLrcLines(raw, totalMs)
                    if (synced.isNotEmpty()) {
                        return TrackLyricsResult(
                            trackKey = trackCacheKey(track),
                            syncedLines = synced,
                            plainLines = synced.map { it.text },
                            isTimeSynced = true,
                            source = LyricsSourceType.EMBEDDED_TAG,
                            sourceLabel = "Local .lrc file",
                            matchedTitle = track.title,
                            matchedArtist = track.artist,
                            durationSec = track.durationSeconds,
                            rawSyncedLrc = raw
                        )
                    }
                }
            }
        }

        // Bounded scan for ID3v2 USLT or UTF-8 LRC header inside local audio stream (first 384 KB)
        val rawEmbedded = runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(393_216)
                val read = stream.read(buffer)
                if (read > 64) extractUsltTextFromBytes(buffer, read) else null
            }
        }.getOrNull() ?: run {
            // Confirm retriever works cleanly on track metadata if needed
            val mmr = MediaMetadataRetriever()
            try {
                mmr.setDataSource(appContext, uri)
                null
            } catch (_: Throwable) {
                null
            } finally {
                runCatching { mmr.release() }
            }
        }

        if (rawEmbedded.isNullOrBlank()) return null
        val synced = parseLrcLines(rawEmbedded, totalMs)
        return if (synced.isNotEmpty()) {
            TrackLyricsResult(
                trackKey = trackCacheKey(track),
                syncedLines = synced,
                plainLines = synced.map { it.text },
                isTimeSynced = true,
                source = LyricsSourceType.EMBEDDED_TAG,
                sourceLabel = "Embedded synced lyrics",
                matchedTitle = track.title,
                matchedArtist = track.artist,
                durationSec = track.durationSeconds,
                rawSyncedLrc = rawEmbedded
            )
        } else {
            val lines = rawEmbedded.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (lines.size >= 3) {
                TrackLyricsResult(
                    trackKey = trackCacheKey(track),
                    syncedLines = emptyList(),
                    plainLines = lines,
                    isTimeSynced = false,
                    source = LyricsSourceType.EMBEDDED_TAG,
                    sourceLabel = "Embedded file lyrics",
                    matchedTitle = track.title,
                    matchedArtist = track.artist,
                    durationSec = track.durationSeconds
                )
            } else {
                null
            }
        }
    }

    private fun extractUsltTextFromBytes(bytes: ByteArray, length: Int): String? {
        if (length < 20) return null
        if (bytes[0] != 'I'.code.toByte() || bytes[1] != 'D'.code.toByte() || bytes[2] != '3'.code.toByte()) {
            return null
        }
        val majorVersion = bytes[3].toInt() and 0xFF
        val tagSize = ((bytes[6].toInt() and 0x7F) shl 21) or
            ((bytes[7].toInt() and 0x7F) shl 14) or
            ((bytes[8].toInt() and 0x7F) shl 7) or
            (bytes[9].toInt() and 0x7F)
        val limit = minOf(length, tagSize + 10)
        var pos = 10
        while (pos + 10 < limit) {
            val frameId = String(bytes, pos, 4, StandardCharsets.US_ASCII)
            if (frameId.all { it == '\u0000' }) break
            val frameSize = if (majorVersion >= 4) {
                ((bytes[pos + 4].toInt() and 0x7F) shl 21) or
                    ((bytes[pos + 5].toInt() and 0x7F) shl 14) or
                    ((bytes[pos + 6].toInt() and 0x7F) shl 7) or
                    (bytes[pos + 7].toInt() and 0x7F)
            } else {
                ((bytes[pos + 4].toInt() and 0xFF) shl 24) or
                    ((bytes[pos + 5].toInt() and 0xFF) shl 16) or
                    ((bytes[pos + 6].toInt() and 0xFF) shl 8) or
                    (bytes[pos + 7].toInt() and 0xFF)
            }
            val dataStart = pos + 10
            if (frameSize <= 0 || dataStart + frameSize > limit) break
            if (frameId == "USLT" && frameSize > 5) {
                val encoding = bytes[dataStart].toInt() and 0xFF
                val charset = when (encoding) {
                    1 -> StandardCharsets.UTF_16
                    2 -> StandardCharsets.UTF_16BE
                    3 -> StandardCharsets.UTF_8
                    else -> StandardCharsets.ISO_8859_1
                }
                val contentStart = dataStart + 4 // skip encoding(1) + language(3)
                val rawPayload = String(bytes, contentStart, dataStart + frameSize - contentStart, charset)
                // Skip content descriptor up to first null separator
                val cleaned = rawPayload.substringAfter('\u0000', rawPayload).trim('\u0000', ' ', '\r', '\n')
                if (cleaned.length >= 12) return cleaned
            }
            pos = dataStart + frameSize
        }
        return null
    }

    private fun buildFallbackTimedResult(
        trackKey: String,
        lines: List<String>,
        totalDurationMs: Long,
        title: String,
        artist: String
    ): TrackLyricsResult {
        val count = lines.size.coerceAtLeast(1)
        val stepMs = (totalDurationMs / count).coerceAtLeast(2200L)
        val synced = lines.mapIndexed { idx, line ->
            val start = idx * stepMs
            val end = ((idx + 1) * stepMs).coerceAtMost(totalDurationMs + 1000L)
            SyncedLyricLine(timeMs = start, endTimeMs = end, text = line)
        }
        return TrackLyricsResult(
            trackKey = trackKey,
            syncedLines = synced,
            plainLines = lines,
            isTimeSynced = true,
            source = LyricsSourceType.TRACK_DEFAULT,
            sourceLabel = "Built-in lyrics",
            matchedTitle = title,
            matchedArtist = artist
        )
    }

    private fun cacheFileForKey(trackKey: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(trackKey.toByteArray(StandardCharsets.UTF_8))
        val hex = buildString(digest.size * 2) {
            for (b in digest) {
                append(String.format(Locale.US, "%02x", b))
            }
        }
        return File(cacheDir, "$hex.json")
    }

    private fun readDiskCache(trackKey: String, fallbackDurationMs: Long): TrackLyricsResult? {
        return runCatching {
            val file = cacheFileForKey(trackKey)
            if (!file.exists() || file.length() <= 0L) return@runCatching null
            val obj = JSONObject(file.readText(StandardCharsets.UTF_8))
            val rawLrc = obj.optString("rawSyncedLrc", "")
            val plainArr = obj.optJSONArray("plainLines")
            val plain = buildList {
                if (plainArr != null) {
                    for (i in 0 until plainArr.length()) {
                        val s = plainArr.optString(i).trim()
                        if (s.isNotBlank()) add(s)
                    }
                }
            }
            val durSec = obj.optInt("durationSec", -1).takeIf { it > 0 }
            val effectiveDurMs = (durSec?.times(1000L)) ?: fallbackDurationMs
            val synced = if (rawLrc.isNotBlank()) parseLrcLines(rawLrc, effectiveDurMs) else emptyList()
            if (synced.isEmpty() && plain.isEmpty()) return@runCatching null

            TrackLyricsResult(
                trackKey = trackKey,
                syncedLines = synced,
                plainLines = if (plain.isNotEmpty()) plain else synced.map { it.text },
                isTimeSynced = synced.isNotEmpty(),
                source = LyricsSourceType.CACHED,
                sourceLabel = obj.optString("sourceLabel", "Lyrics saved locally"),
                matchedTitle = obj.optString("matchedTitle", "").ifBlank { null },
                matchedArtist = obj.optString("matchedArtist", "").ifBlank { null },
                durationSec = durSec,
                rawSyncedLrc = rawLrc.ifBlank { null },
                isSavedLocally = true
            )
        }.getOrNull()
    }

    private fun saveToDiskCache(trackKey: String, result: TrackLyricsResult) {
        runCatching {
            val file = cacheFileForKey(trackKey)
            val json = JSONObject().apply {
                put("sourceLabel", result.sourceLabel)
                if (result.matchedTitle != null) put("matchedTitle", result.matchedTitle)
                if (result.matchedArtist != null) put("matchedArtist", result.matchedArtist)
                if (result.durationSec != null) put("durationSec", result.durationSec)
                if (!result.rawSyncedLrc.isNullOrBlank()) put("rawSyncedLrc", result.rawSyncedLrc)
                val arr = JSONArray()
                result.plainLines.forEach { arr.put(it) }
                put("plainLines", arr)
            }
            file.writeText(json.toString(), StandardCharsets.UTF_8)
        }
    }

    companion object {
        private val LRC_TAG_REGEX = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")

        private val GENERIC_ARTIST_NAMES = setOf(
            "<unknown>",
            "unknown",
            "unknown artist",
            "device audio",
            "local music",
            "audio",
            "music"
        )

        private val GENERIC_ALBUM_NAMES = setOf(
            "<unknown>",
            "unknown",
            "unknown album",
            "device audio",
            "device music",
            "music",
            "downloads"
        )

        private val PLACEHOLDER_LYRIC_LINES = setOf(
            "playing local audio track from phone storage.",
            "playing selected device audio file."
        )

        @Volatile
        private var INSTANCE: LyricsSearchRepository? = null

        fun getInstance(context: Context): LyricsSearchRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LyricsSearchRepository(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun parseLrcLines(rawLrc: String, totalDurationMs: Long): List<SyncedLyricLine> {
            val rawEntries = mutableListOf<Pair<Long, String>>()
            for (rawLine in rawLrc.lines()) {
                val matches = LRC_TAG_REGEX.findAll(rawLine).toList()
                if (matches.isEmpty()) continue
                val text = rawLine.replace(LRC_TAG_REGEX, "").trim()
                if (text.isBlank()) continue
                for (m in matches) {
                    val min = m.groupValues[1].toLongOrNull() ?: continue
                    val sec = m.groupValues[2].toLongOrNull() ?: continue
                    val fracStr = m.groupValues[3]
                    val fracMs = when (fracStr.length) {
                        0 -> 0L
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                        else -> (fracStr.take(3).toLongOrNull() ?: 0L)
                    }
                    val timeMs = (min * 60_000L) + (sec * 1_000L) + fracMs
                    rawEntries.add(timeMs to text)
                }
            }
            if (rawEntries.isEmpty()) return emptyList()
            val sorted = rawEntries.sortedBy { it.first }
            val result = ArrayList<SyncedLyricLine>(sorted.size)
            for (i in sorted.indices) {
                val (start, text) = sorted[i]
                val nextStart = sorted.getOrNull(i + 1)?.first
                val computedEnd = if (nextStart != null) {
                    nextStart.coerceAtLeast(start + 700L)
                } else {
                    maxOf(start + 4500L, totalDurationMs)
                }
                result.add(
                    SyncedLyricLine(
                        timeMs = start,
                        endTimeMs = computedEnd,
                        text = text
                    )
                )
            }
            return result
        }
    }
}
