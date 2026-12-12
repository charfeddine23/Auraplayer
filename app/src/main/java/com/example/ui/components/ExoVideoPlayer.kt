package com.example.ui.components

import android.app.Activity
import android.app.ActivityManager
import android.app.PictureInPictureParams
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaScannerConnection
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.Rational
import android.view.LayoutInflater
import android.view.TextureView
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.example.ui.theme.stableStatusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.AmbientBlackBlurMode
import com.example.data.model.MediaItem
import com.example.data.model.VaultProgressionRegistry
import com.example.data.util.LocalMediaScanner
import com.example.data.util.SecurityUtils
import com.example.data.util.SubtitleCue
import com.example.data.util.SubtitleParser
import com.example.data.util.VideoFrameScrubberCache
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.GlassAlertDialog
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassBackdrop
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.LocalStableStatusBarTop
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.resolvedCornerDp
import com.example.ui.viewmodel.PlayerAmbientViewModel
import com.example.ui.viewmodel.StreakViewModel
import com.example.ui.viewmodel.WatchXpNotice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

// Watch Luxury Video Player Overlay Tokens
private val WatchGoldBright = Color(0xFFE7CA98)
private val WatchGoldRich = Color(0xFFD99F4B)
private val WatchGoldWarning = Color(0xFFE5A94C)
private val WatchObsidianGlass = Color(0xEB14110E)
private val WatchObsidianInk = Color(0xFF14110E)
private val WatchIvoryText = Color(0xFFF4F0EA)

@OptIn(UnstableApi::class)
enum class VideoResizeMode(val title: String, val exoMode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    CROP("Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    STRETCH("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL)
}

