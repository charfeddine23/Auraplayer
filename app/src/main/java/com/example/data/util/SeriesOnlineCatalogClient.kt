package com.example.data.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

enum class SeriesSearchCategory {
    ALL,
    TV_SHOWS,
    ANIME
}

data class OnlineSeriesSearchResult(
    val seriesId: String,
    val sourceProvider: String,
    val externalId: Int,
    val malId: Int = 0,
    val title: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val overview: String,
    val genresText: String,
    val statusText: String,
    val networkName: String,
    val rating: Float,
    val averageRuntimeMinutes: Int,
    val yearText: String,
    val estimatedEpisodeCount: Int = 0,
    val isAnime: Boolean = false
)

data class OnlineEpisodeEntry(
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val overview: String,
    val airDate: String,
    val runtimeMinutes: Int,
    val stillUrl: String?
)

data class OnlineSeriesFullPayload(
    val series: OnlineSeriesSearchResult,
    val episodes: List<OnlineEpisodeEntry>,
    val totalSeasonsCount: Int
)

object SeriesOnlineCatalogClient {

    private const val MAX_JSON_BYTES = 3 * 1024 * 1024

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun fetchTrendingCatalog(category: SeriesSearchCategory): List<OnlineSeriesSearchResult> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                val tvDeferred = async {
                    if (category == SeriesSearchCategory.ANIME) emptyList() else fetchTrendingTvMaze()
                }
                val animeDeferred = async {
                    if (category == SeriesSearchCategory.TV_SHOWS) emptyList() else fetchTrendingAniList()
                }
                val tvList = tvDeferred.await()
                val animeList = animeDeferred.await()
                interleaveAndDeduplicate(tvList, animeList, maxResults = 24)
            }
        }

    suspend fun searchSeries(
        query: String,
        category: SeriesSearchCategory
    ): List<OnlineSeriesSearchResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext fetchTrendingCatalog(category)

        coroutineScope {
            val tvDeferred = async {
                if (category == SeriesSearchCategory.ANIME) emptyList() else searchTvMaze(cleanQuery)
            }
            val aniListDeferred = async {
                if (category == SeriesSearchCategory.TV_SHOWS) emptyList() else searchAniList(cleanQuery)
            }
            val tvList = tvDeferred.await()
            val aniListResults = aniListDeferred.await()
            val animeFinal = if (aniListResults.isNotEmpty() || category == SeriesSearchCategory.TV_SHOWS) {
                aniListResults
            } else {
                searchJikan(cleanQuery)
            }
            interleaveAndDeduplicate(tvList, animeFinal, maxResults = 28)
        }
    }

    suspend fun fetchSeriesFullDetails(seed: OnlineSeriesSearchResult): OnlineSeriesFullPayload =
        withContext(Dispatchers.IO) {
            when (seed.sourceProvider.uppercase()) {
                "TVMAZE" -> fetchTvMazeFull(seed)
                "ANILIST" -> fetchAniListFull(seed)
                "JIKAN" -> fetchJikanFull(seed)
                else -> OnlineSeriesFullPayload(seed, emptyList(), 1)
            }
        }

    private fun fetchTrendingTvMaze(): List<OnlineSeriesSearchResult> {
        val body = downloadText("https://api.tvmaze.com/shows?page=0") ?: return emptyList()
        return try {
            val arr = JSONArray(body)
            val parsed = mutableListOf<Pair<Double, OnlineSeriesSearchResult>>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val ratingAvg = obj.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
                val weight = obj.optDouble("weight", 0.0)
                val item = parseTvMazeShowObject(obj) ?: continue
                if (!item.posterUrl.isNullOrBlank()) {
                    parsed += (ratingAvg * 15.0 + weight) to item
                }
            }
            parsed.sortedByDescending { it.first }
                .take(14)
                .map { it.second }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun searchTvMaze(query: String): List<OnlineSeriesSearchResult> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = downloadText("https://api.tvmaze.com/search/shows?q=$encoded") ?: return emptyList()
        return try {
            val arr = JSONArray(body)
            buildList {
                val limit = minOf(arr.length(), 14)
                for (i in 0 until limit) {
                    val showObj = arr.optJSONObject(i)?.optJSONObject("show") ?: continue
                    parseTvMazeShowObject(showObj)?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseTvMazeShowObject(show: JSONObject): OnlineSeriesSearchResult? {
        val id = show.optInt("id", -1)
        val name = show.optString("name", "").trim()
        if (id <= 0 || name.isBlank()) return null

        val imageObj = show.optJSONObject("image")
        val posterUrl = upgradeHttps(
            imageObj?.optString("original").takeIf { !it.isNullOrBlank() }
                ?: imageObj?.optString("medium").orEmpty()
        ).ifBlank { null }

        val genresArr = show.optJSONArray("genres")
        val genres = buildList {
            if (genresArr != null) {
                for (g in 0 until minOf(genresArr.length(), 3)) {
                    val txt = genresArr.optString(g, "").trim()
                    if (txt.isNotBlank()) add(txt)
                }
            }
        }
        val rating = (show.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0)
            .takeIf { !it.isNaN() }?.toFloat() ?: 0f
        val runtime = show.optInt("averageRuntime", 0).takeIf { it > 0 }
            ?: show.optInt("runtime", 42).takeIf { it > 0 }
            ?: 42
        val networkName = show.optJSONObject("network")?.optString("name")?.takeIf { it.isNotBlank() }
            ?: show.optJSONObject("webChannel")?.optString("name")?.takeIf { it.isNotBlank() }
            ?: "TV Series"
        val premiered = show.optString("premiered", "")
        val year = premiered.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) } ?: ""
        val status = show.optString("status", "Series").ifBlank { "Series" }
        val overview = stripHtml(show.optString("summary", ""))
        val isAnime = show.optString("type", "").equals("Animation", ignoreCase = true) ||
            genres.any { it.equals("Anime", ignoreCase = true) }

        return OnlineSeriesSearchResult(
            seriesId = "tvmaze:$id",
            sourceProvider = "TVMAZE",
            externalId = id,
            title = name,
            posterUrl = posterUrl,
            backdropUrl = posterUrl,
            overview = overview,
            genresText = genres.joinToString(" • ").ifBlank { if (isAnime) "Animation" else "Drama" },
            statusText = status,
            networkName = networkName,
            rating = rating,
            averageRuntimeMinutes = runtime,
            yearText = year,
            estimatedEpisodeCount = 0,
            isAnime = isAnime
        )
    }

    private fun fetchTvMazeFull(seed: OnlineSeriesSearchResult): OnlineSeriesFullPayload {
        val episodesBody = downloadText("https://api.tvmaze.com/shows/${seed.externalId}/episodes?specials=0")
        val imagesBody = downloadText("https://api.tvmaze.com/shows/${seed.externalId}/images")

        var resolvedBackdrop = seed.backdropUrl ?: seed.posterUrl
        if (!imagesBody.isNullOrBlank()) {
            try {
                val imgArr = JSONArray(imagesBody)
                var bestBg: String? = null
                var bestBanner: String? = null
                for (i in 0 until imgArr.length()) {
                    val item = imgArr.optJSONObject(i) ?: continue
                    val type = item.optString("type", "").lowercase()
                    val orig = upgradeHttps(
                        item.optJSONObject("resolutions")?.optJSONObject("original")?.optString("url").orEmpty()
                    )
                    if (orig.isNotBlank()) {
                        if (type == "background" && bestBg == null) bestBg = orig
                        if (type == "banner" && bestBanner == null) bestBanner = orig
                    }
                }
                resolvedBackdrop = bestBg ?: bestBanner ?: resolvedBackdrop
            } catch (_: Exception) {
            }
        }

        val episodes = mutableListOf<OnlineEpisodeEntry>()
        if (!episodesBody.isNullOrBlank()) {
            try {
                val arr = JSONArray(episodesBody)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val season = obj.optInt("season", 1).coerceAtLeast(1)
                    val epNum = obj.optInt("number", 0)
                    if (epNum <= 0) continue
                    val title = obj.optString("name", "").trim()
                        .ifBlank { "Episode $epNum" }
                    val airdate = obj.optString("airdate", "").trim()
                    val runtime = obj.optInt("runtime", seed.averageRuntimeMinutes)
                        .takeIf { it > 0 } ?: seed.averageRuntimeMinutes
                    val still = obj.optJSONObject("image")?.let { img ->
                        upgradeHttps(
                            img.optString("original").takeIf { it.isNotBlank() }
                                ?: img.optString("medium")
                        ).ifBlank { null }
                    }
                    val summary = stripHtml(obj.optString("summary", ""))
                    episodes += OnlineEpisodeEntry(
                        seasonNumber = season,
                        episodeNumber = epNum,
                        title = title,
                        overview = summary,
                        airDate = airdate,
                        runtimeMinutes = runtime,
                        stillUrl = still
                    )
                }
            } catch (_: Exception) {
            }
        }

        val sortedEpisodes = episodes.distinctBy { it.seasonNumber to it.episodeNumber }
            .sortedWith(compareBy<OnlineEpisodeEntry> { it.seasonNumber }.thenBy { it.episodeNumber })
        val seasonsCount = sortedEpisodes.maxOfOrNull { it.seasonNumber } ?: 1

        return OnlineSeriesFullPayload(
            series = seed.copy(
                backdropUrl = resolvedBackdrop,
                estimatedEpisodeCount = sortedEpisodes.size
            ),
            episodes = sortedEpisodes,
            totalSeasonsCount = seasonsCount
        )
    }

    private fun fetchTrendingAniList(): List<OnlineSeriesSearchResult> {
        val graphql = """
            query {
              Page(page: 1, perPage: 14) {
                media(type: ANIME, format_in: [TV, TV_SHORT, ONA], sort: [TRENDING_DESC, POPULARITY_DESC], isAdult: false) {
                  id
                  idMal
                  title { english romaji }
                  coverImage { extraLarge large }
                  bannerImage
                  description(asHtml: false)
                  genres
                  averageScore
                  episodes
                  duration
                  status
                  seasonYear
                  studios(isMain: true) { nodes { name } }
                }
              }
            }
        """.trimIndent()
        return executeAniListMediaQuery(graphql, variables = null)
    }

    private fun searchAniList(query: String): List<OnlineSeriesSearchResult> {
        val graphql = """
            query (${'$'}search: String) {
              Page(page: 1, perPage: 12) {
                media(search: ${'$'}search, type: ANIME, sort: [SEARCH_MATCH, POPULARITY_DESC], isAdult: false) {
                  id
                  idMal
                  title { english romaji }
                  coverImage { extraLarge large }
                  bannerImage
                  description(asHtml: false)
                  genres
                  averageScore
                  episodes
                  duration
                  status
                  seasonYear
                  studios(isMain: true) { nodes { name } }
                }
              }
            }
        """.trimIndent()
        val vars = JSONObject().apply { put("search", query) }
        return executeAniListMediaQuery(graphql, vars)
    }

    private fun executeAniListMediaQuery(
        graphql: String,
        variables: JSONObject?
    ): List<OnlineSeriesSearchResult> {
        return try {
            val payload = JSONObject().apply {
                put("query", graphql)
                if (variables != null) put("variables", variables)
            }
            val request = Request.Builder()
                .url("https://graphql.anilist.co")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Accept", "application/json")
                .header("User-Agent", "VideoPulsePlayer/1.0 (Android)")
                .build()
            val responseText = httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                readStreamCapped(resp.body?.byteStream(), MAX_JSON_BYTES)?.toString(Charsets.UTF_8)
                    ?: return emptyList()
            }
            val arr = JSONObject(responseText)
                .optJSONObject("data")
                ?.optJSONObject("Page")
                ?.optJSONArray("media")
                ?: return emptyList()

            buildList {
                for (i in 0 until arr.length()) {
                    val m = arr.optJSONObject(i) ?: continue
                    parseAniListMediaObject(m)?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseAniListMediaObject(m: JSONObject): OnlineSeriesSearchResult? {
        val id = m.optInt("id", -1)
        if (id <= 0) return null
        val titleObj = m.optJSONObject("title")
        val english = titleObj?.optString("english", "").orEmpty().trim()
        val romaji = titleObj?.optString("romaji", "").orEmpty().trim()
        val title = english.ifBlank { romaji }
        if (title.isBlank()) return null

        val cover = m.optJSONObject("coverImage")
        val posterUrl = upgradeHttps(
            cover?.optString("extraLarge").takeIf { !it.isNullOrBlank() }
                ?: cover?.optString("large").orEmpty()
        ).ifBlank { null }
        val bannerUrl = upgradeHttps(m.optString("bannerImage", "")).ifBlank { posterUrl }

        val genresArr = m.optJSONArray("genres")
        val genres = buildList {
            if (genresArr != null) {
                for (g in 0 until minOf(genresArr.length(), 3)) {
                    val s = genresArr.optString(g, "").trim()
                    if (s.isNotBlank()) add(s)
                }
            }
        }
        val avgScore = m.optInt("averageScore", 0)
        val rating = if (avgScore > 0) (avgScore / 10f) else 0f
        val epCount = m.optInt("episodes", 0).coerceAtLeast(0)
        val duration = m.optInt("duration", 24).takeIf { it > 0 } ?: 24
        val rawStatus = m.optString("status", "FINISHED")
        val statusText = when (rawStatus.uppercase()) {
            "RELEASING" -> "Running"
            "FINISHED" -> "Ended"
            "NOT_YET_RELEASED" -> "Upcoming"
            else -> "Anime"
        }
        val year = m.optInt("seasonYear", 0).takeIf { it > 1960 }?.toString().orEmpty()
        val studio = m.optJSONObject("studios")
            ?.optJSONArray("nodes")
            ?.optJSONObject(0)
            ?.optString("name", "")
            ?.takeIf { it.isNotBlank() }
            ?: "Anime"
        val desc = stripHtml(m.optString("description", ""))

        return OnlineSeriesSearchResult(
            seriesId = "anilist:$id",
            sourceProvider = "ANILIST",
            externalId = id,
            malId = m.optInt("idMal", 0),
            title = title,
            posterUrl = posterUrl,
            backdropUrl = bannerUrl,
            overview = desc,
            genresText = genres.joinToString(" • ").ifBlank { "Anime" },
            statusText = statusText,
            networkName = studio,
            rating = rating,
            averageRuntimeMinutes = duration,
            yearText = year,
            estimatedEpisodeCount = epCount,
            isAnime = true
        )
    }

    private fun fetchAniListFull(seed: OnlineSeriesSearchResult): OnlineSeriesFullPayload {
        val graphql = """
            query (${'$'}id: Int) {
              Media(id: ${'$'}id, type: ANIME) {
                id
                idMal
                episodes
                duration
                bannerImage
                nextAiringEpisode { episode airingAt }
                streamingEpisodes { title thumbnail }
              }
            }
        """.trimIndent()
        var totalEps = seed.estimatedEpisodeCount
        var malId = seed.malId
        var runtime = seed.averageRuntimeMinutes
        var bannerUrl = seed.backdropUrl
        val streamingThumbs = mutableMapOf<Int, Pair<String, String?>>()

        try {
            val payload = JSONObject().apply {
                put("query", graphql)
                put("variables", JSONObject().apply { put("id", seed.externalId) })
            }
            val request = Request.Builder()
                .url("https://graphql.anilist.co")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Accept", "application/json")
                .header("User-Agent", "VideoPulsePlayer/1.0 (Android)")
                .build()
            val responseText = httpClient.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    readStreamCapped(resp.body?.byteStream(), MAX_JSON_BYTES)?.toString(Charsets.UTF_8)
                } else null
            }
            if (!responseText.isNullOrBlank()) {
                val media = JSONObject(responseText).optJSONObject("data")?.optJSONObject("Media")
                if (media != null) {
                    if (malId <= 0) malId = media.optInt("idMal", 0)
                    val eps = media.optInt("episodes", 0)
                    val nextEp = media.optJSONObject("nextAiringEpisode")?.optInt("episode", 0) ?: 0
                    totalEps = maxOf(totalEps, eps, nextEp)
                    runtime = media.optInt("duration", runtime).takeIf { it > 0 } ?: runtime
                    val b = upgradeHttps(media.optString("bannerImage", ""))
                    if (b.isNotBlank()) bannerUrl = b
                    val streamArr = media.optJSONArray("streamingEpisodes")
                    if (streamArr != null) {
                        for (i in 0 until streamArr.length()) {
                            val st = streamArr.optJSONObject(i) ?: continue
                            val rawTitle = st.optString("title", "").trim()
                            val thumb = upgradeHttps(st.optString("thumbnail", "")).ifBlank { null }
                            val epRegex = Regex("(?:Episode|Ep)\\s*0*(\\d{1,4})", RegexOption.IGNORE_CASE)
                            val parsedNum = epRegex.find(rawTitle)?.groupValues?.getOrNull(1)?.toIntOrNull()
                            if (parsedNum != null && parsedNum > 0) {
                                val cleanedTitle = rawTitle
                                    .replace(Regex("^(?:Episode|Ep)\\s*\\d+\\s*[-–:.]?\\s*", RegexOption.IGNORE_CASE), "")
                                    .trim()
                                    .ifBlank { "Episode $parsedNum" }
                                streamingThumbs[parsedNum] = cleanedTitle to thumb
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        // Enrich with Jikan real episode titles & air dates if MAL ID is available
        val jikanEpisodes = if (malId > 0) fetchJikanEpisodes(malId, runtime, streamingThumbs) else emptyList()
        val finalEpisodes = if (jikanEpisodes.isNotEmpty()) {
            val highest = maxOf(totalEps, jikanEpisodes.maxOf { it.episodeNumber })
            val jikanMap = jikanEpisodes.associateBy { it.episodeNumber }
            (1..highest.coerceAtMost(500)).map { epNum ->
                jikanMap[epNum] ?: run {
                    val streamInfo = streamingThumbs[epNum]
                    OnlineEpisodeEntry(
                        seasonNumber = 1,
                        episodeNumber = epNum,
                        title = streamInfo?.first ?: "Episode $epNum",
                        overview = "",
                        airDate = "",
                        runtimeMinutes = runtime,
                        stillUrl = streamInfo?.second
                    )
                }
            }
        } else {
            val count = totalEps.coerceAtLeast(streamingThumbs.keys.maxOrNull() ?: 12).coerceAtMost(500)
            (1..count).map { epNum ->
                val streamInfo = streamingThumbs[epNum]
                OnlineEpisodeEntry(
                    seasonNumber = 1,
                    episodeNumber = epNum,
                    title = streamInfo?.first ?: "Episode $epNum",
                    overview = "",
                    airDate = "",
                    runtimeMinutes = runtime,
                    stillUrl = streamInfo?.second
                )
            }
        }

        return OnlineSeriesFullPayload(
            series = seed.copy(
                malId = malId,
                backdropUrl = bannerUrl,
                averageRuntimeMinutes = runtime,
                estimatedEpisodeCount = finalEpisodes.size
            ),
            episodes = finalEpisodes,
            totalSeasonsCount = 1
        )
    }

    private fun searchJikan(query: String): List<OnlineSeriesSearchResult> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val body = downloadText("https://api.jikan.moe/v4/anime?q=$encoded&limit=10&sfw=true") ?: return emptyList()
        return try {
            val arr = JSONObject(body).optJSONArray("data") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val malId = item.optInt("mal_id", -1)
                    val title = item.optString("title_english", "").trim()
                        .ifBlank { item.optString("title", "").trim() }
                    if (malId <= 0 || title.isBlank()) continue
                    val images = item.optJSONObject("images")
                    val poster = upgradeHttps(
                        images?.optJSONObject("webp")?.optString("large_image_url").orEmpty()
                            .ifBlank { images?.optJSONObject("jpg")?.optString("large_image_url").orEmpty() }
                    ).ifBlank { null }
                    val score = item.optDouble("score", 0.0).takeIf { !it.isNaN() }?.toFloat() ?: 0f
                    val eps = item.optInt("episodes", 0).coerceAtLeast(0)
                    val year = item.optInt("year", 0).takeIf { it > 1960 }?.toString().orEmpty()
                    val synopsis = item.optString("synopsis", "").trim()
                    val status = item.optString("status", "Anime").trim()
                    add(
                        OnlineSeriesSearchResult(
                            seriesId = "jikan:$malId",
                            sourceProvider = "JIKAN",
                            externalId = malId,
                            malId = malId,
                            title = title,
                            posterUrl = poster,
                            backdropUrl = poster,
                            overview = synopsis,
                            genresText = "Anime",
                            statusText = if (status.contains("Currently", true)) "Running" else "Ended",
                            networkName = "MyAnimeList",
                            rating = score,
                            averageRuntimeMinutes = 24,
                            yearText = year,
                            estimatedEpisodeCount = eps,
                            isAnime = true
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchJikanFull(seed: OnlineSeriesSearchResult): OnlineSeriesFullPayload {
        val eps = fetchJikanEpisodes(seed.externalId, seed.averageRuntimeMinutes, emptyMap())
        val fallbackCount = seed.estimatedEpisodeCount.coerceAtLeast(12).coerceAtMost(300)
        val finalEps = if (eps.isNotEmpty()) eps else (1..fallbackCount).map { num ->
            OnlineEpisodeEntry(
                seasonNumber = 1,
                episodeNumber = num,
                title = "Episode $num",
                overview = "",
                airDate = "",
                runtimeMinutes = seed.averageRuntimeMinutes,
                stillUrl = null
            )
        }
        return OnlineSeriesFullPayload(
            series = seed.copy(estimatedEpisodeCount = finalEps.size),
            episodes = finalEps,
            totalSeasonsCount = 1
        )
    }

    private fun fetchJikanEpisodes(
        malId: Int,
        defaultRuntime: Int,
        streamingThumbs: Map<Int, Pair<String, String?>>
    ): List<OnlineEpisodeEntry> {
        val collected = mutableListOf<OnlineEpisodeEntry>()
        for (page in 1..3) {
            val body = downloadText("https://api.jikan.moe/v4/anime/$malId/episodes?page=$page") ?: break
            try {
                val root = JSONObject(body)
                val data = root.optJSONArray("data") ?: break
                for (i in 0 until data.length()) {
                    val obj = data.optJSONObject(i) ?: continue
                    val epNum = obj.optInt("mal_id", 0)
                    if (epNum <= 0) continue
                    val title = obj.optString("title", "").trim().ifBlank { "Episode $epNum" }
                    val aired = obj.optString("aired", "").take(10).takeIf { it.length == 10 }.orEmpty()
                    val thumb = streamingThumbs[epNum]?.second
                    collected += OnlineEpisodeEntry(
                        seasonNumber = 1,
                        episodeNumber = epNum,
                        title = title,
                        overview = "",
                        airDate = aired,
                        runtimeMinutes = defaultRuntime,
                        stillUrl = thumb
                    )
                }
                val hasNext = root.optJSONObject("pagination")?.optBoolean("has_next_page", false) == true
                if (!hasNext) break
            } catch (_: Exception) {
                break
            }
        }
        return collected.distinctBy { it.episodeNumber }.sortedBy { it.episodeNumber }
    }

    private fun interleaveAndDeduplicate(
        first: List<OnlineSeriesSearchResult>,
        second: List<OnlineSeriesSearchResult>,
        maxResults: Int
    ): List<OnlineSeriesSearchResult> {
        val out = mutableListOf<OnlineSeriesSearchResult>()
        val seenKeys = HashSet<String>()
        val maxLen = maxOf(first.size, second.size)
        for (i in 0 until maxLen) {
            first.getOrNull(i)?.let { item ->
                val norm = item.title.lowercase().filter(Char::isLetterOrDigit)
                if (seenKeys.add("${item.sourceProvider}:$norm") && out.size < maxResults) {
                    out += item
                }
            }
            second.getOrNull(i)?.let { item ->
                val norm = item.title.lowercase().filter(Char::isLetterOrDigit)
                if (seenKeys.add("${item.sourceProvider}:$norm") && out.size < maxResults) {
                    out += item
                }
            }
        }
        return out
    }

    private fun downloadText(url: String): String? {
        if (!url.startsWith("https://", ignoreCase = true)) return null
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "VideoPulsePlayer/1.0 (Android)")
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                readStreamCapped(resp.body?.byteStream(), MAX_JSON_BYTES)?.toString(Charsets.UTF_8)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readStreamCapped(stream: InputStream?, maxBytes: Int): ByteArray? {
        if (stream == null) return null
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun upgradeHttps(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://${trimmed.substring(7)}"
        } else {
            trimmed
        }
    }

    private fun stripHtml(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
