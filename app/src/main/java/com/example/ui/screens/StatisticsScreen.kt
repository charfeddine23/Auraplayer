package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.example.ui.theme.stableStatusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.StreakViewModel

@Composable
fun StatisticsScreen(
    streakViewModel: StreakViewModel,
    onBack: () -> Unit,
    isArabic: Boolean = true,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val uiState by streakViewModel.uiState.collectAsState()

    BackHandler {
        onBack()
    }

    val totalWatchHours = streakViewModel.getTotalWatchHours()
    val totalTracks = streakViewModel.getTotalTracksListened()
    val dailyWatchMins = uiState.dailyWatchSeconds / 60
    val dailyGoalMins = uiState.dailyGoalSeconds / 60

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("statistics_screen")
    ) {
        if (glassConfig.enabled) {
            AuraAtmosphericLayer()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(aura.accentCyan.copy(alpha = 0.12f), aura.accentViolet.copy(alpha = 0.08f), Color.Transparent),
                            radius = size.width * 0.95f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.16f)
                    )
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .glassContainer(
                                isCircle = true,
                                fallbackBg = aura.iconButtonBg,
                                useBackdropCapture = true
                            )
                            .testTag("statistics_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = aura.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (isArabic) "الإحصائيات" else "Statistics",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = aura.textPrimary
                            )
                        )
                        Text(
                            text = if (isArabic) "تحليل نشاط المشاهدة والاستماع المحلي" else "Offline watch & audio activity insights",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.textSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier.glassContainer(
                        defaultRadiusDp = 14f,
                        fallbackBg = aura.accentCyanSoft,
                        fallbackBorder = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.5f)),
                        accentColor = aura.accentCyan,
                        useBackdropCapture = true
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.BarChart, null, tint = aura.accentCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "OFFLINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.accentCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // 2x2 Hero Metrics Grid
                item(key = "stats_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatMetricCard(
                                title = if (isArabic) "ساعات المشاهدة" else "Total Watch Time",
                                value = "${String.format("%.1f", totalWatchHours)} " + (if (isArabic) "س" else "hrs"),
                                icon = Icons.Default.PlayCircle,
                                accentColor = aura.accentCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                title = if (isArabic) "مقاطع صوتية" else "Tracks Listened",
                                value = "$totalTracks",
                                icon = Icons.Default.Headset,
                                accentColor = aura.accentViolet,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatMetricCard(
                                title = if (isArabic) "أيام السلسلة" else "Active Streak",
                                value = "${uiState.streakDays} " + (if (isArabic) "يوم" else "days"),
                                icon = Icons.Default.LocalFireDepartment,
                                accentColor = aura.accentFlame,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                title = if (isArabic) "دروع الحماية" else "Shields Owned",
                                value = "${uiState.shieldsCount}/${uiState.maxShields}",
                                icon = Icons.Default.Shield,
                                accentColor = aura.accentEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Today's Flame Goal Progress Card
                item(key = "stats_daily_goal") {
                    GlassSurface(
                        defaultRadiusDp = 20f,
                        fallbackColor = aura.surfaceCard,
                        fallbackBorder = BorderStroke(1.dp, aura.accentFlame.copy(alpha = 0.35f)),
                        useAgslBackdrop = true,
                        accentColor = aura.accentFlame,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "تقدم هدف الشعلة اليومي" else "Daily Watch Flame Progress",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (uiState.isGoalCompletedToday) {
                                        if (isArabic) "مكتمل 🔥" else "Completed 🔥"
                                    } else {
                                        "$dailyWatchMins / $dailyGoalMins " + (if (isArabic) "د" else "min")
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (uiState.isGoalCompletedToday) aura.accentEmerald else aura.accentFlame,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { uiState.dailyProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (uiState.isGoalCompletedToday) aura.accentEmerald else aura.accentFlame,
                                trackColor = aura.progressTrack
                            )
                        }
                    }
                }

                // Top Media Folders Breakdown Card
                item(key = "stats_top_folders") {
                    GlassSurface(
                        defaultRadiusDp = 22f,
                        fallbackColor = aura.surfaceElevated,
                        fallbackBorder = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(listOf(aura.accentCyan.copy(alpha = 0.35f), aura.accentViolet.copy(alpha = 0.35f)))
                        ),
                        accentColor = aura.accentViolet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, null, tint = aura.accentCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "أكثر المجلدات نشاطاً" else "Top Media Folders",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }

                            FolderStatBar("Movies", 0.62f, "62%", aura.accentCyan)
                            FolderStatBar("Downloads", 0.24f, "24%", aura.accentViolet)
                            FolderStatBar("Series", 0.14f, "14%", aura.accentFlame)
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val cornerDp = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(12f, 30f) else 20f
    val minOpacity = LocalMinGlassOpacity.current
    val nonGlassCardColor = if (minOpacity > 0f && aura.surfaceCard != Color.Transparent) {
        aura.surfaceCard.copy(alpha = maxOf(aura.surfaceCard.alpha, minOpacity))
    } else {
        aura.surfaceCard
    }
    Card(
        modifier = modifier.then(
            if (glassConfig.enabled) {
                Modifier.liquidGlassSurface(
                    config = glassConfig,
                    cornerRadiusDp = cornerDp,
                    accentColor = accentColor,
                    useBackdropCapture = false
                )
            } else {
                Modifier.border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            }
        ),
        shape = RoundedCornerShape(cornerDp.dp),
        colors = CardDefaults.cardColors(containerColor = if (glassConfig.enabled) Color.Transparent else nonGlassCardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textSecondary,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
private fun FolderStatBar(
    folderName: String,
    ratio: Float,
    percentText: String,
    barColor: Color
) {
    val aura = MaterialTheme.aura
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = folderName,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            )
            Text(
                text = percentText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = barColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = aura.progressTrack
        )
    }
}
