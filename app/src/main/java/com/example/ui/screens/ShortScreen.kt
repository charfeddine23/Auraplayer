package com.example.ui.screens

import android.app.Activity
import android.net.Uri
import android.view.LayoutInflater
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.GlassAlertDialog
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.glassContainer
import com.example.ui.theme.resolvedCornerDp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.MediaPlaybackActivityBus
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.effectiveDisplayDimensions
import com.example.data.model.isEligibleShortVideo
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.util.LocalMediaScanner
import com.example.ui.components.formatCleanTitle
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private enum class ShortFeedFilter(val titleEn: String, val titleAr: String) {
    ALL("All", "الكل"),
    SAVED("Saved", "المحفوظة"),
    LIKED("Liked", "المفضلة")
}

@OptIn(UnstableApi::class)
@Composable
fun ShortScreen(
    isActiveTab: Boolean,
    streakViewModel: StreakViewModel,
    isArabic: Boolean,
    bottomBarPadding: Dp,
    onShowMessage: (String) -> Unit = {},
    onClearScreenModeChange: (Boolean) -> Unit = {},
    onClearScreenProgressChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember { StreakPreferencesRepository.getInstance(context) }

    var hasStoragePermission by remember {
        mutableStateOf(LocalMediaScanner.hasStorageOrVideoPermission(context))
    }
    var isScanning by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf(ShortFeedFilter.ALL) }
    var isClearScreenMode by remember { mutableStateOf(false) }
    val clearScreenAnim = remember { Animatable(0f) }
    var isPinchingClear by remember { mutableStateOf(false) }

    LaunchedEffect(isClearScreenMode, isActiveTab) {
        onClearScreenModeChange(isClearScreenMode && isActiveTab)
        if (!isPinchingClear) {
            val target = if (isClearScreenMode && isActiveTab) 1f else 0f
            if (abs(clearScreenAnim.value - target) > 0.001f) {
                clearScreenAnim.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = 420,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    )
                )
            }
        }
    }

    LaunchedEffect(clearScreenAnim.value, isActiveTab) {
        onClearScreenProgressChange(if (isActiveTab) clearScreenAnim.value else 0f)
    }

    DisposableEffect(Unit) {
        onDispose {
            onClearScreenModeChange(false)
            onClearScreenProgressChange(0f)
        }
    }

    BackHandler(enabled = isClearScreenMode) {
        isClearScreenMode = false
    }

    val allEligibleShorts = remember { mutableStateListOf<LocalDeviceVideo>() }
    val thumbnailBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }
    var activeThumbJob by remember { mutableStateOf<Job?>(null) }

    var likedVideoKeys by remember { mutableStateOf(prefsRepo.getShortLikedVideoKeys()) }
    var savedVideoKeys by remember { mutableStateOf(prefsRepo.getShortSavedVideoKeys()) }
    var lastPlayedShortKey by remember { mutableStateOf(prefsRepo.getShortLastPlayedKey()) }
    var pendingScrollTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var isAutoScrollEnabled by remember { mutableStateOf(prefsRepo.isShortAutoScrollEnabled()) }
    var autoAdvanceTrigger by remember { mutableIntStateOf(0) }

    val resolveLastPlayedIndex: (List<LocalDeviceVideo>) -> Int = { videos ->
        val savedKey = lastPlayedShortKey ?: prefsRepo.getShortLastPlayedKey()
        if (videos.isEmpty() || savedKey.isNullOrBlank()) {
            0
        } else {
            videos.indexOfFirst {
                prefsRepo.canonicalVideoKey(it.id, it.uriString) == savedKey
            }.takeIf { it >= 0 } ?: 0
        }
    }

    val switchToAllAndResume: () -> Unit = {
        val strictShorts = allEligibleShorts.filter { it.isEligibleShortVideo() }
        if (strictShorts.isNotEmpty()) {
            val resumeIdx = resolveLastPlayedIndex(strictShorts)
            val prevNonce = pendingScrollTarget?.first ?: 0
            pendingScrollTarget = (prevNonce + 1) to resumeIdx
        }
        activeFilter = ShortFeedFilter.ALL
    }

    val launchThumbExtraction: (List<LocalDeviceVideo>, Int) -> Unit = { targets, priorityIndex ->
        val indexedPending = targets.mapIndexedNotNull { idx, vid ->
            if (vid.bitmap == null &&
                thumbnailBitmaps[vid.id] == null &&
                !vid.uriString.isNullOrBlank()
            ) {
                idx to vid
            } else {
                null
            }
        }.sortedBy { (idx, _) -> abs(idx - priorityIndex) }
            .map { (_, vid) -> vid }

        if (indexedPending.isNotEmpty()) {
            activeThumbJob?.cancel()
            activeThumbJob = scope.launch {
                LocalMediaScanner.extractThumbnailsParallel(
                    context = context,
                    videos = indexedPending,
                    concurrency = 2,
                    batchSize = 4
                ) { batch ->
                    if (batch.isEmpty()) return@extractThumbnailsParallel
                    val converted = withContext(Dispatchers.Default) {
                        batch.mapValues { (_, bmp) -> bmp.asImageBitmap() }
                    }
                    thumbnailBitmaps.putAll(converted)
                }
            }
        }
    }

    var videoPendingDelete by remember { mutableStateOf<LocalDeviceVideo?>(null) }
    var pendingDeleteTarget by remember { mutableStateOf<LocalDeviceVideo?>(null) }
    var pendingDeleteAlreadyHandled by remember { mutableStateOf(false) }

    val applyShortDeleted: (LocalDeviceVideo) -> Unit = { deleted ->
        allEligibleShorts.removeAll { it.uriString == deleted.uriString || it.id == deleted.id }
        thumbnailBitmaps.remove(deleted.id)
        onShowMessage(if (isArabic) "تم حذف الفيديو" else "Video deleted")
    }

    val shortDeleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        val target = pendingDeleteTarget
        val alreadyHandled = pendingDeleteAlreadyHandled
        pendingDeleteTarget = null
        pendingDeleteAlreadyHandled = false
        if (target != null && activityResult.resultCode == Activity.RESULT_OK) {
            if (alreadyHandled) {
                applyShortDeleted(target)
            } else {
                scope.launch {
                    val retryResult = withContext(Dispatchers.IO) {
                        LocalMediaScanner.deleteVideo(context, target, allowSystemPrompt = false)
                    }
                    when (retryResult) {
                        is LocalMediaScanner.MediaFileOpResult.Success -> applyShortDeleted(target)
                        is LocalMediaScanner.MediaFileOpResult.Error ->
                            onShowMessage(if (isArabic) retryResult.messageAr else retryResult.messageEn)
                        is LocalMediaScanner.MediaFileOpResult.RequiresUserIntent ->
                            onShowMessage(if (isArabic) "تعذر حذف الفيديو." else "Could not delete video.")
                    }
                }
            }
        }
    }

    val performDeleteShort: (LocalDeviceVideo) -> Unit = { target ->
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                LocalMediaScanner.deleteVideo(context, target, allowSystemPrompt = true)
            }
            when (result) {
                is LocalMediaScanner.MediaFileOpResult.Success -> applyShortDeleted(target)
                is LocalMediaScanner.MediaFileOpResult.RequiresUserIntent -> {
                    pendingDeleteTarget = target
                    pendingDeleteAlreadyHandled = result.alreadyHandledBySystemDialog
                    shortDeleteLauncher.launch(IntentSenderRequest.Builder(result.intentSender).build())
                }
                is LocalMediaScanner.MediaFileOpResult.Error ->
                    onShowMessage(if (isArabic) result.messageAr else result.messageEn)
            }
        }
    }

    // Stored in un-delegated State<Long> holders so sync/reset can zero the scrubber immediately
    val positionMsState = remember { mutableLongStateOf(0L) }
    val durationMsState = remember { mutableLongStateOf(0L) }
    var isMuted by remember { mutableStateOf(false) }
    var isUserPaused by remember { mutableStateOf(false) }
    var isLongPressPaused by remember { mutableStateOf(false) }
    var isSpeedBoost2x by remember { mutableStateOf(false) }
    var isScrubbing by remember { mutableStateOf(false) }
    var restartNewestRequest by remember { mutableStateOf<Pair<Int, String?>?>(null) }

    val scanShortsJob: (Boolean) -> Unit = { resetToNewest ->
        scope.launch {
            isScanning = true
            activeThumbJob?.cancel()
            val scanned = withContext(Dispatchers.IO) {
                LocalMediaScanner.scanShortVerticalVideos(context)
            }
            val userPicked = allEligibleShorts.filter { it.id.startsWith("picked_") && it.isEligibleShortVideo() }
            val pickedUris = userPicked.mapNotNull { it.uriString }.toSet()
            val combined = (userPicked + scanned.filter { it.uriString !in pickedUris })
                .filter { it.isEligibleShortVideo() }
                .distinctBy { it.uriString ?: it.id }
                .sortedByDescending { it.dateAddedTimestampMs }

            val cachedThumbs = withContext(Dispatchers.Default) {
                buildMap<String, ImageBitmap> {
                    for (vid in combined) {
                        val cached = vid.bitmap ?: LocalMediaScanner.getMemoryCachedThumbnail(vid.uriString)
                        if (cached != null) {
                            put(vid.id, cached.asImageBitmap())
                        }
                    }
                }
            }
            thumbnailBitmaps.putAll(cachedThumbs)
            var priorityIdx = 0
            if (resetToNewest) {
                activeFilter = ShortFeedFilter.ALL
                isUserPaused = false
                isLongPressPaused = false
                isSpeedBoost2x = false
                positionMsState.longValue = 0L
                val newest = combined.firstOrNull()
                if (newest != null) {
                    lastPlayedShortKey = prefsRepo.setShortLastPlayedKey(newest.id, newest.uriString)
                    val prevNonce = pendingScrollTarget?.first ?: 0
                    pendingScrollTarget = (prevNonce + 1) to 0
                    val prevRestartNonce = restartNewestRequest?.first ?: 0
                    restartNewestRequest = (prevRestartNonce + 1) to newest.uriString
                }
            } else if (combined.isNotEmpty() && activeFilter == ShortFeedFilter.ALL) {
                val resumeIndex = resolveLastPlayedIndex(combined).coerceIn(0, combined.lastIndex)
                priorityIdx = resumeIndex
                val prevNonce = pendingScrollTarget?.first ?: 0
                pendingScrollTarget = (prevNonce + 1) to resumeIndex
            }
            allEligibleShorts.clear()
            allEligibleShorts.addAll(combined)
            isScanning = false
            launchThumbExtraction(combined, priorityIdx)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val granted = LocalMediaScanner.hasStorageOrVideoPermission(context)
        hasStoragePermission = granted
        if (granted) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            scanShortsJob(false)
        }
    }

    val visualMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val parsed = withContext(Dispatchers.IO) {
                    uris.map { uri -> LocalMediaScanner.parseUriToLocalVideo(context, uri) }
                }
                val eligible = parsed.filter { it.isEligibleShortVideo() }
                var addedCount = 0
                for (vid in eligible) {
                    if (allEligibleShorts.none { it.uriString == vid.uriString }) {
                        allEligibleShorts.add(0, vid)
                        addedCount++
                    }
                }
                if (addedCount > 0) {
                    launchThumbExtraction(allEligibleShorts.toList(), 0)
                    activeFilter = ShortFeedFilter.ALL
                    val prevNonce = pendingScrollTarget?.first ?: 0
                    pendingScrollTarget = (prevNonce + 1) to 0
                }
            }
        }
    }

    LaunchedEffect(hasStoragePermission) {
        if (hasStoragePermission && allEligibleShorts.isEmpty()) {
            scanShortsJob(false)
        }
    }

    val strictShorts by remember {
        derivedStateOf { allEligibleShorts.filter { it.isEligibleShortVideo() } }
    }

    // Sequential feed from first video to last video (or filtered subsets)
    val displayedVideos by remember {
        derivedStateOf {
            when (activeFilter) {
                ShortFeedFilter.ALL -> strictShorts
                ShortFeedFilter.SAVED -> {
                    val savedSet = savedVideoKeys.toSet()
                    strictShorts.filter { vid ->
                        savedSet.contains(prefsRepo.canonicalVideoKey(vid.id, vid.uriString))
                    }
                }
                ShortFeedFilter.LIKED -> {
                    strictShorts.filter { vid ->
                        likedVideoKeys.contains(prefsRepo.canonicalVideoKey(vid.id, vid.uriString))
                    }
                }
            }
        }
    }

    val savedCount by remember {
        derivedStateOf {
            val savedSet = savedVideoKeys.toSet()
            strictShorts.count { vid ->
                savedSet.contains(prefsRepo.canonicalVideoKey(vid.id, vid.uriString))
            }
        }
    }
    val likedCount by remember {
        derivedStateOf {
            strictShorts.count { vid ->
                likedVideoKeys.contains(prefsRepo.canonicalVideoKey(vid.id, vid.uriString))
            }
        }
    }

    // Lifecycle foreground/background state
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val latestAutoScrollEnabled by rememberUpdatedState(isAutoScrollEnabled)

    // 3-slot ExoPlayer pool: keeps next/prev videos pre-buffered on TextureViews for instant 0ms swipes
    val playerPool = remember {
        ShortFeedPlayerPool(
            context = context,
            onInvalidateVideoUri = { badUri ->
                allEligibleShorts.removeAll { it.uriString == badUri }
            },
            onActiveVideoEnded = {
                if (latestAutoScrollEnabled) {
                    autoAdvanceTrigger++
                }
            }
        )
    }

    DisposableEffect(playerPool) {
        onDispose {
            playerPool.releaseAll()
        }
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { displayedVideos.size }
    )

    LaunchedEffect(pendingScrollTarget, displayedVideos.size) {
        val target = pendingScrollTarget
        if (target != null && displayedVideos.isNotEmpty()) {
            pagerState.scrollToPage(target.second.coerceIn(0, displayedVideos.lastIndex))
            pendingScrollTarget = null
        }
    }

    LaunchedEffect(restartNewestRequest) {
        val req = restartNewestRequest ?: return@LaunchedEffect
        val targetUri = req.second ?: return@LaunchedEffect
        playerPool.slotForUri(targetUri)?.player?.seekTo(0L)
        positionMsState.longValue = 0L
        restartNewestRequest = null
    }

    // Keep settled page in bounds when filter changes
    LaunchedEffect(displayedVideos.size, activeFilter) {
        if (displayedVideos.isNotEmpty() && pagerState.currentPage >= displayedVideos.size) {
            pagerState.scrollToPage(0)
        }
    }

    val activePageIndex = if (pagerState.isScrollInProgress) pagerState.currentPage else pagerState.settledPage
    val activeVideo = displayedVideos.getOrNull(activePageIndex)
    val settledVideo = displayedVideos.getOrNull(pagerState.settledPage)
    val activeSlot = playerPool.slotForUri(activeVideo?.uriString)
    val isPlayerActuallyPlaying = activeSlot?.isPlaying == true

    val shouldPlayNow = isActiveTab &&
        isLifecycleResumed &&
        pendingScrollTarget == null &&
        videoPendingDelete == null &&
        ((!isUserPaused && !isLongPressPaused) || isSpeedBoost2x) &&
        activeVideo != null

    val scrollToFirstFromEnd: suspend () -> Unit = {
        if (displayedVideos.size > 1) {
            if (displayedVideos.size <= 3) {
                pagerState.animateScrollToPage(0)
            } else {
                pagerState.scrollToPage(0)
            }
        }
    }

    LaunchedEffect(autoAdvanceTrigger) {
        if (autoAdvanceTrigger > 0 &&
            isAutoScrollEnabled &&
            isActiveTab &&
            isLifecycleResumed &&
            !isScrubbing &&
            !isLongPressPaused &&
            displayedVideos.size > 1 &&
            !pagerState.isScrollInProgress
        ) {
            val current = pagerState.settledPage
            if (current < displayedVideos.lastIndex) {
                pagerState.animateScrollToPage(current + 1)
            } else {
                scrollToFirstFromEnd()
            }
        }
    }

    // Remember last watched Short video so re-entering resumes from exact spot
    LaunchedEffect(isActiveTab, activeFilter, pendingScrollTarget, settledVideo?.id, settledVideo?.uriString) {
        if (isActiveTab &&
            activeFilter == ShortFeedFilter.ALL &&
            pendingScrollTarget == null &&
            settledVideo != null
        ) {
            lastPlayedShortKey = prefsRepo.setShortLastPlayedKey(settledVideo.id, settledVideo.uriString)
        }
    }

    // Reset manual pause and 2x speed when switching to a new reel
    LaunchedEffect(pagerState.currentPage) {
        isUserPaused = false
        isLongPressPaused = false
        isSpeedBoost2x = false
    }

    // Sync active video slot immediately (zero-stall handoff for preloaded pages; deferred load if flinging fast)
    LaunchedEffect(
        isActiveTab,
        isLifecycleResumed,
        pagerState.isScrollInProgress,
        pagerState.currentPage,
        pagerState.settledPage,
        displayedVideos,
        pendingScrollTarget,
        shouldPlayNow,
        isMuted,
        isSpeedBoost2x,
        isAutoScrollEnabled
    ) {
        if (pendingScrollTarget != null) return@LaunchedEffect
        playerPool.syncActivePage(
            isActiveTab = isActiveTab,
            isLifecycleResumed = isLifecycleResumed,
            isScrollInProgress = pagerState.isScrollInProgress,
            currentPage = pagerState.currentPage,
            settledPage = pagerState.settledPage,
            videos = displayedVideos,
            shouldPlayActive = shouldPlayNow,
            isMuted = isMuted,
            speed2x = isSpeedBoost2x && isActiveTab,
            autoScrollEnabled = isAutoScrollEnabled
        )
    }

    // Preload adjacent videos only after pager settles and active video is ready
    LaunchedEffect(
        isActiveTab,
        isLifecycleResumed,
        pagerState.isScrollInProgress,
        pagerState.settledPage,
        displayedVideos,
        pendingScrollTarget,
        playerPool.prefetchSignal,
        playerPool.maxPreparedSlots
    ) {
        if (!isActiveTab ||
            !isLifecycleResumed ||
            pagerState.isScrollInProgress ||
            pendingScrollTarget != null ||
            displayedVideos.size <= 1
        ) {
            return@LaunchedEffect
        }
        val activeSlotNow = playerPool.activeSlot()
        if (activeSlotNow != null && !activeSlotNow.hasRenderedFirstFrame && !activeSlotNow.isReady) {
            delay(350L)
        } else {
            delay(40L)
        }
        if (!pagerState.isScrollInProgress && isActiveTab && isLifecycleResumed) {
            playerPool.prefetchNeighbors(
                settledPage = pagerState.settledPage,
                videos = displayedVideos
            )
        }
    }

    // Keep position/duration states synced for the active video without triggering screen recompositions
    LaunchedEffect(activeVideo?.uriString, activeSlot?.durationMs) {
        val slot = playerPool.slotForUri(activeVideo?.uriString)
        positionMsState.longValue = slot?.player?.currentPosition?.coerceAtLeast(0L) ?: 0L
        durationMsState.longValue = slot?.durationMs?.takeIf { it > 0L }
            ?: activeVideo?.durationMs?.coerceAtLeast(0L)
            ?: 0L
    }

    // Smooth progress polling paused during scroll/scrubbing; updates only MutableLongState
    LaunchedEffect(isActiveTab, activeVideo?.uriString, isScrubbing, pagerState.isScrollInProgress) {
        if (!isActiveTab || isScrubbing || pagerState.isScrollInProgress || activeVideo == null) {
            return@LaunchedEffect
        }
        while (isActive) {
            val slot = playerPool.slotForUri(activeVideo.uriString)
            if (slot != null) {
                val pos = slot.player.currentPosition.coerceAtLeast(0L)
                val dur = slot.player.duration.takeIf { it > 0L } ?: slot.durationMs
                positionMsState.longValue = pos
                if (dur > 0L && durationMsState.longValue != dur) {
                    durationMsState.longValue = dur
                }
            }
            delay(120L)
        }
    }

    // Genuine Watch XP & daily streak timer (1 tick per second while playing)
    LaunchedEffect(isActiveTab, isPlayerActuallyPlaying, isScrubbing) {
        if (isActiveTab && isPlayerActuallyPlaying && !isScrubbing) {
            while (isActive) {
                delay(1000L)
                val slot = playerPool.activeSlot()
                if (isActiveTab && slot != null && slot.player.isPlaying && !isScrubbing) {
                    streakViewModel.tickGenuineWatchTime(seconds = 1, isSeeking = false)
                }
            }
        }
    }

    // Center Play/Pause indicator flash
    var showPlayPausePulse by remember { mutableStateOf(false) }
    var pulseIsPauseIcon by remember { mutableStateOf(false) }
    LaunchedEffect(showPlayPausePulse, isUserPaused) {
        if (showPlayPausePulse && !isUserPaused) {
            delay(650L)
            showPlayPausePulse = false
        }
    }

    val currentClearScreenMode by rememberUpdatedState(isClearScreenMode)
    val longPressCleanProgress by animateFloatAsState(
        targetValue = if (isLongPressPaused) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "short_long_press_clean_progress"
    )
    val clearProgress = clearScreenAnim.value.coerceIn(0f, 1f)
    val chromeVisibility = ((1f - clearProgress) * (1f - longPressCleanProgress)).coerceIn(0f, 1f)
    val isChromeHidden = isLongPressPaused || isClearScreenMode

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var cumulativeZoom = 1f
                    var pinchEngaged = false

                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2) {
                                val zoomChange = event.calculateZoom()
                                if (zoomChange > 0f && !zoomChange.isNaN()) {
                                    cumulativeZoom *= zoomChange
                                    if (!pinchEngaged && abs(cumulativeZoom - 1f) > 0.04f) {
                                        pinchEngaged = true
                                        isPinchingClear = true
                                    }
                                    if (pinchEngaged) {
                                        event.changes.forEach { it.consume() }
                                        val liveProgress = if (!currentClearScreenMode) {
                                            ((cumulativeZoom - 1.02f) / 0.28f).coerceIn(0f, 1f)
                                        } else {
                                            (1f - ((1.0f - cumulativeZoom) / 0.28f).coerceIn(0f, 1f))
                                        }
                                        scope.launch {
                                            clearScreenAnim.snapTo(liveProgress)
                                        }
                                    }
                                }
                            } else if (pinchEngaged) {
                                break
                            }
                        } while (event.changes.any { it.pressed })
                    } finally {
                        if (pinchEngaged) {
                            val curProgress = clearScreenAnim.value
                            val nextClear = if (!currentClearScreenMode) {
                                curProgress >= 0.34f
                            } else {
                                curProgress > 0.66f
                            }
                            if (nextClear != currentClearScreenMode) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            isClearScreenMode = nextClear
                            isPinchingClear = false
                            scope.launch {
                                clearScreenAnim.animateTo(
                                    targetValue = if (nextClear) 1f else 0f,
                                    animationSpec = tween(
                                        durationMillis = 420,
                                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
            .testTag("short_screen_root")
    ) {
        when {
            !hasStoragePermission && allEligibleShorts.isEmpty() -> {
                ShortPermissionEmptyState(
                    isArabic = isArabic,
                    bottomBarPadding = bottomBarPadding,
                    onGrantPermission = {
                        permissionLauncher.launch(LocalMediaScanner.getRequiredPermissions())
                    },
                    onPickVideos = {
                        visualMediaPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                )
            }

            isScanning && allEligibleShorts.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFFF2D55),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isArabic) {
                            "جاري البحث عن الفيديوهات الطولية (≤ 30 دقيقة)..."
                        } else {
                            "Scanning vertical videos (≤ 30 min)..."
                        },
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            displayedVideos.isEmpty() -> {
                ShortNoVideosEmptyState(
                    isArabic = isArabic,
                    activeFilter = activeFilter,
                    bottomBarPadding = bottomBarPadding,
                    onSwitchToAll = switchToAllAndResume,
                    onRescan = { scanShortsJob(true) },
                    onPickVideos = {
                        visualMediaPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                )
            }

            else -> {
                var endOverscrollDragPx by remember { mutableFloatStateOf(0f) }
                val wrapToStartNestedScroll = remember(displayedVideos.size) {
                    object : NestedScrollConnection {
                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            if (source == NestedScrollSource.UserInput &&
                                displayedVideos.size > 1 &&
                                pagerState.settledPage == displayedVideos.lastIndex &&
                                !pagerState.canScrollForward
                            ) {
                                if (available.y < 0f) {
                                    endOverscrollDragPx += -available.y
                                } else if (available.y > 0f) {
                                    endOverscrollDragPx = 0f
                                }
                            } else {
                                endOverscrollDragPx = 0f
                            }
                            return Offset.Zero
                        }

                        override suspend fun onPreFling(available: Velocity): Velocity {
                            if (displayedVideos.size > 1 &&
                                pagerState.settledPage == displayedVideos.lastIndex &&
                                !pagerState.canScrollForward &&
                                (available.y < -350f || endOverscrollDragPx > 120f)
                            ) {
                                endOverscrollDragPx = 0f
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scrollToFirstFromEnd()
                            } else {
                                endOverscrollDragPx = 0f
                            }
                            return Velocity.Zero
                        }
                    }
                }
                val pagerFlingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.35f,
                    snapAnimationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    flingBehavior = pagerFlingBehavior,
                    key = { index -> displayedVideos[index].uriString ?: displayedVideos[index].id },
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(wrapToStartNestedScroll)
                        .testTag("short_vertical_pager")
                ) { pageIndex ->
                    val video = displayedVideos[pageIndex]
                    val videoKey = remember(video.id, video.uriString) {
                        prefsRepo.canonicalVideoKey(video.id, video.uriString)
                    }
                    val isLiked = likedVideoKeys.contains(videoKey)
                    val isSaved = savedVideoKeys.contains(videoKey)
                    val isActivePage = pageIndex == activePageIndex
                    val isSettledPage = pageIndex == pagerState.settledPage
                    val assignedSlot = playerPool.slotForUri(video.uriString)
                    val cachedThumb = thumbnailBitmaps[video.id]
                    val thumbBitmap = cachedThumb ?: remember(video.id, video.uriString, video.bitmap) {
                        (video.bitmap ?: LocalMediaScanner.getMemoryCachedThumbnail(video.uriString))
                            ?.asImageBitmap()
                    }

                    ShortReelPage(
                        video = video,
                        thumbBitmap = thumbBitmap,
                        assignedSlot = if (isActiveTab) assignedSlot else null,
                        isActivePage = isActivePage && isActiveTab,
                        isSettledActivePage = isSettledPage && isActiveTab,
                        isPlaying = isActivePage && (assignedSlot?.isPlaying == true),
                        isUserPaused = isActivePage && isUserPaused,
                        isSpeedBoost2x = isActivePage && isSpeedBoost2x,
                        chromeVisibility = chromeVisibility,
                        clearScreenProgress = clearProgress,
                        showProgressScrubber = !(isActivePage && isLongPressPaused),
                        showPlayPauseIndicator = isSettledPage && (isUserPaused || showPlayPausePulse),
                        playPauseIsPaused = isSettledPage && isUserPaused,
                        isLiked = isLiked,
                        isSaved = isSaved,
                        isArabic = isArabic,
                        positionProvider = { if (isActivePage) positionMsState.longValue else 0L },
                        durationProvider = {
                            if (isActivePage && durationMsState.longValue > 0L) {
                                durationMsState.longValue
                            } else {
                                video.durationMs
                            }
                        },
                        bottomBarPadding = bottomBarPadding,
                        onSingleTap = {
                            if (isActivePage) {
                                isUserPaused = !isUserPaused
                                pulseIsPauseIcon = isUserPaused
                                showPlayPausePulse = true
                            }
                        },
                        onSeekDeltaMs = { deltaMs ->
                            if (isActivePage) {
                                val player = playerPool.slotForUri(video.uriString)?.player ?: return@ShortReelPage
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val dur = player.duration.takeIf { it > 0L }
                                    ?: durationMsState.longValue.takeIf { it > 0L }
                                    ?: video.durationMs.coerceAtLeast(1L)
                                val basePos = player.currentPosition.coerceAtLeast(0L)
                                val targetPos = (basePos + deltaMs).coerceIn(0L, dur)
                                positionMsState.longValue = targetPos
                                player.seekTo(targetPos)
                            }
                        },
                        onSpeed2xStart = {
                            if (isActivePage) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isSpeedBoost2x = true
                            }
                        },
                        onSpeed2xEnd = {
                            isSpeedBoost2x = false
                        },
                        onLongPressStart = {
                            if (isActivePage) {
                                isLongPressPaused = true
                            }
                        },
                        onLongPressEnd = {
                            if (isActivePage) {
                                isLongPressPaused = false
                            }
                        },
                        onToggleLike = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            likedVideoKeys = prefsRepo.toggleShortLike(video.id, video.uriString)
                        },
                        onToggleSave = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            savedVideoKeys = prefsRepo.toggleShortSaved(video.id, video.uriString)
                        },
                        onShare = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            LocalMediaScanner.shareVideo(context, video)
                        },
                        onScrubStart = { isScrubbing = true },
                        onScrubProgress = { fraction ->
                            val dur = durationMsState.longValue.takeIf { it > 0L } ?: video.durationMs
                            if (dur > 0L) {
                                positionMsState.longValue = (dur * fraction.coerceIn(0f, 1f)).toLong()
                            }
                        },
                        onScrubEnd = { fraction ->
                            val dur = durationMsState.longValue.takeIf { it > 0L } ?: video.durationMs
                            if (dur > 0L) {
                                val targetMs = (dur * fraction.coerceIn(0f, 1f)).toLong()
                                positionMsState.longValue = targetMs
                                playerPool.slotForUri(video.uriString)?.player?.seekTo(targetMs)
                            }
                            isScrubbing = false
                        }
                    )
                }
            }
        }

        // Top Reels Floating Header (glides & fades smoothly in sync with pinch/Clear Screen like Instagram)
        if (chromeVisibility > 0.005f) {
            val topSlidePx = with(LocalDensity.current) { 28.dp.toPx() }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        alpha = chromeVisibility
                        translationY = -(1f - chromeVisibility) * topSlidePx
                        val s = 0.96f + 0.04f * chromeVisibility
                        scaleX = s
                        scaleY = s
                    }
            ) {
                ShortTopOverlayBar(
                    isArabic = isArabic,
                    totalCount = strictShorts.size,
                    savedCount = savedCount,
                    likedCount = likedCount,
                    activeFilter = activeFilter,
                    isMuted = isMuted,
                    isAutoScrollEnabled = isAutoScrollEnabled,
                    isScanning = isScanning,
                    hasActiveVideo = activeVideo != null,
                    interactionsEnabled = chromeVisibility > 0.4f,
                    onSelectFilter = { nextFilter ->
                        if (nextFilter == ShortFeedFilter.ALL && activeFilter != ShortFeedFilter.ALL) {
                            switchToAllAndResume()
                        } else {
                            activeFilter = nextFilter
                        }
                    },
                    onToggleMute = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isMuted = !isMuted
                    },
                    onToggleAutoScroll = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val next = !isAutoScrollEnabled
                        isAutoScrollEnabled = next
                        prefsRepo.setShortAutoScrollEnabled(next)
                    },
                    onDeleteVideo = {
                        activeVideo?.let { target ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            videoPendingDelete = target
                        }
                    },
                    onRescan = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (hasStoragePermission) {
                            scanShortsJob(true)
                        } else {
                            permissionLauncher.launch(LocalMediaScanner.getRequiredPermissions())
                        }
                    }
                )
            }
        }

        val deleteTarget = videoPendingDelete
        if (deleteTarget != null) {
            val cleanDeleteTitle = formatCleanTitle(deleteTarget.title, hideExt = true)
            GlassAlertDialog(
                onDismissRequest = { videoPendingDelete = null },
                accentColor = Color(0xFFFF4D6D),
                title = {
                    Text(
                        text = if (isArabic) "حذف الفيديو؟" else "Delete Video?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isArabic) {
                            "سيتم حذف \"$cleanDeleteTitle\" من الجهاز نهائياً."
                        } else {
                            "\"$cleanDeleteTitle\" will be permanently removed from your device."
                        }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            videoPendingDelete = null
                            performDeleteShort(deleteTarget)
                        },
                        modifier = Modifier.testTag("short_confirm_delete_button")
                    ) {
                        Text(
                            text = if (isArabic) "حذف" else "Delete",
                            color = Color(0xFFFF4D6D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { videoPendingDelete = null },
                        modifier = Modifier.testTag("short_cancel_delete_button")
                    ) {
                        Text(text = if (isArabic) "إلغاء" else "Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun ShortTopOverlayBar(
    isArabic: Boolean,
    totalCount: Int,
    savedCount: Int,
    likedCount: Int,
    activeFilter: ShortFeedFilter,
    isMuted: Boolean,
    isAutoScrollEnabled: Boolean,
    isScanning: Boolean,
    hasActiveVideo: Boolean,
    interactionsEnabled: Boolean = true,
    onSelectFilter: (ShortFeedFilter) -> Unit,
    onToggleMute: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onDeleteVideo: () -> Unit,
    onRescan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.72f),
                        Color.Black.copy(alpha = 0.28f),
                        Color.Transparent
                    )
                )
            )
            .stableStatusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.glassContainer(
                        isCircle = true,
                        fallbackBg = Color(0xFFFF2D55).copy(alpha = 0.18f),
                        fallbackBorder = BorderStroke(1.dp, Color(0xFFFF2D55).copy(alpha = 0.55f)),
                        tintColor = Color(0xFFFF2D55),
                        accentColor = Color(0xFFFF2D55),
                        useBackdropCapture = false
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = null,
                        tint = Color(0xFFFF2D55),
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Short",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge.copy(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.6f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            )
                        )
                        Box(
                            modifier = Modifier.glassContainer(
                                isCircle = true,
                                fallbackBg = Color.White.copy(alpha = 0.16f),
                                tintColor = Color(0xFF0A0E17),
                                useBackdropCapture = false
                            )
                        ) {
                            Text(
                                text = "$totalCount",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isArabic) "طولي • ≤ 30 دقيقة" else "Vertical • ≤ 30m",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                TopGlassCircleIconButton(
                    icon = Icons.Filled.KeyboardDoubleArrowDown,
                    contentDescription = if (isArabic) "التمرير التلقائي" else "Auto-scroll",
                    tint = if (isAutoScrollEnabled) Color(0xFF00F2FE) else Color.White,
                    containerColor = if (isAutoScrollEnabled) Color(0xFF00F2FE).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.44f),
                    borderColor = if (isAutoScrollEnabled) Color(0xFF00F2FE).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.20f),
                    onClick = { if (interactionsEnabled) onToggleAutoScroll() },
                    modifier = Modifier.testTag("short_auto_scroll_button")
                )
                TopGlassCircleIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Unmute" else "Mute",
                    tint = if (isMuted) Color(0xFFFF6B6B) else Color.White,
                    onClick = { if (interactionsEnabled) onToggleMute() },
                    modifier = Modifier.testTag("short_mute_button")
                )
                TopGlassCircleIconButton(
                    icon = Icons.Filled.DeleteOutline,
                    contentDescription = if (isArabic) "حذف الفيديو" else "Delete video",
                    tint = if (hasActiveVideo) Color(0xFFFF6B6B) else Color.White.copy(alpha = 0.42f),
                    onClick = { if (interactionsEnabled && hasActiveVideo) onDeleteVideo() },
                    modifier = Modifier.testTag("short_delete_button")
                )
                TopGlassCircleIconButton(
                    icon = Icons.Filled.Refresh,
                    contentDescription = if (isArabic) "البدء من أحدث فيديو" else "Restart from newest",
                    tint = if (isScanning) Color(0xFF00F2FE) else Color.White,
                    onClick = { if (interactionsEnabled) onRescan() },
                    modifier = Modifier.testTag("short_rescan_button")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val glassEnabled = LocalLiquidGlassConfig.current.enabled
            ShortFeedFilter.entries.forEach { filter ->
                val selected = activeFilter == filter
                val count = when (filter) {
                    ShortFeedFilter.ALL -> totalCount
                    ShortFeedFilter.SAVED -> savedCount
                    ShortFeedFilter.LIKED -> likedCount
                }
                Box(
                    modifier = Modifier
                        .glassContainer(
                            isCircle = true,
                            fallbackBg = if (selected) Color.White else Color.Black.copy(alpha = 0.42f),
                            fallbackBorder = BorderStroke(
                                width = 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.24f)
                            ),
                            tintColor = if (selected && glassEnabled) Color(0xFF00F2FE) else if (!selected) Color(0xFF070A12) else null,
                            accentColor = if (selected) Color(0xFF00F2FE) else Color.White.copy(alpha = 0.55f),
                            useBackdropCapture = false
                        )
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = interactionsEnabled) { onSelectFilter(filter) }
                        .testTag("short_filter_${filter.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val contentColor = when {
                            selected && !glassEnabled -> Color.Black
                            else -> Color.White
                        }
                        Text(
                            text = if (isArabic) filter.titleAr else filter.titleEn,
                            color = contentColor,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (count > 0) {
                            Text(
                                text = "$count",
                                color = contentColor.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopGlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Black.copy(alpha = 0.44f),
    borderColor: Color = Color.White.copy(alpha = 0.20f)
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .glassContainer(
                    isCircle = true,
                    fallbackBg = containerColor,
                    fallbackBorder = BorderStroke(1.dp, borderColor),
                    tintColor = Color(0xFF070A12),
                    accentColor = tint,
                    useBackdropCapture = false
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

@OptIn(UnstableApi::class)
@Composable
private fun ShortReelPage(
    video: LocalDeviceVideo,
    thumbBitmap: ImageBitmap?,
    assignedSlot: ShortPlayerSlot?,
    isActivePage: Boolean,
    isSettledActivePage: Boolean,
    isPlaying: Boolean,
    isUserPaused: Boolean,
    isSpeedBoost2x: Boolean,
    chromeVisibility: Float,
    clearScreenProgress: Float,
    showProgressScrubber: Boolean,
    showPlayPauseIndicator: Boolean,
    playPauseIsPaused: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isArabic: Boolean,
    positionProvider: () -> Long,
    durationProvider: () -> Long,
    bottomBarPadding: Dp,
    onSingleTap: () -> Unit,
    onSeekDeltaMs: (Long) -> Unit,
    onSpeed2xStart: () -> Unit,
    onSpeed2xEnd: () -> Unit,
    onLongPressStart: () -> Unit,
    onLongPressEnd: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onScrubStart: () -> Unit,
    onScrubProgress: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit
) {
    val latestOnSingleTap by rememberUpdatedState(onSingleTap)
    val latestOnSeekDeltaMs by rememberUpdatedState(onSeekDeltaMs)
    val latestOnSpeed2xStart by rememberUpdatedState(onSpeed2xStart)
    val latestOnSpeed2xEnd by rememberUpdatedState(onSpeed2xEnd)
    val latestOnLongPressStart by rememberUpdatedState(onLongPressStart)
    val latestOnLongPressEnd by rememberUpdatedState(onLongPressEnd)
    var isHoldingLongPress by remember { mutableStateOf(false) }
    var isHolding2xSpeed by remember { mutableStateOf(false) }
    var seekFlashNonce by remember { mutableIntStateOf(0) }
    var seekFlashIsForward by remember { mutableStateOf(true) }
    var seekFlashAccumulatorSec by remember { mutableIntStateOf(0) }

    LaunchedEffect(seekFlashNonce) {
        if (seekFlashNonce > 0) {
            delay(750L)
            seekFlashAccumulatorSec = 0
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Instant Poster Thumbnail Layer (prevents black flicker while swiping)
        if (thumbBitmap != null) {
            Image(
                bitmap = thumbBitmap,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0E1118),
                                Color(0xFF06070B),
                                Color(0xFF120B18)
                            )
                        )
                    )
            )
        }

        // 2. Pre-buffered ExoPlayer TextureView Layer (mounted for active & preloaded neighbor pages)
        val assignedPlayer = assignedSlot?.player
        if (assignedPlayer != null) {
            val hasFirstFrame = assignedSlot.hasRenderedFirstFrame || assignedSlot.isPlaying
            val videoAlpha by animateFloatAsState(
                targetValue = if (hasFirstFrame) 1f else 0f,
                animationSpec = tween(durationMillis = 150),
                label = "reel_video_alpha"
            )
            val shouldKeepScreenOn = (isActivePage || isSettledActivePage) && isPlaying
            key(video.uriString ?: video.id) {
                AndroidView(
                    factory = { ctx ->
                        (LayoutInflater.from(ctx).inflate(
                            R.layout.exo_texture_player_view,
                            null,
                            false
                        ) as PlayerView).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            keepScreenOn = shouldKeepScreenOn
                            player = assignedPlayer
                        }
                    },
                    update = { playerView ->
                        if (playerView.player !== assignedPlayer) {
                            playerView.player = assignedPlayer
                        }
                        if (playerView.keepScreenOn != shouldKeepScreenOn) {
                            playerView.keepScreenOn = shouldKeepScreenOn
                        }
                    },
                    onRelease = { playerView ->
                        playerView.keepScreenOn = false
                        if (playerView.player != null) {
                            playerView.player = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = videoAlpha }
                )
            }
        }

        // 3. Reels Gesture Overlay (Tap = Play/Pause, Left/Right Double-Tap = -10s/+10s, Left/Right Long-Press = 2x Speed, Center Long-Press = Clean Preview)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(video.id) {
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    detectTapGestures(
                        onTap = { latestOnSingleTap() },
                        onDoubleTap = { tapOffset ->
                            val ratio = tapOffset.x / widthPx
                            when {
                                ratio > 0.70f -> {
                                    latestOnSeekDeltaMs(10_000L)
                                    seekFlashAccumulatorSec = if (seekFlashIsForward) seekFlashAccumulatorSec + 10 else 10
                                    seekFlashIsForward = true
                                    seekFlashNonce++
                                }
                                ratio < 0.30f -> {
                                    latestOnSeekDeltaMs(-10_000L)
                                    seekFlashAccumulatorSec = if (!seekFlashIsForward) seekFlashAccumulatorSec + 10 else 10
                                    seekFlashIsForward = false
                                    seekFlashNonce++
                                }
                                else -> latestOnSingleTap()
                            }
                        },
                        onLongPress = { pressOffset ->
                            val ratio = pressOffset.x / widthPx
                            if (ratio > 0.70f || ratio < 0.30f) {
                                isHolding2xSpeed = true
                                latestOnSpeed2xStart()
                            } else {
                                isHoldingLongPress = true
                                latestOnLongPressStart()
                            }
                        },
                        onPress = {
                            tryAwaitRelease()
                            if (isHoldingLongPress) {
                                isHoldingLongPress = false
                                latestOnLongPressEnd()
                            }
                            if (isHolding2xSpeed) {
                                isHolding2xSpeed = false
                                latestOnSpeed2xEnd()
                            }
                        }
                    )
                }
        )

        // 4b. Left/Right Double-Tap ±10s Visual Feedback Pill
        AnimatedVisibility(
            visible = seekFlashAccumulatorSec > 0,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.8f),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(if (seekFlashIsForward) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 28.dp)
        ) {
            Box(
                modifier = Modifier.glassContainer(
                    isCircle = true,
                    fallbackBg = Color.Black.copy(alpha = 0.65f),
                    fallbackBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    tintColor = Color(0xFF070A12),
                    useBackdropCapture = false
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!seekFlashIsForward) {
                        Icon(
                            imageVector = Icons.Filled.FastRewind,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = if (seekFlashIsForward) "+${seekFlashAccumulatorSec}s" else "-${seekFlashAccumulatorSec}s",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (seekFlashIsForward) {
                        Icon(
                            imageVector = Icons.Filled.FastForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 4c. 2x Speed Active Hold Pill
        AnimatedVisibility(
            visible = isSpeedBoost2x,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .padding(top = 114.dp)
        ) {
            Box(
                modifier = Modifier.glassContainer(
                    isCircle = true,
                    fallbackBg = Color.Black.copy(alpha = 0.72f),
                    fallbackBorder = BorderStroke(1.dp, Color(0xFF00F2FE).copy(alpha = 0.65f)),
                    tintColor = Color(0xFF070A12),
                    accentColor = Color(0xFF00F2FE),
                    useBackdropCapture = false
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = null,
                        tint = Color(0xFF00F2FE),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "2.0x >>",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 5. Center Play / Pause Feedback Badge
        AnimatedVisibility(
            visible = showPlayPauseIndicator && chromeVisibility > 0.5f && !isSpeedBoost2x,
            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.65f)),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.86f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .glassContainer(
                        isCircle = true,
                        fallbackBg = Color.Black.copy(alpha = 0.56f),
                        fallbackBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        tintColor = Color(0xFF070A12),
                        useBackdropCapture = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playPauseIsPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (playPauseIsPaused) "Play" else "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        // 6. Bottom Reels Metadata, Right-Side Action Bar, and Progress Scrubber
        // Uses continuous graphicsLayer + interpolated bottom gap for silky-smooth Instagram-style transitions
        val navBarBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val interpolatedScrubberBottomPad = lerp(bottomBarPadding, navBarBottomPad, clearScreenProgress)
        val scrubberAlpha by animateFloatAsState(
            targetValue = if (showProgressScrubber) 1f else 0f,
            animationSpec = tween(durationMillis = 260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
            label = "reels_scrubber_alpha"
        )
        val density = LocalDensity.current
        val metaSlidePx = with(density) { 26.dp.toPx() }
        val actionSlidePx = with(density) { 30.dp.toPx() }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // Smooth bottom scrim synced to chromeVisibility
            if (chromeVisibility > 0.005f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.35f to Color.Black.copy(alpha = 0.42f * chromeVisibility),
                                    0.75f to Color.Black.copy(alpha = 0.78f * chromeVisibility),
                                    1.0f to Color.Black.copy(alpha = 0.90f * chromeVisibility)
                                )
                            )
                        )
                )
            }

            if (chromeVisibility > 0.005f) {
                val (effW, effH) = remember(video.width, video.height, video.rotationDegrees) {
                    video.effectiveDisplayDimensions()
                }
                val cleanTitle = remember(video.title) { formatCleanTitle(video.title, hideExt = true) }
                val resolvedDurationMs = assignedSlot?.durationMs?.takeIf { it > 0L } ?: video.durationMs
                val durationLabel = remember(resolvedDurationMs, video.durationText) {
                    if (resolvedDurationMs > 0L) LocalMediaScanner.formatDuration(resolvedDurationMs) else video.durationText
                }
                val dimsLabel = remember(effW, effH) {
                    if (effW > 0 && effH > 0) "${effW}×${effH}" else "9:16"
                }
                val canClickChrome = chromeVisibility > 0.4f

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 12.dp,
                                top = 40.dp,
                                bottom = bottomBarPadding + 32.dp
                            ),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Left/Bottom Metadata Column (glides downward and fades smoothly)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 14.dp, bottom = 4.dp)
                                .graphicsLayer {
                                    alpha = chromeVisibility
                                    translationY = (1f - chromeVisibility) * metaSlidePx
                                    val s = 0.97f + 0.03f * chromeVisibility
                                    scaleX = s
                                    scaleY = s
                                },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(0xFFF58529),
                                                    Color(0xFFDD2A7B),
                                                    Color(0xFF8134AF)
                                                )
                                            )
                                        )
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF141824)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Folder,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = "@${video.folderName.replace(" ", "_").lowercase()}",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.65f),
                                                offset = Offset(0f, 1f),
                                                blurRadius = 4f
                                            )
                                        )
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ReelTagPill(text = "9:16")
                                        ReelTagPill(text = "$durationLabel • $dimsLabel")
                                    }
                                }
                            }

                            var expandedTitle by remember(video.id) { mutableStateOf(false) }
                            Text(
                                text = cleanTitle,
                                color = Color.White.copy(alpha = 0.95f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 19.sp,
                                maxLines = if (expandedTitle) 5 else 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.7f),
                                        offset = Offset(0f, 1f),
                                        blurRadius = 5f
                                    )
                                ),
                                modifier = Modifier.clickable(
                                    enabled = canClickChrome,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { expandedTitle = !expandedTitle }
                            )

                            Box(
                                modifier = Modifier.glassContainer(
                                    isCircle = true,
                                    fallbackBg = Color.Black.copy(alpha = 0.40f),
                                    fallbackBorder = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                                    tintColor = Color(0xFF070A12),
                                    accentColor = if (isPlaying) Color(0xFF00F2FE) else null,
                                    useBackdropCapture = false
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = if (isPlaying) Color(0xFF00F2FE) else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "الصوت الأصلي • ${video.folderName}"
                                        } else {
                                            "Original Audio • ${video.folderName}"
                                        },
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Right-Side Instagram Reels Action Bar (glides gently toward edge & fades)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .padding(bottom = 2.dp)
                                .graphicsLayer {
                                    alpha = chromeVisibility
                                    translationX = (1f - chromeVisibility) * actionSlidePx
                                    val s = 0.93f + 0.07f * chromeVisibility
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            ReelsActionButton(
                                icon = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                label = if (isArabic) {
                                    if (isLiked) "أعجبني" else "إعجاب"
                                } else {
                                    if (isLiked) "Liked" else "Like"
                                },
                                tint = if (isLiked) Color(0xFFFF2D55) else Color.White,
                                isActive = isLiked,
                                onClick = { if (canClickChrome) onToggleLike() },
                                testTag = "short_like_button"
                            )

                            ReelsActionButton(
                                icon = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                label = if (isArabic) {
                                    if (isSaved) "محفوظ" else "حفظ"
                                } else {
                                    if (isSaved) "Saved" else "Save"
                                },
                                tint = if (isSaved) Color(0xFFFFD60A) else Color.White,
                                isActive = isSaved,
                                onClick = { if (canClickChrome) onToggleSave() },
                                testTag = "short_save_button"
                            )

                            ReelsActionButton(
                                icon = Icons.Filled.Share,
                                label = if (isArabic) "مشاركة" else "Share",
                                tint = Color.White,
                                isActive = false,
                                onClick = { if (canClickChrome) onShare() },
                                testTag = "short_share_button"
                            )

                            ReelsRotatingAudioDisc(
                                thumbBitmap = thumbBitmap,
                                isSpinning = isPlaying && !isUserPaused
                            )
                        }
                    }
                }
            }

            if (scrubberAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = interpolatedScrubberBottomPad)
                        .graphicsLayer { alpha = scrubberAlpha }
                ) {
                    ReelsProgressScrubber(
                        positionProvider = positionProvider,
                        durationProvider = durationProvider,
                        clearScreenProgress = clearScreenProgress,
                        onScrubStart = onScrubStart,
                        onScrubProgress = onScrubProgress,
                        onScrubEnd = onScrubEnd
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelTagPill(text: String) {
    Box(
        modifier = Modifier.glassContainer(
            defaultRadiusDp = 6f,
            fallbackBg = Color.White.copy(alpha = 0.16f),
            tintColor = Color(0xFF0A0E17),
            useBackdropCapture = false
        )
    ) {
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ReelsActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    var pulseTrigger by remember { mutableIntStateOf(0) }
    val scaleAnim = remember { Animatable(1f) }
    LaunchedEffect(pulseTrigger, isActive) {
        if (pulseTrigger > 0) {
            scaleAnim.snapTo(0.76f)
            scaleAnim.animateTo(
                targetValue = 1.24f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
            )
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pulseTrigger++
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .scale(scaleAnim.value)
                .glassContainer(
                    isCircle = true,
                    fallbackBg = Color.Black.copy(alpha = 0.34f),
                    fallbackBorder = BorderStroke(
                        width = 0.8.dp,
                        color = if (isActive) tint.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.18f)
                    ),
                    tintColor = Color(0xFF070A12),
                    accentColor = tint,
                    useBackdropCapture = false
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) tint else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelSmall.copy(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(0f, 1f),
                    blurRadius = 4f
                )
            )
        )
    }
}

@Composable
private fun ReelsRotatingAudioDisc(
    thumbBitmap: ImageBitmap?,
    isSpinning: Boolean
) {
    val angle = if (isSpinning) {
        val infiniteTransition = rememberInfiniteTransition(label = "reels_disc_rotation")
        val animatedAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "disc_angle"
        )
        animatedAngle
    } else {
        0f
    }

    val discRadius = LocalLiquidGlassConfig.current.resolvedCornerDp(10f, 8f, 18f)
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer { rotationZ = angle }
            .glassContainer(
                defaultRadiusDp = discRadius,
                fallbackBg = Color(0xFF1A1D28),
                fallbackBorder = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                tintColor = Color(0xFF141824),
                useBackdropCapture = false
            ),
        contentAlignment = Alignment.Center
    ) {
        if (thumbBitmap != null) {
            Image(
                bitmap = thumbBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ReelsProgressScrubber(
    positionProvider: () -> Long,
    durationProvider: () -> Long,
    clearScreenProgress: Float = 0f,
    onScrubStart: () -> Unit,
    onScrubProgress: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    val latestOnScrubStart by rememberUpdatedState(onScrubStart)
    val latestOnScrubProgress by rememberUpdatedState(onScrubProgress)
    val latestOnScrubEnd by rememberUpdatedState(onScrubEnd)

    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 6.dp else 2.8.dp,
        animationSpec = tween(150),
        label = "reels_scrubber_height"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = lerp(14.dp, 6.dp, clearScreenProgress))
            .padding(bottom = lerp(8.dp, 2.dp, clearScreenProgress))
            .testTag("short_progress_scrubber"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val previewDurationMs = if (isDragging) durationProvider() else 0L
        if (isDragging && previewDurationMs > 0L) {
            val previewMs = (previewDurationMs * dragFraction).toLong()
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .glassContainer(
                        isCircle = true,
                        fallbackBg = Color.Black.copy(alpha = 0.78f),
                        fallbackBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        tintColor = Color(0xFF070A12),
                        useBackdropCapture = false
                    )
            ) {
                Text(
                    text = "${LocalMediaScanner.formatDuration(previewMs)} / ${LocalMediaScanner.formatDuration(previewDurationMs)}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .onSizeChanged { size ->
                        if (size.width > 0) barWidthPx = size.width.toFloat()
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                dragFraction = (startOffset.x / barWidthPx).coerceIn(0f, 1f)
                                latestOnScrubStart()
                                latestOnScrubProgress(dragFraction)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragFraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                                latestOnScrubProgress(dragFraction)
                            },
                            onDragEnd = {
                                isDragging = false
                                latestOnScrubEnd(dragFraction)
                            },
                            onDragCancel = {
                                isDragging = false
                                latestOnScrubEnd(dragFraction)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                ) {
                    val durMs = durationProvider()
                    val posMs = positionProvider()
                    val progress = if (isDragging) {
                        dragFraction
                    } else if (durMs > 0L) {
                        (posMs.toFloat() / durMs.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val radius = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        cornerRadius = radius
                    )
                    val activeW = (size.width * progress).coerceIn(0f, size.width)
                    if (activeW > 0f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    Color(0xFFFF2D55)
                                )
                            ),
                            size = Size(activeW, size.height),
                            cornerRadius = radius
                        )
                    }
                    if (isDragging) {
                        drawCircle(
                            color = Color.White,
                            radius = size.height * 1.15f,
                            center = Offset(activeW, size.height / 2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortPermissionEmptyState(
    isArabic: Boolean,
    bottomBarPadding: Dp,
    onGrantPermission: () -> Unit,
    onPickVideos: () -> Unit
) {
    val aura = MaterialTheme.aura
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
            .padding(bottom = bottomBarPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .glassContainer(
                    isCircle = true,
                    fallbackBg = Color(0xFFFF2D55).copy(alpha = 0.16f),
                    fallbackBorder = BorderStroke(1.dp, Color(0xFFFF2D55).copy(alpha = 0.45f)),
                    tintColor = Color(0xFFFF2D55),
                    accentColor = Color(0xFFFF2D55),
                    useBackdropCapture = false
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.LockOpen,
                contentDescription = null,
                tint = Color(0xFFFF2D55),
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (isArabic) "مشغل Short الطولي" else "Short Vertical Player",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isArabic) {
                "اسمح بالوصول إلى فيديوهات جهازك لتشغيل الفيديوهات المصورة طولياً والتي لا تتعدى مدتها 30 دقيقة بأسلوب الريلز."
            } else {
                "Grant video library access to play your vertical videos (30 minutes or shorter) in an Instagram Reels-style feed."
            },
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onGrantPermission,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF2D55),
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("short_grant_permission_button")
        ) {
            Text(
                text = if (isArabic) "السماح بالوصول للفيديوهات" else "Allow Video Access",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onPickVideos,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, aura.borderSubtle),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("short_pick_from_gallery_button")
        ) {
            Icon(
                imageVector = Icons.Filled.PhotoLibrary,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isArabic) "اختيار فيديو طولي من المعرض" else "Pick Vertical Video",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ShortNoVideosEmptyState(
    isArabic: Boolean,
    activeFilter: ShortFeedFilter,
    bottomBarPadding: Dp,
    onSwitchToAll: () -> Unit,
    onRescan: () -> Unit,
    onPickVideos: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp)
            .padding(bottom = bottomBarPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .glassContainer(
                    isCircle = true,
                    fallbackBg = Color.White.copy(alpha = 0.08f),
                    fallbackBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    tintColor = Color(0xFF0A0E17),
                    useBackdropCapture = false
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (activeFilter) {
                    ShortFeedFilter.SAVED -> Icons.Filled.BookmarkBorder
                    ShortFeedFilter.LIKED -> Icons.Filled.FavoriteBorder
                    ShortFeedFilter.ALL -> Icons.Filled.Timer
                },
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = when (activeFilter) {
                ShortFeedFilter.SAVED -> if (isArabic) "لا توجد فيديوهات محفوظة بعد" else "No Saved Shorts Yet"
                ShortFeedFilter.LIKED -> if (isArabic) "لا توجد فيديوهات معجب بها بعد" else "No Liked Shorts Yet"
                ShortFeedFilter.ALL -> if (isArabic) "لا توجد فيديوهات طولية مطابقة" else "No Eligible Vertical Videos"
            },
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = when (activeFilter) {
                ShortFeedFilter.SAVED -> if (isArabic) {
                    "اضغط على زر الحفظ في أي فيديو طولي لإضافته هنا."
                } else {
                    "Tap the Save button on any Short to bookmark it here."
                }
                ShortFeedFilter.LIKED -> if (isArabic) {
                    "اضغط مرتين أو استخدم زر الإعجاب لإضافة الفيديوهات هنا."
                } else {
                    "Double-tap or press Like on any Short to collect it here."
                }
                ShortFeedFilter.ALL -> if (isArabic) {
                    "هذا المشغل يعرض فقط الفيديوهات المصورة طولياً والتي لا يتعدى وقتها 30 دقيقة."
                } else {
                    "This player strictly shows vertically filmed videos that are 30 minutes or shorter."
                }
            },
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        if (activeFilter != ShortFeedFilter.ALL) {
            Button(
                onClick = onSwitchToAll,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp)
            ) {
                Text(
                    text = if (isArabic) "عرض كل الفيديوهات الطولية" else "Show All Vertical Videos",
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onPickVideos,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF2D55),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "اختيار فيديو" else "Pick Video",
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onRescan,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "إعادة الفحص" else "Rescan",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
