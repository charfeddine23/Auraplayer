package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FolderCoverCacheEntity
import com.example.data.local.SeriesTrackerRepository
import com.example.data.local.SeriesWatchStatus
import com.example.data.local.TrackedSeriesSummary
import com.example.data.local.VideoBookmarkGroup
import com.example.data.local.WatchDataRepository
import com.example.data.local.WatchSettingsConfig
import com.example.data.local.WatchSortBy
import com.example.data.local.WatchSortDirection
import com.example.data.model.LocalDeviceVideo
import com.example.data.preferences.VideoProgressInfo
import com.example.data.util.OnlineFolderCoverFetcher
import com.example.data.util.OnlineSeriesSearchResult
import com.example.data.util.SeriesOnlineCatalogClient
import com.example.data.util.SeriesSearchCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WatchViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val folderCoverCacheDao = db.folderCoverCacheDao()
    private val seriesTrackerDao = db.seriesTrackerDao()

    private val repository: WatchDataRepository = WatchDataRepository(
        watchSettingsDao = db.watchSettingsDao(),
        bookmarkDao = db.videoBookmarkDao(),
        folderCoverCacheDao = folderCoverCacheDao
    )

    private val seriesRepository: SeriesTrackerRepository = SeriesTrackerRepository(seriesTrackerDao)

    val watchSettings: StateFlow<WatchSettingsConfig> = repository.watchSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WatchSettingsConfig()
        )

    val bookmarkGroups: StateFlow<List<VideoBookmarkGroup>> = repository.bookmarkGroupsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val cachedFolderCovers: StateFlow<Map<String, FolderCoverCacheEntity>> =
        repository.folderCoverCacheFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = emptyMap()
            )

    val trackedSeries: StateFlow<List<TrackedSeriesSummary>> =
        seriesRepository.trackedSeriesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = emptyList()
            )

    private val _seriesCatalogResults = MutableStateFlow<List<OnlineSeriesSearchResult>>(emptyList())
    val seriesCatalogResults: StateFlow<List<OnlineSeriesSearchResult>> = _seriesCatalogResults.asStateFlow()

    private val _isSearchingSeries = MutableStateFlow(false)
    val isSearchingSeries: StateFlow<Boolean> = _isSearchingSeries.asStateFlow()

    private val _seriesSearchCategory = MutableStateFlow(SeriesSearchCategory.ALL)
    val seriesSearchCategory: StateFlow<SeriesSearchCategory> = _seriesSearchCategory.asStateFlow()

    private val _trackingBusySeriesIds = MutableStateFlow<Set<String>>(emptySet())
    val trackingBusySeriesIds: StateFlow<Set<String>> = _trackingBusySeriesIds.asStateFlow()

    private var catalogSearchJob: Job? = null

    fun setSortBy(sortBy: WatchSortBy) {
        viewModelScope.launch { repository.setSortBy(sortBy) }
    }

    fun setSortDirection(direction: WatchSortDirection) {
        viewModelScope.launch { repository.setSortDirection(direction) }
    }

    fun setShowContinueWatching(show: Boolean) {
        viewModelScope.launch { repository.setShowContinueWatching(show) }
    }

    fun setShowSearchBar(show: Boolean) {
        viewModelScope.launch { repository.setShowSearchBar(show) }
    }

    fun setHideShortClips(hide: Boolean) {
        viewModelScope.launch { repository.setHideShortClips(hide) }
    }

    fun setShowNewVideoBadge(show: Boolean) {
        viewModelScope.launch { repository.setShowNewVideoBadge(show) }
    }

    fun setNewVideoBadgeDays(days: Int) {
        viewModelScope.launch { repository.setNewVideoBadgeDays(days) }
    }

    fun setAutoFetchOnlineFolderCovers(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoFetchOnlineFolderCovers(enabled) }
    }

    fun syncFolderCovers(
        folderNames: List<String>,
        isMusicFolder: Boolean,
        forceRefresh: Boolean = false
    ) {
        if (!forceRefresh && !watchSettings.value.autoFetchOnlineFolderCovers) return
        val appContext = getApplication<Application>()
        val uniqueNames = folderNames
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        uniqueNames.forEach { name ->
            viewModelScope.launch {
                OnlineFolderCoverFetcher.resolveAndCacheFolderCover(
                    context = appContext,
                    dao = folderCoverCacheDao,
                    folderName = name,
                    isMusicFolder = isMusicFolder,
                    forceRefresh = forceRefresh
                )
            }
        }
    }

    fun clearAndRefreshFolderCovers(folderNames: List<String>, isMusicFolder: Boolean) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            OnlineFolderCoverFetcher.clearAllCachedCovers(appContext, folderCoverCacheDao)
            if (watchSettings.value.autoFetchOnlineFolderCovers) {
                folderNames
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .forEach { name ->
                        launch {
                            OnlineFolderCoverFetcher.resolveAndCacheFolderCover(
                                context = appContext,
                                dao = folderCoverCacheDao,
                                folderName = name,
                                isMusicFolder = isMusicFolder,
                                forceRefresh = true
                            )
                        }
                    }
            }
        }
    }

    fun deleteBookmarkById(id: Long) {
        viewModelScope.launch { repository.deleteBookmarkById(id) }
    }

    fun deleteBookmarksForVideo(videoId: String, uriString: String?) {
        viewModelScope.launch { repository.deleteBookmarksForVideo(videoId, uriString) }
    }

    fun deleteAllBookmarks() {
        viewModelScope.launch { repository.deleteAllBookmarks() }
    }

    // --- Series Tracker Actions ---

    fun setSeriesSearchCategory(category: SeriesSearchCategory, activeQuery: String) {
        _seriesSearchCategory.value = category
        searchOnlineSeries(activeQuery, category)
    }

    fun searchOnlineSeries(
        query: String,
        category: SeriesSearchCategory = _seriesSearchCategory.value
    ) {
        catalogSearchJob?.cancel()
        catalogSearchJob = viewModelScope.launch {
            _isSearchingSeries.value = true
            try {
                val results = SeriesOnlineCatalogClient.searchSeries(query, category)
                _seriesCatalogResults.value = results
            } finally {
                _isSearchingSeries.value = false
            }
        }
    }

    fun ensureTrendingCatalogLoaded() {
        if (_seriesCatalogResults.value.isEmpty() && !_isSearchingSeries.value) {
            searchOnlineSeries("", _seriesSearchCategory.value)
        }
    }

    fun trackOnlineSeries(
        seed: OnlineSeriesSearchResult,
        initialStatus: SeriesWatchStatus = SeriesWatchStatus.WATCHING,
        linkedFolderName: String? = null,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _trackingBusySeriesIds.update { it + seed.seriesId }
            val success = try {
                seriesRepository.trackOnlineSeries(seed, initialStatus, linkedFolderName)
            } catch (_: Exception) {
                false
            } finally {
                _trackingBusySeriesIds.update { it - seed.seriesId }
            }
            onComplete(success)
        }
    }

    fun refreshTrackedSeries(seriesId: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _trackingBusySeriesIds.update { it + seriesId }
            val ok = try {
                seriesRepository.refreshSeries(seriesId)
            } catch (_: Exception) {
                false
            } finally {
                _trackingBusySeriesIds.update { it - seriesId }
            }
            onComplete(ok)
        }
    }

    fun trackLocalFolderAsSeries(
        folderName: String,
        videos: List<LocalDeviceVideo>,
        videoProgressByKey: Map<String, VideoProgressInfo>,
        canonicalKeyProvider: (LocalDeviceVideo) -> String,
        matchOnlineIfPossible: Boolean = true
    ) {
        viewModelScope.launch {
            if (matchOnlineIfPossible) {
                val cleanQuery = folderName
                    .replace(Regex("season\\s*\\d+|s\\d{1,2}|\\[[^]]*]|\\([^)]*\\)", RegexOption.IGNORE_CASE), " ")
                    .trim()
                val onlineMatch = try {
                    if (cleanQuery.length >= 2) {
                        SeriesOnlineCatalogClient.searchSeries(cleanQuery, SeriesSearchCategory.ALL).firstOrNull()
                    } else null
                } catch (_: Exception) {
                    null
                }
                if (onlineMatch != null) {
                    _trackingBusySeriesIds.update { it + onlineMatch.seriesId }
                    val ok = try {
                        seriesRepository.trackOnlineSeries(
                            seed = onlineMatch,
                            initialStatus = SeriesWatchStatus.WATCHING,
                            linkedFolderName = folderName
                        )
                    } catch (_: Exception) {
                        false
                    } finally {
                        _trackingBusySeriesIds.update { it - onlineMatch.seriesId }
                    }
                    if (ok) {
                        seriesRepository.syncWatchedFromLocalProgress(videos, videoProgressByKey, canonicalKeyProvider)
                        return@launch
                    }
                }
            }
            seriesRepository.trackLocalFolderAsSeries(
                folderName = folderName,
                videos = videos,
                videoProgressByKey = videoProgressByKey,
                canonicalKeyProvider = canonicalKeyProvider
            )
        }
    }

    fun toggleEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        watched: Boolean
    ) {
        viewModelScope.launch {
            seriesRepository.toggleEpisodeWatched(seriesId, seasonNumber, episodeNumber, watched)
        }
    }

    fun markSeasonWatched(
        seriesId: String,
        seasonNumber: Int,
        watched: Boolean
    ) {
        viewModelScope.launch {
            seriesRepository.markSeasonWatched(seriesId, seasonNumber, watched)
        }
    }

    fun markUpToEpisodeWatched(
        seriesId: String,
        seasonNumber: Int,
        episodeNumber: Int
    ) {
        viewModelScope.launch {
            seriesRepository.markUpToEpisodeWatched(seriesId, seasonNumber, episodeNumber)
        }
    }

    fun updateSeriesStatus(seriesId: String, status: SeriesWatchStatus) {
        viewModelScope.launch {
            seriesRepository.updateWatchStatus(seriesId, status)
        }
    }

    fun updateSeriesRating(seriesId: String, rating: Float) {
        viewModelScope.launch {
            seriesRepository.updateUserRating(seriesId, rating)
        }
    }

    fun toggleSeriesFavorite(seriesId: String, favorite: Boolean) {
        viewModelScope.launch {
            seriesRepository.toggleFavorite(seriesId, favorite)
        }
    }

    fun linkLocalFolderToSeries(seriesId: String, folderName: String?) {
        viewModelScope.launch {
            seriesRepository.linkLocalFolder(seriesId, folderName)
        }
    }

    fun deleteTrackedSeries(seriesId: String) {
        viewModelScope.launch {
            seriesRepository.deleteSeries(seriesId)
        }
    }

    fun syncSeriesWithLocalProgress(
        localVideos: List<LocalDeviceVideo>,
        videoProgressByKey: Map<String, VideoProgressInfo>,
        canonicalKeyProvider: (LocalDeviceVideo) -> String
    ) {
        viewModelScope.launch {
            seriesRepository.syncWatchedFromLocalProgress(localVideos, videoProgressByKey, canonicalKeyProvider)
        }
    }
}
