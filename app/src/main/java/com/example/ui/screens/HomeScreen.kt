package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MediaItem
import com.example.media.ListenPlaybackManager
import com.example.ui.components.HomeSnowfallLayer
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.WatchEditorialSectionHeader
import com.example.ui.components.formatCleanTitle
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import java.util.Locale

@Composable
fun HomeScreen(
    streakViewModel: StreakViewModel,
    onOpenMimicSanctuary: () -> Unit = {},
    onOpenRoadmap: () -> Unit = {},
    onPlayMedia: (MediaItem) -> Unit = {},
    onNavigateToWatch: () -> Unit = {},
    onNavigateToListen: () -> Unit = {},
    onOpenFlameShieldLabs: () -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    isArabic: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current

    val uiState by streakViewModel.uiState.collectAsState()
    val forgeState by streakViewModel.forgeState.collectAsState()
    val userName by streakViewModel.userName.collectAsState()
    val cyberAvatarConfig by streakViewModel.cyberAvatarConfig.collectAsState()
    val watchHistory by streakViewModel.watchHistory.collectAsState()

    val listenManager = remember(context) { ListenPlaybackManager.getInstance(context) }
    val audioPlaylist by listenManager.playlist.collectAsState()
    val currentAudioIndex by listenManager.currentTrackIndex.collectAsState()
    val totalPlaysCount by listenManager.totalPlaysCount.collectAsState()
    val isAudioPlaying by listenManager.isPlaying.collectAsState()
    val audioPositionMs by listenManager.currentPositionMs.collectAsState()
    val audioDurationMs by listenManager.currentDurationMs.collectAsState()

    val audioProgressStep = remember(audioPositionMs, audioDurationMs) {
        if (audioDurationMs > 0f && audioPositionMs > 1000f) {
            (((audioPositionMs / audioDurationMs).coerceIn(0f, 1f)) * 40f).toInt() / 40f
        } else {
            null
        }
    }

    var selectedTab by remember { mutableStateOf(HomeFilterTab.ALL) }
    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }

    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val displayName = userName.ifBlank { if (isArabic) "زائر أورا" else "Aura Explorer" }
    val activeTabColor = aura.accentEmerald
    val canvasBackground = aura.background

    val watchTargetMin = (uiState.dailyGoalSeconds / 60).coerceAtLeast(1)
    val listenTargetMin = (uiState.dailyListenGoalSeconds / 60).coerceAtLeast(1)

    val allCarouselCards = remember(
        selectedTab,
        uiState,
        forgeState,
        isArabic
    ) {
        val watchCard = HomeTaskCardModel(
            id = "daily_watch",
            badgeText = if (isArabic) "هدف $watchTargetMin د" else "${watchTargetMin}m goal",
            title = if (isArabic) "هدف المشاهدة\nاليومي" else "Daily watch\ngoal",
            progress = uiState.watchProgress,
            gradientStart = Color(0xFFB57722),
            gradientEnd = Color(0xFF6B4416),
            testTag = "daily_watch_progress_card",
            onClick = { showDailyGoalSheet = true }
        )

        val listenCard = HomeTaskCardModel(
            id = "daily_listen",
            badgeText = if (isArabic) "هدف $listenTargetMin د" else "${listenTargetMin}m goal",
            title = if (isArabic) "نبض الاستماع\nوالموسيقى" else "Audio pulse\nsession",
            progress = uiState.listenProgress,
            gradientStart = Color(0xFF3E342B),
            gradientEnd = Color(0xFF1E1915),
            onClick = { onNavigateToListen() }
        )

        val shieldRatio = (uiState.shieldsCount.toFloat() / uiState.maxShields.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val streakCard = HomeTaskCardModel(
            id = "streak_shields",
            badgeText = if (isArabic) "${uiState.streakDays} يوم" else "${uiState.streakDays}d streak",
            title = if (isArabic) "سلسلة الحماسة\nوالدروع" else "Streak flame\n& shields",
            progress = if (uiState.streakDays > 0) maxOf(shieldRatio, uiState.dailyProgress) else shieldRatio,
            gradientStart = Color(0xFF8A4B22),
            gradientEnd = Color(0xFF472410),
            testTag = "streak_status_card",
            onClick = { onOpenFlameShieldLabs() }
        )

        when (selectedTab) {
            HomeFilterTab.ALL -> listOf(watchCard, listenCard, streakCard)
            HomeFilterTab.VIDEOS -> listOf(watchCard, streakCard)
            HomeFilterTab.AUDIO -> listOf(listenCard)
        }
    }

    val audioAccentColor = if (aura.isDark) Color(0xFFE7CA98) else Color(0xFF8A6230)
    val watchAccentColor = if (aura.isDark) Color(0xFFD99F4B) else Color(0xFFB57722)

    val activityRows = remember(
        selectedTab,
        watchHistory,
        audioPlaylist,
        currentAudioIndex,
        uiState,
        forgeState,
        totalPlaysCount,
        isAudioPlaying,
        audioProgressStep,
        aura.isDark,
        isArabic
    ) {
        val currentTrack = audioPlaylist.getOrNull(currentAudioIndex) ?: audioPlaylist.firstOrNull()
        val latestWatch = watchHistory.firstOrNull()

        val watchResumeRow = if (latestWatch != null) {
            val remainingLabel = when {
                latestWatch.remainingMs >= 60_000L -> {
                    val remMins = (latestWatch.remainingMs / 60_000L).coerceAtLeast(1L)
                    if (isArabic) "متبقي $remMins د" else "${remMins}m left"
                }
                latestWatch.remainingMs > 1000L -> {
                    val remSecs = (latestWatch.remainingMs / 1000L).coerceAtLeast(1L)
                    if (isArabic) "متبقي $remSecs ث" else "${remSecs}s left"
                }
                else -> null
            }
            val watchSubtitle = listOfNotNull(
                formatHistoryTimestamp(latestWatch.timestamp, isArabic),
                remainingLabel
            ).joinToString(" • ")

            HomeActivityRowModel(
                id = "recent_watch_${latestWatch.id}",
                icon = Icons.Rounded.PlayArrow,
                eyebrow = if (isArabic) "إكمال المشاهدة" else "Continue Watching",
                title = formatCleanTitle(latestWatch.title, true),
                subtitle = watchSubtitle,
                kind = HomeResumeKind.WATCH,
                progress = latestWatch.progress,
                badgeText = "${latestWatch.progressPercent}%",
                mediaUri = latestWatch.uriString,
                fallbackResId = if (latestWatch.thumbnailRes != 0) latestWatch.thumbnailRes else R.drawable.img_hero_poster,
                accentColor = watchAccentColor,
                testTag = "home_continue_watching_card",
                onClick = { onPlayMedia(latestWatch.toResumableMediaItem()) },
                menuActions = listOf(
                    HomeActivityMenuAction(
                        label = if (isArabic) "استكمال المشاهدة" else "Resume video",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onPlayMedia(latestWatch.toResumableMediaItem()) }
                    ),
                    HomeActivityMenuAction(
                        label = if (isArabic) "فتح مكتبة الفيديو" else "Open Watch hub",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { onNavigateToWatch() }
                    )
                )
            )
        } else {
            HomeActivityRowModel(
                id = "watch_hub_shortcut",
                icon = Icons.Rounded.PlayArrow,
                eyebrow = if (isArabic) "إكمال المشاهدة" else "Continue Watching",
                title = if (isArabic) "استكشف فيديوهات الجهاز" else "Explore local videos",
                subtitle = if (isArabic) "شاهد $watchTargetMin دقائق لإشعال سلسلة اليوم" else "Watch ${watchTargetMin}m to ignite today's streak",
                kind = HomeResumeKind.SHORTCUT,
                badgeText = if (isArabic) "مكتبة الفيديو" else "Watch Hub",
                accentColor = watchAccentColor,
                testTag = "home_continue_watching_card",
                onClick = { onNavigateToWatch() },
                menuActions = listOf(
                    HomeActivityMenuAction(
                        label = if (isArabic) "فتح صفحة المشاهدة" else "Open Watch tab",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onNavigateToWatch() }
                    ),
                    HomeActivityMenuAction(
                        label = if (isArabic) "تفاصيل الهدف اليومي" else "Daily Goal details",
                        icon = Icons.Rounded.Tune,
                        onClick = { showDailyGoalSheet = true }
                    )
                )
            )
        }

        val audioResumeRow = currentTrack?.let { track ->
            val trackDurMins = (track.durationSeconds / 60).coerceAtLeast(0)
            val trackDurSecs = (track.durationSeconds % 60).coerceAtLeast(0)
            val trackDurLabel = String.format(Locale.US, "%d:%02d", trackDurMins, trackDurSecs)
            val audioSubtitle = if (isAudioPlaying) {
                "${if (isArabic) "قيد التشغيل الآن" else "Playing now"} • ${track.artist}"
            } else {
                "${track.artist} • $totalPlaysCount ${if (isArabic) "تشغيل" else "plays"}"
            }

            HomeActivityRowModel(
                id = "recent_audio_${track.id}",
                icon = Icons.Rounded.MusicNote,
                eyebrow = if (isArabic) "إكمال الاستماع" else "Continue Listening",
                title = track.title,
                subtitle = audioSubtitle,
                kind = HomeResumeKind.LISTEN,
                progress = audioProgressStep,
                badgeText = if (isAudioPlaying) {
                    if (isArabic) "يعمل الآن" else "Live"
                } else {
                    trackDurLabel
                },
                mediaUri = track.audioUri,
                albumArtUri = track.albumArtUri,
                fallbackResId = track.albumCoverRes,
                isCurrentlyPlaying = isAudioPlaying,
                accentColor = audioAccentColor,
                testTag = "home_continue_listening_card",
                onClick = {
                    listenManager.playTrackObject(track, isArabic = isArabic)
                    onNavigateToListen()
                },
                menuActions = listOf(
                    HomeActivityMenuAction(
                        label = if (isArabic) "تشغيل المقطع" else "Play track",
                        icon = Icons.Rounded.Headphones,
                        onClick = {
                            listenManager.playTrackObject(track, isArabic = isArabic)
                            onNavigateToListen()
                        }
                    ),
                    HomeActivityMenuAction(
                        label = if (isArabic) "الانتقال إلى استماع" else "Open Listen tab",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { onNavigateToListen() }
                    )
                )
            )
        }

        when (selectedTab) {
            HomeFilterTab.ALL -> buildList {
                add(watchResumeRow)
                if (audioResumeRow != null) add(audioResumeRow)
            }

            HomeFilterTab.VIDEOS -> listOf(
                watchResumeRow
            )

            HomeFilterTab.AUDIO -> listOf(
                audioResumeRow ?: HomeActivityRowModel(
                    id = "listen_hub_shortcut",
                    icon = Icons.Rounded.Headphones,
                    eyebrow = if (isArabic) "إكمال الاستماع" else "Continue Listening",
                    title = if (isArabic) "استكشف مكتبة الصوتيات" else "Explore audio library",
                    subtitle = if (isArabic) "استمع $listenTargetMin دقائق لرفع نبض اليوم" else "Listen ${listenTargetMin}m to boost today's pulse",
                    kind = HomeResumeKind.SHORTCUT,
                    badgeText = if (isArabic) "مكتبة الصوتيات" else "Listen Hub",
                    accentColor = audioAccentColor,
                    testTag = "home_continue_listening_card",
                    onClick = { onNavigateToListen() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "فتح صفحة الاستماع" else "Open Listen tab",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { onNavigateToListen() }
                        )
                    )
                )
            )
        }
    }

    val bottomBarPad = LocalFloatingBottomBarPadding.current
    val headerPalette = rememberAuraUnifiedHeaderPalette()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground)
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
            .testTag("home_screen_minimal")
    ) {
        if (aura.hasGridBackdrop || glassConfig.enabled) {
            AuraAtmosphericLayer()
        }

        HomeSnowfallLayer(
            isActive = uiState.streakDays == 0,
            isForegroundBokeh = false
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                top = 6.dp,
                bottom = 28.dp + bottomBarPad
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "top_bar") {
                HomeTopBar(
                    streakDays = uiState.streakDays,
                    flameShieldsCount = forgeState.flameShieldsCount,
                    isArabic = isArabic,
                    bodyFont = bodyFont,
                    onFlameShieldClick = onOpenMimicSanctuary,
                    onSearchClick = { showSearchSheet = true }
                )
            }

            item(key = "greeting_header") {
                HomeGreetingHeader(
                    displayName = displayName,
                    cyberAvatarConfig = cyberAvatarConfig,
                    isArabic = isArabic,
                    bodyFont = bodyFont,
                    onAvatarClick = { onOpenEditProfile() }
                )
            }

            item(key = "section_heading_and_tabs") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WatchEditorialSectionHeader(
                        title = if (isArabic) "نشاطي اليومي" else "Daily Pulse",
                        isArabic = isArabic,
                        actionLabel = if (isArabic) "تفاصيل الهدف" else "Goal details",
                        onActionClick = { showDailyGoalSheet = true },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerPalette.tabStripBg)
                            .padding(vertical = 5.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(HomeFilterTab.entries, key = { it.name }) { tab ->
                            val isSelected = selectedTab == tab
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            headerPalette.activePillTop,
                                                            headerPalette.activePillBottom
                                                        )
                                                    )
                                                )
                                                .border(
                                                    0.9.dp,
                                                    headerPalette.activePillBorder,
                                                    RoundedCornerShape(50)
                                                )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedTab = tab
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val labelText = if (isArabic) tab.labelAr else tab.labelEn
                                Text(
                                    text = if (isSelected && !isArabic) labelText.uppercase() else labelText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = bodyFont,
                                        color = if (isSelected) headerPalette.activeTabText else headerPalette.inactiveTabText,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = if (isSelected) 11.5.sp else 12.sp,
                                        letterSpacing = if (isSelected && !isArabic) 0.45.sp else 0.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        item(key = "page_mimic") {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .border(0.8.dp, headerPalette.cardBorder, RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenMimicSanctuary()
                                    }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                                    .testTag("home_daily_pulse_mimic_tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = headerPalette.accentAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Mimic",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = headerPalette.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        item(key = "page_roadmap") {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .border(0.8.dp, headerPalette.cardBorder, RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenRoadmap()
                                    }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                                    .testTag("home_daily_pulse_achievements_tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = headerPalette.brandGoldLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Roadmap",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = headerPalette.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "featured_carousel") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allCarouselCards, key = { it.id }) { card ->
                        HomeFeaturedTaskCard(
                            card = card,
                            isArabic = isArabic,
                            bodyFont = bodyFont
                        )
                    }
                }
            }

            item(key = "resume_section_header") {
                WatchEditorialSectionHeader(
                    title = if (isArabic) "واصل من حيث توقفت" else "Continue Playback",
                    isArabic = isArabic,
                    actionLabel = if (isArabic) "عرض الكل" else "See all",
                    onActionClick = onNavigateToWatch,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 6.dp)
                )
            }

            items(activityRows, key = { it.id }) { rowItem ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HomeActivityRowCard(
                        item = rowItem,
                        bodyFont = bodyFont,
                        isArabic = isArabic
                    )
                }
            }
        }

        if (showDailyGoalSheet) {
            DailyGoalBreakdownSheet(
                uiState = uiState,
                isArabic = isArabic,
                bodyFont = bodyFont,
                onDismiss = { showDailyGoalSheet = false }
            )
        }

        if (showSearchSheet) {
            HomeSearchSheet(
                isArabic = isArabic,
                bodyFont = bodyFont,
                audioTracks = audioPlaylist,
                onDismiss = { showSearchSheet = false },
                onPlayMedia = onPlayMedia,
                onPlayAudioTrack = { track ->
                    listenManager.playTrackObject(track, isArabic = isArabic)
                    onNavigateToListen()
                }
            )
        }
    }
}
