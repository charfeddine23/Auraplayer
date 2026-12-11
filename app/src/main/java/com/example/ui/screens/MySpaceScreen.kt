package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.R
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.util.LocalMediaScanner
import com.example.ui.components.AuraBrandEmblemKind
import com.example.ui.components.AuraUnifiedTopBanner
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.MySpaceHistorySheet
import com.example.ui.components.MySpaceLikedVideosSheet
import com.example.ui.components.MySpaceOfflineMediaSheet
import com.example.ui.components.MySpaceWatchlistSheet
import com.example.ui.components.allPulseCatalogMediaItems
import com.example.ui.components.toPulseHomeMediaItem
import com.example.ui.components.formatCleanTitle
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import com.example.ui.viewmodel.WatchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun MySpaceScreen(
    streakViewModel: StreakViewModel,
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit = {},
    onOpenVault: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onOpenShieldFarming: () -> Unit = {},
    onOpenStatistics: () -> Unit = {},
    onOpenSystemSettings: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    isCheckingForUpdates: Boolean = false,
    onPlayMedia: (MediaItem) -> Unit = {},
    onNavigateToWatch: () -> Unit = {},
    onNavigateToListen: () -> Unit = {},
    watchViewModel: WatchViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val scope = rememberCoroutineScope()

    val uiState by streakViewModel.uiState.collectAsState()
    val xpState by streakViewModel.xpState.collectAsState()
    val userName by streakViewModel.userName.collectAsState()
    val userAvatarUri by streakViewModel.userAvatarUri.collectAsState()
    val userAvatarPreset by streakViewModel.userAvatarPreset.collectAsState()
    val cyberAvatarConfig by streakViewModel.cyberAvatarConfig.collectAsState()
    val isPremiumActivated by streakViewModel.isPremiumActivated.collectAsState()
    val savedMediaIds by streakViewModel.savedMediaIds.collectAsState()
    val watchHistory by streakViewModel.watchHistory.collectAsState()
    val bookmarkGroups by watchViewModel.bookmarkGroups.collectAsState()

    val isArabic = currentLanguage == AppLanguage.ARABIC
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val prefsRepo = remember(context) { StreakPreferencesRepository.getInstance(context) }

    var showWatchlistSheet by remember { mutableStateOf(false) }
    var showLikedVideosSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showDisplaySheet by remember { mutableStateOf(false) }
    var showResetProfileDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val localVideos = remember { mutableStateListOf<LocalDeviceVideo>() }
    var likedVideoKeys by remember { mutableStateOf(prefsRepo.getShortLikedVideoKeys()) }

    LaunchedEffect(Unit) {
        likedVideoKeys = prefsRepo.getShortLikedVideoKeys()
        if (LocalMediaScanner.hasStorageOrVideoPermission(context)) {
            val scanned = withContext(Dispatchers.IO) {
                LocalMediaScanner.scanDeviceVideos(context)
            }
            localVideos.clear()
            localVideos.addAll(scanned)
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2200)
            statusBanner = null
        }
    }

    val pickAvatarPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val persistedUri = withContext(Dispatchers.IO) {
                    runCatching {
                        val sharedDir = File(context.filesDir, "shared").apply { mkdirs() }
                        sharedDir.listFiles { f ->
                            f.isFile && f.name.startsWith("profile_avatar_")
                        }?.forEach { it.delete() }
                        val destFile = File(sharedDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                        val maxBytes = 10L * 1024L * 1024L
                        var totalRead = 0L
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(destFile).use { output ->
                                val buf = ByteArray(8192)
                                while (true) {
                                    val read = input.read(buf)
                                    if (read == -1) break
                                    totalRead += read
                                    if (totalRead > maxBytes) {
                                        throw IllegalStateException("Image exceeds 10 MB limit")
                                    }
                                    output.write(buf, 0, read)
                                }
                            }
                        } ?: throw IllegalStateException("Cannot open picked image")
                        if (destFile.exists() && destFile.length() > 0L) {
                            Uri.fromFile(destFile).toString()
                        } else {
                            null
                        }
                    }.getOrNull()
                }
                if (persistedUri != null) {
                    streakViewModel.clearEquippedCyberAvatar(isArabic = isArabic, silent = true)
                    streakViewModel.updateProfile(
                        name = userName.take(60),
                        avatarUri = persistedUri,
                        presetId = userAvatarPreset
                    )
                    statusBanner = if (isArabic) "تم تحديث صورة الحساب" else "Profile photo updated"
                }
            }
        }
    }

    val pickLocalVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val resolved = withContext(Dispatchers.IO) {
                    uris.map { uri -> LocalMediaScanner.parseUriToLocalVideo(context, uri) }
                }
                val merged = (resolved + localVideos).distinctBy { it.uriString ?: it.id }
                localVideos.clear()
                localVideos.addAll(merged)
                resolved.firstOrNull()?.let { first ->
                    onPlayMedia(first.toPulseHomeMediaItem())
                }
            }
        }
    }

    val allCatalog = remember { allPulseCatalogMediaItems() }
    val localThumbMap = remember(localVideos.toList()) {
        localVideos.associate { it.id to it.bitmap }
    }
    val savedMediaItems = remember(savedMediaIds, allCatalog, localVideos.toList()) {
        val localAsMedia = localVideos.map { it.toPulseHomeMediaItem() }
        val pool = allCatalog + localAsMedia
        pool.filter { it.id in savedMediaIds }.distinctBy { it.id }
    }
    val likedLocalVideos = remember(likedVideoKeys, localVideos.toList()) {
        localVideos.filter { video ->
            val key = prefsRepo.canonicalVideoKey(video.id, video.uriString)
            likedVideoKeys.contains(key) || likedVideoKeys.contains(video.id)
        }
    }

    val displayName = userName.trim().ifBlank {
        if (isArabic) "زائر أورا" else "Aura Explorer"
    }
    val profileSubtitle = if (isArabic) {
        "المستوى ${xpState.unlockedLevel} · سلسلة ${uiState.streakDays} يوم"
    } else {
        "Lv.${xpState.unlockedLevel} · ${uiState.streakDays}d Streak"
    }

    val canvasBg = aura.background
    val dividerColor = aura.borderMuted
    val bottomBarPad = LocalFloatingBottomBarPadding.current
    val haptic = LocalHapticFeedback.current
    val headerPalette = rememberAuraUnifiedHeaderPalette()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            headerPalette.warmGlowColor,
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.20f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.24f, size.height * 0.20f)
                )
            }
            .testTag("my_space_screen")
    ) {
        if (aura.hasGridBackdrop || glassConfig.enabled) {
            AuraAtmosphericLayer()
        }

        Column(modifier = Modifier.fillMaxSize()) {
            AuraUnifiedTopBanner(
                palette = headerPalette,
                emblemKind = AuraBrandEmblemKind.MY_SPACE,
                brandTitle = if (isArabic) "مساحتي" else "AuraSpace",
                isArabic = isArabic
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSystemSettings()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("myspace_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = if (isArabic) "الإعدادات" else "Settings",
                        tint = headerPalette.textPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(23.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNavigateToEditProfile()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("myspace_edit_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = if (isArabic) "تعديل الملف الشخصي" else "Edit Profile",
                        tint = headerPalette.textPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.7.dp, color = headerPalette.tabStripHairline)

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
                    contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp + bottomBarPad),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {

            item(key = "profile_hero") {
                MySpaceProfileHeroHeader(
                    displayName = displayName,
                    subtitle = profileSubtitle,
                    userAvatarUri = userAvatarUri,
                    presetId = userAvatarPreset,
                    cyberAvatarConfig = cyberAvatarConfig,
                    isArabic = isArabic,
                    bodyFont = bodyFont,
                    onPickPhotoClick = {
                        pickAvatarPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onEditProfileClick = onNavigateToEditProfile
                )
            }

            item(key = "section_library") {
                MySpaceSectionGroup(useGlass = glassConfig.enabled) {
                    MySpaceMenuRow(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = if (isArabic) "المفضلة" else "Favourites",
                        bodyFont = bodyFont,
                        trailingBadge = likedLocalVideos.size.takeIf { it > 0 }?.toString(),
                        testTag = "myspace_lib_liked",
                        onClick = {
                            likedVideoKeys = prefsRepo.getShortLikedVideoKeys()
                            showLikedVideosSheet = true
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = if (isArabic) "المشاهدة لاحقاً" else "Watch later",
                        bodyFont = bodyFont,
                        trailingBadge = savedMediaItems.size.takeIf { it > 0 }?.toString(),
                        testTag = "myspace_lib_watch_later",
                        onClick = { showWatchlistSheet = true }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.FileDownload,
                        title = if (isArabic) "التنزيلات والملفات" else "Downloads",
                        bodyFont = bodyFont,
                        trailingBadge = localVideos.size.takeIf { it > 0 }?.toString(),
                        testTag = "myspace_lib_downloads",
                        onClick = { showOfflineSheet = true }
                    )
                }
            }

            item(key = "section_preferences_and_features") {
                MySpaceSectionGroup(useGlass = glassConfig.enabled) {
                    MySpaceMenuRow(
                        icon = Icons.Rounded.Language,
                        title = if (isArabic) "اللغة" else "Language",
                        bodyFont = bodyFont,
                        trailingBadge = if (isArabic) currentLanguage.labelAr else currentLanguage.labelEn,
                        onClick = { showLanguageSheet = true }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.Palette,
                        title = if (isArabic) "المظهر والعرض" else "Display",
                        bodyFont = bodyFont,
                        trailingBadge = if (isArabic) currentThemeMode.labelAr else currentThemeMode.labelEn,
                        onClick = { showDisplaySheet = true }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.Shield,
                        title = if (isArabic) "الدروع والمختبر" else "Shields & Labs",
                        bodyFont = bodyFont,
                        trailingBadge = "${uiState.shieldsCount}/${uiState.maxShields}",
                        testTag = "myspace_lib_shields",
                        onClick = onOpenShieldFarming
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.BarChart,
                        title = if (isArabic) "الإحصائيات والتقارير" else "Statistics",
                        bodyFont = bodyFont,
                        testTag = "myspace_lib_analytics",
                        onClick = onOpenStatistics
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.CreditCard,
                        title = if (isPremiumActivated) {
                            if (isArabic) "الخزنة والعضوية · PRO" else "Subscription & Vault"
                        } else {
                            if (isArabic) "الخزنة والعضوية" else "Subscription & Vault"
                        },
                        bodyFont = bodyFont,
                        trailingBadge = if (isPremiumActivated) "PRO" else null,
                        onClick = onOpenVault
                    )
                }
            }

            item(key = "section_maintenance") {
                MySpaceSectionGroup(useGlass = glassConfig.enabled) {
                    MySpaceMenuRow(
                        icon = Icons.Rounded.DeleteOutline,
                        title = if (isArabic) "مسح الذاكرة المؤقتة" else "Clear Cache",
                        bodyFont = bodyFont,
                        onClick = {
                            val freedMb = streakViewModel.clearThumbnailCache()
                            statusBanner = if (isArabic) {
                                "تم تنظيف ${freedMb}MB من الذاكرة المؤقتة"
                            } else {
                                "Cleared ${freedMb}MB of cache"
                            }
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.Rounded.Schedule,
                        title = if (isArabic) "سجل المشاهدة" else "Clear history",
                        bodyFont = bodyFont,
                        trailingBadge = watchHistory.size.takeIf { it > 0 }?.toString(),
                        testTag = "myspace_history_row",
                        onClick = { showHistorySheet = true }
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = headerPalette.tabStripHairline,
                        modifier = Modifier.padding(start = 52.dp)
                    )
                    MySpaceMenuRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        title = if (isArabic) "إعادة تعيين الحساب" else "Log Out",
                        bodyFont = bodyFont,
                        isDanger = true,
                        onClick = { showResetProfileDialog = true }
                    )
                }
            }

            item(key = "app_version_footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 6.dp)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isCheckingForUpdates) { onCheckForUpdates() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isCheckingForUpdates && isArabic -> "جاري التحقق من التحديثات..."
                            isCheckingForUpdates -> "Checking for updates..."
                            isArabic -> "إصدار التطبيق ${BuildConfig.VERSION_NAME}"
                            else -> "App version ${BuildConfig.VERSION_NAME}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textTertiary,
                            fontSize = 12.5.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
            }
        }

        if (statusBanner != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .stableStatusBarsPadding()
                    .padding(start = 20.dp, top = 64.dp, end = 20.dp, bottom = 12.dp)
                    .glassContainer(
                        defaultRadiusDp = 14f,
                        fallbackBg = aura.dialogBg,
                        fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
                        useBackdropCapture = true
                    )
            ) {
                Text(
                    text = statusBanner!!,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                )
            }
        }

        if (showLanguageSheet) {
            MySpaceLanguageSheet(
                currentLanguage = currentLanguage,
                isArabic = isArabic,
                bodyFont = bodyFont,
                onSelectLanguage = onLanguageChange,
                onDismiss = { showLanguageSheet = false }
            )
        }

        if (showDisplaySheet) {
            MySpaceDisplaySheet(
                currentThemeMode = currentThemeMode,
                isArabic = isArabic,
                bodyFont = bodyFont,
                onSelectThemeMode = onThemeModeChange,
                onOpenFullSettings = onOpenSystemSettings,
                onDismiss = { showDisplaySheet = false }
            )
        }

        if (showResetProfileDialog) {
            MySpaceResetProfileDialog(
                isArabic = isArabic,
                bodyFont = bodyFont,
                onConfirmReset = {
                    streakViewModel.clearEquippedCyberAvatar(isArabic = isArabic, silent = true)
                    streakViewModel.updateProfile(name = "", avatarUri = null, presetId = 0)
                    statusBanner = if (isArabic) "تمت إعادة تعيين الحساب" else "Profile identity reset"
                },
                onDismiss = { showResetProfileDialog = false }
            )
        }

        if (showWatchlistSheet) {
            MySpaceWatchlistSheet(
                savedItems = savedMediaItems,
                thumbMap = localThumbMap,
                isArabic = isArabic,
                onPlayMedia = onPlayMedia,
                onRemoveSaved = { item ->
                    streakViewModel.toggleSavedMedia(
                        mediaId = item.id,
                        title = if (isArabic) item.titleArabic ?: item.title else item.title,
                        isArabic = isArabic
                    )
                },
                onDismiss = { showWatchlistSheet = false }
            )
        }

        if (showLikedVideosSheet) {
            MySpaceLikedVideosSheet(
                likedVideos = likedLocalVideos,
                isArabic = isArabic,
                onPlayLocalVideo = { video ->
                    onPlayMedia(video.toPulseHomeMediaItem())
                },
                onUnlikeVideo = { video ->
                    val updated = prefsRepo.setShortLiked(video.id, video.uriString, liked = false)
                    likedVideoKeys = updated
                },
                onDismiss = { showLikedVideosSheet = false }
            )
        }

        if (showHistorySheet) {
            MySpaceHistorySheet(
                history = watchHistory,
                isArabic = isArabic,
                onResumeEntry = { entry ->
                    val matchedCatalog = allCatalog.firstOrNull { it.id == entry.id }
                    val media = matchedCatalog?.copy(initialSeekPositionMs = entry.positionMs) ?: MediaItem(
                        id = entry.id,
                        title = formatCleanTitle(entry.title, true),
                        subtitleBadge = if (entry.uriString != null) "OFFLINE • LOCAL" else "RESUME",
                        posterRes = if (entry.thumbnailRes != 0) entry.thumbnailRes else R.drawable.img_hero_poster,
                        backdropRes = if (entry.thumbnailRes != 0) entry.thumbnailRes else R.drawable.img_hero_poster,
                        uriString = entry.uriString,
                        initialSeekPositionMs = entry.positionMs,
                        progress = entry.progress
                    )
                    onPlayMedia(media)
                },
                onRemoveEntry = { entry ->
                    streakViewModel.removeWatchHistoryItem(entry.id, entry.uriString)
                },
                onClearAll = {
                    streakViewModel.clearWatchHistory(isArabic = isArabic)
                    statusBanner = if (isArabic) "تم مسح سجل المشاهدة" else "Watch history cleared"
                },
                onDismiss = { showHistorySheet = false }
            )
        }

        if (showOfflineSheet) {
            MySpaceOfflineMediaSheet(
                localVideos = localVideos.toList(),
                bookmarkGroups = bookmarkGroups,
                isArabic = isArabic,
                onPlayLocalVideo = { video ->
                    onPlayMedia(video.toPulseHomeMediaItem())
                },
                onPickLocalVideo = {
                    pickLocalVideoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                onOpenWatchHub = onNavigateToWatch,
                onDismiss = { showOfflineSheet = false }
            )
        }
    }
}

@Composable
private fun MySpaceSectionGroup(
    useGlass: Boolean,
    content: @Composable () -> Unit
) {
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    if (useGlass) {
        GlassSurface(
            defaultRadiusDp = 12f,
            minGlassRadiusDp = 10f,
            maxGlassRadiusDp = 22f,
            fallbackColor = headerPalette.surfaceCard,
            fallbackBorder = BorderStroke(0.8.dp, headerPalette.cardBorder),
            accentColor = ProfileEmeraldAccent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                content()
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = headerPalette.surfaceCard,
            border = BorderStroke(0.8.dp, headerPalette.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                content()
            }
        }
    }
}
