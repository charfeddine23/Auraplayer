package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LocalAudioTrack
import com.example.data.preferences.UserAudioPlaylist
import com.example.data.util.LocalMediaScanner
import com.example.media.ListenPlaybackManager
import com.example.media.LyricsSearchRepository
import com.example.ui.components.AuraBrandEmblemKind
import com.example.ui.components.AuraUnifiedHairlineTabStrip
import com.example.ui.components.AuraUnifiedTabItem
import com.example.ui.components.AuraUnifiedTopBanner
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.LocalAuraPalette
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ListenScreen(
    isArabic: Boolean = false,
    onBack: () -> Unit = {},
    onFullPlayerVisibilityChange: (Boolean) -> Unit = {},
    openFullPlayerTrigger: Int = 0,
    isVideoMiniPipActive: Boolean = false,
    onDynamicBottomColorsChange: (background: Color, elevated: Color) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val playbackManager = remember(context) { ListenPlaybackManager.getInstance(context) }

    val playlist by playbackManager.playlist.collectAsStateWithLifecycle()
    val currentTrackIndex by playbackManager.currentTrackIndex.collectAsStateWithLifecycle()
    val currentTrack = playlist.getOrElse(currentTrackIndex) { playbackManager.getCurrentTrack() }

    // Persistent Library Telemetry & Collections backed by ListenPlaybackManager
    val totalListenSeconds by playbackManager.totalListenSeconds.collectAsStateWithLifecycle()
    val totalPlaysCount by playbackManager.totalPlaysCount.collectAsStateWithLifecycle()
    val memberSince = playbackManager.memberSince
    val trackPlaysMap by playbackManager.trackPlaysMap.collectAsStateWithLifecycle()
    val historyIds by playbackManager.historyIds.collectAsStateWithLifecycle()
    val favoriteIds by playbackManager.favoriteIds.collectAsStateWithLifecycle()
    val downloadedIds by playbackManager.downloadedIds.collectAsStateWithLifecycle()
    val userPlaylists by playbackManager.userPlaylists.collectAsStateWithLifecycle()

    val isPlaying by playbackManager.isPlaying.collectAsStateWithLifecycle()
    val hasSelectedTrackForSession by playbackManager.hasSelectedTrackForSession.collectAsStateWithLifecycle()
    val currentPositionMs by playbackManager.currentPositionMs.collectAsStateWithLifecycle()
    val currentDurationMs by playbackManager.currentDurationMs.collectAsStateWithLifecycle()
    val currentLyricsState by playbackManager.currentLyricsState.collectAsStateWithLifecycle()
    val isShuffleEnabled by playbackManager.isShuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode by playbackManager.repeatMode.collectAsStateWithLifecycle()
    val isAutoplayInfinite by playbackManager.isAutoplayInfinite.collectAsStateWithLifecycle()
    val isCrossfadeEnabled by playbackManager.isCrossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeDurationSeconds by playbackManager.crossfadeDurationSeconds.collectAsStateWithLifecycle()

    // View & Modal States
    var showLocalMusicScreen by remember { mutableStateOf(false) }
    var showHistoryScreen by remember { mutableStateOf(false) }
    var targetActionTrack by remember { mutableStateOf<LocalAudioTrack?>(null) }
    var showFullNowPlaying by remember { mutableStateOf(false) }
    var miniPlayerCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var skipNextFullPlayerExitAnim by remember { mutableStateOf(false) }
    var launchFromMiniDisc by remember { mutableStateOf(false) }
    var isMiniDiscHandedOff by remember { mutableStateOf(false) }
    var playerOpenSessionNonce by remember { mutableIntStateOf(0) }
    var morphDockImpulseNonce by remember { mutableIntStateOf(0) }
    var activeCollectionSheet by remember { mutableStateOf<LibraryCollectionSheetType?>(null) }
    var showProfileStudioSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var activeUserPlaylist by remember { mutableStateOf<UserAudioPlaylist?>(null) }
    var showLyricsDialog by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showEditMetadataSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var showSongInfoDialog by remember { mutableStateOf(false) }
    var createPlaylistPreselectedTrackId by remember { mutableStateOf<String?>(null) }
    var createPlaylistPreselectedTrackIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var activeGroupFilter by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val snackbarMessage by playbackManager.snackbarMessage.collectAsStateWithLifecycle()
    var castDeviceName by remember { mutableStateOf(if (isArabic) "هذا الهاتف" else "This phone") }

    // Smart Sleep Timer
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    val sleepTimerMinutes by playbackManager.sleepTimerMinutes.collectAsStateWithLifecycle()
    val sleepTimerRemainingSeconds by playbackManager.sleepTimerRemainingSeconds.collectAsStateWithLifecycle()

    // Equalizer & Spatial Audio
    var showEqualizerSheet by remember { mutableStateOf(false) }
    var selectedEqualizerPreset by remember { mutableStateOf("Bass Boost") }
    val eqBands = remember { mutableStateListOf(6f, 3f, 0f, 2f, 5f) }
    var isSpatialAudioEnabled by remember { mutableStateOf(true) }
    var bassBoostPercent by remember { mutableIntStateOf(75) }

    var hasAskedNotificationPermission by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* playback proceeds either way; granted enables full notification shade banner */ }

    fun ensureNotificationPermissionPrompted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasAskedNotificationPermission) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                hasAskedNotificationPermission = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun openFullNowPlayer(fromMiniDisc: Boolean) {
        isMiniDiscHandedOff = false
        skipNextFullPlayerExitAnim = false
        launchFromMiniDisc = fromMiniDisc && miniPlayerCenterInRoot != null
        playerOpenSessionNonce++
        showFullNowPlaying = true
    }

    LaunchedEffect(openFullPlayerTrigger) {
        if (openFullPlayerTrigger > 0) {
            openFullNowPlayer(fromMiniDisc = false)
        }
    }

    fun playTrack(index: Int) {
        ensureNotificationPermissionPrompted()
        playbackManager.playTrack(index, isArabic)
    }

    fun playTrackObject(track: LocalAudioTrack) {
        ensureNotificationPermissionPrompted()
        playbackManager.playTrackObject(track, isArabic)
    }

    fun playTrackFromQueue(track: LocalAudioTrack, queue: List<LocalAudioTrack>) {
        ensureNotificationPermissionPrompted()
        playbackManager.playTrackFromQueue(track, queue, isArabic)
    }

    fun toggleCurrentPlayPause() {
        if (!isPlaying) {
            ensureNotificationPermissionPrompted()
        }
        playbackManager.toggleCurrentPlayPause(isArabic)
    }

    fun handleTrackTap(
        track: LocalAudioTrack,
        contextQueue: List<LocalAudioTrack>? = null,
        onBeforeOpenFullPlayer: () -> Unit = {}
    ) {
        val normalizedQueue = contextQueue?.distinctBy { it.id }?.takeIf { it.isNotEmpty() }
        val queueChanged = normalizedQueue != null &&
            playlist.map { it.id } != normalizedQueue.map { it.id }
        if (!queueChanged && hasSelectedTrackForSession && currentTrack.id == track.id) {
            if (!isPlaying) {
                toggleCurrentPlayPause()
            }
            onBeforeOpenFullPlayer()
            openFullNowPlayer(fromMiniDisc = false)
        } else if (normalizedQueue != null) {
            val wasSameTrack = hasSelectedTrackForSession && currentTrack.id == track.id
            playTrackFromQueue(track, normalizedQueue)
            if (wasSameTrack) {
                onBeforeOpenFullPlayer()
                openFullNowPlayer(fromMiniDisc = false)
            }
        } else {
            playTrackObject(track)
        }
    }

    fun scanDeviceAudios() {
        playbackManager.scanDeviceAudios(isArabic)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) {
            scanDeviceAudios()
        } else {
            playbackManager.showMessage(
                if (isArabic) "تم رفض إذن الوصول للملفات الصوتية" else "Audio storage permission denied"
            )
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (!uris.isNullOrEmpty()) {
            ensureNotificationPermissionPrompted()
            playbackManager.appendAndPlayPickedTracks(uris, isArabic)
        }
    }

    // Auto-scan device audio if permission is already granted & sync initial audio effects
    LaunchedEffect(Unit) {
        playbackManager.autoScanDeviceAudiosIfPermitted()
        playbackManager.updateAudioEffects(eqBands.toList(), bassBoostPercent, isSpatialAudioEnabled)
    }

    // Derived collections & stats
    val topEntry = trackPlaysMap.maxByOrNull { it.value }
    val topTrack = remember(topEntry, playlist.size, currentTrack.id) {
        playlist.firstOrNull { it.id == topEntry?.key } ?: currentTrack
    }
    val topTrackPlays = topEntry?.value ?: (if (totalPlaysCount > 0) 1 else 0)
    val minutesListened = (totalListenSeconds / 60L)
    val localTracks = playlist.filter { it.isFromDevice }
    val localDisplayTracks = if (localTracks.isNotEmpty()) localTracks else playlist.toList()
    val mostListenedLocalTrack = remember(trackPlaysMap, localDisplayTracks, topTrack) {
        val bestLocalId = trackPlaysMap
            .filterKeys { id -> localDisplayTracks.any { it.id == id } }
            .maxByOrNull { it.value }
            ?.key
        localDisplayTracks.firstOrNull { it.id == bestLocalId }
            ?: localDisplayTracks.firstOrNull()
            ?: topTrack
    }
    val historyTracks = historyIds.mapNotNull { id -> playlist.firstOrNull { it.id == id } }
    val favoriteTracks = playlist.filter { favoriteIds.contains(it.id) }

    LaunchedEffect(showFullNowPlaying) {
        if (!showFullNowPlaying) {
            launchFromMiniDisc = false
            isMiniDiscHandedOff = false
        }
        onFullPlayerVisibilityChange(showFullNowPlaying)
    }

    DisposableEffect(Unit) {
        onDispose { onFullPlayerVisibilityChange(false) }
    }

    val baseAura = MaterialTheme.aura
    var currentCoverBitmap by remember(currentTrack.id, currentTrack.audioUri, currentTrack.albumArtUri) {
        mutableStateOf<Bitmap?>(null)
    }
    LaunchedEffect(currentTrack.id, currentTrack.audioUri, currentTrack.albumArtUri) {
        currentCoverBitmap = if (currentTrack.isFromDevice && (currentTrack.audioUri != null || currentTrack.albumArtUri != null)) {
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

    val albumPalette = rememberAnimatedAlbumPalette(
        context = context,
        track = currentTrack,
        coverBitmap = currentCoverBitmap,
        aura = baseAura
    )
    val coverAdaptedAura = remember(baseAura, albumPalette) {
        rememberCoverAdaptedAuraPalette(baseAura = baseAura, albumPalette = albumPalette)
    }

    LaunchedEffect(coverAdaptedAura.background, coverAdaptedAura.surfaceElevated) {
        onDynamicBottomColorsChange(coverAdaptedAura.background, coverAdaptedAura.surfaceElevated)
    }

    val bottomDockPadding = LocalFloatingBottomBarPadding.current
    val libraryContentAlpha by animateFloatAsState(
        targetValue = if (showFullNowPlaying) 0f else 1f,
        animationSpec = tween(durationMillis = if (showFullNowPlaying) 110 else 190),
        label = "listen_library_content_alpha"
    )
    CompositionLocalProvider(LocalAuraPalette provides coverAdaptedAura) {
    val aura = MaterialTheme.aura
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("listen_screen")
    ) {
        if (libraryContentAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = libraryContentAlpha }
            ) {
                ListenCoverAmbientBackdrop(
                    currentTrack = currentTrack,
                    coverBitmap = currentCoverBitmap,
                    palette = albumPalette,
                    isPlaying = isPlaying,
                    isDark = baseAura.isDark,
                    lightBaseBackground = baseAura.background
                )
            }
        }

        val headerPalette = rememberAuraUnifiedHeaderPalette()

        // Main Library Surface themed with active AuraTheme + unified Watch-matched top banner
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = libraryContentAlpha }
        ) {
            AuraUnifiedTopBanner(
                palette = headerPalette,
                emblemKind = AuraBrandEmblemKind.LISTEN,
                brandTitle = if (isArabic) "أورا ليسن" else "AuraListen",
                isArabic = isArabic
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showHistoryScreen = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listen_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = if (isArabic) "سجل الاستماع" else "Listening History",
                        tint = if (showHistoryScreen) headerPalette.accentAmber else headerPalette.textPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(23.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showProfileStudioSheet = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listen_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = if (isArabic) "الاستوديو وإعدادات الصوت" else "Audio Studio",
                        tint = if (showProfileStudioSheet) headerPalette.accentAmber else headerPalette.textPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            val listenTabs = remember(isArabic, localTracks.size, favoriteTracks.size) {
                listOf(
                    AuraUnifiedTabItem(
                        id = "library",
                        label = if (isArabic) "المكتبة" else "Library",
                        activeLabel = if (isArabic) "المكتبة" else "LIBRARY",
                        isSelected = true,
                        testTag = "listen_tab_library",
                        onClick = {}
                    ),
                    AuraUnifiedTabItem(
                        id = "local",
                        label = if (isArabic) "محلي (${localTracks.size})" else "Local (${localTracks.size})",
                        testTag = "listen_tab_local",
                        onClick = { showLocalMusicScreen = true }
                    ),
                    AuraUnifiedTabItem(
                        id = "liked",
                        label = if (isArabic) "المفضلة (${favoriteTracks.size})" else "Liked (${favoriteTracks.size})",
                        testTag = "listen_tab_liked",
                        onClick = { activeCollectionSheet = LibraryCollectionSheetType.FAVORITES }
                    ),
                    AuraUnifiedTabItem(
                        id = "history",
                        label = if (isArabic) "السجل" else "History",
                        testTag = "listen_tab_history",
                        onClick = { showHistoryScreen = true }
                    ),
                    AuraUnifiedTabItem(
                        id = "studio",
                        label = if (isArabic) "الاستوديو" else "Studio",
                        testTag = "listen_tab_studio",
                        onClick = { showProfileStudioSheet = true }
                    )
                )
            }

            AuraUnifiedHairlineTabStrip(
                palette = headerPalette,
                tabs = listenTabs,
                isArabic = isArabic
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(top = 12.dp, bottom = bottomDockPadding + 92.dp)
                ) {
                    item {
                        ListeningExperienceCarousel(
                            isArabic = isArabic,
                            minutesListened = minutesListened,
                            totalPlays = totalPlaysCount,
                            memberSince = memberSince,
                            topTrack = topTrack,
                            topTrackPlays = topTrackPlays,
                            libraryTrackCount = playlist.size,
                            onTopSongClick = {
                                handleTrackTap(topTrack)
                            },
                            onStatsCardClick = {
                                showProfileStudioSheet = true
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    item {
                        LibraryMenuSection(
                            isArabic = isArabic,
                            localMusicCount = localTracks.size,
                            likedSongsCount = favoriteTracks.size,
                            onLocalMusicClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showLocalMusicScreen = true
                            },
                            onLikedSongsClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeCollectionSheet = LibraryCollectionSheetType.FAVORITES
                            }
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                    }

                    item {
                        LibraryPlaylistsSection(
                            isArabic = isArabic,
                            playlists = userPlaylists,
                            onNewPlaylistClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                createPlaylistPreselectedTrackId = null
                                createPlaylistPreselectedTrackIds = emptyList()
                                showCreatePlaylistDialog = true
                            },
                            onOpenUserPlaylist = { selected ->
                                activeUserPlaylist = selected
                            }
                        )
                    }
                }
            }
        }

        // Full-Screen Local Music Hub
        AnimatedVisibility(
            visible = showLocalMusicScreen,
            enter = fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            LocalMusicScreen(
                isArabic = isArabic,
                tracks = localDisplayTracks,
                mostListenedTrack = mostListenedLocalTrack,
                currentTrackId = if (hasSelectedTrackForSession) currentTrack.id else "",
                userPlaylists = userPlaylists,
                favoriteIds = favoriteIds,
                onBack = { showLocalMusicScreen = false },
                onPlayTrack = { track, orderedTracks ->
                    handleTrackTap(track, contextQueue = orderedTracks)
                },
                onPlaySequential = { candidateTracks ->
                    if (candidateTracks.isNotEmpty()) {
                        playbackManager.setShuffleEnabled(false, isArabic = isArabic, showToast = false)
                        playTrackFromQueue(candidateTracks.first(), candidateTracks)
                    }
                },
                onShufflePlay = { candidateTracks ->
                    if (candidateTracks.isNotEmpty()) {
                        playbackManager.setShuffleEnabled(true, isArabic = isArabic, showToast = true)
                        val picked = candidateTracks.random()
                        playTrackFromQueue(picked, candidateTracks)
                    }
                },
                onOpenProfileStudio = { showProfileStudioSheet = true },
                onScanDeviceMusic = {
                    if (!LocalMediaScanner.hasStorageOrAudioPermission(context)) {
                        permissionLauncher.launch(LocalMediaScanner.getAudioPermissions())
                    } else {
                        scanDeviceAudios()
                    }
                },
                onOpenAudioFilePicker = { audioFilePicker.launch(arrayOf("audio/*")) },
                onOpenFavoritesPlaylist = {
                    activeCollectionSheet = LibraryCollectionSheetType.FAVORITES
                },
                onOpenUserPlaylist = { selected ->
                    activeUserPlaylist = selected
                },
                activeTrack = currentTrack,
                activeCoverBitmap = currentCoverBitmap,
                albumPalette = albumPalette,
                isPlaying = isPlaying,
                onMissingCoverResolve = { missingTrack ->
                    playbackManager.ensureHighResCoverForTrack(
                        track = missingTrack,
                        forceRefresh = false,
                        isArabic = isArabic
                    )
                }
            )
        }

        // Full-Screen Listening History Screen (opened from Library History button)
        AnimatedVisibility(
            visible = showHistoryScreen,
            enter = fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            ListenHistoryScreen(
                isArabic = isArabic,
                tracks = historyTracks,
                currentTrackId = if (hasSelectedTrackForSession) currentTrack.id else "",
                isPlaying = isPlaying,
                downloadedIds = downloadedIds,
                favoriteIds = favoriteIds,
                onBack = { showHistoryScreen = false },
                onPlayTrack = { track, orderedTracks ->
                    handleTrackTap(track, contextQueue = orderedTracks)
                },
                onPlaySequential = { candidateTracks ->
                    if (candidateTracks.isNotEmpty()) {
                        playbackManager.setShuffleEnabled(false, isArabic = isArabic, showToast = false)
                        playTrackFromQueue(candidateTracks.first(), candidateTracks)
                    }
                },
                onShufflePlay = { candidateTracks ->
                    if (candidateTracks.isNotEmpty()) {
                        playbackManager.setShuffleEnabled(true, isArabic = isArabic, showToast = true)
                        val picked = candidateTracks.random()
                        playTrackFromQueue(picked, candidateTracks)
                    }
                },
                onToggleDownload = { track ->
                    playbackManager.toggleDownloaded(track.id, isArabic)
                },
                onToggleBatchDownload = { candidateTracks, saveAll ->
                    playbackManager.toggleBatchDownloaded(
                        trackIds = candidateTracks.map { it.id },
                        saveAll = saveAll,
                        isArabic = isArabic
                    )
                },
                onQueueNext = { track ->
                    playbackManager.queueTrackNext(track, isArabic)
                },
                onAddToQueue = { track ->
                    playbackManager.appendToQueue(track, isArabic)
                },
                onAddToPlaylist = { track ->
                    targetActionTrack = track
                    showAddToPlaylistSheet = true
                },
                onToggleFavorite = { track ->
                    playbackManager.toggleFavorite(track.id, isArabic)
                },
                onEditMetadata = { track ->
                    targetActionTrack = track
                    showEditMetadataSheet = true
                },
                onRemoveFromHistory = { track ->
                    playbackManager.removeFromHistory(track.id, isArabic)
                },
                onClearAllHistory = {
                    playbackManager.clearHistory(isArabic)
                },
                onOpenProfileStudio = { showProfileStudioSheet = true },
                onMissingCoverResolve = { missingTrack ->
                    playbackManager.ensureHighResCoverForTrack(
                        track = missingTrack,
                        forceRefresh = false,
                        isArabic = isArabic
                    )
                }
            )
        }

        // Floating Glassy Vinyl Disc Mini-Player anchored above the bottom navigation bar
        val showMiniDiscOverlay = !showFullNowPlaying || (launchFromMiniDisc && !isMiniDiscHandedOff)
        AnimatedVisibility(
            visible = showMiniDiscOverlay,
            enter = if (skipNextFullPlayerExitAnim) {
                EnterTransition.None
            } else {
                fadeIn(animationSpec = tween(durationMillis = 180, delayMillis = 110))
            },
            exit = ExitTransition.None,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .zIndex(if (showFullNowPlaying) 5f else 15f)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (isVideoMiniPipActive) Alignment.BottomStart else Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier.padding(
                        start = if (isVideoMiniPipActive) 16.dp else 0.dp,
                        end = if (isVideoMiniPipActive) 0.dp else 16.dp,
                        bottom = bottomDockPadding + 10.dp
                    )
                ) {
                    FloatingMiniPlayerCircleButton(
                        track = currentTrack,
                        isPlaying = isPlaying,
                        isArabic = isArabic,
                        dockImpulseNonce = morphDockImpulseNonce,
                        hasMultipleTracks = playlist.size > 1,
                        onSwipeNext = {
                            ensureNotificationPermissionPrompted()
                            playbackManager.skipNext(isArabic)
                        },
                        onSwipePrevious = {
                            ensureNotificationPermissionPrompted()
                            playbackManager.skipPrevious(isArabic)
                        },
                        onOpenFullPlayer = {
                            if (!showFullNowPlaying) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                openFullNowPlayer(fromMiniDisc = true)
                            }
                        },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            if (!showFullNowPlaying) {
                                val bounds = coords.boundsInRoot()
                                if (bounds.width > 10f && bounds.height > 10f) {
                                    miniPlayerCenterInRoot = bounds.center
                                }
                            }
                        }
                    )
                }
            }
        }

        // Full-Screen Immersive Now Playing Overlay
        AnimatedVisibility(
            visible = showFullNowPlaying,
            enter = if (launchFromMiniDisc) {
                EnterTransition.None
            } else {
                slideInVertically(
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    ),
                    initialOffsetY = { it }
                )
            },
            exit = if (skipNextFullPlayerExitAnim) {
                ExitTransition.None
            } else {
                slideOutVertically(
                    animationSpec = tween(
                        durationMillis = 240,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    ),
                    targetOffsetY = { it }
                )
            },
            modifier = Modifier.zIndex(30f)
        ) {
            androidx.compose.runtime.key(playerOpenSessionNonce) {
            ListenNowPlayingOverlay(
                isArabic = isArabic,
                currentTrack = currentTrack,
                playlist = playlist,
                currentTrackIndex = currentTrackIndex,
                isPlaying = isPlaying,
                isFavorite = favoriteIds.contains(currentTrack.id),
                currentPositionMs = currentPositionMs,
                currentDurationMs = currentDurationMs,
                lyricsState = currentLyricsState,
                castDeviceName = castDeviceName,
                miniPlayerTargetCenterInRoot = miniPlayerCenterInRoot,
                entryFromMiniDisc = launchFromMiniDisc,
                openSessionId = playerOpenSessionNonce,
                onEntryMorphReady = {
                    isMiniDiscHandedOff = true
                },
                onCollapse = {
                    skipNextFullPlayerExitAnim = false
                    showFullNowPlaying = false
                },
                onCollapseByMorph = {
                    skipNextFullPlayerExitAnim = true
                    morphDockImpulseNonce++
                    showFullNowPlaying = false
                },
                onSeekDrag = { pos ->
                    playbackManager.setDraggingSlider(true, pos)
                },
                onSeekFinish = {
                    playbackManager.commitSliderDrag()
                },
                onSeekDirectMs = { ms ->
                    playbackManager.seekTo(ms)
                },
                onPlayPause = { toggleCurrentPlayPause() },
                onSkipPrevious = {
                    ensureNotificationPermissionPrompted()
                    playbackManager.skipPrevious(isArabic)
                },
                onSkipNext = {
                    ensureNotificationPermissionPrompted()
                    playbackManager.skipNext(isArabic)
                },
                onSelectQueueIndex = { idx ->
                    playTrack(idx)
                },
                onRemoveQueueIndex = { idx ->
                    playbackManager.removeFromQueue(idx, isArabic)
                },
                onToggleFavorite = {
                    playbackManager.toggleFavorite(currentTrack.id, isArabic)
                },
                onOpenOptions = { showOptionsSheet = true },
                onOpenLyricsSearch = { showLyricsDialog = true },
                onEditMetadata = { showEditMetadataSheet = true },
                isDownloaded = downloadedIds.contains(currentTrack.id),
                sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                onAddToPlaylistClick = { showAddToPlaylistSheet = true },
                onStartSmartMix = {
                    playbackManager.startSmartMixFromTrack(currentTrack, isArabic)
                },
                onPlayNext = {
                    playbackManager.queueTrackNext(currentTrack, isArabic)
                },
                onAddToQueue = {
                    playbackManager.appendToQueue(currentTrack, isArabic)
                },
                onToggleDownload = {
                    playbackManager.toggleDownloaded(currentTrack.id, isArabic)
                },
                onOpenAlbumTracks = {
                    val albumKey = currentTrack.album.ifBlank { currentTrack.folderName }
                    activeGroupFilter = Pair(albumKey, true)
                },
                onOpenArtistTracks = {
                    activeGroupFilter = Pair(currentTrack.artist, false)
                },
                onOpenSongInfo = { showSongInfoDialog = true },
                onOpenSleepTimer = { showSleepTimerSheet = true },
                onOpenEqualizer = { showEqualizerSheet = true },
                onDownloadHdCover = {
                    playbackManager.ensureHighResCoverForTrack(
                        track = currentTrack,
                        forceRefresh = true,
                        isArabic = isArabic
                    )
                },
                isShuffleEnabled = isShuffleEnabled,
                repeatMode = repeatMode,
                isAutoplayInfinite = isAutoplayInfinite,
                onToggleShuffle = {
                    playbackManager.toggleShuffleMode(isArabic)
                },
                onCycleRepeat = {
                    playbackManager.cycleRepeatMode(isArabic)
                },
                onToggleAutoplayInfinite = {
                    playbackManager.toggleAutoplayInfinite(isArabic)
                },
                onMoveQueueItem = { fromIdx, toIdx ->
                    playbackManager.moveQueueItem(fromIdx, toIdx)
                },
                onRemoveQueueIndices = { indices ->
                    playbackManager.removeQueueIndices(indices, isArabic)
                },
                onSaveQueueAsPlaylist = {
                    createPlaylistPreselectedTrackId = null
                    createPlaylistPreselectedTrackIds = playlist.map { it.id }
                    showCreatePlaylistDialog = true
                },
                onCastClick = {
                    if (!openSystemAudioOrCastSettings(context, preferCast = true)) {
                        playbackManager.showMessage(
                            if (isArabic) "إعدادات البث اللاسلكي غير مدعومة على هذا الجهاز"
                            else "Wireless Cast settings are unavailable on this device"
                        )
                    }
                }
            )
            }
        }

        // Toast Feedback Banner
        val toastText = snackbarMessage
        if (toastText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(45f)
                    .stableStatusBarsPadding()
                    .padding(start = 24.dp, top = 64.dp, end = 24.dp)
                    .glassContainer(
                        defaultRadiusDp = 14f,
                        fallbackBg = aura.dialogBg.copy(alpha = maxOf(aura.dialogBg.alpha, 0.95f)),
                        fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
                        useBackdropCapture = true,
                        minOpacity = 0.95f
                    )
            ) {
                Text(
                    text = toastText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
            }
        }

        // Collection Sheet (History / Liked Songs)
        val sheetType = activeCollectionSheet
        if (sheetType != null) {
            val collectionTracks = when (sheetType) {
                LibraryCollectionSheetType.HISTORY -> historyTracks
                LibraryCollectionSheetType.FAVORITES -> favoriteTracks
            }
            LibraryTrackCollectionSheet(
                type = sheetType,
                isArabic = isArabic,
                tracks = collectionTracks,
                currentTrackId = if (hasSelectedTrackForSession) currentTrack.id else "",
                isPlaying = isPlaying,
                downloadedIds = downloadedIds,
                onDismiss = { activeCollectionSheet = null },
                onPlayTrack = { track ->
                    handleTrackTap(track, contextQueue = collectionTracks) {
                        activeCollectionSheet = null
                    }
                },
                onToggleDownload = { track ->
                    playbackManager.toggleDownloaded(track.id, isArabic)
                }
            )
        }

        // Listener Profile & Studio Sheet
        if (showProfileStudioSheet) {
            LibraryProfileAndStudioSheet(
                isArabic = isArabic,
                minutesListened = minutesListened,
                totalPlays = totalPlaysCount,
                memberSince = memberSince,
                playlistsCount = userPlaylists.size,
                onDismiss = { showProfileStudioSheet = false },
                onOpenEqualizer = { showEqualizerSheet = true },
                onOpenSleepTimer = { showSleepTimerSheet = true },
                onOpenFiles = { audioFilePicker.launch(arrayOf("audio/*")) },
                onScanDeviceMusic = {
                    if (!LocalMediaScanner.hasStorageOrAudioPermission(context)) {
                        permissionLauncher.launch(LocalMediaScanner.getAudioPermissions())
                    } else {
                        scanDeviceAudios()
                    }
                }
            )
        }

        // Create New Playlist Dialog
        if (showCreatePlaylistDialog) {
            CreateAudioPlaylistDialog(
                isArabic = isArabic,
                availableTracks = playlist.toList(),
                initialSelectedTrackId = createPlaylistPreselectedTrackId,
                initialSelectedTrackIds = createPlaylistPreselectedTrackIds,
                onDismiss = {
                    showCreatePlaylistDialog = false
                    createPlaylistPreselectedTrackId = null
                    createPlaylistPreselectedTrackIds = emptyList()
                },
                onCreate = { name, trackIds ->
                    val newPlaylist = UserAudioPlaylist(
                        id = "pl_${System.currentTimeMillis()}",
                        name = name,
                        trackIds = trackIds
                    )
                    val updated = listOf(newPlaylist) + userPlaylists
                    playbackManager.saveUserPlaylists(updated)
                    showCreatePlaylistDialog = false
                    createPlaylistPreselectedTrackId = null
                    createPlaylistPreselectedTrackIds = emptyList()
                    playbackManager.showMessage(
                        if (isArabic) "تم إنشاء القائمة: $name" else "Created playlist: $name"
                    )
                }
            )
        }

        // Selected Playlist Detail Sheet
        val viewingPlaylist = activeUserPlaylist
        if (viewingPlaylist != null) {
            val resolvedTracks = viewingPlaylist.trackIds.mapNotNull { tid ->
                playlist.firstOrNull { it.id == tid }
            }
            UserPlaylistDetailSheet(
                playlist = viewingPlaylist,
                tracks = resolvedTracks,
                isArabic = isArabic,
                onDismiss = { activeUserPlaylist = null },
                onPlayTrack = { track ->
                    handleTrackTap(track, contextQueue = resolvedTracks) {
                        activeUserPlaylist = null
                    }
                },
                onDeletePlaylist = {
                    val updated = userPlaylists.filterNot { it.id == viewingPlaylist.id }
                    playbackManager.saveUserPlaylists(updated)
                    activeUserPlaylist = null
                    playbackManager.showMessage(
                        if (isArabic) "تم حذف القائمة" else "Playlist deleted"
                    )
                }
            )
        }

        if (showLyricsDialog) {
            val initialSearchQuery = remember(currentTrack.id, currentTrack.title, currentTrack.artist) {
                val (cleanTitle, cleanArtist) = LyricsSearchRepository
                    .getInstance(context)
                    .normalizeQueryMetadata(currentTrack.title, currentTrack.artist)
                listOf(cleanArtist, cleanTitle).filter { it.isNotBlank() }.joinToString(" ")
                    .ifBlank { currentTrack.title }
            }
            LyricsSearchBottomSheet(
                isArabic = isArabic,
                track = currentTrack,
                initialQuery = initialSearchQuery,
                onDismiss = { showLyricsDialog = false },
                onSearchOnline = { q -> playbackManager.searchLyricsCatalog(q) },
                onRetryAutoSearch = {
                    playbackManager.ensureLyricsForTrack(currentTrack, forceRefresh = true)
                },
                onApplyResult = { result ->
                    playbackManager.applySearchedLyrics(result, isArabic)
                }
            )
        }

        if (showOptionsSheet) {
            SongOptionsBottomSheet(
                isArabic = isArabic,
                track = currentTrack,
                isDownloaded = downloadedIds.contains(currentTrack.id),
                onDismiss = { showOptionsSheet = false },
                onScanDeviceMusic = {
                    if (!LocalMediaScanner.hasStorageOrAudioPermission(context)) {
                        permissionLauncher.launch(LocalMediaScanner.getAudioPermissions())
                    } else {
                        scanDeviceAudios()
                    }
                },
                onOpenFiles = {
                    if (!LocalMediaScanner.hasStorageOrAudioPermission(context)) {
                        permissionLauncher.launch(LocalMediaScanner.getAudioPermissions())
                    } else {
                        audioFilePicker.launch(arrayOf("audio/*"))
                    }
                },
                onOpenEqualizer = { showEqualizerSheet = true },
                onOpenLyricsSearch = { showLyricsDialog = true },
                onEditMetadata = { showEditMetadataSheet = true },
                onDownloadHdCover = {
                    playbackManager.ensureHighResCoverForTrack(
                        track = currentTrack,
                        forceRefresh = true,
                        isArabic = isArabic
                    )
                },
                onToggleDownload = {
                    playbackManager.toggleDownloaded(currentTrack.id, isArabic)
                },
                onAddToPlaylistClick = { showCreatePlaylistDialog = true },
                onPlayNext = {
                    playbackManager.queueTrackNext(currentTrack, isArabic)
                },
                onOpenSleepTimer = { showSleepTimerSheet = true },
                onShowMessage = { msg -> playbackManager.showMessage(msg) }
            )
        }

        if (showEditMetadataSheet) {
            val editTarget = targetActionTrack ?: currentTrack
            EditSongMetadataSheet(
                isArabic = isArabic,
                track = editTarget,
                onDismiss = {
                    showEditMetadataSheet = false
                    targetActionTrack = null
                },
                onDownloadHdCover = {
                    playbackManager.ensureHighResCoverForTrack(
                        track = editTarget,
                        forceRefresh = true,
                        isArabic = isArabic
                    )
                },
                onResetMetadata = {
                    playbackManager.resetTrackMetadata(editTarget, isArabic)
                },
                onSaveMetadata = { newTitle, newArtist, newAlbum, pickedCoverUri ->
                    playbackManager.updateTrackMetadata(
                        track = editTarget,
                        newTitle = newTitle,
                        newArtist = newArtist,
                        newAlbum = newAlbum,
                        pickedCoverUri = pickedCoverUri,
                        isArabic = isArabic
                    )
                }
            )
        }

        if (showAddToPlaylistSheet) {
            val playlistTarget = targetActionTrack ?: currentTrack
            AddTrackToPlaylistSheet(
                isArabic = isArabic,
                track = playlistTarget,
                playlists = userPlaylists,
                onDismiss = {
                    showAddToPlaylistSheet = false
                    targetActionTrack = null
                },
                onSelectPlaylist = { targetPlaylist ->
                    if (!targetPlaylist.trackIds.contains(playlistTarget.id)) {
                        val updated = userPlaylists.map { pl ->
                            if (pl.id == targetPlaylist.id) {
                                pl.copy(trackIds = pl.trackIds + playlistTarget.id)
                            } else pl
                        }
                        playbackManager.saveUserPlaylists(updated)
                        playbackManager.showMessage(
                            if (isArabic) "تمت الإضافة إلى ${targetPlaylist.name}"
                            else "Added to ${targetPlaylist.name}"
                        )
                    } else {
                        playbackManager.showMessage(
                            if (isArabic) "الأغنية موجودة بالفعل في ${targetPlaylist.name}"
                            else "Already in ${targetPlaylist.name}"
                        )
                    }
                },
                onCreateNewPlaylist = {
                    createPlaylistPreselectedTrackId = playlistTarget.id
                    showCreatePlaylistDialog = true
                }
            )
        }

        if (showSongInfoDialog) {
            SongInfoDetailsDialog(
                isArabic = isArabic,
                track = currentTrack,
                isDownloaded = downloadedIds.contains(currentTrack.id),
                onDismiss = { showSongInfoDialog = false },
                onEditMetadata = { showEditMetadataSheet = true }
            )
        }

        val groupFilter = activeGroupFilter
        if (groupFilter != null) {
            val (filterName, isAlbumFilter) = groupFilter
            val matchingTracks = remember(playlist, filterName, isAlbumFilter) {
                val target = filterName.trim().lowercase()
                playlist.filter { item ->
                    if (isAlbumFilter) {
                        val itemAlbum = item.album.ifBlank { item.folderName }.trim().lowercase()
                        itemAlbum == target
                    } else {
                        item.artist.trim().lowercase() == target
                    }
                }.ifEmpty { listOf(currentTrack) }
            }
            FilteredTracksCollectionSheet(
                title = filterName.ifBlank {
                    if (isArabic) "الموسيقى المحلية" else "Local Music"
                },
                subtitle = if (isAlbumFilter) {
                    if (isArabic) "الألبوم" else "Album"
                } else {
                    if (isArabic) "الفنان" else "Artist"
                },
                isArabic = isArabic,
                tracks = matchingTracks,
                currentTrackId = if (hasSelectedTrackForSession) currentTrack.id else "",
                isPlaying = isPlaying,
                downloadedIds = downloadedIds,
                onDismiss = { activeGroupFilter = null },
                onPlayTrack = { selected ->
                    handleTrackTap(selected, contextQueue = matchingTracks) {
                        activeGroupFilter = null
                    }
                },
                onToggleDownload = { selected ->
                    playbackManager.toggleDownloaded(selected.id, isArabic)
                }
            )
        }

        if (showSleepTimerSheet) {
            SleepTimerBottomSheet(
                isArabic = isArabic,
                sleepTimerMinutes = sleepTimerMinutes,
                sleepTimerRemainingSeconds = sleepTimerRemainingSeconds,
                onDismiss = { showSleepTimerSheet = false },
                onSelectMinutes = { minutes, label ->
                    showSleepTimerSheet = false
                    playbackManager.setSleepTimer(minutes, label, isArabic)
                }
            )
        }

        if (showEqualizerSheet) {
            EqualizerBottomSheet(
                isArabic = isArabic,
                selectedPreset = selectedEqualizerPreset,
                eqBands = eqBands,
                isSpatialAudioEnabled = isSpatialAudioEnabled,
                bassBoostPercent = bassBoostPercent,
                isCrossfadeEnabled = isCrossfadeEnabled,
                crossfadeDurationSeconds = crossfadeDurationSeconds,
                onDismiss = { showEqualizerSheet = false },
                onSelectPreset = { preset ->
                    selectedEqualizerPreset = preset
                    when (preset) {
                        "Bass Boost" -> {
                            eqBands[0] = 8f; eqBands[1] = 5f; eqBands[2] = 0f; eqBands[3] = 2f; eqBands[4] = 4f
                            bassBoostPercent = 85
                        }
                        "Vocal" -> {
                            eqBands[0] = -2f; eqBands[1] = 2f; eqBands[2] = 7f; eqBands[3] = 4f; eqBands[4] = 1f
                            bassBoostPercent = 30
                        }
                        "Flat" -> {
                            eqBands[0] = 0f; eqBands[1] = 0f; eqBands[2] = 0f; eqBands[3] = 0f; eqBands[4] = 0f
                            bassBoostPercent = 50
                        }
                        "Electronic" -> {
                            eqBands[0] = 6f; eqBands[1] = 4f; eqBands[2] = -1f; eqBands[3] = 3f; eqBands[4] = 7f
                            bassBoostPercent = 80
                        }
                        "Custom" -> Unit
                    }
                    playbackManager.updateAudioEffects(eqBands.toList(), bassBoostPercent, isSpatialAudioEnabled)
                },
                onToggleSpatialAudio = { enabled ->
                    isSpatialAudioEnabled = enabled
                    playbackManager.updateAudioEffects(eqBands.toList(), bassBoostPercent, enabled)
                },
                onBassBoostChange = {
                    bassBoostPercent = it
                    playbackManager.updateAudioEffects(eqBands.toList(), it, isSpatialAudioEnabled)
                },
                onToggleCrossfade = { enabled ->
                    playbackManager.setCrossfadeEnabled(enabled, isArabic)
                },
                onCrossfadeDurationChange = { seconds ->
                    playbackManager.setCrossfadeDurationSeconds(seconds)
                }
            )
        }
    }
    }
}

private fun openSystemAudioOrCastSettings(context: Context, preferCast: Boolean): Boolean {
    val actions = if (preferCast) {
        listOf(
            Settings.ACTION_CAST_SETTINGS,
            "android.settings.WIFI_DISPLAY_SETTINGS",
            Settings.ACTION_BLUETOOTH_SETTINGS,
            Settings.ACTION_SOUND_SETTINGS
        )
    } else {
        listOf(
            Settings.ACTION_BLUETOOTH_SETTINGS,
            Settings.ACTION_SOUND_SETTINGS
        )
    }
    for (action in actions) {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (launched) return true
    }
    return false
}
