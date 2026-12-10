package com.example

import android.app.Activity
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.app.SearchManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Rational
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.isActive
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.MediaItem
import com.example.data.update.AppUpdateChecker
import com.example.data.update.AppUpdateInfo
import com.example.data.update.PlayInAppUpdateController
import com.example.data.update.PlayUpdateCheckOutcome
import com.example.data.update.UpdateCheckResult
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ExoVideoPlayer

import com.example.ui.components.BottomEdgeFadeInGlass
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.NavDestination
import com.example.ui.components.VideoPulseBottomBar
import com.example.ui.components.VideoPulseNavigationRail
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MilestoneRoadmapScreen
import com.example.ui.screens.MimicSanctuaryScreen
import com.example.ui.screens.MySpaceScreen
import com.example.ui.screens.ListenScreen
import com.example.ui.screens.ShieldFarmingScreen
import com.example.ui.screens.ShortScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.SystemSettingsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.WatchScreen
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.AuraPowerSaveState
import com.example.ui.theme.LiquidGlassBackdropHolder
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassBackdrop
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalStableStatusBarTop
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StoreTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.resolvedCornerDp
import com.example.ui.theme.rememberStableStatusBarTopDp
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_PIP_CONTROL = "com.example.action.PIP_CONTROL"
        const val EXTRA_PIP_CONTROL_TYPE = "control_type"
        const val PIP_CMD_TOGGLE_PLAY = "TOGGLE_PLAY"
        const val PIP_CMD_REWIND_10 = "REWIND_10"
        const val PIP_CMD_FORWARD_10 = "FORWARD_10"
        private val AUDIO_EXTENSIONS = setOf(
            ".mp3", ".m4a", ".aac", ".flac", ".wav", ".ogg", ".opus", ".wma", ".amr", ".mid", ".midi"
        )
    }

    sealed interface ExternalMediaLaunch {
        val nonce: Int
        data class PlayVideo(override val nonce: Int, val uri: Uri) : ExternalMediaLaunch
        data class PlayAudio(override val nonce: Int, val uri: Uri) : ExternalMediaLaunch
        data class OpenMusicLibrary(override val nonce: Int) : ExternalMediaLaunch
        data class PlayFromSearch(
            override val nonce: Int,
            val query: String?,
            val title: String?,
            val artist: String?
        ) : ExternalMediaLaunch
    }

    private var openListenPlayerNonce by mutableIntStateOf(0)
    private var externalMediaLaunch by mutableStateOf<ExternalMediaLaunch?>(null)
    private var externalLaunchNonce = 0
    private var windowFocusNonce by mutableIntStateOf(0)
    private var isInSystemPipState by mutableStateOf(false)
    private var pipRemoteCommandTrigger by mutableStateOf<Pair<Int, String>?>(null)
    private var pipRemoteCommandNonce = 0

    private var canAutoEnterSystemPipState: Boolean = false
    private var systemPipIsPlayingState: Boolean = true
    private var systemPipAspectW: Int = 16
    private var systemPipAspectH: Int = 9
    private var systemPipSourceRect: Rect? = null

    private val pipControlReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ACTION_PIP_CONTROL) return
            val cmd = intent.getStringExtra(EXTRA_PIP_CONTROL_TYPE) ?: return
            pipRemoteCommandNonce++
            pipRemoteCommandTrigger = pipRemoteCommandNonce to cmd
        }
    }

    private fun handleIncomingMediaIntent(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.getBooleanExtra(com.example.media.MusicPlaybackService.EXTRA_OPEN_LISTEN_PLAYER, false)) {
            openListenPlayerNonce++
        }
        when (incoming.action) {
            Intent.ACTION_MAIN -> {
                if (incoming.hasCategory(Intent.CATEGORY_APP_MUSIC)) {
                    externalMediaLaunch = ExternalMediaLaunch.OpenMusicLibrary(++externalLaunchNonce)
                }
            }
            "android.intent.action.MUSIC_PLAYER" -> {
                externalMediaLaunch = ExternalMediaLaunch.OpenMusicLibrary(++externalLaunchNonce)
            }
            MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH -> {
                openListenPlayerNonce++
                externalMediaLaunch = ExternalMediaLaunch.PlayFromSearch(
                    nonce = ++externalLaunchNonce,
                    query = incoming.getStringExtra(SearchManager.QUERY),
                    title = incoming.getStringExtra(MediaStore.EXTRA_MEDIA_TITLE),
                    artist = incoming.getStringExtra(MediaStore.EXTRA_MEDIA_ARTIST)
                )
            }
            Intent.ACTION_VIEW -> {
                val dataUri = incoming.data ?: return
                val mime = (incoming.type ?: runCatching { contentResolver.getType(dataUri) }.getOrNull())
                    .orEmpty()
                    .lowercase(Locale.US)
                val cleanPath = dataUri.toString().substringBefore("?").lowercase(Locale.US)
                val isAudio = mime.startsWith("audio/") ||
                    mime == "application/ogg" ||
                    mime == "application/x-ogg" ||
                    mime == "application/itunes" ||
                    AUDIO_EXTENSIONS.any { cleanPath.endsWith(it) }
                externalMediaLaunch = if (isAudio) {
                    openListenPlayerNonce++
                    ExternalMediaLaunch.PlayAudio(++externalLaunchNonce, dataUri)
                } else {
                    ExternalMediaLaunch.PlayVideo(++externalLaunchNonce, dataUri)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleIncomingMediaIntent(intent)
        } else if (intent?.getBooleanExtra(com.example.media.MusicPlaybackService.EXTRA_OPEN_LISTEN_PLAYER, false) == true) {
            openListenPlayerNonce++
        }
        ContextCompat.registerReceiver(
            this,
            pipControlReceiver,
            IntentFilter(ACTION_PIP_CONTROL),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val prefsRepo = remember { com.example.data.preferences.StreakPreferencesRepository.getInstance(applicationContext) }
            val streakViewModel: StreakViewModel = viewModel()
            var currentThemeMode by remember { mutableStateOf(prefsRepo.loadThemeMode()) }
            val activeStoreTheme by streakViewModel.activeStoreTheme.collectAsState()
            val liquidGlassConfig by streakViewModel.liquidGlassConfig.collectAsState()
            var currentLanguage by remember { mutableStateOf(prefsRepo.loadLanguage()) }

            MyApplicationTheme(
                themeMode = currentThemeMode,
                storeTheme = activeStoreTheme,
                liquidGlassConfig = liquidGlassConfig,
                isArabic = currentLanguage == AppLanguage.ARABIC
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides (if (currentLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr)
                ) {
                    VideoPulseApp(
                        currentThemeMode = currentThemeMode,
                        onThemeModeChange = {
                            currentThemeMode = it
                            prefsRepo.saveThemeMode(it)
                        },
                        currentStoreTheme = activeStoreTheme,
                        onStoreThemeChange = {
                            streakViewModel.equipOwnedStoreTheme(it, currentLanguage == AppLanguage.ARABIC)
                        },
                        currentLanguage = currentLanguage,
                        onLanguageChange = {
                            currentLanguage = it
                            prefsRepo.saveLanguage(it)
                        },
                        openListenPlayerTrigger = openListenPlayerNonce,
                        externalMediaLaunch = externalMediaLaunch,
                        windowFocusTrigger = windowFocusNonce,
                        isInSystemPipMode = isInSystemPipState,
                        pipRemoteCommandTrigger = pipRemoteCommandTrigger,
                        onSyncSystemPipConfig = { canAuto, isPlaying, aspectW, aspectH, sourceRect ->
                            canAutoEnterSystemPipState = canAuto
                            systemPipIsPlayingState = isPlaying
                            systemPipAspectW = aspectW
                            systemPipAspectH = aspectH
                            systemPipSourceRect = sourceRect
                            syncSystemPipParams()
                        },
                        onEnterSystemPipNow = {
                            enterSystemPipNow()
                        },
                        streakViewModel = streakViewModel
                    )
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createPipRemoteAction(
        requestCode: Int,
        iconRes: Int,
        title: String,
        command: String
    ): RemoteAction {
        val intent = Intent(ACTION_PIP_CONTROL)
            .setPackage(packageName)
            .putExtra(EXTRA_PIP_CONTROL_TYPE, command)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return RemoteAction(Icon.createWithResource(this, iconRes), title, title, pendingIntent)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildSystemPipParams(): PictureInPictureParams {
        val safeW = systemPipAspectW.coerceAtLeast(1)
        val safeH = systemPipAspectH.coerceAtLeast(1)
        val ratio = (safeW.toFloat() / safeH.toFloat()).coerceIn(0.45f, 2.35f)
        val rational = Rational((ratio * 1000f).toInt().coerceAtLeast(450), 1000)

        val actions = listOf(
            createPipRemoteAction(
                requestCode = 101,
                iconRes = android.R.drawable.ic_media_rew,
                title = "Rewind 10s",
                command = PIP_CMD_REWIND_10
            ),
            createPipRemoteAction(
                requestCode = 102,
                iconRes = if (systemPipIsPlayingState) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                title = if (systemPipIsPlayingState) "Pause" else "Play",
                command = PIP_CMD_TOGGLE_PLAY
            ),
            createPipRemoteAction(
                requestCode = 103,
                iconRes = android.R.drawable.ic_media_ff,
                title = "Forward 10s",
                command = PIP_CMD_FORWARD_10
            )
        )

        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(rational)
            .setActions(actions)

        val rect = systemPipSourceRect
        if (rect != null && !rect.isEmpty) {
            builder.setSourceRectHint(rect)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(false)
            builder.setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    private fun syncSystemPipParams() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                setPictureInPictureParams(buildSystemPipParams())
            }
        }
    }

    private fun enterSystemPipNow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isInSystemPipState) {
            runCatching {
                enterPictureInPictureMode(buildSystemPipParams())
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInSystemPipState = isInPictureInPictureMode
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Do NOT auto-enter PiP when leaving or closing the app;
        // PiP is activated on in-player back navigation or explicit PiP controls only.
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            windowFocusNonce++
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingMediaIntent(intent)
    }

    override fun onStop() {
        com.example.media.ListenPlaybackManager.persistIfInitialized()
        super.onStop()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(pipControlReceiver) }
        super.onDestroy()
    }
}

@Composable
fun VideoPulseApp(
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    currentStoreTheme: StoreTheme,
    onStoreThemeChange: (StoreTheme) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    openListenPlayerTrigger: Int = 0,
    externalMediaLaunch: MainActivity.ExternalMediaLaunch? = null,
    windowFocusTrigger: Int = 0,
    isInSystemPipMode: Boolean = false,
    pipRemoteCommandTrigger: Pair<Int, String>? = null,
    onSyncSystemPipConfig: (Boolean, Boolean, Int, Int, Rect?) -> Unit = { _, _, _, _, _ -> },
    onEnterSystemPipNow: () -> Unit = {},
    streakViewModel: StreakViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val streakState by streakViewModel.uiState.collectAsState()
    val isFullScreenMode by streakViewModel.isFullScreenMode.collectAsState()
    val autoUltraBatterySaver by streakViewModel.autoUltraBatterySaver.collectAsState()
    val activeThemeTrial by streakViewModel.activeThemeTrial.collectAsState()
    val view = LocalView.current

    val tabBackStack = remember { mutableStateListOf(NavDestination.HOME) }
    val currentDestination = tabBackStack.lastOrNull() ?: NavDestination.HOME
    var activePlayerMedia by remember { mutableStateOf<MediaItem?>(null) }
    var activePlayerPlaylist by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isPlayerInMiniPip by remember { mutableStateOf(false) }
    var isPlayerScreenLocked by remember { mutableStateOf(false) }
    var playerAspectWidth by remember { mutableIntStateOf(16) }
    var playerAspectHeight by remember { mutableIntStateOf(9) }
    var isPlayerCurrentlyPlaying by remember { mutableStateOf(false) }
    var playerPipSourceRect by remember { mutableStateOf<Rect?>(null) }

    val isFullScreenVideoActive = activePlayerMedia != null && !isPlayerInMiniPip && !isInSystemPipMode

    LaunchedEffect(openListenPlayerTrigger) {
        if (openListenPlayerTrigger > 0 && !isPlayerScreenLocked) {
            if (activePlayerMedia != null) {
                isPlayerInMiniPip = true
            }
            tabBackStack.remove(NavDestination.LISTEN)
            tabBackStack.add(NavDestination.LISTEN)
        }
    }
    LaunchedEffect(externalMediaLaunch?.nonce) {
        val req = externalMediaLaunch ?: return@LaunchedEffect
        val isAr = currentLanguage == AppLanguage.ARABIC
        when (req) {
            is MainActivity.ExternalMediaLaunch.OpenMusicLibrary -> {
                if (activePlayerMedia != null && !isPlayerScreenLocked) {
                    isPlayerInMiniPip = true
                }
                tabBackStack.remove(NavDestination.LISTEN)
                tabBackStack.add(NavDestination.LISTEN)
            }
            is MainActivity.ExternalMediaLaunch.PlayAudio -> {
                if (activePlayerMedia != null && !isPlayerScreenLocked) {
                    isPlayerInMiniPip = true
                }
                com.example.media.ListenPlaybackManager
                    .getInstance(context.applicationContext)
                    .playExternalAudioUri(req.uri, isAr)
                tabBackStack.remove(NavDestination.LISTEN)
                tabBackStack.add(NavDestination.LISTEN)
            }
            is MainActivity.ExternalMediaLaunch.PlayFromSearch -> {
                if (activePlayerMedia != null && !isPlayerScreenLocked) {
                    isPlayerInMiniPip = true
                }
                com.example.media.ListenPlaybackManager
                    .getInstance(context.applicationContext)
                    .playFromSearchQuery(req.query, req.title, req.artist, isAr)
                tabBackStack.remove(NavDestination.LISTEN)
                tabBackStack.add(NavDestination.LISTEN)
            }
            is MainActivity.ExternalMediaLaunch.PlayVideo -> {
                val localVideo = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    com.example.data.util.LocalMediaScanner.parseUriToLocalVideo(context, req.uri)
                }
                isPlayerScreenLocked = false
                isPlayerInMiniPip = false
                activePlayerPlaylist = emptyList()
                activePlayerMedia = MediaItem(
                    id = localVideo.id,
                    title = localVideo.title,
                    titleArabic = localVideo.title,
                    subtitleBadge = if (isAr) "ملف خارجي" else "EXTERNAL MEDIA",
                    episodesFreeBadge = localVideo.resolutionText,
                    year = "Local",
                    seasonsOrDuration = localVideo.durationText,
                    maturityRating = "All",
                    qualityTag = localVideo.resolutionText,
                    genresText = "${localVideo.folderName} • ${localVideo.sizeText}",
                    description = "Video opened via system media player.",
                    uriString = localVideo.uriString ?: req.uri.toString()
                )
            }
        }
    }
    LaunchedEffect(activePlayerMedia) {
        if (activePlayerMedia == null) {
            isPlayerScreenLocked = false
            isPlayerInMiniPip = false
            isPlayerCurrentlyPlaying = false
            playerPipSourceRect = null
            activePlayerPlaylist = emptyList()
        }
    }
    LaunchedEffect(isInSystemPipMode) {
        if (!isInSystemPipMode && isPlayerInMiniPip && activePlayerMedia != null) {
            isPlayerInMiniPip = false
        }
    }
    var lastPlayerMedia by remember { mutableStateOf<MediaItem?>(null) }
    LaunchedEffect(activePlayerMedia) {
        if (activePlayerMedia != null) {
            lastPlayerMedia = activePlayerMedia
        }
    }
    val prefsRepo = remember { com.example.data.preferences.StreakPreferencesRepository.getInstance(context) }
    LaunchedEffect(
        activePlayerMedia,
        isPlayerScreenLocked,
        isPlayerCurrentlyPlaying,
        playerAspectWidth,
        playerAspectHeight,
        playerPipSourceRect,
        isInSystemPipMode
    ) {
        val canAutoEnterPip = false
        onSyncSystemPipConfig(
            canAutoEnterPip,
            isPlayerCurrentlyPlaying,
            playerAspectWidth,
            playerAspectHeight,
            playerPipSourceRect
        )
    }
    var isEditingProfile by remember { mutableStateOf(false) }
    var isShieldFarmingOpen by remember { mutableStateOf(false) }
    var isStatisticsOpen by remember { mutableStateOf(false) }
    var isSystemSettingsOpen by remember { mutableStateOf(false) }
    var isVaultOpen by remember { mutableStateOf(false) }
    var isMimicSanctuaryOpen by remember { mutableStateOf(false) }
    var isRoadmapOpen by remember { mutableStateOf(false) }
    var isFlameShieldLabsOpen by remember { mutableStateOf(false) }
    var isKeyWorkshopsOpen by remember { mutableStateOf(false) }

    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isCheckingForUpdates by remember { mutableStateOf(false) }

    val playUpdateController = remember { PlayInAppUpdateController(context) }
    val playUpdateState by playUpdateController.uiState.collectAsStateWithLifecycle()
    val githubDownloadState by AppUpdateChecker.downloadState.collectAsStateWithLifecycle()
    val playUpdateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        playUpdateController.handleActivityResult(result.resultCode)
    }

    DisposableEffect(playUpdateController) {
        playUpdateController.registerListener()
        onDispose {
            playUpdateController.unregisterListener()
        }
    }

    val isArabic = currentLanguage == AppLanguage.ARABIC

    var hasCompletedUpdateCheck by remember { mutableStateOf(false) }
    var lastUpdateAttemptMs by remember { mutableStateOf(0L) }
    var updateRetryTrigger by remember { mutableIntStateOf(0) }

    // Automatic in-app update check (GitHub Auraplayer releases first, Play In-App Updates fallback)
    LaunchedEffect(updateRetryTrigger) {
        if (hasCompletedUpdateCheck || availableUpdate != null || isCheckingForUpdates) return@LaunchedEffect
        delay(if (updateRetryTrigger == 0) 1400L else 400L)
        lastUpdateAttemptMs = System.currentTimeMillis()
        when (val result = AppUpdateChecker.checkForUpdates()) {
            is UpdateCheckResult.UpdateAvailable -> {
                hasCompletedUpdateCheck = true
                if (!githubDownloadState.isDownloading &&
                    !githubDownloadState.isDownloadedReady &&
                    githubDownloadState.errorMessage != null
                ) {
                    AppUpdateChecker.resetDownloadState()
                }
                availableUpdate = result.updateInfo
                showUpdateDialog = true
            }
            is UpdateCheckResult.UpToDate -> {
                hasCompletedUpdateCheck = true
                playUpdateController.checkAndStartIfAvailable(playUpdateLauncher, isManualCheck = false)
            }
            is UpdateCheckResult.Error -> {
                val playOutcome = playUpdateController.checkAndStartIfAvailable(playUpdateLauncher, isManualCheck = false)
                if (playOutcome is PlayUpdateCheckOutcome.StartedInAppFlow ||
                    playOutcome is PlayUpdateCheckOutcome.ReadyToInstall
                ) {
                    hasCompletedUpdateCheck = true
                }
            }
        }
    }

    val onCheckForUpdates: () -> Unit = {
        if (!isCheckingForUpdates) {
            scope.launch {
                isCheckingForUpdates = true
                lastUpdateAttemptMs = System.currentTimeMillis()
                try {
                    when (val result = AppUpdateChecker.checkForUpdates()) {
                        is UpdateCheckResult.UpdateAvailable -> {
                            hasCompletedUpdateCheck = true
                            if (!githubDownloadState.isDownloading &&
                                !githubDownloadState.isDownloadedReady &&
                                githubDownloadState.errorMessage != null
                            ) {
                                AppUpdateChecker.resetDownloadState()
                            }
                            availableUpdate = result.updateInfo
                            showUpdateDialog = true
                        }
                        is UpdateCheckResult.UpToDate -> {
                            hasCompletedUpdateCheck = true
                            when (playUpdateController.checkAndStartIfAvailable(playUpdateLauncher, isManualCheck = true)) {
                                PlayUpdateCheckOutcome.StartedInAppFlow -> Unit
                                PlayUpdateCheckOutcome.ReadyToInstall -> {
                                    playUpdateController.completeFlexibleUpdate()
                                }
                                PlayUpdateCheckOutcome.UpToDate,
                                is PlayUpdateCheckOutcome.UnavailableOnPlay -> {
                                    snackbarHostState.showSnackbar(
                                        if (isArabic) "أنت تستخدم أحدث إصدار بالفعل (v${BuildConfig.VERSION_NAME}) ✓"
                                        else "You are already on the latest version (v${BuildConfig.VERSION_NAME}) ✓"
                                    )
                                }
                            }
                        }
                        is UpdateCheckResult.Error -> {
                            when (playUpdateController.checkAndStartIfAvailable(playUpdateLauncher, isManualCheck = true)) {
                                PlayUpdateCheckOutcome.StartedInAppFlow -> {
                                    hasCompletedUpdateCheck = true
                                }
                                PlayUpdateCheckOutcome.ReadyToInstall -> {
                                    hasCompletedUpdateCheck = true
                                    playUpdateController.completeFlexibleUpdate()
                                }
                                else -> {
                                    snackbarHostState.showSnackbar(
                                        if (isArabic) "تعذر التحقق من التحديثات (${result.message})"
                                        else "Unable to check for updates (${result.message})"
                                    )
                                }
                            }
                        }
                    }
                } finally {
                    isCheckingForUpdates = false
                }
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppInForeground by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isAppInForeground = true
                playUpdateController.resumeIfInProgressOrDownloaded(playUpdateLauncher)
                if (!hasCompletedUpdateCheck &&
                    availableUpdate == null &&
                    !isCheckingForUpdates &&
                    System.currentTimeMillis() - lastUpdateAttemptMs >= 15_000L
                ) {
                    updateRetryTrigger++
                }
            } else if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                isAppInForeground = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val configuration = LocalConfiguration.current
    val aura = MaterialTheme.aura
    val liquidGlassConfig = LocalLiquidGlassConfig.current
    var isShortClearScreen by remember { mutableStateOf(false) }
    var shortClearProgress by remember { mutableFloatStateOf(0f) }
    val shouldHideShortStatusBar = isShortClearScreen &&
        currentDestination == NavDestination.SHORT &&
        !isFullScreenVideoActive &&
        !isInSystemPipMode &&
        !isMimicSanctuaryOpen &&
        !isRoadmapOpen &&
        !isVaultOpen &&
        !isSystemSettingsOpen &&
        !isStatisticsOpen &&
        !isShieldFarmingOpen &&
        !isEditingProfile &&
        !isFlameShieldLabsOpen &&
        !isKeyWorkshopsOpen

    // Apply Full Screen mode & hide phone status bar during full-screen video or Shorts Clear Screen
    LaunchedEffect(
        isFullScreenMode,
        shouldHideShortStatusBar,
        isAppInForeground,
        configuration.orientation,
        aura.isDark,
        isFullScreenVideoActive,
        isInSystemPipMode,
        currentDestination,
        isMimicSanctuaryOpen,
        isRoadmapOpen,
        isPlayerScreenLocked,
        windowFocusTrigger
    ) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        val controller = WindowCompat.getInsetsController(window, view)
        val useLightSystemBars = !aura.isDark && !isFullScreenVideoActive && !isInSystemPipMode && (currentDestination != NavDestination.SHORT || isRoadmapOpen || isMimicSanctuaryOpen)
        controller.isAppearanceLightStatusBars = useLightSystemBars
        controller.isAppearanceLightNavigationBars = useLightSystemBars
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        val hideStatusBar = isFullScreenMode || isFullScreenVideoActive || isInSystemPipMode || shouldHideShortStatusBar
        val hideSystemNavBar = (isFullScreenVideoActive && isPlayerScreenLocked) || isInSystemPipMode
        when {
            hideStatusBar && hideSystemNavBar -> {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
            hideStatusBar -> {
                controller.show(WindowInsetsCompat.Type.navigationBars())
                controller.hide(WindowInsetsCompat.Type.statusBars())
            }
            else -> {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val cachedStatusBarDp = remember { streakViewModel.getLastStatusBarHeightDp().dp }
    val stableStatusBarTop = rememberStableStatusBarTopDp(
        isFullScreenMode = isFullScreenMode || shouldHideShortStatusBar,
        cachedPortraitHeightDp = cachedStatusBarDp
    )
    LaunchedEffect(stableStatusBarTop, isPortrait) {
        if (isPortrait && stableStatusBarTop > 0.dp) {
            streakViewModel.saveLastStatusBarHeightDp(stableStatusBarTop.value)
        }
    }

    // Active foreground app usage tracker + 1-minute free store theme trial countdown:
    // Core Rules: Background usage does NOT count. Awards 10 shields per 1 full hour.
    // Batches SharedPreferences writes every 10 seconds and flushes cleanly when leaving foreground.
    LaunchedEffect(isAppInForeground, isArabic) {
        if (isAppInForeground) {
            streakViewModel.tickThemeTrialTimer(isArabic = isArabic)
            var pendingSeconds = 0
            try {
                while (isActive) {
                    delay(1000L)
                    if (!isAppInForeground) break
                    pendingSeconds++
                    streakViewModel.tickThemeTrialTimer(isArabic = isArabic)
                    if (pendingSeconds >= 10) {
                        streakViewModel.tickActiveForegroundUsage(pendingSeconds)
                        pendingSeconds = 0
                    }
                }
            } finally {
                if (pendingSeconds > 0) {
                    withContext(NonCancellable) {
                        streakViewModel.tickActiveForegroundUsage(pendingSeconds)
                    }
                }
            }
        }
    }

    // Android System Back Navigation Handling (always 1 step back across overlays and tab history;
    // when Mini-PiP is active, Back navigates the rest of the app naturally while video keeps playing)
    BackHandler(
        enabled = !isPlayerScreenLocked && (showUpdateDialog || isFullScreenVideoActive || isFlameShieldLabsOpen || isKeyWorkshopsOpen || isRoadmapOpen || isMimicSanctuaryOpen || isVaultOpen || isSystemSettingsOpen || isStatisticsOpen || isShieldFarmingOpen || isEditingProfile || tabBackStack.size > 1)
    ) {
        if (isPlayerScreenLocked) return@BackHandler
        when {
            showUpdateDialog -> showUpdateDialog = false
            isFullScreenVideoActive -> activePlayerMedia = null
            isFlameShieldLabsOpen -> isFlameShieldLabsOpen = false
            isKeyWorkshopsOpen -> isKeyWorkshopsOpen = false
            isRoadmapOpen -> isRoadmapOpen = false
            isMimicSanctuaryOpen -> isMimicSanctuaryOpen = false
            isVaultOpen -> isVaultOpen = false
            isEditingProfile -> isEditingProfile = false
            isStatisticsOpen -> isStatisticsOpen = false
            isShieldFarmingOpen -> isShieldFarmingOpen = false
            isSystemSettingsOpen -> isSystemSettingsOpen = false
            tabBackStack.size > 1 -> tabBackStack.removeAt(tabBackStack.lastIndex)
        }
    }

    var isListenFullPlayerOpen by remember { mutableStateOf(false) }
    var listenDynamicBg by remember { mutableStateOf<Color?>(null) }
    var listenDynamicElevated by remember { mutableStateOf<Color?>(null) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val fallbackBottomBarDp = 80.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarHeightDp = if (bottomBarHeightPx > 0) {
        with(density) { bottomBarHeightPx.toDp() }
    } else {
        fallbackBottomBarDp
    }

    LaunchedEffect(currentDestination) {
        if (currentDestination != NavDestination.LISTEN) {
            isListenFullPlayerOpen = false
        }
        if (currentDestination != NavDestination.SHORT) {
            isShortClearScreen = false
            shortClearProgress = 0f
        }
    }

    val shouldHideBottomBar = isInSystemPipMode ||
        (isListenFullPlayerOpen && currentDestination == NavDestination.LISTEN) ||
        (isShortClearScreen && currentDestination == NavDestination.SHORT)
    val bottomBarHideDuration = if (shouldHideBottomBar && isListenFullPlayerOpen && currentDestination == NavDestination.LISTEN) {
        120
    } else if (!shouldHideBottomBar && currentDestination == NavDestination.LISTEN) {
        260
    } else {
        400
    }
    val bottomBarHideProgress by animateFloatAsState(
        targetValue = if (shouldHideBottomBar) 1f else 0f,
        animationSpec = tween(
            durationMillis = bottomBarHideDuration,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "bottom_bar_hide_progress"
    )
    val effectiveBottomBarHideProgress = if (currentDestination == NavDestination.SHORT && !isInSystemPipMode) {
        shortClearProgress.coerceIn(0f, 1f)
    } else {
        bottomBarHideProgress
    }

    val glassConfig = LocalLiquidGlassConfig.current
    val isBackgroundOverlayBlockingMainTabs =
        isFullScreenVideoActive ||
            isSystemSettingsOpen ||
            isEditingProfile ||
            isShieldFarmingOpen ||
            isStatisticsOpen ||
            isVaultOpen ||
            isMimicSanctuaryOpen ||
            isRoadmapOpen ||
            isFlameShieldLabsOpen ||
            isKeyWorkshopsOpen
    val isUltraBatterySaverActive = autoUltraBatterySaver && (
        !isAppInForeground ||
            isFullScreenVideoActive ||
            isInSystemPipMode ||
            (currentDestination == NavDestination.LISTEN && isListenFullPlayerOpen)
        )
    val rootPowerSaveState = AuraPowerSaveState(
        autoUltraBatterySaverEnabled = autoUltraBatterySaver,
        isUltraBatterySaverActive = isUltraBatterySaverActive,
        isAppInForeground = isAppInForeground,
        suppressAmbientAnimations = isUltraBatterySaverActive
    )
    val tabsPowerSaveState = rootPowerSaveState.copy(
        suppressAmbientAnimations = isUltraBatterySaverActive || isBackgroundOverlayBlockingMainTabs
    )
    val rootBackdropLayer = rememberGraphicsLayer()
    var rootBackdropOrigin by remember { mutableStateOf(Offset.Zero) }
    val captureRootBackdrop = !isInSystemPipMode &&
        !isUltraBatterySaverActive &&
        !isBackgroundOverlayBlockingMainTabs &&
        (glassConfig.enabled || effectiveBottomBarHideProgress < 0.99f)

    CompositionLocalProvider(
        LocalAuraPowerSave provides rootPowerSaveState,
        LocalStableStatusBarTop provides stableStatusBarTop,
        LocalFloatingBottomBarPadding provides bottomBarHeightDp,
        LocalLiquidGlassBackdrop provides if (captureRootBackdrop) {
            LiquidGlassBackdropHolder(layer = rootBackdropLayer, originInRoot = rootBackdropOrigin)
        } else {
            null
        }
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(aura.background)
    ) {
        if (glassConfig.enabled && !isUltraBatterySaverActive) {
            AuraAtmosphericLayer()
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            val useNavigationRail = maxWidth >= 600.dp && !isInSystemPipMode
            val effectiveBottomBarPad = if (useNavigationRail) 0.dp else bottomBarHeightDp
            val tabStateHolder = rememberSaveableStateHolder()
            val onTabSelected: (NavDestination) -> Unit = { dest ->
                if (dest != currentDestination) {
                    if (dest == NavDestination.HOME) {
                        tabBackStack.clear()
                        tabBackStack.add(NavDestination.HOME)
                    } else {
                        tabBackStack.remove(dest)
                        tabBackStack.add(dest)
                    }
                }
            }

            CompositionLocalProvider(LocalFloatingBottomBarPadding provides effectiveBottomBarPad) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    AnimatedVisibility(visible = effectiveBottomBarHideProgress < 0.99f) {
                        VideoPulseNavigationRail(
                            currentDestination = currentDestination,
                            onDestinationSelected = onTabSelected,
                            isArabic = isArabic
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
            CompositionLocalProvider(
                LocalLiquidGlassBackdrop provides null,
                LocalAuraPowerSave provides tabsPowerSaveState
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            if (captureRootBackdrop) {
                                rootBackdropOrigin = coords.positionInRoot()
                            }
                        }
                        .then(
                            if (captureRootBackdrop) {
                                Modifier.drawWithContent {
                                    rootBackdropLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(rootBackdropLayer)
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = {
                    (fadeIn(
                        animationSpec = tween(
                            durationMillis = 190,
                            delayMillis = 70,
                            easing = FastOutSlowInEasing
                        )
                    ) + scaleIn(
                        initialScale = 0.98f,
                        animationSpec = tween(
                            durationMillis = 210,
                            delayMillis = 70,
                            easing = FastOutSlowInEasing
                        )
                    )) togetherWith (fadeOut(
                        animationSpec = tween(
                            durationMillis = 70,
                            easing = FastOutLinearInEasing
                        )
                    ) + scaleOut(
                        targetScale = 0.985f,
                        animationSpec = tween(
                            durationMillis = 70,
                            easing = FastOutLinearInEasing
                        )
                    )) using SizeTransform(clip = true)
                },
                modifier = Modifier.fillMaxSize(),
                label = "tab_navigation_transition"
            ) { destination ->
                tabStateHolder.SaveableStateProvider(destination) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                when {
                                    destination == NavDestination.SHORT -> Color.Black
                                    glassConfig.enabled -> Color.Transparent
                                    else -> aura.background
                                }
                            )
                    ) {
                        when (destination) {
                            NavDestination.HOME -> {
                                HomeScreen(
                                    streakViewModel = streakViewModel,
                                    onOpenMimicSanctuary = {
                                        isMimicSanctuaryOpen = true
                                    },
                                    onOpenRoadmap = {
                                        isRoadmapOpen = true
                                    },
                                    onPlayMedia = { media ->
                                        isPlayerInMiniPip = false
                                        activePlayerPlaylist = emptyList()
                                        activePlayerMedia = media
                                    },
                                    onNavigateToWatch = {
                                        tabBackStack.remove(NavDestination.WATCH)
                                        tabBackStack.add(NavDestination.WATCH)
                                    },
                                    onNavigateToListen = {
                                        tabBackStack.remove(NavDestination.LISTEN)
                                        tabBackStack.add(NavDestination.LISTEN)
                                    },
                                    onOpenFlameShieldLabs = {
                                        isFlameShieldLabsOpen = true
                                    },
                                    onOpenEditProfile = {
                                        isEditingProfile = true
                                    },
                                    isArabic = isArabic
                                )
                            }

                            NavDestination.WATCH -> {
                                WatchScreen(
                                    onPlayMedia = { media ->
                                        isPlayerInMiniPip = false
                                        activePlayerPlaylist = emptyList()
                                        activePlayerMedia = media
                                    },
                                    onPlayMediaWithQueue = { media, queue ->
                                        isPlayerInMiniPip = false
                                        activePlayerPlaylist = queue
                                        activePlayerMedia = media
                                    },
                                    isArabic = isArabic,
                                    streakViewModel = streakViewModel,
                                    bottomBarPadding = effectiveBottomBarPad
                                )
                            }

                            NavDestination.LISTEN -> {
                                // Tab 2: Listen Screen (Music & Audio Local Hub)
                                ListenScreen(
                                    isArabic = isArabic,
                                    onBack = {
                                        if (tabBackStack.size > 1) {
                                            tabBackStack.removeAt(tabBackStack.lastIndex)
                                        } else {
                                            tabBackStack.clear()
                                            tabBackStack.add(NavDestination.HOME)
                                        }
                                    },
                                    onFullPlayerVisibilityChange = { isOpen ->
                                        isListenFullPlayerOpen = isOpen
                                    },
                                    openFullPlayerTrigger = openListenPlayerTrigger,
                                    isVideoMiniPipActive = activePlayerMedia != null && isPlayerInMiniPip && !isInSystemPipMode,
                                    onDynamicBottomColorsChange = { bg, elevated ->
                                        listenDynamicBg = bg
                                        listenDynamicElevated = elevated
                                    }
                                )
                            }

                            NavDestination.SHORT -> {
                                val isShortActive = currentDestination == NavDestination.SHORT &&
                                    !isFullScreenVideoActive &&
                                    !isInSystemPipMode &&
                                    !isMimicSanctuaryOpen &&
                                    !isRoadmapOpen &&
                                    !isVaultOpen &&
                                    !isSystemSettingsOpen &&
                                    !isStatisticsOpen &&
                                    !isShieldFarmingOpen &&
                                    !isEditingProfile &&
                                    !isFlameShieldLabsOpen &&
                                    !isKeyWorkshopsOpen
                                ShortScreen(
                                    isActiveTab = isShortActive,
                                    streakViewModel = streakViewModel,
                                    isArabic = isArabic,
                                    bottomBarPadding = effectiveBottomBarPad,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                    onClearScreenModeChange = { hidden ->
                                        isShortClearScreen = hidden
                                    },
                                    onClearScreenProgressChange = { progress ->
                                        shortClearProgress = progress
                                    }
                                )
                            }

                            NavDestination.MY_SPACE -> {
                                // Tab 4: "My Space" Screen
                                MySpaceScreen(
                                    streakViewModel = streakViewModel,
                                    currentThemeMode = currentThemeMode,
                                    onThemeModeChange = onThemeModeChange,
                                    currentLanguage = currentLanguage,
                                    onLanguageChange = onLanguageChange,
                                    onBack = {
                                        if (tabBackStack.size > 1) {
                                            tabBackStack.removeAt(tabBackStack.lastIndex)
                                        } else {
                                            tabBackStack.clear()
                                            tabBackStack.add(NavDestination.HOME)
                                        }
                                    },
                                    onOpenVault = {
                                        isVaultOpen = true
                                    },
                                    onNavigateToEditProfile = {
                                        isEditingProfile = true
                                    },
                                    onOpenShieldFarming = {
                                        isShieldFarmingOpen = true
                                    },
                                    onOpenStatistics = {
                                        isStatisticsOpen = true
                                    },
                                    onOpenSystemSettings = {
                                        isSystemSettingsOpen = true
                                    },
                                    onCheckForUpdates = onCheckForUpdates,
                                    isCheckingForUpdates = isCheckingForUpdates,
                                    onPlayMedia = { media ->
                                        isPlayerInMiniPip = false
                                        activePlayerPlaylist = emptyList()
                                        activePlayerMedia = media
                                    },
                                    onNavigateToWatch = {
                                        tabBackStack.remove(NavDestination.WATCH)
                                        tabBackStack.add(NavDestination.WATCH)
                                    },
                                    onNavigateToListen = {
                                        tabBackStack.remove(NavDestination.LISTEN)
                                        tabBackStack.add(NavDestination.LISTEN)
                                    }
                                )
                            }
                        }
                    }
                }
            }
                }
            }

            if (!useNavigationRail) {
                val navBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val bottomFadeHeight = (navBottomPad + 28.dp).coerceAtLeast(38.dp)
                val bottomFadeGlassAlpha by animateFloatAsState(
                    targetValue = if (currentDestination == NavDestination.LISTEN ||
                        currentDestination == NavDestination.SHORT
                    ) {
                        (1f - effectiveBottomBarHideProgress).coerceIn(0f, 1f)
                    } else {
                        1f
                    },
                    animationSpec = tween(
                        durationMillis = if (isListenFullPlayerOpen && currentDestination == NavDestination.LISTEN) 90 else 280,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    ),
                    label = "bottom_fade_glass_alpha"
                )
                if (bottomFadeGlassAlpha > 0.01f) {
                    val resolvedBottomBase = when (currentDestination) {
                        NavDestination.SHORT -> Color.Black
                        NavDestination.LISTEN -> listenDynamicBg ?: aura.background
                        else -> aura.background
                    }
                    val resolvedBottomElevated = when (currentDestination) {
                        NavDestination.SHORT -> Color(0xFF141418)
                        NavDestination.LISTEN -> listenDynamicElevated ?: aura.surfaceElevated
                        else -> aura.surfaceElevated
                    }
                    BottomEdgeFadeInGlass(
                        height = bottomFadeHeight,
                        baseBackgroundColor = resolvedBottomBase,
                        frostedSurfaceColor = resolvedBottomElevated,
                        isDark = if (currentDestination == NavDestination.SHORT) true else aura.isDark,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                alpha = bottomFadeGlassAlpha
                            }
                    )
                }

                // Overlaid bottom navigation bar; smoothly slides away during Listen full player and Short Clear Screen
                if (effectiveBottomBarHideProgress < 0.99f) {
                    VideoPulseBottomBar(
                        currentDestination = currentDestination,
                        onDestinationSelected = onTabSelected,
                        isArabic = isArabic,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .onSizeChanged { size ->
                                if (size.height > 0 && bottomBarHeightPx != size.height) {
                                    bottomBarHeightPx = size.height
                                }
                            }
                            .graphicsLayer {
                                translationY = effectiveBottomBarHideProgress * (size.height + 32f)
                                alpha = (1f - effectiveBottomBarHideProgress * 1.15f).coerceIn(0f, 1f)
                            }
                    )
                }
            }
                }
            }
            }
        }

        val overlayDir = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        val overlayEnterEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
        val overlayExitEasing = remember { CubicBezierEasing(0.4f, 0f, 1f, 1f) }
        val overlayEnterSpec = remember(overlayDir) {
            slideInHorizontally(
                animationSpec = tween(290, easing = overlayEnterEasing),
                initialOffsetX = { it * overlayDir }
            )
        }
        val overlayExitSpec = remember(overlayDir) {
            slideOutHorizontally(
                animationSpec = tween(240, easing = overlayExitEasing),
                targetOffsetX = { it * overlayDir }
            )
        }

        // Isolate full-screen overlay screens from Main Tabs' rootBackdropLayer so tabs never bleed into overlay glass cards
        CompositionLocalProvider(LocalLiquidGlassBackdrop provides null) {
        // System Settings Screen Overlay (opened from My Space System Settings card)
        AnimatedVisibility(
            visible = isSystemSettingsOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            SystemSettingsScreen(
                streakViewModel = streakViewModel,
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange,
                currentLanguage = currentLanguage,
                onLanguageChange = onLanguageChange,
                onBack = {
                    isSystemSettingsOpen = false
                },
                isArabic = isArabic,
                onCheckForUpdates = onCheckForUpdates,
                isCheckingForUpdates = isCheckingForUpdates,
                onNavigateToListen = {
                    isSystemSettingsOpen = false
                    tabBackStack.remove(NavDestination.LISTEN)
                    tabBackStack.add(NavDestination.LISTEN)
                }
            )
        }

        // Edit Profile Screen Overlay (renders above SystemSettingsScreen so Back returns cleanly to Settings)
        AnimatedVisibility(
            visible = isEditingProfile,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            com.example.ui.screens.EditProfileScreen(
                streakViewModel = streakViewModel,
                onNavigateBack = {
                    isEditingProfile = false
                },
                isArabic = isArabic
            )
        }

        // Shield Farming Screen Overlay (opened from Profile Shields tile)
        AnimatedVisibility(
            visible = isShieldFarmingOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            ShieldFarmingScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isShieldFarmingOpen = false
                },
                isArabic = isArabic
            )
        }

        // Statistics Screen Overlay (opened from Profile Statistics tile or Settings)
        AnimatedVisibility(
            visible = isStatisticsOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            StatisticsScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isStatisticsOpen = false
                },
                isArabic = isArabic
            )
        }


        // Vault Screen (opened via 1-second long press on the Home flame)
        AnimatedVisibility(
            visible = isVaultOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            VaultScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isVaultOpen = false
                },
                onPlayMedia = { media ->
                    isVaultOpen = false
                    activePlayerPlaylist = emptyList()
                    isPlayerInMiniPip = false
                    activePlayerMedia = media
                },
                isArabic = isArabic
            )
        }

        // Mimic Sanctuary Screen Overlay (opened by tapping the Flame pill on Home)
        AnimatedVisibility(
            visible = isMimicSanctuaryOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            MimicSanctuaryScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isMimicSanctuaryOpen = false
                },
                onOpenRoadmap = {
                    isRoadmapOpen = true
                },
                onOpenFlameShieldLabs = {
                    isFlameShieldLabsOpen = true
                },
                isArabic = isArabic
            )
        }

        // Milestone Roadmap Screen Overlay (opened exclusively from bottom CTA inside Mimic Sanctuary)
        AnimatedVisibility(
            visible = isRoadmapOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            MilestoneRoadmapScreen(
                streakViewModel = streakViewModel,
                streakDays = streakState.streakDays,
                shieldsCount = streakState.shieldsCount,
                maxShields = streakState.maxShields,
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange,
                currentStoreTheme = currentStoreTheme,
                onStoreThemeChange = onStoreThemeChange,
                currentLanguage = currentLanguage,
                onLanguageChange = onLanguageChange,
                onBack = {
                    isRoadmapOpen = false
                },
                onOpenFlameShieldLabs = {
                    isFlameShieldLabsOpen = true
                },
                onOpenKeyWorkshops = {
                    isKeyWorkshopsOpen = true
                },
                isArabic = isArabic
            )
        }

        // Dedicated 2-Lab Flame Shield Chamber (rendered above MilestoneRoadmapScreen when opened from Lab or Home)
        AnimatedVisibility(
            visible = isFlameShieldLabsOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            com.example.ui.screens.FlameShieldLabsScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isFlameShieldLabsOpen = false
                },
                isArabic = isArabic
            )
        }

        // Dedicated 4-Workshop Key Smelting Foundry (rendered above MilestoneRoadmapScreen when opened from Lab)
        AnimatedVisibility(
            visible = isKeyWorkshopsOpen,
            enter = overlayEnterSpec,
            exit = overlayExitSpec
        ) {
            com.example.ui.screens.KeyWorkshopsScreen(
                streakViewModel = streakViewModel,
                onBack = {
                    isKeyWorkshopsOpen = false
                },
                isArabic = isArabic
            )
        }
        }

        // Full-screen & In-App Mini-PiP ExoPlayer playback component
        AnimatedVisibility(
            visible = activePlayerMedia != null,
            enter = fadeIn(tween(240, easing = overlayEnterEasing)) +
                scaleIn(initialScale = 0.94f, animationSpec = tween(260, easing = overlayEnterEasing)),
            exit = fadeOut(tween(200, easing = overlayExitEasing)) +
                scaleOut(targetScale = 0.94f, animationSpec = tween(200, easing = overlayExitEasing))
        ) {
            val playerMedia = activePlayerMedia ?: lastPlayerMedia
            if (playerMedia != null) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val playerBottomBarPad = if (maxWidth >= 600.dp && !isInSystemPipMode) 0.dp else bottomBarHeightDp
                    ExoVideoPlayer(
                        mediaItem = playerMedia,
                        streakViewModel = streakViewModel,
                        playlist = activePlayerPlaylist,
                        onSelectMedia = { nextMedia ->
                            isPlayerInMiniPip = false
                            activePlayerMedia = nextMedia
                        },
                        onClose = {
                            if (!isPlayerScreenLocked) {
                                isPlayerScreenLocked = false
                                isPlayerInMiniPip = false
                                activePlayerMedia = null
                            }
                        },
                    onScreenLockChanged = { locked ->
                        isPlayerScreenLocked = locked
                    },
                    isMiniPipMode = isPlayerInMiniPip,
                    isInSystemPipMode = isInSystemPipMode,
                    bottomBarPadding = playerBottomBarPad,
                    onEnterMiniPip = {
                        if (!isPlayerScreenLocked && prefsRepo.isPipModeEnabled()) {
                            isPlayerInMiniPip = true
                        }
                    },
                    onExitMiniPip = {
                        isPlayerInMiniPip = false
                    },
                    onTriggerSystemPip = {
                        if (!isPlayerScreenLocked && prefsRepo.isPipModeEnabled()) {
                            onEnterSystemPipNow()
                        }
                    },
                    onVideoAspectChanged = { w, h ->
                        playerAspectWidth = w
                        playerAspectHeight = h
                    },
                    onPlayerPlayingChanged = { playing ->
                        isPlayerCurrentlyPlaying = playing
                    },
                    onPipSourceRectChanged = { rect ->
                        playerPipSourceRect = rect
                    },
                    pipRemoteCommandTrigger = pipRemoteCommandTrigger
                    )
                }
            }
        }

        // Compact floating App Update Modal (downloads GitHub release APK in-app or uses Play Core)
        if (showUpdateDialog && availableUpdate != null && !isInSystemPipMode) {
            AppUpdateDialog(
                updateInfo = availableUpdate!!,
                isArabic = isArabic,
                playUpdateState = playUpdateState,
                githubDownloadState = githubDownloadState,
                onStartInAppUpdate = {
                    playUpdateController.checkAndStartIfAvailable(playUpdateLauncher, isManualCheck = true)
                },
                onCompleteInAppUpdate = {
                    playUpdateController.completeFlexibleUpdate()
                },
                onDismiss = {
                    showUpdateDialog = false
                }
            )
        }

        // In-app Update Download Progress / Ready-to-Install Floating Banner (background download or Play Core)
        val hasGithubBannerState = !showUpdateDialog && (
            githubDownloadState.isDownloading ||
                githubDownloadState.isDownloadedReady ||
                (!githubDownloadState.errorMessage.isNullOrBlank() &&
                    githubDownloadState.errorMessage != "NO_DIRECT_APK_ASSET")
            )
        val hasPlayBannerState =
            playUpdateState.isDownloading ||
                playUpdateState.isDownloadedReadyToInstall ||
                playUpdateState.isInstalling ||
                !playUpdateState.lastErrorMessage.isNullOrBlank()

        if (!isFullScreenVideoActive && !isInSystemPipMode && (hasGithubBannerState || hasPlayBannerState)) {
            val isGithubBanner = hasGithubBannerState
            val bannerDownloading = if (isGithubBanner) githubDownloadState.isDownloading else playUpdateState.isDownloading
            val bannerReady = if (isGithubBanner) githubDownloadState.isDownloadedReady else playUpdateState.isDownloadedReadyToInstall
            val bannerInstalling = if (isGithubBanner) false else playUpdateState.isInstalling
            val bannerError = if (isGithubBanner) {
                githubDownloadState.errorMessage?.let {
                    AppUpdateChecker.formatDownloadErrorMessage(it, isArabic)
                }
            } else {
                playUpdateState.lastErrorMessage
            }
            val bannerProgress = if (isGithubBanner) githubDownloadState.downloadProgress else playUpdateState.downloadProgress
            val bannerPercent = if (isGithubBanner) githubDownloadState.progressPercent else playUpdateState.progressPercent
            val bannerTotalBytes = if (isGithubBanner) githubDownloadState.totalBytesToDownload else playUpdateState.totalBytesToDownload

            val hasTopOverlayHeader = isSystemSettingsOpen ||
                isStatisticsOpen ||
                isEditingProfile ||
                isShieldFarmingOpen ||
                isMimicSanctuaryOpen ||
                isRoadmapOpen ||
                isVaultOpen ||
                isFlameShieldLabsOpen ||
                isKeyWorkshopsOpen
            val bannerTopPadding = when {
                hasTopOverlayHeader -> 62.dp
                currentDestination == NavDestination.SHORT -> 108.dp
                currentDestination == NavDestination.WATCH -> 64.dp
                currentDestination == NavDestination.LISTEN -> 60.dp
                else -> 58.dp
            }
            val bannerRadiusDp = if (liquidGlassConfig.enabled) liquidGlassConfig.cornerRadiusDp.coerceIn(12f, 28f) else 18f
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = bannerTopPadding, start = 16.dp, end = 16.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        config = liquidGlassConfig,
                        cornerRadiusDp = bannerRadiusDp,
                        minOpacity = 0.95f
                    )
                    .clickable(enabled = isGithubBanner && availableUpdate != null) {
                        showUpdateDialog = true
                    }
                    .testTag("in_app_update_banner"),
                shape = RoundedCornerShape(bannerRadiusDp.dp),
                color = if (liquidGlassConfig.enabled) Color.Transparent else aura.surfaceElevated.copy(alpha = 0.96f),
                border = if (liquidGlassConfig.enabled) {
                    null
                } else {
                    BorderStroke(
                        width = 1.dp,
                        color = when {
                            bannerReady -> Color(0xFF22C55E).copy(alpha = 0.7f)
                            !bannerError.isNullOrBlank() -> aura.accentDanger.copy(alpha = 0.7f)
                            else -> aura.accentCyan.copy(alpha = 0.65f)
                        }
                    )
                },
                shadowElevation = if (liquidGlassConfig.enabled) 0.dp else 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (bannerReady) {
                                Icons.Default.CloudDone
                            } else {
                                Icons.Default.Download
                            },
                            contentDescription = null,
                            tint = when {
                                bannerReady -> Color(0xFF22C55E)
                                !bannerError.isNullOrBlank() -> aura.accentDanger
                                else -> aura.accentCyan
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = when {
                                bannerReady -> {
                                    if (isArabic) "تم تحميل التحديث • جاهز للتثبيت"
                                    else "Update downloaded • Ready to install"
                                }
                                bannerInstalling -> {
                                    if (isArabic) "جاري تثبيت التحديث..." else "Installing update..."
                                }
                                !bannerError.isNullOrBlank() -> {
                                    bannerError
                                }
                                else -> {
                                    if (bannerTotalBytes > 0L) {
                                        if (isArabic) "جاري تحميل التحديث ($bannerPercent%)"
                                        else "Downloading update ($bannerPercent%)"
                                    } else {
                                        if (isArabic) "جاري تحميل التحديث..."
                                        else "Downloading update..."
                                    }
                                }
                            },
                            color = aura.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (bannerReady) {
                            Box(
                                modifier = Modifier
                                    .glassContainer(
                                        isCircle = true,
                                        fallbackBg = Color(0xFF22C55E),
                                        tintColor = Color(0xCC22C55E),
                                        accentColor = Color(0xFF22C55E),
                                        useBackdropCapture = false
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        if (isGithubBanner) {
                                            AppUpdateChecker.openDownloadedApkForInstall(
                                                context = context,
                                                fallbackReleaseUrl = availableUpdate?.releasePageUrl
                                                    ?: AppUpdateChecker.REPO_URL,
                                                directApkUrl = availableUpdate?.apkDownloadUrl
                                            )
                                        } else {
                                            playUpdateController.completeFlexibleUpdate()
                                        }
                                    }
                                    .testTag("in_app_update_install_button")
                            ) {
                                Text(
                                    text = if (isArabic) "تثبيت الآن" else "Install",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        } else if (!bannerError.isNullOrBlank()) {
                            IconButton(
                                onClick = {
                                    if (isGithubBanner) {
                                        AppUpdateChecker.resetDownloadState()
                                    } else {
                                        playUpdateController.dismissError()
                                    }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Dismiss",
                                    tint = aura.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    if (bannerDownloading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (bannerTotalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { bannerProgress },
                                color = aura.accentCyan,
                                trackColor = aura.surfaceSubtle,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        } else {
                            LinearProgressIndicator(
                                color = aura.accentCyan,
                                trackColor = aura.surfaceSubtle,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    } else if (bannerInstalling) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            color = Color(0xFF22C55E),
                            trackColor = aura.surfaceSubtle,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }



        // Compact live indicator when a free 1-minute theme trial is running across the app
        val runningTrial = activeThemeTrial
        if (runningTrial != null && !isFullScreenVideoActive && !isInSystemPipMode) {
            val secText = runningTrial.remainingSeconds.toString().padStart(2, '0')
            val hasOverlayOpen = isSystemSettingsOpen ||
                isStatisticsOpen ||
                isEditingProfile ||
                isShieldFarmingOpen ||
                isMimicSanctuaryOpen ||
                isRoadmapOpen ||
                isVaultOpen ||
                isFlameShieldLabsOpen ||
                isKeyWorkshopsOpen
            val trialBottomPadding = if (effectiveBottomBarHideProgress < 0.99f && !hasOverlayOpen) {
                bottomBarHeightDp + 10.dp
            } else {
                14.dp
            }
            val trialHorizontalPadding = if (currentDestination == NavDestination.LISTEN && !isListenFullPlayerOpen && !hasOverlayOpen) {
                88.dp
            } else {
                24.dp
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = trialBottomPadding, start = trialHorizontalPadding, end = trialHorizontalPadding)
                    .widthIn(max = 248.dp)
                    .liquidGlassSurface(
                        config = liquidGlassConfig,
                        isCircle = true,
                        minOpacity = 0.95f
                    ),
                shape = RoundedCornerShape(50),
                color = if (liquidGlassConfig.enabled) Color.Transparent else aura.surfaceElevated.copy(alpha = maxOf(aura.surfaceElevated.alpha, 0.95f)),
                border = if (liquidGlassConfig.enabled) null else BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.55f)),
                shadowElevation = if (liquidGlassConfig.enabled) 0.dp else 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) {
                            "⏱️ تجربة مجانية: ${runningTrial.theme.displayName} • 00:$secText"
                        } else {
                            "⏱️ Free Trial: ${runningTrial.theme.displayName} • 00:$secText"
                        },
                        color = aura.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Global Snackbar for feedback (avoids Listen Mini-Disc and Video Mini-PiP collisions)
        val isMiniPipShowing = activePlayerMedia != null && isPlayerInMiniPip && !isInSystemPipMode
        val snackbarModifier = if (isMiniPipShowing) {
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 68.dp)
        } else {
            val dynamicBottom = when {
                currentDestination == NavDestination.LISTEN && !isListenFullPlayerOpen ->
                    (bottomBarHeightDp + 88.dp).coerceAtLeast(156.dp)
                effectiveBottomBarHideProgress < 0.99f ->
                    (bottomBarHeightDp + 12.dp).coerceAtLeast(80.dp)
                else -> 24.dp
            }
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = dynamicBottom)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = snackbarModifier
        ) { data ->
            if (liquidGlassConfig.enabled) {
                val radiusDp = liquidGlassConfig.resolvedCornerDp(16f, 10f, 26f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .glassContainer(
                            defaultRadiusDp = radiusDp,
                            fallbackBg = aura.dialogBg.copy(alpha = maxOf(aura.dialogBg.alpha, 0.95f)),
                            accentColor = aura.accentCyan,
                            useBackdropCapture = true,
                            minOpacity = 0.95f
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = data.visuals.message,
                            color = aura.textPrimary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            modifier = Modifier.weight(1f)
                        )
                        data.visuals.actionLabel?.let { actionLabel ->
                            TextButton(onClick = { data.performAction() }) {
                                Text(
                                    text = actionLabel,
                                    color = aura.accentCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Snackbar(snackbarData = data)
            }
        }
    }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
