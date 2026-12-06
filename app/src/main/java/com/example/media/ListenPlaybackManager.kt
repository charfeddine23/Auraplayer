package com.example.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import android.util.LruCache
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.data.local.MediaPlaybackActivityBus
import com.example.data.model.LocalAudioTrack
import com.example.data.preferences.AudioTrackMetadataOverride
import com.example.data.preferences.AudioTrackProgress
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.preferences.UserAudioPlaylist
import com.example.data.util.LocalMediaScanner
import com.example.data.util.OnlineSongCoverFetcher
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Application-scoped music playback manager backed by Media3 [MediaController]
 * connected to [MusicPlaybackService]. Keeps playback, queue, sleep timer, and
 * listening telemetry alive across tab switches and backgrounding.
 */
class ListenPlaybackManager private constructor(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val prefsRepo = StreakPreferencesRepository.getInstance(appContext)
    private val lyricsRepo = LyricsSearchRepository.getInstance(appContext)

    private val starterTracks = listOf(
        LocalAudioTrack(
            id = "track_1",
            title = "Cyber Pulse Symphony",
            artist = "Charfeddine Kahlessenane",
            album = "Neon Horizon 2026",
            durationSeconds = 24,
            albumCoverRes = R.drawable.img_poster_cyberpunk,
            lyricsLines = listOf(
                "Midnight shadows dancing in the neon glow...",
                "Drifting through the pulse of city lights below.",
                "Electronic echoes whisper through the night,",
                "Lost inside the frequency of liquid light.",
                "Feel the heartbeat of the sound tonight."
            ),
            audioUri = null,
            isFromDevice = false
        ),
        LocalAudioTrack(
            id = "track_2",
            title = "Liquid Horizon Chill",
            artist = "Pulse Soundscapes",
            album = "Ambient Waves Vol. 1",
            durationSeconds = 24,
            albumCoverRes = R.drawable.img_hero_poster,
            lyricsLines = listOf(
                "Breathe in the calm of endless seas...",
                "Soft waves washing over memories.",
                "Gentle breeze in deep dark blue,",
                "Finding peace in every acoustic hue."
            ),
            audioUri = null,
            isFromDevice = false
        ),
        LocalAudioTrack(
            id = "track_3",
            title = "Odyssey of the Desert",
            artist = "Atlas Melodies",
            album = "Arabian Fusion Sessions",
            durationSeconds = 24,
            albumCoverRes = R.drawable.img_poster_action,
            lyricsLines = listOf(
                "Golden sands beneath the starlit sky...",
                "Echoes of an ancient melody flying high.",
                "Strings that speak where words cannot find,",
                "A journey of the spirit and of the mind."
            ),
            audioUri = null,
            isFromDevice = false
        )
    )

    private val _playlist = MutableStateFlow(starterTracks)
    val playlist: StateFlow<List<LocalAudioTrack>> = _playlist.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    private val _hasSelectedTrackForSession = MutableStateFlow(false)
    val hasSelectedTrackForSession: StateFlow<Boolean> = _hasSelectedTrackForSession.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0f)
    val currentPositionMs: StateFlow<Float> = _currentPositionMs.asStateFlow()

    private val _currentDurationMs = MutableStateFlow(starterTracks[0].durationSeconds * 1000f)
    val currentDurationMs: StateFlow<Float> = _currentDurationMs.asStateFlow()

    private val _sleepTimerMinutes = MutableStateFlow(0)
    val sleepTimerMinutes: StateFlow<Int> = _sleepTimerMinutes.asStateFlow()

    private val _sleepTimerRemainingSeconds = MutableStateFlow(0)
    val sleepTimerRemainingSeconds: StateFlow<Int> = _sleepTimerRemainingSeconds.asStateFlow()

    private val _totalListenSeconds = MutableStateFlow(prefsRepo.getListenTotalSeconds())
    val totalListenSeconds: StateFlow<Long> = _totalListenSeconds.asStateFlow()

    private val _totalPlaysCount = MutableStateFlow(prefsRepo.getListenTotalPlays())
    val totalPlaysCount: StateFlow<Int> = _totalPlaysCount.asStateFlow()

    val memberSince: String = prefsRepo.getListenMemberSince()

    private val _trackPlaysMap = MutableStateFlow(prefsRepo.getListenTrackPlays())
    val trackPlaysMap: StateFlow<Map<String, Int>> = _trackPlaysMap.asStateFlow()

    private val _historyIds = MutableStateFlow(prefsRepo.getListenHistoryIds())
    val historyIds: StateFlow<List<String>> = _historyIds.asStateFlow()

    private val _favoriteIds = MutableStateFlow(prefsRepo.getListenFavoriteIds())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _downloadedIds = MutableStateFlow(prefsRepo.getListenDownloadedIds())
    val downloadedIds: StateFlow<Set<String>> = _downloadedIds.asStateFlow()

    private val _userPlaylists = MutableStateFlow(prefsRepo.getUserAudioPlaylists())
    val userPlaylists: StateFlow<List<UserAudioPlaylist>> = _userPlaylists.asStateFlow()

    private val _trackProgressMap = MutableStateFlow(prefsRepo.getAllAudioTrackProgress())
    val trackProgressMap: StateFlow<Map<String, AudioTrackProgress>> = _trackProgressMap.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _currentLyricsState = MutableStateFlow<TrackLyricsUiState>(TrackLyricsUiState.Idle)
    val currentLyricsState: StateFlow<TrackLyricsUiState> = _currentLyricsState.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_ALL)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _isAutoplayInfinite = MutableStateFlow(true)
    val isAutoplayInfinite: StateFlow<Boolean> = _isAutoplayInfinite.asStateFlow()

    private val _minDurationSeconds = MutableStateFlow(prefsRepo.getListenMinDurationSeconds())
    val minDurationSeconds: StateFlow<Int> = _minDurationSeconds.asStateFlow()

    private val _excludedFolders = MutableStateFlow(prefsRepo.getListenExcludedFolders())
    val excludedFolders: StateFlow<Set<String>> = _excludedFolders.asStateFlow()

    private val _detectedDeviceFolders = MutableStateFlow<List<String>>(emptyList())
    val detectedDeviceFolders: StateFlow<List<String>> = _detectedDeviceFolders.asStateFlow()

    private val _isCapsuleMiniPlayerEnabled = MutableStateFlow(prefsRepo.isListenCapsuleMiniPlayerEnabled())
    val isCapsuleMiniPlayerEnabled: StateFlow<Boolean> = _isCapsuleMiniPlayerEnabled.asStateFlow()

    private val _isCrossfadeEnabled = MutableStateFlow(prefsRepo.isListenCrossfadeEnabled())
    val isCrossfadeEnabled: StateFlow<Boolean> = _isCrossfadeEnabled.asStateFlow()

    private val _crossfadeDurationSeconds = MutableStateFlow(prefsRepo.getListenCrossfadeSeconds())
    val crossfadeDurationSeconds: StateFlow<Int> = _crossfadeDurationSeconds.asStateFlow()

    private var lastRawDeviceTracks: List<LocalAudioTrack> = emptyList()

    private val artworkBytesCache = object : LruCache<String, ByteArray>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }
    private val attemptedCoverKeys = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var isDraggingSlider = false
    private var pendingDragPositionMs: Float? = null
    private var seekGraceUntilElapsedMs = 0L
    private var hasAutoScannedOnInit = false
    private var playbackJob: Job? = null
    private var lyricsSearchJob: Job? = null
    private var lastLyricsRequestedKey: String? = null
    private var positionTickerJob: Job? = null
    private var listenSecondsJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var snackbarJob: Job? = null
    private var suppressNextAutoTransitionTelemetry = false
    private var isManualPlayTrackTransition = false
    @Volatile
    private var isCrossfadeAutoTransition = false
    private var pendingShuffleOverride: Boolean? = null
    private var pendingShuffleSetAtMs: Long = 0L
    private var unshuffledPlaylistBackup: List<LocalAudioTrack>? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(playing: Boolean) {
            _isPlaying.value = playing
            MediaPlaybackActivityBus.setAudioPlaying(playing)
            if (playing) {
                startActiveLoopers()
            } else {
                stopActiveLoopers()
                persistCurrentPlaybackState()
            }
        }

        override fun onPlaybackStateChanged(state: Int) {
            val ctrl = mediaController ?: return
            if (state == Player.STATE_READY) {
                val dur = ctrl.duration
                if (dur > 0L) {
                    _currentDurationMs.value = dur.toFloat()
                }
            } else if (state == Player.STATE_ENDED && _sleepTimerMinutes.value == -1) {
                ctrl.pause()
                ctrl.volume = 1f
                _isPlaying.value = false
                _sleepTimerMinutes.value = 0
                _sleepTimerRemainingSeconds.value = 0
                persistTrackProgress(getCurrentTrack(), 0L, ctrl.duration.coerceAtLeast(0L))
                showMessage("Track ended. Sleep timer stopped playback")
            }
        }

        override fun onMediaItemTransition(mediaItem: ExoMediaItem?, reason: Int) {
            val ctrl = mediaController ?: return
            val list = _playlist.value
            val matchedIndex = mediaItem?.mediaId?.let { id ->
                list.indexOfFirst { it.id == id }
            }?.takeIf { it >= 0 } ?: ctrl.currentMediaItemIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))

            if (matchedIndex in list.indices) {
                val wasCrossfadeAuto = isCrossfadeAutoTransition
                isCrossfadeAutoTransition = false

                val previousIndex = _currentTrackIndex.value
                val previousTrack = list.getOrNull(previousIndex)
                val outgoingPositionMs = _currentPositionMs.value.toLong().coerceAtLeast(0L)
                val outgoingDurationMs = _currentDurationMs.value.toLong()
                    .coerceAtLeast((previousTrack?.durationSeconds ?: 0) * 1000L)

                if (previousTrack != null && matchedIndex != previousIndex) {
                    if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || wasCrossfadeAuto) {
                        // Track finished naturally (or via crossfade) -> reset its saved progress so next play starts from 0:00
                        persistTrackProgress(previousTrack, 0L, outgoingDurationMs)
                    } else if (!isManualPlayTrackTransition) {
                        persistTrackProgress(previousTrack, outgoingPositionMs, outgoingDurationMs)
                    }
                }

                _currentTrackIndex.value = matchedIndex
                _hasSelectedTrackForSession.value = true
                val track = list[matchedIndex]
                val dur = ctrl.duration
                val effectiveDurationMs = if (dur > 0L) dur else track.durationSeconds * 1000L
                _currentDurationMs.value = effectiveDurationMs.toFloat()

                val resumeMs = if (!isManualPlayTrackTransition && !wasCrossfadeAuto &&
                    (reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK || reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO)
                ) {
                    resolveResumePositionMs(track, effectiveDurationMs)
                } else {
                    0L
                }

                if (resumeMs > 1500L && kotlin.math.abs(ctrl.currentPosition - resumeMs) > 1500L) {
                    ctrl.seekTo(resumeMs)
                    _currentPositionMs.value = resumeMs.toFloat()
                } else {
                    _currentPositionMs.value = ctrl.currentPosition.coerceAtLeast(0L).toFloat()
                }
                isManualPlayTrackTransition = false

                persistTrackProgress(
                    track = track,
                    positionMs = _currentPositionMs.value.toLong().coerceAtLeast(0L),
                    durationMs = effectiveDurationMs
                )

                if (_sleepTimerMinutes.value == -1 && (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || wasCrossfadeAuto)) {
                    ctrl.pause()
                    ctrl.seekTo(0L)
                    ctrl.volume = 1f
                    _isPlaying.value = false
                    _sleepTimerMinutes.value = 0
                    _sleepTimerRemainingSeconds.value = 0
                    persistTrackProgress(track, 0L, effectiveDurationMs)
                    showMessage("Track ended. Sleep timer stopped playback")
                    return
                }

                if (suppressNextAutoTransitionTelemetry) {
                    suppressNextAutoTransitionTelemetry = false
                } else if (matchedIndex != previousIndex || reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || wasCrossfadeAuto) {
                    recordPlayTelemetry(track)
                }

                preloadAdjacentArtwork(matchedIndex)
                ensureLyricsForTrack(track)
                ensureHighResCoverForTrack(track)
            } else {
                isCrossfadeAutoTransition = false
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _isPlaying.value = false
            MediaPlaybackActivityBus.setAudioPlaying(false)
            showMessage("Unable to play selected audio track")
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            val target = pendingShuffleOverride
            val withinGrace = target != null && (SystemClock.elapsedRealtime() - pendingShuffleSetAtMs) < 1500L
            if (withinGrace && shuffleModeEnabled != target) {
                mediaController?.let { ctrl ->
                    if (ctrl.isConnected) {
                        ctrl.shuffleModeEnabled = target!!
                    }
                }
                return
            }
            if (shuffleModeEnabled == target) {
                pendingShuffleOverride = null
            }
            _isShuffleEnabled.value = shuffleModeEnabled
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _repeatMode.value = repeatMode
            if (repeatMode == Player.REPEAT_MODE_ALL) {
                _isAutoplayInfinite.value = true
            }
        }
    }

    init {
        restoreLastPlayedTrack()
        getCurrentTrack().let {
            ensureLyricsForTrack(it)
            ensureHighResCoverForTrack(it)
        }
        MusicPlaybackService.updateCrossfadeConfig(
            enabled = _isCrossfadeEnabled.value,
            seconds = _crossfadeDurationSeconds.value
        )
        connectControllerAsync()
    }

    private fun connectControllerAsync() {
        val existing = controllerFuture
        if (existing != null && !existing.isCancelled && !existing.isDone) return

        val token = SessionToken(appContext, ComponentName(appContext, MusicPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    mediaController = null
                    controllerFuture = null
                    _isPlaying.value = false
                    MediaPlaybackActivityBus.setAudioPlaying(false)
                }
            })
            .buildAsync()
        controllerFuture = future

        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    mediaController?.removeListener(playerListener)
                    mediaController = controller
                    controller.addListener(playerListener)
                    syncStateFromController(controller)
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    private suspend fun ensureController(): MediaController? {
        mediaController?.let { if (it.isConnected) return it }
        connectControllerAsync()
        val future = controllerFuture ?: return null
        return suspendCancellableCoroutine { cont ->
            future.addListener(
                {
                    val ctrl = runCatching { future.get() }.getOrNull()
                    if (ctrl != null && mediaController !== ctrl) {
                        mediaController?.removeListener(playerListener)
                        mediaController = ctrl
                        ctrl.addListener(playerListener)
                    }
                    if (cont.isActive) cont.resume(ctrl)
                },
                ContextCompat.getMainExecutor(appContext)
            )
        }
    }

    private fun syncStateFromController(controller: MediaController) {
        val list = _playlist.value
        if (controller.mediaItemCount > 0) {
            val activeId = controller.currentMediaItem?.mediaId
            val idx = activeId?.let { id -> list.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
                ?: controller.currentMediaItemIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
            _currentTrackIndex.value = idx
            _hasSelectedTrackForSession.value = true
            _isPlaying.value = controller.isPlaying
            _currentPositionMs.value = controller.currentPosition.coerceAtLeast(0L).toFloat()
            val dur = controller.duration
            if (dur > 0L) {
                _currentDurationMs.value = dur.toFloat()
            }
            MediaPlaybackActivityBus.setAudioPlaying(controller.isPlaying)
            val target = pendingShuffleOverride
            val withinGrace = target != null && (SystemClock.elapsedRealtime() - pendingShuffleSetAtMs) < 1500L
            if (withinGrace && controller.shuffleModeEnabled != target) {
                controller.shuffleModeEnabled = target!!
                _isShuffleEnabled.value = target
            } else {
                pendingShuffleOverride = null
                _isShuffleEnabled.value = controller.shuffleModeEnabled
            }
            _repeatMode.value = controller.repeatMode
            if (controller.isPlaying) {
                startActiveLoopers()
            }
        }
    }

    private fun startActiveLoopers() {
        if (positionTickerJob?.isActive != true) {
            positionTickerJob = scope.launch {
                var ticksSinceSave = 0
                while (isActive && _isPlaying.value) {
                    if (!isDraggingSlider) {
                        val ctrl = mediaController
                        if (ctrl != null && ctrl.isConnected) {
                            val pos = ctrl.currentPosition.coerceAtLeast(0L)
                            val now = SystemClock.elapsedRealtime()
                            if (now >= seekGraceUntilElapsedMs || kotlin.math.abs(pos - _currentPositionMs.value.toLong()) < 400L) {
                                _currentPositionMs.value = pos.toFloat()
                            }
                            val dur = ctrl.duration
                            if (dur > 0L) {
                                _currentDurationMs.value = dur.toFloat()
                            }
                            ticksSinceSave++
                            if (ticksSinceSave >= 20) {
                                ticksSinceSave = 0
                                persistCurrentPlaybackState()
                            }
                        }
                    }
                    delay(100L)
                }
            }
        }

        if (listenSecondsJob?.isActive != true) {
            listenSecondsJob = scope.launch {
                var pendingSeconds = 0L
                try {
                    while (isActive && _isPlaying.value) {
                        delay(1000L)
                        pendingSeconds += 1L
                        _totalListenSeconds.value += 1L
                        prefsRepo.tickDailyListenAndStreak(1)
                        if (pendingSeconds >= 5L) {
                            prefsRepo.addListenSeconds(pendingSeconds)
                            pendingSeconds = 0L
                        }
                    }
                } finally {
                    if (pendingSeconds > 0L) {
                        prefsRepo.addListenSeconds(pendingSeconds)
                    }
                }
            }
        }
    }

    private fun stopActiveLoopers() {
        positionTickerJob?.cancel()
        positionTickerJob = null
        listenSecondsJob?.cancel()
        listenSecondsJob = null
    }

    private fun restoreLastPlayedTrack() {
        val savedLast = prefsRepo.getLastPlayedAudioTrack() ?: return
        val cachedUri = OnlineSongCoverFetcher.getCachedCoverUriIfExists(appContext, savedLast.track)
        val baseRestored = if (!cachedUri.isNullOrBlank()) {
            savedLast.track.copy(albumArtUri = cachedUri)
        } else {
            savedLast.track
        }
        val restoredTrack = prefsRepo.applyTrackMetadataOverrides(listOf(baseRestored)).first()
        val currentList = _playlist.value
        val existingIdx = currentList.indexOfFirst { candidate ->
            candidate.id == restoredTrack.id ||
                (!candidate.audioUri.isNullOrBlank() && candidate.audioUri == restoredTrack.audioUri)
        }
        if (existingIdx >= 0) {
            _currentTrackIndex.value = existingIdx
        } else {
            _playlist.value = listOf(restoredTrack) + currentList
            _currentTrackIndex.value = 0
        }
        val effectiveDurMs = maxOf(savedLast.durationMs, restoredTrack.durationSeconds * 1000L)
        val resumePosMs = resolveResumePositionMs(restoredTrack, effectiveDurMs).let { fromMap ->
            if (fromMap > 0L) {
                fromMap
            } else if (savedLast.positionMs > 0L && (effectiveDurMs <= 3000L || savedLast.positionMs < effectiveDurMs - 1500L)) {
                savedLast.positionMs
            } else {
                0L
            }
        }
        _currentDurationMs.value = effectiveDurMs.toFloat()
        _currentPositionMs.value = resumePosMs.toFloat()
        _hasSelectedTrackForSession.value = true
    }

    fun getSavedProgressMs(track: LocalAudioTrack): Long {
        val map = _trackProgressMap.value
        val primaryKey = prefsRepo.audioProgressKey(track.id, track.audioUri)
        val entry = map[primaryKey] ?: map["id:${track.id}"]
        return entry?.positionMs?.coerceAtLeast(0L) ?: 0L
    }

    private fun resolveResumePositionMs(
        track: LocalAudioTrack,
        knownDurationMs: Long = track.durationSeconds * 1000L
    ): Long {
        val map = _trackProgressMap.value
        val primaryKey = prefsRepo.audioProgressKey(track.id, track.audioUri)
        val entry = map[primaryKey] ?: map["id:${track.id}"] ?: return 0L
        val dur = maxOf(knownDurationMs, entry.durationMs)
        if (entry.positionMs <= 0L) return 0L
        if (dur > 3000L && entry.positionMs >= dur - 1500L) return 0L
        return if (dur > 0L) entry.positionMs.coerceIn(0L, (dur - 500L).coerceAtLeast(0L)) else entry.positionMs
    }

    private fun persistTrackProgress(
        track: LocalAudioTrack,
        positionMs: Long,
        durationMs: Long,
        flushSync: Boolean = false
    ) {
        val safeDur = durationMs.coerceAtLeast(track.durationSeconds * 1000L)
        val normalizedPos = if (safeDur > 3000L && positionMs >= safeDur - 1500L) {
            0L
        } else {
            positionMs.coerceAtLeast(0L)
        }
        _trackProgressMap.value = prefsRepo.saveAudioTrackProgress(
            trackId = track.id,
            audioUri = track.audioUri,
            positionMs = normalizedPos,
            durationMs = safeDur,
            flushSync = flushSync
        )
        prefsRepo.saveLastPlayedAudioTrack(
            track = track,
            positionMs = normalizedPos,
            durationMs = safeDur,
            flushSync = flushSync
        )
    }

    fun persistCurrentPlaybackState(flushSync: Boolean = false) {
        val list = _playlist.value
        val track = list.getOrElse(_currentTrackIndex.value) { return }
        val ctrl = mediaController
        val posMs = if (ctrl != null && ctrl.isConnected && ctrl.mediaItemCount > 0) {
            ctrl.currentPosition.coerceAtLeast(0L)
        } else {
            _currentPositionMs.value.toLong().coerceAtLeast(0L)
        }
        val durMs = if (ctrl != null && ctrl.isConnected && ctrl.duration > 0L) {
            ctrl.duration
        } else {
            _currentDurationMs.value.toLong().coerceAtLeast(track.durationSeconds * 1000L)
        }
        if (_hasSelectedTrackForSession.value || posMs > 0L) {
            persistTrackProgress(track, posMs, durMs, flushSync)
        }
    }

    fun persistFromServicePlayer(mediaId: String?, positionMs: Long, durationMs: Long) {
        val list = _playlist.value
        val matchedTrack = mediaId?.let { id -> list.firstOrNull { it.id == id } }
            ?: list.getOrNull(_currentTrackIndex.value)
            ?: return
        val safePos = positionMs.coerceAtLeast(0L)
        val safeDur = durationMs.takeIf { it > 0L } ?: (matchedTrack.durationSeconds * 1000L)
        _currentPositionMs.value = safePos.toFloat()
        _currentDurationMs.value = safeDur.toFloat()
        persistTrackProgress(matchedTrack, safePos, safeDur, flushSync = true)
    }

    fun getCurrentTrack(): LocalAudioTrack {
        val list = _playlist.value
        return list.getOrElse(_currentTrackIndex.value) { starterTracks[0] }
    }

    private fun filterDeviceAudioTracks(rawTracks: List<LocalAudioTrack>): List<LocalAudioTrack> {
        val detectedFolders = rawTracks
            .mapNotNull { it.folderName.trim().takeIf { name -> name.isNotEmpty() } }
            .distinct()
            .sorted()
        _detectedDeviceFolders.value = detectedFolders

        val minDur = _minDurationSeconds.value
        val excludedLower = _excludedFolders.value
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotEmpty() }

        return rawTracks.filter { track ->
            val durationOk = track.durationSeconds >= minDur
            val folderLower = track.folderName.trim().lowercase(Locale.ROOT)
            val folderOk = excludedLower.none { ex ->
                folderLower == ex || folderLower.contains(ex)
            }
            durationOk && folderOk
        }
    }

    fun setCapsuleMiniPlayerEnabled(enabled: Boolean) {
        prefsRepo.setListenCapsuleMiniPlayerEnabled(enabled)
        _isCapsuleMiniPlayerEnabled.value = enabled
    }

    fun setCrossfadeEnabled(enabled: Boolean, isArabic: Boolean = false) {
        prefsRepo.setListenCrossfadeEnabled(enabled)
        _isCrossfadeEnabled.value = enabled
        val sec = _crossfadeDurationSeconds.value
        MusicPlaybackService.updateCrossfadeConfig(enabled, sec)
        showMessage(
            if (enabled) {
                if (isArabic) "تم تفعيل التلاشي المتداخل (${sec} ث)" else "Crossfade enabled (${sec}s)"
            } else {
                if (isArabic) "تم إيقاف التلاشي المتداخل" else "Crossfade disabled"
            }
        )
    }

    fun setCrossfadeDurationSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(1, 12)
        prefsRepo.setListenCrossfadeSeconds(clamped)
        _crossfadeDurationSeconds.value = clamped
        MusicPlaybackService.updateCrossfadeConfig(_isCrossfadeEnabled.value, clamped)
    }

    fun markCrossfadeAutoTransition() {
        isCrossfadeAutoTransition = true
    }

    fun setMinDurationFilterSeconds(seconds: Int, isArabic: Boolean = false) {
        val safeSec = seconds.coerceAtLeast(0)
        prefsRepo.setListenMinDurationSeconds(safeSec)
        _minDurationSeconds.value = safeSec
        applyUpdatedDeviceFilters(isArabic)
    }

    fun toggleExcludedFolder(folderName: String, isArabic: Boolean = false) {
        val trimmed = folderName.trim()
        if (trimmed.isEmpty()) return
        val updated = _excludedFolders.value.toMutableSet()
        val existingMatch = updated.firstOrNull { it.equals(trimmed, ignoreCase = true) }
        if (existingMatch != null) {
            updated.remove(existingMatch)
        } else {
            updated.add(trimmed)
        }
        prefsRepo.setListenExcludedFolders(updated)
        _excludedFolders.value = updated
        applyUpdatedDeviceFilters(isArabic)
    }

    private fun applyUpdatedDeviceFilters(isArabic: Boolean) {
        if (lastRawDeviceTracks.isEmpty()) {
            if (LocalMediaScanner.hasStorageOrAudioPermission(appContext)) {
                scanDeviceAudios(isArabic)
            }
            return
        }
        val filtered = filterDeviceAudioTracks(lastRawDeviceTracks)
        val activeTrack = getCurrentTrack()
        val activeIsPlaying = _isPlaying.value
        val nonDeviceCustom = _playlist.value.filter { !it.isFromDevice && it.id !in starterTracks.map { st -> st.id } }

        val updatedList = buildList {
            if (_hasSelectedTrackForSession.value && activeIsPlaying &&
                filtered.none { it.id == activeTrack.id } &&
                nonDeviceCustom.none { it.id == activeTrack.id }
            ) {
                add(activeTrack)
            }
            addAll(nonDeviceCustom)
            addAll(filtered)
        }.ifEmpty { starterTracks }

        _playlist.value = updatedList
        val newIdx = updatedList.indexOfFirst { it.id == activeTrack.id }
        _currentTrackIndex.value = if (newIdx >= 0) newIdx else 0
        showMessage(
            if (isArabic) "تم تحديث المكتبة (${filtered.size} أغنية)"
            else "Library updated (${filtered.size} tracks)"
        )
    }

    fun autoScanDeviceAudiosIfPermitted() {
        if (hasAutoScannedOnInit) return
        if (!LocalMediaScanner.hasStorageOrAudioPermission(appContext)) return
        hasAutoScannedOnInit = true
        scope.launch {
            val rawAudios = withContext(Dispatchers.IO) {
                val scanned = LocalMediaScanner.scanDeviceAudios(appContext)
                val withCovers = OnlineSongCoverFetcher.applyCachedCovers(appContext, scanned)
                prefsRepo.applyTrackMetadataOverrides(withCovers)
            }
            lastRawDeviceTracks = rawAudios
            val deviceAudios = filterDeviceAudioTracks(rawAudios)
            if (deviceAudios.isNotEmpty()) {
                val activeTrack = getCurrentTrack()
                val matchIdx = deviceAudios.indexOfFirst { candidate ->
                    candidate.id == activeTrack.id ||
                        (!candidate.audioUri.isNullOrBlank() && candidate.audioUri == activeTrack.audioUri)
                }
                if (_hasSelectedTrackForSession.value) {
                    val updatedList = if (matchIdx >= 0) {
                        deviceAudios
                    } else {
                        listOf(activeTrack) + deviceAudios
                    }
                    _playlist.value = updatedList
                    _currentTrackIndex.value = if (matchIdx >= 0) matchIdx else 0
                } else {
                    _playlist.value = deviceAudios
                    _currentTrackIndex.value = 0
                    val firstDur = deviceAudios[0].durationSeconds * 1000L
                    _currentDurationMs.value = firstDur.toFloat()
                    _currentPositionMs.value = resolveResumePositionMs(deviceAudios[0], firstDur).toFloat()
                }
                ensureHighResCoverForTrack(getCurrentTrack())
            }
        }
    }

    fun scanDeviceAudios(isArabic: Boolean) {
        scope.launch {
            val rawAudios = withContext(Dispatchers.IO) {
                val scanned = LocalMediaScanner.scanDeviceAudios(appContext)
                val withCovers = OnlineSongCoverFetcher.applyCachedCovers(appContext, scanned)
                prefsRepo.applyTrackMetadataOverrides(withCovers)
            }
            lastRawDeviceTracks = rawAudios
            val deviceAudios = filterDeviceAudioTracks(rawAudios)
            if (deviceAudios.isNotEmpty()) {
                val current = _playlist.value
                val activeTrack = getCurrentTrack()
                val customPicked = current.filter { !it.isFromDevice && it.id !in starterTracks.map { st -> st.id } }
                val updatedList = buildList {
                    addAll(customPicked)
                    addAll(deviceAudios)
                }.distinctBy { it.id }
                _playlist.value = updatedList
                val updatedIdx = updatedList.indexOfFirst { it.id == activeTrack.id }
                if (updatedIdx >= 0) {
                    _currentTrackIndex.value = updatedIdx
                }
                showMessage(
                    if (isArabic) "تم العثور على ${deviceAudios.size} ملف صوتي من الهاتف"
                    else "Found ${deviceAudios.size} device audio tracks"
                )
            } else {
                showMessage(
                    if (isArabic) "لم يتم العثور على ملفات صوتية مطابقة للفلتر"
                    else "No audio files matched your filters"
                )
            }
        }
    }

    fun appendAndPlayPickedTracks(uris: List<Uri>, isArabic: Boolean) {
        if (uris.isEmpty()) return
        scope.launch {
            val parsedTracks = withContext(Dispatchers.IO) {
                val parsed = uris.map { uri -> LocalMediaScanner.parseUriToAudioTrack(appContext, uri) }
                val withCovers = OnlineSongCoverFetcher.applyCachedCovers(appContext, parsed)
                prefsRepo.applyTrackMetadataOverrides(withCovers)
            }
            val current = _playlist.value
            val startIndex = current.size
            _playlist.value = current + parsedTracks
            playTrack(startIndex, isArabic)
            showMessage(
                if (isArabic) "تم فتح ${parsedTracks.size} ملف صوتي بنجاح"
                else "Loaded ${parsedTracks.size} audio files"
            )
        }
    }

    fun playTrack(index: Int, isArabic: Boolean = false) {
        val list = _playlist.value
        if (index !in list.indices) return
        MusicPlaybackService.cancelCrossfadeIfActive()
        isCrossfadeAutoTransition = false

        val previousIndex = _currentTrackIndex.value
        if (_hasSelectedTrackForSession.value && previousIndex in list.indices && previousIndex != index) {
            val previousTrack = list[previousIndex]
            val liveCtrl = mediaController
            val outgoingPos = if (liveCtrl != null && liveCtrl.isConnected && liveCtrl.mediaItemCount > 0) {
                liveCtrl.currentPosition.coerceAtLeast(0L)
            } else {
                _currentPositionMs.value.toLong().coerceAtLeast(0L)
            }
            val outgoingDur = if (liveCtrl != null && liveCtrl.isConnected && liveCtrl.duration > 0L) {
                liveCtrl.duration
            } else {
                _currentDurationMs.value.toLong().coerceAtLeast(previousTrack.durationSeconds * 1000L)
            }
            persistTrackProgress(previousTrack, outgoingPos, outgoingDur)
        }

        val track = list[index]
        val trackDurationMs = track.durationSeconds * 1000L
        val resumePosMs = resolveResumePositionMs(track, trackDurationMs)
        _hasSelectedTrackForSession.value = true
        _currentTrackIndex.value = index
        _currentPositionMs.value = resumePosMs.toFloat()
        _currentDurationMs.value = trackDurationMs.toFloat()
        recordPlayTelemetry(track)
        prefsRepo.saveLastPlayedAudioTrack(track, resumePosMs, trackDurationMs)
        ensureLyricsForTrack(track)
        ensureHighResCoverForTrack(track)

        playbackJob?.cancel()
        playbackJob = scope.launch {
            val controller = ensureController()
            if (controller == null) {
                showMessage(
                    if (isArabic) "تعذر تشغيل خدمة الموسيقى في الخلفية"
                    else "Unable to connect to background music service"
                )
                return@launch
            }

            // Ensure volume is restored if previously faded by sleep timer
            if (controller.volume < 0.99f && _sleepTimerRemainingSeconds.value <= 0) {
                controller.volume = 1f
            }

            // Fast path: if the controller queue already matches our playlist, jump cleanly
            val currentList = _playlist.value
            val queueMatches = controller.mediaItemCount == currentList.size &&
                index < controller.mediaItemCount &&
                controller.getMediaItemAt(index).mediaId == track.id

            val targetArtBytes = withContext(Dispatchers.IO) {
                resolveTrackArtworkBytes(track)
            }

            if (queueMatches) {
                suppressNextAutoTransitionTelemetry = true
                isManualPlayTrackTransition = true
                controller.shuffleModeEnabled = _isShuffleEnabled.value
                controller.repeatMode = _repeatMode.value
                if (targetArtBytes != null && index != controller.currentMediaItemIndex) {
                    val uri = resolvePlayableTrackUri(track)
                    controller.replaceMediaItem(index, buildMediaItem(track, uri, targetArtBytes))
                }
                controller.seekTo(index, resumePosMs)
                controller.prepare()
                controller.play()
                preloadAdjacentArtwork(index)
                return@launch
            }

            val mediaItems = withContext(Dispatchers.IO) {
                currentList.mapIndexed { idx, item ->
                    val uri = resolvePlayableTrackUri(item)
                    val art = if (idx == index) targetArtBytes else artworkBytesCache.get(item.id)
                    buildMediaItem(item, uri, art)
                }
            }

            suppressNextAutoTransitionTelemetry = true
            isManualPlayTrackTransition = true
            controller.shuffleModeEnabled = _isShuffleEnabled.value
            controller.repeatMode = _repeatMode.value
            controller.setMediaItems(mediaItems, index, resumePosMs)
            controller.prepare()
            controller.play()
            preloadAdjacentArtwork(index)
        }
    }

    fun playTrackObject(track: LocalAudioTrack, isArabic: Boolean = false) {
        val current = _playlist.value
        val existingIdx = current.indexOfFirst { candidate ->
            candidate.id == track.id ||
                (!candidate.audioUri.isNullOrBlank() && candidate.audioUri == track.audioUri)
        }
        if (existingIdx >= 0) {
            playTrack(existingIdx, isArabic)
        } else {
            _playlist.value = listOf(track) + current
            playTrack(0, isArabic)
        }
    }

    fun playTrackFromQueue(
        track: LocalAudioTrack,
        queue: List<LocalAudioTrack>,
        isArabic: Boolean = false
    ) {
        val cleaned = queue.distinctBy { it.id }
        val resolvedQueue = when {
            cleaned.isEmpty() -> listOf(track)
            cleaned.any {
                it.id == track.id ||
                    (!it.audioUri.isNullOrBlank() && it.audioUri == track.audioUri)
            } -> cleaned
            else -> listOf(track) + cleaned
        }
        val targetIdx = resolvedQueue.indexOfFirst {
            it.id == track.id ||
                (!it.audioUri.isNullOrBlank() && it.audioUri == track.audioUri)
        }.coerceAtLeast(0)

        unshuffledPlaylistBackup = null
        val previousTrack = getCurrentTrack()
        val liveCtrl = mediaController
        val sameTrackAlreadyPlaying = _hasSelectedTrackForSession.value &&
            previousTrack.id == resolvedQueue[targetIdx].id &&
            (_isPlaying.value || (liveCtrl != null && liveCtrl.isConnected && liveCtrl.mediaItemCount > 0))
        val playlistOrderChanged = _playlist.value.map { it.id } != resolvedQueue.map { it.id }

        if (playlistOrderChanged) {
            _playlist.value = resolvedQueue
            if (sameTrackAlreadyPlaying && liveCtrl != null && liveCtrl.isConnected) {
                _currentTrackIndex.value = targetIdx
                scope.launch {
                    val activeId = resolvedQueue[targetIdx].id
                    val (beforeItems, afterItems) = withContext(Dispatchers.IO) {
                        val before = resolvedQueue.take(targetIdx).map { t ->
                            val uri = resolvePlayableTrackUri(t)
                            val art = resolveTrackArtworkBytes(t)
                            buildMediaItem(t, uri, art)
                        }
                        val after = resolvedQueue.drop(targetIdx + 1).map { t ->
                            val uri = resolvePlayableTrackUri(t)
                            val art = resolveTrackArtworkBytes(t)
                            buildMediaItem(t, uri, art)
                        }
                        before to after
                    }
                    if (!liveCtrl.isConnected || _playlist.value.map { it.id } != resolvedQueue.map { it.id }) {
                        return@launch
                    }
                    val currentMediaIdx = liveCtrl.currentMediaItemIndex
                    if (currentMediaIdx in 0 until liveCtrl.mediaItemCount &&
                        liveCtrl.getMediaItemAt(currentMediaIdx).mediaId == activeId
                    ) {
                        if (currentMediaIdx + 1 < liveCtrl.mediaItemCount) {
                            liveCtrl.removeMediaItems(currentMediaIdx + 1, liveCtrl.mediaItemCount)
                        }
                        if (currentMediaIdx > 0) {
                            liveCtrl.removeMediaItems(0, currentMediaIdx)
                        }
                        if (beforeItems.isNotEmpty()) {
                            liveCtrl.addMediaItems(0, beforeItems)
                        }
                        if (afterItems.isNotEmpty()) {
                            liveCtrl.addMediaItems(afterItems)
                        }
                        liveCtrl.shuffleModeEnabled = _isShuffleEnabled.value
                        liveCtrl.repeatMode = _repeatMode.value
                    } else {
                        playTrack(targetIdx, isArabic)
                    }
                }
                if (!_isPlaying.value) {
                    toggleCurrentPlayPause(isArabic)
                }
                return
            }
        }
        playTrack(targetIdx, isArabic)
    }

    fun playExternalAudioUri(uri: Uri, isArabic: Boolean = false) {
        scope.launch {
            val parsedTrack = withContext(Dispatchers.IO) {
                val parsed = LocalMediaScanner.parseUriToAudioTrack(appContext, uri)
                val cachedUri = OnlineSongCoverFetcher.getCachedCoverUriIfExists(appContext, parsed)
                val withCover = if (!cachedUri.isNullOrBlank()) parsed.copy(albumArtUri = cachedUri) else parsed
                prefsRepo.applyTrackMetadataOverrides(listOf(withCover)).first()
            }
            playTrackObject(parsedTrack, isArabic)
        }
    }

    fun playFromSearchQuery(
        query: String?,
        title: String?,
        artist: String?,
        isArabic: Boolean = false
    ) {
        val terms = listOfNotNull(title, artist, query)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val list = _playlist.value
        if (list.isEmpty()) return
        if (terms.isEmpty()) {
            playTrack(_currentTrackIndex.value.coerceIn(0, list.lastIndex), isArabic)
            return
        }
        val matchIdx = list.indexOfFirst { track ->
            terms.any { term ->
                track.title.contains(term, ignoreCase = true) ||
                    track.artist.contains(term, ignoreCase = true) ||
                    track.album.contains(term, ignoreCase = true)
            }
        }
        if (matchIdx >= 0) {
            playTrack(matchIdx, isArabic)
        } else {
            playTrack(_currentTrackIndex.value.coerceIn(0, list.lastIndex), isArabic)
        }
    }

    fun toggleCurrentPlayPause(isArabic: Boolean = false) {
        val controller = mediaController
        if (controller != null && controller.isConnected && controller.mediaItemCount > 0) {
            if (controller.isPlaying) {
                controller.pause()
                persistCurrentPlaybackState()
            } else {
                _hasSelectedTrackForSession.value = true
                if (controller.playbackState == Player.STATE_IDLE) {
                    playTrack(_currentTrackIndex.value, isArabic)
                } else {
                    controller.play()
                }
            }
        } else {
            playTrack(_currentTrackIndex.value, isArabic)
        }
    }

    fun skipNext(isArabic: Boolean = false) {
        val list = _playlist.value
        if (list.isEmpty()) return
        val nextIndex = if (_isShuffleEnabled.value && list.size > 1) {
            val candidates = list.indices.filter { it != _currentTrackIndex.value }
            candidates.random()
        } else {
            (_currentTrackIndex.value + 1) % list.size
        }
        playTrack(nextIndex, isArabic)
    }

    fun skipPrevious(isArabic: Boolean = false) {
        val list = _playlist.value
        if (list.isEmpty()) return
        val prevIndex = if (_currentTrackIndex.value > 0) _currentTrackIndex.value - 1 else list.lastIndex
        playTrack(prevIndex, isArabic)
    }

    fun setShuffleEnabled(
        enabled: Boolean,
        isArabic: Boolean = false,
        showToast: Boolean = true
    ) {
        pendingShuffleOverride = enabled
        pendingShuffleSetAtMs = SystemClock.elapsedRealtime()
        _isShuffleEnabled.value = enabled

        val ctrl = mediaController
        if (ctrl != null && ctrl.isConnected) {
            ctrl.shuffleModeEnabled = enabled
        } else {
            scope.launch {
                val connected = ensureController()
                if (connected != null && connected.isConnected) {
                    connected.shuffleModeEnabled = _isShuffleEnabled.value
                }
            }
        }

        if (!enabled) {
            val backup = unshuffledPlaylistBackup
            unshuffledPlaylistBackup = null
            if (backup != null && backup.isNotEmpty()) {
                val activeTrack = getCurrentTrack()
                val restoredIdx = backup.indexOfFirst { it.id == activeTrack.id }
                if (restoredIdx >= 0) {
                    _playlist.value = backup
                    _currentTrackIndex.value = restoredIdx
                    val controller = mediaController
                    if (controller != null && controller.isConnected) {
                        scope.launch {
                            val (beforeItems, afterItems) = withContext(Dispatchers.IO) {
                                val before = backup.take(restoredIdx).map { t ->
                                    val uri = resolvePlayableTrackUri(t)
                                    val art = resolveTrackArtworkBytes(t)
                                    buildMediaItem(t, uri, art)
                                }
                                val after = backup.drop(restoredIdx + 1).map { t ->
                                    val uri = resolvePlayableTrackUri(t)
                                    val art = resolveTrackArtworkBytes(t)
                                    buildMediaItem(t, uri, art)
                                }
                                before to after
                            }
                            if (_isShuffleEnabled.value || !controller.isConnected) return@launch
                            val currentMediaIdx = controller.currentMediaItemIndex
                            if (currentMediaIdx in 0 until controller.mediaItemCount &&
                                controller.getMediaItemAt(currentMediaIdx).mediaId == activeTrack.id
                            ) {
                                if (currentMediaIdx + 1 < controller.mediaItemCount) {
                                    controller.removeMediaItems(currentMediaIdx + 1, controller.mediaItemCount)
                                }
                                if (currentMediaIdx > 0) {
                                    controller.removeMediaItems(0, currentMediaIdx)
                                }
                                if (beforeItems.isNotEmpty()) {
                                    controller.addMediaItems(0, beforeItems)
                                }
                                if (afterItems.isNotEmpty()) {
                                    controller.addMediaItems(afterItems)
                                }
                            }
                            controller.shuffleModeEnabled = false
                        }
                    }
                }
            }
        }

        if (showToast) {
            showMessage(
                if (enabled) {
                    if (isArabic) "تم تفعيل التشغيل العشوائي" else "Shuffle on"
                } else {
                    if (isArabic) "تم إيقاف التشغيل العشوائي" else "Shuffle off"
                }
            )
        }
    }

    fun toggleShuffleMode(isArabic: Boolean = false) {
        setShuffleEnabled(
            enabled = !_isShuffleEnabled.value,
            isArabic = isArabic,
            showToast = true
        )
    }

    fun cycleRepeatMode(isArabic: Boolean = false) {
        val next = when (_repeatMode.value) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        _repeatMode.value = next
        if (next == Player.REPEAT_MODE_ALL) {
            _isAutoplayInfinite.value = true
        }
        val ctrl = mediaController
        if (ctrl != null && ctrl.isConnected) {
            ctrl.repeatMode = next
        }
        showMessage(
            when (next) {
                Player.REPEAT_MODE_ONE -> if (isArabic) "تكرار المقطع الحالي" else "Repeat one"
                Player.REPEAT_MODE_ALL -> if (isArabic) "تكرار قائمة التشغيل" else "Repeat all"
                else -> if (isArabic) "إيقاف التكرار" else "Repeat off"
            }
        )
    }

    fun toggleAutoplayInfinite(isArabic: Boolean = false) {
        val next = !_isAutoplayInfinite.value
        _isAutoplayInfinite.value = next
        val targetRepeat = if (next) {
            if (_repeatMode.value == Player.REPEAT_MODE_OFF) Player.REPEAT_MODE_ALL else _repeatMode.value
        } else {
            if (_repeatMode.value == Player.REPEAT_MODE_ALL) Player.REPEAT_MODE_OFF else _repeatMode.value
        }
        _repeatMode.value = targetRepeat
        val ctrl = mediaController
        if (ctrl != null && ctrl.isConnected) {
            ctrl.repeatMode = targetRepeat
        }
        showMessage(
            if (next) {
                if (isArabic) "التشغيل المستمر مفعّل" else "Endless autoplay on"
            } else {
                if (isArabic) "التشغيل المستمر متوقف" else "Endless autoplay off"
            }
        )
    }

    fun queueTrackNext(track: LocalAudioTrack, isArabic: Boolean = false) {
        val list = _playlist.value
        if (list.isEmpty()) return
        val currentIdx = _currentTrackIndex.value.coerceIn(0, list.lastIndex)
        val currentTrack = list[currentIdx]

        // If triggered on the currently playing track from Now Playing options, advance immediately to the next track
        if (track.id == currentTrack.id) {
            skipNext(isArabic)
            val nextIdx = if (list.size > 1) (currentIdx + 1) % list.size else currentIdx
            val nextTitle = _playlist.value.getOrNull(nextIdx)?.title ?: track.title
            showMessage(
                if (isArabic) "جاري تشغيل التالي: $nextTitle" else "Playing next: $nextTitle"
            )
            return
        }

        // Otherwise move or insert the chosen track directly after the current track in the queue
        val targetInsertIdx = (currentIdx + 1).coerceAtMost(list.size)
        val existingIdx = list.indexOfFirst { it.id == track.id }
        val mutable = list.toMutableList()
        var adjustedCurrentIdx = currentIdx
        val finalInsertIdx: Int
        if (existingIdx >= 0) {
            if (existingIdx == targetInsertIdx) {
                showMessage(if (isArabic) "التالي: ${track.title}" else "Up next: ${track.title}")
                return
            }
            val removed = mutable.removeAt(existingIdx)
            if (existingIdx < currentIdx) {
                adjustedCurrentIdx = (currentIdx - 1).coerceAtLeast(0)
            }
            finalInsertIdx = (adjustedCurrentIdx + 1).coerceAtMost(mutable.size)
            mutable.add(finalInsertIdx, removed)
        } else {
            finalInsertIdx = targetInsertIdx
            mutable.add(finalInsertIdx, track)
        }
        _playlist.value = mutable
        _currentTrackIndex.value = adjustedCurrentIdx

        val controller = mediaController
        if (controller != null && controller.isConnected && controller.mediaItemCount > 0) {
            if (existingIdx >= 0 && existingIdx < controller.mediaItemCount) {
                controller.moveMediaItem(existingIdx, finalInsertIdx.coerceAtMost(controller.mediaItemCount - 1))
            } else {
                scope.launch {
                    val uri = withContext(Dispatchers.IO) { resolvePlayableTrackUri(track) }
                    val art = withContext(Dispatchers.IO) { resolveTrackArtworkBytes(track) }
                    val item = buildMediaItem(track, uri, art)
                    val safePos = (controller.currentMediaItemIndex + 1).coerceIn(0, controller.mediaItemCount)
                    controller.addMediaItem(safePos, item)
                }
            }
        }

        showMessage(
            if (isArabic) "تمت جدولة التالي: ${track.title}" else "Queued next: ${track.title}"
        )
    }

    fun appendToQueue(track: LocalAudioTrack, isArabic: Boolean = false) {
        val list = _playlist.value
        if (list.isEmpty()) {
            playTrackObject(track, isArabic)
            return
        }
        val currentIdx = _currentTrackIndex.value.coerceIn(0, list.lastIndex)
        val existingIdx = list.indexOfFirst { it.id == track.id }
        val mutable = list.toMutableList()
        var adjustedCurrentIdx = currentIdx

        if (existingIdx >= 0) {
            if (existingIdx == list.lastIndex || existingIdx == currentIdx) {
                if (existingIdx == currentIdx && list.size > 1) {
                    mutable.add(track)
                } else {
                    showMessage(
                        if (isArabic) "الأغنية موجودة في قائمة الانتظار" else "Already in queue"
                    )
                    return
                }
            } else {
                val moved = mutable.removeAt(existingIdx)
                if (existingIdx < currentIdx) {
                    adjustedCurrentIdx = (currentIdx - 1).coerceAtLeast(0)
                }
                mutable.add(moved)
            }
        } else {
            mutable.add(track)
        }

        _playlist.value = mutable
        _currentTrackIndex.value = adjustedCurrentIdx.coerceIn(0, mutable.lastIndex)

        val controller = mediaController
        if (controller != null && controller.isConnected) {
            if (existingIdx >= 0 && existingIdx != currentIdx && existingIdx < controller.mediaItemCount) {
                controller.moveMediaItem(existingIdx, (controller.mediaItemCount - 1).coerceAtLeast(0))
            } else {
                scope.launch {
                    val uri = withContext(Dispatchers.IO) { resolvePlayableTrackUri(track) }
                    val art = withContext(Dispatchers.IO) { resolveTrackArtworkBytes(track) }
                    val item = buildMediaItem(track, uri, art)
                    controller.addMediaItem(item)
                }
            }
        }

        showMessage(
            if (isArabic) "تمت الإضافة إلى قائمة الانتظار: ${track.title}" else "Added to queue: ${track.title}"
        )
    }

    fun startSmartMixFromTrack(seedTrack: LocalAudioTrack, isArabic: Boolean = false) {
        val list = _playlist.value
        if (list.size <= 1) {
            showMessage(
                if (isArabic) "أضف المزيد من الأغاني لتشغيل المزيج" else "Add more songs to start a mix"
            )
            return
        }
        val others = list.filter { it.id != seedTrack.id }
        val seedArtist = seedTrack.artist.trim().lowercase(Locale.ROOT)
        val seedAlbum = seedTrack.album.trim().lowercase(Locale.ROOT)
        val related = others.filter {
            (seedArtist.isNotBlank() && it.artist.trim().lowercase(Locale.ROOT) == seedArtist) ||
                (seedAlbum.isNotBlank() && it.album.trim().lowercase(Locale.ROOT) == seedAlbum)
        }.shuffled()
        val relatedIds = related.map { it.id }.toSet()
        val remaining = others.filterNot { it.id in relatedIds }.shuffled()
        val mixedQueue = listOf(seedTrack) + related + remaining

        if (unshuffledPlaylistBackup == null) {
            unshuffledPlaylistBackup = list
        }
        val currentTrack = list.getOrNull(_currentTrackIndex.value)
        val keepCurrentPlaying = currentTrack?.id == seedTrack.id
        _playlist.value = mixedQueue
        _currentTrackIndex.value = 0
        pendingShuffleOverride = true
        pendingShuffleSetAtMs = SystemClock.elapsedRealtime()
        _isShuffleEnabled.value = true

        if (keepCurrentPlaying) {
            val controller = mediaController
            if (controller != null && controller.isConnected) {
                controller.shuffleModeEnabled = true
                scope.launch {
                    val currentMediaIdx = controller.currentMediaItemIndex
                    if (currentMediaIdx in 0 until controller.mediaItemCount) {
                        // Keep the playing item intact at index 0, replace all surrounding items
                        if (currentMediaIdx + 1 < controller.mediaItemCount) {
                            controller.removeMediaItems(currentMediaIdx + 1, controller.mediaItemCount)
                        }
                        if (currentMediaIdx > 0) {
                            controller.removeMediaItems(0, currentMediaIdx)
                        }
                        val upcomingItems = mixedQueue.drop(1).map { t ->
                            val uri = withContext(Dispatchers.IO) { resolvePlayableTrackUri(t) }
                            val art = withContext(Dispatchers.IO) { resolveTrackArtworkBytes(t) }
                            buildMediaItem(t, uri, art)
                        }
                        if (upcomingItems.isNotEmpty()) {
                            controller.addMediaItems(upcomingItems)
                        }
                    }
                }
            }
        } else {
            playTrack(0, isArabic)
        }
        preloadAdjacentArtwork(0)
        showMessage(
            if (isArabic) "تم تشغيل مزيج من: ${seedTrack.title}" else "Started mix from ${seedTrack.title}"
        )
    }

    fun removeFromQueue(index: Int, isArabic: Boolean = false) {
        val list = _playlist.value
        if (index !in list.indices || list.size <= 1) return
        val currentIdx = _currentTrackIndex.value
        if (index == currentIdx) {
            val nextIdx = if (currentIdx + 1 < list.size) currentIdx + 1 else 0
            playTrack(nextIdx, isArabic)
            return
        }

        val removedId = list[index].id
        unshuffledPlaylistBackup = unshuffledPlaylistBackup?.filterNot { it.id == removedId }
        val mutable = list.toMutableList()
        mutable.removeAt(index)
        val newCurrentIdx = if (index < currentIdx) (currentIdx - 1).coerceAtLeast(0) else currentIdx
        _playlist.value = mutable
        _currentTrackIndex.value = newCurrentIdx.coerceIn(0, mutable.lastIndex)

        val controller = mediaController
        if (controller != null && controller.isConnected && index < controller.mediaItemCount) {
            controller.removeMediaItem(index)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val list = _playlist.value
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        unshuffledPlaylistBackup = null
        val currentIdx = _currentTrackIndex.value
        val currentId = list.getOrNull(currentIdx)?.id
        val mutable = list.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        _playlist.value = mutable
        if (currentId != null) {
            val newCurrent = mutable.indexOfFirst { it.id == currentId }
            if (newCurrent >= 0) {
                _currentTrackIndex.value = newCurrent
            }
        }
        val controller = mediaController
        if (controller != null && controller.isConnected &&
            fromIndex < controller.mediaItemCount && toIndex < controller.mediaItemCount
        ) {
            controller.moveMediaItem(fromIndex, toIndex)
        }
    }

    fun removeQueueIndices(indices: Set<Int>, isArabic: Boolean = false) {
        val list = _playlist.value
        if (indices.isEmpty() || list.size <= 1) return
        val currentIdx = _currentTrackIndex.value
        val currentTrackId = list.getOrNull(currentIdx)?.id
        val removedIds = list.filterIndexed { idx, _ -> idx in indices && idx != currentIdx }.map { it.id }.toSet()
        unshuffledPlaylistBackup = unshuffledPlaylistBackup?.filterNot { it.id in removedIds }
        val filtered = list.filterIndexed { idx, _ -> idx !in indices || idx == currentIdx }
        if (filtered.size == list.size) return
        _playlist.value = filtered
        val newCurrentIdx = currentTrackId?.let { id -> filtered.indexOfFirst { it.id == id } }
            ?.takeIf { it >= 0 } ?: 0
        _currentTrackIndex.value = newCurrentIdx.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))

        val controller = mediaController
        if (controller != null && controller.isConnected) {
            val sortedDesc = indices.filter { it != currentIdx && it in 0 until controller.mediaItemCount }
                .sortedDescending()
            sortedDesc.forEach { idx ->
                controller.removeMediaItem(idx)
            }
        }
        showMessage(
            if (isArabic) "تمت إزالة المقاطع المحددة من قائمة الانتظار" else "Removed selected tracks from queue"
        )
    }

    fun ensureLyricsForTrack(track: LocalAudioTrack, forceRefresh: Boolean = false) {
        val key = lyricsRepo.trackCacheKey(track)
        if (!forceRefresh && key == lastLyricsRequestedKey &&
            (_currentLyricsState.value is TrackLyricsUiState.Searching ||
                _currentLyricsState.value is TrackLyricsUiState.Ready)
        ) {
            return
        }
        lastLyricsRequestedKey = key

        if (!forceRefresh) {
            lyricsRepo.getInstantCached(track)?.let { cached ->
                _currentLyricsState.value = TrackLyricsUiState.Ready(cached)
                return
            }
        }

        val (cleanTitle, cleanArtist) = lyricsRepo.normalizeQueryMetadata(track.title, track.artist)
        val hint = listOf(cleanArtist, cleanTitle).filter { it.isNotBlank() }.joinToString(" - ")
            .ifBlank { track.title }

        lyricsSearchJob?.cancel()
        _currentLyricsState.value = TrackLyricsUiState.Searching(hint)
        lyricsSearchJob = scope.launch {
            val state = lyricsRepo.loadOrSearchLyrics(track, forceRefreshOnline = forceRefresh)
            if (lyricsRepo.trackCacheKey(getCurrentTrack()) == key) {
                _currentLyricsState.value = state
            }
        }
    }

    fun ensureHighResCoverForTrack(
        track: LocalAudioTrack,
        forceRefresh: Boolean = false,
        isArabic: Boolean = false
    ) {
        val trackKey = OnlineSongCoverFetcher.buildTrackCoverKey(track)
        if (!forceRefresh) {
            if (!track.isFromDevice && track.albumArtUri == null) return
            if (!attemptedCoverKeys.add(trackKey)) return
        } else {
            attemptedCoverKeys.add(trackKey)
            showMessage(
                if (isArabic) "جاري البحث عن غلاف الأغنية بأعلى دقة..."
                else "Downloading ultra-HD song cover..."
            )
        }

        scope.launch {
            val result = OnlineSongCoverFetcher.resolveAndCacheSongCover(
                context = appContext,
                track = track,
                forceRefresh = forceRefresh
            )
            if (result == null) {
                if (forceRefresh) {
                    showMessage(
                        if (isArabic) "تعذر العثور على غلاف عالي الدقة لهذه الأغنية"
                        else "No ultra-HD cover found for this track"
                    )
                }
                return@launch
            }

            applyTrackUpdateAndSyncController(track) { item ->
                item.copy(albumArtUri = result.fileUri)
            }

            if (forceRefresh) {
                showMessage(
                    if (isArabic) "تم تحميل الغلاف بأعلى دقة (${result.width}×${result.height})"
                    else "Downloaded ultra-HD cover (${result.width}×${result.height})"
                )
            }
        }
    }

    fun updateTrackMetadata(
        track: LocalAudioTrack,
        newTitle: String,
        newArtist: String,
        newAlbum: String,
        pickedCoverUri: Uri?,
        isArabic: Boolean
    ) {
        val cleanTitle = newTitle.trim().ifBlank { track.title }
        val cleanArtist = newArtist.trim().ifBlank { track.artist }
        val cleanAlbum = newAlbum.trim().ifBlank { track.album }
        val titleOrArtistChanged = cleanTitle != track.title || cleanArtist != track.artist

        scope.launch {
            val savedCoverUri = if (pickedCoverUri != null) {
                OnlineSongCoverFetcher.saveCustomCoverFromUri(
                    context = appContext,
                    track = track,
                    sourceUri = pickedCoverUri
                )?.fileUri
            } else {
                null
            }

            val effectiveCoverUri = savedCoverUri ?: track.albumArtUri
            prefsRepo.saveAudioTrackMetadataOverride(
                track = track,
                overrideData = AudioTrackMetadataOverride(
                    title = cleanTitle,
                    artist = cleanArtist,
                    album = cleanAlbum,
                    customAlbumArtUri = savedCoverUri ?: track.albumArtUri?.takeIf {
                        it.contains("hd_song_covers")
                    }
                )
            )

            val refreshedTrack = applyTrackUpdateAndSyncController(track) { item ->
                item.copy(
                    title = cleanTitle,
                    artist = cleanArtist,
                    album = cleanAlbum,
                    albumArtUri = effectiveCoverUri
                )
            }

            if (titleOrArtistChanged) {
                ensureLyricsForTrack(refreshedTrack, forceRefresh = false)
            }

            showMessage(
                if (isArabic) "تم حفظ معلومات الأغنية بنجاح"
                else "Song info updated"
            )
        }
    }

    fun resetTrackMetadata(track: LocalAudioTrack, isArabic: Boolean) {
        scope.launch {
            prefsRepo.clearAudioTrackMetadataOverride(track)
            OnlineSongCoverFetcher.clearCachedCover(appContext, track)
            attemptedCoverKeys.remove(OnlineSongCoverFetcher.buildTrackCoverKey(track))

            val restoredFromSource = withContext(Dispatchers.IO) {
                when {
                    !track.isFromDevice -> starterTracks.firstOrNull { it.id == track.id }
                    !track.audioUri.isNullOrBlank() -> {
                        val parsed = LocalMediaScanner.parseUriToAudioTrack(appContext, Uri.parse(track.audioUri))
                        track.copy(
                            title = parsed.title.ifBlank { track.title },
                            artist = parsed.artist.ifBlank { track.artist },
                            album = parsed.album.ifBlank { track.album },
                            albumArtUri = null
                        )
                    }
                    else -> track.copy(albumArtUri = null)
                }
            } ?: track

            applyTrackUpdateAndSyncController(track) { restoredFromSource.copy(id = it.id, folderName = it.folderName) }
            showMessage(
                if (isArabic) "تمت استعادة المعلومات الأصلية للأغنية"
                else "Restored original song info"
            )
        }
    }

    private suspend fun applyTrackUpdateAndSyncController(
        targetTrack: LocalAudioTrack,
        transform: (LocalAudioTrack) -> LocalAudioTrack
    ): LocalAudioTrack {
        val updatedTracks = _playlist.value.map { item ->
            if (item.id == targetTrack.id || (!item.audioUri.isNullOrBlank() && item.audioUri == targetTrack.audioUri)) {
                transform(item)
            } else {
                item
            }
        }
        _playlist.value = updatedTracks
        artworkBytesCache.remove(targetTrack.id)

        val refreshedTrack = updatedTracks.firstOrNull { it.id == targetTrack.id } ?: transform(targetTrack)
        val currentActive = getCurrentTrack()
        if (currentActive.id == refreshedTrack.id) {
            val posMs = _currentPositionMs.value.toLong().coerceAtLeast(0L)
            val durMs = _currentDurationMs.value.toLong().coerceAtLeast(refreshedTrack.durationSeconds * 1000L)
            prefsRepo.saveLastPlayedAudioTrack(refreshedTrack, posMs, durMs)
        }

        val ctrl = mediaController
        if (ctrl != null && ctrl.isConnected) {
            val artBytes = withContext(Dispatchers.IO) { resolveTrackArtworkBytes(refreshedTrack) }
            val playableUri = withContext(Dispatchers.IO) { resolvePlayableTrackUri(refreshedTrack) }
            val newItem = buildMediaItem(refreshedTrack, playableUri, artBytes)
            val targetIndices = updatedTracks.mapIndexedNotNull { idx, item ->
                if (item.id == refreshedTrack.id) idx else null
            }
            for (idx in targetIndices) {
                if (idx < ctrl.mediaItemCount && ctrl.getMediaItemAt(idx).mediaId == refreshedTrack.id) {
                    if (idx != ctrl.currentMediaItemIndex) {
                        ctrl.replaceMediaItem(idx, newItem)
                    } else if (!ctrl.isPlaying) {
                        val resumePos = ctrl.currentPosition.coerceAtLeast(0L)
                        ctrl.replaceMediaItem(idx, newItem)
                        if (resumePos > 0L) ctrl.seekTo(resumePos)
                    }
                }
            }
        }
        return refreshedTrack
    }

    suspend fun searchLyricsCatalog(query: String): List<TrackLyricsResult> {
        return lyricsRepo.searchCatalog(query, getCurrentTrack())
    }

    fun applySearchedLyrics(result: TrackLyricsResult, isArabic: Boolean = false) {
        val track = getCurrentTrack()
        val key = lyricsRepo.trackCacheKey(track)
        scope.launch {
            val saved = lyricsRepo.saveSelectedLyrics(track, result)
            if (lyricsRepo.trackCacheKey(getCurrentTrack()) == key) {
                lastLyricsRequestedKey = key
                _currentLyricsState.value = TrackLyricsUiState.Ready(saved)
            }
            showMessage(
                if (isArabic) "تم حفظ كلمات الأغنية بنجاح" else "Lyrics saved for this song"
            )
        }
    }

    fun setDraggingSlider(dragging: Boolean, dragPosMs: Float? = null) {
        isDraggingSlider = dragging
        if (dragPosMs != null) {
            pendingDragPositionMs = dragPosMs
            _currentPositionMs.value = dragPosMs
        } else if (!dragging) {
            pendingDragPositionMs = null
        }
    }

    fun commitSliderDrag() {
        val targetMs = (pendingDragPositionMs ?: _currentPositionMs.value).toLong().coerceAtLeast(0L)
        pendingDragPositionMs = null
        seekTo(targetMs)
    }

    fun seekTo(positionMs: Long) {
        MusicPlaybackService.cancelCrossfadeIfActive()
        isDraggingSlider = false
        pendingDragPositionMs = null
        val clamped = positionMs.coerceAtLeast(0L)
        seekGraceUntilElapsedMs = SystemClock.elapsedRealtime() + 300L
        _currentPositionMs.value = clamped.toFloat()
        val ctrl = mediaController
        if (ctrl != null && ctrl.isConnected && ctrl.mediaItemCount > 0) {
            ctrl.seekTo(clamped)
        }
        val track = getCurrentTrack()
        val durMs = _currentDurationMs.value.toLong().coerceAtLeast(track.durationSeconds * 1000L)
        persistTrackProgress(track, clamped, durMs)
    }

    fun setSleepTimer(minutes: Int, label: String, isArabic: Boolean) {
        sleepTimerJob?.cancel()
        _sleepTimerMinutes.value = minutes
        _sleepTimerRemainingSeconds.value = if (minutes > 0) minutes * 60 else 0
        if (minutes <= 0) {
            mediaController?.volume = 1f
        }
        if (minutes > 0) {
            sleepTimerJob = scope.launch {
                while (isActive && _sleepTimerRemainingSeconds.value > 0) {
                    delay(1000L)
                    if (_isPlaying.value) {
                        val next = (_sleepTimerRemainingSeconds.value - 1).coerceAtLeast(0)
                        _sleepTimerRemainingSeconds.value = next
                        val ctrl = mediaController
                        if (next in 1..5) {
                            ctrl?.volume = (next.toFloat() / 5f).coerceIn(0f, 1f)
                        } else if (next == 0) {
                            ctrl?.pause()
                            ctrl?.volume = 1f
                            _isPlaying.value = false
                            _sleepTimerMinutes.value = 0
                            showMessage(
                                if (isArabic) "انتهى مؤقت النوم وتم إيقاف التشغيل"
                                else "Sleep timer finished. Playback stopped"
                            )
                            break
                        }
                    }
                }
            }
        }
        showMessage(
            when {
                minutes > 0 -> if (isArabic) "تم ضبط مؤقت النوم على $label" else "Sleep timer set for $label"
                minutes == -1 -> if (isArabic) "سيتوقف التشغيل تلقائياً بنهاية هذا المقطع" else "Playback will stop at track end"
                else -> if (isArabic) "تم إلغاء مؤقت النوم" else "Sleep timer disabled"
            }
        )
    }

    fun updateAudioEffects(eqBands: List<Float>, bassBoostPercent: Int, spatialEnabled: Boolean = true) {
        MusicPlaybackService.updateAudioEffects(eqBands, bassBoostPercent, spatialEnabled)
    }

    fun toggleFavorite(trackId: String, isArabic: Boolean) {
        val updated = prefsRepo.toggleListenFavorite(trackId)
        _favoriteIds.value = updated
        val added = updated.contains(trackId)
        showMessage(
            if (added) {
                if (isArabic) "تمت الإضافة إلى المفضلة" else "Added to Favorites"
            } else {
                if (isArabic) "تمت الإزالة من المفضلة" else "Removed from Favorites"
            }
        )
    }

    fun toggleDownloaded(trackId: String, isArabic: Boolean) {
        val updated = prefsRepo.toggleListenDownloaded(trackId)
        _downloadedIds.value = updated
        showMessage(
            if (updated.contains(trackId)) {
                if (isArabic) "تم الحفظ في التنزيلات" else "Saved to Downloads"
            } else {
                if (isArabic) "تمت الإزالة من التنزيلات" else "Removed from Downloads"
            }
        )
    }

    fun toggleBatchDownloaded(trackIds: List<String>, saveAll: Boolean, isArabic: Boolean) {
        if (trackIds.isEmpty()) return
        var latest = _downloadedIds.value
        trackIds.forEach { id ->
            latest = prefsRepo.toggleListenDownloaded(id, forceSaved = saveAll)
        }
        _downloadedIds.value = latest
        showMessage(
            if (saveAll) {
                if (isArabic) "تم حفظ جميع المقاطع في التنزيلات" else "Saved all tracks to Downloads"
            } else {
                if (isArabic) "تمت إزالة المقاطع من التنزيلات" else "Removed tracks from Downloads"
            }
        )
    }

    fun removeFromHistory(trackId: String, isArabic: Boolean) {
        _historyIds.value = prefsRepo.removeListenHistoryId(trackId)
        showMessage(if (isArabic) "تمت الإزالة من السجل" else "Removed from history")
    }

    fun clearHistory(isArabic: Boolean) {
        prefsRepo.clearListenHistory()
        _historyIds.value = emptyList()
        showMessage(if (isArabic) "تم مسح سجل الاستماع" else "Listening history cleared")
    }

    fun saveUserPlaylists(updated: List<UserAudioPlaylist>) {
        _userPlaylists.value = updated
        prefsRepo.saveUserAudioPlaylists(updated)
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
        snackbarJob?.cancel()
        snackbarJob = scope.launch {
            delay(2500L)
            _snackbarMessage.value = null
        }
    }

    private fun recordPlayTelemetry(track: LocalAudioTrack) {
        _trackPlaysMap.value = prefsRepo.recordListenTrackPlay(track.id)
        _historyIds.value = prefsRepo.getListenHistoryIds()
        _totalPlaysCount.value = prefsRepo.getListenTotalPlays()
    }

    private suspend fun resolvePlayableTrackUri(track: LocalAudioTrack): Uri {
        val raw = track.audioUri
        if (!raw.isNullOrBlank()) {
            return Uri.parse(raw)
        }
        return BuiltInAudioGenerator.ensurePlayableUri(appContext, track.id)
    }

    private fun buildMediaItem(
        track: LocalAudioTrack,
        uri: Uri,
        artworkBytes: ByteArray?
    ): ExoMediaItem {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(track.title)
            .setDisplayTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .setSubtitle(track.artist)
            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
            .setIsPlayable(true)
            .setIsBrowsable(false)

        if (!track.albumArtUri.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(track.albumArtUri))
        }
        if (artworkBytes != null && artworkBytes.isNotEmpty()) {
            metadataBuilder.setArtworkData(artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
        }

        return ExoMediaItem.Builder()
            .setMediaId(track.id)
            .setUri(uri)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun resolveTrackArtworkBytes(track: LocalAudioTrack): ByteArray? {
        artworkBytesCache.get(track.id)?.let { return it }

        val rawBitmap: Bitmap? = if (track.isFromDevice && (!track.audioUri.isNullOrBlank() || !track.albumArtUri.isNullOrBlank())) {
            LocalMediaScanner.extractAudioCoverArt(
                context = appContext,
                audioUriStr = track.audioUri,
                albumArtUriStr = track.albumArtUri
            )
        } else {
            null
        } ?: runCatching {
            BitmapFactory.decodeResource(appContext.resources, track.albumCoverRes)
        }.getOrNull()

        if (rawBitmap == null || rawBitmap.isRecycled) return null

        val maxDim = 512
        val scaledBitmap = if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
            val scale = maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat()
            val w = (rawBitmap.width * scale).toInt().coerceAtLeast(1)
            val h = (rawBitmap.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(rawBitmap, w, h, true)
        } else {
            rawBitmap
        }

        val bytes = ByteArrayOutputStream().use { baos ->
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            baos.toByteArray()
        }
        if (scaledBitmap !== rawBitmap && !scaledBitmap.isRecycled) {
            scaledBitmap.recycle()
        }

        if (bytes.isNotEmpty()) {
            artworkBytesCache.put(track.id, bytes)
        }
        return bytes.takeIf { it.isNotEmpty() }
    }

    private fun preloadAdjacentArtwork(activeIndex: Int) {
        val list = _playlist.value
        if (list.size <= 1) return
        val candidates = listOf(
            (activeIndex + 1) % list.size,
            if (activeIndex > 0) activeIndex - 1 else list.lastIndex
        ).distinct().filter { it != activeIndex }

        scope.launch {
            for (adjIdx in candidates) {
                val track = list.getOrNull(adjIdx) ?: continue
                if (artworkBytesCache.get(track.id) != null) continue
                val bytes = withContext(Dispatchers.IO) { resolveTrackArtworkBytes(track) } ?: continue
                val uri = withContext(Dispatchers.IO) { resolvePlayableTrackUri(track) }
                val ctrl = mediaController ?: break
                if (ctrl.isConnected && adjIdx < ctrl.mediaItemCount && adjIdx != ctrl.currentMediaItemIndex) {
                    val existingItem = ctrl.getMediaItemAt(adjIdx)
                    if (existingItem.mediaId == track.id) {
                        ctrl.replaceMediaItem(adjIdx, buildMediaItem(track, uri, bytes))
                    }
                }
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ListenPlaybackManager? = null

        fun getInstance(context: Context): ListenPlaybackManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ListenPlaybackManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun persistIfInitialized() {
            INSTANCE?.persistCurrentPlaybackState(flushSync = true)
        }

        fun markCrossfadeAutoTransitionIfInitialized() {
            INSTANCE?.markCrossfadeAutoTransition()
        }

        fun isSleepTimerStoppingSoon(): Boolean {
            val inst = INSTANCE ?: return false
            val mins = inst._sleepTimerMinutes.value
            if (mins == -1) return true
            val remSec = inst._sleepTimerRemainingSeconds.value
            val fadeSec = inst._crossfadeDurationSeconds.value
            return mins > 0 && remSec in 1..(fadeSec + 6)
        }
    }
}
