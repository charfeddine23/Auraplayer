package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.VaultProgressionRegistry
import com.example.media.ListenPlaybackManager
import com.example.ui.components.HomeSnowfallLayer
import com.example.ui.components.LocalFloatingBottomBarPadding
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
    onNavigateToRoadmap: () -> Unit,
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
    val xpState by streakViewModel.xpState.collectAsState()
    val forgeState by streakViewModel.forgeState.collectAsState()
    val userName by streakViewModel.userName.collectAsState()
    val cyberAvatarConfig by streakViewModel.cyberAvatarConfig.collectAsState()
    val watchHistory by streakViewModel.watchHistory.collectAsState()

    val listenManager = remember(context) { ListenPlaybackManager.getInstance(context) }
    val audioPlaylist by listenManager.playlist.collectAsState()
    val currentAudioIndex by listenManager.currentTrackIndex.collectAsState()
    val totalPlaysCount by listenManager.totalPlaysCount.collectAsState()

    var selectedTab by remember { mutableStateOf(HomeFilterTab.ALL) }
    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }

    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val displayName = userName.ifBlank { if (isArabic) "زائر أورا" else "Aura Explorer" }
    val activeTabColor = if (aura.isDark) Color(0xFF4ADE80) else Color(0xFF17A34A)
    val canvasBackground = aura.background

    val watchMin = uiState.dailyWatchSeconds / 60
    val watchSec = uiState.dailyWatchSeconds % 60
    val listenMin = uiState.dailyListenSeconds / 60
    val listenSec = uiState.dailyListenSeconds % 60
    val watchTargetMin = (uiState.dailyGoalSeconds / 60).coerceAtLeast(1)
    val listenTargetMin = (uiState.dailyListenGoalSeconds / 60).coerceAtLeast(1)

    val allCarouselCards = remember(
        selectedTab,
        uiState,
        xpState,
        forgeState,
        isArabic
    ) {
        val watchCard = HomeTaskCardModel(
            id = "daily_watch",
            badgeText = if (isArabic) "هدف $watchTargetMin د" else "${watchTargetMin}m goal",
            title = if (isArabic) "هدف المشاهدة\nاليومي" else "Daily watch\ngoal",
            progress = uiState.watchProgress,
            gradientStart = Color(0xFF17A34A),
            gradientEnd = Color(0xFF10B981),
            testTag = "daily_watch_progress_card",
            onClick = { showDailyGoalSheet = true }
        )

        val listenCard = HomeTaskCardModel(
            id = "daily_listen",
            badgeText = if (isArabic) "هدف $listenTargetMin د" else "${listenTargetMin}m goal",
            title = if (isArabic) "نبض الاستماع\nوالموسيقى" else "Audio pulse\nsession",
            progress = uiState.listenProgress,
            gradientStart = Color(0xFF14532D),
            gradientEnd = Color(0xFF0A361C),
            onClick = { onNavigateToListen() }
        )

        val roadmapCard = HomeTaskCardModel(
            id = "xp_roadmap",
            badgeText = if (isArabic) "مستوى ${xpState.unlockedLevel}" else "Lv.${xpState.unlockedLevel}",
            title = if (isArabic) "خريطة النقاط\nوالمكافآت" else "XP Roadmap\nprogression",
            progress = xpState.levelProgressFraction,
            gradientStart = Color(0xFF0C1A13),
            gradientEnd = Color(0xFF050B08),
            testTag = "roadmap_shortcut",
            onClick = { onNavigateToRoadmap() }
        )

        val shieldRatio = (uiState.shieldsCount.toFloat() / uiState.maxShields.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val streakCard = HomeTaskCardModel(
            id = "streak_shields",
            badgeText = if (isArabic) "${uiState.streakDays} يوم" else "${uiState.streakDays}d streak",
            title = if (isArabic) "سلسلة الحماسة\nوالدروع" else "Streak flame\n& shields",
            progress = if (uiState.streakDays > 0) maxOf(shieldRatio, uiState.dailyProgress) else shieldRatio,
            gradientStart = Color(0xFF0D9488),
            gradientEnd = Color(0xFF115E59),
            testTag = "streak_status_card",
            onClick = { onOpenFlameShieldLabs() }
        )

        when (selectedTab) {
            HomeFilterTab.ALL -> listOf(watchCard, listenCard, streakCard, roadmapCard)
            HomeFilterTab.VIDEOS -> listOf(watchCard, streakCard)
            HomeFilterTab.AUDIO -> listOf(listenCard, roadmapCard)
        }
    }

    val activityRows = remember(
        selectedTab,
        watchHistory,
        audioPlaylist,
        currentAudioIndex,
        uiState,
        forgeState,
        xpState,
        totalPlaysCount,
        isArabic
    ) {
        val currentTrack = audioPlaylist.getOrNull(currentAudioIndex) ?: audioPlaylist.firstOrNull()
        val latestWatch = watchHistory.firstOrNull()
        val curXp = VaultProgressionRegistry.formatXpCompact(xpState.currentLevelXp)
        val reqXp = VaultProgressionRegistry.formatXpCompact(xpState.requiredLevelXp)

        val watchResumeRow = if (latestWatch != null) {
            HomeActivityRowModel(
                id = "recent_watch_${latestWatch.id}",
                icon = Icons.Rounded.PlayArrow,
                title = latestWatch.title,
                subtitle = "${formatHistoryTimestamp(latestWatch.timestamp, isArabic)} • ${latestWatch.progressPercent}%",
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
                title = if (isArabic) "استكشف فيديوهات الجهاز" else "Explore local videos",
                subtitle = if (isArabic) "شاهد $watchTargetMin دقائق لإشعال سلسلة اليوم" else "Watch ${watchTargetMin}m to ignite today's streak",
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
            HomeActivityRowModel(
                id = "recent_audio_${track.id}",
                icon = Icons.Rounded.MusicNote,
                title = track.title,
                subtitle = "${track.artist} • $totalPlaysCount ${if (isArabic) "تشغيل" else "plays"}",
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

        val dailyWatchConditionRow = HomeActivityRowModel(
            id = "today_watch_goal",
            icon = Icons.Rounded.PlayArrow,
            title = if (isArabic) "هدف المشاهدة اليومي" else "Daily Watch Condition",
            subtitle = String.format(Locale.US, "%02d:%02d / %02d:00", watchMin, watchSec, watchTargetMin),
            onClick = { showDailyGoalSheet = true },
            menuActions = listOf(
                HomeActivityMenuAction(
                    label = if (isArabic) "عرض التفصيل" else "View breakdown",
                    icon = Icons.Rounded.Tune,
                    onClick = { showDailyGoalSheet = true }
                ),
                HomeActivityMenuAction(
                    label = if (isArabic) "الذهاب للمشاهدة" else "Go to Watch",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = { onNavigateToWatch() }
                )
            )
        )

        val dailyListenConditionRow = HomeActivityRowModel(
            id = "today_listen_goal",
            icon = Icons.Rounded.Headphones,
            title = if (isArabic) "هدف الاستماع اليومي" else "Daily Listen Condition",
            subtitle = String.format(Locale.US, "%02d:%02d / %02d:00", listenMin, listenSec, listenTargetMin),
            onClick = { onNavigateToListen() },
            menuActions = listOf(
                HomeActivityMenuAction(
                    label = if (isArabic) "فتح مشغل الصوتيات" else "Open Listen tab",
                    icon = Icons.Rounded.Headphones,
                    onClick = { onNavigateToListen() }
                ),
                HomeActivityMenuAction(
                    label = if (isArabic) "عرض التفصيل" else "View breakdown",
                    icon = Icons.Rounded.Tune,
                    onClick = { showDailyGoalSheet = true }
                )
            )
        )

        when (selectedTab) {
            HomeFilterTab.ALL -> buildList {
                add(watchResumeRow)
                if (audioResumeRow != null) add(audioResumeRow)
                add(dailyWatchConditionRow)
                add(dailyListenConditionRow)
            }

            HomeFilterTab.VIDEOS -> listOf(
                watchResumeRow,
                dailyWatchConditionRow
            )

            HomeFilterTab.AUDIO -> buildList {
                if (audioResumeRow != null) add(audioResumeRow)
                add(dailyListenConditionRow)
                add(
                    HomeActivityRowModel(
                        id = "audio_xp_progress",
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = if (isArabic) "تقدم المستوى ${xpState.unlockedLevel}" else "Level ${xpState.unlockedLevel} Progress",
                        subtitle = "$curXp / $reqXp XP",
                        onClick = { onNavigateToRoadmap() },
                        menuActions = listOf(
                            HomeActivityMenuAction(
                                label = if (isArabic) "عرض خريطة المستويات" else "View XP Roadmap",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = { onNavigateToRoadmap() }
                            )
                        )
                    )
                )
            }
        }
    }

    val bottomBarPad = LocalFloatingBottomBarPadding.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground)
            .testTag("home_screen_minimal")
    ) {
        if (aura.isDark || glassConfig.enabled) {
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
                    onFlameShieldClick = onOpenFlameShieldLabs,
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isArabic) "نشاطي اليومي" else "Daily Pulse",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeFilterTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedTab = tab
                                    }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) tab.labelAr else tab.labelEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = bodyFont,
                                        color = if (isSelected) activeTabColor else aura.textTertiary.copy(alpha = 0.72f),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    maxLines = 1
                                )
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
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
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

            item(key = "list_spacer") {
                Spacer(modifier = Modifier.height(2.dp))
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

        HomeSnowfallLayer(
            isActive = uiState.streakDays == 0,
            isForegroundBokeh = true
        )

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
