package com.example.data.local

import com.example.data.model.LocalDeviceVideo
import com.example.data.preferences.VideoProgressInfo
import com.example.data.util.EpisodeParser
import com.example.data.util.OnlineSeriesFullPayload
import com.example.data.util.OnlineSeriesSearchResult
import com.example.data.util.SeriesOnlineCatalogClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TrackedSeasonSummary(
    val seasonNumber: Int,
    val episodes: List<TrackedEpisodeEntity>,
    val watchedCount: Int,
    val totalCount: Int
) {
    val progressFraction: Float
        get() = if (totalCount > 0) (watchedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f

    val isAllWatched: Boolean
        get() = totalCount > 0 && watchedCount >= totalCount
}

data class TrackedSeriesSummary(
    val entity: TrackedSeriesEntity,
    val episodes: List<TrackedEpisodeEntity>,
    val seasons: List<TrackedSeasonSummary>,
    val watchedCount: Int,
    val totalCount: Int,
    val remainingCount: Int,
    val progressFraction: Float,
    val nextUpEpisode: TrackedEpisodeEntity?,
    val watchedMinutesTotal: Int,
    val watchStatus: SeriesWatchStatus
) {
    val isCompleted: Boolean
        get() = totalCount > 0 && watchedCount >= totalCount
}

data class LocalSeriesFolderCandidate(
    val folderName: String,
    val videos: List<LocalDeviceVideo>,
    val detectedEpisodesCount: Int,
    val seasonNumbers: List<Int>,
    val coverVideo: LocalDeviceVideo?
)

class SeriesTrackerRepository(
    private val dao: SeriesTrackerDao
) {
    val trackedSeriesFlow: Flow<List<TrackedSeriesSummary>> =
        combine(
            dao.observeAllSeries(),
            dao.observeAllEpisodes()
        ) { seriesList, allEpisodes ->
            val episodesBySeries = allEpisodes.groupBy { it.seriesId }
            seriesList.map { entity ->
                val rawEpisodes = episodesBySeries[entity.seriesId].orEmpty()
                val sortedEpisodes = rawEpisodes.sortedWith(
                    compareBy<TrackedEpisodeEntity> { it.seasonNumber }.thenBy { it.episodeNumber }
                )
                val seasons = sortedEpisodes
                    .groupBy { it.seasonNumber }
                    .toSortedMap()
                    .map { (seasonNum, seasonEps) ->
                        TrackedSeasonSummary(
                            seasonNumber = seasonNum,
                            episodes = seasonEps,
                            watchedCount = seasonEps.count { it.isWatched },
                            totalCount = seasonEps.size
                        )
                    }
                val totalCount = maxOf(sortedEpisodes.size, entity.totalEpisodesCount)
                val watchedCount = sortedEpisodes.count { it.isWatched }
                val remaining = (totalCount - watchedCount).coerceAtLeast(0)
                val progress = if (totalCount > 0) {
                    (watchedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val nextUp = sortedEpisodes.firstOrNull { !it.isWatched }
                val watchedMinutes = sortedEpisodes
                    .filter { it.isWatched }
                    .sumOf { ep ->
                        ep.runtimeMinutes.takeIf { it > 0 } ?: entity.averageRuntimeMinutes.coerceAtLeast(20)
                    }

                TrackedSeriesSummary(
                    entity = entity,
                    episodes = sortedEpisodes,
                    seasons = seasons,
                    watchedCount = watchedCount,
                    totalCount = totalCount,
                    remainingCount = remaining,
                    progressFraction = progress,
                    nextUpEpisode = nextUp,
                    watchedMinutesTotal = watchedMinutes,
                    watchStatus = SeriesWatchStatus.fromName(entity.watchStatus)
                )
            }
        }

    suspend fun trackOnlineSeries(
        seed: OnlineSeriesSearchResult,
        initialStatus: SeriesWatchStatus = SeriesWatchStatus.WATCHING,
        linkedFolderName: String? = null
    ): Boolean {
        val payload = SeriesOnlineCatalogClient.fetchSeriesFullDetails(seed)
        return persistPayload(payload, initialStatus, linkedFolderName)
    }

    suspend fun refreshSeries(seriesId: String): Boolean {
        val existing = dao.getSeriesById(seriesId) ?: return false
        if (existing.sourceProvider.equals("LOCAL", ignoreCase = true)) return false
        val seed = OnlineSeriesSearchResult(
            seriesId = existing.seriesId,
            sourceProvider = existing.sourceProvider,
            externalId = existing.externalId,
            malId = existing.malId,
            title = existing.title,
            posterUrl = existing.posterUrl,
            backdropUrl = existing.backdropUrl,
            overview = existing.overview,
            genresText = existing.genresText,
            statusText = existing.statusText,
            networkName = existing.networkName,
            rating = existing.rating,
            averageRuntimeMinutes = existing.averageRuntimeMinutes,
            yearText = existing.yearText,
            estimatedEpisodeCount = existing.totalEpisodesCount,
            isAnime = existing.sourceProvider in listOf("ANILIST", "JIKAN")
        )
        val payload = SeriesOnlineCatalogClient.fetchSeriesFullDetails(seed)
        return persistPayload(
            payload = payload,
            initialStatus = SeriesWatchStatus.fromName(existing.watchStatus),
            linkedFolderName = existing.linkedFolderName
        )
    }

    private suspend fun persistPayload(
        payload: OnlineSeriesFullPayload,
        initialStatus: SeriesWatchStatus,
        linkedFolderName: String?
    ): Boolean {
        val s = payload.series
        val now = System.currentTimeMillis()
        val seriesEntity = TrackedSeriesEntity(
            seriesId = s.seriesId,
            sourceProvider = s.sourceProvider,
            externalId = s.externalId,
            malId = s.malId,
            title = s.title,
            posterUrl = s.posterUrl,
            backdropUrl = s.backdropUrl,
            overview = s.overview,
            genresText = s.genresText,
            statusText = s.statusText,
            networkName = s.networkName,
            rating = s.rating,
            averageRuntimeMinutes = s.averageRuntimeMinutes,
            yearText = s.yearText,
            watchStatus = initialStatus.name,
            linkedFolderName = linkedFolderName,
            totalEpisodesCount = payload.episodes.size.coerceAtLeast(s.estimatedEpisodeCount),
            totalSeasonsCount = payload.totalSeasonsCount.coerceAtLeast(1),
            addedAtMs = now,
            lastUpdatedAtMs = now
        )
        val episodeEntities = payload.episodes.map { ep ->
            TrackedEpisodeEntity(
                seriesId = s.seriesId,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                title = ep.title,
                overview = ep.overview,
                airDate = ep.airDate,
                runtimeMinutes = ep.runtimeMinutes,
                stillUrl = ep.stillUrl,
                isWatched = false,
                watchedAtMs = 0L
            )
        }
        dao.upsertSeriesAndPreserveProgress(seriesEntity, episodeEntities)
        return true
    }

    suspend fun trackLocalFolderAsSeries(
        folderName: String,
        videos: List<LocalDeviceVideo>,
        videoProgressByKey: Map<String, VideoProgressInfo>,
        canonicalKeyProvider: (LocalDeviceVideo) -> String
    ) {
        val cleanFolder = folderName.trim().ifBlank { "Series" }
        val normalizedId = "local:" + cleanFolder.lowercase().filter { it.isLetterOrDigit() }.ifBlank {
            cleanFolder.hashCode().toString()
        }
        val parsed = videos.mapNotNull { vid ->
            val info = EpisodeParser.parseForVideo(vid) ?: return@mapNotNull null
            Triple(vid, info.seasonNumber ?: 1, info.episodeNumber)
        }.sortedWith(compareBy<Triple<LocalDeviceVideo, Int, Int>> { it.second }.thenBy { it.third })

        val now = System.currentTimeMillis()
        val distinctEps = parsed.distinctBy { it.second to it.third }
        val seasonsCount = distinctEps.maxOfOrNull { it.second } ?: 1
        val avgMins = videos
            .mapNotNull { parseRuntimeMinutes(it.durationText) }
            .average()
            .takeIf { !it.isNaN() && it > 0.0 }
            ?.toInt()
            ?: 24

        val episodeEntities = distinctEps.map { (vid, seasonNum, epNum) ->
            val vidKey = canonicalKeyProvider(vid)
            val prog = videoProgressByKey[vidKey] ?: videoProgressByKey["raw_id:${vid.id}"]
            val watched = (prog?.progress ?: 0f) >= 0.85f
            TrackedEpisodeEntity(
                seriesId = normalizedId,
                seasonNumber = seasonNum,
                episodeNumber = epNum,
                title = vid.title.substringBeforeLast('.').trim().ifBlank { "Episode $epNum" },
                overview = "",
                airDate = "",
                runtimeMinutes = parseRuntimeMinutes(vid.durationText) ?: avgMins,
                stillUrl = null,
                isWatched = watched,
                watchedAtMs = if (watched) now else 0L
            )
        }

        val allDone = episodeEntities.isNotEmpty() && episodeEntities.all { it.isWatched }
        val seriesEntity = TrackedSeriesEntity(
            seriesId = normalizedId,
            sourceProvider = "LOCAL",
            externalId = cleanFolder.hashCode(),
            title = cleanFolder,
            posterUrl = null,
            backdropUrl = null,
            overview = "Local device series folder synced automatically from your library.",
            genresText = "Local Series",
            statusText = if (allDone) "Ended" else "Local Library",
            networkName = "On Device",
            rating = 0f,
            averageRuntimeMinutes = avgMins,
            yearText = "",
            watchStatus = if (allDone) SeriesWatchStatus.COMPLETED.name else SeriesWatchStatus.WATCHING.name,
            linkedFolderName = cleanFolder,
            totalEpisodesCount = episodeEntities.size,
            totalSeasonsCount = seasonsCount,
            addedAtMs = now,
            lastUpdatedAtMs = now
        )
        dao.upsertSeriesAndPreserveProgress(seriesEntity, episodeEntities)
    }

    suspend fun toggleEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        watched: Boolean
    ) {
        val now = System.currentTimeMillis()
        dao.setEpisodeWatched(
            seriesId = seriesId,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            watched = watched,
            watchedAtMs = if (watched) now else 0L
        )
        reconcileCompletionStatus(seriesId, now)
    }

    suspend fun markSeasonWatched(
        seriesId: String,
        seasonNumber: Int,
        watched: Boolean
    ) {
        val now = System.currentTimeMillis()
        dao.setSeasonWatched(
            seriesId = seriesId,
            seasonNumber = seasonNumber,
            watched = watched,
            watchedAtMs = if (watched) now else 0L
        )
        reconcileCompletionStatus(seriesId, now)
    }

    suspend fun markUpToEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int
    ) {
        val now = System.currentTimeMillis()
        dao.markUpToEpisodeWatched(
            seriesId = seriesId,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            watchedAtMs = now
        )
        reconcileCompletionStatus(seriesId, now)
    }

    suspend fun updateWatchStatus(seriesId: String, status: SeriesWatchStatus) {
        dao.updateWatchStatus(seriesId, status.name, System.currentTimeMillis())
    }

    suspend fun updateUserRating(seriesId: String, rating: Float) {
        dao.updateUserRating(seriesId, rating.coerceIn(0f, 5f), System.currentTimeMillis())
    }

    suspend fun toggleFavorite(seriesId: String, favorite: Boolean) {
        dao.updateFavorite(seriesId, favorite, System.currentTimeMillis())
    }

    suspend fun linkLocalFolder(seriesId: String, folderName: String?) {
        dao.updateLinkedFolder(seriesId, folderName, System.currentTimeMillis())
    }

    suspend fun deleteSeries(seriesId: String) {
        dao.deleteSeriesCompletely(seriesId)
    }

    suspend fun syncWatchedFromLocalProgress(
        localVideos: List<LocalDeviceVideo>,
        videoProgressByKey: Map<String, VideoProgressInfo>,
        canonicalKeyProvider: (LocalDeviceVideo) -> String
    ) {
        if (localVideos.isEmpty() || videoProgressByKey.isEmpty()) return
        val seriesList = dao.getAllSeriesOnce()
        if (seriesList.isEmpty()) return

        val now = System.currentTimeMillis()
        val parsedVideos = localVideos.mapNotNull { vid ->
            val ep = EpisodeParser.parseForVideo(vid) ?: return@mapNotNull null
            val vidKey = canonicalKeyProvider(vid)
            val prog = videoProgressByKey[vidKey] ?: videoProgressByKey["raw_id:${vid.id}"]
            if ((prog?.progress ?: 0f) < 0.85f) return@mapNotNull null
            Triple(vid, ep.seasonNumber ?: 1, ep.episodeNumber)
        }
        if (parsedVideos.isEmpty()) return

        val touchedSeriesIds = HashSet<String>()
        for (series in seriesList) {
            val seriesEpisodes = dao.getEpisodesForSeriesOnce(series.seriesId)
            if (seriesEpisodes.isEmpty()) continue
            val episodeMap = seriesEpisodes.associateBy { it.seasonNumber to it.episodeNumber }
            val normSeriesTitle = normalizeShowTitle(series.title)
            val linkedFolder = series.linkedFolderName?.trim()?.lowercase()

            for ((vid, seasonNum, epNum) in parsedVideos) {
                val targetEp = episodeMap[seasonNum to epNum] ?: continue
                if (targetEp.isWatched) continue
                val vidFolder = vid.folderName.trim().lowercase()
                val matchesLinked = !linkedFolder.isNullOrBlank() && vidFolder == linkedFolder
                val matchesTitle = normSeriesTitle.length >= 3 && (
                    normalizeShowTitle(vid.folderName).contains(normSeriesTitle) ||
                        normSeriesTitle.contains(normalizeShowTitle(vid.folderName).takeIf { it.length >= 3 } ?: "__") ||
                        normalizeShowTitle(vid.title).contains(normSeriesTitle)
                    )
                if (matchesLinked || matchesTitle) {
                    dao.setEpisodeWatched(
                        seriesId = series.seriesId,
                        seasonNumber = seasonNum,
                        episodeNumber = epNum,
                        watched = true,
                        watchedAtMs = now
                    )
                    touchedSeriesIds += series.seriesId
                }
            }
        }
        for (id in touchedSeriesIds) {
            reconcileCompletionStatus(id, now)
        }
    }

    private suspend fun reconcileCompletionStatus(seriesId: String, now: Long) {
        val series = dao.getSeriesById(seriesId) ?: return
        val eps = dao.getEpisodesForSeriesOnce(seriesId)
        if (eps.isEmpty()) {
            dao.touchSeries(seriesId, now)
            return
        }
        val watchedCount = eps.count { it.isWatched }
        val currentStatus = SeriesWatchStatus.fromName(series.watchStatus)
        val nextStatus = when {
            watchedCount >= eps.size && eps.isNotEmpty() -> SeriesWatchStatus.COMPLETED
            watchedCount > 0 && (currentStatus == SeriesWatchStatus.COMPLETED || currentStatus == SeriesWatchStatus.WATCHLIST) ->
                SeriesWatchStatus.WATCHING
            else -> currentStatus
        }
        if (nextStatus != currentStatus) {
            dao.updateWatchStatus(seriesId, nextStatus.name, now)
        } else {
            dao.touchSeries(seriesId, now)
        }
    }

    companion object {
        fun detectLocalSeriesCandidates(
            localVideos: List<LocalDeviceVideo>,
            alreadyTracked: List<TrackedSeriesSummary>
        ): List<LocalSeriesFolderCandidate> {
            val trackedLinkedFolders = alreadyTracked
                .mapNotNull { it.entity.linkedFolderName?.trim()?.lowercase() }
                .toSet()
            val trackedNormTitles = alreadyTracked
                .map { normalizeShowTitle(it.entity.title) }
                .toSet()

            return localVideos
                .filter { !EpisodeParser.isCameraVideo(it) }
                .groupBy { it.folderName.trim().ifBlank { "Videos" } }
                .mapNotNull { (folderName, vids) ->
                    val folderLow = folderName.lowercase()
                    if (folderLow in trackedLinkedFolders) return@mapNotNull null
                    if (normalizeShowTitle(folderName) in trackedNormTitles) return@mapNotNull null
                    val parsed = vids.mapNotNull { EpisodeParser.parseForVideo(it) }
                    if (parsed.size < 2) return@mapNotNull null
                    LocalSeriesFolderCandidate(
                        folderName = folderName,
                        videos = vids,
                        detectedEpisodesCount = parsed.size,
                        seasonNumbers = parsed.mapNotNull { it.seasonNumber }.distinct().sorted(),
                        coverVideo = vids.firstOrNull()
                    )
                }
                .sortedByDescending { it.detectedEpisodesCount }
        }

        fun findMatchingLocalVideo(
            series: TrackedSeriesEntity,
            seasonNumber: Int,
            episodeNumber: Int,
            localVideos: List<LocalDeviceVideo>
        ): LocalDeviceVideo? {
            if (localVideos.isEmpty()) return null
            val linkedFolder = series.linkedFolderName?.trim()?.lowercase()
            val normSeries = normalizeShowTitle(series.title)
            var bestFallback: LocalDeviceVideo? = null

            for (vid in localVideos) {
                val parsed = EpisodeParser.parseForVideo(vid) ?: continue
                val vidSeason = parsed.seasonNumber ?: 1
                if (parsed.episodeNumber != episodeNumber) continue
                val vidFolderLow = vid.folderName.trim().lowercase()
                val matchesLinked = !linkedFolder.isNullOrBlank() && vidFolderLow == linkedFolder
                val normFolder = normalizeShowTitle(vid.folderName)
                val normTitle = normalizeShowTitle(vid.title)
                val matchesName = normSeries.length >= 3 && (
                    normFolder.contains(normSeries) ||
                        (normFolder.length >= 3 && normSeries.contains(normFolder)) ||
                        normTitle.contains(normSeries)
                    )
                if (matchesLinked || matchesName) {
                    if (vidSeason == seasonNumber) return vid
                    if (parsed.seasonNumber == null && seasonNumber == 1) bestFallback = vid
                }
            }
            return bestFallback
        }

        fun normalizeShowTitle(raw: String): String {
            return raw.lowercase()
                .replace(Regex("season\\s*\\d+|s\\d{1,2}", RegexOption.IGNORE_CASE), "")
                .filter { it.isLetterOrDigit() }
        }

        private fun parseRuntimeMinutes(durationText: String): Int? {
            val parts = durationText.trim().split(':').mapNotNull { it.toIntOrNull() }
            return when (parts.size) {
                2 -> parts[0].coerceAtLeast(1)
                3 -> (parts[0] * 60 + parts[1]).coerceAtLeast(1)
                else -> null
            }
        }

        suspend fun autoMarkCompletedTitle(
            dao: SeriesTrackerDao,
            videoTitle: String
        ) {
            if (videoTitle.isBlank()) return
            val parsed = EpisodeParser.parse(videoTitle) ?: return
            val seasonNum = parsed.seasonNumber ?: 1
            val epNum = parsed.episodeNumber
            val normVideo = normalizeShowTitle(videoTitle)
            if (normVideo.length < 3) return
            val allSeries = dao.getAllSeriesOnce()
            val now = System.currentTimeMillis()
            for (series in allSeries) {
                val normSeries = normalizeShowTitle(series.title)
                val normFolder = series.linkedFolderName?.let { normalizeShowTitle(it) }.orEmpty()
                val matches = (normSeries.length >= 3 && normVideo.contains(normSeries)) ||
                    (normFolder.length >= 3 && normVideo.contains(normFolder))
                if (matches) {
                    val eps = dao.getEpisodesForSeriesOnce(series.seriesId)
                    val target = eps.firstOrNull { it.seasonNumber == seasonNum && it.episodeNumber == epNum }
                    if (target != null && !target.isWatched) {
                        dao.setEpisodeWatched(
                            seriesId = series.seriesId,
                            seasonNumber = seasonNum,
                            episodeNumber = epNum,
                            watched = true,
                            watchedAtMs = now
                        )
                        val watchedCount = eps.count { it.isWatched } + 1
                        if (watchedCount >= eps.size && eps.isNotEmpty()) {
                            dao.updateWatchStatus(series.seriesId, SeriesWatchStatus.COMPLETED.name, now)
                        } else {
                            dao.touchSeries(series.seriesId, now)
                        }
                    }
                }
            }
        }
    }
}
