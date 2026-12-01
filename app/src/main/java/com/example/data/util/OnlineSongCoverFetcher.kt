package com.example.data.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.model.LocalAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class SongCoverResult(
    val fileUri: String,
    val width: Int,
    val height: Int,
    val provider: String,
    val fromCache: Boolean
)

private data class SongCoverCandidate(
    val url: String,
    val provider: String,
    val metadataScore: Int
)

private data class DecodedCoverCandidate(
    val bytes: ByteArray,
    val width: Int,
    val height: Int,
    val url: String,
    val provider: String,
    val metadataScore: Int
)

/**
 * Resolves and caches the highest-resolution square song/album cover art (up to 3000x3000)
 * using key-free HTTPS music catalogs (Apple iTunes Search, Deezer Search, MusicBrainz/CAA)
 * whenever a track lacks embedded or local MediaStore artwork.
 */
object OnlineSongCoverFetcher {

    private const val COVERS_DIR_NAME = "hd_song_covers"
    private const val PREFS_NAME = "hd_song_cover_index"
    private const val MIN_SIZE_PX = 500
    private const val ULTRA_HD_THRESHOLD_PX = 1400
    private const val MIN_SQUARE_RATIO = 0.80f
    private const val MAX_SQUARE_RATIO = 1.25f
    private const val MAX_JSON_BYTES = 512 * 1024
    private const val MAX_IMAGE_BYTES = 12 * 1024 * 1024
    private const val NO_MATCH_TTL_MS = 24L * 60L * 60L * 1000L

    private val networkSemaphore = Semaphore(permits = 2)
    private val inFlightMutexes = ConcurrentHashMap<String, Mutex>()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val genericArtists = setOf(
        "unknown",
        "<unknown>",
        "unknown artist",
        "local device music",
        "local artist",
        "various artists",
        "various",
        "audio",
        "music",
        "device audio",
        "phone storage",
        "فنان غير معروف"
    )

    private val genericAlbums = setOf(
        "unknown",
        "<unknown>",
        "unknown album",
        "storage",
        "phone storage",
        "device audio",
        "device music",
        "imported files",
        "download",
        "downloads",
        "music",
        "whatsapp audio",
        "telegram audio",
        "recordings",
        "voice recorder"
    )

    private val genericRecordingRegex = Regex(
        """^(aud|ptt|rec|voice|recording|audio[\s_-]*track|track|sound|memo|call[\s_-]*recording|whatsapp[\s_-]*audio|vn)[\s_#-]*\d*.*$""",
        RegexOption.IGNORE_CASE
    )

    fun buildTrackCoverKey(track: LocalAudioTrack): String {
        val rawUri = track.audioUri?.trim().orEmpty()
        if (rawUri.isNotEmpty()) {
            return "uri::$rawUri"
        }
        return "id::${track.id}::${track.title.trim().lowercase(Locale.ROOT)}::${track.artist.trim().lowercase(Locale.ROOT)}"
    }

    fun getCachedCoverUriIfExists(context: Context, track: LocalAudioTrack): String? {
        val appContext = context.applicationContext
        val key = buildTrackCoverKey(track)
        val hashed = sha256Hex(key)
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedPath = prefs.getString("path_$hashed", null)
        if (!savedPath.isNullOrBlank()) {
            val f = File(savedPath)
            if (f.exists() && f.length() > 1024L) {
                return Uri.fromFile(f).toString()
            }
        }
        val directFile = File(File(appContext.filesDir, COVERS_DIR_NAME), "$hashed.jpg")
        if (directFile.exists() && directFile.length() > 1024L) {
            return Uri.fromFile(directFile).toString()
        }
        return null
    }

    fun applyCachedCovers(context: Context, tracks: List<LocalAudioTrack>): List<LocalAudioTrack> {
        if (tracks.isEmpty()) return tracks
        return tracks.map { track ->
            val cachedUri = getCachedCoverUriIfExists(context, track)
            if (!cachedUri.isNullOrBlank() && track.albumArtUri != cachedUri) {
                track.copy(albumArtUri = cachedUri)
            } else {
                track
            }
        }
    }

