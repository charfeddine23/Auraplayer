package com.example.media

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.local.MediaPlaybackActivityBus
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Foreground Media3 MediaSessionService for background music playback.
 * Registers an official MediaSession with USAGE_MEDIA + AUDIO_CONTENT_TYPE_MUSIC
 * so Android / Samsung One UI classifies Aura Pulse as a real music player and
 * renders the native system media banner on lock screen, quick settings, and notification shade.
 */
@OptIn(UnstableApi::class)
class MusicPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    @Volatile
    private var cachedIsPlaying: Boolean = false

    @Volatile
    private var cachedPlayerVolume: Float = 1f

    override fun onCreate() {
        super.onCreate()
        instance = this

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val pcmLevelSink = LivePcmAudioLevelSink(
            volumeProvider = { cachedPlayerVolume },
            isPlayingProvider = { cachedIsPlaying },
            onLevelChanged = { level ->
                MediaPlaybackActivityBus.setAudioTrackLevel(level)
            }
        )
        val audioLevelTeeProcessor = TeeAudioProcessor(pcmLevelSink)
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessors(arrayOf(audioLevelTeeProcessor))
                    .build()
            }
        }

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build().apply {
                repeatMode = Player.REPEAT_MODE_ALL
            }

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                attachAudioEffects(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                cachedIsPlaying = isPlaying
                if (!isPlaying) {
                    pcmLevelSink.reset()
                    MediaPlaybackActivityBus.setAudioTrackLevel(0f)
                }
            }

            override fun onVolumeChanged(volume: Float) {
                cachedPlayerVolume = volume.coerceIn(0f, 1f)
                if (cachedPlayerVolume <= 0.001f) {
                    pcmLevelSink.reset()
                    MediaPlaybackActivityBus.setAudioTrackLevel(0f)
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
        cachedIsPlaying = false
        MediaPlaybackActivityBus.setAudioTrackLevel(0f)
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
    }
}

@OptIn(UnstableApi::class)
private class LivePcmAudioLevelSink(
    private val volumeProvider: () -> Float,
    private val isPlayingProvider: () -> Boolean,
    private val onLevelChanged: (Float) -> Unit
) : TeeAudioProcessor.AudioBufferSink {

    @Volatile
    private var currentEncoding: Int = C.ENCODING_PCM_16BIT

    @Volatile
    private var smoothedLevel: Float = 0f

    @Volatile
    private var lastEmitTimeMs: Long = 0L

    fun reset() {
        smoothedLevel = 0f
    }

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        currentEncoding = encoding
        if (!isPlayingProvider()) {
            smoothedLevel = 0f
            onLevelChanged(0f)
        }
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        val remaining = buffer.remaining()
        if (remaining <= 0) return

        val ro = buffer.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN)
        val pos = ro.position()
        val limit = ro.limit()

        var sumSq = 0.0
        var peak = 0f
        var sampleCount = 0

        when (currentEncoding) {
            C.ENCODING_PCM_16BIT -> {
                val totalSamples = remaining / 2
                val stride = if (totalSamples > 256) totalSamples / 128 else 1
                var i = pos
                val stepBytes = stride * 2
                while (i + 1 < limit) {
                    val sample = ro.getShort(i).toFloat() / 32768f
                    val absVal = abs(sample)
                    if (absVal > peak) peak = absVal
                    sumSq += (sample * sample).toDouble()
                    sampleCount++
                    i += stepBytes
                }
            }
            C.ENCODING_PCM_FLOAT -> {
                val totalSamples = remaining / 4
                val stride = if (totalSamples > 256) totalSamples / 128 else 1
                var i = pos
                val stepBytes = stride * 4
                while (i + 3 < limit) {
                    val sample = ro.getFloat(i).coerceIn(-1f, 1f)
                    val absVal = abs(sample)
                    if (absVal > peak) peak = absVal
                    sumSq += (sample * sample).toDouble()
                    sampleCount++
                    i += stepBytes
                }
            }
            C.ENCODING_PCM_8BIT -> {
                val stride = if (remaining > 256) remaining / 128 else 1
                var i = pos
                while (i < limit) {
                    val unsigned = ro.get(i).toInt() and 0xFF
                    val sample = (unsigned - 128) / 128f
                    val absVal = abs(sample)
                    if (absVal > peak) peak = absVal
                    sumSq += (sample * sample).toDouble()
                    sampleCount++
                    i += stride
                }
            }
            C.ENCODING_PCM_24BIT -> {
                val totalSamples = remaining / 3
                val stride = if (totalSamples > 256) totalSamples / 128 else 1
                var i = pos
                val stepBytes = stride * 3
                while (i + 2 < limit) {
                    val b0 = ro.get(i).toInt() and 0xFF
                    val b1 = ro.get(i + 1).toInt() and 0xFF
                    val b2 = ro.get(i + 2).toInt()
                    val raw = (b2 shl 16) or (b1 shl 8) or b0
                    val sample = raw.toFloat() / 8388608f
                    val absVal = abs(sample)
                    if (absVal > peak) peak = absVal
                    sumSq += (sample * sample).toDouble()
                    sampleCount++
                    i += stepBytes
                }
            }
            C.ENCODING_PCM_32BIT -> {
                val totalSamples = remaining / 4
                val stride = if (totalSamples > 256) totalSamples / 128 else 1
                var i = pos
                val stepBytes = stride * 4
                while (i + 3 < limit) {
                    val sample = ro.getInt(i).toFloat() / 2147483648f
                    val absVal = abs(sample)
                    if (absVal > peak) peak = absVal
                    sumSq += (sample * sample).toDouble()
                    sampleCount++
                    i += stepBytes
                }
            }
            else -> return
        }

        if (sampleCount == 0) return
        val rms = sqrt(sumSq / sampleCount).toFloat().coerceIn(0f, 1f)
        val playerVolume = volumeProvider().coerceIn(0f, 1f)
        val scaledRms = rms * playerVolume
        val scaledPeak = peak * playerVolume

        val rmsDb = 20f * log10(scaledRms.coerceAtLeast(1e-5f))
        val peakDb = 20f * log10(scaledPeak.coerceAtLeast(1e-5f))
        val normRms = ((rmsDb + 44f) / 37f).coerceIn(0f, 1f)
        val normPeak = ((peakDb + 38f) / 34f).coerceIn(0f, 1f)
        val instantLevel = (normRms * 0.68f + normPeak * 0.32f).coerceIn(0f, 1f)

        val alpha = if (instantLevel > smoothedLevel) 0.44f else 0.18f
        smoothedLevel += (instantLevel - smoothedLevel) * alpha

        val now = SystemClock.elapsedRealtime()
        if (now - lastEmitTimeMs >= 28L) {
            lastEmitTimeMs = now
            onLevelChanged(smoothedLevel.coerceIn(0f, 1f))
        }
    }
}
