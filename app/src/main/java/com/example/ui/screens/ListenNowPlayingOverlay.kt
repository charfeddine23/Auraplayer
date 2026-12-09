package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.model.LocalAudioTrack
import com.example.data.util.LocalMediaScanner
import com.example.media.SyncedLyricLine
import com.example.media.TrackLyricsResult
import com.example.media.TrackLyricsUiState
import com.example.ui.theme.aura
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class NowPlayingSurfaceMode {
    ARTWORK,
    QUEUE,
    LYRICS
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun computeVortexArcPoint(
    start: Offset,
    end: Offset,
    t: Float
): Offset {
    val clamped = t.coerceIn(0f, 1f)
    val control = Offset(
        x = lerpFloat(start.x, end.x, 0.84f),
        y = lerpFloat(start.y, end.y, 0.24f)
    )
    val inv = 1f - clamped
    val bx = inv * inv * start.x + 2f * inv * clamped * control.x + clamped * clamped * end.x
    val by = inv * inv * start.y + 2f * inv * clamped * control.y + clamped * clamped * end.y
    return Offset(bx, by)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListenNowPlayingOverlay(
    isArabic: Boolean,
    currentTrack: LocalAudioTrack,
    playlist: List<LocalAudioTrack>,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    currentPositionMs: Float,
    currentDurationMs: Float,
    lyricsState: TrackLyricsUiState,
    castDeviceName: String,
    miniPlayerTargetCenterInRoot: Offset? = null,
    entryFromMiniDisc: Boolean = false,
    openSessionId: Int = 0,
    onEntryMorphReady: () -> Unit = {},
    onCollapse: () -> Unit,
    onCollapseByMorph: () -> Unit = onCollapse,
    onSeekDrag: (Float) -> Unit,
    onSeekFinish: () -> Unit,
    onSeekDirectMs: (Long) -> Unit,
    onPlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onRemoveQueueIndex: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOptions: () -> Unit = {},
    onOpenLyricsSearch: () -> Unit,
    onEditMetadata: () -> Unit = {},
    isDownloaded: Boolean = false,
    sleepTimerRemainingSeconds: Int = 0,
    onAddToPlaylistClick: () -> Unit = {},
    onStartSmartMix: () -> Unit = {},
    onPlayNext: () -> Unit = {},
    onAddToQueue: () -> Unit = {},
    onToggleDownload: () -> Unit = {},
    onOpenAlbumTracks: () -> Unit = {},
    onOpenArtistTracks: () -> Unit = {},
    onOpenSongInfo: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onDownloadHdCover: () -> Unit = {},
    isShuffleEnabled: Boolean = false,
    repeatMode: Int = Player.REPEAT_MODE_ALL,
    isAutoplayInfinite: Boolean = true,
    onToggleShuffle: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onToggleAutoplayInfinite: () -> Unit = {},
    onMoveQueueItem: (Int, Int) -> Unit = { _, _ -> },
    onRemoveQueueIndices: (Set<Int>) -> Unit = {},
    onSaveQueueAsPlaylist: () -> Unit = {},
    onCastClick: () -> Unit
) {
    var surfaceMode by remember { mutableStateOf(NowPlayingSurfaceMode.ARTWORK) }
    var isKaraokeSweepEnabled by remember { mutableStateOf(true) }
    var showFloatingOptionsMenu by remember(openSessionId) { mutableStateOf(false) }
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()

    // Ensure crisp white status bar icons while this dark luxury atmospheric player is visible
    DisposableEffect(view) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (prevLightStatus != null) {
                controller.isAppearanceLightStatusBars = prevLightStatus
            }
        }
    }

    var containerHeightPx by remember { mutableFloatStateOf(2000f) }
    var rootBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var restCoverBounds by remember { mutableStateOf<Rect?>(null) }
    val latestRestBounds by rememberUpdatedState(restCoverBounds)
    val latestOnEntryMorphReady by rememberUpdatedState(onEntryMorphReady)
    val latestOnSkipNext by rememberUpdatedState(onSkipNext)
    val latestOnSkipPrevious by rememberUpdatedState(onSkipPrevious)
    val latestOnEditMetadata by rememberUpdatedState(onEditMetadata)
    val latestHasMultipleTracks by rememberUpdatedState(playlist.size > 1)
    val latestCurrentTrackId by rememberUpdatedState(currentTrack.id)
    val dragOffsetY = remember(openSessionId) { Animatable(0f) }
    val trackSwipeOffsetX = remember(openSessionId) { Animatable(0f) }
    val coverMorphProgress = remember(openSessionId) { Animatable(if (entryFromMiniDisc) 1f else 0f) }
    var hasFinishedEntryUnfurl by remember(openSessionId) { mutableStateOf(!entryFromMiniDisc) }
    var isExpandingFromDisc by remember(openSessionId) { mutableStateOf(entryFromMiniDisc) }
    var isMorphCollapsing by remember(openSessionId) { mutableStateOf(false) }
    var isSwipeCommitAnimating by remember(openSessionId) { mutableStateOf(false) }
    var awaitingTrackChangeFromId by remember(openSessionId) { mutableStateOf<String?>(null) }
    var activeSwipeJob by remember(openSessionId) { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val trackDidSwitchAfterSwipe = awaitingTrackChangeFromId != null && currentTrack.id != awaitingTrackChangeFromId
    val displayedSwipeOffsetX = if (trackDidSwitchAfterSwipe) 0f else trackSwipeOffsetX.value

    LaunchedEffect(currentTrack.id, awaitingTrackChangeFromId) {
        if (awaitingTrackChangeFromId != null && currentTrack.id != awaitingTrackChangeFromId) {
            trackSwipeOffsetX.snapTo(0f)
            awaitingTrackChangeFromId = null
            isSwipeCommitAnimating = false
        }
    }

    LaunchedEffect(awaitingTrackChangeFromId) {
        if (awaitingTrackChangeFromId != null) {
            kotlinx.coroutines.delay(450L)
            if (awaitingTrackChangeFromId != null) {
                trackSwipeOffsetX.snapTo(0f)
                awaitingTrackChangeFromId = null
                isSwipeCommitAnimating = false
            }
        }
    }

    LaunchedEffect(openSessionId, entryFromMiniDisc) {
        activeSwipeJob?.cancel()
        activeSwipeJob = null
        dragOffsetY.snapTo(0f)
        trackSwipeOffsetX.snapTo(0f)
        awaitingTrackChangeFromId = null
        isSwipeCommitAnimating = false
        isMorphCollapsing = false
        if (entryFromMiniDisc) {
            isExpandingFromDisc = true
            coverMorphProgress.snapTo(1f)
            var waitedFrames = 0
            while (latestRestBounds == null && waitedFrames < 10) {
                withFrameMillis { }
                waitedFrames++
            }
            hasFinishedEntryUnfurl = true
            withFrameMillis { }
            latestOnEntryMorphReady()
            coverMorphProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 480,
                    easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                )
            )
            isExpandingFromDisc = false
        } else {
            isExpandingFromDisc = false
            hasFinishedEntryUnfurl = true
            coverMorphProgress.snapTo(0f)
            latestOnEntryMorphReady()
        }
    }

    val dragProgress = (dragOffsetY.value / (containerHeightPx * 0.45f).coerceAtLeast(320f)).coerceIn(0f, 1f)
    val morphT = coverMorphProgress.value.coerceIn(0f, 1f)
    val backdropAlpha = if (isMorphCollapsing) (1f - morphT * 1.15f).coerceIn(0f, 1f) else 1f
    val chromeAlpha = (1f - morphT * 3.4f).coerceIn(0f, 1f)

    BackHandler {
        if (surfaceMode != NowPlayingSurfaceMode.ARTWORK) {
            surfaceMode = NowPlayingSurfaceMode.ARTWORK
        } else if (!isMorphCollapsing) {
            isMorphCollapsing = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scope.launch {
                coverMorphProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 440,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    )
                )
                onCollapseByMorph()
            }
        }
    }

    var coverBitmap by remember(currentTrack.id, currentTrack.audioUri, currentTrack.albumArtUri) {
        mutableStateOf(
            LocalMediaScanner.getCachedAudioCoverArt(currentTrack.audioUri, currentTrack.albumArtUri)
        )
    }
    LaunchedEffect(currentTrack.id, currentTrack.audioUri, currentTrack.albumArtUri) {
        coverBitmap = if (currentTrack.isFromDevice && (currentTrack.audioUri != null || currentTrack.albumArtUri != null)) {
            withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(
                    context = context,
                    audioUriStr = currentTrack.audioUri,
                    albumArtUriStr = currentTrack.albumArtUri
                )
            }
        } else {
            null
        }
    }

    val previousTrack = remember(playlist, currentTrackIndex) {
        if (playlist.size > 1) {
            val prevIdx = if (currentTrackIndex > 0) currentTrackIndex - 1 else playlist.lastIndex
            playlist.getOrNull(prevIdx)
        } else null
    }
    val nextTrack = remember(playlist, currentTrackIndex) {
        if (playlist.size > 1) {
            val nextIdx = (currentTrackIndex + 1) % playlist.size
            playlist.getOrNull(nextIdx)
        } else null
    }

    var prevCoverBitmap by remember(previousTrack?.id, previousTrack?.audioUri, previousTrack?.albumArtUri) {
        mutableStateOf(
            previousTrack?.let { LocalMediaScanner.getCachedAudioCoverArt(it.audioUri, it.albumArtUri) }
        )
    }
    LaunchedEffect(previousTrack?.id, previousTrack?.audioUri, previousTrack?.albumArtUri) {
        val t = previousTrack
        prevCoverBitmap = if (t != null && t.isFromDevice && (t.audioUri != null || t.albumArtUri != null)) {
            withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(context, t.audioUri, t.albumArtUri)
            }
        } else null
    }

    var nextCoverBitmap by remember(nextTrack?.id, nextTrack?.audioUri, nextTrack?.albumArtUri) {
        mutableStateOf(
            nextTrack?.let { LocalMediaScanner.getCachedAudioCoverArt(it.audioUri, it.albumArtUri) }
        )
    }
    LaunchedEffect(nextTrack?.id, nextTrack?.audioUri, nextTrack?.albumArtUri) {
        val t = nextTrack
        nextCoverBitmap = if (t != null && t.isFromDevice && (t.audioUri != null || t.albumArtUri != null)) {
            withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(context, t.audioUri, t.albumArtUri)
            }
        } else null
    }

    val dynamicPalette = rememberAnimatedAlbumPalette(
        context = context,
        track = currentTrack,
        coverBitmap = coverBitmap,
        aura = aura
    )

    // 60fps interpolated position for ultra-smooth karaoke highlight & seekbar progress
    val powerSave = LocalAuraPowerSave.current
    val shouldInterpolate60Fps = powerSave.isAppInForeground && !powerSave.isUltraBatterySaverActive
    var isScrubbing by remember { mutableStateOf(false) }
    var smoothPositionMs by remember(currentTrack.id) { mutableFloatStateOf(currentPositionMs) }

    LaunchedEffect(currentPositionMs, isScrubbing, isPlaying, shouldInterpolate60Fps) {
        if (!isScrubbing && (!shouldInterpolate60Fps || kotlin.math.abs(smoothPositionMs - currentPositionMs) > 260f || !isPlaying)) {
            smoothPositionMs = currentPositionMs
        }
    }

    LaunchedEffect(isPlaying, currentTrack.id, isScrubbing, currentDurationMs, shouldInterpolate60Fps) {
        if (isPlaying && !isScrubbing && shouldInterpolate60Fps) {
            var lastFrame = withFrameMillis { it }
            while (isActive) {
                val now = withFrameMillis { it }
                val dt = (now - lastFrame).coerceIn(0L, 64L)
                lastFrame = now
                smoothPositionMs = (smoothPositionMs + dt).coerceIn(0f, currentDurationMs.coerceAtLeast(1000f))
            }
        }
    }

    val effectivePosMs = smoothPositionMs

    // Top handle downward drag gesture -> morphs cover to circular side disc
    val coverMorphGestureModifier = Modifier.pointerInput(surfaceMode, onCollapseByMorph) {
        val velocityTracker = VelocityTracker()
        val morphSpanPx = (containerHeightPx * 0.44f).coerceAtLeast(320f)
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            velocityTracker.resetTracking()
            var prevY = down.position.y
            var prevX = down.position.x
            velocityTracker.addPosition(down.uptimeMillis, down.position)
            var isDraggingMorph = false
            val touchSlop = viewConfiguration.touchSlop
            val pointerId = down.id
            var totalDy = 0f
            var totalDx = 0f
            var accumulatedDragY = coverMorphProgress.value * morphSpanPx

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (change.changedToUpIgnoreConsumed()) break

                val dy = change.position.y - prevY
                val dx = change.position.x - prevX
                prevY = change.position.y
                prevX = change.position.x
                velocityTracker.addPosition(change.uptimeMillis, change.position)

                if (!isDraggingMorph) {
                    totalDy += dy
                    totalDx += dx
                    if (totalDy > touchSlop && totalDy > abs(totalDx)) {
                        isDraggingMorph = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } else if (totalDy < -touchSlop || abs(totalDx) > touchSlop * 1.4f) {
                        break
                    }
                }

                if (isDraggingMorph) {
                    change.consume()
                    accumulatedDragY = (accumulatedDragY + dy).coerceAtLeast(0f)
                    val targetFraction = (accumulatedDragY / morphSpanPx).coerceIn(0f, 1f)
                    scope.launch { coverMorphProgress.snapTo(targetFraction) }
                }
            }

            if (isDraggingMorph && !isMorphCollapsing) {
                val vy = velocityTracker.calculateVelocity().y
                val currentMorph = coverMorphProgress.value
                if (currentMorph > 0.18f || (vy > 520f && currentMorph > 0.04f)) {
                    isMorphCollapsing = true
                    scope.launch {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        coverMorphProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = 420,
                                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                            )
                        )
                        onCollapseByMorph()
                    }
                } else {
                    scope.launch {
                        coverMorphProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.68f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
        }
    }

    // Unified Album Cover Gesture: Long-press -> Edit Song Info, Swipe Down -> Mini Disc Morph, Swipe Left/Right -> Next / Previous Song
    val albumCoverInteractiveGestureModifier = Modifier.pointerInput(surfaceMode, onCollapseByMorph) {
        val velocityTracker = VelocityTracker()
        val morphSpanPx = (containerHeightPx * 0.44f).coerceAtLeast(320f)
        val swipeGapPx = 28.dp.toPx()
        val fallbackSlotW = 300.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (isSwipeCommitAnimating || awaitingTrackChangeFromId != null || isMorphCollapsing) return@awaitEachGesture
            velocityTracker.resetTracking()
            var prevY = down.position.y
            var prevX = down.position.x
            velocityTracker.addPosition(down.uptimeMillis, down.position)

            var gestureAxis = 0 // 0 = undecided, 1 = vertical morph, 2 = horizontal track swipe
            var longPressTriggered = false
            val touchSlop = viewConfiguration.touchSlop
            val pointerId = down.id
            var totalDy = 0f
            var totalDx = 0f
            var accumulatedDragY = coverMorphProgress.value * morphSpanPx
            var crossedSwipeThreshold = false

            val slotW = (latestRestBounds?.width?.takeIf { it > 40f } ?: fallbackSlotW)
            val swipeStridePx = slotW + swipeGapPx
            val commitThresholdPx = slotW * 0.24f

            val longPressJob = scope.launch {
                kotlinx.coroutines.delay(viewConfiguration.longPressTimeoutMillis)
                if (gestureAxis == 0 && !isMorphCollapsing && !isSwipeCommitAnimating && awaitingTrackChangeFromId == null) {
                    longPressTriggered = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestOnEditMetadata()
                }
            }

            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (change.changedToUpIgnoreConsumed()) break
                    if (longPressTriggered) {
                        change.consume()
                        continue
                    }

                    val dy = change.position.y - prevY
                    val dx = change.position.x - prevX
                    prevY = change.position.y
                    prevX = change.position.x
                    velocityTracker.addPosition(change.uptimeMillis, change.position)

                    if (gestureAxis == 0) {
                        totalDy += dy
                        totalDx += dx
                        if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                            longPressJob.cancel()
                            activeSwipeJob?.cancel()
                            gestureAxis = 2
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (totalDy > touchSlop && totalDy > abs(totalDx)) {
                            longPressJob.cancel()
                            gestureAxis = 1
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (totalDy < -touchSlop && abs(totalDy) > abs(totalDx)) {
                            longPressJob.cancel()
                            break
                        }
                    }

                    if (gestureAxis == 1) {
                        change.consume()
                        accumulatedDragY = (accumulatedDragY + dy).coerceAtLeast(0f)
                        val targetFraction = (accumulatedDragY / morphSpanPx).coerceIn(0f, 1f)
                        scope.launch { coverMorphProgress.snapTo(targetFraction) }
                    } else if (gestureAxis == 2) {
                        change.consume()
                        val damping = if (latestHasMultipleTracks) 1f else 0.25f
                        val nextX = (trackSwipeOffsetX.value + dx * damping)
                            .coerceIn(-swipeStridePx, swipeStridePx)
                        if (latestHasMultipleTracks && abs(nextX) >= commitThresholdPx && !crossedSwipeThreshold) {
                            crossedSwipeThreshold = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (abs(nextX) < commitThresholdPx) {
                            crossedSwipeThreshold = false
                        }
                        scope.launch { trackSwipeOffsetX.snapTo(nextX) }
                    }
                }
            } finally {
                longPressJob.cancel()
            }

            if (longPressTriggered) return@awaitEachGesture

            if (gestureAxis == 1 && !isMorphCollapsing) {
                val vy = velocityTracker.calculateVelocity().y
                val currentMorph = coverMorphProgress.value
                if (currentMorph > 0.18f || (vy > 520f && currentMorph > 0.04f)) {
                    isMorphCollapsing = true
                    scope.launch {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        coverMorphProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = 420,
                                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                            )
                        )
                        onCollapseByMorph()
                    }
                } else {
                    scope.launch {
                        coverMorphProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.68f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            } else if (gestureAxis == 2) {
                val vx = velocityTracker.calculateVelocity().x
                val offsetX = trackSwipeOffsetX.value
                val minFlingDrag = 24.dp.toPx()
                val commitNext = latestHasMultipleTracks &&
                    (offsetX < -commitThresholdPx || (vx < -560f && offsetX < -minFlingDrag))
                val commitPrev = latestHasMultipleTracks &&
                    (offsetX > commitThresholdPx || (vx > 560f && offsetX > minFlingDrag))

                if (commitNext || commitPrev) {
                    isSwipeCommitAnimating = true
                    val committedFromId = latestCurrentTrackId
                    val targetX = if (commitNext) -swipeStridePx else swipeStridePx
                    activeSwipeJob?.cancel()
                    activeSwipeJob = scope.launch {
                        try {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            trackSwipeOffsetX.animateTo(
                                targetValue = targetX,
                                animationSpec = tween(
                                    durationMillis = 190,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                )
                            )
                            if (latestCurrentTrackId == committedFromId) {
                                awaitingTrackChangeFromId = committedFromId
                                if (commitNext) {
                                    latestOnSkipNext()
                                } else {
                                    latestOnSkipPrevious()
                                }
                            } else {
                                trackSwipeOffsetX.snapTo(0f)
                                isSwipeCommitAnimating = false
                            }
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            isSwipeCommitAnimating = false
                            throw ce
                        }
                    }
                } else {
                    activeSwipeJob?.cancel()
                    activeSwipeJob = scope.launch {
                        trackSwipeOffsetX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.74f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            }
        }
    }

    // Horizontal swipe gesture for the title/artist bar below the artwork
    val titleHorizontalSwipeModifier = Modifier.pointerInput(surfaceMode) {
        val velocityTracker = VelocityTracker()
        val swipeGapPx = 28.dp.toPx()
        val fallbackSlotW = 300.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (isSwipeCommitAnimating || awaitingTrackChangeFromId != null || isMorphCollapsing || coverMorphProgress.value > 0.02f) {
                return@awaitEachGesture
            }
            velocityTracker.resetTracking()
            var prevX = down.position.x
            var prevY = down.position.y
            velocityTracker.addPosition(down.uptimeMillis, down.position)
            var isSwiping = false
            val touchSlop = viewConfiguration.touchSlop
            val pointerId = down.id
            var totalDx = 0f
            var totalDy = 0f
            val slotW = (latestRestBounds?.width?.takeIf { it > 40f } ?: fallbackSlotW)
            val swipeStridePx = slotW + swipeGapPx
            val commitThresholdPx = slotW * 0.24f

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (change.changedToUpIgnoreConsumed()) break
                val dx = change.position.x - prevX
                val dy = change.position.y - prevY
                prevX = change.position.x
                prevY = change.position.y
                velocityTracker.addPosition(change.uptimeMillis, change.position)

                if (!isSwiping) {
                    totalDx += dx
                    totalDy += dy
                    if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                        activeSwipeJob?.cancel()
                        isSwiping = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } else if (abs(totalDy) > touchSlop) {
                        break
                    }
                }

                if (isSwiping) {
                    change.consume()
                    val damping = if (latestHasMultipleTracks) 1f else 0.25f
                    val nextX = (trackSwipeOffsetX.value + dx * damping).coerceIn(-swipeStridePx, swipeStridePx)
                    scope.launch { trackSwipeOffsetX.snapTo(nextX) }
                }
            }

            if (isSwiping) {
                val vx = velocityTracker.calculateVelocity().x
                val offsetX = trackSwipeOffsetX.value
                val minFlingDrag = 24.dp.toPx()
                val commitNext = latestHasMultipleTracks &&
                    (offsetX < -commitThresholdPx || (vx < -560f && offsetX < -minFlingDrag))
                val commitPrev = latestHasMultipleTracks &&
                    (offsetX > commitThresholdPx || (vx > 560f && offsetX > minFlingDrag))

                if (commitNext || commitPrev) {
                    isSwipeCommitAnimating = true
                    val committedFromId = latestCurrentTrackId
                    val targetX = if (commitNext) -swipeStridePx else swipeStridePx
                    activeSwipeJob?.cancel()
                    activeSwipeJob = scope.launch {
                        try {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            trackSwipeOffsetX.animateTo(
                                targetValue = targetX,
                                animationSpec = tween(durationMillis = 190, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                            )
                            if (latestCurrentTrackId == committedFromId) {
                                awaitingTrackChangeFromId = committedFromId
                                if (commitNext) latestOnSkipNext() else latestOnSkipPrevious()
                            } else {
                                trackSwipeOffsetX.snapTo(0f)
                                isSwipeCommitAnimating = false
                            }
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            isSwipeCommitAnimating = false
                            throw ce
                        }
                    }
                } else {
                    activeSwipeJob?.cancel()
                    activeSwipeJob = scope.launch {
                        trackSwipeOffsetX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                }
            }
        }
    }

    // Sheet-style slide dismiss when dragging top handle in Queue or Lyrics modes
    val dismissGestureModifier = Modifier.pointerInput(onCollapse) {
        val velocityTracker = VelocityTracker()
        val dismissThresholdPx = 128.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            velocityTracker.resetTracking()
            var prevVirtualY = down.position.y + dragOffsetY.value
            velocityTracker.addPosition(down.uptimeMillis, Offset(down.position.x, prevVirtualY))
            var isDraggingDown = false
            val touchSlop = viewConfiguration.touchSlop
            val pointerId = down.id
            var totalDy = 0f

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (change.changedToUpIgnoreConsumed()) break
                val currentVirtualY = change.position.y + dragOffsetY.value
                val dy = currentVirtualY - prevVirtualY
                prevVirtualY = currentVirtualY
                velocityTracker.addPosition(change.uptimeMillis, Offset(change.position.x, currentVirtualY))

                if (!isDraggingDown) {
                    totalDy += dy
                    if (totalDy > touchSlop) {
                        isDraggingDown = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } else if (totalDy < -touchSlop) {
                        break
                    }
                }

                if (isDraggingDown) {
                    change.consume()
                    val nextOffset = (dragOffsetY.value + dy).coerceAtLeast(0f)
                    scope.launch { dragOffsetY.snapTo(nextOffset) }
                }
            }

            if (isDraggingDown) {
                val vy = velocityTracker.calculateVelocity().y
                val currentOffset = dragOffsetY.value
                if (currentOffset > dismissThresholdPx || (vy > 620f && currentOffset > 32.dp.toPx())) {
                    scope.launch {
                        dragOffsetY.animateTo(
                            targetValue = containerHeightPx,
                            animationSpec = tween(
                                durationMillis = 230,
                                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                            )
                        )
                        onCollapse()
                    }
                } else {
                    scope.launch {
                        dragOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootBoundsInRoot = coords.boundsInRoot()
            }
            .onSizeChanged { size ->
                if (size.height > 0) containerHeightPx = size.height.toFloat()
            }
            .graphicsLayer {
                translationY = dragOffsetY.value
                val scale = 1f - dragProgress * 0.04f
                scaleX = scale
                scaleY = scale
                shape = RoundedCornerShape((dragProgress * 28f).dp)
                clip = dragOffsetY.value > 1f
            }
            .background(Color(0xFF10141A).copy(alpha = backdropAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("listen_now_playing_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = backdropAlpha }
        ) {
            LuxuryAmbientBackdrop(
                currentTrack = currentTrack,
                coverBitmap = coverBitmap,
                palette = dynamicPalette,
                isPlaying = isPlaying
            )
        }

        // Full-screen Vortex Energy Trail, Sonic Sparks & Dock Shockwave Canvas
        val fallbackTargetCenter = remember(rootBoundsInRoot, layoutDirection, density) {
            val root = rootBoundsInRoot
            if (root == null) {
                null
            } else {
                with(density) {
                    val endOffset = 51.dp.toPx()
                    val bottomOffset = 108.dp.toPx()
                    val isRtlLayout = layoutDirection == LayoutDirection.Rtl
                    val tx = if (isRtlLayout) root.left + endOffset else root.right - endOffset
                    val ty = root.bottom - bottomOffset
                    Offset(tx, ty)
                }
            }
        }
        val effectiveTargetCenter = miniPlayerTargetCenterInRoot ?: fallbackTargetCenter

        if (morphT > 0.005f && restCoverBounds != null && effectiveTargetCenter != null && surfaceMode == NowPlayingSurfaceMode.ARTWORK) {
            VortexMorphCanvasOverlay(
                morphProgress = morphT,
                startCenter = restCoverBounds!!.center,
                endCenter = effectiveTargetCenter,
                startWidthPx = restCoverBounds!!.width,
                rootOrigin = rootBoundsInRoot?.topLeft ?: Offset.Zero,
                palette = dynamicPalette,
                accentCyan = aura.accentCyan,
                isPlaying = isPlaying,
                isExpandingFromDisc = isExpandingFromDisc
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (morphT > 0.001f) 20f else 0f)
                .stableStatusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimalist top handle + "Playing from Local Music"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = chromeAlpha
                        translationY = -morphT * 20f
                    }
                    .then(
                        if (surfaceMode == NowPlayingSurfaceMode.ARTWORK) coverMorphGestureModifier
                        else dismissGestureModifier
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (surfaceMode == NowPlayingSurfaceMode.ARTWORK) {
                            if (!isMorphCollapsing) {
                                isMorphCollapsing = true
                                scope.launch {
                                    coverMorphProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(
                                            durationMillis = 440,
                                            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                        )
                                    )
                                    onCollapseByMorph()
                                }
                            }
                        } else {
                            onCollapse()
                        }
                    }
                    .padding(top = 8.dp, bottom = if (surfaceMode == NowPlayingSurfaceMode.ARTWORK) 10.dp else 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                )
                AnimatedContent(
                    targetState = surfaceMode == NowPlayingSurfaceMode.ARTWORK,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                    },
                    label = "top_source_subtitle"
                ) { showSubtitle ->
                    if (showSubtitle) {
                        val sourceFolder = currentTrack.folderName.ifBlank {
                            if (isArabic) "الموسيقى المحلية" else "Local Music"
                        }
                        Text(
                            text = if (isArabic) "التشغيل من $sourceFolder" else "Playing from $sourceFolder",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.72f),
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            // Middle morphing stage: Artwork <-> Queue <-> Lyrics
            AnimatedContent(
                targetState = surfaceMode,
                transitionSpec = {
                    (fadeIn(
                        animationSpec = tween(280, delayMillis = 50, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(300, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    )) togetherWith (fadeOut(
                        animationSpec = tween(160, easing = FastOutLinearInEasing)
                    ) + scaleOut(
                        targetScale = 0.97f,
                        animationSpec = tween(160, easing = FastOutLinearInEasing)
                    )) using SizeTransform(clip = false)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .zIndex(if (morphT > 0.001f) 20f else 0f),
                label = "player_surface_mode_morph"
            ) { mode ->
                when (mode) {
                    NowPlayingSurfaceMode.ARTWORK -> {
                        ArtworkCenterStage(
                            isArabic = isArabic,
                            currentTrack = currentTrack,
                            coverBitmap = coverBitmap,
                            previousTrack = previousTrack,
                            previousCoverBitmap = prevCoverBitmap,
                            nextTrack = nextTrack,
                            nextCoverBitmap = nextCoverBitmap,
                            swipeOffsetX = displayedSwipeOffsetX,
                            palette = dynamicPalette,
                            accentCyan = aura.accentCyan,
                            isPlaying = isPlaying,
                            isFavorite = isFavorite,
                            positionMs = effectivePosMs.toLong(),
                            lyricsState = lyricsState,
                            isKaraokeSweepEnabled = isKaraokeSweepEnabled,
                            morphProgress = morphT,
                            chromeAlpha = chromeAlpha,
                            effectiveTargetCenterInRoot = effectiveTargetCenter,
                            restCoverBounds = restCoverBounds,
                            onRestCoverBoundsChanged = { restCoverBounds = it },
                            hideUntilEntryGeometryReady = entryFromMiniDisc && !hasFinishedEntryUnfurl,
                            isRtl = layoutDirection == LayoutDirection.Rtl,
                            coverGestureModifier = if (isExpandingFromDisc || isMorphCollapsing) {
                                Modifier
                            } else {
                                albumCoverInteractiveGestureModifier
                            },
                            titleSwipeModifier = if (isExpandingFromDisc || isMorphCollapsing) {
                                Modifier
                            } else {
                                titleHorizontalSwipeModifier
                            },
                            onToggleFavorite = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleFavorite()
                            },
                            onOpenOptions = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showFloatingOptionsMenu = true
                            },
                            onOpenLyricsMode = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                surfaceMode = NowPlayingSurfaceMode.LYRICS
                            }
                        )
                    }

                    NowPlayingSurfaceMode.QUEUE -> {
                        InlineQueueStage(
                            isArabic = isArabic,
                            currentTrack = currentTrack,
                            coverBitmap = coverBitmap,
                            playlist = playlist,
                            currentTrackIndex = currentTrackIndex,
                            isFavorite = isFavorite,
                            positionMs = effectivePosMs.toLong(),
                            lyricsState = lyricsState,
                            isKaraokeSweepEnabled = isKaraokeSweepEnabled,
                            onReturnToArtwork = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                surfaceMode = NowPlayingSurfaceMode.ARTWORK
                            },
                            onToggleFavorite = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleFavorite()
                            },
                            onOpenOptions = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showFloatingOptionsMenu = true
                            },
                            onOpenLyricsMode = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                surfaceMode = NowPlayingSurfaceMode.LYRICS
                            },
                            onSelectQueueIndex = { idx ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectQueueIndex(idx)
                            },
                            onMoveQueueItem = onMoveQueueItem,
                            onRemoveQueueIndices = onRemoveQueueIndices,
                            onSaveQueueAsPlaylist = onSaveQueueAsPlaylist
                        )
                    }

                    NowPlayingSurfaceMode.LYRICS -> {
                        InlineSyncedLyricsStage(
                            isArabic = isArabic,
                            currentTrack = currentTrack,
                            coverBitmap = coverBitmap,
                            isPlaying = isPlaying,
                            isFavorite = isFavorite,
                            positionMs = effectivePosMs.toLong(),
                            lyricsState = lyricsState,
                            isKaraokeSweepEnabled = isKaraokeSweepEnabled,
                            onReturnToArtwork = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                surfaceMode = NowPlayingSurfaceMode.ARTWORK
                            },
                            onToggleFavorite = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleFavorite()
                            },
                            onOpenOptions = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showFloatingOptionsMenu = true
                            },
                            onSeekLineMs = { timeMs ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                smoothPositionMs = timeMs.toFloat()
                                onSeekDirectMs(timeMs)
                            },
                            onOpenLyricsSearch = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenLyricsSearch()
                            },
                            onToggleKaraokeStyle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isKaraokeSweepEnabled = !isKaraokeSweepEnabled
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sleek Apple-Style Seekbar + Timestamps (fades gently when morphing cover to mini disc)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = chromeAlpha
                        translationY = morphT * 28f
                    }
            ) {
                AppleLuxurySeekbarSection(
                    positionMs = effectivePosMs,
                    durationMs = currentDurationMs.coerceAtLeast(1000f),
                    isScrubbing = isScrubbing,
                    onSeekDrag = { pos ->
                        isScrubbing = true
                        smoothPositionMs = pos
                        onSeekDrag(pos)
                    },
                    onSeekCommit = { targetMs ->
                        isScrubbing = false
                        smoothPositionMs = targetMs.toFloat()
                        onSeekDirectMs(targetMs)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Large Clean Floating Transport Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = chromeAlpha
                        translationY = morphT * 32f
                    }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportIconButton(
                    icon = Icons.Rounded.FastRewind,
                    contentDescription = "Previous",
                    iconSize = 44.dp,
                    testTag = "listen_skip_previous_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipPrevious()
                    }
                )

                TransportIconButton(
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    iconSize = 54.dp,
                    testTag = "listen_play_pause_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPlayPause()
                    }
                )

                TransportIconButton(
                    icon = Icons.Rounded.FastForward,
                    contentDescription = "Next",
                    iconSize = 44.dp,
                    testTag = "listen_skip_next_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipNext()
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom 3-Action Bar: Lyrics | (Cast OR Shuffle/Repeat/Infinity Pill in Queue mode) | Queue
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = chromeAlpha
                        translationY = morphT * 38f
                    }
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                BottomDockModeButton(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = if (isArabic) "الكلمات" else "Lyrics",
                    isActive = surfaceMode == NowPlayingSurfaceMode.LYRICS,
                    testTag = "listen_bottom_lyrics_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        surfaceMode = if (surfaceMode == NowPlayingSurfaceMode.LYRICS) {
                            NowPlayingSurfaceMode.ARTWORK
                        } else {
                            NowPlayingSurfaceMode.LYRICS
                        }
                    }
                )

                AnimatedContent(
                    targetState = surfaceMode == NowPlayingSurfaceMode.QUEUE,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "bottom_center_dock_mode"
                ) { inQueueMode ->
                    if (inQueueMode) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // 3-Segment Frosted Glass Pill: Shuffle | Repeat | Infinite Autoplay
                            val pillShape = RoundedCornerShape(22.dp)
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .glassContainer(
                                        defaultRadiusDp = 24f,
                                        fallbackBg = Color(0xF2141B29),
                                        fallbackBorder = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.16f)),
                                        minOpacity = 0.95f
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. Shuffle
                                Box(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .fillMaxHeight()
                                        .background(
                                            if (isShuffleEnabled) Color.White.copy(alpha = 0.22f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleShuffle()
                                        }
                                        .testTag("queue_shuffle_pill_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = if (isArabic) "عشوائي" else "Shuffle",
                                        tint = if (isShuffleEnabled) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(0.8.dp)
                                        .fillMaxHeight()
                                        .background(Color.White.copy(alpha = 0.16f))
                                )

                                // 2. Repeat
                                val repeatActive = repeatMode != Player.REPEAT_MODE_OFF
                                Box(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .fillMaxHeight()
                                        .background(
                                            if (repeatActive) Color.White.copy(alpha = 0.22f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onCycleRepeat()
                                        }
                                        .testTag("queue_repeat_pill_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) {
                                            Icons.Rounded.RepeatOne
                                        } else {
                                            Icons.Rounded.Repeat
                                        },
                                        contentDescription = if (isArabic) "تكرار" else "Repeat",
                                        tint = if (repeatActive) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(0.8.dp)
                                        .fillMaxHeight()
                                        .background(Color.White.copy(alpha = 0.16f))
                                )

                                // 3. Endless Autoplay (Infinity)
                                Box(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .fillMaxHeight()
                                        .background(
                                            if (isAutoplayInfinite) Color.White.copy(alpha = 0.22f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleAutoplayInfinite()
                                        }
                                        .testTag("queue_infinite_pill_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AllInclusive,
                                        contentDescription = if (isArabic) "تشغيل مستمر" else "Endless autoplay",
                                        tint = if (isAutoplayInfinite) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = castDeviceName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.56f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCastClick()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCastClick()
                                }
                                .padding(horizontal = 14.dp)
                        ) {
                            Box(
                                modifier = Modifier.height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cast,
                                    contentDescription = "Cast",
                                    tint = Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = castDeviceName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.58f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                BottomDockModeButton(
                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    contentDescription = if (isArabic) "قائمة الانتظار" else "Queue",
                    isActive = surfaceMode == NowPlayingSurfaceMode.QUEUE,
                    testTag = "listen_bottom_queue_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        surfaceMode = if (surfaceMode == NowPlayingSurfaceMode.QUEUE) {
                            NowPlayingSurfaceMode.ARTWORK
                        } else {
                            NowPlayingSurfaceMode.QUEUE
                        }
                    }
                )
            }
        }

        // Translucent Floating Options Popup Menu (matches reference design anchored at top-end)
        if (showFloatingOptionsMenu) {
            BackHandler(enabled = true) {
                showFloatingOptionsMenu = false
            }
        }
        AnimatedVisibility(
            visible = showFloatingOptionsMenu,
            enter = fadeIn(animationSpec = tween(170)) + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(0.92f, 0.32f),
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            exit = fadeOut(animationSpec = tween(120)) + scaleOut(
                targetScale = 0.92f,
                transformOrigin = TransformOrigin(0.92f, 0.32f),
                animationSpec = tween(120)
            ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(60f)
        ) {
            FloatingPlayerMoreOptionsMenu(
                isArabic = isArabic,
                currentTrack = currentTrack,
                palette = dynamicPalette,
                isFavorite = isFavorite,
                isDownloaded = isDownloaded,
                sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                onDismiss = { showFloatingOptionsMenu = false },
                onToggleFavorite = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleFavorite()
                },
                onEditMetadata = {
                    showFloatingOptionsMenu = false
                    onEditMetadata()
                },
                onAddToPlaylistClick = {
                    showFloatingOptionsMenu = false
                    onAddToPlaylistClick()
                },
                onStartSmartMix = {
                    showFloatingOptionsMenu = false
                    onStartSmartMix()
                },
                onPlayNext = {
                    showFloatingOptionsMenu = false
                    onPlayNext()
                },
                onAddToQueue = {
                    showFloatingOptionsMenu = false
                    onAddToQueue()
                },
                onToggleDownload = {
                    showFloatingOptionsMenu = false
                    onToggleDownload()
                },
                onOpenAlbumTracks = {
                    showFloatingOptionsMenu = false
                    onOpenAlbumTracks()
                },
                onOpenArtistTracks = {
                    showFloatingOptionsMenu = false
                    onOpenArtistTracks()
                },
                onOpenSongInfo = {
                    showFloatingOptionsMenu = false
                    onOpenSongInfo()
                },
                onOpenSleepTimer = {
                    showFloatingOptionsMenu = false
                    onOpenSleepTimer()
                },
                onOpenEqualizer = {
                    showFloatingOptionsMenu = false
                    onOpenEqualizer()
                },
                onOpenLyricsSearch = {
                    showFloatingOptionsMenu = false
                    onOpenLyricsSearch()
                },
                onDownloadHdCover = {
                    showFloatingOptionsMenu = false
                    onDownloadHdCover()
                }
            )
        }
    }
}

