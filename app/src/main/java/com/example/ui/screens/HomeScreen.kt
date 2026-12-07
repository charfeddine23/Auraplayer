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
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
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
    onNavigateToVault: () -> Unit = {},
    onPlayMedia: (MediaItem) -> Unit = {},
    onNavigateToWatch: () -> Unit = {},
    onNavigateToListen: () -> Unit = {},
    onOpenFlameShieldLabs: () -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    onOpenSystemSettings: () -> Unit = {},
    onOpenShieldFarming: () -> Unit = {},
    onOpenStatistics: () -> Unit = {},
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
    val savedMediaIds by streakViewModel.savedMediaIds.collectAsState()

    val listenManager = remember(context) { ListenPlaybackManager.getInstance(context) }
    val audioPlaylist by listenManager.playlist.collectAsState()
    val currentAudioIndex by listenManager.currentTrackIndex.collectAsState()
    val totalPlaysCount by listenManager.totalPlaysCount.collectAsState()

    var selectedTab by remember { mutableStateOf(HomeFilterTab.RECENTLY) }
    var showDailyGoalSheet by remember { mutableStateOf(false) }
    var showQuickMenuSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }

    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val displayName = userName.ifBlank { if (isArabic) "المستكشف" else "Explorer" }
    val activeTabColor = if (aura.isDark) Color(0xFF9D8BFF) else Color(0xFF6B53E6)
    val canvasBackground = if (!aura.isDark && !glassConfig.enabled) Color(0xFFF9FAFD) else aura.background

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
            gradientStart = Color(0xFF7B61FF),
            gradientEnd = Color(0xFF957DFF),
            testTag = "daily_watch_progress_card",
            onClick = { showDailyGoalSheet = true }
        )

        val listenCard = HomeTaskCardModel(
            id = "daily_listen",
            badgeText = if (isArabic) "هدف $listenTargetMin د" else "${listenTargetMin}m goal",
            title = if (isArabic) "نبض الاستماع\nوالموسيقى" else "Audio pulse\nsession",
            progress = uiState.listenProgress,
            gradientStart = Color(0xFF352995),
            gradientEnd = Color(0xFF23196D),
            onClick = { onNavigateToListen() }
        )

        val roadmapCard = HomeTaskCardModel(
            id = "xp_roadmap",
            badgeText = if (isArabic) "مستوى ${xpState.unlockedLevel}" else "Lv.${xpState.unlockedLevel}",
            title = if (isArabic) "خريطة النقاط\nوالمكافآت" else "XP Roadmap\nprogression",
            progress = xpState.levelProgressFraction,
            gradientStart = Color(0xFF0F1324),
            gradientEnd = Color(0xFF070912),
            testTag = "roadmap_shortcut",
            onClick = { onNavigateToRoadmap() }
        )

        val shieldRatio = (uiState.shieldsCount.toFloat() / uiState.maxShields.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val streakCard = HomeTaskCardModel(
            id = "streak_shields",
            badgeText = if (isArabic) "${uiState.streakDays} يوم" else "${uiState.streakDays}d streak",
            title = if (isArabic) "سلسلة الحماسة\nوالدروع" else "Streak flame\n& shields",
            progress = if (uiState.streakDays > 0) maxOf(shieldRatio, uiState.dailyProgress) else shieldRatio,
            gradientStart = Color(0xFF155263),
            gradientEnd = Color(0xFF0A2E3B),
            testTag = "streak_status_card",
            onClick = { onOpenFlameShieldLabs() }
        )

        when (selectedTab) {
            HomeFilterTab.RECENTLY -> listOf(watchCard, listenCard, roadmapCard, streakCard)
            HomeFilterTab.TODAY -> listOf(watchCard, streakCard, listenCard, roadmapCard)
            HomeFilterTab.UPCOMING -> listOf(roadmapCard, streakCard, watchCard, listenCard)
            HomeFilterTab.LATER -> listOf(listenCard, roadmapCard, streakCard, watchCard)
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
        savedMediaIds,
        totalPlaysCount,
        isArabic
    ) {
        val currentTrack = audioPlaylist.getOrNull(currentAudioIndex) ?: audioPlaylist.firstOrNull()
        val latestWatch = watchHistory.firstOrNull()
        val curXp = VaultProgressionRegistry.formatXpCompact(xpState.currentLevelXp)
        val reqXp = VaultProgressionRegistry.formatXpCompact(xpState.requiredLevelXp)

        when (selectedTab) {
            HomeFilterTab.RECENTLY -> buildList {
                if (latestWatch != null) {
                    add(
                        HomeActivityRowModel(
                            id = "recent_watch_${latestWatch.id}",
                            icon = Icons.Rounded.PlayArrow,
                            title = latestWatch.title,
                            subtitle = if (isArabic) {
                                "${formatHistoryTimestamp(latestWatch.timestamp, true)} • ${latestWatch.progressPercent}%"
                            } else {
                                "${formatHistoryTimestamp(latestWatch.timestamp, false)} • ${latestWatch.progressPercent}%"
                            },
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
                    )
                } else {
                    add(
                        HomeActivityRowModel(
                            id = "watch_hub_shortcut",
                            icon = Icons.Rounded.PlayArrow,
                            title = if (isArabic) "استكشف فيديوهات الجهاز" else "Explore local videos",
                            subtitle = if (isArabic) "ابدأ المشاهدة لإتمام هدف 5 دقائق" else "Watch 5 min to ignite daily streak",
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
                    )
                }

                if (currentTrack != null) {
                    add(
                        HomeActivityRowModel(
                            id = "recent_audio_${currentTrack.id}",
                            icon = Icons.Rounded.MusicNote,
                            title = currentTrack.title,
                            subtitle = "${currentTrack.artist} • $totalPlaysCount ${if (isArabic) "تشغيل" else "plays"}",
                            onClick = {
                                listenManager.playTrackObject(currentTrack, isArabic = isArabic)
                                onNavigateToListen()
                            },
                            menuActions = listOf(
                                HomeActivityMenuAction(
                                    label = if (isArabic) "تشغيل المقطع" else "Play track",
                                    icon = Icons.Rounded.Headphones,
                                    onClick = {
                                        listenManager.playTrackObject(currentTrack, isArabic = isArabic)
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
                    )
                }

                add(
                    HomeActivityRowModel(
                        id = "flame_shields_row",
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = if (isArabic) "السلسلة: ${uiState.streakDays} يوم • درع اللهب" else "Streak: ${uiState.streakDays}d • Flame Shields",
                        subtitle = if (isArabic) {
                            "${forgeState.flameShieldsCount} درع لهب • ${uiState.shieldsCount}/${uiState.maxShields} درع حماية"
                        } else {
                            "${forgeState.flameShieldsCount} Flame • ${uiState.shieldsCount}/${uiState.maxShields} Shields"
                        },
                        testTag = "home_flame_shield_pill",
                        onClick = { onOpenFlameShieldLabs() },
                        menuActions = listOf(
                            HomeActivityMenuAction(
                                label = if (isArabic) "فتح مختبر درع اللهب" else "Open Flame Shield Labs",
                                icon = Icons.Rounded.LocalFireDepartment,
                                onClick = { onOpenFlameShieldLabs() }
                            ),
                            HomeActivityMenuAction(
                                label = if (isArabic) "مزرعة الدروع الذكية" else "Open Shield Farming",
                                icon = Icons.Rounded.Shield,
                                onClick = { onOpenShieldFarming() }
                            )
                        )
                    )
                )
            }

            HomeFilterTab.TODAY -> listOf(
                HomeActivityRowModel(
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
                ),
                HomeActivityRowModel(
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
                ),
                HomeActivityRowModel(
                    id = "today_stats",
                    icon = Icons.Rounded.BarChart,
                    title = if (isArabic) "إحصائيات اليوم والنشاط" else "Activity & Statistics",
                    subtitle = if (isArabic) "تتبع تقدمك اليومي والشارات" else "Track daily focus & completion",
                    onClick = { onOpenStatistics() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "فتح الإحصائيات" else "Open Statistics",
                            icon = Icons.Rounded.BarChart,
                            onClick = { onOpenStatistics() }
                        )
                    )
                )
            )

            HomeFilterTab.UPCOMING -> listOf(
                HomeActivityRowModel(
                    id = "upcoming_xp",
                    icon = Icons.Rounded.Security,
                    title = if (isArabic) "المستوى التالي: ${xpState.targetLevel}" else "Next Target: Level ${xpState.targetLevel}",
                    subtitle = "$curXp / $reqXp XP",
                    onClick = { onNavigateToRoadmap() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "فتح خريطة المستويات" else "Open XP Roadmap",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { onNavigateToRoadmap() }
                        )
                    )
                ),
                HomeActivityRowModel(
                    id = "upcoming_shield_farm",
                    icon = Icons.Rounded.Shield,
                    title = if (isArabic) "توليد الدروع الذكي" else "Smart Shield Farming",
                    subtitle = if (isArabic) "لديك ${uiState.shieldsCount} من ${uiState.maxShields} دروع" else "${uiState.shieldsCount}/${uiState.maxShields} Shields stocked",
                    onClick = { onOpenShieldFarming() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "بدء شحن الدروع" else "Open Shield Farming",
                            icon = Icons.Rounded.Shield,
                            onClick = { onOpenShieldFarming() }
                        )
                    )
                )
            )

            HomeFilterTab.LATER -> listOf(
                HomeActivityRowModel(
                    id = "later_vault",
                    icon = Icons.Rounded.Lock,
                    title = if (isArabic) "الخزنة السرية والمتجر" else "Secret Vault & Store",
                    subtitle = if (isArabic) "تخصيص الثيمات والإطارات وشريط التشغيل" else "Themes, Cyber Avatars & Seekbars",
                    onClick = { onNavigateToVault() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "فتح الخزنة" else "Open Vault",
                            icon = Icons.Rounded.Lock,
                            onClick = { onNavigateToVault() }
                        )
                    )
                ),
                HomeActivityRowModel(
                    id = "later_saved",
                    icon = Icons.Rounded.Bookmark,
                    title = if (isArabic) "العناصر المحفوظة" else "Saved Bookmarks",
                    subtitle = if (isArabic) "${savedMediaIds.size} عنصر في مكتبتك" else "${savedMediaIds.size} items saved in library",
                    onClick = { onNavigateToWatch() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "استعراض في المشاهدة" else "Browse in Watch",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onNavigateToWatch() }
                        )
                    )
                ),
                HomeActivityRowModel(
                    id = "later_profile",
                    icon = Icons.Rounded.Person,
                    title = if (isArabic) "الحساب والهوية" else "Profile & Identity",
                    subtitle = displayName,
                    onClick = { onOpenEditProfile() },
                    menuActions = listOf(
                        HomeActivityMenuAction(
                            label = if (isArabic) "تعديل الحساب" else "Edit Profile",
                            icon = Icons.Rounded.Person,
                            onClick = { onOpenEditProfile() }
                        )
                    )
                )
            )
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
                    isArabic = isArabic,
                    onMenuClick = { showQuickMenuSheet = true },
                    onSearchClick = { showSearchSheet = true },
                    onTuneClick = { onOpenSystemSettings() }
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
                        modifier = Modifier.padding(horizontal = 24.dp),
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
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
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
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.CenterStart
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
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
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
                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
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

        if (showQuickMenuSheet) {
            HomeQuickMenuSheet(
                isArabic = isArabic,
                bodyFont = bodyFont,
                onDismiss = { showQuickMenuSheet = false },
                onOpenVault = onNavigateToVault,
                onOpenFlameShieldLabs = onOpenFlameShieldLabs,
                onOpenShieldFarming = onOpenShieldFarming,
                onOpenStatistics = onOpenStatistics,
                onOpenRoadmap = onNavigateToRoadmap,
                onOpenSystemSettings = onOpenSystemSettings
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