    suspend fun saveCustomCoverFromUri(
        context: Context,
        track: LocalAudioTrack,
        sourceUri: Uri
    ): SongCoverResult? = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val key = buildTrackCoverKey(track)
        val hashed = sha256Hex(key)
        val mutex = inFlightMutexes.getOrPut(hashed) { Mutex() }

        mutex.withLock {
            val rawBytes = try {
                appContext.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    readStreamCapped(stream, MAX_IMAGE_BYTES)
                }
            } catch (_: Exception) {
                null
            } ?: return@withLock null

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
            val w = boundsOpts.outWidth
            val h = boundsOpts.outHeight
            if (w <= 0 || h <= 0) return@withLock null

            val savedFile = persistCoverAtomically(appContext, hashed, rawBytes) ?: return@withLock null
            val fileUri = Uri.fromFile(savedFile).toString()
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString("path_$hashed", savedFile.absolutePath)
                .putInt("w_$hashed", w)
                .putInt("h_$hashed", h)
                .putString("prov_$hashed", "Custom")
                .remove("nomatch_$hashed")
                .apply()

            SongCoverResult(
                fileUri = fileUri,
                width = w,
                height = h,
                provider = "Custom",
                fromCache = false
            )
        }
    }

    fun clearCachedCover(context: Context, track: LocalAudioTrack) {
        val appContext = context.applicationContext
        val key = buildTrackCoverKey(track)
        val hashed = sha256Hex(key)
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val path = prefs.getString("path_$hashed", null)
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
        runCatching { File(File(appContext.filesDir, COVERS_DIR_NAME), "$hashed.jpg").delete() }
        prefs.edit()
            .remove("path_$hashed")
            .remove("w_$hashed")
            .remove("h_$hashed")
            .remove("prov_$hashed")
            .remove("nomatch_$hashed")
            .apply()
    }

    suspend fun resolveAndCacheSongCover(
        context: Context,
        track: LocalAudioTrack,
        forceRefresh: Boolean = false
    ): SongCoverResult? = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val key = buildTrackCoverKey(track)
        val hashed = sha256Hex(key)
        val mutex = inFlightMutexes.getOrPut(hashed) { Mutex() }

        mutex.withLock {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            if (!forceRefresh) {
                // 1. Return previously fetched HD cover if already cached on disk
                val cachedPath = prefs.getString("path_$hashed", null)
                if (!cachedPath.isNullOrBlank()) {
                    val file = File(cachedPath)
                    if (file.exists() && file.length() > 1024L) {
                        val w = prefs.getInt("w_$hashed", 0)
                        val h = prefs.getInt("h_$hashed", 0)
                        val provider = prefs.getString("prov_$hashed", "Cached") ?: "Cached"
                        return@withLock SongCoverResult(
                            fileUri = Uri.fromFile(file).toString(),
                            width = w,
                            height = h,
                            provider = provider,
                            fromCache = true
                        )
                    }
                }

                // 2. Skip if song ALREADY has embedded or MediaStore local cover art
                if (LocalMediaScanner.extractAudioCoverArt(appContext, track.audioUri, track.albumArtUri) != null) {
                    return@withLock null
                }

                // 3. Respect short no-match backoff TTL so unreachable/unmatched items don't spam network
                val noMatchAt = prefs.getLong("nomatch_$hashed", 0L)
                if (noMatchAt > 0L && (System.currentTimeMillis() - noMatchAt) < NO_MATCH_TTL_MS) {
                    return@withLock null
                }
            }

            val (cleanTitle, cleanArtist, cleanAlbum) = cleanTrackMetadata(track)
            if (cleanTitle.isBlank()) {
                return@withLock null
            }
            if (!forceRefresh && isGenericVoiceOrRecording(cleanTitle, cleanArtist)) {
                return@withLock null
            }

            networkSemaphore.withPermit {
                val rawCandidates = mutableListOf<SongCoverCandidate>()
                rawCandidates += queryItunesCandidates(cleanTitle, cleanArtist, cleanAlbum)
                rawCandidates += queryDeezerCandidates(cleanTitle, cleanArtist)

                if (rawCandidates.isEmpty()) {
                    rawCandidates += queryMusicBrainzCandidates(cleanTitle, cleanArtist)
                }

                if (rawCandidates.isEmpty()) {
                    prefs.edit().putLong("nomatch_$hashed", System.currentTimeMillis()).apply()
                    return@withLock null
                }

                // Sort by metadata match first, then evaluate top matches and pick the highest resolution valid cover
                val orderedCandidates = rawCandidates
                    .sortedByDescending { it.metadataScore }
                    .distinctBy { it.url }
                    .take(8)

                var bestDecoded: DecodedCoverCandidate? = null
                val triedUrls = HashSet<String>()

                for (candidate in orderedCandidates) {
                    val resolutionUrls = expandToResolutionTiers(candidate.url, candidate.provider)
                    for (url in resolutionUrls) {
                        if (!triedUrls.add(url)) continue
                        val bytes = downloadCappedBytes(url, MAX_IMAGE_BYTES) ?: continue
                        if (!OnlineFolderCoverFetcher.hasValidImageHeader(bytes)) continue

                        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                        val w = opts.outWidth
                        val h = opts.outHeight
                        if (!isSquareHighResValid(w, h)) continue

                        val current = DecodedCoverCandidate(
                            bytes = bytes,
                            width = w,
                            height = h,
                            url = url,
                            provider = candidate.provider,
                            metadataScore = candidate.metadataScore
                        )
                        val best = bestDecoded
                        if (best == null ||
                            (current.metadataScore >= best.metadataScore - 10 && (w.toLong() * h) > (best.width.toLong() * best.height))
                        ) {
                            bestDecoded = current
                        }
                        // Found valid image for this candidate URL tier -> stop probing lower res tiers of same candidate
                        break
                    }

                    // If we already found a top-matched Ultra-HD image (>= 1400px), no need to hit further fallbacks
                    val currentBest = bestDecoded
                    if (currentBest != null &&
                        minOf(currentBest.width, currentBest.height) >= ULTRA_HD_THRESHOLD_PX &&
                        currentBest.metadataScore >= 60
                    ) {
                        break
                    }
                }

                val winner = bestDecoded
                if (winner == null) {
                    prefs.edit().putLong("nomatch_$hashed", System.currentTimeMillis()).apply()
                    return@withLock null
                }

                val savedFile = persistCoverAtomically(appContext, hashed, winner.bytes) ?: return@withLock null
                val fileUri = Uri.fromFile(savedFile).toString()
                prefs.edit()
                    .putString("path_$hashed", savedFile.absolutePath)
                    .putInt("w_$hashed", winner.width)
                    .putInt("h_$hashed", winner.height)
                    .putString("prov_$hashed", winner.provider)
                    .remove("nomatch_$hashed")
                    .apply()

                SongCoverResult(
                    fileUri = fileUri,
                    width = winner.width,
                    height = winner.height,
                    provider = winner.provider,
                    fromCache = false
                )
            }
        }
    }

    private fun cleanTrackMetadata(track: LocalAudioTrack): Triple<String, String, String> {
        var title = cleanFragment(track.title)
        var artist = cleanFragment(track.artist)
        var album = cleanFragment(track.album)

        if (artist.lowercase(Locale.ROOT) in genericArtists) {
            artist = ""
        }
        if (album.lowercase(Locale.ROOT) in genericAlbums) {
            album = ""
        }

        if (artist.isBlank()) {
            val split = Regex("""^(.+?)\s+[-–—]\s+(.+)$""").find(title)
            if (split != null) {
                val left = split.groupValues[1].trim()
                val right = split.groupValues[2].trim()
                if (left.length in 2..48 && right.isNotBlank() && left.lowercase(Locale.ROOT) !in genericArtists) {
                    artist = left
                    title = right
                }
            }
        } else if (title.contains(" - ")) {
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

        // Strip trailing featured artist clauses inside title for cleaner search hit rate
        title = title
            .replace(Regex("""[\[(]\s*(feat\.?|ft\.?|featuring)\s+[^)\]]+[\])]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+(feat\.?|ft\.?|featuring)\s+.+$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()

        return Triple(title, artist, album)
    }

    private fun cleanFragment(raw: String): String {
        var text = raw.trim()
        text = text.replace(Regex("""\.(mp3|m4a|aac|flac|wav|ogg|opus|wma|3gp|amr)$""", RegexOption.IGNORE_CASE), "")
        text = text.replace('_', ' ')
        text = text.replace(Regex("""^\d{1,3}\s*[-._)]\s+"""), "")
        text = text.replace(
            Regex(
                """[\[(]\s*(official(\s+(music\s+)?(video|audio|lyric\s*video|visualizer|clip))?|lyrics?|paroles?|audio|video|hq|hd|4k|uhd|320\s*kbps|256\s*kbps|128\s*kbps|mp3|flac|remaster(ed)?(\s+\d{4})?|explicit|clean|slowed(\s*\+\s*reverb)?|sped\s*up|bass\s*boosted)\s*[\])]""",
                RegexOption.IGNORE_CASE
            ),
            ""
        )
        text = text.replace(Regex("""\s{2,}"""), " ")
        return text.trim('-', ' ', '|', ':')
    }

    private fun isGenericVoiceOrRecording(title: String, artist: String): Boolean {
        if (artist.isNotBlank()) return false
        val trimmed = title.trim()
        val alphaCount = trimmed.count { Character.isLetter(it) }
        if (alphaCount < 2) return true
        return genericRecordingRegex.matches(trimmed)
    }

    private fun isSquareHighResValid(width: Int, height: Int): Boolean {
        if (width < MIN_SIZE_PX || height < MIN_SIZE_PX) return false
        val ratio = width.toFloat() / height.toFloat()
        return ratio in MIN_SQUARE_RATIO..MAX_SQUARE_RATIO
    }

    /**
     * Expands a catalog artwork URL into descending resolution candidates so we always store
     * the crispest master art available (up to 3000x3000 on Apple Music / mzstatic, 1400px on Deezer).
     */
    private fun expandToResolutionTiers(rawUrl: String, provider: String): List<String> {
        val httpsUrl = rawUrl.trim().let {
            if (it.startsWith("http://", ignoreCase = true)) "https://${it.substring(7)}" else it
        }
        if (!httpsUrl.startsWith("https://", ignoreCase = true)) return emptyList()

        if (httpsUrl.contains("mzstatic.com/", ignoreCase = true)) {
            val regex = Regex("""/\d{2,4}x\d{2,4}[a-zA-Z-]*(\.[a-zA-Z0-9]+)$""")
            if (regex.containsMatchIn(httpsUrl)) {
                return listOf(
                    httpsUrl.replace(regex, "/3000x3000bb$1"),
                    httpsUrl.replace(regex, "/1400x1400bb$1"),
                    httpsUrl.replace(regex, "/1000x1000bb$1"),
                    httpsUrl.replace(regex, "/600x600bb$1")
                ).distinct()
            }
        }

        if (httpsUrl.contains("dzcdn.net/", ignoreCase = true) || provider.contains("Deezer", ignoreCase = true)) {
            val regex = Regex("""/\d{3,4}x\d{3,4}(-[^/]+)$""")
            if (regex.containsMatchIn(httpsUrl)) {
                return listOf(
                    httpsUrl.replace(regex, "/1400x1400$1"),
                    httpsUrl.replace(regex, "/1000x1000$1"),
                    httpsUrl
                ).distinct()
            }
        }

        return listOf(httpsUrl)
    }

    private fun queryItunesCandidates(
        title: String,
        artist: String,
        album: String
    ): List<SongCoverCandidate> {
        val queries = linkedSetOf<Pair<String, String>>()
        if (artist.isNotBlank()) {
            queries += "$artist $title" to "song"
        }
        queries += title to "song"
        if (album.isNotBlank() && artist.isNotBlank()) {
            queries += "$artist $album" to "album"
        }

        val collected = mutableListOf<SongCoverCandidate>()
        for ((term, entity) in queries) {
            try {
                val encoded = URLEncoder.encode(term, "UTF-8")
                val body = downloadText("https://itunes.apple.com/search?term=$encoded&entity=$entity&limit=6")
                    ?: continue
                val results = JSONObject(body).optJSONArray("results") ?: continue
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val art = obj.optString("artworkUrl100").orEmpty()
                    if (art.isBlank()) continue
                    val rTrack = obj.optString("trackName").ifBlank { obj.optString("collectionName") }
                    val rArtist = obj.optString("artistName")
                    val score = computeMatchScore(title, artist, rTrack, rArtist) + (if (entity == "song") 10 else 0)
                    collected += SongCoverCandidate(
                        url = art,
                        provider = "Apple Music",
                        metadataScore = score
                    )
                }
                if (collected.any { it.metadataScore >= 75 }) break
            } catch (_: Exception) {
            }
        }
        return collected
    }

    private fun queryDeezerCandidates(title: String, artist: String): List<SongCoverCandidate> {
        val queries = linkedSetOf<String>()
        if (artist.isNotBlank()) {
            queries += "$artist $title"
        }
        queries += title

        val collected = mutableListOf<SongCoverCandidate>()
        for (q in queries) {
            try {
                val encoded = URLEncoder.encode(q, "UTF-8")
                val body = downloadText("https://api.deezer.com/search?q=$encoded&limit=6") ?: continue
                val data = JSONObject(body).optJSONArray("data") ?: continue
                for (i in 0 until data.length()) {
                    val item = data.optJSONObject(i) ?: continue
                    val rTitle = item.optString("title_short").ifBlank { item.optString("title") }
                    val rArtist = item.optJSONObject("artist")?.optString("name").orEmpty()
                    val albumObj = item.optJSONObject("album") ?: continue
                    val coverUrl = albumObj.optString("cover_xl").ifBlank { albumObj.optString("cover_big") }
                    if (coverUrl.isBlank() || coverUrl.contains("cover//")) continue

                    val score = computeMatchScore(title, artist, rTitle, rArtist)
                    collected += SongCoverCandidate(
                        url = coverUrl,
                        provider = "Deezer",
                        metadataScore = score
                    )
                }
                if (collected.any { it.metadataScore >= 75 }) break
            } catch (_: Exception) {
            }
        }
        return collected
    }

    private fun queryMusicBrainzCandidates(title: String, artist: String): List<SongCoverCandidate> {
        return try {
            val lucene = buildString {
                append("recording:\"")
                append(title.replace("\"", ""))
                append("\"")
                if (artist.isNotBlank()) {
                    append(" AND artist:\"")
                    append(artist.replace("\"", ""))
                    append("\"")
                }
            }
            val encoded = URLEncoder.encode(lucene, "UTF-8")
            val body = downloadText("https://musicbrainz.org/ws/2/recording/?query=$encoded&limit=4&fmt=json")
                ?: return emptyList()
            val recordings = JSONObject(body).optJSONArray("recordings") ?: return emptyList()
            buildList {
                for (i in 0 until recordings.length()) {
                    val rec = recordings.optJSONObject(i) ?: continue
                    val recTitle = rec.optString("title")
                    val releases = rec.optJSONArray("releases") ?: continue
                    val score = computeMatchScore(title, artist, recTitle, artist)
                    for (r in 0 until minOf(releases.length(), 2)) {
                        val releaseId = releases.optJSONObject(r)?.optString("id").orEmpty()
                        if (releaseId.isNotBlank()) {
                            add(
                                SongCoverCandidate(
                                    url = "https://coverartarchive.org/release/$releaseId/front-1200",
                                    provider = "CoverArtArchive",
                                    metadataScore = score
                                )
                            )
                            add(
                                SongCoverCandidate(
                                    url = "https://coverartarchive.org/release/$releaseId/front",
                                    provider = "CoverArtArchive",
                                    metadataScore = score - 2
                                )
                            )
                        }
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun computeMatchScore(
        targetTitle: String,
        targetArtist: String,
        candidateTitle: String,
        candidateArtist: String
    ): Int {
        val normTargetTitle = normalizeForComparison(targetTitle)
        val normCandTitle = normalizeForComparison(candidateTitle)
        val normTargetArtist = normalizeForComparison(targetArtist)
        val normCandArtist = normalizeForComparison(candidateArtist)

        var score = 0
        if (normTargetTitle.isNotEmpty() && normCandTitle.isNotEmpty()) {
            when {
                normTargetTitle == normCandTitle -> score += 60
                normCandTitle.contains(normTargetTitle) || normTargetTitle.contains(normCandTitle) -> score += 40
                else -> {
                    val targetTokens = normTargetTitle.split(' ').filter { it.length > 1 }.toSet()
                    val candTokens = normCandTitle.split(' ').filter { it.length > 1 }.toSet()
                    val overlap = targetTokens.intersect(candTokens).size
                    if (overlap > 0 && targetTokens.isNotEmpty()) {
                        score += ((overlap.toFloat() / targetTokens.size) * 35f).toInt()
                    } else {
                        score -= 20
                    }
                }
            }
        }

        if (normTargetArtist.isNotEmpty() && normCandArtist.isNotEmpty()) {
            when {
                normTargetArtist == normCandArtist -> score += 40
                normCandArtist.contains(normTargetArtist) || normTargetArtist.contains(normCandArtist) -> score += 28
                else -> {
                    val tTokens = normTargetArtist.split(' ').filter { it.length > 1 }.toSet()
                    val cTokens = normCandArtist.split(' ').filter { it.length > 1 }.toSet()
                    if (tTokens.intersect(cTokens).isNotEmpty()) score += 18 else score -= 10
                }
            }
        }
        return score
    }

    private fun normalizeForComparison(text: String): String {
        return text.trim()
            .lowercase(Locale.ROOT)
            // Normalize Arabic alef & teh marbuta & diacritics for accurate Arabic song matching
            .replace(Regex("""[\u064B-\u065F\u0670]"""), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun downloadText(url: String): String? {
        val bytes = downloadCappedBytes(url, MAX_JSON_BYTES) ?: return null
        return bytes.toString(Charsets.UTF_8)
    }

    private fun downloadCappedBytes(url: String, maxBytes: Int): ByteArray? {
        if (!url.startsWith("https://", ignoreCase = true)) return null
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "VideoPulsePlayer/1.1 (Android)")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val contentLength = response.header("Content-Length")?.toLongOrNull() ?: -1L
                if (contentLength > maxBytes) return null
                readStreamCapped(response.body?.byteStream(), maxBytes)
            }
        } catch (_: IOException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun readStreamCapped(stream: java.io.InputStream?, maxBytes: Int): ByteArray? {
        if (stream == null) return null
        val buffer = ByteArray(8192)
        val output = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun persistCoverAtomically(context: Context, hashedKey: String, bytes: ByteArray): File? {
        return try {
            val dir = File(context.applicationContext.filesDir, COVERS_DIR_NAME)
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val targetFile = File(dir, "$hashedKey.jpg")
            val tempFile = File(dir, "$hashedKey.tmp")
            tempFile.writeBytes(bytes)
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile
        } catch (_: Exception) {
            null
        }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
