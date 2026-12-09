package com.example.media

import android.app.PendingIntent
import android.content.Intent
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.preferences.StreakPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Foreground Media3 MediaSessionService for background music playback.
 * Registers an official MediaSession with USAGE_MEDIA + AUDIO_CONTENT_TYPE_MUSIC
 * so Android / Samsung One UI classifies Aura Pulse as a real music player and
 * renders the native system media banner on lock screen, quick settings, and notification shade.
 * Also drives equal-power audio Crossfade using a secondary non-focus-stealing player.
 */
@OptIn(UnstableApi::class)
class MusicPlaybackService : MediaSessionService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaSession: MediaSession? = null
    private var primaryPlayer: ExoPlayer? = null
    private var fadeOutPlayer: ExoPlayer? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    private var monitorJob: Job? = null
    private var crossfadeJob: Job? = null
    private var isCrossfading: Boolean = false
    private var isInternalCrossfadeSeek: Boolean = false
    private var preloadedFadeKey: String? = null

    private val mediaAudioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        val prefs = StreakPreferencesRepository.getInstance(applicationContext)
        pendingCrossfadeEnabled = prefs.isListenCrossfadeEnabled()
        pendingCrossfadeSeconds = prefs.getListenCrossfadeSeconds()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(mediaAudioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build().apply {
                repeatMode = Player.REPEAT_MODE_ALL
            }
        primaryPlayer = player

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                attachAudioEffects(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    startCrossfadeMonitor()
                } else {
                    stopCrossfadeMonitor()
                    if (isCrossfading) {
                        cancelActiveCrossfade(restorePrimaryVolume = true)
                    }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                preloadedFadeKey = null
                if (isInternalCrossfadeSeek) {
                    isInternalCrossfadeSeek = false
                } else if (isCrossfading) {
                    cancelActiveCrossfade(restorePrimaryVolume = true)
                }
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK && !isInternalCrossfadeSeek && isCrossfading) {
                    cancelActiveCrossfade(restorePrimaryVolume = true)
                }
            }
        })

        val openPlayerIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_LISTEN_PLAYER
            putExtra(EXTRA_OPEN_LISTEN_PLAYER, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            1001,
            openPlayerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.music_notification_channel_name)
            .build().apply {
                setSmallIcon(R.drawable.ic_stat_music_note)
            }
        setMediaNotificationProvider(notificationProvider)

        mediaSession = MediaSession.Builder(this, player)
            .setId("aura_music_session")
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    private fun ensureFadeOutPlayer(): ExoPlayer {
        fadeOutPlayer?.let { return it }
        return ExoPlayer.Builder(this)
            .setAudioAttributes(mediaAudioAttributes, /* handleAudioFocus = */ false)
            .setWakeMode(C.WAKE_MODE_NONE)
            .build().apply {
                volume = 0f
                playWhenReady = false
                repeatMode = Player.REPEAT_MODE_OFF
            }.also { created ->
                fadeOutPlayer = created
            }
    }

    private fun releaseFadeOutPlayer() {
        preloadedFadeKey = null
        fadeOutPlayer?.let { fp ->
            runCatching {
                fp.stop()
                fp.clearMediaItems()
                fp.release()
            }
        }
        fadeOutPlayer = null
    }

    private fun startCrossfadeMonitor() {
        if (!pendingCrossfadeEnabled || pendingCrossfadeSeconds <= 0) {
            preloadedFadeKey = null
            stopCrossfadeMonitor()
            return
        }
        if (monitorJob?.isActive == true) return
        monitorJob = serviceScope.launch {
            while (isActive) {
                val p = primaryPlayer ?: break
                if (!pendingCrossfadeEnabled || pendingCrossfadeSeconds <= 0) {
                    preloadedFadeKey = null
                    break
                }
                if (isCrossfading || !p.isPlaying || p.playbackState != Player.STATE_READY) {
                    delay(400L)
                    continue
                }

                val fadeMs = pendingCrossfadeSeconds.coerceIn(1, 12) * 1000L
                val duration = p.duration
                val repeatMode = p.repeatMode
                val nextIdx = p.nextMediaItemIndex

                if (duration <= fadeMs * 2L + 1500L ||
                    repeatMode == Player.REPEAT_MODE_ONE ||
                    nextIdx == C.INDEX_UNSET ||
                    p.mediaItemCount <= 1 ||
                    ListenPlaybackManager.isSleepTimerStoppingSoon()
                ) {
                    delay(750L)
                    continue
                }

                val currentItem = p.currentMediaItem
                if (currentItem == null) {
                    delay(500L)
                    continue
                }

                val pos = p.currentPosition.coerceAtLeast(0L)
                val remaining = duration - pos
                val itemKey = "${currentItem.mediaId}_${p.currentMediaItemIndex}"

                if (remaining in (fadeMs + 120L)..(fadeMs + 2800L) && preloadedFadeKey != itemKey) {
                    runCatching {
                        val outPlayer = ensureFadeOutPlayer()
                        outPlayer.stop()
                        outPlayer.setMediaItem(currentItem)
                        outPlayer.volume = 0f
                        outPlayer.playWhenReady = false
                        outPlayer.prepare()
                        preloadedFadeKey = itemKey
                    }
                } else if (remaining in 80L..fadeMs) {
                    triggerEqualPowerCrossfade(
                        primary = p,
                        outgoingItem = currentItem,
                        outgoingKey = itemKey,
                        outgoingPosMs = pos,
                        nextIndex = nextIdx,
                        fadeMs = fadeMs
                    )
                }

                val sleepMs = when {
                    remaining <= fadeMs + 3500L -> 100L
                    else -> (remaining - fadeMs - 3000L).coerceIn(250L, 1500L)
                }
                delay(sleepMs)
            }
        }
    }

    private fun stopCrossfadeMonitor() {
        monitorJob?.cancel()
        monitorJob = null
    }

    private fun triggerEqualPowerCrossfade(
        primary: ExoPlayer,
        outgoingItem: MediaItem,
        outgoingKey: String,
        outgoingPosMs: Long,
        nextIndex: Int,
        fadeMs: Long
    ) {
        if (isCrossfading) return
        val outPlayer = runCatching { ensureFadeOutPlayer() }.getOrNull() ?: return

        isCrossfading = true
        isInternalCrossfadeSeek = true

        val prepared = runCatching {
            if (preloadedFadeKey != outgoingKey) {
                outPlayer.stop()
                outPlayer.setMediaItem(outgoingItem)
                outPlayer.prepare()
            }
            outPlayer.playbackParameters = primary.playbackParameters
            outPlayer.volume = 1f
            outPlayer.seekTo(outgoingPosMs)
            outPlayer.playWhenReady = true
            outPlayer.play()
            true
        }.getOrDefault(false)

        if (!prepared) {
            isCrossfading = false
            isInternalCrossfadeSeek = false
            return
        }

        ListenPlaybackManager.markCrossfadeAutoTransitionIfInitialized()
        primary.volume = 0f
        primary.seekTo(nextIndex, 0L)
        primary.play()

        crossfadeJob?.cancel()
        crossfadeJob = serviceScope.launch {
            try {
                val startTimeMs = SystemClock.elapsedRealtime()
                while (isActive && isCrossfading) {
                    val elapsed = SystemClock.elapsedRealtime() - startTimeMs
                    val progress = (elapsed.toFloat() / fadeMs.toFloat()).coerceIn(0f, 1f)
                    val angle = progress * (PI / 2.0)
                    val inVol = sin(angle).toFloat().coerceIn(0f, 1f)
                    val outVol = cos(angle).toFloat().coerceIn(0f, 1f)
                    primary.volume = inVol
                    fadeOutPlayer?.volume = outVol
                    if (progress >= 1f) break
                    delay(30L)
                }
            } finally {
                isCrossfading = false
                isInternalCrossfadeSeek = false
                preloadedFadeKey = null
                primaryPlayer?.volume = 1f
                fadeOutPlayer?.let { fp ->
                    runCatching {
                        fp.pause()
                        fp.stop()
                        fp.clearMediaItems()
                        fp.volume = 0f
                    }
                }
            }
        }
    }

    private fun cancelActiveCrossfade(restorePrimaryVolume: Boolean) {
        isCrossfading = false
        isInternalCrossfadeSeek = false
        preloadedFadeKey = null
        crossfadeJob?.cancel()
        crossfadeJob = null
        if (restorePrimaryVolume && !ListenPlaybackManager.isSleepTimerStoppingSoon()) {
            primaryPlayer?.volume = 1f
        }
        fadeOutPlayer?.let { fp ->
            runCatching {
                fp.pause()
                fp.stop()
                fp.clearMediaItems()
                fp.volume = 0f
            }
        }
    }

    private fun onCrossfadeConfigChanged(enabled: Boolean) {
        if (!enabled) {
            stopCrossfadeMonitor()
            cancelActiveCrossfade(restorePrimaryVolume = true)
            releaseFadeOutPlayer()
        } else if (primaryPlayer?.isPlaying == true) {
            startCrossfadeMonitor()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player != null) {
            ListenPlaybackManager.getInstance(applicationContext).persistFromServicePlayer(
                mediaId = player.currentMediaItem?.mediaId,
                positionMs = player.currentPosition,
                durationMs = player.duration
            )
        }
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        stopCrossfadeMonitor()
        cancelActiveCrossfade(restorePrimaryVolume = false)
        releaseFadeOutPlayer()
        serviceScope.cancel()
        releaseAudioEffects()
        mediaSession?.run {
            ListenPlaybackManager.getInstance(applicationContext).persistFromServicePlayer(
                mediaId = player.currentMediaItem?.mediaId,
                positionMs = player.currentPosition,
                durationMs = player.duration
            )
            player.release()
            release()
            mediaSession = null
        }
        primaryPlayer = null
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    private fun attachAudioEffects(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        releaseAudioEffects()
        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = true }
        }
        runCatching {
            virtualizer = Virtualizer(0, audioSessionId).apply { enabled = pendingSpatialEnabled }
        }
        applyCurrentEffects()
    }

    fun applyCurrentEffects() {
        val eq = equalizer
        if (eq != null) {
            runCatching {
                val bandCount = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range[0].toFloat()
                val maxLevel = range[1].toFloat()
                val bands = pendingEqBands
                for (bandIdx in 0 until bandCount) {
                    val uiIdx = (bandIdx.toFloat() / bandCount.coerceAtLeast(1) * bands.size)
                        .toInt()
                        .coerceIn(0, bands.lastIndex)
                    val db = bands[uiIdx].coerceIn(-12f, 12f)
                    val mB = (db * 100f).coerceIn(minLevel, maxLevel).toInt().toShort()
                    eq.setBandLevel(bandIdx.toShort(), mB)
                }
            }
        }
        val bass = bassBoost
        if (bass != null) {
            runCatching {
                if (bass.strengthSupported) {
                    val targetStrength = (pendingBassBoostPercent.coerceIn(0, 100) * 10).toShort()
                    bass.setStrength(targetStrength)
                }
            }
        }
        val virt = virtualizer
        if (virt != null) {
            runCatching {
                virt.enabled = pendingSpatialEnabled
                if (virt.strengthSupported) {
                    val targetStrength = if (pendingSpatialEnabled) 750.toShort() else 0.toShort()
                    virt.setStrength(targetStrength)
                }
            }
        }
    }

    private fun releaseAudioEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
    }

    companion object {
        const val CHANNEL_ID = "aura_music_playback_channel"
        const val ACTION_OPEN_LISTEN_PLAYER = "com.example.action.OPEN_LISTEN_PLAYER"
        const val EXTRA_OPEN_LISTEN_PLAYER = "extra_open_listen_player"

        @Volatile
        private var instance: MusicPlaybackService? = null

        @Volatile
        private var pendingEqBands: List<Float> = listOf(6f, 3f, 0f, 2f, 5f)

        @Volatile
        private var pendingBassBoostPercent: Int = 75

        @Volatile
        private var pendingSpatialEnabled: Boolean = true

        @Volatile
        private var pendingCrossfadeEnabled: Boolean = false

        @Volatile
        private var pendingCrossfadeSeconds: Int = 5

        fun updateAudioEffects(
            eqBands: List<Float>,
            bassBoostPercent: Int,
            spatialEnabled: Boolean = pendingSpatialEnabled
        ) {
            pendingEqBands = eqBands.toList()
            pendingBassBoostPercent = bassBoostPercent
            pendingSpatialEnabled = spatialEnabled
            instance?.applyCurrentEffects()
        }

        fun updateCrossfadeConfig(enabled: Boolean, seconds: Int) {
            pendingCrossfadeEnabled = enabled
            pendingCrossfadeSeconds = seconds.coerceIn(1, 12)
            instance?.onCrossfadeConfigChanged(enabled)
        }

        fun cancelCrossfadeIfActive() {
            instance?.cancelActiveCrossfade(restorePrimaryVolume = true)
        }
    }
}