@Composable
private fun FloatingPlayerMoreOptionsMenu(
    isArabic: Boolean,
    currentTrack: LocalAudioTrack,
    palette: AlbumDynamicPalette,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    sleepTimerRemainingSeconds: Int,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEditMetadata: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onStartSmartMix: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleDownload: () -> Unit,
    onOpenAlbumTracks: () -> Unit,
    onOpenArtistTracks: () -> Unit,
    onOpenSongInfo: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLyricsSearch: () -> Unit,
    onDownloadHdCover: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val albumLabel = currentTrack.album.ifBlank {
        if (isArabic) "الموسيقى المحلية" else "Local Music"
    }
    val artistLabel = currentTrack.artist.ifBlank {
        if (isArabic) "فنان غير معروف" else "Unknown Artist"
    }
    val sleepSubtitle = if (sleepTimerRemainingSeconds > 0) {
        val m = sleepTimerRemainingSeconds / 60
        val s = sleepTimerRemainingSeconds % 60
        String.format(Locale.US, "%d:%02d", m, s)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        val cardShape = RoundedCornerShape(28.dp)
        val glassConfig = LocalLiquidGlassConfig.current
        val menuSurfaceModifier = if (glassConfig.enabled) {
            Modifier.glassContainer(
                defaultRadiusDp = 28f,
                tintColor = palette.topMesh,
                accentColor = palette.vibrantPrimary,
                minOpacity = 0.95f
            )
        } else {
            Modifier
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.topMesh.copy(alpha = 0.95f),
                            palette.centerMesh.copy(alpha = 0.95f),
                            palette.deepShadowTint.copy(alpha = 0.97f)
                        )
                    )
                )
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.vibrantPrimary.copy(alpha = 0.20f),
                            palette.vibrantSecondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 620f
                    )
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.White.copy(alpha = 0.07f)
                        )
                    ),
                    shape = cardShape
                )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .stableStatusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 50.dp, end = 16.dp, bottom = 18.dp)
                .width(256.dp)
                .widthIn(min = 238.dp, max = 272.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .shadow(
                    elevation = 24.dp,
                    shape = cardShape,
                    ambientColor = Color.Black,
                    spotColor = palette.deepShadowTint
                )
                .then(menuSurfaceModifier)
                .testTag("listen_floating_more_menu")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp)
            ) {
                // Top Centered Favorite ("Like") Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onToggleFavorite() }
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                        .testTag("floating_menu_like_action"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (isArabic) "إعجاب" else "Like",
                        tint = if (isFavorite) Color(0xFFFFD60A) else Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = if (isFavorite) {
                            if (isArabic) "في المفضلة" else "Liked"
                        } else {
                            if (isArabic) "إعجاب" else "Like"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        )
                    )
                }

                FloatingGlassMenuDivider()

                // Group 1 (Single Featured Row)
                FloatingGlassMenuRow(
                    icon = Icons.Outlined.Edit,
                    title = if (isArabic) "تعديل معلومات الأغنية" else "Edit song info",
                    testTag = "floating_menu_edit_info",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEditMetadata()
                    }
                )

                FloatingGlassMenuDivider()

                // Group 2 (Add to Playlist)
                FloatingGlassMenuRow(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    title = if (isArabic) "إضافة إلى قائمة التشغيل" else "Add to playlist",
                    testTag = "floating_menu_add_playlist",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddToPlaylistClick()
                    }
                )

                FloatingGlassMenuDivider()

                // Group 3 (Playback & Downloads)
                FloatingGlassMenuRow(
                    icon = Icons.Rounded.Sensors,
                    title = if (isArabic) "تشغيل مزيج عشوائي" else "Start smart mix",
                    testTag = "floating_menu_start_mix",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStartSmartMix()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    title = if (isArabic) "تشغيل التالي" else "Play next",
                    testTag = "floating_menu_play_next",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlayNext()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Rounded.QueueMusic,
                    title = if (isArabic) "إضافة إلى قائمة الانتظار" else "Add to queue",
                    testTag = "floating_menu_add_queue",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddToQueue()
                    }
                )
                FloatingGlassMenuRow(
                    icon = if (isDownloaded) Icons.Outlined.CheckCircle else Icons.Outlined.DownloadForOffline,
                    title = if (isDownloaded) {
                        if (isArabic) "محفوظة في التنزيلات" else "Saved to Downloads"
                    } else {
                        if (isArabic) "حفظ في التنزيلات" else "Save to Downloads"
                    },
                    trailingText = if (isDownloaded) {
                        if (isArabic) "حذف" else "Delete"
                    } else null,
                    testTag = "floating_menu_downloads",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleDownload()
                    }
                )

                FloatingGlassMenuDivider()

                // Group 4 (Album, Artist, Song Info)
                FloatingGlassMenuRow(
                    icon = Icons.Outlined.Album,
                    title = if (isArabic) "عرض الألبوم" else "Open album",
                    subtitle = albumLabel,
                    testTag = "floating_menu_open_album",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenAlbumTracks()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Outlined.Mic,
                    title = if (isArabic) "عرض الفنان" else "Open artist",
                    subtitle = artistLabel,
                    testTag = "floating_menu_open_artist",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenArtistTracks()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Outlined.Info,
                    title = if (isArabic) "معلومات الأغنية" else "Song Info",
                    testTag = "floating_menu_song_info",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSongInfo()
                    }
                )

                FloatingGlassMenuDivider()

                // Group 5 (Utilities: Sleep timer, Equalizer, Search lyrics, HD cover)
                FloatingGlassMenuRow(
                    icon = Icons.Outlined.Bedtime,
                    title = if (isArabic) "مؤقت النوم" else "Sleep timer",
                    trailingText = sleepSubtitle,
                    testTag = "floating_menu_sleep_timer",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSleepTimer()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = if (isArabic) "معادل الصوت" else "Equalizer",
                    testTag = "floating_menu_equalizer",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenEqualizer()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Rounded.Tune,
                    title = if (isArabic) "البحث عن الكلمات" else "Search lyrics",
                    testTag = "floating_menu_search_lyrics",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenLyricsSearch()
                    }
                )
                FloatingGlassMenuRow(
                    icon = Icons.Rounded.ImageSearch,
                    title = if (isArabic) "غلاف عالي الدقة" else "Download HD cover",
                    testTag = "floating_menu_hd_cover",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDownloadHdCover()
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingGlassMenuDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .height(0.7.dp)
            .background(Color.White.copy(alpha = 0.14f))
    )
}

