package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.local.MediaPlaybackActivityBus
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MAX_SHORT_VIDEO_DURATION_MS

@OptIn(UnstableApi::class)
@Stable
internal class ShortPlayerSlot(
    val slotIndex: Int,
    val player: ExoPlayer
) {
    var boundUri by mutableStateOf<String?>(null)
    var hasRenderedFirstFrame by mutableStateOf(false)
    var isReady by mutableStateOf(false)
    var isPlaying by mutableStateOf(false)
    var durationMs by mutableLongStateOf(0L)
}

@OptIn(UnstableApi::class)
@Stable
internal class ShortFeedPlayerPool(
    context: Context,
    private val onInvalidateVideoUri: (String) -> Unit,
    private val onActiveVideoEnded: () -> Unit
) {
    companion object {
        private const val POOL_SIZE = 3
    }

    private val videoAudioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    val slots: List<ShortPlayerSlot>
    var activeUri by mutableStateOf<String?>(null)
        private set
    var maxPreparedSlots by mutableIntStateOf(POOL_SIZE)
        private set
    var prefetchSignal by mutableIntStateOf(0)
        private set

    private val listeners = ArrayList<Pair<ExoPlayer, Player.Listener>>(POOL_SIZE)

    init {
        slots = List(POOL_SIZE) { idx ->
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    /* minBufferMs = */ 1500,
                    /* maxBufferMs = */ 5000,
                    /* bufferForPlaybackMs = */ 250,
                    /* bufferForPlaybackAfterRebufferMs = */ 500
                )
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()

            val player = ExoPlayer.Builder(context)
                .setLoadControl(loadControl)
                .setAudioAttributes(videoAudioAttributes, /* handleAudioFocus = */ true)
                .build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = 0f
                    playWhenReady = false
                }

            val slot = ShortPlayerSlot(slotIndex = idx, player = player)
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    slot.isPlaying = isPlaying
                    syncAudioBus()
                }

                override fun onRenderedFirstFrame() {
                    if (slot.boundUri != null) {
                        slot.hasRenderedFirstFrame = true
                        if (slot.boundUri == activeUri) {
                            prefetchSignal++
                        }
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    val uri = slot.boundUri ?: return
                    if (playbackState == Player.STATE_READY) {
                        slot.isReady = true
                        val dur = player.duration
                        if (dur > MAX_SHORT_VIDEO_DURATION_MS) {
                            clearSlot(slot)
                            if (activeUri == uri) {
                                activeUri = null
                            }
                            onInvalidateVideoUri(uri)
                            return
                        }
                        if (dur > 0L) {
                            slot.durationMs = dur
                        }
                        if (uri == activeUri) {
                            prefetchSignal++
                        }
                    } else if (playbackState == Player.STATE_ENDED && uri == activeUri) {
                        onActiveVideoEnded()
                    }
                }

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    val uri = slot.boundUri ?: return
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        @Suppress("DEPRECATION")
                        val rot = ((videoSize.unappliedRotationDegrees % 360) + 360) % 360
                        val dispW = if (rot == 90 || rot == 270) videoSize.height else videoSize.width
                        val dispH = if (rot == 90 || rot == 270) videoSize.width else videoSize.height
                        if (dispH <= dispW) {
                            clearSlot(slot)
                            if (activeUri == uri) {
                                activeUri = null
                            }
                            onInvalidateVideoUri(uri)
                        }
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    val uri = slot.boundUri ?: return
                    val isCodecContention =
                        error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                            error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED

                    if (isCodecContention && maxPreparedSlots > 1) {
                        maxPreparedSlots = (maxPreparedSlots - 1).coerceAtLeast(1)
                        if (uri == activeUri) {
                            // Release background prefetch decoders and retry active video immediately
                            slots.forEach { other ->
                                if (other !== slot) {
                                    clearSlot(other)
                                }
                            }
                            slot.isReady = false
                            slot.hasRenderedFirstFrame = false
                            player.setMediaItem(ExoMediaItem.fromUri(Uri.parse(uri)))
                            player.prepare()
                            player.playWhenReady = true
                            player.play()
                        } else {
                            // Silently drop failing prefetch slot; active playback continues undisturbed
                            clearSlot(slot)
                        }
                    } else if (uri != activeUri) {
                        clearSlot(slot)
                    }
                }
            }
            player.addListener(listener)
            listeners.add(player to listener)
            slot
        }
    }

    fun slotForUri(uri: String?): ShortPlayerSlot? {
        if (uri.isNullOrBlank()) return null
        return slots.firstOrNull { it.boundUri == uri }
    }

    fun activeSlot(): ShortPlayerSlot? = slotForUri(activeUri)

    private fun syncAudioBus() {
        MediaPlaybackActivityBus.setVideoPlaying(slots.any { it.isPlaying })
    }

    private fun clearSlot(slot: ShortPlayerSlot) {
        slot.boundUri = null
        slot.hasRenderedFirstFrame = false
        slot.isReady = false
        slot.isPlaying = false
        slot.durationMs = 0L
        slot.player.playWhenReady = false
        slot.player.pause()
        slot.player.volume = 0f
        slot.player.stop()
        slot.player.clearMediaItems()
        syncAudioBus()
    }

    private fun prepareSlot(
        slot: ShortPlayerSlot,
        video: LocalDeviceVideo,
        playWhenReady: Boolean,
        volume: Float,
        speed: Float,
        repeatMode: Int
    ) {
        val uri = video.uriString ?: return
        // Ensure no other slot still claims this URI
        slots.forEach { other ->
            if (other !== slot && other.boundUri == uri) {
                clearSlot(other)
            }
        }
        slot.hasRenderedFirstFrame = false
        slot.isReady = false
        slot.isPlaying = false
        slot.durationMs = video.durationMs.coerceAtLeast(0L)
        slot.boundUri = uri

        slot.player.apply {
            this.volume = volume
            this.playbackParameters = PlaybackParameters(speed)
            this.repeatMode = repeatMode
            this.playWhenReady = playWhenReady
            setMediaItem(ExoMediaItem.fromUri(Uri.parse(uri)))
            prepare()
        }
    }

    private fun pauseOtherSlots(keepSlot: ShortPlayerSlot?) {
        slots.forEach { slot ->
            if (slot !== keepSlot && slot.boundUri != null) {
                slot.player.playWhenReady = false
                if (slot.player.isPlaying) {
                    slot.player.pause()
                }
                if (slot.player.volume != 0f) {
                    slot.player.volume = 0f
                }
                if (slot.player.playbackParameters.speed != 1.0f) {
                    slot.player.playbackParameters = PlaybackParameters(1.0f)
                }
            }
        }
        syncAudioBus()
    }

    fun pauseAll() {
        pauseOtherSlots(keepSlot = null)
    }

    /**
     * Synchronizes the active slot immediately (zero-stall handoff when pre-prepared, or deferred
     * cold load until the pager stops scrolling so rapid flings never stall the UI thread).
     */
    fun syncActivePage(
        isActiveTab: Boolean,
        isLifecycleResumed: Boolean,
        isScrollInProgress: Boolean,
        currentPage: Int,
        settledPage: Int,
        videos: List<LocalDeviceVideo>,
        shouldPlayActive: Boolean,
        isMuted: Boolean,
        speed2x: Boolean,
        autoScrollEnabled: Boolean
    ) {
        if (!isActiveTab || !isLifecycleResumed || videos.isEmpty()) {
            pauseAll()
            return
        }

        val targetIndex = if (isScrollInProgress) currentPage else settledPage
        val targetVideo = videos.getOrNull(targetIndex)
        val targetUri = targetVideo?.uriString
        if (targetVideo == null || targetUri.isNullOrBlank()) {
            activeUri = null
            pauseAll()
            return
        }

        val targetVolume = if (isMuted) 0f else 1f
        val targetSpeed = if (speed2x) 2.0f else 1.0f
        val activeRepeatMode = if (autoScrollEnabled && videos.size > 1) {
            Player.REPEAT_MODE_OFF
        } else {
            Player.REPEAT_MODE_ONE
        }

        val existing = slotForUri(targetUri)
        if (isScrollInProgress) {
            if (existing != null) {
                activeUri = targetUri
                pauseOtherSlots(keepSlot = existing)
                applyActivePlaybackState(
                    slot = existing,
                    shouldPlay = shouldPlayActive,
                    volume = targetVolume,
                    speed = targetSpeed,
                    repeatMode = activeRepeatMode
                )
            } else {
                // Mid-fling over uncached pages: keep scrolling 100% free of codec/IO work
                activeUri = targetUri
                pauseAll()
            }
            return
        }

        // Settled on page
        activeUri = targetUri
        if (existing != null) {
            pauseOtherSlots(keepSlot = existing)
            applyActivePlaybackState(
                slot = existing,
                shouldPlay = shouldPlayActive,
                volume = targetVolume,
                speed = targetSpeed,
                repeatMode = activeRepeatMode
            )
        } else {
            pauseAll()
            val protectedUris = buildSet {
                add(targetUri)
                videos.getOrNull(settledPage + 1)?.uriString?.let { add(it) }
                videos.getOrNull(settledPage - 1)?.uriString?.let { add(it) }
            }
            val chosenSlot = pickSlotForAssignment(protectedUris)
            prepareSlot(
                slot = chosenSlot,
                video = targetVideo,
                playWhenReady = shouldPlayActive,
                volume = targetVolume,
                speed = targetSpeed,
                repeatMode = activeRepeatMode
            )
        }
    }

    /**
     * Pre-buffers adjacent videos (next first, then previous) when idle so the next vertical
     * swipe already has a decoded first frame and starts playing in 0ms.
     */
    fun prefetchNeighbors(
        settledPage: Int,
        videos: List<LocalDeviceVideo>
    ) {
        if (videos.size <= 1 || maxPreparedSlots <= 1) return
        val active = videos.getOrNull(settledPage) ?: return
        val activeUriStr = active.uriString ?: return

        val desiredNeighbors = ArrayList<LocalDeviceVideo>(2)
        val nextIndex = if (settledPage < videos.lastIndex) settledPage + 1 else 0
        videos.getOrNull(nextIndex)?.takeIf { !it.uriString.isNullOrBlank() && it.uriString != activeUriStr }
            ?.let { desiredNeighbors.add(it) }

        if (maxPreparedSlots >= 3 && settledPage > 0) {
            videos.getOrNull(settledPage - 1)
                ?.takeIf { !it.uriString.isNullOrBlank() && it.uriString != activeUriStr && desiredNeighbors.none { d -> d.uriString == it.uriString } }
                ?.let { desiredNeighbors.add(it) }
        }

        val maxNeighborsToKeep = (maxPreparedSlots - 1).coerceAtLeast(0)
        val targets = desiredNeighbors.take(maxNeighborsToKeep)
        if (targets.isEmpty()) return

        val protectedUris = buildSet {
            add(activeUriStr)
            targets.forEach { it.uriString?.let { uri -> add(uri) } }
        }

        for (neighbor in targets) {
            val neighborUri = neighbor.uriString ?: continue
            if (slotForUri(neighborUri) == null) {
                val chosenSlot = pickSlotForAssignment(protectedUris)
                prepareSlot(
                    slot = chosenSlot,
                    video = neighbor,
                    playWhenReady = false,
                    volume = 0f,
                    speed = 1.0f,
                    repeatMode = Player.REPEAT_MODE_ONE
                )
            }
        }
    }

    private fun pickSlotForAssignment(protectedUris: Set<String>): ShortPlayerSlot {
        return slots.firstOrNull { it.boundUri == null }
            ?: slots.firstOrNull { it.boundUri !in protectedUris }
            ?: slots.firstOrNull { it.boundUri != activeUri }
            ?: slots.first()
    }

    private fun applyActivePlaybackState(
        slot: ShortPlayerSlot,
        shouldPlay: Boolean,
        volume: Float,
        speed: Float,
        repeatMode: Int
    ) {
        val player = slot.player
        if (player.volume != volume) {
            player.volume = volume
        }
        if (player.playbackParameters.speed != speed) {
            player.playbackParameters = PlaybackParameters(speed)
        }
        if (player.repeatMode != repeatMode) {
            player.repeatMode = repeatMode
        }
        if (shouldPlay) {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            if (!player.playWhenReady) {
                player.playWhenReady = true
            }
            if (!player.isPlaying && player.playbackState != Player.STATE_IDLE) {
                player.play()
            }
        } else {
            if (player.playWhenReady) {
                player.playWhenReady = false
            }
            if (player.isPlaying) {
                player.pause()
            }
        }
    }

    fun releaseAll() {
        MediaPlaybackActivityBus.setVideoPlaying(false)
        listeners.forEach { (player, listener) ->
            runCatching { player.removeListener(listener) }
        }
        listeners.clear()
        slots.forEach { slot ->
            slot.boundUri = null
            slot.isPlaying = false
            runCatching { slot.player.release() }
        }
    }
}
