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
import androidx.compose.material.icons.outlined.BatterySaver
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
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Policy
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.BuildConfig
import com.example.media.ListenPlaybackManager
import com.example.ui.components.LocalPrivacyPolicyModal
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassPreset
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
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
    isFullScreenMode: Boolean,
    isAutoResumeEnabled: Boolean,
    onAutoResumeChange: (Boolean) -> Unit,
    defaultPlaybackSpeed: Float,
    onDefaultSpeedChange: (Float) -> Unit,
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
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onCheckForUpdates: () -> Unit,
    isCheckingForUpdates: Boolean,
    onNavigateToListen: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val emeraldAccent = headerPalette.accentAmber
    val isDark = aura.isDark
    val titleFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    var showPrivacyPolicyModal by remember { mutableStateOf(false) }
    val privacyAcceptedAtMs by streakViewModel.privacyPolicyAcceptedAtMs.collectAsState()

    BackHandler {
        if (showPrivacyPolicyModal) {
            showPrivacyPolicyModal = false
        } else {
            onBack()
        }
    }

    val screenBg = aura.background
    val cardBg = headerPalette.surfaceCard
    val dividerColor = headerPalette.cardBorder
    val chipBg = aura.surfaceSubtle

    val pageTitle = when (activeSheet) {
        ActiveSettingsSheet.EQUALIZER -> if (isArabic) "المعادل والمؤثرات" else "Equalizer & Effects"
        ActiveSettingsSheet.SPEED -> if (isArabic) "سرعة التشغيل الافتراضية" else "Default Speed"
        ActiveSettingsSheet.PLAYBACK -> if (isArabic) "إعدادات التشغيل" else "Playback"
        ActiveSettingsSheet.VAULT -> if (isArabic) "الخزنة السرية والخصوصية" else "Secret Vault & Privacy"
        ActiveSettingsSheet.APPEARANCE -> if (isArabic) "المظهر" else "Appearance"
        ActiveSettingsSheet.PERFORMANCE -> if (isArabic) "الشاشة والأداء" else "Display & Performance"
        ActiveSettingsSheet.LOCAL_MUSIC -> if (isArabic) "الموسيقى المحلية" else "Local Music"
        ActiveSettingsSheet.STORAGE -> if (isArabic) "التخزين" else "Storage"
        ActiveSettingsSheet.BACKUP -> if (isArabic) "النسخ الاحتياطي" else "Backup & Restore"
        ActiveSettingsSheet.MISCELLANEOUS -> if (isArabic) "التحديثات والنظام" else "Updates & System"
        ActiveSettingsSheet.LANGUAGE -> if (isArabic) "لغة التطبيق" else "Language"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = if (isDark) {
                            listOf(
                                headerPalette.warmGlowColor.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        } else {
                            listOf(
                                headerPalette.warmGlowColor.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        },
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.maxDimension * 0.72f
                    )
                )
            }
            .clickable(enabled = false) {}
            .testTag("settings_detail_page_${activeSheet.name.lowercase(Locale.US)}")
    ) {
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
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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
                        .background(aura.iconButtonBg)
                        .border(1.dp, dividerColor, CircleShape)
                        .testTag("settings_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = titleFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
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
                                            border = BorderStroke(0.8.dp, dividerColor),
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
                                            thumbColor = emeraldAccent,
                                            activeTrackColor = emeraldAccent,
                                            inactiveTrackColor = aura.progressTrack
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
                                    thumbColor = emeraldAccent,
                                    activeTrackColor = emeraldAccent,
                                    inactiveTrackColor = aura.progressTrack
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
                                activeTrackColor = emeraldAccent,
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
                                            tint = emeraldAccent,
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
                                activeTrackColor = emeraldAccent,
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
                                activeTrackColor = emeraldAccent,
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
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                            SheetActionRow(
                                icon = Icons.Outlined.Policy,
                                title = if (isArabic) "سياسة الخصوصية (محلية)" else "Local Privacy Policy",
                                trailing = if (privacyAcceptedAtMs > 0L) {
                                    if (isArabic) "مقبولة ✓" else "Accepted ✓"
                                } else {
                                    if (isArabic) "عرض" else "View"
                                },
                                rowModifier = Modifier.testTag("settings_privacy_policy_row"),
                                onClick = { showPrivacyPolicyModal = true }
                            )
                        }
                    }
                }

                ActiveSettingsSheet.APPEARANCE -> {
                    val liquidGlassConfig by streakViewModel.liquidGlassConfig.collectAsState()

                    SheetHeader(
                        icon = Icons.Outlined.Palette,
                        title = if (isArabic) "المظهر والزجاج السائل" else "Appearance & Liquid Glass",
                        subtitle = if (isArabic) {
                            "ثيم Watch الرسمي: ${currentThemeMode.labelAr}"
                        } else {
                            "Watch signature identity: ${currentThemeMode.labelEn}"
                        }
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) "اختر الوضع المناسب" else "Choose theme mode",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(
                                    Triple(ThemeMode.DARK, Icons.Outlined.DarkMode, if (isArabic) "الوضع الليلي" else "Dark Mode"),
                                    Triple(ThemeMode.LIGHT, Icons.Outlined.LightMode, if (isArabic) "الوضع النهاري" else "Light Mode")
                                ).forEach { (mode, icon, label) ->
                                    val selected = currentThemeMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) emeraldAccent.copy(alpha = 0.18f) else chipBg,
                                        border = BorderStroke(
                                            1.2.dp,
                                            if (selected) emeraldAccent else dividerColor
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onThemeModeChange(mode)
                                            }
                                            .testTag("appearance_theme_mode_${mode.name.lowercase(Locale.US)}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (selected) emeraldAccent else aura.textSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = if (selected) emeraldAccent else aura.textPrimary,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (isArabic) {
                                    "الأوبسيديان الدافئ والذهب الشامباني ليلاً، والعاج الدافئ والكهرمان نهاراً."
                                } else {
                                    "Warm Obsidian & Champagne Gold for Dark Mode; Warm Ivory & Amber Gold for Light Mode."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = aura.textSecondary,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }

                    // Liquid Glass Engine Controls
                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SheetSwitchRow(
                                icon = Icons.Outlined.AutoAwesome,
                                title = if (isArabic) "الزجاج السائل (Liquid Glass)" else "Liquid Glass Optics",
                                subtitle = if (isArabic) {
                                    "تأثير الضبابية وانكسار العدسة والحواف اللامعة على البطاقات والأشرطة"
                                } else {
                                    "Backdrop blur, curved lens refraction, and specular rim highlights"
                                },
                                checked = liquidGlassConfig.enabled,
                                rowModifier = Modifier.testTag("liquid_glass_toggle_row"),
                                switchModifier = Modifier.testTag("liquid_glass_toggle_switch"),
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    streakViewModel.setLiquidGlassEnabled(enabled)
                                }
                            )

                            // Live Optical Preview Strip
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                aura.accentGold.copy(alpha = 0.28f),
                                                aura.surfaceSubtle,
                                                aura.accentFlame.copy(alpha = 0.24f)
                                            )
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlassSurface(
                                            config = liquidGlassConfig,
                                            cornerRadiusDp = liquidGlassConfig.cornerRadiusDp,
                                            useBackdropCapture = false
                                        )
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabic) "معاينة الزجاج السائل" else "Liquid Glass Preview",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Text(
                                                text = if (liquidGlassConfig.enabled) {
                                                    if (isArabic) {
                                                        "${liquidGlassConfig.preset.titleAr} • ضبابية ${liquidGlassConfig.blurIntensityDp.roundToInt()}dp"
                                                    } else {
                                                        "${liquidGlassConfig.preset.titleEn} • Blur ${liquidGlassConfig.blurIntensityDp.roundToInt()}dp"
                                                    }
                                                } else {
                                                    if (isArabic) "معطّل (بطاقات مسطّحة)" else "Disabled (Flat surfaces)"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textSecondary,
                                                    fontSize = 11.5.sp
                                                )
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = emeraldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = liquidGlassConfig.enabled) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
                                    Text(
                                        text = if (isArabic) "نمط الزجاج" else "Glass Preset",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        LiquidGlassPreset.entries.forEach { preset ->
                                            val isSelected = liquidGlassConfig.preset == preset
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) emeraldAccent.copy(alpha = 0.18f) else chipBg,
                                                border = BorderStroke(
                                                    1.1.dp,
                                                    if (isSelected) emeraldAccent else dividerColor
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        streakViewModel.setLiquidGlassPreset(preset)
                                                    }
                                                    .testTag("liquid_glass_preset_${preset.name.lowercase(Locale.US)}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) preset.titleAr else preset.titleEn,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            color = if (isSelected) emeraldAccent else aura.textPrimary,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 11.5.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Blur intensity slider
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isArabic) "قوة الضبابية" else "Backdrop Blur",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                            Text(
                                                text = "${liquidGlassConfig.blurIntensityDp.roundToInt()} dp",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = emeraldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Slider(
                                            value = liquidGlassConfig.blurIntensityDp,
                                            onValueChange = { blur ->
                                                streakViewModel.updateLiquidGlassConfig(
                                                    liquidGlassConfig.copy(blurIntensityDp = blur)
                                                )
                                            },
                                            valueRange = 4f..30f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = emeraldAccent,
                                                activeTrackColor = emeraldAccent,
                                                inactiveTrackColor = aura.progressTrack
                                            )
                                        )
                                    }

                                    // Refraction slider
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isArabic) "انكسار الحواف البصري" else "Edge Refraction",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                            Text(
                                                text = "${liquidGlassConfig.refractionPx.roundToInt()} px",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = emeraldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Slider(
                                            value = liquidGlassConfig.refractionPx,
                                            onValueChange = { refract ->
                                                streakViewModel.updateLiquidGlassConfig(
                                                    liquidGlassConfig.copy(refractionPx = refract)
                                                )
                                            },
                                            valueRange = 0f..30f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = emeraldAccent,
                                                activeTrackColor = emeraldAccent,
                                                inactiveTrackColor = aura.progressTrack
                                            )
                                        )
                                    }

                                    // Corner radius slider
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isArabic) "استدارة الزجاج" else "Glass Corner Radius",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                            Text(
                                                text = "${liquidGlassConfig.cornerRadiusDp.roundToInt()} dp",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = emeraldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Slider(
                                            value = liquidGlassConfig.cornerRadiusDp,
                                            onValueChange = { radius ->
                                                streakViewModel.updateLiquidGlassConfig(
                                                    liquidGlassConfig.copy(cornerRadiusDp = radius)
                                                )
                                            },
                                            valueRange = 12f..30f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = emeraldAccent,
                                                activeTrackColor = emeraldAccent,
                                                inactiveTrackColor = aura.progressTrack
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ActiveSettingsSheet.PERFORMANCE -> {
                    var smartNotif by remember { mutableStateOf(streakViewModel.isSmartNotificationsEnabled()) }
                    var wifiDirect by remember { mutableStateOf(streakViewModel.isWifiDirectSharingEnabled()) }
                    val autoUltraBatterySaver by streakViewModel.autoUltraBatterySaver.collectAsState()

                    SheetHeader(
                        icon = Icons.Outlined.Fullscreen,
                        title = if (isArabic) "الشاشة والأداء" else "Display & performance",
                        subtitle = if (isArabic) "ملء الشاشة، توفير البطارية، وحماية العين" else "Full screen, battery saver & eye comfort"
                    )

                    SettingsSectionCard(cardBg = cardBg, dividerColor = dividerColor) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            SheetSwitchRow(
                                icon = Icons.Outlined.BatterySaver,
                                title = if (isArabic) "توفير البطارية التلقائي الفائق" else "Auto Ultra Battery Saver",
                                subtitle = if (isArabic) {
                                    "تفعيل تلقائي أثناء مشاهدة الفيديو، مشغل الموسيقى الكامل، أو عند قفل الشاشة"
                                } else {
                                    "Auto-enable during video, full music player, or when screen locks"
                                },
                                checked = autoUltraBatterySaver,
                                rowModifier = Modifier.testTag("auto_ultra_battery_saver_row"),
                                switchModifier = Modifier.testTag("auto_ultra_battery_saver_switch"),
                                onCheckedChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    streakViewModel.setAutoUltraBatterySaverEnabled(it)
                                }
                            )
                            HorizontalDivider(thickness = 0.6.dp, color = dividerColor)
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
                                        color = if (selected) emeraldAccent.copy(alpha = 0.16f) else chipBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) emeraldAccent else dividerColor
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
                                                    color = if (selected) emeraldAccent else aura.textPrimary,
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
                                            .defaultMinSize(minHeight = 48.dp)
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
                        title = if (isArabic) "التحديثات والنظام" else "Updates & System",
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
                                            tint = emeraldAccent,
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

        if (showPrivacyPolicyModal) {
            LocalPrivacyPolicyModal(
                isMandatoryGate = false,
                acceptedAtMs = privacyAcceptedAtMs,
                onDismiss = { showPrivacyPolicyModal = false }
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    cardBg: Color,
    dividerColor: Color,
    content: @Composable () -> Unit
) {
    GlassSurface(
        defaultRadiusDp = 12f,
        minGlassRadiusDp = 12f,
        maxGlassRadiusDp = 24f,
        fallbackColor = cardBg,
        fallbackBorder = BorderStroke(0.8.dp, dividerColor),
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
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(aura.surfaceSubtle),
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
    activeTrackColor: Color = rememberAuraUnifiedHeaderPalette().accentAmber,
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
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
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
                            "عضوية Aura Pulse Premium مفعّلة! جميع الإطارات والأوضاع المتقدمة مفتوحة الآن."
                        } else {
                            "Aura Pulse Premium is active! All VIP avatars, ambient modes & advanced controls are unlocked."
                        }
                    } else {
                        if (isArabic) {
                            "أدخل رمز التفعيل الخاص بـ Aura Pulse Premium لفتح جميع المزايا المتقدمة."
                        } else {
                            "Enter your Aura Pulse Premium redeem code to unlock all VIP features and advanced controls."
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
    val emeraldAccent = rememberAuraUnifiedHeaderPalette().accentAmber
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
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
                        focusedBorderColor = aura.accentGold,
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
                    color = emeraldAccent,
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

@Composable
private fun CrossfadeDurationControl(
    isArabic: Boolean,
    durationSeconds: Int,
    haptic: HapticFeedback,
    sliderTag: String,
    onDurationChange: (Int) -> Unit
) {
    val aura = MaterialTheme.aura
    val emeraldAccent = rememberAuraUnifiedHeaderPalette().accentAmber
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
                color = emeraldAccent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = if (isArabic) "$durationSeconds ثانية" else "${durationSeconds}s",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = emeraldAccent,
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
                thumbColor = emeraldAccent,
                activeTrackColor = emeraldAccent,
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