@Composable
private fun FloatingGlassMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(15.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.95f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.58f),
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.84f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VortexMorphCanvasOverlay(
    morphProgress: Float,
    startCenter: Offset,
    endCenter: Offset,
    startWidthPx: Float,
    rootOrigin: Offset,
    palette: AlbumDynamicPalette,
    accentCyan: Color,
    isPlaying: Boolean,
    isExpandingFromDisc: Boolean
) {
    val curveEasing = remember { CubicBezierEasing(0.22f, 0.85f, 0.30f, 1f) }
    val tCurve = curveEasing.transform(morphProgress)
    val flightPeak = sin(morphProgress * PI).toFloat().coerceIn(0f, 1f)

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(15f)
    ) {
        val localStart = startCenter - rootOrigin
        val localEnd = endCenter - rootOrigin
        val discHead = computeVortexArcPoint(localStart, localEnd, tCurve)
        val discRadiusPx = lerpFloat(startWidthPx * 0.5f, 31.dp.toPx(), tCurve)

        // 1. Soft radial aurora aura behind the flying spinning disc
        val haloRadius = (discRadiusPx * 1.9f).coerceAtLeast(72.dp.toPx())
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentCyan.copy(alpha = 0.24f * flightPeak),
                    palette.vibrantPrimary.copy(alpha = 0.16f * flightPeak),
                    Color.Transparent
                ),
                center = discHead,
                radius = haloRadius
            ),
            radius = haloRadius,
            center = discHead
        )

        // 2. Razor-sharp tapered luminous Bezier arc ribbon trailing cleanly behind the moving disc
        val trailSteps = 16
        val trailSpan = 0.28f
        val trailDir = if (isExpandingFromDisc) 1f else -1f
        for (i in 0 until trailSteps) {
            val f0 = i.toFloat() / trailSteps
            val f1 = (i + 1).toFloat() / trailSteps
            val t0 = (tCurve + trailDir * trailSpan * (1f - f0)).coerceIn(0f, 1f)
            val t1 = (tCurve + trailDir * trailSpan * (1f - f1)).coerceIn(0f, 1f)
            if (abs(t1 - t0) < 0.001f) continue
            val p0 = computeVortexArcPoint(localStart, localEnd, t0)
            val p1 = computeVortexArcPoint(localStart, localEnd, t1)
            val coreAlpha = (f1 * f1 * 0.62f * flightPeak).coerceIn(0f, 0.65f)
            val glowAlpha = (f1 * f1 * 0.18f * flightPeak).coerceIn(0f, 0.22f)
            drawLine(
                color = palette.vibrantPrimary.copy(alpha = glowAlpha),
                start = p0,
                end = p1,
                strokeWidth = lerpFloat(2.dp.toPx(), 11.dp.toPx(), f1),
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.vibrantSecondary.copy(alpha = coreAlpha * 0.5f),
                        accentCyan.copy(alpha = coreAlpha)
                    ),
                    start = p0,
                    end = p1
                ),
                start = p0,
                end = p1,
                strokeWidth = lerpFloat(1.dp.toPx(), 4.5.dp.toPx(), f1),
                cap = StrokeCap.Round
            )
        }

        // 3. Delicate trailing starlight sparks in the wake (strictly behind the disc)
        val particleCount = 8
        for (i in 0 until particleCount) {
            val lag = 0.06f + (i / particleCount.toFloat()) * 0.22f
            val pt = (tCurve + trailDir * lag).coerceIn(0f, 1f)
            if (abs(pt - tCurve) < 0.02f || pt <= 0.01f || pt >= 0.99f) continue
            val anchor = computeVortexArcPoint(localStart, localEnd, pt)
            val waveAngle = i * 1.9f + morphProgress * (if (isPlaying) 7f else 3f)
            val lateralSpread = (6.dp.toPx() + (i % 3) * 5.dp.toPx()) * flightPeak
            val px = anchor.x + cos(waveAngle) * lateralSpread
            val py = anchor.y + sin(waveAngle) * lateralSpread
            val sparkAlpha = (0.78f * flightPeak * (1f - i / (particleCount + 1f))).coerceIn(0f, 0.85f)
            val sparkRadius = (1.4.dp.toPx() + (i % 2) * 0.9.dp.toPx()) * (0.5f + 0.5f * flightPeak)
            drawCircle(
                color = if (i % 2 == 0) accentCyan.copy(alpha = sparkAlpha) else palette.glowHighlight.copy(alpha = sparkAlpha),
                radius = sparkRadius,
                center = Offset(px, py)
            )
        }
    }
}

