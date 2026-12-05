package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.VaultProgressionRegistry
import com.example.ui.components.AuraPulseBrandHeader
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.HomeMimicCenterpieceEngine
import com.example.ui.components.HomeSnowfallLayer
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.auraCardBorderBrush
import com.example.ui.theme.glassContainer
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.resolvedCornerDp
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
    onOpenFlameShieldLabs: () -> Unit = {},
    isArabic: Boolean = false,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val uiState by streakViewModel.uiState.collectAsState()
    val xpState by streakViewModel.xpState.collectAsState()
    val forgeState by streakViewModel.forgeState.collectAsState()
    val homeMimicConfig by streakViewModel.homeMimicConfig.collectAsState()
    val isAnyMediaPlaying by streakViewModel.isAnyMediaPlaying.collectAsState()
    var showDailyGoalSheet by remember { mutableStateOf(false) }

    val heroSpotlightTint = if (uiState.streakDays > 0) aura.accentFlame else aura.accentCyan
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("home_screen_minimal")
    ) {
        // Active Store Theme Atmospheric Backdrop
        AuraAtmosphericLayer()

        // Cinema-grade vertical spotlight vignette behind the upper Hero stage
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                heroSpotlightTint.copy(alpha = if (aura.isDark) 0.14f else 0.08f),
                                aura.accentViolet.copy(alpha = if (aura.isDark) 0.06f else 0.03f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.32f),
                            radius = size.width * 0.85f
                        )
                    )
                    if (!glassConfig.enabled) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    aura.background.copy(alpha = 0.35f),
                                    aura.background
                                ),
                                startY = size.height * 0.35f,
                                endY = size.height * 0.72f
                            )
                        )
                    }
                }
        )

        // Realistic VSync-locked multi-depth snowfall across the Home screen when frozen (streak == 0)
        HomeSnowfallLayer(
            isActive = uiState.streakDays == 0,
            isForegroundBokeh = false
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
        ) {
            val bottomBarPad = LocalFloatingBottomBarPadding.current
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 28.dp + bottomBarPad),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Minimal Editorial Header + Immersive Hero Centerpiece Stage
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuraPulseBrandHeader(
                        streakDays = uiState.streakDays,
                        isArabic = isArabic
                    )

                    if (homeMimicConfig.isMimicEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HomeMimicCenterpieceEngine(
                                equippedMimic = homeMimicConfig.equippedMimic,
                                isMimicEnabled = homeMimicConfig.isMimicEnabled,
                                streakDays = uiState.streakDays,
                                dailyProgress = uiState.dailyProgress,
                                isPlayerActive = isAnyMediaPlaying || uiState.isGenuinePlaybackActive,
                                onLongPressToVault = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onNavigateToVault()
                                },
                                isArabic = isArabic,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Clean 2-Tier Cinema Bento Deck (Zero clutter, instant scannability)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Tier 1: Balanced 2-Column Metric Bento (Streak & Shields | Daily 5-Min Goal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tile A: Active Streak & Shield Inventory
                        CinemaBentoCard(
                            accentColor = aura.accentFlame,
                            fillContentHeight = true,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("streak_status_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top Label Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(aura.accentFlameSoft)
                                            .border(
                                                1.dp,
                                                aura.accentFlame.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = aura.accentFlame,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Text(
                                        text = if (isArabic) "سلسلة الحماسة" else "Active Streak",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Hero Metric Value
                                val streakDaysCount = uiState.streakDays
                                val streakUnit = if (isArabic) {
                                    when {
                                        streakDaysCount == 0 -> "يوم"
                                        streakDaysCount == 1 -> "يوم واحد"
                                        streakDaysCount == 2 -> "يومان"
                                        streakDaysCount in 3..10 -> "أيام"
                                        else -> "يوماً"
                                    }
                                } else {
                                    if (streakDaysCount == 1) "Day" else "Days"
                                }

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$streakDaysCount",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Black,
                                            color = aura.textPrimary,
                                            fontSize = 30.sp,
                                            lineHeight = 32.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = streakUnit,
                                        modifier = Modifier.padding(bottom = 3.dp),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Compact Shield Inventory Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val hasFlameShield = forgeState.flameShieldsCount > 0
                                    val flamePillCorner = glassConfig.resolvedCornerDp(10f, minDp = 8f, maxDp = 16f)
                                    Box(
                                        modifier = Modifier
                                            .glassContainer(
                                                defaultRadiusDp = flamePillCorner,
                                                fallbackBg = if (hasFlameShield) aura.accentFlameSoft else aura.surfaceSubtle,
                                                fallbackBorder = BorderStroke(
                                                    1.dp,
                                                    if (hasFlameShield) aura.accentFlame.copy(alpha = 0.55f) else aura.borderMuted
                                                ),
                                                tintColor = if (hasFlameShield) aura.accentFlame.copy(alpha = 0.14f) else null,
                                                accentColor = if (hasFlameShield) aura.accentFlame else aura.accentCyan
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onOpenFlameShieldLabs()
                                            }
                                            .testTag("home_flame_shield_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalFireDepartment,
                                                contentDescription = "The Flame Shield",
                                                tint = if (hasFlameShield) aura.accentFlame else aura.textTertiary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${forgeState.flameShieldsCount}",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    color = if (hasFlameShield) aura.accentFlame else aura.textSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    fontFeatureSettings = "tnum"
                                                )
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier.glassContainer(
                                            defaultRadiusDp = flamePillCorner,
                                            fallbackBg = aura.accentCyanSoft,
                                            fallbackBorder = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.35f)),
                                            tintColor = aura.accentCyan.copy(alpha = 0.14f),
                                            accentColor = aura.accentCyan
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Security,
                                                contentDescription = if (isArabic) "الدروع" else "Shields",
                                                tint = aura.accentCyan,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${uiState.shieldsCount}/${uiState.maxShields}",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    color = aura.accentCyan,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Tile B: Daily Goal (Watch 5 mins OR Listen to songs 60 mins)
                        val dailyAccent = if (uiState.isGoalCompletedToday) aura.accentEmerald else aura.accentCyan
                        val dailySoftBg = if (uiState.isGoalCompletedToday) aura.accentEmeraldSoft else aura.accentCyanSoft
                        val watchMin = uiState.dailyWatchSeconds / 60
                        val watchSec = uiState.dailyWatchSeconds % 60
                        val listenMin = uiState.dailyListenSeconds / 60
                        val listenSec = uiState.dailyListenSeconds % 60
                        val listenTargetMin = uiState.dailyListenGoalSeconds / 60
                        val watchTargetMin = uiState.dailyGoalSeconds / 60
                        val showListenAsHero = uiState.listenProgress > uiState.watchProgress
                        val heroCurMin = if (showListenAsHero) listenMin else watchMin
                        val heroCurSec = if (showListenAsHero) listenSec else watchSec
                        val heroTargetLabel = if (showListenAsHero) {
                            String.format(Locale.US, "/ %02d:00", listenTargetMin)
                        } else {
                            String.format(Locale.US, "/ %02d:00", watchTargetMin)
                        }
                        val progressPct = (uiState.dailyProgress * 100).toInt()

                        CinemaBentoCard(
                            accentColor = dailyAccent,
                            fillContentHeight = true,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showDailyGoalSheet = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("daily_watch_progress_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top Label + Status Pill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isArabic) "الهدف اليومي" else "Daily Goal",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Box(
                                        modifier = Modifier.glassContainer(
                                            defaultRadiusDp = 8f,
                                            fallbackBg = dailySoftBg,
                                            fallbackBorder = BorderStroke(1.dp, dailyAccent.copy(alpha = 0.4f)),
                                            tintColor = dailyAccent.copy(alpha = 0.14f),
                                            accentColor = dailyAccent
                                        )
                                    ) {
                                        Text(
                                            text = if (uiState.isGoalCompletedToday) {
                                                if (isArabic) "مكتمل ✓" else "DONE ✓"
                                            } else {
                                                "$progressPct%"
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                color = dailyAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Hero Leading Goal Timer + Compact Progress Ring
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = String.format(Locale.US, "%02d:%02d", heroCurMin, heroCurSec),
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Black,
                                                color = aura.textPrimary,
                                                fontSize = 23.sp,
                                                lineHeight = 25.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "$heroTargetLabel • ${
                                                if (showListenAsHero) {
                                                    if (isArabic) "استماع" else "Listen"
                                                } else {
                                                    if (isArabic) "مشاهدة" else "Watch"
                                                }
                                            }",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                color = aura.textTertiary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            progress = { 1f },
                                            modifier = Modifier.fillMaxSize(),
                                            color = aura.progressTrack,
                                            strokeWidth = 3.5.dp,
                                            strokeCap = StrokeCap.Round
                                        )
                                        CircularProgressIndicator(
                                            progress = { uiState.dailyProgress },
                                            modifier = Modifier.fillMaxSize(),
                                            color = dailyAccent,
                                            strokeWidth = 3.5.dp,
                                            strokeCap = StrokeCap.Round
                                        )
                                        Icon(
                                            imageVector = if (uiState.isGoalCompletedToday) {
                                                Icons.Default.CheckCircle
                                            } else if (showListenAsHero) {
                                                Icons.Default.Headphones
                                            } else {
                                                Icons.Default.LocalFireDepartment
                                            },
                                            contentDescription = null,
                                            tint = dailyAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Dual OR Condition Summary + Linear Bar
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LinearProgressIndicator(
                                        progress = { uiState.dailyProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = dailyAccent,
                                        trackColor = aura.progressTrack
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "مشاهدة ${watchMin}/${watchTargetMin}د أو استماع ${listenMin}/${listenTargetMin}د"
                                        } else {
                                            "Watch ${watchMin}/${watchTargetMin}m or Listen ${listenMin}/${listenTargetMin}m"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Tier 2: Standout Full-Width Roadmap & Rewards Action Banner
                    CinemaBentoCard(
                        accentColor = aura.accentViolet,
                        secondaryAccent = aura.accentCyan,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNavigateToRoadmap()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("roadmap_shortcut")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(aura.accentCyanSoft)
                                            .border(
                                                1.dp,
                                                aura.accentCyan.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = null,
                                            tint = aura.accentCyan,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = if (isArabic) {
                                                "الإنجازات، الدروع والمكافآت"
                                            } else {
                                                "Achievements, Shields & Rewards"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = bodyFont,
                                                color = aura.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        val subtitleText = if (xpState.isMaxLevelReached) {
                                            if (isArabic) {
                                                "👑 وصلت للمستوى الأسطوري 365 (50M XP)!"
                                            } else {
                                                "👑 Conquered Level 365 (50M XP)!"
                                            }
                                        } else {
                                            val curXp = VaultProgressionRegistry.formatXpCompact(xpState.currentLevelXp)
                                            val reqXp = VaultProgressionRegistry.formatXpCompact(xpState.requiredLevelXp)
                                            if (isArabic) {
                                                "المستوى ${xpState.targetLevel}: $curXp / $reqXp XP"
                                            } else {
                                                "Level ${xpState.targetLevel}: $curXp / $reqXp XP"
                                            }
                                        }

                                        Text(
                                            text = subtitleText,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = bodyFont,
                                                color = aura.textSecondary,
                                                fontSize = 11.5.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.glassContainer(
                                            defaultRadiusDp = 10f,
                                            fallbackBg = aura.surfaceSubtle,
                                            fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
                                            accentColor = aura.accentCyan
                                        )
                                    ) {
                                        Text(
                                            text = "LVL ${xpState.unlockedLevel}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                color = aura.textPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.5.sp,
                                                letterSpacing = 0.5.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = aura.primaryCtaBg,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = if (isArabic) "عرض المسار" else "Open Roadmap",
                                                tint = aura.primaryCtaContent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { xpState.levelProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = aura.accentCyan,
                                trackColor = aura.progressTrack
                            )
                        }
                    }
                }
            }
        }

        // Subtle out-of-focus foreground bokeh snowflakes drifting softly in the camera plane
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyGoalBreakdownSheet(
    uiState: com.example.ui.viewmodel.StreakUiState,
    isArabic: Boolean,
    bodyFont: androidx.compose.ui.text.font.FontFamily,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val watchMin = uiState.dailyWatchSeconds / 60
    val watchSec = uiState.dailyWatchSeconds % 60
    val listenMin = uiState.dailyListenSeconds / 60
    val listenSec = uiState.dailyListenSeconds % 60
    val statusAccent = if (uiState.isGoalCompletedToday) aura.accentEmerald else aura.accentFlame

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        accentColor = statusAccent,
        modifier = Modifier.testTag("daily_goal_breakdown_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(statusAccent.copy(alpha = 0.16f))
                            .border(1.dp, statusAccent.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (uiState.isGoalCompletedToday) Icons.Default.CheckCircle else Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isArabic) "الهدف اليومي (Daily Goal)" else "Daily Goal",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = bodyFont,
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = if (uiState.isGoalCompletedToday) {
                                if (isArabic) "تم تحقيق هدف اليوم وإضافة يوم للسلسلة ✓" else "Today's goal completed • Streak day added ✓"
                            } else {
                                if (isArabic) "حافظ على سلسلتك اليومية (Streak) بتحقيق أحد الشرطين يوميًا:" else "Keep your daily Streak by achieving either condition daily:"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = bodyFont,
                                color = if (uiState.isGoalCompletedToday) aura.accentEmerald else aura.textSecondary,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            // Condition 1: Watch for 5 minutes
            DailyGoalConditionCard(
                icon = Icons.Default.PlayArrow,
                title = if (isArabic) "مشاهدة لمدة 5 دقائق" else "Watch for 5 minutes",
                progressText = String.format(Locale.US, "%02d:%02d / 05:00", watchMin, watchSec),
                progress = uiState.watchProgress,
                isCompleted = uiState.isWatchGoalCompleted,
                accentColor = if (uiState.isWatchGoalCompleted) aura.accentEmerald else aura.accentCyan,
                isArabic = isArabic,
                bodyFont = bodyFont
            )

            // Condition 2: Listen to songs for 60 minutes
            DailyGoalConditionCard(
                icon = Icons.Default.Headphones,
                title = if (isArabic) "أو الاستماع إلى الأغاني لمدة 60 دقيقة" else "Or listen to songs for 60 minutes",
                progressText = String.format(Locale.US, "%02d:%02d / 60:00", listenMin, listenSec),
                progress = uiState.listenProgress,
                isCompleted = uiState.isListenGoalCompleted,
                accentColor = if (uiState.isListenGoalCompleted) aura.accentEmerald else aura.accentViolet,
                isArabic = isArabic,
                bodyFont = bodyFont
            )

            // Note banner
            GlassSurface(
                defaultRadiusDp = 14f,
                minGlassRadiusDp = 10f,
                maxGlassRadiusDp = 22f,
                fallbackColor = aura.surfaceSubtle,
                fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
                accentColor = statusAccent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isArabic) {
                        "ملاحظة: يكفي إتمام شرط واحد فقط منهما لإضافة يوم جديد إلى عداد السلسلة (Streak)."
                    } else {
                        "Note: Completing just one of these two conditions is enough to add a new day to your Streak counter."
                    },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun DailyGoalConditionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    progressText: String,
    progress: Float,
    isCompleted: Boolean,
    accentColor: Color,
    isArabic: Boolean,
    bodyFont: androidx.compose.ui.text.font.FontFamily
) {
    val aura = MaterialTheme.aura
    GlassSurface(
        defaultRadiusDp = 16f,
        minGlassRadiusDp = 12f,
        maxGlassRadiusDp = 24f,
        fallbackColor = aura.surfaceCard,
        fallbackBorder = BorderStroke(1.dp, if (isCompleted) aura.accentEmerald.copy(alpha = 0.55f) else aura.borderSubtle),
        tintColor = if (isCompleted) aura.accentEmerald.copy(alpha = 0.12f) else accentColor.copy(alpha = 0.08f),
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.Check else icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = bodyFont,
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isCompleted) {
                        if (isArabic) "مكتمل ✓" else "Done ✓"
                    } else {
                        progressText
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = aura.progressTrack
            )
        }
    }
}

@Composable
private fun CinemaBentoCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    secondaryAccent: Color = accentColor,
    fillContentHeight: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val cornerDp = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(12f, 34f) else 20f
    val shape = RoundedCornerShape(cornerDp.dp)
    val borderBrush = if (aura.isGlassStyle || aura.isNeumorphic) {
        auraCardBorderBrush(aura)
    } else {
        Brush.linearGradient(
            listOf(
                accentColor.copy(alpha = if (aura.isDark) 0.36f else 0.28f),
                aura.borderSubtle,
                secondaryAccent.copy(alpha = if (aura.isDark) 0.22f else 0.18f)
            )
        )
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    if (glassConfig.enabled) {
        LiquidGlassBackdropSurface(
            config = glassConfig,
            cornerRadiusDp = cornerDp,
            accentColor = accentColor,
            modifier = modifier.then(clickModifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillContentHeight) Modifier.fillMaxHeight() else Modifier),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier
                .clip(shape)
                .then(clickModifier),
            shape = shape,
            color = aura.surfaceCard.copy(alpha = if (aura.isDark) 0.88f else 0.96f),
            border = BorderStroke(1.dp, borderBrush),
            tonalElevation = 2.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillContentHeight) Modifier.fillMaxHeight() else Modifier)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (aura.isDark) 0.09f else 0.05f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.15f, size.height * 0.15f),
                                radius = size.maxDimension * 0.85f
                            )
                        )
                    },
                content = content
            )
        }
    }
}
