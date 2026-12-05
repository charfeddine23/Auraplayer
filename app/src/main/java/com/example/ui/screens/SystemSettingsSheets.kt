package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.media.ListenPlaybackManager
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseViolet
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.aura
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import java.util.Locale
import kotlin.math.roundToInt

internal enum class ActiveSettingsSheet {
    EQUALIZER,
    SPEED,
    DOWNLOADS,
    PLAYBACK,
    VAULT,
    APPEARANCE,
    PERFORMANCE,
    LOCAL_MUSIC,
    STORAGE,
    BACKUP,
    MISCELLANEOUS,
    LANGUAGE
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsDetailPageScreen(
    activeSheet: ActiveSettingsSheet,
    onBack: () -> Unit,
    isArabic: Boolean,
    haptic: HapticFeedback,
    streakViewModel: StreakViewModel,
    listenManager: ListenPlaybackManager,
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isPremiumActivated: Boolean,
    currentRgbAccent: Long,
    onRgbAccentChange: (Long) -> Unit,
    isOledBlackMode: Boolean,
    onOledBlackChange: (Boolean) -> Unit,
    isFullScreenMode: Boolean,
    isAutoResumeEnabled: Boolean,
    onAutoResumeChange: (Boolean) -> Unit,
    defaultPlaybackSpeed: Float,
    onDefaultSpeedChange: (Float) -> Unit,
    selectedCustomThemeIndex: Int,
    onSelectedCustomThemeIndexChange: (Int) -> Unit,
    eyeProtectionEnabled: Boolean,
    onEyeProtectionChange: (Boolean) -> Unit,
    backgroundPlayEnabled: Boolean,
    onBackgroundPlayChange: (Boolean) -> Unit,
    pipModeEnabled: Boolean,
    onPipModeChange: (Boolean) -> Unit,
    isVaultUnlocked: Boolean,
    hasCustomVaultPin: Boolean,
    onOpenVaultAuth: () -> Unit,
    onLockVault: () -> Unit,
    onOpenChangeVaultPin: () -> Unit,
    onOpenPremiumDialog: () -> Unit,
    onOpenMultiThemeEngine: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onCheckForUpdates: () -> Unit,
    isCheckingForUpdates: Boolean,
    onOpenStatistics: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onNavigateToListen: () -> Unit,
    onOpenLiquidGlassLab: () -> Unit = {},
    onFeedback: (String) -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val context = LocalContext.current

    BackHandler {
        onBack()
    }

    val screenBg = if (glassConfig.enabled) aura.background else if (aura.isDark) Color(0xFF000000) else aura.background
    val cardBg = if (glassConfig.enabled) aura.surfaceCard else if (aura.isDark) Color(0xFF151517) else aura.surfaceCard
    val dividerColor = if (glassConfig.enabled) aura.borderMuted else if (aura.isDark) Color(0x1CFFFFFF) else aura.borderMuted
    val chipBg = if (glassConfig.enabled) aura.surfaceSubtle else if (aura.isDark) Color(0xFF28282D) else aura.surfaceSubtle

    val pageTitle = when (activeSheet) {
        ActiveSettingsSheet.EQUALIZER -> if (isArabic) "المعادل والمؤثرات" else "Equalizer & Effects"
        ActiveSettingsSheet.SPEED -> if (isArabic) "سرعة التشغيل الافتراضية" else "Default Speed"
        ActiveSettingsSheet.DOWNLOADS -> if (isArabic) "التنزيلات والملفات" else "Downloads"
        ActiveSettingsSheet.PLAYBACK -> if (isArabic) "إعدادات التشغيل" else "Playback"
        ActiveSettingsSheet.VAULT -> if (isArabic) "الخزنة السرية والخصوصية" else "Secret Vault"
        ActiveSettingsSheet.APPEARANCE -> if (isArabic) "المظهر والثيمات" else "Appearance"
        ActiveSettingsSheet.PERFORMANCE -> if (isArabic) "الشاشة والأداء" else "Display & Performance"
        ActiveSettingsSheet.LOCAL_MUSIC -> if (isArabic) "الموسيقى المحلية" else "Local Music"
        ActiveSettingsSheet.STORAGE -> if (isArabic) "التخزين" else "Storage"
        ActiveSettingsSheet.BACKUP -> if (isArabic) "النسخ الاحتياطي" else "Backup & Restore"
        ActiveSettingsSheet.MISCELLANEOUS -> if (isArabic) "التحديثات وخيارات أخرى" else "Miscellaneous"
        ActiveSettingsSheet.LANGUAGE -> if (isArabic) "لغة التطبيق" else "Language"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .clickable(enabled = false) {}
            .testTag("settings_detail_page_${activeSheet.name.lowercase(Locale.US)}")
    ) {
        if (glassConfig.enabled) {
            AuraAtmosphericLayer()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Dedicated Full-Page Pinned Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .liquidGlassSurface(
                            config = glassConfig,
                            isCircle = true,
                            useBackdropCapture = false
                        )
                        .then(
                            if (!glassConfig.enabled) {
                                Modifier
                                    .background(if (aura.isDark) Color(0xEB18181B) else aura.surfaceElevated)
                                    .border(0.8.dp, dividerColor, CircleShape)
                            } else Modifier
                        )
                        .testTag("settings_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (activeSheet) {
                    ActiveSettingsSheet.EQUALIZER -> {
                        val bands = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f) }
                        var bassPercent by remember { mutableIntStateOf(30) }
                        var spatialEnabled by remember { mutableStateOf(true) }
                        val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

                        SheetHeader(
                            icon = Icons.Outlined.GraphicEq,
                            title = if (isArabic) "المعادل والمؤثرات الصوتية" else "Equalizer & audio effects",
                            subtitle = if (isArabic) "تطبق التغييرات مباشرة على مشغل الصوت" else "Applied live to the audio playback engine"
                        )

                        SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        (if (isArabic) "متوازن" else "Flat") to listOf(0f, 0f, 0f, 0f, 0f),
                                        (if (isArabic) "جهير" else "Bass") to listOf(0.8f, 0.5f, 0f, 0.1f, 0.2f),
                                        (if (isArabic) "بوب" else "Pop") to listOf(-0.1f, 0.4f, 0.7f, 0.4f, -0.1f),
                                        (if (isArabic) "سينما" else "Cinema") to listOf(0.5f, 0.2f, 0.3f, 0.6f, 0.7f)
                                    ).forEach { (label, preset) ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = chipBg,
                                            border = if (glassConfig.enabled) BorderStroke(0.8.dp, dividerColor) else null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    preset.forEachIndexed { idx, v -> bands[idx] = v }
                                                    listenManager.updateAudioEffects(bands.toList(), bassPercent, spatialEnabled)
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = aura.textPrimary,
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                            bands.forEachIndexed { index, value ->
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = bandLabels[index],
                                            style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary)
                                        )
                                        Text(
                                            text = "${(value * 10).roundToInt()} dB",
                                            style = MaterialTheme.typography.labelMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                    Slider(
                                        value = value,
                                        onValueChange = { next ->
                                            bands[index] = next
                                            listenManager.updateAudioEffects(bands.toList(), bassPercent, spatialEnabled)
                                        },
                                        valueRange = -1f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color.White,
                                            activeTrackColor = Color(0xFF30D158)
                                        )
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "تعزيز الجهير (Bass Boost)" else "Bass Boost",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "$bassPercent%",
                                    style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary)
                                )
                            }
                            Slider(
                                value = bassPercent.toFloat(),
                                onValueChange = { v ->
                                    bassPercent = v.roundToInt()
                                    listenManager.updateAudioEffects(bands.toList(), bassPercent, spatialEnabled)
                                },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color(0xFF30D158)
                                )
                            )

                            SheetSwitchRow(
                                icon = Icons.Outlined.Headset,
                                title = if (isArabic) "الصوت المحيطي المكاني" else "Spatial surround audio",
                                subtitle = if (isArabic) "توسيع المسرح الصوتي لسماعات الرأس" else "Wider acoustic soundstage for headphones",
                                checked = spatialEnabled,
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    spatialEnabled = enabled
                                    listenManager.updateAudioEffects(bands.toList(), bassPercent, spatialEnabled)
                                }
                            )

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            val isCrossfadeEnabled by listenManager.isCrossfadeEnabled.collectAsState()
                            val crossfadeSeconds by listenManager.crossfadeDurationSeconds.collectAsState()
                            SheetSwitchRow(
                                icon = Icons.Outlined.GraphicEq,
                                title = if (isArabic) "التلاشي المتداخل (Crossfade)" else "Crossfade",
                                subtitle = if (isArabic) "دمج نهاية الأغنية تدريجياً مع الأغنية التالية" else "Smoothly blend the end of one song into the next",
                                checked = isCrossfadeEnabled,
                                activeTrackColor = Color(0xFF30D158),
                                rowModifier = Modifier.testTag("eq_crossfade_row"),
                                switchModifier = Modifier.testTag("eq_crossfade_switch"),
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    listenManager.setCrossfadeEnabled(enabled, isArabic)
                                }
                            )
                            AnimatedVisibility(visible = isCrossfadeEnabled) {
                                CrossfadeDurationControl(
                                    isArabic = isArabic,
                                    durationSeconds = crossfadeSeconds,
                                    haptic = haptic,
                                    sliderTag = "eq_crossfade_duration_slider",
                                    onDurationChange = { listenManager.setCrossfadeDurationSeconds(it) }
                                )
                            }
                        }
                    }
                }

                ActiveSettingsSheet.SPEED -> {
                    SheetHeader(
                        icon = Icons.Outlined.PlayCircle,
                        title = if (isArabic) "سرعة التشغيل الافتراضية" else "Default playback speed",
                        subtitle = if (isArabic) "تُطبق عند بدء أي فيديو أو مقطع صوتي" else "Applied automatically when starting playback"
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column {
                            val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                            speeds.forEachIndexed { idx, spd ->
                                val selected = defaultPlaybackSpeed == spd
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDefaultSpeedChange(spd)
                                            onBack()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (spd == 1.0f) {
                                            if (isArabic) "1.0x (عادي)" else "1.0x (Normal)"
                                        } else {
                                            "${spd}x"
                                        },
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = aura.textPrimary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF30D158),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < speeds.lastIndex) {
                                    HorizontalDivider(thickness = 0.6.dp, color = dividerColor, modifier = Modifier.padding(start = 16.dp))
                                }
                            }
                        }
                    }
                }

                ActiveSettingsSheet.DOWNLOADS -> {
                    val playlist by listenManager.playlist.collectAsState()
                    val downloadedIds by listenManager.downloadedIds.collectAsState()
                    val savedIds by streakViewModel.savedMediaIds.collectAsState()
                    val offlineTracks = remember(playlist, downloadedIds) {
                        playlist.filter { downloadedIds.contains(it.id) || it.isFromDevice }
                    }

                    SheetHeader(
                        icon = Icons.Outlined.DownloadDone,
                        title = if (isArabic) "التنزيلات والملفات المحفوظة" else "Downloads & offline",
                        subtitle = if (isArabic) {
                            "${offlineTracks.size} مقطع متاح أوفلاين • ${savedIds.size} عنصر محفوظ"
                        } else {
                            "${offlineTracks.size} offline audio tracks • ${savedIds.size} saved items"
                        }
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (offlineTracks.isEmpty()) {
                                Text(
                                    text = if (isArabic) "لا توجد مقاطع مميزة للتشغيل أوفلاين بعد." else "No tracks marked offline yet.",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = aura.textSecondary)
                                )
                            } else {
                                offlineTracks.take(8).forEachIndexed { idx, track ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                val pIdx = playlist.indexOfFirst { it.id == track.id }
                                                if (pIdx >= 0) {
                                                    listenManager.playTrack(pIdx, isArabic)
                                                    onBack()
                                                    onNavigateToListen()
                                                }
                                            }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = track.artist,
                                                style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (downloadedIds.contains(track.id)) {
                                            TextButton(onClick = { listenManager.toggleDownloaded(track.id, isArabic) }) {
                                                Text(
                                                    text = if (isArabic) "إزالة" else "Remove",
                                                    color = aura.accentDanger
                                                )
                                            }
                                        }
                                    }
                                    if (idx < offlineTracks.take(8).lastIndex) {
                                        HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                                    }
                                }
                            }
                        }
                    }
                }

                ActiveSettingsSheet.PLAYBACK -> {
                    val sleepMinutes by listenManager.sleepTimerMinutes.collectAsState()
                    val isCrossfadeEnabled by listenManager.isCrossfadeEnabled.collectAsState()
                    val crossfadeSeconds by listenManager.crossfadeDurationSeconds.collectAsState()
                    SheetHeader(
                        icon = Icons.Outlined.PlayCircle,
                        title = if (isArabic) "إعدادات التشغيل" else "Playback",
                        subtitle = if (isArabic) "التلاشي المتداخل والاستئناف والنافذة العائمة ومؤقت النوم" else "Crossfade, auto-resume, PiP pop-up player & sleep timer"
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetSwitchRow(
                                icon = Icons.Outlined.GraphicEq,
                                title = if (isArabic) "التلاشي المتداخل (Crossfade)" else "Crossfade",
                                subtitle = if (isArabic) "دمج نهاية الأغنية تدريجياً مع الأغنية التالية" else "Smoothly blend between songs as one ends",
                                checked = isCrossfadeEnabled,
                                activeTrackColor = Color(0xFF30D158),
                                rowModifier = Modifier.testTag("settings_crossfade_row"),
                                switchModifier = Modifier.testTag("settings_crossfade_switch"),
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    listenManager.setCrossfadeEnabled(enabled, isArabic)
                                }
                            )
                            AnimatedVisibility(visible = isCrossfadeEnabled) {
                                CrossfadeDurationControl(
                                    isArabic = isArabic,
                                    durationSeconds = crossfadeSeconds,
                                    haptic = haptic,
                                    sliderTag = "settings_crossfade_duration_slider",
                                    onDurationChange = { listenManager.setCrossfadeDurationSeconds(it) }
                                )
                            }
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.PlayCircle,
                                title = if (isArabic) "الاستئناف التلقائي" else "Auto-resume playback",
                                subtitle = if (isArabic) "استكمال التشغيل من آخر نقطة توقف" else "Pick up right where you left off",
                                checked = isAutoResumeEnabled,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAutoResumeChange(it)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.PictureInPicture,
                                title = if (isArabic) "نافذة المشغل العائم (PiP)" else "Floating pop-up player (PiP)",
                                subtitle = if (isArabic) "استمرار المشاهدة أثناء التنقل في التطبيق" else "Keep watching in a floating window",
                                checked = pipModeEnabled,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPipModeChange(it)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.Headset,
                                title = if (isArabic) "التشغيل في الخلفية" else "Background playback",
                                subtitle = if (isPremiumActivated) {
                                    if (isArabic) "استمرار الصوت عند إغلاق الشاشة" else "Keep audio active when screen locks"
                                } else {
                                    if (isArabic) "يتطلب Aura Pulse Premium" else "Requires Aura Pulse Premium"
                                },
                                checked = backgroundPlayEnabled && isPremiumActivated,
                                activeTrackColor = Color(0xFF30D158),
                                onCheckedChange = {
                                    if (isPremiumActivated) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBackgroundPlayChange(it)
                                    } else {
                                        onBack()
                                        onOpenPremiumDialog()
                                    }
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.Timer,
                                title = if (isArabic) "مؤقت النوم للموسيقى" else "Music sleep timer",
                                trailing = if (sleepMinutes > 0) {
                                    if (isArabic) "$sleepMinutes د" else "${sleepMinutes}m"
                                } else {
                                    if (isArabic) "متوقف" else "Off"
                                },
                                onClick = {
                                    val next = when (sleepMinutes) {
                                        0 -> 15
                                        15 -> 30
                                        30 -> 60
                                        else -> 0
                                    }
                                    val label = if (next == 0) {
                                        if (isArabic) "إيقاف" else "Off"
                                    } else {
                                        if (isArabic) "$next دقيقة" else "$next min"
                                    }
                                    listenManager.setSleepTimer(next, label, isArabic)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.PlayCircle,
                                title = if (isArabic) "تعيين كمشغل افتراضي للنظام" else "Set as default system player",
                                trailing = if (isArabic) "فتح" else "Open",
                                onClick = {
                                    val opened = runCatching {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                                                    Uri.parse("package:${context.packageName}")
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        } else {
                                            context.startActivity(
                                                Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                        true
                                    }.getOrDefault(false)
                                    if (!opened) {
                                        onFeedback(if (isArabic) "افتح إعدادات الهاتف > التطبيقات الافتراضية" else "Open Phone Settings > Default Apps")
                                    }
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.VAULT -> {
                    SheetHeader(
                        icon = if (isVaultUnlocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                        title = if (isArabic) "الخزنة السرية والخصوصية" else "Secret vault & privacy",
                        subtitle = when {
                            isVaultUnlocked -> if (isArabic) "الخزنة مفتوحة ومحمية محلياً" else "Vault is unlocked for this session"
                            hasCustomVaultPin -> if (isArabic) "محمية برمز PIN مشفّر" else "Protected by your custom 4-digit PIN"
                            else -> if (isArabic) "محمية برمز PIN (الافتراضي: 1234)" else "Protected by PIN (Default: 1234)"
                        }
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetActionRow(
                                icon = if (isVaultUnlocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                title = if (isVaultUnlocked) {
                                    if (isArabic) "قفل الخزنة الآن" else "Lock vault now"
                                } else {
                                    if (isArabic) "فتح الخزنة برمز PIN" else "Unlock vault with PIN"
                                },
                                trailing = if (isPremiumActivated) {
                                    if (isVaultUnlocked) (if (isArabic) "مفتوحة" else "Unlocked") else (if (isArabic) "مقفلة" else "Locked")
                                } else {
                                    "Premium"
                                },
                                onClick = {
                                    onBack()
                                    if (!isPremiumActivated) {
                                        onOpenPremiumDialog()
                                    } else if (isVaultUnlocked) {
                                        onLockVault()
                                    } else {
                                        onOpenVaultAuth()
                                    }
                                }
                            )
                            if (isVaultUnlocked && isPremiumActivated) {
                                HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                                SheetActionRow(
                                    icon = Icons.Outlined.Lock,
                                    title = if (isArabic) "تغيير رمز PIN للخزنة" else "Change vault PIN",
                                    trailing = if (isArabic) "تعديل" else "Edit",
                                    onClick = {
                                        onBack()
                                        onOpenChangeVaultPin()
                                    }
                                )
                            }
                        }
                    }
                }

                ActiveSettingsSheet.APPEARANCE -> {
                    val activeStoreTheme by streakViewModel.activeStoreTheme.collectAsState()
                    SheetHeader(
                        icon = Icons.Outlined.Palette,
                        title = if (isArabic) "المظهر والثيمات" else "Appearance",
                        subtitle = if (isArabic) "الثيم النشط: ${activeStoreTheme.displayName}" else "Active theme: ${activeStoreTheme.displayName}"
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (isArabic) "وضع الإضاءة" else "Theme mode",
                                style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary, fontWeight = FontWeight.SemiBold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple(ThemeMode.DARK, Icons.Outlined.DarkMode, if (isArabic) "ليلي" else "Dark"),
                                    Triple(ThemeMode.LIGHT, Icons.Outlined.LightMode, if (isArabic) "نهاري" else "Light"),
                                    Triple(ThemeMode.SYSTEM, Icons.Outlined.BrightnessAuto, if (isArabic) "تلقائي" else "System")
                                ).forEach { (mode, icon, label) ->
                                    val selected = currentThemeMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) Color(0xFF30D158).copy(alpha = 0.18f) else chipBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFF30D158) else dividerColor
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onThemeModeChange(mode)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(icon, null, tint = if (selected) Color(0xFF30D158) else aura.textSecondary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = if (selected) Color(0xFF30D158) else aura.textPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            SheetSwitchRow(
                                icon = Icons.Outlined.DarkMode,
                                title = if (isArabic) "وضع السواد المطلق (OLED Black)" else "OLED deep black mode",
                                subtitle = if (isArabic) "خلفيات سوداء نقية لتوفير البطارية" else "True #000000 backdrop for OLED displays",
                                checked = isOledBlackMode,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOledBlackChange(it)
                                }
                            )

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            Text(
                                text = if (isArabic) "لون التركيز (RGB Accent)" else "Accent color",
                                style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary, fontWeight = FontWeight.SemiBold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(
                                    0xFF00FFCCL to Color(0xFF00FFCC),
                                    0xFFFF007FL to Color(0xFFFF007F),
                                    0xFFFF9900L to Color(0xFFFF9900),
                                    0xFF00E676L to Color(0xFF00E676)
                                ).forEach { (valLong, color) ->
                                    val selected = currentRgbAccent == valLong
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.copy(alpha = if (selected) 0.34f else 0.14f))
                                            .border(if (selected) 2.dp else 1.dp, if (selected) color else color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onRgbAccentChange(valLong)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, null, tint = color, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            Text(
                                text = if (isArabic) "حزمة الثيمات الزجاجية الحصرية" else "Glass theme presets",
                                style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary, fontWeight = FontWeight.SemiBold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf(
                                    PulseCyan,
                                    Color(0xFFFFB74D),
                                    Color(0xFF10B981),
                                    PulseViolet,
                                    Color(0xFFFF5722),
                                    Color(0xFF1E293B)
                                ).forEachIndexed { idx, color ->
                                    val selected = selectedCustomThemeIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                if (isPremiumActivated) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSelectedCustomThemeIndexChange(idx)
                                                } else {
                                                    onBack()
                                                    onOpenPremiumDialog()
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    if (selected) 2.dp else 1.dp,
                                                    if (selected) Color.White else Color(0x33FFFFFF),
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            SheetActionRow(
                                icon = Icons.Outlined.Palette,
                                title = if (isArabic) "فتح محرك الثيمات الكامل" else "Open Multi-Theme Engine",
                                trailing = activeStoreTheme.displayName,
                                onClick = {
                                    onBack()
                                    onOpenMultiThemeEngine()
                                }
                            )
                        }
                    }

                    // Streamlined Liquid Glass Lab (AGSL) Card inside Appearance
                    val liveGlassConfig by streakViewModel.liquidGlassConfig.collectAsState()
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = aura.accentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Liquid Glass Lab (AGSL)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }

                            SheetSwitchRow(
                                icon = Icons.Outlined.AutoAwesome,
                                title = if (isArabic) "تفعيل الزجاج السائل للتطبيق بالكامل" else "Enable Liquid Glass App-Wide",
                                subtitle = if (isArabic) {
                                    "تحويل كل الواجهات والبطاقات إلى زجاج حقيقي حسب إعدادات Shader"
                                } else {
                                    "Transform every surface, card & bar into live AGSL glass"
                                },
                                checked = liveGlassConfig.enabled,
                                switchModifier = Modifier.testTag("appearance_liquid_glass_switch"),
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    streakViewModel.setLiquidGlassEnabled(enabled)
                                }
                            )

                            Text(
                                text = "Falloff ${(liveGlassConfig.edgeFalloff * 100f).roundToInt()}% • Zoom ${String.format(Locale.US, "%.2fx", liveGlassConfig.lensZoom)} • Curve ${String.format(Locale.US, "%.1f", liveGlassConfig.refractionCurve)} • Disp ${(liveGlassConfig.dispersion * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = aura.accentCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            SheetActionRow(
                                icon = Icons.Outlined.AutoAwesome,
                                title = if (isArabic) "فتح استوديو Liquid Glass Lab" else "Open Liquid Glass Lab",
                                trailing = if (isArabic) "ضبط" else "Studio",
                                rowModifier = Modifier.testTag("appearance_open_liquid_glass_lab"),
                                onClick = {
                                    onBack()
                                    onOpenLiquidGlassLab()
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.PERFORMANCE -> {
                    var smartNotif by remember { mutableStateOf(streakViewModel.isSmartNotificationsEnabled()) }
                    var wifiDirect by remember { mutableStateOf(streakViewModel.isWifiDirectSharingEnabled()) }

                    SheetHeader(
                        icon = Icons.Outlined.Fullscreen,
                        title = if (isArabic) "الشاشة والأداء" else "Display & performance",
                        subtitle = if (isArabic) "ملء الشاشة وحماية العين والمشاركة المحلية" else "Full screen, eye comfort & local sharing"
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetSwitchRow(
                                icon = Icons.Outlined.Fullscreen,
                                title = if (isArabic) "وضع ملء الشاشة (Full Screen)" else "Full screen mode",
                                subtitle = if (isArabic) "إخفاء شريط الحالة العلوي للهاتف" else "Hide the phone's top status bar",
                                checked = isFullScreenMode,
                                rowModifier = Modifier.testTag("full_screen_mode_row"),
                                switchModifier = Modifier.testTag("full_screen_mode_switch"),
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    streakViewModel.setFullScreenModeEnabled(it)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.RemoveRedEye,
                                title = if (isArabic) "مرشح حماية العين الليلي" else "Eye protection scrim",
                                subtitle = if (isPremiumActivated) {
                                    if (isArabic) "تعتيم مريح للعين في الإضاءة المنخفضة" else "Softer ambient dimming for dark rooms"
                                } else {
                                    if (isArabic) "يتطلب Aura Pulse Premium" else "Requires Aura Pulse Premium"
                                },
                                checked = eyeProtectionEnabled && isPremiumActivated,
                                onCheckedChange = {
                                    if (isPremiumActivated) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onEyeProtectionChange(it)
                                    } else {
                                        onBack()
                                        onOpenPremiumDialog()
                                    }
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.NotificationsNone,
                                title = if (isArabic) "تنبيهات الستريك الذكية" else "Smart streak reminders",
                                subtitle = if (isArabic) "إشعارات لطيفة للحفاظ على سلسلة المشاهدة" else "Gentle reminders to keep your streak alive",
                                checked = smartNotif,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    smartNotif = it
                                    streakViewModel.setSmartNotificationsEnabled(it)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetSwitchRow(
                                icon = Icons.Outlined.WifiTethering,
                                title = if (isArabic) "تفعيل المشاركة عبر Wi-Fi Direct" else "Wi-Fi Direct sharing ready",
                                subtitle = if (isArabic) "السماح بتجهيز النقل السريع مع الأجهزة القريبة" else "Allow fast local media transfers nearby",
                                checked = wifiDirect,
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    wifiDirect = it
                                    streakViewModel.setWifiDirectSharingEnabled(it)
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.LOCAL_MUSIC -> {
                    val tracks by listenManager.playlist.collectAsState()
                    val minDurationSec by listenManager.minDurationSeconds.collectAsState()
                    val excludedFolders by listenManager.excludedFolders.collectAsState()
                    val detectedFolders by listenManager.detectedDeviceFolders.collectAsState()
                    val deviceCount = remember(tracks) { tracks.count { it.isFromDevice } }
                    val candidateFolders = remember(detectedFolders, excludedFolders) {
                        (listOf("WhatsApp Audio", "WhatsApp Voice Notes", "Recordings") +
                            detectedFolders +
                            excludedFolders.toList())
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .distinctBy { it.lowercase() }
                    }
                    SheetHeader(
                        icon = Icons.Outlined.MusicNote,
                        title = if (isArabic) "الموسيقى المحلية" else "Local Music",
                        subtitle = if (isArabic) {
                            "$deviceCount ملف صوتي من الجهاز • ${tracks.size} إجمالي المقاطع"
                        } else {
                            "$deviceCount device audio files • ${tracks.size} total tracks"
                        }
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetActionRow(
                                icon = Icons.Outlined.Refresh,
                                title = if (isArabic) "إعادة فحص ملفات الصوت بالجهاز" else "Rescan device audio library",
                                trailing = if (isArabic) "فحص" else "Scan",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    listenManager.scanDeviceAudios(isArabic)
                                    onFeedback(if (isArabic) "جاري تحديث مكتبة الصوتيات..." else "Refreshing local audio library...")
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.MusicNote,
                                title = if (isArabic) "الانتقال إلى مشغل الموسيقى" else "Open music library",
                                trailing = "${tracks.size}",
                                onClick = {
                                    onBack()
                                    onNavigateToListen()
                                }
                            )
                        }
                    }

                    // Duration Filter & Folder Exclusions Card
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "تجاهل المقاطع القصيرة (الحد الأدنى للمدة)" else "Ignore short clips (minimum duration)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    0 to (if (isArabic) "الكل" else "All"),
                                    15 to (if (isArabic) "15ث+" else "15s+"),
                                    30 to (if (isArabic) "30ث+" else "30s+"),
                                    60 to (if (isArabic) "60ث+" else "60s+")
                                ).forEach { (sec, label) ->
                                    val selected = minDurationSec == sec
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) Color(0xFF30D158).copy(alpha = 0.20f) else chipBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFF30D158) else dividerColor
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                listenManager.setMinDurationFilterSeconds(sec, isArabic)
                                            }
                                            .testTag("local_music_min_dur_$sec")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = if (selected) Color(0xFF30D158) else aura.textPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)

                            Text(
                                text = if (isArabic) "استبعاد مجلدات من المكتبة (اضغط للاستبعاد)" else "Exclude folders from library (tap to hide)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                candidateFolders.forEach { folder ->
                                    val isExcluded = excludedFolders.any { it.equals(folder, ignoreCase = true) }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isExcluded) aura.accentDanger.copy(alpha = 0.18f) else chipBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isExcluded) aura.accentDanger.copy(alpha = 0.7f) else dividerColor
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 38.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                listenManager.toggleExcludedFolder(folder, isArabic)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isExcluded) "✕ $folder" else folder,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = if (isExcluded) aura.accentDanger else aura.textPrimary,
                                                    fontWeight = if (isExcluded) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ActiveSettingsSheet.STORAGE -> {
                    val history by streakViewModel.watchHistory.collectAsState()
                    SheetHeader(
                        icon = Icons.Outlined.CleaningServices,
                        title = if (isArabic) "التخزين والذاكرة المؤقتة" else "Storage",
                        subtitle = if (isArabic) "إدارة الصور المصغرة وسجل المشاهدة" else "Manage thumbnail cache and local history"
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetActionRow(
                                icon = Icons.Outlined.CleaningServices,
                                title = if (isArabic) "تنظيف الذاكرة المؤقتة للصور" else "Clear thumbnail cache",
                                trailing = if (isArabic) "تنظيف" else "Clean",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val freed = streakViewModel.clearThumbnailCache()
                                    onFeedback(
                                        if (isArabic) "تم تنظيف ${freed}MB من الذاكرة المؤقتة" else "Cleared ${freed}MB of thumbnail cache"
                                    )
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.DeleteOutline,
                                title = if (isArabic) "مسح سجل المشاهدة" else "Clear watch history",
                                trailing = "${history.size}",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    streakViewModel.clearWatchHistory(isArabic = isArabic)
                                    onFeedback(if (isArabic) "تم مسح سجل المشاهدة" else "Watch history cleared")
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.BACKUP -> {
                    SheetHeader(
                        icon = Icons.Outlined.UploadFile,
                        title = if (isArabic) "النسخ الاحتياطي والاستعادة" else "Backup and Restore",
                        subtitle = if (isArabic) "حفظ واسترجاع إعداداتك وتفضيلاتك بصيغة JSON" else "Export or import your preferences as a JSON file"
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetActionRow(
                                icon = Icons.Outlined.UploadFile,
                                title = if (isArabic) "تصدير نسخة احتياطية (JSON)" else "Export backup (JSON)",
                                trailing = if (isArabic) "تصدير" else "Export",
                                onClick = {
                                    onBack()
                                    onExportBackup()
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.DownloadDone,
                                title = if (isArabic) "استعادة نسخة احتياطية (JSON)" else "Restore from backup (JSON)",
                                trailing = if (isArabic) "استيراد" else "Import",
                                onClick = {
                                    onBack()
                                    onRestoreBackup()
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.MISCELLANEOUS -> {
                    SheetHeader(
                        icon = Icons.Outlined.SystemUpdate,
                        title = if (isArabic) "التحديثات وخيارات أخرى" else "Miscellaneous",
                        subtitle = "Aura Pulse v${BuildConfig.VERSION_NAME}"
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetActionRow(
                                icon = Icons.Outlined.SystemUpdate,
                                title = if (isCheckingForUpdates) {
                                    if (isArabic) "جاري التحقق من التحديثات..." else "Checking for updates..."
                                } else {
                                    if (isArabic) "التحقق من تحديثات التطبيق" else "Check for app updates"
                                },
                                trailing = "v${BuildConfig.VERSION_NAME}",
                                onClick = {
                                    onBack()
                                    onCheckForUpdates()
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.BarChart,
                                title = if (isArabic) "إحصائيات الاستماع والمشاهدة" else "Listening & watch analytics",
                                trailing = if (isArabic) "فتح" else "Open",
                                onClick = {
                                    onBack()
                                    onOpenStatistics()
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.Map,
                                title = if (isArabic) "خارطة المستويات والمكافآت" else "XP roadmap & milestones",
                                trailing = if (isArabic) "فتح" else "Open",
                                onClick = {
                                    onBack()
                                    onOpenRoadmap()
                                }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.LANGUAGE -> {
                    SheetHeader(
                        icon = Icons.Outlined.Language,
                        title = if (isArabic) "لغة التطبيق" else "Language",
                        subtitle = if (isArabic) "اختر لغة الواجهة المفضلة" else "Choose your preferred interface language"
                    )
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column {
                            listOf(
                                AppLanguage.ARABIC to "العربية",
                                AppLanguage.ENGLISH to "English"
                            ).forEachIndexed { idx, (lang, label) ->
                                val selected = currentLanguage == lang
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 54.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onLanguageChange(lang)
                                            onBack()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = aura.textPrimary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF30D158),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx == 0) {
                                    HorizontalDivider(thickness = 0.6.dp, color = dividerColor, modifier = Modifier.padding(start = 16.dp))
                                }
                            }
                        }
                    }
                }
            }
            }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    cardBg: Color,
    dividerColor: Color,
    content: @Composable () -> Unit
) {
    val glassConfig = LocalLiquidGlassConfig.current
    GlassSurface(
        defaultRadiusDp = 18f,
        minGlassRadiusDp = 14f,
        maxGlassRadiusDp = 30f,
        fallbackColor = cardBg,
        fallbackBorder = BorderStroke(0.7.dp, dividerColor),
        useAgslBackdrop = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
private fun SheetHeader(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .liquidGlassSurface(
                    config = glassConfig,
                    isCircle = true,
                    useBackdropCapture = false
                )
                .then(
                    if (!glassConfig.enabled) {
                        Modifier.background(if (aura.isDark) Color(0xFF232328) else aura.surfaceSubtle)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = aura.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textSecondary,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
private fun SheetSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    activeTrackColor: Color = Color(0xFF30D158),
    rowModifier: Modifier = Modifier,
    switchModifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val aura = MaterialTheme.aura
    Row(
        modifier = rowModifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, null, tint = aura.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = aura.textSecondary,
                        fontSize = 11.5.sp
                    )
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        SettingsPillSwitch(
            checked = checked,
            activeTrackColor = activeTrackColor,
            onCheckedChange = onCheckedChange,
            modifier = switchModifier
        )
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    title: String,
    trailing: String,
    rowModifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    Row(
        modifier = rowModifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, null, tint = aura.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = aura.textTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun SettingsPremiumDialog(
    isPremiumActivated: Boolean,
    isArabic: Boolean,
    premiumCodeInput: String,
    onPremiumCodeChange: (String) -> Unit,
    premiumCodeError: String?,
    onClearError: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    if (glassConfig.enabled) {
        Dialog(onDismissRequest = onDismiss) {
            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                LiquidGlassBackdropSurface(
                    config = glassConfig,
                    cornerRadiusDp = glassConfig.cornerRadiusDp.coerceIn(18f, 32f),
                    accentColor = aura.accentGold,
                    minOpacity = 0.95f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = aura.accentGold,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "Aura Pulse Premium",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = aura.accentGold
                        )
                    )
                    Text(
                        text = if (isPremiumActivated) {
                            if (isArabic) {
                                "عضوية Aura Pulse Premium مفعّلة! جميع الثيمات والإعدادات المتقدمة مفتوحة الآن."
                            } else {
                                "Aura Pulse Premium is active! All themes and advanced controls are unlocked."
                            }
                        } else {
                            if (isArabic) {
                                "أدخل رمز التفعيل الخاص بـ Aura Pulse Premium لفتح جميع المزايا المتقدمة."
                            } else {
                                "Enter your Aura Pulse Premium redeem code to unlock all themes and advanced controls."
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = aura.textPrimary,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isPremiumActivated) {
                        OutlinedTextField(
                            value = premiumCodeInput,
                            onValueChange = {
                                onPremiumCodeChange(it)
                                onClearError()
                            },
                            singleLine = true,
                            placeholder = {
                                Text(if (isArabic) "أدخل كود التفعيل..." else "Enter redeem code...")
                            },
                            isError = premiumCodeError != null,
                            supportingText = {
                                premiumCodeError?.let { err ->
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
                                .testTag("settings_premium_redeem_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = if (isArabic) "إغلاق" else "Close",
                                color = aura.textSecondary
                            )
                        }
                        TextButton(
                            onClick = onConfirm,
                            modifier = Modifier.testTag("settings_premium_confirm_button")
                        ) {
                            Text(
                                text = if (isPremiumActivated) {
                                    if (isArabic) "إيقاف التفعيل" else "Deactivate"
                                } else {
                                    if (isArabic) "تفعيل" else "Activate"
                                },
                                color = if (isPremiumActivated) aura.accentFlame else aura.accentGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = if (aura.isDark) Color(0xFF18181B) else aura.dialogBg.copy(alpha = maxOf(aura.dialogBg.alpha, 0.95f)),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = aura.accentGold,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Aura Pulse Premium",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = aura.accentGold
                    )
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPremiumActivated) {
                            if (isArabic) {
                                "عضوية Aura Pulse Premium مفعّلة! جميع الثيمات والإعدادات المتقدمة مفتوحة الآن."
                            } else {
                                "Aura Pulse Premium is active! All themes and advanced controls are unlocked."
                            }
                        } else {
                            if (isArabic) {
                                "أدخل رمز التفعيل الخاص بـ Aura Pulse Premium لفتح جميع المزايا المتقدمة."
                            } else {
                                "Enter your Aura Pulse Premium redeem code to unlock all themes and advanced controls."
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = aura.textPrimary,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isPremiumActivated) {
                        OutlinedTextField(
                            value = premiumCodeInput,
                            onValueChange = {
                                onPremiumCodeChange(it)
                                onClearError()
                            },
                            singleLine = true,
                            placeholder = {
                                Text(if (isArabic) "أدخل كود التفعيل..." else "Enter redeem code...")
                            },
                            isError = premiumCodeError != null,
                            supportingText = {
                                premiumCodeError?.let { err ->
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
                                .testTag("settings_premium_redeem_input")
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("settings_premium_confirm_button")
                ) {
                    Text(
                        text = if (isPremiumActivated) {
                            if (isArabic) "إيقاف التفعيل" else "Deactivate"
                        } else {
                            if (isArabic) "تفعيل" else "Activate"
                        },
                        color = if (isPremiumActivated) aura.accentFlame else aura.accentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = if (isArabic) "إغلاق" else "Close",
                        color = aura.textSecondary
                    )
                }
            }
        )
    }
}

@Composable
internal fun SettingsVaultPinDialog(
    isChangeMode: Boolean,
    hasCustomVaultPin: Boolean,
    isArabic: Boolean,
    pinInput: String,
    onPinChange: (String) -> Unit,
    pinError: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    if (glassConfig.enabled) {
        Dialog(onDismissRequest = onDismiss) {
            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                LiquidGlassBackdropSurface(
                    config = glassConfig,
                    cornerRadiusDp = glassConfig.cornerRadiusDp.coerceIn(18f, 32f),
                    minOpacity = 0.95f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, null, tint = aura.textPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isChangeMode) {
                                if (isArabic) "تعيين رمز PIN جديد للخزنة" else "Set new vault PIN"
                            } else {
                                if (isArabic) "رمز PIN للخزنة السرية" else "Secret vault PIN"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = aura.textPrimary)
                        )
                    }
                    Text(
                        text = if (isChangeMode) {
                            if (isArabic) "اختر رمزاً جديداً من 4 أرقام لحماية الخزنة السرية." else "Choose a new 4-digit PIN for your vault."
                        } else {
                            when {
                                hasCustomVaultPin -> if (isArabic) "أدخل رمز PIN المكون من 4 أرقام" else "Enter your 4-digit vault PIN"
                                isArabic -> "أدخل رمز PIN من 4 أرقام (الافتراضي: 1234)"
                                else -> "Enter your 4-digit PIN (Default: 1234)"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary, fontSize = 12.sp)
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                onPinChange(it)
                            }
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text("****") },
                        isError = pinError != null,
                        supportingText = {
                            pinError?.let { err ->
                                Text(err, color = aura.accentDanger)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = aura.accentCyan,
                            unfocusedBorderColor = aura.borderSubtle,
                            focusedTextColor = aura.textPrimary,
                            unfocusedTextColor = aura.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = if (isArabic) "إلغاء" else "Cancel", color = aura.textSecondary)
                        }
                        TextButton(onClick = onConfirm) {
                            Text(
                                text = if (isChangeMode) {
                                    if (isArabic) "حفظ" else "Save"
                                } else {
                                    if (isArabic) "فتح" else "Unlock"
                                },
                                color = Color(0xFF30D158),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = if (aura.isDark) Color(0xFF18181B) else aura.dialogBg.copy(alpha = maxOf(aura.dialogBg.alpha, 0.95f)),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, null, tint = aura.textPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isChangeMode) {
                            if (isArabic) "تعيين رمز PIN جديد للخزنة" else "Set new vault PIN"
                        } else {
                            if (isArabic) "رمز PIN للخزنة السرية" else "Secret vault PIN"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = aura.textPrimary)
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = if (isChangeMode) {
                            if (isArabic) "اختر رمزاً جديداً من 4 أرقام لحماية الخزنة السرية." else "Choose a new 4-digit PIN for your vault."
                        } else {
                            when {
                                hasCustomVaultPin -> if (isArabic) "أدخل رمز PIN المكون من 4 أرقام" else "Enter your 4-digit vault PIN"
                                isArabic -> "أدخل رمز PIN من 4 أرقام (الافتراضي: 1234)"
                                else -> "Enter your 4-digit PIN (Default: 1234)"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary, fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                onPinChange(it)
                            }
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text("****") },
                        isError = pinError != null,
                        supportingText = {
                            pinError?.let { err ->
                                Text(err, color = aura.accentDanger)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = aura.accentCyan,
                            unfocusedBorderColor = aura.borderSubtle,
                            focusedTextColor = aura.textPrimary,
                            unfocusedTextColor = aura.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(
                        text = if (isChangeMode) {
                            if (isArabic) "حفظ" else "Save"
                        } else {
                            if (isArabic) "فتح" else "Unlock"
                        },
                        color = Color(0xFF30D158),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = if (isArabic) "إلغاء" else "Cancel", color = aura.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun CrossfadeDurationControl(
    isArabic: Boolean,
    durationSeconds: Int,
    haptic: HapticFeedback,
    sliderTag: String,
    onDurationChange: (Int) -> Unit
) {
    val aura = MaterialTheme.aura
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 36.dp, end = 4.dp, top = 2.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isArabic) "مدة التلاشي المتداخل" else "Crossfade duration",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF30D158).copy(alpha = 0.16f)
            ) {
                Text(
                    text = if (isArabic) "$durationSeconds ثانية" else "${durationSeconds}s",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF30D158),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Slider(
            value = durationSeconds.coerceIn(1, 12).toFloat(),
            valueRange = 1f..12f,
            steps = 10,
            onValueChange = { raw ->
                val rounded = raw.roundToInt().coerceIn(1, 12)
                if (rounded != durationSeconds) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDurationChange(rounded)
                }
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFF30D158),
                inactiveTrackColor = aura.progressTrack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isArabic) "1 ث" else "1s",
                style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
            )
            Text(
                text = if (isArabic) "6 ث" else "6s",
                style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
            )
            Text(
                text = if (isArabic) "12 ث" else "12s",
                style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
            )
        }
    }
}