@Composable
private fun ArtworkCenterStage(
    isArabic: Boolean,
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    previousTrack: LocalAudioTrack?,
    previousCoverBitmap: Bitmap?,
    nextTrack: LocalAudioTrack?,
    nextCoverBitmap: Bitmap?,
    swipeOffsetX: Float,
    palette: AlbumDynamicPalette,
    accentCyan: Color,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    lyricsState: TrackLyricsUiState,
    isKaraokeSweepEnabled: Boolean,
    morphProgress: Float,
    chromeAlpha: Float,
    effectiveTargetCenterInRoot: Offset?,
    restCoverBounds: Rect?,
    onRestCoverBoundsChanged: (Rect) -> Unit,
    hideUntilEntryGeometryReady: Boolean,
    isRtl: Boolean,
    coverGestureModifier: Modifier,
    titleSwipeModifier: Modifier,
    onToggleFavorite: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenLyricsMode: () -> Unit
) {
    val density = LocalDensity.current

    val coverScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.86f,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessLow
        ),
        label = "luxury_cover_scale"
    )
    val coverShadow by animateDpAsState(
        targetValue = if (isPlaying) 24.dp else 10.dp,
        animationSpec = tween(220),
        label = "luxury_cover_shadow"
    )

    val circleT = (morphProgress * 1.35f).coerceIn(0f, 1f)
    val tCurve = CubicBezierEasing(0.22f, 0.85f, 0.30f, 1f).transform(morphProgress)
    val flightArcPeak = sin(morphProgress * PI).toFloat().coerceIn(0f, 1f)

    val restBounds = restCoverBounds
    val restWidthPx = restBounds?.width?.takeIf { it > 1f } ?: with(density) { 300.dp.toPx() }
    val restSizeDp = with(density) { restWidthPx.toDp() }.coerceAtLeast(120.dp)
    val targetDiscPx = with(density) { 62.dp.toPx() }
    val targetScale = (targetDiscPx / restWidthPx).coerceIn(0.12f, 0.45f)

    val curvedPoint = if (restBounds != null && effectiveTargetCenterInRoot != null) {
        computeVortexArcPoint(restBounds.center, effectiveTargetCenterInRoot, tCurve)
    } else {
        null
    }
    val translateX = if (curvedPoint != null && restBounds != null) {
        curvedPoint.x - restBounds.center.x
    } else 0f
    val translateY = if (curvedPoint != null && restBounds != null) {
        curvedPoint.y - restBounds.center.y
    } else 0f

    val swipeStridePx = restWidthPx + with(density) { 28.dp.toPx() }
    val activeSwipeOffsetX = if (morphProgress <= 0.01f) swipeOffsetX else 0f
    val swipeProgress = (abs(activeSwipeOffsetX) / swipeStridePx).coerceIn(0f, 1f)
    val swipeScaleFactor = lerpFloat(1f, 0.89f, swipeProgress)
    val swipeTiltYDeg = (activeSwipeOffsetX / swipeStridePx) * -7f

    val launchPop = 1f + 0.035f * sin(circleT * PI).toFloat().coerceIn(0f, 1f)
    val activeScale = (coverScale + (targetScale - coverScale) * tCurve) * launchPop *
        (if (morphProgress <= 0.01f) swipeScaleFactor else 1f)
    val morphCornerDp = lerp(16.dp, restSizeDp / 2f, circleT)
    val artShape = RoundedCornerShape(morphCornerDp)

    // 3D spatial tilt + crisp vinyl rotation
    val tiltXDeg = -14f * flightArcPeak
    val tiltYDeg = (if (isRtl) -20f else 20f) * flightArcPeak + (if (morphProgress <= 0.01f) swipeTiltYDeg else 0f)
    val vinylSpinDeg = (if (isPlaying) 1f else 0.5f) * (morphProgress * 180f + morphProgress * morphProgress * 180f)
    val vinylRimAlpha = ((circleT - 0.18f) / 0.82f).coerceIn(0f, 1f)
    val glowFade = (1f - morphProgress * 1.9f).coerceIn(0f, 1f)
    val coverAlpha = if (hideUntilEntryGeometryReady && restBounds == null) 0f else {
        if (morphProgress <= 0.01f) lerpFloat(1f, 0.72f, swipeProgress) else 1f
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.weight(0.35f))

        // Outer untransformed slot captures rest geometry & stable touch coordinates
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(4.4f, fill = false)
                .aspectRatio(1f)
                .zIndex(if (morphProgress > 0.001f) 30f else 0f)
                .onGloballyPositioned { coords ->
                    val b = coords.boundsInRoot()
                    if (b.width > 10f && b.height > 10f) {
                        onRestCoverBoundsChanged(b)
                    }
                }
                .then(coverGestureModifier),
            contentAlignment = Alignment.Center
        ) {
            // Soft colored ambient glow behind the cover
            if (glowFade > 0.01f && coverAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = glowFade
                            scaleX = coverScale
                            scaleY = coverScale
                        }
                        .behindCoverLuxuryGlow(
                            palette = palette,
                            isPlaying = isPlaying
                        )
                )
            }

            // Incoming adjacent track cover card (slides in cleanly on horizontal swipe)
            if (abs(activeSwipeOffsetX) > 0.5f) {
                val isSwipingNext = activeSwipeOffsetX < 0f
                val incomingTrack = if (isSwipingNext) nextTrack else previousTrack
                val incomingBitmap = if (isSwipingNext) nextCoverBitmap else previousCoverBitmap
                if (incomingTrack != null) {
                    val incomingTx = if (isSwipingNext) {
                        swipeStridePx + activeSwipeOffsetX
                    } else {
                        -swipeStridePx + activeSwipeOffsetX
                    }
                    val incomingScale = coverScale * lerpFloat(0.89f, 1f, swipeProgress)
                    val incomingAlpha = lerpFloat(0.45f, 1f, swipeProgress)
                    val incomingTiltY = (incomingTx / swipeStridePx) * -7f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = incomingAlpha
                                translationX = incomingTx
                                scaleX = incomingScale
                                scaleY = incomingScale
                                rotationY = incomingTiltY
                                cameraDistance = 14f * density.density
                            }
                            .shadow(
                                elevation = lerp(10.dp, coverShadow, swipeProgress),
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = accentCyan,
                                spotColor = palette.deepShadowTint
                            )
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        TrackArtworkImage(track = incomingTrack, coverBitmap = incomingBitmap)
                    }
                }
            }

            // 3D Spatial Vinyl Cover -> morphs cleanly into glowing spinning mini-disc
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = coverAlpha
                        translationX = translateX + activeSwipeOffsetX
                        translationY = translateY
                        scaleX = activeScale
                        scaleY = activeScale
                        rotationX = tiltXDeg
                        rotationY = tiltYDeg
                        rotationZ = vinylSpinDeg
                        cameraDistance = 14f * density.density
                    }
                    .shadow(
                        elevation = lerp(coverShadow, 16.dp, morphProgress),
                        shape = artShape,
                        ambientColor = accentCyan,
                        spotColor = palette.deepShadowTint
                    )
                    .clip(artShape)
                    .testTag("listen_album_art_card")
            ) {
                TrackArtworkImage(track = currentTrack, coverBitmap = coverBitmap)

                // Clean iridescent neon orbital rim + minimal vinyl spindle dot (zero art clutter)
                if (vinylRimAlpha > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rMax = size.minDimension * 0.5f
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val rimWidth = (2.4f / activeScale.coerceAtLeast(0.18f)).dp.toPx()

                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    accentCyan.copy(alpha = vinylRimAlpha),
                                    palette.vibrantPrimary.copy(alpha = vinylRimAlpha),
                                    palette.vibrantSecondary.copy(alpha = vinylRimAlpha),
                                    accentCyan.copy(alpha = vinylRimAlpha)
                                ),
                                center = center
                            ),
                            radius = rMax - rimWidth * 0.5f,
                            center = center,
                            style = Stroke(width = rimWidth)
                        )

                        val spindleAlpha = ((vinylRimAlpha - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        if (spindleAlpha > 0.01f) {
                            drawCircle(
                                color = Color(0xFF0E131D).copy(alpha = 0.86f * spindleAlpha),
                                radius = rMax * 0.14f,
                                center = center
                            )
                            drawCircle(
                                color = accentCyan.copy(alpha = 0.9f * spindleAlpha),
                                radius = rMax * 0.14f,
                                center = center,
                                style = Stroke(width = rimWidth * 0.65f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))

        // Title + Artist + Frosted Star & More Circular Buttons (fades out cleanly on cover drag)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = chromeAlpha
                    translationY = morphProgress * 18f
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(titleSwipeModifier)
            ) {
                Text(
                    text = currentTrack.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.25).sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = currentTrack.artist,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.72f),
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrostedActionCircle(
                    icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFFFD60A) else Color.White,
                    testTag = "listen_favorite_button",
                    onClick = onToggleFavorite
                )
                FrostedActionCircle(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "Song Options",
                    tint = Color.White,
                    testTag = "listen_more_options_button",
                    onClick = onOpenOptions
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Single-Line Synced Karaoke Preview Row (e.g. "🎵 Bass first, words later >")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = chromeAlpha
                    translationY = morphProgress * 22f
                }
        ) {
            InlineKaraokePreviewLine(
                isArabic = isArabic,
                positionMs = positionMs,
                lyricsState = lyricsState,
                isKaraokeSweepEnabled = isKaraokeSweepEnabled,
                onClick = onOpenLyricsMode
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun InlineKaraokePreviewLine(
    isArabic: Boolean,
    positionMs: Long,
    lyricsState: TrackLyricsUiState,
    isKaraokeSweepEnabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag("listen_lyrics_preview"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.75f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (lyricsState) {
                is TrackLyricsUiState.Searching -> {
                    Text(
                        text = if (isArabic) "جاري البحث عن كلمات الأغنية..." else "Searching for lyrics...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TrackLyricsUiState.Ready -> {
                    val result = lyricsState.result
                    if (result.isTimeSynced && result.syncedLines.isNotEmpty()) {
                        val firstTime = result.syncedLines.first().timeMs
                        if (positionMs < firstTime) {
                            val introCue = when {
                                positionMs < 3500L -> if (isArabic) "مقدمة موسيقية..." else "Setting the mood"
                                positionMs < 7500L -> if (isArabic) "النغمات الأولى..." else "First notes in"
                                else -> if (isArabic) "الإيقاع أولاً، الكلمات قريباً" else "Bass first, words later"
                            }
                            Text(
                                text = introCue,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            val activeIdx = findActiveLyricIndex(result.syncedLines, positionMs)
                            val activeLine = result.syncedLines.getOrNull(activeIdx)
                            if (activeLine != null) {
                                val spanDur = (activeLine.endTimeMs - activeLine.timeMs).coerceAtLeast(500L)
                                val progress = ((positionMs - activeLine.timeMs).toFloat() / spanDur.toFloat()).coerceIn(0f, 1f)
                                val annotated = if (isKaraokeSweepEnabled) {
                                    buildKaraokeLineAnnotatedString(activeLine.text, progress)
                                } else {
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = Color.White)) { append(activeLine.text) }
                                    }
                                }
                                Text(
                                    text = annotated,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        val firstPlain = result.plainLines.firstOrNull()
                            ?: if (isArabic) "عرض كلمات الأغنية" else "View song lyrics"
                        Text(
                            text = firstPlain,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                is TrackLyricsUiState.NotFound, TrackLyricsUiState.Idle -> {
                    Text(
                        text = if (isArabic) "انقر للبحث عن كلمات الأغنية" else "Tap to search lyrics",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CompactModeTopHeader(
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    isFavorite: Boolean,
    onReturnToArtwork: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOptions: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onReturnToArtwork)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(8.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
            ) {
                TrackArtworkImage(track = currentTrack, coverBitmap = coverBitmap)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentTrack.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentTrack.artist,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FrostedActionCircle(
                icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) Color(0xFFFFD60A) else Color.White,
                testTag = "listen_favorite_button",
                onClick = onToggleFavorite
            )
            FrostedActionCircle(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = "Song Options",
                tint = Color.White,
                testTag = "listen_more_options_button",
                onClick = onOpenOptions
            )
        }
    }
}

@Composable
private fun InlineQueueStage(
    isArabic: Boolean,
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    playlist: List<LocalAudioTrack>,
    currentTrackIndex: Int,
    isFavorite: Boolean,
    positionMs: Long,
    lyricsState: TrackLyricsUiState,
    isKaraokeSweepEnabled: Boolean,
    onReturnToArtwork: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenLyricsMode: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueIndices: (Set<Int>) -> Unit,
    onSaveQueueAsPlaylist: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var isSelectMode by remember { mutableStateOf(false) }
    val selectedIndices = remember { mutableStateListOf<Int>() }

    LaunchedEffect(playlist.size, currentTrackIndex) {
        selectedIndices.removeAll { it !in playlist.indices || it == currentTrackIndex }
    }

    val upcomingIndexed = remember(playlist, currentTrackIndex) {
        if (playlist.size <= 1) {
            emptyList()
        } else {
            buildList(playlist.size - 1) {
                for (offset in 1 until playlist.size) {
                    val idx = (currentTrackIndex + offset) % playlist.size
                    add(idx to playlist[idx])
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CompactModeTopHeader(
            currentTrack = currentTrack,
            coverBitmap = coverBitmap,
            isFavorite = isFavorite,
            onReturnToArtwork = onReturnToArtwork,
            onToggleFavorite = onToggleFavorite,
            onOpenOptions = onOpenOptions
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Queue Header Row: "Queue" + "Select"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "قائمة الانتظار" else "Queue",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            if (upcomingIndexed.isNotEmpty()) {
                Text(
                    text = if (isSelectMode) {
                        if (isArabic) "تم" else "Done"
                    } else {
                        if (isArabic) "تحديد" else "Select"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.88f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isSelectMode) {
                                isSelectMode = false
                                selectedIndices.clear()
                            } else {
                                isSelectMode = true
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("queue_select_toggle_button")
                )
            }
        }

        // Contextual Batch Action Bar when Select mode is active
        AnimatedVisibility(visible = isSelectMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp)
                    .glassContainer(
                        defaultRadiusDp = 12f,
                        fallbackBg = Color(0xF2141B29),
                        minOpacity = 0.95f
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "${selectedIndices.size} محدد" else "${selectedIndices.size} selected",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.88f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "تحديد الكل" else "All",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val allUpcoming = upcomingIndexed.map { it.first }
                                if (selectedIndices.size == allUpcoming.size) {
                                    selectedIndices.clear()
                                } else {
                                    selectedIndices.clear()
                                    selectedIndices.addAll(allUpcoming)
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    if (selectedIndices.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE5484D).copy(alpha = 0.25f))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onRemoveQueueIndices(selectedIndices.toSet())
                                    selectedIndices.clear()
                                    isSelectMode = false
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = if (isArabic) "إزالة" else "Remove",
                                tint = Color(0xFFFF8A8E),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "إزالة" else "Remove",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(0xFFFF8A8E),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Subheader Row: "Next from: Local Music" + Save Queue as Playlist icon
        val sourceLabel = currentTrack.folderName.ifBlank {
            if (isArabic) "الموسيقى المحلية" else "Local Music"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "التالي من: $sourceLabel" else "Next from: $sourceLabel",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSaveQueueAsPlaylist()
                    }
                    .testTag("queue_save_playlist_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    contentDescription = if (isArabic) "حفظ كقائمة تشغيل" else "Save queue to playlist",
                    tint = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Borderless Clean Queue Tracks List (matches screenshot proportions)
        val rowStridePx = with(density) { 64.dp.toPx() }
        var draggingListPos by remember { mutableIntStateOf(-1) }
        var draggingOffsetYPx by remember { mutableFloatStateOf(0f) }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .fadingVerticalEdges(topFade = 0.02f, bottomFade = 0.14f),
            contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            itemsIndexed(
                items = upcomingIndexed,
                key = { _, pair -> "${pair.second.id}_${pair.first}" }
            ) { listPos, (actualIdx, track) ->
                val isSelected = selectedIndices.contains(actualIdx)
                val isDraggingThis = draggingListPos == listPos
                val rowTranslationY = if (isDraggingThis) draggingOffsetYPx else 0f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDraggingThis) 10f else 0f)
                        .offset { IntOffset(0, rowTranslationY.roundToInt()) }
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isDraggingThis) Color.White.copy(alpha = 0.10f)
                            else Color.Transparent
                        )
                        .clickable {
                            if (isSelectMode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isSelected) selectedIndices.remove(actualIdx)
                                else selectedIndices.add(actualIdx)
                            } else {
                                onSelectQueueIndex(actualIdx)
                            }
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelectMode) {
                        Icon(
                            imageVector = if (isSelected) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        QueueTrackThumbnail(track = track)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.96f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.60f),
                                fontSize = 13.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Minimalist two-line drag handle ("=") on the right for real reordering
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .pointerInput(listPos, upcomingIndexed.size) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        draggingListPos = listPos
                                        draggingOffsetYPx = 0f
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDragEnd = {
                                        val deltaSlots = (draggingOffsetYPx / rowStridePx).roundToInt()
                                        if (deltaSlots != 0 && draggingListPos in upcomingIndexed.indices) {
                                            val targetListPos = (draggingListPos + deltaSlots)
                                                .coerceIn(0, upcomingIndexed.lastIndex)
                                            if (targetListPos != draggingListPos) {
                                                val fromActual = upcomingIndexed[draggingListPos].first
                                                val toActual = upcomingIndexed[targetListPos].first
                                                onMoveQueueItem(fromActual, toActual)
                                            }
                                        }
                                        draggingListPos = -1
                                        draggingOffsetYPx = 0f
                                    },
                                    onDragCancel = {
                                        draggingListPos = -1
                                        draggingOffsetYPx = 0f
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        draggingOffsetYPx += dragAmount
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = if (isArabic) "إعادة ترتيب" else "Reorder",
                            tint = Color.White.copy(alpha = 0.48f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Single-line Live Lyrics Cue right above the Seekbar (matches screenshot)
        QueueInlineLyricsCue(
            isArabic = isArabic,
            positionMs = positionMs,
            lyricsState = lyricsState,
            isKaraokeSweepEnabled = isKaraokeSweepEnabled,
            onClick = onOpenLyricsMode
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun QueueTrackThumbnail(track: LocalAudioTrack) {
    val context = LocalContext.current
    var bitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf(LocalMediaScanner.getCachedAudioCoverArt(track.audioUri, track.albumArtUri))
    }
    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        if (bitmap == null && track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
            bitmap = withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(
                    context = context,
                    audioUriStr = track.audioUri,
                    albumArtUriStr = track.albumArtUri
                )
            }
        }
    }
    TrackArtworkImage(track = track, coverBitmap = bitmap)
}

@Composable
private fun QueueInlineLyricsCue(
    isArabic: Boolean,
    positionMs: Long,
    lyricsState: TrackLyricsUiState,
    isKaraokeSweepEnabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("queue_lyrics_preview_line"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (lyricsState) {
                is TrackLyricsUiState.Searching -> {
                    Text(
                        text = if (isArabic) "جاري البحث عن كلمات الأغنية..." else "Searching for lyrics...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is TrackLyricsUiState.Ready -> {
                    val result = lyricsState.result
                    if (result.isTimeSynced && result.syncedLines.isNotEmpty()) {
                        val firstTime = result.syncedLines.first().timeMs
                        if (positionMs < firstTime) {
                            Text(
                                text = result.syncedLines.first().text.ifBlank {
                                    if (isArabic) "عرض كلمات الأغنية" else "View song lyrics"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            val activeIdx = findActiveLyricIndex(result.syncedLines, positionMs)
                            val activeLine = result.syncedLines.getOrNull(activeIdx)
                            if (activeLine != null) {
                                val spanDur = (activeLine.endTimeMs - activeLine.timeMs).coerceAtLeast(500L)
                                val progress = ((positionMs - activeLine.timeMs).toFloat() / spanDur.toFloat()).coerceIn(0f, 1f)
                                val annotated = if (isKaraokeSweepEnabled) {
                                    buildKaraokeLineAnnotatedString(activeLine.text, progress)
                                } else {
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = Color.White)) { append(activeLine.text) }
                                    }
                                }
                                Text(
                                    text = annotated,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        val firstPlain = result.plainLines.firstOrNull()
                            ?: if (isArabic) "عرض كلمات الأغنية" else "View song lyrics"
                        Text(
                            text = firstPlain,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                else -> {
                    Text(
                        text = if (isArabic) "عرض كلمات الأغنية" else "View song lyrics",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.62f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun InlineSyncedLyricsStage(
    isArabic: Boolean,
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    lyricsState: TrackLyricsUiState,
    isKaraokeSweepEnabled: Boolean,
    onReturnToArtwork: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOptions: () -> Unit,
    onSeekLineMs: (Long) -> Unit,
    onOpenLyricsSearch: () -> Unit,
    onToggleKaraokeStyle: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CompactModeTopHeader(
            currentTrack = currentTrack,
            coverBitmap = coverBitmap,
            isFavorite = isFavorite,
            onReturnToArtwork = onReturnToArtwork,
            onToggleFavorite = onToggleFavorite,
            onOpenOptions = onOpenOptions
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (lyricsState) {
                is TrackLyricsUiState.Searching -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isArabic) "جاري البحث التلقائي عن الكلمات..." else "Searching lyrics automatically...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is TrackLyricsUiState.Ready -> {
                    val result = lyricsState.result
                    val listState = rememberLazyListState()

                    if (result.isTimeSynced && result.syncedLines.isNotEmpty()) {
                        val activeIdx = findActiveLyricIndex(result.syncedLines, positionMs)
                        val isInIntroWait = positionMs < result.syncedLines.first().timeMs

                        LaunchedEffect(activeIdx, isInIntroWait) {
                            val targetIdx = if (isInIntroWait) 0 else (activeIdx + 1).coerceIn(0, result.syncedLines.size)
                            listState.animateScrollToItem(
                                index = targetIdx,
                                scrollOffset = -80
                            )
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .fadingVerticalEdges(topFade = 0.04f, bottomFade = 0.28f),
                            contentPadding = PaddingValues(top = 10.dp, bottom = 74.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            item(key = "intro_dots") {
                                if (isInIntroWait) {
                                    PulsingInterludeDots(isPlaying = isPlaying)
                                } else {
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                            }

                            itemsIndexed(
                                items = result.syncedLines,
                                key = { idx, line -> "lrc_${idx}_${line.timeMs}" }
                            ) { idx, line ->
                                val isActive = !isInIntroWait && idx == activeIdx
                                val spanDur = (line.endTimeMs - line.timeMs).coerceAtLeast(500L)
                                val lineProgress = if (isActive) {
                                    ((positionMs - line.timeMs).toFloat() / spanDur.toFloat()).coerceIn(0f, 1f)
                                } else if (!isInIntroWait && idx < activeIdx) {
                                    1f
                                } else {
                                    0f
                                }

                                val lineScale by animateFloatAsState(
                                    targetValue = if (isActive) 1.0f else 0.96f,
                                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                                    label = "lyric_line_scale"
                                )

                                val styledText = when {
                                    isActive && isKaraokeSweepEnabled -> {
                                        buildKaraokeLineAnnotatedString(line.text, lineProgress)
                                    }
                                    isActive -> {
                                        buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White)) { append(line.text) }
                                        }
                                    }
                                    else -> {
                                        buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White.copy(alpha = 0.34f))) {
                                                append(line.text)
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = styledText,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 27.sp,
                                        lineHeight = 34.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = lineScale
                                            scaleY = lineScale
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                        }
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSeekLineMs(line.timeMs) }
                                        .padding(vertical = 2.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .fadingVerticalEdges(topFade = 0.04f, bottomFade = 0.28f),
                            contentPadding = PaddingValues(top = 10.dp, bottom = 74.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            itemsIndexed(result.plainLines) { idx, line ->
                                val lineAlpha = if (idx == 0) 0.96f else 0.42f
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = Color.White.copy(alpha = lineAlpha),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        lineHeight = 33.sp
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                is TrackLyricsUiState.NotFound, TrackLyricsUiState.Idle -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isArabic) "لم يتم العثور على كلمات تلقائياً" else "No automatic lyrics match found",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .glassContainer(
                                    defaultRadiusDp = 24f,
                                    isCircle = true,
                                    fallbackBg = Color(0xF2141B29),
                                    minOpacity = 0.95f
                                )
                                .clickable(onClick = onOpenLyricsSearch)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "بحث يدوي عن الكلمات" else "Search Lyrics",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Floating Frosted Globe & Translate Buttons overlapping bottom edges of lyrics (exact screenshot layout)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrostedActionCircle(
                    icon = Icons.Rounded.Language,
                    contentDescription = if (isArabic) "محرك البحث عن الكلمات" else "Search lyrics online",
                    tint = Color.White,
                    testTag = "listen_lyrics_search_button",
                    onClick = onOpenLyricsSearch
                )

                FrostedActionCircle(
                    icon = Icons.Rounded.Translate,
                    contentDescription = if (isArabic) "نمط تمييز الكلمات" else "Toggle karaoke sweep",
                    tint = if (isKaraokeSweepEnabled) Color.White else Color.White.copy(alpha = 0.58f),
                    testTag = "listen_lyrics_style_button",
                    onClick = onToggleKaraokeStyle
                )
            }
        }

        // Underlined Status Line directly above Seekbar (matches "Lyrics saved with this download")
        val statusLabel = when (lyricsState) {
            is TrackLyricsUiState.Searching -> if (isArabic) "جاري البحث عن الكلمات..." else "Searching lyrics..."
            is TrackLyricsUiState.Ready -> {
                val res = lyricsState.result
                if (res.isSavedLocally) {
                    if (isArabic) "تم حفظ الكلمات مع هذا المقطع" else "Lyrics saved with this download"
                } else {
                    res.sourceLabel
                }
            }
            else -> if (isArabic) "اضغط للبحث عن كلمات متزامنة" else "Tap to search synced lyrics"
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.72f),
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    textDecoration = TextDecoration.Underline
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenLyricsSearch)
                    .padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun PulsingInterludeDots(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "interlude_dots")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots_phase"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        for (i in 0..2) {
            val dist = kotlin.math.abs(phase - i).coerceIn(0f, 1.5f)
            val alpha = if (isPlaying) (1f - dist * 0.45f).coerceIn(0.32f, 0.95f) else 0.4f
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = alpha))
            )
        }
    }
}

@Composable
private fun AppleLuxurySeekbarSection(
    positionMs: Float,
    durationMs: Float,
    isScrubbing: Boolean,
    onSeekDrag: (Float) -> Unit,
    onSeekCommit: (Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val trackHeight by animateDpAsState(
        targetValue = if (isScrubbing) 8.dp else 4.dp,
        animationSpec = tween(160),
        label = "seekbar_height"
    )
    val safeDurationMs = durationMs.coerceAtLeast(1000f)
    val clampedPos = positionMs.coerceIn(0f, safeDurationMs)
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    val latestDurationMs by rememberUpdatedState(safeDurationMs)
    val latestOnSeekDrag by rememberUpdatedState(onSeekDrag)
    val latestOnSeekCommit by rememberUpdatedState(onSeekCommit)

    Column(modifier = Modifier.fillMaxWidth()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .onSizeChanged { size ->
                        if (size.width > 0) barWidthPx = size.width.toFloat()
                    }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            val width = barWidthPx.coerceAtLeast(1f)
                            var targetPosMs = (latestDurationMs * (down.position.x / width).coerceIn(0f, 1f))
                                .coerceIn(0f, latestDurationMs)
                            latestOnSeekDrag(targetPosMs)

                            val pointerId = down.id
                            var moved = false
                            val touchSlop = viewConfiguration.touchSlop
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                    change.consume()
                                    break
                                }
                                change.consume()
                                if (!moved && abs(change.position.x - down.position.x) > touchSlop) {
                                    moved = true
                                }
                                targetPosMs = (latestDurationMs * (change.position.x / width).coerceIn(0f, 1f))
                                    .coerceIn(0f, latestDurationMs)
                                latestOnSeekDrag(targetPosMs)
                            }
                            if (!moved) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            latestOnSeekCommit(targetPosMs.toLong().coerceAtLeast(0L))
                        }
                    }
                    .testTag("listen_seekbar"),
                contentAlignment = Alignment.Center
            ) {
                val fraction = (clampedPos / safeDurationMs).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                ) {
                    val hPx = trackHeight.toPx()
                    val topY = (size.height - hPx) * 0.5f
                    val radius = CornerRadius(hPx * 0.5f, hPx * 0.5f)

                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(0f, topY),
                        size = Size(size.width, hPx),
                        cornerRadius = radius
                    )
                    val activeW = (size.width * fraction).coerceAtLeast(0f)
                    if (activeW > 0.5f) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = if (isScrubbing) 1f else 0.86f),
                            topLeft = Offset(0f, topY),
                            size = Size(activeW, hPx),
                            cornerRadius = radius
                        )
                    }
                    if (isScrubbing) {
                        drawCircle(
                            color = Color.White,
                            radius = 7.dp.toPx(),
                            center = Offset(activeW.coerceIn(0f, size.width), size.height * 0.5f)
                        )
                    }
                }
            }

            val currentSecTotal = (clampedPos / 1000f).toInt().coerceAtLeast(0)
            val totalSecTotal = (safeDurationMs / 1000f).toInt().coerceAtLeast(0)
            val remainingSec = (totalSecTotal - currentSecTotal).coerceAtLeast(0)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatCompactTrackTime(currentSecTotal, negative = false),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.65f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp
                    )
                )
                Text(
                    text = formatCompactTrackTime(remainingSec, negative = true),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.65f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun FrostedActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .glassContainer(
                    isCircle = true,
                    fallbackBg = Color(0xF2161C2B),
                    minOpacity = 0.95f
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun TransportIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    iconSize: Dp,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun BottomDockModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        val glassConfig = LocalLiquidGlassConfig.current
        Box(
            modifier = Modifier
                .size(42.dp)
                .then(
                    if (isActive || glassConfig.enabled) {
                        Modifier
                            .glassContainer(
                                defaultRadiusDp = 12f,
                                fallbackBg = if (isActive) Color.White.copy(alpha = 0.95f) else Color.Transparent,
                                tintColor = if (isActive) Color.White else null,
                                accentColor = if (isActive) Color.White else null,
                                minOpacity = 0.95f
                            )
                            .then(
                                if (isActive && glassConfig.enabled) {
                                    Modifier.background(Color.White.copy(alpha = 0.95f))
                                } else {
                                    Modifier
                                }
                            )
                    } else {
                        Modifier.clip(RoundedCornerShape(12.dp))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) Color(0xFF1A1E24) else Color.White.copy(alpha = 0.82f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TrackArtworkImage(
    track: LocalAudioTrack,
    coverBitmap: Bitmap?
) {
    androidx.compose.runtime.key(track.id, track.albumArtUri) {
        when {
            coverBitmap != null && !coverBitmap.isRecycled -> {
                Image(
                    bitmap = coverBitmap.asImageBitmap(),
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            track.albumArtUri != null &&
                !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                AsyncImage(
                    model = track.albumArtUri,
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = track.albumCoverRes),
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

private fun Modifier.fadingVerticalEdges(
    topFade: Float,
    bottomFade: Float
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                topFade to Color.Black,
                (1f - bottomFade) to Color.Black,
                1f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }

private fun findActiveLyricIndex(lines: List<SyncedLyricLine>, positionMs: Long): Int {
    if (lines.isEmpty()) return -1
    var lo = 0
    var hi = lines.lastIndex
    var best = 0
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (lines[mid].timeMs <= positionMs) {
            best = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return best
}

private fun buildKaraokeLineAnnotatedString(
    text: String,
    progress: Float
) = buildAnnotatedString {
    if (text.isEmpty()) return@buildAnnotatedString
    val splitIdx = (text.length * progress.coerceIn(0f, 1f)).toInt().coerceIn(0, text.length)
    if (splitIdx > 0) {
        withStyle(SpanStyle(color = Color.White)) {
            append(text.substring(0, splitIdx))
        }
    }
    if (splitIdx < text.length) {
        withStyle(SpanStyle(color = Color.White.copy(alpha = 0.44f))) {
            append(text.substring(splitIdx))
        }
    }
}

private fun formatCompactTrackTime(totalSeconds: Int, negative: Boolean): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    val prefix = if (negative) "-" else ""
    return String.format(Locale.US, "%s%d:%02d", prefix, min, sec)
}