data class VideoPlayerUiState(
    val isPlaying: Boolean = true,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val resizeMode: VideoResizeMode = VideoResizeMode.FIT,
    val volume: Float = 0.75f,
    val brightness: Float = 0.70f,
    val areControlsVisible: Boolean = true,
    val isAntiCheatLocked: Boolean = false,
    val isAmbientGlowEnabled: Boolean = true,
    val hideFileExtensions: Boolean = true,
    val videoRotationDegrees: Int = 0,
    val isLandscapeOrientation: Boolean = false,
    val selectedAudioTrack: String = "Stereo 2.0 (AAC)",
    val selectedSubtitle: String = "Off",
    val isScreenLocked: Boolean = false
)

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExoVideoPlayer(
    mediaItem: MediaItem,
    streakViewModel: StreakViewModel?,
    onClose: () -> Unit,
    onScreenLockChanged: (Boolean) -> Unit = {},
    isMiniPipMode: Boolean = false,
    isInSystemPipMode: Boolean = false,
    bottomBarPadding: Dp = 96.dp,
    onEnterMiniPip: () -> Unit = {},
    onExitMiniPip: () -> Unit = {},
    onTriggerSystemPip: () -> Unit = {},
    onVideoAspectChanged: (Int, Int) -> Unit = { _, _ -> },
    onPlayerPlayingChanged: (Boolean) -> Unit = {},
    onPipSourceRectChanged: (android.graphics.Rect) -> Unit = {},
    pipRemoteCommandTrigger: Pair<Int, String>? = null,
    playlist: List<MediaItem> = emptyList(),
    onSelectMedia: (MediaItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hostView = LocalView.current
    val latestOnScreenLockChanged by rememberUpdatedState(onScreenLockChanged)
    val latestOnEnterMiniPip by rememberUpdatedState(onEnterMiniPip)
    val latestOnExitMiniPip by rememberUpdatedState(onExitMiniPip)
    val latestOnTriggerSystemPip by rememberUpdatedState(onTriggerSystemPip)
    val latestOnVideoAspectChanged by rememberUpdatedState(onVideoAspectChanged)
    val latestOnPlayerPlayingChanged by rememberUpdatedState(onPlayerPlayingChanged)
    val latestOnPipSourceRectChanged by rememberUpdatedState(onPipSourceRectChanged)
    val latestOnSelectMedia by rememberUpdatedState(onSelectMedia)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val prefsRepo = remember { com.example.data.preferences.StreakPreferencesRepository.getInstance(context) }
    val playerAmbientViewModel: PlayerAmbientViewModel = viewModel()
    val persistentConfig by playerAmbientViewModel.config.collectAsStateWithLifecycle()
    val subtitleStyle by playerAmbientViewModel.subtitleStyle.collectAsStateWithLifecycle()
    val isRtlLayout = LocalLayoutDirection.current == LayoutDirection.Rtl

    val aura = MaterialTheme.aura
    val controlCapsuleBg = if (aura.isDark) Color(0xEB171513) else aura.dialogBg.copy(alpha = 0.94f)
    val controlCapsuleBorder = aura.borderSubtle
    val controlPillBg = if (aura.isDark) Color(0x28F4F0EA) else aura.surfaceSubtle
    val controlPillBorder = if (aura.isDark) Color(0x38F4F0EA) else aura.borderSubtle
    val controlText = aura.textPrimary
    val controlMutedText = aura.textSecondary
    val controlAccent = aura.accentGold
    val controlOnAccentInk = if (aura.isDark) WatchObsidianInk else Color.White

    val streakState = streakViewModel?.uiState?.collectAsState()?.value
    val isPremiumActivated = streakViewModel?.isPremiumActivated?.collectAsState()?.value ?: prefsRepo.isPremiumActivated()
    val purchasedAmbientIds by (streakViewModel?.purchasedAmbientModeIds?.collectAsState()
        ?: remember { mutableStateOf(prefsRepo.getPurchasedAmbientModeIds()) })
    val isAntiCheatSeekingLocked = !isPremiumActivated && streakState != null && !streakState.isGoalCompletedToday
    val unlockedAmbientModes = remember(isPremiumActivated, persistentConfig.blackBlurMode, purchasedAmbientIds) {
        com.example.data.local.AmbientBlackBlurMode.entries
            .filter { prefsRepo.isAmbientModeUnlocked(it) || purchasedAmbientIds.contains(it.name) || isPremiumActivated }
            .toSet()
    }
    val effectiveAmbientMode = if (persistentConfig.blackBlurMode in unlockedAmbientModes) {
        persistentConfig.blackBlurMode
    } else {
        com.example.data.local.AmbientBlackBlurMode.DEEP_OBSIDIAN_BLUR
    }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxStreamVolume = remember(audioManager) {
        audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
    }

    // Core Player State
    var uiState by remember {
        val currentSysVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxStreamVolume / 2)
        val initialRatio = (currentSysVol.toFloat() / maxStreamVolume.toFloat()).coerceIn(0f, 1f)
        mutableStateOf(
            VideoPlayerUiState(
                isAntiCheatLocked = isAntiCheatSeekingLocked,
                isAmbientGlowEnabled = persistentConfig.isAmbientGlowEnabled,
                hideFileExtensions = prefsRepo.getHideFileExtensions(),
                isLandscapeOrientation = isLandscape,
                volume = initialRatio
            )
        )
    }

    LaunchedEffect(isAntiCheatSeekingLocked) {
        uiState = uiState.copy(isAntiCheatLocked = isAntiCheatSeekingLocked)
    }

    // Dynamic Video Dimensions & Aspect Ratio
    var videoWidth by remember { mutableStateOf(1920) }
    var videoHeight by remember { mutableStateOf(1080) }

    // Cinema Desaturated Edge Sample (strictly for BlackBlurAmbientBackdrop — never alters seekbar colors)
    var cinemaEdgeSample by remember { mutableStateOf(CinemaEdgeSample()) }

    val fallbackCinemaEdges = remember {
        listOf(
            CinemaEdgeSample(
                topEdge = Color(0xFF1D222B),
                bottomEdge = Color(0xFF161920),
                leftEdge = Color(0xFF1A1E26),
                rightEdge = Color(0xFF191D24),
                warmMidnightEdge = Color(0xFF211C1A),
                averageLuminance = 0.28f
            ),
            CinemaEdgeSample(
                topEdge = Color(0xFF221F26),
                bottomEdge = Color(0xFF18161C),
                leftEdge = Color(0xFF1E1C22),
                rightEdge = Color(0xFF1B1920),
                warmMidnightEdge = Color(0xFF241D1B),
                averageLuminance = 0.30f
            ),
            CinemaEdgeSample(
                topEdge = Color(0xFF1A2326),
                bottomEdge = Color(0xFF151C1E),
                leftEdge = Color(0xFF182022),
                rightEdge = Color(0xFF171E20),
                warmMidnightEdge = Color(0xFF1F1D1B),
                averageLuminance = 0.26f
            )
        )
    }

    // Modals & Floating Dialogs
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAudioSubtitleSheet by remember { mutableStateOf(false) }
    var showAmbientModePicker by remember { mutableStateOf(false) }
    var showSpeedPopover by remember { mutableStateOf(false) }
    var showPlaylistDrawer by remember { mutableStateOf(false) }
    var showStrikeLockPopup by remember { mutableStateOf(false) }
    var strikeLockPopupMessage by remember { mutableStateOf("Locked until daily goal is reached.") }
    var showPremiumUnlockDialog by remember { mutableStateOf(false) }
    var playerPremiumCodeInput by remember { mutableStateOf("") }
    var playerPremiumCodeError by remember { mutableStateOf<String?>(null) }
    var lockedPremiumFeatureName by remember { mutableStateOf("") }
    var isBackgroundPlayActive by remember { mutableStateOf(prefsRepo.isBackgroundPlayEnabled()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // External SRT/VTT/ASS Subtitle & Live Frame Scrubber State
    var externalSubtitleCues by remember(mediaItem.id, mediaItem.uriString) { mutableStateOf<List<SubtitleCue>>(emptyList()) }
    var externalSubtitleFileName by remember(mediaItem.id, mediaItem.uriString) { mutableStateOf<String?>(null) }
    var subtitleLoadError by remember(mediaItem.id, mediaItem.uriString) { mutableStateOf<String?>(null) }
    val externalSubtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                val (fileName, cues) = SubtitleParser.loadFromUri(context, uri)
                if (cues.isNotEmpty()) {
                    subtitleLoadError = null
                    externalSubtitleCues = cues
                    externalSubtitleFileName = fileName
                    uiState = uiState.copy(selectedSubtitle = "External: $fileName")
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } else {
                    subtitleLoadError = if (isRtlLayout) {
                        "تعذر قراءة ملف الترجمة أو أنه فارغ ($fileName)"
                    } else {
                        "Could not parse subtitle file or no cues found ($fileName)"
                    }
                }
            }
        }
    }

    val scrubberCache = remember { VideoFrameScrubberCache(context) }
    var scrubbedFrameBitmap by remember { mutableStateOf<Bitmap?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            scrubberCache.release()
        }
    }

    val isCompactPip = isMiniPipMode || isInSystemPipMode

    LaunchedEffect(uiState.isScreenLocked) {
        latestOnScreenLockChanged(uiState.isScreenLocked)
    }

    LaunchedEffect(
        uiState.isScreenLocked,
        showSettingsSheet,
        showAudioSubtitleSheet,
        isLandscape,
        isMiniPipMode,
        isInSystemPipMode
    ) {
        if (isMiniPipMode && !isInSystemPipMode) return@LaunchedEffect
        val act = context.findHostActivity() ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(act.window, hostView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (uiState.isScreenLocked || isInSystemPipMode) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            latestOnScreenLockChanged(false)
            context.findHostActivity()?.exitScreenPinning()
        }
    }

    var gestureOverlayType by remember { mutableStateOf<String?>(null) }
    var seekPreviewText by remember { mutableStateOf("") }
    var activeWatchXpNotice by remember { mutableStateOf<WatchXpNotice?>(null) }
    val xpNoticeAlpha = remember { Animatable(0f) }
    val xpNoticeOffsetY = remember { Animatable(10f) }
    val xpNoticeScale = remember { Animatable(0.92f) }
    var isDraggingSeekbar by remember { mutableStateOf(false) }
    var isDraggingGesture by remember { mutableStateOf(false) }
    var dragGestureMode by remember { mutableStateOf<String?>(null) }
    var dragAccumulatedX by remember { mutableFloatStateOf(0f) }
    var dragAccumulatedY by remember { mutableFloatStateOf(0f) }
    var scrubbedPositionMs by remember { mutableLongStateOf(0L) }
    var smoothPositionMs by remember { mutableLongStateOf(0L) }
    var controlInteractionNonce by remember { mutableLongStateOf(0L) }
    var isSeekingForward by remember { mutableStateOf(true) }
    var showUnlockButton by remember { mutableStateOf(false) }
    var isLeftToolbarCollapsed by remember { mutableStateOf(persistentConfig.isToolbarCollapsed) }
    // Interactive 1:1 finger tracking progress (0f = fully expanded, 1f = fully collapsed)
    val toolbarCollapseProgress = remember { Animatable(if (persistentConfig.isToolbarCollapsed) 1f else 0f) }
    var showGoalCelebrationBanner by remember { mutableStateOf(false) }

    // Press-and-Hold 2x Speed + Drag-Right Speed Selector State
    var isHoldSpeedActive by remember { mutableStateOf(false) }
    var holdSpeedValue by remember { mutableFloatStateOf(HOLD_SPEED_TIERS[0]) }
    var holdSpeedDragProgress by remember { mutableFloatStateOf(0f) }

    // Directional Edge Glow State (-1 = Rewind/Left, +1 = Forward/Right)
    var edgeGlowDirection by remember { mutableStateOf(0) }
    var edgeGlowTriggerNonce by remember { mutableLongStateOf(0L) }
    val edgeGlowIntensity = remember { Animatable(0f) }

    LaunchedEffect(edgeGlowTriggerNonce) {
        if (edgeGlowTriggerNonce == 0L) return@LaunchedEffect
        edgeGlowIntensity.snapTo(edgeGlowIntensity.value.coerceAtLeast(0.25f))
        edgeGlowIntensity.animateTo(
            1f,
            tween(90, easing = FastOutSlowInEasing)
        )
        delay(110L)
        edgeGlowIntensity.animateTo(
            0f,
            tween(440, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
        )
        edgeGlowDirection = 0
    }

    fun triggerDirectionalEdgeGlow(direction: Int) {
        edgeGlowDirection = direction
        edgeGlowTriggerNonce++
    }

    LaunchedEffect(streakViewModel) {
        streakViewModel?.watchXpEarnedEvents?.collect { notice ->
            activeWatchXpNotice = notice
        }
    }

    LaunchedEffect(activeWatchXpNotice?.id) {
        val current = activeWatchXpNotice ?: return@LaunchedEffect
        xpNoticeAlpha.snapTo(0f)
        xpNoticeOffsetY.snapTo(10f)
        xpNoticeScale.snapTo(0.92f)
        coroutineScope {
            launch {
                xpNoticeAlpha.animateTo(
                    0.82f,
                    tween(220, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
                )
            }
            launch {
                xpNoticeOffsetY.animateTo(
                    0f,
                    tween(240, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
                )
            }
            launch {
                xpNoticeScale.animateTo(
                    1f,
                    tween(240, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
                )
            }
        }
        delay(520L)
        coroutineScope {
            launch {
                xpNoticeAlpha.animateTo(
                    0f,
                    tween(260, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))
                )
            }
            launch {
                xpNoticeOffsetY.animateTo(
                    -8f,
                    tween(260, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))
                )
            }
            launch {
                xpNoticeScale.animateTo(
                    0.96f,
                    tween(260, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))
                )
            }
        }
        if (activeWatchXpNotice?.id == current.id) {
            activeWatchXpNotice = null
        }
    }

    // Offline Features: Room Bookmarks, Auto-Crop, Boost & Subtitle Sync
    val videoBookmarksFlow = remember(mediaItem.id, mediaItem.uriString) {
        playerAmbientViewModel.observeBookmarksForVideo(mediaItem.id, mediaItem.uriString)
    }
    val videoBookmarks by videoBookmarksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val bookmarks = remember(videoBookmarks) { videoBookmarks.map { it.timestampMs } }
    var isAutoCropBlackBars by remember { mutableStateOf(persistentConfig.isAutoCropBlackBars) }
    var audioBoostMultiplier by remember { mutableFloatStateOf(persistentConfig.audioBoostMultiplier) }
    var subtitleDelayOffsetMs by remember { mutableLongStateOf(persistentConfig.subtitleDelayOffsetMs.coerceIn(-5000L, 5000L)) }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    fun takeFrameSnapshot() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val capturedFullBitmap: Bitmap? = runCatching {
            val surface = playerViewRef?.videoSurfaceView
            if (surface is TextureView && surface.isAvailable) {
                surface.bitmap
            } else {
                val pv = playerViewRef
                if (pv != null && pv.width > 0 && pv.height > 0) {
                    Bitmap.createBitmap(pv.width, pv.height, Bitmap.Config.ARGB_8888).also { bmp ->
                        val canvas = android.graphics.Canvas(bmp)
                        pv.draw(canvas)
                    }
                } else {
                    null
                }
            }
        }.getOrNull()

        if (capturedFullBitmap == null || capturedFullBitmap.isRecycled) {
            return
        }

        scope.launch {
            withContext(Dispatchers.IO) {
                try {
                    saveSnapshotBitmapToGallery(context, capturedFullBitmap)
                } finally {
                    if (!capturedFullBitmap.isRecycled) {
                        capturedFullBitmap.recycle()
                    }
                }
            }
        }
    }

    // When the 5-minute goal is reached today, trigger smooth celebration and hide anti-cheat banner
    LaunchedEffect(streakState?.isGoalCompletedToday) {
        if (streakState?.isGoalCompletedToday == true && uiState.isAntiCheatLocked) {
            showGoalCelebrationBanner = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(3500)
            showGoalCelebrationBanner = false
        }
    }

    // Helper to format title with or without file extension
    fun formatDisplayTitle(rawTitle: String, hideExt: Boolean): String {
        return if (hideExt) {
            rawTitle.replace(Regex("\\.(mp4|mkv|avi|mov|flv|webm|ts|m4v|3gp|wmv)$", RegexOption.IGNORE_CASE), "")
        } else {
            rawTitle
        }
    }

    // Trigger Anti-Cheat Alert Popup or Aura Pulse Premium Unlock Dialog
    fun triggerStrikeLockAlert(featureName: String, requiredDay: Int = 0) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (requiredDay > 0) {
            lockedPremiumFeatureName = featureName
            playerPremiumCodeInput = ""
            playerPremiumCodeError = null
            showPremiumUnlockDialog = true
        } else {
            strikeLockPopupMessage =
                "التمرير مقفل مؤقتاً لحين إكمال الهدف اليومي (5 دقائق مشاهدة أو 60 دقيقة استماع).\nSeek locked until Daily Goal (5m watch or 60m listen) is completed."
            showStrikeLockPopup = true
        }
    }

    fun triggerPremiumFeatureLock(featureName: String) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        lockedPremiumFeatureName = featureName
        playerPremiumCodeInput = ""
        playerPremiumCodeError = null
        showPremiumUnlockDialog = true
    }

    // Initialize ExoPlayer & LoudnessEnhancer audio booster
    val exoPlayer = remember {
        val videoAudioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        ExoPlayer.Builder(context)
            .setAudioAttributes(videoAudioAttributes, /* handleAudioFocus = */ true)
            .build().apply {
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_ALL
            }
    }
    val loudnessEnhancerHolder = remember { arrayOfNulls<LoudnessEnhancer>(1) }
    var delayedCueJob by remember { mutableStateOf<Job?>(null) }

    fun applyLoudnessBoost(boost: Float) {
        val enhancer = loudnessEnhancerHolder[0] ?: return
        runCatching {
            val clamped = boost.coerceIn(1.0f, 2.0f)
            if (clamped > 1.01f) {
                val targetGainMb = ((clamped - 1.0f) * 1800f).toInt().coerceIn(0, 1800)
                enhancer.setTargetGain(targetGainMb)
                enhancer.enabled = true
            } else {
                enhancer.setTargetGain(0)
                enhancer.enabled = false
            }
        }
    }

    fun attachLoudnessEnhancer(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        runCatching { loudnessEnhancerHolder[0]?.release() }
        loudnessEnhancerHolder[0] = runCatching {
            LoudnessEnhancer(audioSessionId)
        }.getOrNull()
        applyLoudnessBoost(audioBoostMultiplier)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            smoothPositionMs = exoPlayer.currentPosition
            uiState = uiState.copy(isPlaying = false, currentPositionMs = smoothPositionMs)
            val pos = exoPlayer.currentPosition
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (pos > 500L && dur > 0L) {
                prefsRepo.saveVideoProgress(
                    id = mediaItem.id,
                    uri = mediaItem.uriString,
                    title = mediaItem.title,
                    durationMs = dur,
                    positionMs = pos,
                    thumbnailRes = mediaItem.posterRes
                )
            }
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0L)
            }
            exoPlayer.play()
            uiState = uiState.copy(isPlaying = true)
        }
    }

    var isClosing by remember(mediaItem.id, mediaItem.uriString) { mutableStateOf(false) }

    val handleClose: () -> Unit = {
        if (uiState.isScreenLocked) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            showUnlockButton = true
        } else if (!isClosing) {
            isClosing = true
            try {
                exoPlayer.pause()
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                if (pos > 500L && dur > 0L) {
                    prefsRepo.saveVideoProgress(
                        id = mediaItem.id,
                        uri = mediaItem.uriString,
                        title = mediaItem.title,
                        durationMs = dur,
                        positionMs = pos,
                        thumbnailRes = mediaItem.posterRes
                    )
                }
            } catch (e: Exception) {
                Log.w("ExoVideoPlayer", "Failed saving progress on close", e)
            }
            onClose()
        }
    }

    fun switchMediaInPlaylist(nextItem: MediaItem) {
        if (nextItem.id == mediaItem.id && nextItem.uriString == mediaItem.uriString) {
            showPlaylistDrawer = false
            return
        }
        runCatching {
            val pos = exoPlayer.currentPosition
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (pos > 500L && dur > 0L) {
                prefsRepo.saveVideoProgress(
                    id = mediaItem.id,
                    uri = mediaItem.uriString,
                    title = mediaItem.title,
                    durationMs = dur,
                    positionMs = pos,
                    thumbnailRes = mediaItem.posterRes
                )
            }
        }
        showPlaylistDrawer = false
        showSpeedPopover = false
        latestOnSelectMedia(nextItem)
    }

    BackHandler(enabled = (!isClosing && !isMiniPipMode && !isInSystemPipMode) || uiState.isScreenLocked) {
        when {
            uiState.isScreenLocked -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showUnlockButton = true
            }
            showStrikeLockPopup -> showStrikeLockPopup = false
            showPremiumUnlockDialog -> showPremiumUnlockDialog = false
            showAmbientModePicker -> showAmbientModePicker = false
            showPlaylistDrawer -> showPlaylistDrawer = false
            showSpeedPopover -> showSpeedPopover = false
            showSettingsSheet -> showSettingsSheet = false
            showAudioSubtitleSheet -> showAudioSubtitleSheet = false
            prefsRepo.isPipModeEnabled() -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                latestOnEnterMiniPip()
            }
            else -> handleClose()
        }
    }

    // Automatically restore all Room-persisted video player preferences whenever config emits
    LaunchedEffect(persistentConfig) {
        val restoredResizeMode = VideoResizeMode.entries.firstOrNull {
            it.name == persistentConfig.resizeModeName
        } ?: VideoResizeMode.FIT
        val restoredSpeed = persistentConfig.playbackSpeed.coerceIn(0.5f, 2.0f)
        val keepExternalSubtitle = externalSubtitleCues.isNotEmpty() &&
            uiState.selectedSubtitle.startsWith("External:")
        uiState = uiState.copy(
            isAmbientGlowEnabled = persistentConfig.isAmbientGlowEnabled,
            playbackSpeed = restoredSpeed,
            resizeMode = restoredResizeMode,
            selectedAudioTrack = persistentConfig.selectedAudioTrack,
            selectedSubtitle = if (keepExternalSubtitle) uiState.selectedSubtitle else persistentConfig.selectedSubtitle
        )
        isAutoCropBlackBars = persistentConfig.isAutoCropBlackBars
        audioBoostMultiplier = persistentConfig.audioBoostMultiplier.coerceIn(1.0f, 2.0f)
        subtitleDelayOffsetMs = persistentConfig.subtitleDelayOffsetMs.coerceIn(-5000L, 5000L)
        isLeftToolbarCollapsed = persistentConfig.isToolbarCollapsed
        if (!toolbarCollapseProgress.isRunning) {
            toolbarCollapseProgress.snapTo(if (persistentConfig.isToolbarCollapsed) 1f else 0f)
        }
        if (!isHoldSpeedActive) {
            exoPlayer.playbackParameters = PlaybackParameters(restoredSpeed)
        }
        exoPlayer.volume = uiState.volume.coerceIn(0f, 1f)
        applyLoudnessBoost(audioBoostMultiplier)
        playerViewRef?.resizeMode = if (isAutoCropBlackBars) {
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        } else {
            restoredResizeMode.exoMode
        }
    }

    LaunchedEffect(exoPlayer, uiState.selectedAudioTrack, uiState.selectedSubtitle, externalSubtitleCues) {
        runCatching {
            val builder = exoPlayer.trackSelectionParameters.buildUpon()
            when (uiState.selectedAudioTrack) {
                "Stereo 2.0 (AAC)" -> builder.setMaxAudioChannelCount(2)
                "Surround 5.1 (Dolby Digital)" -> builder.setMaxAudioChannelCount(6)
                else -> builder.setMaxAudioChannelCount(Int.MAX_VALUE)
            }
            if (externalSubtitleCues.isNotEmpty() && uiState.selectedSubtitle.startsWith("External:")) {
                builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            } else {
                when (uiState.selectedSubtitle) {
                    "Off" -> builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    "English [CC]" -> builder
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setPreferredTextLanguage("en")
                    "Arabic (العربية)" -> builder
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setPreferredTextLanguage("ar")
                    "French (Français)" -> builder
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setPreferredTextLanguage("fr")
                    else -> builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                }
            }
            exoPlayer.trackSelectionParameters = builder.build()
        }
    }

    LaunchedEffect(subtitleDelayOffsetMs) {
        if (subtitleDelayOffsetMs <= 0L) {
            delayedCueJob?.cancel()
            delayedCueJob = null
        }
    }

    // Local bundled sample video URI (100% offline, guaranteed no HTTP 403)
    val defaultLocalSampleUri = remember(context) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.sample_video}")
    }

    var hasAppliedInitialExplicitSeek by remember(mediaItem) { mutableStateOf(false) }

    // Media item attachment & Automatic Resume or Exact Bookmark Timestamp Seek
    LaunchedEffect(mediaItem) {
        val uri = when {
            !mediaItem.uriString.isNullOrBlank() -> Uri.parse(mediaItem.uriString)
            else -> defaultLocalSampleUri
        }

        try {
            val exoItem = ExoMediaItem.fromUri(uri)
            exoPlayer.setMediaItem(exoItem)
            exoPlayer.prepare()

            val explicitSeekMs = mediaItem.initialSeekPositionMs
            if (explicitSeekMs != null) {
                val targetMs = explicitSeekMs.coerceAtLeast(0L)
                exoPlayer.seekTo(targetMs)
                smoothPositionMs = targetMs
                uiState = uiState.copy(currentPositionMs = targetMs)
            } else if (prefsRepo.getAutoResumePlayback()) {
                // Check if there is saved playback progress for this specific video
                val savedProgress = prefsRepo.getVideoProgress(mediaItem.id, mediaItem.uriString)
                val savedPos = savedProgress?.positionMs ?: 0L
                val savedDur = savedProgress?.durationMs ?: 0L

                // Resume playback if video was in progress (more than 1.5s and not within 3s of the end)
                if (savedPos > 1500L && (savedDur <= 0L || savedPos < savedDur - 3000L)) {
                    exoPlayer.seekTo(savedPos)
                    smoothPositionMs = savedPos
                    uiState = uiState.copy(currentPositionMs = savedPos)
                }
            }

            exoPlayer.play()
        } catch (e: Exception) {
            Log.w("ExoVideoPlayer", "Failed preparing playback source", e)
        }
    }

    // Player Event Listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                uiState = uiState.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = dur
                )

                // Secondary check for bookmark jump or auto-resume when player reaches STATE_READY
                if (playbackState == Player.STATE_READY) {
                    val explicitSeekMs = mediaItem.initialSeekPositionMs
                    if (explicitSeekMs != null) {
                        if (!hasAppliedInitialExplicitSeek) {
                            hasAppliedInitialExplicitSeek = true
                            val clamped = if (dur > 0L) explicitSeekMs.coerceIn(0L, dur) else explicitSeekMs.coerceAtLeast(0L)
                            if (abs(exoPlayer.currentPosition - clamped) > 1000L) {
                                exoPlayer.seekTo(clamped)
                            }
                            smoothPositionMs = clamped
                            uiState = uiState.copy(currentPositionMs = clamped)
                        }
                    } else {
                        val savedProgress = prefsRepo.getVideoProgress(mediaItem.id, mediaItem.uriString)
                        val savedPos = savedProgress?.positionMs ?: 0L
                        if (savedPos > 1500L && exoPlayer.currentPosition < 1000L && (dur <= 0L || savedPos < dur - 3000L)) {
                            exoPlayer.seekTo(savedPos)
                            smoothPositionMs = savedPos
                            uiState = uiState.copy(currentPositionMs = savedPos)
                        }
                    }
                } else if (playbackState == Player.STATE_ENDED && dur > 0L) {
                    prefsRepo.saveVideoProgress(
                        id = mediaItem.id,
                        uri = mediaItem.uriString,
                        title = mediaItem.title,
                        durationMs = dur,
                        positionMs = dur,
                        thumbnailRes = mediaItem.posterRes
                    )
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching {
                            val dao = com.example.data.local.AppDatabase.getInstance(context).seriesTrackerDao()
                            com.example.data.local.SeriesTrackerRepository.autoMarkCompletedTitle(
                                dao = dao,
                                videoTitle = mediaItem.title
                            )
                        }
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                // If remote source or expired URL throws an error (e.g. 403 Forbidden),
                // automatically fallback to the local bundled high-definition offline video
                try {
                    val fallbackItem = ExoMediaItem.fromUri(defaultLocalSampleUri)
                    exoPlayer.setMediaItem(fallbackItem)
                    exoPlayer.prepare()
                    exoPlayer.play()
                } catch (e: Exception) {
                    Log.w("ExoVideoPlayer", "Fallback playback preparation failed", e)
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                uiState = uiState.copy(isPlaying = isPlaying)
                com.example.data.local.MediaPlaybackActivityBus.setVideoPlaying(isPlaying)
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                attachLoudnessEnhancer(audioSessionId)
            }

            override fun onCues(cueGroup: CueGroup) {
                val delayMs = subtitleDelayOffsetMs.coerceIn(-5000L, 5000L)
                val subtitleView = playerViewRef?.subtitleView ?: return
                delayedCueJob?.cancel()
                if (delayMs > 0L) {
                    subtitleView.setCues(emptyList())
                    delayedCueJob = scope.launch {
                        delay(delayMs)
                        playerViewRef?.subtitleView?.setCues(cueGroup.cues)
                    }
                }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoWidth = videoSize.width
                    videoHeight = videoSize.height
                }
            }
        }
        attachLoudnessEnhancer(exoPlayer.audioSessionId)
        exoPlayer.addListener(listener)

        onDispose {
            delayedCueJob?.cancel()
            delayedCueJob = null
            runCatching { loudnessEnhancerHolder[0]?.release() }
            loudnessEnhancerHolder[0] = null
            com.example.data.local.MediaPlaybackActivityBus.setVideoPlaying(false)
            try {
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                if (pos > 500L && dur > 0L) {
                    prefsRepo.saveVideoProgress(
                        id = mediaItem.id,
                        uri = mediaItem.uriString,
                        title = mediaItem.title,
                        durationMs = dur,
                        positionMs = pos,
                        thumbnailRes = mediaItem.posterRes
                    )
                }
            } catch (e: Exception) {
                Log.w("ExoVideoPlayer", "Failed saving progress on dispose", e)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Sync aspect ratio, playing state, and handle Android System PiP RemoteAction commands
    LaunchedEffect(videoWidth, videoHeight) {
        latestOnVideoAspectChanged(videoWidth, videoHeight)
    }

    LaunchedEffect(uiState.isPlaying) {
        latestOnPlayerPlayingChanged(uiState.isPlaying)
    }

    LaunchedEffect(pipRemoteCommandTrigger) {
        val cmd = pipRemoteCommandTrigger ?: return@LaunchedEffect
        if (cmd.first <= 0) return@LaunchedEffect
        when (cmd.second) {
            "TOGGLE_PLAY" -> togglePlayPause()
            "REWIND_10" -> if (!uiState.isAntiCheatLocked) {
                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                exoPlayer.seekTo(target)
                smoothPositionMs = target
                uiState = uiState.copy(currentPositionMs = target)
            }
            "FORWARD_10" -> if (!uiState.isAntiCheatLocked) {
                val dur = exoPlayer.duration.coerceAtLeast(uiState.durationMs)
                val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(dur)
                exoPlayer.seekTo(target)
                smoothPositionMs = target
                uiState = uiState.copy(currentPositionMs = target)
            }
        }
    }

    // Pause playback on backgrounding unless Background Play is active with Premium (or in PiP),
    // and re-enforce hidden system bars on resume
    DisposableEffect(lifecycleOwner, exoPlayer, isBackgroundPlayActive, isPremiumActivated, isMiniPipMode, isInSystemPipMode) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    val act = context.findHostActivity()
                    val inPip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        act?.isInPictureInPictureMode == true
                    } else {
                        false
                    }
                    val allowBackground = isPremiumActivated && isBackgroundPlayActive
                    if (!allowBackground && !inPip && exoPlayer.isPlaying) {
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!isMiniPipMode || isInSystemPipMode) {
                        context.findHostActivity()?.let { act ->
                            val controller = WindowCompat.getInsetsController(act.window, hostView)
                            controller.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            if (uiState.isScreenLocked || isInSystemPipMode) {
                                controller.hide(WindowInsetsCompat.Type.systemBars())
                            } else {
                                controller.hide(WindowInsetsCompat.Type.statusBars())
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val powerSave = LocalAuraPowerSave.current
    val shouldTrackSmoothSeekbar = uiState.isPlaying && !isDraggingSeekbar &&
        powerSave.isAppInForeground && !powerSave.isUltraBatterySaverActive

    // VSync-locked progress tracker for silky-smooth 60-120 FPS Canvas seekbar motion
    LaunchedEffect(shouldTrackSmoothSeekbar, isDraggingSeekbar) {
        while (shouldTrackSmoothSeekbar) {
            withFrameNanos {
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                smoothPositionMs = pos
                if (dur > 0L && dur != uiState.durationMs) {
                    uiState = uiState.copy(durationMs = dur)
                }
            }
        }
        if (!isDraggingSeekbar) {
            smoothPositionMs = exoPlayer.currentPosition
        }
    }

    // Real-time Progress, 5-Minute Daily Goal Ticker & Ambient Color Loop
    LaunchedEffect(uiState.isPlaying, isDraggingSeekbar) {
        var secondAccumulatorMs = 0L
        while (uiState.isPlaying && !isDraggingSeekbar) {
            delay(250)
            val pos = exoPlayer.currentPosition
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (!shouldTrackSmoothSeekbar) {
                smoothPositionMs = pos
            }
            uiState = uiState.copy(
                currentPositionMs = pos,
                durationMs = dur
            )

            // 1. Core Fix: Tick genuine watch time towards the 5-minute daily watch goal!
            // Strictly counts real playback (not seeking, not paused, not buffering)
            if (!uiState.isBuffering && exoPlayer.isPlaying) {
                secondAccumulatorMs += 250L
                if (secondAccumulatorMs >= 1000L) {
                    if (streakViewModel != null) {
                        streakViewModel.tickGenuineWatchTime(seconds = 1, isSeeking = false)
                    } else {
                        prefsRepo.tickDailyWatchTime(seconds = 1)
                    }
                    secondAccumulatorMs -= 1000L
                }
            }

            // 2. Periodically persist playback progress for this video and Continue Watching
            if (pos > 500L && dur > 0L && (pos % 2000L < 300L)) {
                prefsRepo.saveVideoProgress(
                    id = mediaItem.id,
                    uri = mediaItem.uriString,
                    title = mediaItem.title,
                    durationMs = dur,
                    positionMs = pos,
                    thumbnailRes = mediaItem.posterRes
                )
            }

            // Extract desaturated cinema edge colors & luminance smoothly from TextureView frame (heavily damped + flash clamped)
            if (uiState.isAmbientGlowEnabled && (pos % 600L < 220L)) {
                playerViewRef?.videoSurfaceView?.let { surfaceView ->
                    if (surfaceView is TextureView && surfaceView.isAvailable) {
                        val bitmap = try {
                            surfaceView.getBitmap(16, 16)
                        } catch (_: Throwable) {
                            null
                        }
                        if (bitmap != null) {
                            try {
                                val rawSample = extractCinemaEdgeSample(bitmap)
                                cinemaEdgeSample = dampCinemaEdgeSample(cinemaEdgeSample, rawSample)
                            } catch (_: Throwable) {
                            } finally {
                                if (!bitmap.isRecycled) {
                                    bitmap.recycle()
                                }
                            }
                        }
                    } else {
                        val paletteIdx = ((pos / 4500) % fallbackCinemaEdges.size).toInt()
                        cinemaEdgeSample = dampCinemaEdgeSample(cinemaEdgeSample, fallbackCinemaEdges[paletteIdx])
                    }
                }
            }
        }
    }

    // Live frame thumbnail extraction during seekbar scrubbing (throttled ~110ms)
    LaunchedEffect(isDraggingSeekbar, scrubbedPositionMs, mediaItem.uriString) {
        if (!isDraggingSeekbar || uiState.isAntiCheatLocked) {
            scrubbedFrameBitmap = null
            return@LaunchedEffect
        }
        delay(95L)
        scrubbedFrameBitmap = scrubberCache.getFrameForTimestamp(mediaItem.uriString, scrubbedPositionMs)
    }

    // Auto-hide controls after configured seconds of inactivity
    LaunchedEffect(
        uiState.areControlsVisible,
        uiState.isPlaying,
        isDraggingSeekbar,
        showSettingsSheet,
        showAudioSubtitleSheet,
        showAmbientModePicker,
        showSpeedPopover,
        showPlaylistDrawer,
        controlInteractionNonce,
        persistentConfig.controlsAutoHideSeconds
    ) {
        if (uiState.areControlsVisible &&
            uiState.isPlaying &&
            !isDraggingSeekbar &&
            !showSettingsSheet &&
            !showAudioSubtitleSheet &&
            !showAmbientModePicker &&
            !showSpeedPopover &&
            !showPlaylistDrawer
        ) {
            delay(persistentConfig.controlsAutoHideSeconds.coerceIn(3, 15) * 1000L)
            uiState = uiState.copy(areControlsVisible = false)
        }
    }

    // Dismiss HUD overlays
    LaunchedEffect(gestureOverlayType) {
        if (gestureOverlayType != null) {
            delay(1400)
            gestureOverlayType = null
        }
    }

    // Dismiss Strike Lock Popup automatically after 3.2 seconds
    LaunchedEffect(showStrikeLockPopup) {
        if (showStrikeLockPopup) {
            delay(3200)
            showStrikeLockPopup = false
        }
    }

    // Auto-dismiss floating unlock button after 3.5 seconds
    LaunchedEffect(showUnlockButton) {
        if (showUnlockButton) {
            delay(3500)
            showUnlockButton = false
        }
    }

    // Glowing Neon Pulse (bypassed during Ultra Battery Saver or background)
    val (neonGlowAlpha, ambientBreathScale) = if (powerSave.isAppInForeground && !powerSave.isUltraBatterySaverActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "player_neon_pulse")
        val glow by infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.90f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "neon_alpha"
        )
        val breath by infiniteTransition.animateFloat(
            initialValue = 1.02f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_breath_scale"
        )
        glow to breath
    } else {
        0.65f to 1.04f
    }

    val density = LocalDensity.current
    val latestScreenLocked by rememberUpdatedState(uiState.isScreenLocked)
    val latestEnableSwipeGestures by rememberUpdatedState(persistentConfig.enableSwipeGestures)
    val latestDoubleTapSeconds by rememberUpdatedState(persistentConfig.doubleTapSeekSeconds)

    DisposableEffect(exoPlayer) {
        onDispose {
            try {
                if (isHoldSpeedActive) {
                    exoPlayer.playbackParameters = PlaybackParameters(uiState.playbackSpeed)
                }
            } catch (e: Exception) {
                Log.w("ExoVideoPlayer", "Failed restoring playback speed on dispose", e)
            }
        }
    }

    var showMiniPipControls by remember { mutableStateOf(true) }

    LaunchedEffect(isMiniPipMode) {
        if (isMiniPipMode) {
            showMiniPipControls = true
            showSettingsSheet = false
            showAudioSubtitleSheet = false
            showAmbientModePicker = false
            showStrikeLockPopup = false
            showPremiumUnlockDialog = false
            if (uiState.areControlsVisible || uiState.isScreenLocked) {
                uiState = uiState.copy(areControlsVisible = false, isScreenLocked = false)
            }
            context.findHostActivity()?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(isMiniPipMode, showMiniPipControls, uiState.isPlaying) {
        if (isMiniPipMode && showMiniPipControls && uiState.isPlaying) {
            delay(3200L)
            showMiniPipControls = false
        }
    }

    // Outer pass-through BoxWithConstraints: outside Mini-PiP card bounds, touches pass straight
    // through to the underlying app screens while video continues playing seamlessly.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val parentWidthPx = with(density) { maxWidth.toPx() }
        val parentHeightPx = with(density) { maxHeight.toPx() }
        val safeTopPx = with(density) { ((LocalStableStatusBarTop.current ?: 28.dp) + 8.dp).toPx() }
        val safeBottomPx = with(density) { (bottomBarPadding + 14.dp).toPx() }
        val sideMarginPx = with(density) { 14.dp.toPx() }

        val effectiveAspectRatio = if (videoWidth > 0 && videoHeight > 0) {
            (videoWidth.toFloat() / videoHeight.toFloat()).coerceIn(0.62f, 2.0f)
        } else {
            16f / 9f
        }
        val pipCardWidthDp = minOf(218.dp, maxWidth * 0.56f)
        val pipCardHeightDp = (pipCardWidthDp / effectiveAspectRatio).coerceIn(116.dp, 260.dp)
        val pipCardWidthPx = with(density) { pipCardWidthDp.toPx() }
        val pipCardHeightPx = with(density) { pipCardHeightDp.toPx() }

        val pipMinX = sideMarginPx
        val pipMaxX = (parentWidthPx - pipCardWidthPx - sideMarginPx).coerceAtLeast(pipMinX)
        val pipMinY = safeTopPx
        val pipMaxY = (parentHeightPx - pipCardHeightPx - safeBottomPx).coerceAtLeast(pipMinY)

        val pipOffsetX = remember { Animatable(pipMaxX) }
        val pipOffsetY = remember { Animatable(pipMaxY) }
        var hasInitializedPipOrigin by remember { mutableStateOf(false) }

        LaunchedEffect(isMiniPipMode, pipMaxX, pipMaxY, pipMinX, pipMinY) {
            if (isMiniPipMode) {
                if (!hasInitializedPipOrigin) {
                    pipOffsetX.snapTo(pipMaxX)
                    pipOffsetY.snapTo(pipMaxY)
                    hasInitializedPipOrigin = true
                } else {
                    pipOffsetX.snapTo(pipOffsetX.value.coerceIn(pipMinX, pipMaxX))
                    pipOffsetY.snapTo(pipOffsetY.value.coerceIn(pipMinY, pipMaxY))
                }
            } else {
                hasInitializedPipOrigin = false
            }
        }

        val glassConfig = LocalLiquidGlassConfig.current
        val pipCorner = glassConfig.resolvedCornerDp(18f, 12f, 28f)
        val playerFrameModifier = when {
            isMiniPipMode && !isInSystemPipMode -> {
                Modifier
                    .offset {
                        IntOffset(
                            pipOffsetX.value.roundToInt(),
                            pipOffsetY.value.roundToInt()
                        )
                    }
                    .size(pipCardWidthDp, pipCardHeightDp)
                    .shadow(20.dp, RoundedCornerShape(pipCorner.dp), clip = false)
                    .clip(RoundedCornerShape(pipCorner.dp))
                    .background(Color.Black)
                    .border(
                        width = 1.4.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                WatchGoldBright.copy(alpha = 0.90f),
                                WatchGoldRich.copy(alpha = 0.80f)
                            )
                        ),
                        shape = RoundedCornerShape(pipCorner.dp)
                    )
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInWindow()
                        latestOnPipSourceRectChanged(
                            android.graphics.Rect(
                                b.left.roundToInt(),
                                b.top.roundToInt(),
                                b.right.roundToInt(),
                                b.bottom.roundToInt()
                            )
                        )
                    }
                    .pointerInput(pipMinX, pipMaxX, pipMinY, pipMaxY) {
                        detectDragGestures(
                            onDragEnd = {
                                val midX = (pipMinX + pipMaxX) / 2f
                                val targetX = if (pipOffsetX.value < midX) pipMinX else pipMaxX
                                scope.launch {
                                    pipOffsetX.animateTo(
                                        targetValue = targetX,
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                val midX = (pipMinX + pipMaxX) / 2f
                                val targetX = if (pipOffsetX.value < midX) pipMinX else pipMaxX
                                scope.launch {
                                    pipOffsetX.animateTo(
                                        targetValue = targetX,
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                pipOffsetX.snapTo((pipOffsetX.value + dragAmount.x).coerceIn(pipMinX, pipMaxX))
                                pipOffsetY.snapTo((pipOffsetY.value + dragAmount.y).coerceIn(pipMinY, pipMaxY))
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { showMiniPipControls = !showMiniPipControls },
                            onDoubleTap = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnExitMiniPip()
                            }
                        )
                    }
                    .testTag("video_player_mini_pip_window")
            }
            isInSystemPipMode -> {
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .testTag("video_player_system_pip_window")
            }
            else -> {
                modifier
                    .fillMaxSize()
                    .background(Charcoal950)
                    .onGloballyPositioned { coords ->
                        val b = coords.boundsInWindow()
                        latestOnPipSourceRectChanged(
                            android.graphics.Rect(
                                b.left.roundToInt(),
                                b.top.roundToInt(),
                                b.right.roundToInt(),
                                b.bottom.roundToInt()
                            )
                        )
                    }
                    .testTag("high_end_exo_video_player")
            }
        }

        val fullScreenGestureModifier = if (!isCompactPip) {
            Modifier.pointerInput(Unit) {
                val baseStepPx = with(density) { 44.dp.toPx() }
                val minStepPx = with(density) { 22.dp.toPx() }
                val edgeMarginPx = with(density) { 20.dp.toPx() }
                val holdTimeoutMs = 280L

                val handleDoubleTapAt: (Offset) -> Unit = { offset ->
                    if (latestScreenLocked) {
                        showUnlockButton = true
                    } else {
                        val widthF = size.width.toFloat().coerceAtLeast(1f)
                        val relX = offset.x / widthF
                        // Outer 28% left/right edges skip +/- Ns with Directional Edge Glow; center double-tap intentionally does nothing (main button handles Play/Pause)
                        if (relX < 0.28f || relX > 0.72f) {
                            val skipSeconds = latestDoubleTapSeconds.coerceIn(5, 30)
                            val skipMs = skipSeconds * 1000L
                            val isRightEdge = relX > 0.72f
                            if (uiState.isAntiCheatLocked) {
                                triggerStrikeLockAlert("Seeking Anti-Cheat")
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isRightEdge) {
                                    val target = (exoPlayer.currentPosition + skipMs).coerceAtMost(uiState.durationMs)
                                    exoPlayer.seekTo(target)
                                    smoothPositionMs = target
                                    uiState = uiState.copy(currentPositionMs = target)
                                    triggerDirectionalEdgeGlow(direction = 1)
                                } else {
                                    val target = (exoPlayer.currentPosition - skipMs).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    smoothPositionMs = target
                                    uiState = uiState.copy(currentPositionMs = target)
                                    triggerDirectionalEdgeGlow(direction = -1)
                                }
                            }
                        }
                    }
                }

                val runHoldSpeedLoop: suspend androidx.compose.ui.input.pointer.AwaitPointerEventScope.(
                    pointerId: androidx.compose.ui.input.pointer.PointerId,
                    anchorX: Float
                ) -> Unit = { pointerId, anchorX ->
                    if (latestScreenLocked) {
                        showUnlockButton = true
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull { it.id == pointerId } ?: break
                            if (!ch.pressed) {
                                ch.consume()
                                break
                            }
                        }
                    } else {
                        val wasPlaying = exoPlayer.isPlaying
                        var tempUnpaused = false
                        var currentTierIndex = 0
                        try {
                            if (!wasPlaying) {
                                exoPlayer.play()
                                tempUnpaused = true
                            }
                            isHoldSpeedActive = true
                            holdSpeedValue = HOLD_SPEED_TIERS[0]
                            holdSpeedDragProgress = 0f
                            exoPlayer.playbackParameters = PlaybackParameters(HOLD_SPEED_TIERS[0])
                            if (uiState.areControlsVisible) {
                                uiState = uiState.copy(areControlsVisible = false)
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!ch.pressed) {
                                    ch.consume()
                                    break
                                }
                                ch.consume()
                                val deltaRightPx = ch.position.x - anchorX
                                holdSpeedDragProgress = computeHoldDragProgress(
                                    deltaRightPx = deltaRightPx,
                                    anchorX = anchorX,
                                    viewportWidthPx = size.width.toFloat(),
                                    baseStepPx = baseStepPx,
                                    minStepPx = minStepPx,
                                    edgeMarginPx = edgeMarginPx
                                )
                                val nextIndex = computeHoldSpeedTierIndexWithHysteresis(
                                    deltaRightPx = deltaRightPx,
                                    currentIndex = currentTierIndex,
                                    anchorX = anchorX,
                                    viewportWidthPx = size.width.toFloat(),
                                    baseStepPx = baseStepPx,
                                    minStepPx = minStepPx,
                                    edgeMarginPx = edgeMarginPx
                                )
                                if (nextIndex != currentTierIndex) {
                                    currentTierIndex = nextIndex
                                    val newSpeed = HOLD_SPEED_TIERS[nextIndex]
                                    holdSpeedValue = newSpeed
                                    exoPlayer.playbackParameters = PlaybackParameters(newSpeed)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } finally {
                            isHoldSpeedActive = false
                            holdSpeedValue = HOLD_SPEED_TIERS[0]
                            holdSpeedDragProgress = 0f
                            exoPlayer.playbackParameters = PlaybackParameters(uiState.playbackSpeed)
                            if (tempUnpaused) {
                                exoPlayer.pause()
                            }
                        }
                    }
                }

                val runSwipeDragLoop: suspend androidx.compose.ui.input.pointer.AwaitPointerEventScope.(
                    pointerId: androidx.compose.ui.input.pointer.PointerId,
                    initialDownPos: Offset,
                    firstMovedPos: Offset
                ) -> Unit = { pointerId, initialDownPos, firstMovedPos ->
                    if (latestScreenLocked) {
                        showUnlockButton = true
                    } else if (latestEnableSwipeGestures) {
                        var activeDragMode: String? = null
                        var accX = firstMovedPos.x - initialDownPos.x
                        var accY = firstMovedPos.y - initialDownPos.y
                        var prevPos = firstMovedPos

                        fun applySwipeStep(pos: Offset, deltaX: Float, deltaY: Float) {
                            accX += deltaX
                            accY += deltaY
                            if (activeDragMode == null) {
                                val absX = abs(accX)
                                val absY = abs(accY)
                                val threshold = 16f
                                if (absX > threshold && absX > absY * 1.75f) {
                                    activeDragMode = "SEEK"
                                    dragGestureMode = "SEEK"
                                } else if (absY > threshold && absY > absX * 1.4f) {
                                    val isRightSide = pos.x > (size.width / 2f)
                                    activeDragMode = if (isRightSide) "VOL" else "BRIGHT"
                                    dragGestureMode = activeDragMode
                                }
                            }
                            when (activeDragMode) {
                                "VOL" -> {
                                    val delta = -deltaY / 450f
                                    val newVol = (uiState.volume + delta).coerceIn(0f, 1f)
                                    uiState = uiState.copy(volume = newVol)
                                    exoPlayer.volume = newVol
                                    audioManager?.let { am ->
                                        val targetIndex = (newVol * maxStreamVolume).toInt().coerceIn(0, maxStreamVolume)
                                        try {
                                            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetIndex, 0)
                                        } catch (e: Exception) {
                                            Log.w("ExoVideoPlayer", "Unable to adjust stream volume", e)
                                        }
                                    }
                                    gestureOverlayType = "VOLUME"
                                }
                                "BRIGHT" -> {
                                    val delta = -deltaY / 450f
                                    val newBrightness = (uiState.brightness + delta).coerceIn(0.05f, 1f)
                                    uiState = uiState.copy(brightness = newBrightness)
                                    (context as? Activity)?.let { act ->
                                        val lp = act.window.attributes
                                        lp.screenBrightness = newBrightness
                                        act.window.attributes = lp
                                    }
                                    gestureOverlayType = "BRIGHTNESS"
                                }
                                "SEEK" -> {
                                    if (uiState.isAntiCheatLocked) {
                                        triggerStrikeLockAlert("Seeking Anti-Cheat")
                                    } else {
                                        isSeekingForward = deltaX >= 0f
                                        val deltaMs = (deltaX * 120).toLong()
                                        val targetPos = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, uiState.durationMs)
                                        exoPlayer.seekTo(targetPos)
                                        smoothPositionMs = targetPos
                                        uiState = uiState.copy(currentPositionMs = targetPos)
                                        gestureOverlayType = "SEEK"
                                        seekPreviewText = "${if (deltaMs >= 0) "+" else ""}${deltaMs / 1000}s (${formatDuration(targetPos)})"
                                    }
                                }
                            }
                        }

                        try {
                            isDraggingGesture = true
                            dragGestureMode = null
                            dragAccumulatedX = accX
                            dragAccumulatedY = accY
                            uiState = uiState.copy(areControlsVisible = false)
                            applySwipeStep(firstMovedPos, 0f, 0f)

                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!ch.pressed) {
                                    ch.consume()
                                    break
                                }
                                val stepDelta = ch.position - prevPos
                                prevPos = ch.position
                                ch.consume()
                                applySwipeStep(ch.position, stepDelta.x, stepDelta.y)
                            }
                        } finally {
                            isDraggingGesture = false
                            dragGestureMode = null
                            gestureOverlayType = null
                        }
                    }
                }

                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = true)
                    var lastPos = firstDown.position
                    var movedPos: Offset? = null
                    var liftedEarly = false

                    withTimeoutOrNull(holdTimeoutMs) {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == firstDown.id } ?: break
                            if (!change.pressed) {
                                liftedEarly = true
                                change.consume()
                                break
                            }
                            lastPos = change.position
                            val dist = hypot(
                                change.position.x - firstDown.position.x,
                                change.position.y - firstDown.position.y
                            )
                            if (dist > viewConfiguration.touchSlop) {
                                movedPos = change.position
                                change.consume()
                                break
                            }
                        }
                    }

                    val initialMove = movedPos
                    when {
                        initialMove != null -> {
                            runSwipeDragLoop(firstDown.id, firstDown.position, initialMove)
                        }
                        !liftedEarly -> {
                            runHoldSpeedLoop(firstDown.id, lastPos.x)
                        }
                        else -> {
                            val doubleTapSlopPx = viewConfiguration.touchSlop * 6f
                            val secondDown = withTimeoutOrNull(viewConfiguration.doubleTapTimeoutMillis) {
                                awaitFirstDown(requireUnconsumed = true)
                            }
                            if (secondDown == null ||
                                hypot(
                                    secondDown.position.x - firstDown.position.x,
                                    secondDown.position.y - firstDown.position.y
                                ) > doubleTapSlopPx
                            ) {
                                if (latestScreenLocked) {
                                    showUnlockButton = true
                                } else {
                                    uiState = uiState.copy(areControlsVisible = !uiState.areControlsVisible)
                                }
                            } else {
                                var secondMovedPos: Offset? = null
                                var secondLifted = false
                                var secondLastPos = secondDown.position
                                withTimeoutOrNull(holdTimeoutMs) {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val ch = event.changes.firstOrNull { it.id == secondDown.id } ?: break
                                        if (!ch.pressed) {
                                            secondLifted = true
                                            ch.consume()
                                            break
                                        }
                                        secondLastPos = ch.position
                                        if (hypot(
                                                ch.position.x - secondDown.position.x,
                                                ch.position.y - secondDown.position.y
                                            ) > viewConfiguration.touchSlop
                                        ) {
                                            secondMovedPos = ch.position
                                            ch.consume()
                                            break
                                        }
                                    }
                                }
                                val secondMove = secondMovedPos
                                when {
                                    secondMove != null -> runSwipeDragLoop(
                                        secondDown.id,
                                        secondDown.position,
                                        secondMove
                                    )
                                    !secondLifted -> runHoldSpeedLoop(secondDown.id, secondLastPos.x)
                                    else -> handleDoubleTapAt(secondDown.position)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Modifier
        }

    Box(
        modifier = playerFrameModifier.then(fullScreenGestureModifier)
    ) {
        // =========================================================================
        // 5-MODE PURE CINEMA "BLACK BLUR" AMBIENT VIDEO GLOW FILL SYSTEM
        // =========================================================================

        if (!isCompactPip) {
            // LAYER 1 (Background): Hardware-accelerated Black Blur RenderEffect + Canvas
            BlackBlurAmbientBackdrop(
                isEnabled = persistentConfig.isAmbientGlowEnabled && (effectiveAmbientMode in unlockedAmbientModes),
                mode = effectiveAmbientMode,
                edgeSample = cinemaEdgeSample,
                isCroppedFullScreen = uiState.resizeMode == VideoResizeMode.CROP || isAutoCropBlackBars
            )
        }

        // LAYER 2 (Foreground): Persistent PlayerView shared seamlessly across Full-Screen & PiP
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (!isCompactPip && uiState.resizeMode != VideoResizeMode.CROP) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF040406).copy(alpha = 0.55f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color(0xFF040406).copy(alpha = 0.58f)
                                    )
                                )
                            )
                        }
                )
            }

            val shouldKeepScreenOn = (uiState.isPlaying || (uiState.isBuffering && exoPlayer.playWhenReady)) && !isInSystemPipMode
            AndroidView(
                factory = { ctx ->
                    val inflated = LayoutInflater.from(ctx).inflate(
                        R.layout.exo_texture_player_view,
                        null,
                        false
                    ) as PlayerView
                    inflated.apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = uiState.resizeMode.exoMode
                        keepScreenOn = shouldKeepScreenOn
                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        playerViewRef = this
                    }
                },
                update = { pv ->
                    if (pv.player !== exoPlayer) {
                        pv.player = exoPlayer
                    }
                    if (pv.keepScreenOn != shouldKeepScreenOn) {
                        pv.keepScreenOn = shouldKeepScreenOn
                    }
                    pv.resizeMode = when {
                        isMiniPipMode && !isInSystemPipMode -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        isInSystemPipMode -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        isAutoCropBlackBars -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        else -> uiState.resizeMode.exoMode
                    }
                },
                onRelease = { pv ->
                    pv.keepScreenOn = false
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
        // IN-APP FLOATING MINI-PIP COMPACT CONTROLS & LIVE PROGRESS
        if (isMiniPipMode && !isInSystemPipMode) {
            MiniPipControlsOverlay(
                isPlaying = uiState.isPlaying,
                positionMs = smoothPositionMs,
                durationMs = uiState.durationMs,
                controlsVisible = showMiniPipControls,
                isRtl = isRtlLayout,
                onTogglePlayPause = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    togglePlayPause()
                },
                onExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestOnExitMiniPip()
                },
                onClose = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    handleClose()
                },
                onTriggerSystemPip = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestOnTriggerSystemPip()
                }
            )
        }

        // SYNCED EXTERNAL SUBTITLE RENDERER (.srt / .vtt / .ass)
        if (!isCompactPip && externalSubtitleCues.isNotEmpty() && uiState.selectedSubtitle != "Off") {
            val adjustedSubMs = (smoothPositionMs - subtitleDelayOffsetMs).coerceAtLeast(0L)
            val activeCue = remember(externalSubtitleCues, adjustedSubMs) {
                SubtitleParser.findActiveCue(externalSubtitleCues, adjustedSubMs)
            }
            if (activeCue != null) {
                val subtitleBottomClearance by animateDpAsState(
                    targetValue = if (uiState.areControlsVisible && !uiState.isScreenLocked) 132.dp else 28.dp,
                    animationSpec = tween(220),
                    label = "external_subtitle_clearance"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            start = 24.dp,
                            end = 24.dp,
                            bottom = subtitleBottomClearance
                        )
                        .then(
                            if (subtitleStyle.bgEnabled) {
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xC8050811))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            } else {
                                Modifier
                            }
                        )
                        .testTag("external_subtitle_cue_overlay")
                ) {
                    Text(
                        text = activeCue.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color(subtitleStyle.textColorHex),
                            fontSize = subtitleStyle.fontSizeSp.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = (subtitleStyle.fontSizeSp * 1.32f).sp,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.85f),
                                offset = Offset(0f, 2f),
                                blurRadius = 6f
                            )
                        )
                    )
                }
            }
        }

        val xpNotice = activeWatchXpNotice
        if (xpNotice != null) {
            val xpTopOffset by animateDpAsState(
                targetValue = if (uiState.areControlsVisible && !uiState.isScreenLocked) 84.dp else 16.dp,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "xp_whisper_top_offset"
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .stableStatusBarsPadding()
                        .padding(end = 20.dp, top = xpTopOffset),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Text(
                        text = "+${VaultProgressionRegistry.formatXpNumber(xpNotice.xpAmount)} XP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.55f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 6f
                            )
                        ),
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = xpNoticeAlpha.value
                                translationY = xpNoticeOffsetY.value.dp.toPx()
                                scaleX = xpNoticeScale.value
                                scaleY = xpNoticeScale.value
                            }
                            .testTag("video_player_xp_gain_whisper")
                    )
                }
            }
        }

        // -------------------------------------------------------------------------
        // GESTURE OVERLAYS: Sleek Vertical Bars on Sides for Volume & Brightness
        // No central box for volume/brightness; only a minimal capsule for seek.
        // -------------------------------------------------------------------------
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            // Brightness Vertical Bar (Left edge)
            AnimatedVisibility(
                visible = gestureOverlayType == "BRIGHTNESS",
                enter = fadeIn(tween(160)) + slideInHorizontally { -it },
                exit = fadeOut(tween(220)) + slideOutHorizontally { -it },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(200.dp)
                        .glassContainer(
                            defaultRadiusDp = 22f,
                            fallbackBg = controlCapsuleBg,
                            fallbackBorder = BorderStroke(1.2.dp, WatchGoldRich.copy(alpha = 0.55f)),
                            tintColor = controlCapsuleBg,
                            accentColor = WatchGoldRich
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.BrightnessHigh,
                            contentDescription = "Brightness",
                            tint = controlAccent,
                            modifier = Modifier.size(20.dp)
                        )

                        // Vertical level indicator track
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .width(10.dp)
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(aura.progressTrack),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(uiState.brightness.coerceIn(0.05f, 1f))
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(WatchGoldBright, WatchGoldRich)
                                        )
                                    )
                            )
                        }

                        Text(
                            text = "${(uiState.brightness * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = controlText,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            // Volume Vertical Bar (Right edge)
            AnimatedVisibility(
                visible = gestureOverlayType == "VOLUME",
                enter = fadeIn(tween(160)) + slideInHorizontally { it },
                exit = fadeOut(tween(220)) + slideOutHorizontally { it },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(200.dp)
                        .glassContainer(
                            defaultRadiusDp = 22f,
                            fallbackBg = controlCapsuleBg,
                            fallbackBorder = BorderStroke(1.2.dp, controlAccent.copy(alpha = 0.65f)),
                            tintColor = controlCapsuleBg,
                            accentColor = controlAccent
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Volume",
                            tint = controlAccent,
                            modifier = Modifier.size(20.dp)
                        )

                        // Vertical level indicator track
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .width(10.dp)
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(aura.progressTrack),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(uiState.volume.coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(WatchGoldBright, WatchGoldRich)
                                        )
                                    )
                            )
                        }

                        Text(
                            text = "${(uiState.volume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = controlText,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            // Seek Capsule (Center of screen only for horizontal seek)
            AnimatedVisibility(
                visible = gestureOverlayType == "SEEK",
                enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.9f),
                exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Box(
                    modifier = Modifier.glassContainer(
                        defaultRadiusDp = 22f,
                        fallbackBg = controlCapsuleBg,
                        fallbackBorder = BorderStroke(1.2.dp, controlAccent.copy(alpha = 0.65f)),
                        tintColor = controlCapsuleBg,
                        accentColor = controlAccent
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSeekingForward) Icons.Default.FastForward else Icons.Default.FastRewind,
                            contentDescription = if (isSeekingForward) "Forward" else "Rewind",
                            tint = controlAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = seekPreviewText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = controlText
                            )
                        )
                    }
                }
            }
        }

        // -------------------------------------------------------------------------
        // PRESS-AND-HOLD 2X SPEED EDGE AURA & INTERACTIVE SPEED TIER CAPSULE HUD
        // -------------------------------------------------------------------------
        HoldSpeedEdgeAura(
            visible = isHoldSpeedActive,
            speed = holdSpeedValue,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = isHoldSpeedActive,
            enter = fadeIn(tween(150)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut(tween(170)) + scaleOut(targetScale = 0.90f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .padding(top = 14.dp, start = 16.dp, end = 16.dp)
        ) {
            HoldSpeedHudOverlay(
                speed = holdSpeedValue,
                dragProgress = holdSpeedDragProgress,
                isArabic = isRtlLayout
            )
        }

        // -------------------------------------------------------------------------
        // DIRECTIONAL WHITE EDGE GLOW (10s Rewind Left & Forward Right)
        // -------------------------------------------------------------------------
        DirectionalSeekEdgeGlowOverlay(
            direction = edgeGlowDirection,
            intensity = edgeGlowIntensity.value,
            modifier = Modifier.fillMaxSize()
        )

        // =========================================================================
        // CLEAN NON-OVERLAPPING ARCHITECTURE (Single Column with Arrangement.SpaceBetween)
        // =========================================================================
        AnimatedVisibility(
            visible = !isCompactPip && uiState.areControlsVisible && !uiState.isScreenLocked,
            enter = fadeIn(animationSpec = tween(280, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(350, easing = FastOutSlowInEasing)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (aura.isDark) {
                                listOf(
                                    Color(0xD90E0C0B),
                                    Color(0x330E0C0B),
                                    Color(0x220E0C0B),
                                    Color(0xEB0E0C0B)
                                )
                            } else {
                                listOf(
                                    Color(0x780E0C0B),
                                    Color(0x140E0C0B),
                                    Color(0x100E0C0B),
                                    Color(0x880E0C0B)
                                )
                            }
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .stableStatusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    // -------------------------------------------------------------
                    // TOP BAR: Clean Watch Glass Container
                    // Contains Back Arrow & Video Title, PiP & Quality Badge
                    // -------------------------------------------------------------
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .glassContainer(
                                defaultRadiusDp = 22f,
                                fallbackBg = controlCapsuleBg,
                                fallbackBorder = BorderStroke(1.dp, controlCapsuleBorder),
                                tintColor = controlCapsuleBg,
                                accentColor = controlAccent
                            )
                    ) {
                        val displayTitle = formatDisplayTitle(
                            mediaItem.titleArabic ?: mediaItem.title,
                            uiState.hideFileExtensions
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left Side: Back Button & Video Title
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            handleClose()
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("video_player_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = controlText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Column {
                                        Text(
                                            text = displayTitle,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = controlText,
                                                fontSize = 14.sp
                                            ),
                                            maxLines = 1,
                                            modifier = Modifier.basicMarquee()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Right Side: Minimize to PiP (when enabled) + Quality Badge
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val isTopPipEnabled = prefsRepo.isPipModeEnabled()
                                    if (isTopPipEnabled) {
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                latestOnEnterMiniPip()
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("video_player_top_pip_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PictureInPictureAlt,
                                                contentDescription = "Picture in Picture",
                                                tint = controlText,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }

                                    QualityBadgeChip(
                                        qualityText = mediaItem.qualityTag.ifBlank { "4K HDR" },
                                        accentColor = controlAccent,
                                        bgColor = aura.accentGoldBg
                                    )
                                }
                            }
                        }
                    }

                    // -------------------------------------------------------------
                    // BOTTOM BAR: Compact Unified Watch Frosted Surface with Default Classic Seekbar
                    // Progress Slider starts from Left and ends at Right
                    // -------------------------------------------------------------
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .glassContainer(
                                defaultRadiusDp = 22f,
                                fallbackBg = controlCapsuleBg,
                                fallbackBorder = BorderStroke(1.dp, controlCapsuleBorder),
                                tintColor = controlCapsuleBg,
                                accentColor = controlAccent
                            )
                    ) {
                        // Standard LTR Layout Direction: progress bar starts from Left and ends at Right
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                val displayMs = if (isDraggingSeekbar) scrubbedPositionMs else uiState.currentPositionMs
                                val progressRatioProvider: () -> Float = {
                                    val liveMs = if (isDraggingSeekbar) scrubbedPositionMs else smoothPositionMs
                                    if (uiState.durationMs > 0L) {
                                        (liveMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
                                    } else 0f
                                }

                                val displayedBookmarks = if (persistentConfig.showBookmarkMarkersOnSeekbar) bookmarks else emptyList()
                                val thicknessScale = persistentConfig.seekbarThickness.scaleFactor
                                val glowScale = persistentConfig.seekbarGlowIntensity.alphaMultiplier
                                val seekbarBoxHeight = (20f * thicknessScale).dp.coerceAtLeast(18.dp)

                                @Composable
                                fun SeekbarTrackView() {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(seekbarBoxHeight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val sliderProgress = progressRatioProvider()
                                        Slider(
                                            value = sliderProgress,
                                            enabled = !uiState.isAntiCheatLocked,
                                            onValueChange = { ratio ->
                                                if (!uiState.isAntiCheatLocked) {
                                                    controlInteractionNonce++
                                                    isDraggingSeekbar = true
                                                    val target = (ratio * uiState.durationMs).toLong().coerceIn(0L, uiState.durationMs)
                                                    scrubbedPositionMs = target
                                                    smoothPositionMs = target
                                                    if (persistentConfig.liveSeekPreview) {
                                                        exoPlayer.seekTo(target)
                                                    }
                                                }
                                            },
                                            onValueChangeFinished = {
                                                if (!uiState.isAntiCheatLocked) {
                                                    controlInteractionNonce++
                                                    exoPlayer.seekTo(scrubbedPositionMs)
                                                    smoothPositionMs = scrubbedPositionMs
                                                    uiState = uiState.copy(currentPositionMs = scrubbedPositionMs)
                                                    isDraggingSeekbar = false
                                                    prefsRepo.saveVideoProgress(
                                                        id = mediaItem.id,
                                                        uri = mediaItem.uriString,
                                                        title = mediaItem.title,
                                                        durationMs = uiState.durationMs,
                                                        positionMs = scrubbedPositionMs,
                                                        thumbnailRes = mediaItem.posterRes
                                                    )
                                                }
                                            },
                                            colors = SliderDefaults.colors(
                                                thumbColor = if (uiState.isAntiCheatLocked) aura.textTertiary else controlAccent,
                                                activeTrackColor = if (uiState.isAntiCheatLocked) aura.textTertiary else controlAccent,
                                                inactiveTrackColor = aura.progressTrack,
                                                disabledThumbColor = aura.textTertiary,
                                                disabledActiveTrackColor = aura.progressTrack
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(seekbarBoxHeight)
                                                .testTag("video_player_progress_slider")
                                        )

                                        // Interactive Bookmark Dots along seekbar track
                                        if (uiState.durationMs > 0L && displayedBookmarks.isNotEmpty()) {
                                            Canvas(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp)
                                                    .height(seekbarBoxHeight)
                                            ) {
                                                val trackWidth = size.width
                                                val centerY = size.height / 2f
                                                displayedBookmarks.forEach { bmMs ->
                                                    val bmRatio = (bmMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
                                                    val x = bmRatio * trackWidth
                                                    drawCircle(
                                                        color = WatchGoldRich.copy(alpha = (0.55f * glowScale).coerceIn(0.2f, 0.9f)),
                                                        radius = 5.5.dp.toPx() * thicknessScale,
                                                        center = Offset(x, centerY)
                                                    )
                                                    drawCircle(
                                                        color = WatchGoldBright,
                                                        radius = 3.dp.toPx() * thicknessScale,
                                                        center = Offset(x, centerY)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Reversed Timestamps Row (RTL Mirrored)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatDuration(displayMs),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = controlText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )

                                    // Dynamic Animated Anti-Cheat Status & Goal Celebration
                                    AnimatedVisibility(
                                        visible = uiState.isAntiCheatLocked || showGoalCelebrationBanner,
                                        enter = fadeIn(tween(300)) + scaleIn(),
                                        exit = fadeOut(tween(600)) + scaleOut(targetScale = 0.7f)
                                    ) {
                                        if (showGoalCelebrationBanner) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Goal Achieved",
                                                    tint = controlAccent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "تم تحقيق الهدف اليومي! فك قفل التمرير",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = controlAccent,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        } else if (uiState.isAntiCheatLocked) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    triggerStrikeLockAlert("Seeking Anti-Cheat")
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = WatchGoldWarning,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Anti-Cheat Active (Seek Locked)",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = WatchGoldWarning,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    if (!uiState.isAntiCheatLocked && !showGoalCelebrationBanner) {
                                        Text(
                                            text = if (isRtlLayout) "اضغط مطولاً: 2x • سحب يميناً للسرعة" else "Hold: 2x • Drag right for speed",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .padding(horizontal = 8.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = controlMutedText,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    Text(
                                        text = formatDuration(uiState.durationMs),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = controlMutedText,
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }

                                @Composable
                                fun BottomActionsRowView() {
                                    val pillCorner = glassConfig.resolvedCornerDp(9f, 6f, 16f)
                                    val nextInPlaylist = remember(playlist, mediaItem.id, mediaItem.uriString) {
                                        if (playlist.size <= 1) null
                                        else {
                                            val curIdx = playlist.indexOfFirst {
                                                it.id == mediaItem.id ||
                                                    (!mediaItem.uriString.isNullOrBlank() && it.uriString == mediaItem.uriString)
                                            }
                                            if (curIdx >= 0) playlist[(curIdx + 1) % playlist.size] else playlist.firstOrNull()
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left Cluster: Compact Speed Chip + Next + Up Next Playlist
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 38.dp)
                                                    .glassContainer(
                                                        defaultRadiusDp = pillCorner,
                                                        fallbackBg = if (showSpeedPopover) aura.accentGoldBg else controlPillBg,
                                                        fallbackBorder = BorderStroke(
                                                            1.dp,
                                                            if (showSpeedPopover || uiState.playbackSpeed != 1.0f) controlAccent else controlPillBorder
                                                        ),
                                                        tintColor = if (showSpeedPopover) aura.accentGoldBg else controlPillBg,
                                                        accentColor = if (showSpeedPopover || uiState.playbackSpeed != 1.0f) controlAccent else null
                                                    )
                                                    .clip(RoundedCornerShape(pillCorner.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        controlInteractionNonce++
                                                        showSpeedPopover = !showSpeedPopover
                                                    }
                                                    .testTag("video_player_speed_chip"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Speed,
                                                        contentDescription = "Playback Speed",
                                                        tint = controlAccent,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "${uiState.playbackSpeed}x",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = controlText,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            fontFeatureSettings = "tnum"
                                                        )
                                                    )
                                                }
                                            }

                                            if (playlist.size > 1) {
                                                Box(
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 38.dp)
                                                        .glassContainer(
                                                            defaultRadiusDp = pillCorner,
                                                            fallbackBg = controlPillBg,
                                                            fallbackBorder = BorderStroke(1.dp, controlPillBorder),
                                                            tintColor = controlPillBg,
                                                            accentColor = controlAccent
                                                        )
                                                        .clip(RoundedCornerShape(pillCorner.dp))
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            controlInteractionNonce++
                                                            showSpeedPopover = false
                                                            showPlaylistDrawer = true
                                                        }
                                                        .testTag("video_player_playlist_button"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.FolderOpen,
                                                            contentDescription = "Up Next Queue",
                                                            tint = controlText,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = if (isRtlLayout) "القائمة (${playlist.size})" else "Queue (${playlist.size})",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = controlText,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.5.sp,
                                                                fontFeatureSettings = "tnum"
                                                            ),
                                                            maxLines = 1
                                                        )
                                                    }
                                                }

                                                if (nextInPlaylist != null) {
                                                    IconButton(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            controlInteractionNonce++
                                                            switchMediaInPlaylist(nextInPlaylist)
                                                        },
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .testTag("video_player_next_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.SkipNext,
                                                            contentDescription = "Next Video",
                                                            tint = controlAccent,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Right Cluster: Rotate + Audio/Subtitle + PiP actions
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 38.dp)
                                                    .glassContainer(
                                                        defaultRadiusDp = pillCorner,
                                                        fallbackBg = aura.accentGoldBg,
                                                        fallbackBorder = BorderStroke(1.dp, controlAccent.copy(alpha = 0.6f)),
                                                        tintColor = aura.accentGoldBg,
                                                        accentColor = controlAccent
                                                    )
                                                    .clip(RoundedCornerShape(pillCorner.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        controlInteractionNonce++
                                                        val act = context as? Activity
                                                        val targetOrientation = if (isLandscape) {
                                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                                        } else {
                                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                                        }
                                                        act?.requestedOrientation = targetOrientation
                                                    }
                                                    .testTag("video_player_rotate_frame_button"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ScreenRotation,
                                                        contentDescription = if (isLandscape) "Switch to Portrait" else "Switch to Landscape",
                                                        tint = controlAccent,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = if (isRtlLayout) "تدوير" else "Rotate",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = controlAccent,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    showSpeedPopover = false
                                                    showAudioSubtitleSheet = true
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("audio_subtitles_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Subtitles,
                                                    contentDescription = "Audio and Subtitles",
                                                    tint = controlAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            val isPipEnabledInSettings = prefsRepo.isPipModeEnabled()
                                            if (isPipEnabledInSettings) {
                                                IconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        latestOnEnterMiniPip()
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("pip_trigger_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PictureInPicture,
                                                        contentDescription = "Picture in Picture",
                                                        tint = controlAccent,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Live Scrubbing Thumbnail Frame Preview above Bottom Seekbar
                                AnimatedVisibility(
                                    visible = isDraggingSeekbar && !uiState.isAntiCheatLocked,
                                    enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.92f),
                                    exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f)
                                ) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                    ) {
                                        val bubbleW = 148.dp
                                        val ratio = if (uiState.durationMs > 0L) {
                                            (scrubbedPositionMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
                                        } else 0f
                                        val offsetX = ((maxWidth - bubbleW) * ratio).coerceAtLeast(0.dp)
                                        val nearBookmark = bookmarks.any { kotlin.math.abs(it - scrubbedPositionMs) < 3500L }

                                        Box(
                                            modifier = Modifier
                                                .offset(x = offsetX)
                                                .width(bubbleW)
                                                .glassContainer(
                                                    defaultRadiusDp = 12f,
                                                    fallbackBg = controlCapsuleBg,
                                                    fallbackBorder = BorderStroke(
                                                        1.2.dp,
                                                        if (nearBookmark) WatchGoldRich else controlAccent.copy(alpha = 0.7f)
                                                    ),
                                                    tintColor = controlCapsuleBg,
                                                    accentColor = if (nearBookmark) WatchGoldRich else controlAccent
                                                )
                                                .clip(RoundedCornerShape(12.dp))
                                                .testTag("live_frame_scrubber_preview")
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(4.dp)
                                            ) {
                                                val bmp = scrubbedFrameBitmap
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(78.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF0E0C0B)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (bmp != null && !bmp.isRecycled) {
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = "Frame preview",
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.PlayArrow,
                                                            contentDescription = null,
                                                            tint = WatchGoldBright.copy(alpha = 0.55f),
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    if (nearBookmark) {
                                                        Icon(
                                                            imageVector = Icons.Default.BookmarkBorder,
                                                            contentDescription = null,
                                                            tint = controlAccent,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = formatDuration(scrubbedPositionMs),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (nearBookmark) controlAccent else controlText,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 11.sp,
                                                            fontFeatureSettings = "tnum"
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Floating Speed Selector Strip Popover
                                AnimatedVisibility(
                                    visible = showSpeedPopover && !isDraggingSeekbar,
                                    enter = fadeIn(tween(140)) + slideInVertically { it / 3 },
                                    exit = fadeOut(tween(120)) + slideOutVertically { it / 3 }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                            .glassContainer(
                                                defaultRadiusDp = 14f,
                                                fallbackBg = controlCapsuleBg,
                                                fallbackBorder = BorderStroke(1.dp, controlAccent.copy(alpha = 0.45f)),
                                                tintColor = controlCapsuleBg,
                                                accentColor = controlAccent
                                            )
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                                            val isSelected = uiState.playbackSpeed == speed
                                            val speedCorner = glassConfig.resolvedCornerDp(8f, 6f, 14f)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 34.dp)
                                                    .glassContainer(
                                                        defaultRadiusDp = speedCorner,
                                                        fallbackBg = if (isSelected) controlAccent else controlPillBg,
                                                        fallbackBorder = BorderStroke(
                                                            1.dp,
                                                            if (isSelected) controlAccent else controlPillBorder
                                                        ),
                                                        tintColor = if (isSelected) controlAccent else controlPillBg,
                                                        accentColor = if (isSelected) controlAccent else null
                                                    )
                                                    .clip(RoundedCornerShape(speedCorner.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        controlInteractionNonce++
                                                        uiState = uiState.copy(playbackSpeed = speed)
                                                        exoPlayer.playbackParameters = PlaybackParameters(speed)
                                                        playerAmbientViewModel.setPlaybackSpeed(speed)
                                                        showSpeedPopover = false
                                                    }
                                                    .testTag("speed_option_${speed}x"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${speed}x",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (isSelected) controlOnAccentInk else controlText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        fontFeatureSettings = "tnum"
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                if (persistentConfig.seekbarBelowControls) {
                                    BottomActionsRowView()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SeekbarTrackView()
                                } else {
                                    SeekbarTrackView()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BottomActionsRowView()
                                }
                            }
                        }
                    }
                }

                // -------------------------------------------------------------
                // EXACT GEOMETRIC CENTER CONTROLS:
                // Rewind 10s on LEFT, Main Play/Pause in CENTER, Forward 10s on RIGHT
                // Anchored to Alignment.Center of the full-screen Box in both Portrait & Landscape
                // -------------------------------------------------------------
                val isAnyDragActive = isDraggingGesture || isDraggingSeekbar || gestureOverlayType != null || isHoldSpeedActive
                if (!isAnyDragActive) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (uiState.isAntiCheatLocked) {
                                        triggerStrikeLockAlert("Seeking Anti-Cheat")
                                    } else {
                                        controlInteractionNonce++
                                        val skipSeconds = persistentConfig.doubleTapSeekSeconds.coerceIn(5, 30)
                                        val skipMs = skipSeconds * 1000L
                                        val target = (exoPlayer.currentPosition - skipMs).coerceAtLeast(0L)
                                        exoPlayer.seekTo(target)
                                        smoothPositionMs = target
                                        uiState = uiState.copy(currentPositionMs = target)
                                        triggerDirectionalEdgeGlow(direction = -1)
                                    }
                                },
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(controlCapsuleBg, CircleShape)
                                    .border(1.dp, controlCapsuleBorder, CircleShape)
                                    .testTag("video_player_rewind_10s_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay10,
                                    contentDescription = "Rewind 10s (Left)",
                                    tint = if (uiState.isAntiCheatLocked) aura.textTertiary else controlText,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .glassContainer(
                                        isCircle = true,
                                        fallbackBg = controlCapsuleBg,
                                        fallbackBorder = BorderStroke(
                                            width = 1.4.dp,
                                            brush = Brush.linearGradient(
                                                listOf(
                                                    controlAccent.copy(alpha = 0.90f),
                                                    WatchGoldRich.copy(alpha = 0.75f)
                                                )
                                            )
                                        ),
                                        tintColor = controlCapsuleBg,
                                        accentColor = controlAccent
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        controlInteractionNonce++
                                        togglePlayPause()
                                    }
                                    .testTag("video_player_play_pause_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                    tint = controlText,
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (uiState.isAntiCheatLocked) {
                                        triggerStrikeLockAlert("Seeking Anti-Cheat")
                                    } else {
                                        controlInteractionNonce++
                                        val skipSeconds = persistentConfig.doubleTapSeekSeconds.coerceIn(5, 30)
                                        val skipMs = skipSeconds * 1000L
                                        val target = (exoPlayer.currentPosition + skipMs).coerceAtMost(uiState.durationMs)
                                        exoPlayer.seekTo(target)
                                        smoothPositionMs = target
                                        uiState = uiState.copy(currentPositionMs = target)
                                        triggerDirectionalEdgeGlow(direction = 1)
                                    }
                                },
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(controlCapsuleBg, CircleShape)
                                    .border(1.dp, controlCapsuleBorder, CircleShape)
                                    .testTag("video_player_forward_10s_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Forward10,
                                    contentDescription = "Forward 10s (Right)",
                                    tint = if (uiState.isAntiCheatLocked) aura.textTertiary else controlText,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                // -------------------------------------------------------------
                // SETTINGS & TOOLS CAPSULE:
                // Portrait -> vertical bar expanding top-to-bottom on physical LEFT
                // Landscape -> horizontal bar expanding LEFT-TO-RIGHT (الى اليمين)
                // -------------------------------------------------------------
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val currentProgress = toolbarCollapseProgress.value
                        val animateIndicator = uiState.areControlsVisible &&
                            powerSave.isAppInForeground &&
                            !powerSave.isUltraBatterySaverActive
                        val (bounceOffset, glowAnim) = if (animateIndicator) {
                            val infiniteTransition = rememberInfiniteTransition(label = "indicator")
                            val bounce by infiniteTransition.animateFloat(
                                initialValue = -5f,
                                targetValue = 5f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(500, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "bounce"
                            )
                            val glow by infiniteTransition.animateFloat(
                                initialValue = 0.45f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(500, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "glow"
                            )
                            bounce to glow
                        } else {
                            0f to 0.72f
                        }

                        @Composable
                        fun ToolbarActionButtons() {
                            // 1. Settings (الاعدادات)
                            SettingsGearButton(
                                tintColor = controlText,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controlInteractionNonce++
                                    showSettingsSheet = true
                                }
                            )

                            // 2. Smart Bookmark Quick Add (Moved into Rotate button's slot)
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controlInteractionNonce++
                                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                    val dur = exoPlayer.duration.coerceAtLeast(uiState.durationMs).coerceAtLeast(0L)
                                    playerAmbientViewModel.addBookmark(
                                        videoId = mediaItem.id,
                                        uriString = mediaItem.uriString,
                                        videoTitle = formatDisplayTitle(mediaItem.title, uiState.hideFileExtensions),
                                        timestampMs = pos,
                                        durationMs = dur,
                                        thumbnailRes = mediaItem.posterRes
                                    ) {}
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quick_add_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = controlAccent,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            // 3. Aspect Ratio / Format (زر تنسيق الفيديو)
                            AspectRatioButton(
                                resizeMode = uiState.resizeMode,
                                tintColor = controlAccent,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controlInteractionNonce++
                                    val nextMode = when (uiState.resizeMode) {
                                        VideoResizeMode.FIT -> VideoResizeMode.CROP
                                        VideoResizeMode.CROP -> VideoResizeMode.STRETCH
                                        VideoResizeMode.STRETCH -> VideoResizeMode.FIT
                                    }
                                    uiState = uiState.copy(resizeMode = nextMode)
                                    playerViewRef?.resizeMode = if (isAutoCropBlackBars) {
                                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    } else {
                                        nextMode.exoMode
                                    }
                                    playerAmbientViewModel.setResizeModeName(nextMode.name)
                                }
                            )

                            // 4. Ambient Video Glow Fill (زر أوضاع التمويه الأسود 5 Black Blur Modes)
                            AmbientGlowToggleChip(
                                isEnabled = persistentConfig.isAmbientGlowEnabled,
                                activeTint = controlText,
                                inactiveTint = controlMutedText,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controlInteractionNonce++
                                    showAmbientModePicker = !showAmbientModePicker
                                }
                            )

                            // 5. Screen Lock + Pin to Screen (زر قفل وتثبيت شاشة العرض)
                            ScreenLockButton(
                                isLocked = uiState.isScreenLocked,
                                activeTint = WatchGoldWarning,
                                inactiveTint = controlText,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val newLock = !uiState.isScreenLocked
                                    uiState = uiState.copy(
                                        isScreenLocked = newLock,
                                        areControlsVisible = false
                                    )
                                    if (newLock) {
                                        showSettingsSheet = false
                                        showAudioSubtitleSheet = false
                                        showAmbientModePicker = false
                                        showUnlockButton = true
                                        context.findHostActivity()?.enterScreenPinning()
                                    } else {
                                        showUnlockButton = false
                                        context.findHostActivity()?.exitScreenPinning()
                                    }
                                }
                            )

                            // 6. Cinematic Frame Snapshot (زر التقاط لقطة سينمائية بدون إطار)
                            IconButton(
                                onClick = {
                                    controlInteractionNonce++
                                    takeFrameSnapshot()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("video_player_camera_snapshot_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Capture Snapshot",
                                    tint = controlAccent,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        if (isLandscape) {
                            // Landscape: Watch frosted toolbar expanding LEFT -> RIGHT
                            val containerWidth = (340.dp - (280.dp * currentProgress))
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .stableStatusBarsPadding()
                                    .padding(start = 16.dp, top = 86.dp)
                                    .width(containerWidth)
                                    .height(54.dp)
                                    .clipToBounds()
                                    .pointerInput(isLeftToolbarCollapsed) {
                                        var dragDeltaX = 0f
                                        detectHorizontalDragGestures(
                                            onDragStart = {
                                                dragDeltaX = 0f
                                                controlInteractionNonce++
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            onDragEnd = {
                                                scope.launch {
                                                    val collapsedTarget: Boolean
                                                    if (dragDeltaX > 18f) {
                                                        toolbarCollapseProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = false
                                                    } else if (dragDeltaX < -18f) {
                                                        toolbarCollapseProgress.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = true
                                                    } else {
                                                        val target = if (toolbarCollapseProgress.value > 0.45f) 1f else 0f
                                                        toolbarCollapseProgress.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = (target == 1f)
                                                    }
                                                    isLeftToolbarCollapsed = collapsedTarget
                                                    playerAmbientViewModel.setToolbarCollapsed(collapsedTarget)
                                                }
                                            },
                                            onDragCancel = {
                                                scope.launch {
                                                    val target = if (isLeftToolbarCollapsed) 1f else 0f
                                                    toolbarCollapseProgress.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                                                }
                                            },
                                            onHorizontalDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDeltaX += dragAmount
                                                scope.launch {
                                                    val delta = -dragAmount / 280f
                                                    val newProgress = (toolbarCollapseProgress.value + delta).coerceIn(0f, 1f)
                                                    toolbarCollapseProgress.snapTo(newProgress)
                                                    isLeftToolbarCollapsed = newProgress > 0.5f
                                                }
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(24.dp),
                                color = controlCapsuleBg,
                                border = BorderStroke(1.dp, controlCapsuleBorder),
                                shadowElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .height(54.dp)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ToolbarActionButtons()
                                }
                            }

                            // Horizontal Expand/Collapse Arrow Indicator
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .stableStatusBarsPadding()
                                    .padding(start = 16.dp + containerWidth + 4.dp, top = 89.dp)
                                    .graphicsLayer {
                                        translationX = bounceOffset
                                    }
                                    .clickable {
                                        scope.launch {
                                            controlInteractionNonce++
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val nextCollapsed = !isLeftToolbarCollapsed
                                            toolbarCollapseProgress.animateTo(
                                                if (nextCollapsed) 1f else 0f,
                                                spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                            isLeftToolbarCollapsed = nextCollapsed
                                            playerAmbientViewModel.setToolbarCollapsed(nextCollapsed)
                                        }
                                    }
                                    .testTag("left_toolbar_finger_indicator"),
                                shape = CircleShape,
                                color = controlCapsuleBg,
                                border = BorderStroke(1.dp, controlCapsuleBorder),
                                shadowElevation = 0.dp
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isLeftToolbarCollapsed) {
                                            Icons.AutoMirrored.Filled.KeyboardArrowRight
                                        } else {
                                            Icons.AutoMirrored.Filled.KeyboardArrowLeft
                                        },
                                        contentDescription = if (isLeftToolbarCollapsed) "Expand settings to right" else "Collapse settings to left",
                                        tint = controlAccent.copy(alpha = glowAnim),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        } else {
                            // Portrait: Watch frosted vertical bar expanding TOP -> BOTTOM on physical LEFT
                            val containerHeight = (340.dp - (280.dp * currentProgress))
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .stableStatusBarsPadding()
                                    .padding(start = 14.dp, top = 86.dp)
                                    .width(58.dp)
                                    .height(containerHeight)
                                    .clipToBounds()
                                    .pointerInput(isLeftToolbarCollapsed) {
                                        var dragDeltaY = 0f
                                        detectDragGestures(
                                            onDragStart = {
                                                dragDeltaY = 0f
                                                controlInteractionNonce++
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            onDragEnd = {
                                                scope.launch {
                                                    val collapsedTarget: Boolean
                                                    if (dragDeltaY < -18f) {
                                                        toolbarCollapseProgress.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = true
                                                    } else if (dragDeltaY > 18f) {
                                                        toolbarCollapseProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = false
                                                    } else {
                                                        val target = if (toolbarCollapseProgress.value > 0.45f) 1f else 0f
                                                        toolbarCollapseProgress.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                                                        collapsedTarget = (target == 1f)
                                                    }
                                                    isLeftToolbarCollapsed = collapsedTarget
                                                    playerAmbientViewModel.setToolbarCollapsed(collapsedTarget)
                                                }
                                            },
                                            onDragCancel = {
                                                scope.launch {
                                                    val target = if (isLeftToolbarCollapsed) 1f else 0f
                                                    toolbarCollapseProgress.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                                                }
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDeltaY += dragAmount.y
                                                scope.launch {
                                                    val delta = -dragAmount.y / 280f
                                                    val newProgress = (toolbarCollapseProgress.value + delta).coerceIn(0f, 1f)
                                                    toolbarCollapseProgress.snapTo(newProgress)
                                                    isLeftToolbarCollapsed = newProgress > 0.5f
                                                }
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(24.dp),
                                color = controlCapsuleBg,
                                border = BorderStroke(1.dp, controlCapsuleBorder),
                                shadowElevation = 0.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ToolbarActionButtons()
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .stableStatusBarsPadding()
                                    .padding(start = 19.dp, top = 86.dp + containerHeight + 4.dp)
                                    .graphicsLayer {
                                        translationY = bounceOffset
                                    }
                                    .clickable {
                                        scope.launch {
                                            controlInteractionNonce++
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val nextCollapsed = !isLeftToolbarCollapsed
                                            toolbarCollapseProgress.animateTo(
                                                if (nextCollapsed) 1f else 0f,
                                                spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                            isLeftToolbarCollapsed = nextCollapsed
                                            playerAmbientViewModel.setToolbarCollapsed(nextCollapsed)
                                        }
                                    }
                                    .testTag("left_toolbar_finger_indicator"),
                                shape = CircleShape,
                                color = controlCapsuleBg,
                                border = BorderStroke(1.dp, controlCapsuleBorder),
                                shadowElevation = 0.dp
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isLeftToolbarCollapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                        contentDescription = if (isLeftToolbarCollapsed) "Swipe down to expand" else "Swipe up to collapse",
                                        tint = controlAccent.copy(alpha = glowAnim),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // FLOATING SCREEN UNLOCK BUTTON (Elevated higher to completely avoid bottom seekbar/scrubber)
        // =========================================================================
        AnimatedVisibility(
            visible = uiState.isScreenLocked && showUnlockButton,
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 145.dp) // Elevated safely away from gesture scrubbing zone
        ) {
            Box(
                modifier = Modifier
                    .glassContainer(
                        isCircle = true,
                        fallbackBg = controlCapsuleBg,
                        fallbackBorder = BorderStroke(
                            1.6.dp,
                            Brush.horizontalGradient(
                                listOf(WatchGoldRich, controlAccent, WatchGoldRich)
                            )
                        ),
                        tintColor = if (aura.isDark) WatchObsidianInk else Color(0xFFF6F1E9),
                        accentColor = controlAccent
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        uiState = uiState.copy(isScreenLocked = false, areControlsVisible = true)
                        showUnlockButton = false
                        context.findHostActivity()?.exitScreenPinning()
                    }
                    .testTag("video_player_floating_unlock_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Unlock",
                        tint = WatchGoldRich,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isRtlLayout) "الشاشة مقفلة ومثبتة • انقر لفك القفل" else "Screen pinned • Tap to unlock",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = controlText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }

        // =========================================================================
        // DYNAMIC STRIKE LOCK POPUP BANNER (Liquid Glass Backdrop & Glowing Border)
        // =========================================================================
        AnimatedVisibility(
            visible = showStrikeLockPopup,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassContainer(
                        defaultRadiusDp = 20f,
                        fallbackBg = aura.dialogBg,
                        fallbackBorder = BorderStroke(
                            1.4.dp,
                            Brush.horizontalGradient(
                                listOf(WatchGoldRich, controlAccent, aura.accentDanger)
                            )
                        ),
                        tintColor = if (aura.isDark) WatchObsidianInk else Color(0xFFF6F1E9),
                        accentColor = WatchGoldRich
                    )
                    .clickable { showStrikeLockPopup = false }
                    .testTag("strike_lock_alert_popup")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(aura.accentGoldBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = WatchGoldRich,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نظام حماية السلسلة (مؤقت)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strikeLockPopupMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.textSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // =========================================================================
        // SETTINGS BOTTOM SHEET (Hide Extensions Toggle, Ambient Glow, Strike Features)
        // =========================================================================
        if (showSettingsSheet) {
            GlassModalBottomSheet(
                onDismissRequest = { showSettingsSheet = false },
                accentColor = aura.accentGold,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Player Settings & Preferences",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = aura.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. Hide File Extensions Toggle (CRITICAL REQUIREMENT)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (uiState.hideFileExtensions) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Hide File Extensions (إخفاء الامتداد)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (uiState.hideFileExtensions) "Titles display clean without .mp4, .mkv" else "Show full filenames with extensions",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = aura.textSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Switch(
                            checked = uiState.hideFileExtensions,
                            onCheckedChange = { isChecked ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                uiState = uiState.copy(hideFileExtensions = isChecked)
                                prefsRepo.saveHideFileExtensions(isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = controlOnAccentInk,
                                checkedTrackColor = aura.accentGold,
                                uncheckedThumbColor = aura.textTertiary,
                                uncheckedTrackColor = aura.progressTrack
                            ),
                            modifier = Modifier.testTag("hide_file_extensions_switch")
                        )
                    }

                    // 2. Ambient Video Glow Fill (10 Pure-Cinema & Fade Modes synced with Store)
                    AmbientBlackBlurSettingsSection(
                        isEnabled = persistentConfig.isAmbientGlowEnabled,
                        selectedMode = effectiveAmbientMode,
                        isArabic = isRtlLayout,
                        unlockedModes = unlockedAmbientModes,
                        onToggleEnabled = { isChecked ->
                            uiState = uiState.copy(isAmbientGlowEnabled = isChecked)
                            playerAmbientViewModel.setAmbientGlowEnabled(isChecked)
                        },
                        onSelectMode = { mode ->
                            uiState = uiState.copy(isAmbientGlowEnabled = true)
                            playerAmbientViewModel.selectBlackBlurMode(mode)
                        },
                        onLockedModeAttempt = { _ -> }
                    )

                    // 2b. Auto-Crop Black Bars (Shader / Aspect ratio border crop)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Crop,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Auto-Crop Black Bars (قص الحواف السوداء)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (isAutoCropBlackBars) "Enabled: Ultra-wide zoom crops borders" else "Disabled: Native aspect ratio",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = aura.textSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Switch(
                            checked = isAutoCropBlackBars,
                            onCheckedChange = { isChecked ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isAutoCropBlackBars = isChecked
                                playerViewRef?.resizeMode = if (isChecked) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else uiState.resizeMode.exoMode
                                playerAmbientViewModel.setAutoCropBlackBars(isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = controlOnAccentInk,
                                checkedTrackColor = aura.accentGold,
                                uncheckedThumbColor = aura.textTertiary,
                                uncheckedTrackColor = aura.progressTrack
                            ),
                            modifier = Modifier.testTag("auto_crop_black_bars_switch")
                        )
                    }

                    // 2c. Seekbar Below Bottom Control Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isRtlLayout) "شريط التقدم أسفل الأزرار" else "Seekbar Below Controls",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (isRtlLayout) "نقل شريط التمرير أسفل أزرار التحكم السفلية" else "Display timeline seekbar below bottom control buttons",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = aura.textSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Switch(
                            checked = persistentConfig.seekbarBelowControls,
                            onCheckedChange = { isChecked ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                playerAmbientViewModel.setSeekbarBelowControls(isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = controlOnAccentInk,
                                checkedTrackColor = aura.accentGold,
                                uncheckedThumbColor = aura.textTertiary,
                                uncheckedTrackColor = aura.progressTrack
                            ),
                            modifier = Modifier.testTag("seekbar_below_controls_switch")
                        )
                    }

                    // 3. Background Play (Unlocks via Aura Pulse Premium)
                    val isBackgroundPlayLocked = !isPremiumActivated
                    PlayerSettingItem(
                        icon = Icons.Default.GraphicEq,
                        title = "Background Audio Playback (التشغيل في الخلفية)",
                        subtitle = when {
                            isBackgroundPlayLocked -> "مغلق: يفتح عبر Aura Pulse Premium"
                            isBackgroundPlayActive -> "مفعل بـ Aura Pulse Premium (يعمل مع إغلاق الشاشة)"
                            else -> "مفتوح بـ Aura Pulse Premium • اضغط للتفعيل"
                        },
                        badge = when {
                            isBackgroundPlayLocked -> "PREMIUM"
                            isBackgroundPlayActive -> "ACTIVE ✓"
                            else -> "UNLOCKED"
                        },
                        isLocked = isBackgroundPlayLocked,
                        onLockedClick = { triggerPremiumFeatureLock("التشغيل في الخلفية (Background Play)") },
                        onUnlockedClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = !isBackgroundPlayActive
                            isBackgroundPlayActive = next
                            streakViewModel?.setBackgroundPlayEnabled(next) ?: prefsRepo.setBackgroundPlayEnabled(next)
                        }
                    )

                    // 4. Offline Sharing (Unlocks via Aura Pulse Premium)
                    val isSharingLocked = !isPremiumActivated
                    PlayerSettingItem(
                        icon = Icons.Default.Share,
                        title = "High-Speed Offline Sharing (مشاركة الفيديو)",
                        subtitle = if (isSharingLocked) "مغلق: يفتح عبر Aura Pulse Premium" else "مفتوح بـ Aura Pulse Premium • اضغط لمشاركة الفيديو",
                        badge = if (isSharingLocked) "PREMIUM" else "SHARE",
                        isLocked = isSharingLocked,
                        onLockedClick = { triggerPremiumFeatureLock("مشاركة الفيديو السريعة (Offline Sharing)") },
                        onUnlockedClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            runCatching {
                                val shareUri = LocalMediaScanner.resolveShareableUri(context, mediaItem.uriString)
                                    if (shareUri != null) {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/*"
                                            putExtra(Intent.EXTRA_STREAM, shareUri)
                                            putExtra(Intent.EXTRA_SUBJECT, mediaItem.title)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, mediaItem.title))
                                    }
                            }
                        }
                    )

                    // 5. Hardware Acceleration
                    PlayerSettingItem(
                        icon = Icons.Default.GraphicEq,
                        title = "Hardware Acceleration",
                        subtitle = "GPU HW+ Decoder Active (120 FPS)",
                        badge = "ENABLED"
                    )

                    // 6. Display Mode
                    PlayerSettingItem(
                        icon = Icons.Default.AspectRatio,
                        title = "Display Mode",
                        subtitle = "Current: ${uiState.resizeMode.title}",
                        badge = uiState.resizeMode.name
                    )

                    // 7. Playback Speed
                    PlayerSettingItem(
                        icon = Icons.Default.Speed,
                        title = "Playback Speed",
                        subtitle = "${uiState.playbackSpeed}x Normal",
                        badge = "${uiState.playbackSpeed}x"
                    )

                    // 8. Video Frame Rotation
                    PlayerSettingItem(
                        icon = Icons.Default.Rotate90DegreesCw,
                        title = "Video Frame Rotation",
                        subtitle = "Angle: ${uiState.videoRotationDegrees}° (Tap to rotate +90°)",
                        badge = "${uiState.videoRotationDegrees}°"
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        // =========================================================================
        // AUDIO & SUBTITLES BOTTOM SHEET
        // =========================================================================
        if (showAudioSubtitleSheet) {
            GlassModalBottomSheet(
                onDismissRequest = { showAudioSubtitleSheet = false },
                accentColor = aura.accentGold,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Audio & Subtitles",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = aura.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "AUDIO TRACKS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf("Stereo 2.0 (AAC)", "Surround 5.1 (Dolby Digital)", "Original Studio Audio").forEach { track ->
                        val isSelected = uiState.selectedAudioTrack == track
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    uiState = uiState.copy(selectedAudioTrack = track)
                                    playerAmbientViewModel.setSelectedAudioTrack(track)
                                }
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = track,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isSelected) aura.accentGold else aura.textPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            if (isSelected) {
                                Icon(Icons.Default.Check, null, tint = aura.accentGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Audio Volume Boost Slider
                    Text(
                        text = "AUDIO BOOST (${(audioBoostMultiplier * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = audioBoostMultiplier,
                        valueRange = 1.0f..2.0f,
                        steps = 9,
                        onValueChange = { boost ->
                            audioBoostMultiplier = boost
                            exoPlayer.volume = uiState.volume.coerceIn(0f, 1f)
                            applyLoudnessBoost(boost)
                            playerAmbientViewModel.setAudioBoostMultiplier(boost)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = aura.accentGold,
                            activeTrackColor = aura.accentGold,
                            inactiveTrackColor = aura.progressTrack
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("audio_boost_slider")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "SUBTITLES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf("Off", "English [CC]", "Arabic (العربية)", "French (Français)").forEach { sub ->
                        val isSelected = uiState.selectedSubtitle == sub
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    uiState = uiState.copy(selectedSubtitle = sub)
                                    playerAmbientViewModel.setSelectedSubtitle(sub)
                                }
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isSelected) aura.accentGold else aura.textPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            if (isSelected) {
                                Icon(Icons.Default.Check, null, tint = aura.accentGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // External .srt / .vtt / .ass Subtitle Picker (zero-permission OpenDocument)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = aura.accentGoldBg,
                                    fallbackBorder = BorderStroke(1.dp, aura.accentGold.copy(alpha = 0.65f)),
                                    tintColor = aura.surfaceSubtle,
                                    accentColor = aura.accentGold
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    externalSubtitlePicker.launch(
                                        arrayOf("text/*", "application/x-subrip", "application/octet-stream")
                                    )
                                }
                                .testTag("load_external_subtitle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileOpen,
                                    contentDescription = null,
                                    tint = aura.accentGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = externalSubtitleFileName
                                        ?: if (isRtlLayout) "تحميل ملف ترجمة (.srt / .vtt / .ass)" else "Load External Subtitle (.srt / .vtt / .ass)",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        if (externalSubtitleCues.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    externalSubtitleCues = emptyList()
                                    externalSubtitleFileName = null
                                    subtitleLoadError = null
                                    uiState = uiState.copy(selectedSubtitle = "Off")
                                    playerAmbientViewModel.setSelectedSubtitle("Off")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clear_external_subtitle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Clear External Subtitle",
                                    tint = aura.accentDanger
                                )
                            }
                        }
                    }

                    subtitleLoadError?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.accentDanger,
                                fontSize = 11.5.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtitle Sync & Delay Fine-tuning Controls
                    Text(
                        text = "SUBTITLE SYNC DELAY (${if (subtitleDelayOffsetMs >= 0) "+" else ""}${subtitleDelayOffsetMs} ms)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(-500L, -100L, 0L, 100L, 500L).forEach { delta ->
                            val isEnabled = when {
                                delta < 0L -> subtitleDelayOffsetMs > -5000L
                                delta > 0L -> subtitleDelayOffsetMs < 5000L
                                else -> subtitleDelayOffsetMs != 0L
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .graphicsLayer { alpha = if (isEnabled) 1f else 0.38f }
                                    .glassContainer(
                                        defaultRadiusDp = 8f,
                                        fallbackBg = if (delta == 0L) aura.accentGoldBg else aura.surfaceSubtle,
                                        fallbackBorder = BorderStroke(1.dp, if (delta == 0L) aura.accentGold else aura.borderSubtle),
                                        tintColor = if (delta == 0L) aura.accentGold else aura.surfaceCard,
                                        accentColor = if (delta == 0L) aura.accentGold else null
                                    )
                                    .clickable(enabled = isEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextOffset = if (delta == 0L) 0L else (subtitleDelayOffsetMs + delta).coerceIn(-5000L, 5000L)
                                        subtitleDelayOffsetMs = nextOffset
                                        playerAmbientViewModel.setSubtitleDelayOffsetMs(nextOffset)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (delta == 0L) "Reset" else "${if (delta > 0) "+" else ""}${delta}ms",
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (delta == 0L) aura.accentGold else aura.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Subtitle Appearance Studio (Font Size + Text Color + Background Box + Live Preview)
                    Text(
                        text = if (isRtlLayout) "تخصيص مظهر الترجمة" else "SUBTITLE APPEARANCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.accentGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(14f to "S", 18f to "M", 22f to "L", 26f to "XL").forEach { (sizeSp, tag) ->
                            val isSelected = subtitleStyle.fontSizeSp == sizeSp
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 36.dp)
                                    .glassContainer(
                                        defaultRadiusDp = 8f,
                                        fallbackBg = if (isSelected) aura.accentGold else aura.surfaceSubtle,
                                        fallbackBorder = BorderStroke(1.dp, if (isSelected) aura.accentGold else aura.borderSubtle),
                                        tintColor = if (isSelected) aura.accentGold else aura.surfaceCard,
                                        accentColor = if (isSelected) aura.accentGold else null
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        playerAmbientViewModel.setSubtitleFontSizeSp(sizeSp)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$tag (${sizeSp.toInt()}sp)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) controlOnAccentInk else aura.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                0xFFFFFFFFL to "White",
                                0xFFFFD54FL to "Gold",
                                0xFFE7CA98L to "Champagne"
                            ).forEach { (hex, label) ->
                                val selected = subtitleStyle.textColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            playerAmbientViewModel.setSubtitleColorHex(hex)
                                        }
                                        .testTag("subtitle_color_$label"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) aura.accentGold else aura.borderSubtle,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isRtlLayout) "خلفية الترجمة" else "Box BG",
                                style = MaterialTheme.typography.bodySmall.copy(color = aura.textPrimary)
                            )
                            Switch(
                                checked = subtitleStyle.bgEnabled,
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    playerAmbientViewModel.setSubtitleBgEnabled(enabled)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = controlOnAccentInk,
                                    checkedTrackColor = aura.accentGold,
                                    uncheckedThumbColor = aura.textTertiary,
                                    uncheckedTrackColor = aura.progressTrack
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0E0C0B))
                            .padding(vertical = 12.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (subtitleStyle.bgEnabled) {
                                        Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xC814110E))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    } else Modifier
                                )
                        ) {
                            Text(
                                text = if (isRtlLayout) "معاينة مظهر الترجمة الاحترافية" else "Live Subtitle Appearance Preview",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(subtitleStyle.textColorHex),
                                    fontSize = subtitleStyle.fontSizeSp.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        // =========================================================================
        // UP NEXT / FOLDER PLAYLIST DRAWER SHEET
        // =========================================================================
        if (showPlaylistDrawer) {
            GlassModalBottomSheet(
                onDismissRequest = { showPlaylistDrawer = false },
                accentColor = aura.accentGold,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRtlLayout) "قائمة التشغيل (${playlist.size})" else "Up Next Queue (${playlist.size})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = aura.textPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        IconButton(onClick = { showPlaylistDrawer = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = aura.textPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = playlist,
                            key = { idx, it -> "${it.id}_${it.uriString}_$idx" }
                        ) { index, item ->
                            val isCurrent = item.id == mediaItem.id &&
                                (item.uriString == mediaItem.uriString || item.uriString.isNullOrBlank())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassContainer(
                                        defaultRadiusDp = 12f,
                                        fallbackBg = if (isCurrent) aura.accentGoldBg else aura.surfaceSubtle,
                                        fallbackBorder = BorderStroke(
                                            1.dp,
                                            if (isCurrent) aura.accentGold else aura.borderSubtle
                                        ),
                                        tintColor = if (isCurrent) aura.accentGoldBg else aura.surfaceCard,
                                        accentColor = if (isCurrent) aura.accentGold else null
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        switchMediaInPlaylist(item)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("playlist_drawer_item_$index"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = (index + 1).toString().padStart(2, '0'),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isCurrent) aura.accentGold else aura.textSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = formatDisplayTitle(item.title, uiState.hideFileExtensions),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (isCurrent) aura.accentGold else aura.textPrimary,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = item.seasonsOrDuration,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = aura.textSecondary,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                }
                                if (isCurrent) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Playing",
                                        tint = aura.accentGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = aura.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Explanatory toast pills intentionally omitted so video playback stays distraction-free.

        // =========================================================================
        // AURA PULSE PREMIUM UNLOCK DIALOG FOR LOCKED VIDEO PLAYER FEATURES
        // =========================================================================
        if (showPremiumUnlockDialog) {
            GlassAlertDialog(
                onDismissRequest = { showPremiumUnlockDialog = false },
                accentColor = aura.accentGold,
                icon = {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = aura.accentGold,
                        modifier = Modifier.size(34.dp)
                    )
                },
                title = {
                    Text(
                        text = "Aura Pulse Premium",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = aura.accentGold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (lockedPremiumFeatureName.isNotBlank()) {
                                "ميزة \"$lockedPremiumFeatureName\" تتطلب Aura Pulse Premium.\n\nأدخل رمز التفعيل (Redeem Code) لفتح وضع PiP والتشغيل في الخلفية والمشاركة."
                            } else {
                                "أدخل رمز التفعيل الخاص بـ Aura Pulse Premium لفتح المزايا المتقدمة في مشغل الفيديو."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = aura.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = playerPremiumCodeInput,
                            onValueChange = {
                                playerPremiumCodeInput = it
                                playerPremiumCodeError = null
                            },
                            singleLine = true,
                            placeholder = { Text("أدخل كود التفعيل...", color = aura.textSecondary) },
                            isError = playerPremiumCodeError != null,
                            supportingText = {
                                playerPremiumCodeError?.let { err ->
                                    Text(err, color = aura.accentDanger)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = aura.accentGold,
                                unfocusedBorderColor = aura.borderSubtle,
                                focusedTextColor = aura.textPrimary,
                                unfocusedTextColor = aura.textPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_premium_redeem_input")
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (SecurityUtils.verifyPremiumRedeemCode(playerPremiumCodeInput)) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                streakViewModel?.setPremiumActivated(true) ?: prefsRepo.setPremiumActivated(true)
                                playerPremiumCodeInput = ""
                                playerPremiumCodeError = null
                                showPremiumUnlockDialog = false
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                playerPremiumCodeError = "كود التفعيل غير صحيح"
                            }
                        },
                        modifier = Modifier.testTag("player_activate_premium_button")
                    ) {
                        Text(
                            text = "تفعيل الكود 👑",
                            color = aura.accentGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPremiumUnlockDialog = false }) {
                        Text(
                            text = "إغلاق",
                            color = aura.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
        // =========================================================================
        // 5-MODE BLACK BLUR AMBIENT VIDEO GLOW FILL OVERLAY PICKER
        // =========================================================================
        BlackBlurAmbientPickerDialog(
            visible = showAmbientModePicker,
            isEnabled = persistentConfig.isAmbientGlowEnabled,
            selectedMode = effectiveAmbientMode,
            isArabic = isRtlLayout,
            unlockedModes = unlockedAmbientModes,
            onToggleEnabled = { enabled ->
                uiState = uiState.copy(isAmbientGlowEnabled = enabled)
                playerAmbientViewModel.setAmbientGlowEnabled(enabled)
            },
            onSelectMode = { mode ->
                uiState = uiState.copy(isAmbientGlowEnabled = true)
                playerAmbientViewModel.selectBlackBlurMode(mode)
            },
            onLockedModeAttempt = { _ -> },
            onDismiss = { showAmbientModePicker = false }
        )
        }
    }
    }
}

@Composable
private fun MiniPipControlsOverlay(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    controlsVisible: Boolean,
    isRtl: Boolean,
    onTogglePlayPause: () -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    onTriggerSystemPip: () -> Unit
) {
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(6.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .glassContainer(
                                    isCircle = true,
                                    fallbackBg = WatchObsidianGlass,
                                    tintColor = WatchObsidianInk,
                                    useBackdropCapture = false
                                )
                                .clip(CircleShape)
                                .clickable(onClick = onClose)
                                .testTag("mini_pip_close_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isRtl) "إغلاق" else "Close PiP",
                                tint = WatchIvoryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .glassContainer(
                                            isCircle = true,
                                            fallbackBg = WatchObsidianGlass,
                                            tintColor = WatchObsidianInk,
                                            accentColor = WatchGoldBright,
                                            useBackdropCapture = false
                                        )
                                        .clip(CircleShape)
                                        .clickable(onClick = onTriggerSystemPip)
                                        .testTag("mini_pip_system_pip_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureInPictureAlt,
                                        contentDescription = if (isRtl) "نافذة النظام العائمة" else "System PiP",
                                        tint = WatchGoldBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .glassContainer(
                                        isCircle = true,
                                        fallbackBg = WatchObsidianGlass,
                                        tintColor = WatchObsidianInk,
                                        useBackdropCapture = false
                                    )
                                    .clip(CircleShape)
                                    .clickable(onClick = onExpand)
                                    .testTag("mini_pip_expand_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInFull,
                                    contentDescription = if (isRtl) "تكبير المشغل" else "Expand player",
                                    tint = WatchIvoryText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .glassContainer(
                            isCircle = true,
                            fallbackBg = WatchObsidianGlass,
                            fallbackBorder = BorderStroke(1.dp, WatchGoldBright.copy(alpha = 0.45f)),
                            tintColor = WatchObsidianInk,
                            accentColor = WatchGoldBright,
                            useBackdropCapture = false
                        )
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("mini_pip_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = WatchIvoryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Slim live bottom progress strip
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(WatchIvoryText.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(
                            Brush.horizontalGradient(
                                listOf(WatchGoldRich, WatchGoldBright)
                            )
                        )
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// REUSABLE SUB-COMPONENTS
// -----------------------------------------------------------------------------

@Composable
private fun QualityBadgeChip(
    qualityText: String = "4K HDR",
    accentColor: Color = MaterialTheme.aura.accentGold,
    bgColor: Color = MaterialTheme.aura.accentGoldBg
) {
    Box(
        modifier = Modifier.glassContainer(
            defaultRadiusDp = 8f,
            fallbackBg = bgColor,
            fallbackBorder = BorderStroke(1.dp, accentColor.copy(alpha = 0.8f)),
            tintColor = bgColor,
            accentColor = accentColor
        )
    ) {
        Text(
            text = qualityText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = accentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp
            )
        )
    }
}

@Composable
private fun AmbientGlowToggleChip(
    isEnabled: Boolean,
    activeTint: Color = MaterialTheme.aura.textPrimary,
    inactiveTint: Color = MaterialTheme.aura.textTertiary,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(48.dp)
            .testTag("video_player_ambient_glow_toggle")
    ) {
        Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = "Ambient Video Glow Fill Modes",
            tint = if (isEnabled) activeTint else inactiveTint,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun AspectRatioButton(
    resizeMode: VideoResizeMode,
    tintColor: Color = MaterialTheme.aura.accentGold,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(48.dp)
            .testTag("video_player_aspect_ratio_button")
    ) {
        Icon(
            imageVector = when (resizeMode) {
                VideoResizeMode.FIT -> Icons.Default.FitScreen
                VideoResizeMode.CROP -> Icons.Default.Crop
                VideoResizeMode.STRETCH -> Icons.Default.AspectRatio
            },
            contentDescription = "Aspect Ratio: ${resizeMode.title}",
            tint = tintColor,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun ScreenLockButton(
    isLocked: Boolean,
    activeTint: Color = WatchGoldWarning,
    inactiveTint: Color = MaterialTheme.aura.textPrimary,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(48.dp)
            .testTag("video_player_screen_lock_button")
    ) {
        Icon(
            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            contentDescription = if (isLocked) "Unlock Screen" else "Lock Screen",
            tint = if (isLocked) activeTint else inactiveTint,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun SettingsGearButton(
    tintColor: Color = MaterialTheme.aura.textPrimary,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag("video_player_settings_button")
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = tintColor,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun PlayerSettingItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    isLocked: Boolean = false,
    onLockedClick: (() -> Unit)? = null,
    onUnlockedClick: (() -> Unit)? = null
) {
    val aura = MaterialTheme.aura
    val clickAction = if (isLocked) onLockedClick else onUnlockedClick
    val badgeAccent = if (isLocked) WatchGoldWarning else aura.accentGold
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = clickAction != null) {
                clickAction?.invoke()
            }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isLocked) aura.textTertiary else aura.accentGold,
                    modifier = Modifier.size(20.dp)
                )
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = WatchGoldWarning,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isLocked) aura.textSecondary else aura.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isLocked) WatchGoldWarning else aura.textSecondary,
                        fontSize = 11.sp
                    )
                )
            }
        }
        Box(
            modifier = Modifier.glassContainer(
                defaultRadiusDp = 8f,
                fallbackBg = aura.accentGoldBg,
                fallbackBorder = BorderStroke(1.dp, badgeAccent.copy(alpha = 0.65f)),
                tintColor = badgeAccent,
                accentColor = badgeAccent
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = badgeAccent,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = badgeAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

private fun formatDuration(millis: Long): String = LocalMediaScanner.formatDuration(millis)


internal val HOLD_SPEED_TIERS: List<Float> = listOf(2.0f, 2.5f, 3.0f, 3.5f, 4.0f)

internal fun computeHoldSpeedStepPx(
    anchorX: Float,
    viewportWidthPx: Float,
    baseStepPx: Float,
    minStepPx: Float,
    edgeMarginPx: Float
): Float {
    val tierCount = HOLD_SPEED_TIERS.size
    if (tierCount <= 1) return baseStepPx
    val availableRightPx = (viewportWidthPx - anchorX - edgeMarginPx)
        .coerceAtLeast(minStepPx * (tierCount - 1))
    return minOf(baseStepPx, availableRightPx / (tierCount - 0.65f))
        .coerceAtLeast(minStepPx)
}

internal fun computeHoldDragProgress(
    deltaRightPx: Float,
    anchorX: Float,
    viewportWidthPx: Float,
    baseStepPx: Float,
    minStepPx: Float,
    edgeMarginPx: Float
): Float {
    val maxIndex = (HOLD_SPEED_TIERS.size - 1).coerceAtLeast(1)
    val stepPx = computeHoldSpeedStepPx(anchorX, viewportWidthPx, baseStepPx, minStepPx, edgeMarginPx)
    return (deltaRightPx / (stepPx * maxIndex)).coerceIn(0f, 1f)
}

internal fun computeHoldSpeedTierIndexWithHysteresis(
    deltaRightPx: Float,
    currentIndex: Int,
    anchorX: Float,
    viewportWidthPx: Float,
    baseStepPx: Float,
    minStepPx: Float,
    edgeMarginPx: Float
): Int {
    val maxIndex = HOLD_SPEED_TIERS.lastIndex
    if (maxIndex <= 0 || deltaRightPx <= 0f) return 0
    val stepPx = computeHoldSpeedStepPx(anchorX, viewportWidthPx, baseStepPx, minStepPx, edgeMarginPx)
    val clampedCurrent = currentIndex.coerceIn(0, maxIndex)
    val posInSteps = deltaRightPx / stepPx
    var next = clampedCurrent
    while (next < maxIndex && posInSteps >= (next + 1).toFloat()) {
        next++
    }
    while (next > 0 && posInSteps < (next - 0.16f)) {
        next--
    }
    return next.coerceIn(0, maxIndex)
}

@Composable
private fun HoldSpeedEdgeAura(
    visible: Boolean,
    speed: Float,
    modifier: Modifier = Modifier
) {
    val intensity by animateFloatAsState(
        targetValue = if (visible) ((speed - 1.5f) / 2.5f).coerceIn(0.35f, 1f) else 0f,
        animationSpec = tween(180),
        label = "hold_speed_edge_intensity"
    )
    if (intensity <= 0.01f) return

    val infiniteTransition = rememberInfiniteTransition(label = "hold_speed_aura_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (900f / (speed / 2f).coerceAtLeast(1f)).toInt().coerceIn(320, 900),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "hold_speed_streak_phase"
    )

    val accent = when {
        speed >= 3.5f -> WatchGoldWarning
        speed >= 3.0f -> WatchGoldRich
        else -> WatchGoldBright
    }

    Canvas(modifier = modifier) {
        val edgeWidth = size.width * 0.14f
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(accent.copy(alpha = 0.16f * intensity), Color.Transparent),
                startX = 0f,
                endX = edgeWidth
            )
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accent.copy(alpha = 0.20f * intensity)),
                startX = size.width - edgeWidth,
                endX = size.width
            )
        )
        // Subtle horizontal speed-streaks along outer edges
        val streakCount = 5
        for (i in 0 until streakCount) {
            val phase = (pulse + i * 0.21f) % 1f
            val y = size.height * (0.18f + i * 0.16f)
            val xStart = size.width * (0.86f + phase * 0.12f)
            val streakLen = 28.dp.toPx() * intensity
            drawLine(
                color = accent.copy(alpha = (1f - phase) * 0.45f * intensity),
                start = Offset(xStart, y),
                end = Offset((xStart + streakLen).coerceAtMost(size.width), y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HoldSpeedHudOverlay(
    speed: Float,
    dragProgress: Float,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val activeAccent = when {
        speed >= 3.5f -> WatchGoldWarning
        speed >= 3.0f -> WatchGoldRich
        speed >= 2.5f -> aura.accentGold
        else -> WatchGoldBright
    }
    val infiniteTransition = rememberInfiniteTransition(label = "hold_speed_chevrons")
    val chevronPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (760f / (speed / 2f).coerceAtLeast(1f)).toInt().coerceIn(280, 760),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "hold_speed_chevron_anim"
    )
    val animatedFill by animateFloatAsState(
        targetValue = dragProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
        label = "hold_speed_rail_fill"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .widthIn(min = 240.dp, max = 316.dp)
                .glassContainer(
                    defaultRadiusDp = 16f,
                    fallbackBg = if (aura.isDark) WatchObsidianGlass else aura.dialogBg,
                    fallbackBorder = BorderStroke(
                        width = 1.1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                WatchGoldBright.copy(alpha = 0.72f),
                                activeAccent,
                                WatchGoldRich.copy(alpha = 0.72f)
                            )
                        )
                    ),
                    tintColor = if (aura.isDark) WatchObsidianInk else aura.surfaceCard,
                    accentColor = activeAccent
                )
                .testTag("video_player_hold_speed_hud")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Header: Animated chevrons + Live Speed + Frameless Speed Boost label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-4).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (c in 0 until 3) {
                            val localAlpha = 0.35f + 0.65f * ((chevronPhase + (2 - c) * 0.33f) % 1f)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = activeAccent.copy(alpha = localAlpha.coerceIn(0.25f, 1f)),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(5.dp))

                    val formattedSpeed = if (speed % 1.0f == 0f) {
                        "${speed.toInt()}.0x"
                    } else {
                        "${speed}x"
                    }
                    Text(
                        text = formattedSpeed,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (aura.isDark) WatchIvoryText else aura.textPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = 0.4.sp
                        ),
                        modifier = Modifier.testTag("hold_speed_value_text")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (isArabic) "تسريع مستمر" else "SPEED BOOST",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = activeAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                // 5-tier Drag-Right Speed Selector Rail (Left -> Right matches physical drag right)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (aura.isDark) Color(0x6614110E) else aura.surfaceSubtle)
                        .border(0.7.dp, aura.borderSubtle, RoundedCornerShape(10.dp))
                        .padding(2.dp)
                ) {
                    // Continuous glowing track behind the discrete tier labels
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        if (animatedFill > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedFill)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                WatchGoldBright.copy(alpha = 0.22f),
                                                activeAccent.copy(alpha = 0.34f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HOLD_SPEED_TIERS.forEach { tierSpeed ->
                            val isSelected = abs(speed - tierSpeed) < 0.05f
                            val tierLabel = if (tierSpeed % 1.0f == 0f) {
                                "${tierSpeed.toInt()}x"
                            } else {
                                "${tierSpeed}x"
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) activeAccent else Color.Transparent
                                    )
                                    .padding(vertical = 3.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tierLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) WatchObsidianInk else if (aura.isDark) Color(0xFFD6CEC2) else aura.textSecondary,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectionalSeekEdgeGlowOverlay(
    direction: Int,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    if (direction == 0 || intensity <= 0.01f) return
    val isForward = direction > 0

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier.testTag(
                if (isForward) "directional_edge_glow_forward"
                else "directional_edge_glow_rewind"
            )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerY = size.height * 0.5f
                val anchorX = if (isForward) size.width * 1.03f else -size.width * 0.03f
                val bloomRadius = max(size.width * 0.38f, size.height * 0.54f)

                // Soft, luxurious white edge glow radiating inward from the tapped side
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f * intensity),
                            Color.White.copy(alpha = 0.11f * intensity),
                            Color.White.copy(alpha = 0.03f * intensity),
                            Color.Transparent
                        ),
                        center = Offset(anchorX, centerY),
                        radius = bloomRadius
                    ),
                    radius = bloomRadius,
                    center = Offset(anchorX, centerY)
                )

                val bandWidth = size.width * 0.18f
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = if (isForward) {
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.05f * intensity),
                                Color.White.copy(alpha = 0.16f * intensity)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.16f * intensity),
                                Color.White.copy(alpha = 0.05f * intensity),
                                Color.Transparent
                            )
                        },
                        startX = if (isForward) size.width - bandWidth else 0f,
                        endX = if (isForward) size.width else bandWidth
                    )
                )

                val rimX = if (isForward) size.width - 1.dp.toPx() else 1.dp.toPx()
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f * intensity),
                            Color.White.copy(alpha = 0.42f * intensity),
                            Color.White.copy(alpha = 0.22f * intensity),
                            Color.Transparent
                        )
                    ),
                    start = Offset(rimX, size.height * 0.14f),
                    end = Offset(rimX, size.height * 0.86f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun saveSnapshotBitmapToGallery(context: Context, bitmap: Bitmap): Boolean {
    if (bitmap.isRecycled) return false
    val fileName = "AuraPulse_Frame_${System.currentTimeMillis()}.jpg"
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AuraPulse")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            val wrote = resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            } ?: false
            if (wrote) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                resolver.delete(uri, null, null)
                false
            }
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return false
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
                    return false
                }
            }
            MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), arrayOf("image/jpeg"), null)
            true
        }
    } catch (_: Throwable) {
        false
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private fun Activity.isInScreenPinningMode(): Boolean = runCatching {
    val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
    } else {
        @Suppress("DEPRECATION")
        am.isInLockTaskMode
    }
}.getOrDefault(false)

private fun Activity.enterScreenPinning() {
    runCatching {
        if (!isInScreenPinningMode()) {
            startLockTask()
        }
    }
}

private fun Activity.exitScreenPinning() {
    runCatching {
        if (isInScreenPinningMode()) {
            stopLockTask()
        }
    }
}



