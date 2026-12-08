package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ForgeKeyTier
import com.example.data.model.HomeMimicItem
import com.example.data.model.StoreItemRarity
import com.example.ui.components.HomeMimicLiveCanvasPreview
import com.example.ui.components.MIMIC_MAX_THAW_STREAK_DAYS
import com.example.ui.components.formatMimicThawBadge
import com.example.ui.components.rememberMimicThawState
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.launch

private enum class MimicFilterCategory(
    val labelEn: String,
    val labelAr: String
) {
    ALL("All", "الكل"),
    UNLOCKED("Unlocked", "المفتوحة"),
    LOCKED("Locked", "المقفلة")
}

@Composable
fun MimicSanctuaryScreen(
    streakViewModel: StreakViewModel,
    onBack: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onOpenFlameShieldLabs: () -> Unit = {},
    isArabic: Boolean = false,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by streakViewModel.uiState.collectAsState()
    val xpState by streakViewModel.xpState.collectAsState()
    val forgeState by streakViewModel.forgeState.collectAsState()
    val homeMimicConfig by streakViewModel.homeMimicConfig.collectAsState()
    val purchasedMimicIds by streakViewModel.purchasedMimicIds.collectAsState()
    val isAnyMediaPlaying by streakViewModel.isAnyMediaPlaying.collectAsState()
    val isPremiumActivated by streakViewModel.isPremiumActivated.collectAsState()

    val equippedMimic = homeMimicConfig.equippedMimic
    val isMimicVisible = homeMimicConfig.isMimicEnabled
    val isPlayerActive = isAnyMediaPlaying || uiState.isGenuinePlaybackActive

    var previewedMimic by remember(equippedMimic) { mutableStateOf(equippedMimic) }
    var selectedFilter by remember { mutableStateOf(MimicFilterCategory.ALL) }
    var previewUnfrozen by remember { mutableStateOf(false) }
    var tapNormalizedPoint by remember { mutableStateOf(Offset.Zero) }
    val tapImpulseAnim = remember { Animatable(0f) }

    val stageStreakDays = if (previewUnfrozen) MIMIC_MAX_THAW_STREAK_DAYS else uiState.streakDays
    val thawState = rememberMimicThawState(stageStreakDays)
    val realThawState = rememberMimicThawState(uiState.streakDays)

    val unlockedCount = remember(purchasedMimicIds, isPremiumActivated) {
        HomeMimicItem.entries.count { item ->
            item.isUnlockedByDefault || isPremiumActivated || purchasedMimicIds.contains(item.id)
        }
    }
    val lockedCount = HomeMimicItem.entries.size - unlockedCount

    val filteredMimics = remember(selectedFilter, purchasedMimicIds, isPremiumActivated) {
        when (selectedFilter) {
            MimicFilterCategory.ALL -> HomeMimicItem.entries.toList()
            MimicFilterCategory.UNLOCKED -> HomeMimicItem.entries.filter {
                it.isUnlockedByDefault || isPremiumActivated || purchasedMimicIds.contains(it.id)
            }
            MimicFilterCategory.LOCKED -> HomeMimicItem.entries.filter {
                !(it.isUnlockedByDefault || isPremiumActivated || purchasedMimicIds.contains(it.id))
            }
        }
    }

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler {
        onBack()
    }

    val stageAccent = Color(previewedMimic.primaryAccentHex)
    val stageSecondary = Color(previewedMimic.secondaryAccentHex)
    val isPreviewEquipped = isMimicVisible && equippedMimic == previewedMimic
    val isPreviewUnlocked = previewedMimic.isUnlockedByDefault ||
        isPremiumActivated ||
        purchasedMimicIds.contains(previewedMimic.id)
    val previewCostTier = previewedMimic.costTier ?: ForgeKeyTier.SILVER
    val previewAvailableKeys = forgeState.getKeyCount(previewCostTier)
    val canAffordPreview = isPreviewUnlocked ||
        (uiState.shieldsCount >= previewedMimic.shieldsCost && previewAvailableKeys >= previewedMimic.costAmount)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("mimic_sanctuary_screen")
    ) {
        if (aura.isDark || glassConfig.enabled) {
            AuraAtmosphericLayer()
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            topBar = {
                MimicSanctuaryTopBar(
                    streakDays = uiState.streakDays,
                    flameShieldsCount = forgeState.flameShieldsCount,
                    isArabic = isArabic,
                    bodyFont = bodyFont,
                    onBackClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    },
                    onLabsClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenFlameShieldLabs()
                    }
                )
            },
            bottomBar = {
                MimicSanctuaryBottomRoadmapBar(
                    unlockedLevel = xpState.unlockedLevel,
                    isArabic = isArabic,
                    bodyFont = bodyFont,
                    onOpenRoadmap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenRoadmap()
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Focused Interactive Hero Stage Card (Zero overlapping badges on canvas)
                item(key = "hero_mimic_stage") {
                    GlassSurface(
                        defaultRadiusDp = 24f,
                        fallbackColor = aura.surfaceCard,
                        fallbackBorder = BorderStroke(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    stageAccent.copy(alpha = 0.55f),
                                    stageSecondary.copy(alpha = 0.40f)
                                )
                            )
                        ),
                        accentColor = stageAccent,
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .testTag("mimic_hero_stage_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Top status + Home visibility switch (cleanly separated)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    MimicRarityBadge(
                                        rarity = previewedMimic.rarity,
                                        isArabic = isArabic,
                                        bodyFont = bodyFont
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isPreviewEquipped) aura.accentEmeraldSoft else aura.surfaceSubtle,
                                        border = BorderStroke(
                                            width = 0.75.dp,
                                            color = if (isPreviewEquipped) aura.accentEmerald.copy(alpha = 0.45f) else aura.borderSubtle
                                        )
                                    ) {
                                        Text(
                                            text = when {
                                                isPreviewEquipped -> if (isArabic) "مجهّز على الرئيسية" else "Active on Home"
                                                isPreviewUnlocked -> if (isArabic) "معاينة" else "Preview"
                                                else -> if (isArabic) "مقفل" else "Locked"
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = if (isPreviewEquipped) aura.accentEmerald else aura.textSecondary
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        streakViewModel.setHomeMimicEnabled(!isMimicVisible, isArabic = isArabic)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isMimicVisible) aura.accentEmeraldSoft else aura.surfaceSubtle,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isMimicVisible) aura.accentEmerald.copy(alpha = 0.6f) else aura.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("mimic_visibility_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMimicVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (isArabic) "إظهار أو إخفاء المجسم" else "Toggle Mimic visibility",
                                            tint = if (isMimicVisible) aura.accentEmerald else aura.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isMimicVisible) {
                                                if (isArabic) "مفعّل" else "Shown"
                                            } else {
                                                if (isArabic) "مخفي" else "Hidden"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = bodyFont,
                                                color = if (isMimicVisible) aura.accentEmerald else aura.textSecondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Title + Description (full width, never crowded)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isArabic) previewedMimic.displayNameAr else previewedMimic.displayNameEn,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) previewedMimic.subtitleAr else previewedMimic.subtitleEn,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    ),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Unobstructed 60 FPS OLED Canvas Stage (ZERO overlaid badges)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(228.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clipToBounds()
                                    .background(Color(0xFF000000))
                                    .border(
                                        width = 1.25.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                stageAccent.copy(alpha = 0.65f),
                                                stageSecondary.copy(alpha = 0.45f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .pointerInput(previewedMimic) {
                                        detectTapGestures { offset ->
                                            val w = size.width.coerceAtLeast(1).toFloat()
                                            val h = size.height.coerceAtLeast(1).toFloat()
                                            tapNormalizedPoint = Offset(
                                                ((offset.x / w) - 0.5f) * 2f,
                                                ((offset.y / h) - 0.5f) * 2f
                                            )
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            scope.launch {
                                                tapImpulseAnim.snapTo(1f)
                                                tapImpulseAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                                                )
                                            }
                                        }
                                    }
                                    .testTag("mimic_live_canvas_stage"),
                                contentAlignment = Alignment.Center
                            ) {
                                HomeMimicLiveCanvasPreview(
                                    mimicItem = previewedMimic,
                                    streakDays = stageStreakDays,
                                    dailyProgress = uiState.dailyProgress,
                                    isPlayerActive = isPlayerActive,
                                    tapImpulse = tapImpulseAnim.value,
                                    tapNormalizedPoint = tapNormalizedPoint,
                                    isCompact = false,
                                    modifier = Modifier
                                        .size(204.dp)
                                        .clipToBounds()
                                )
                            }

                            // Dedicated Mode Switcher + Thaw Status cleanly BELOW canvas (no overlay!)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(aura.surfaceSubtle)
                                        .border(1.dp, aura.borderMuted, RoundedCornerShape(14.dp))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MimicStageModeOption(
                                        label = if (isArabic) "تفاعل مباشر (${uiState.streakDays}d)" else "Live (${uiState.streakDays}d)",
                                        selected = !previewUnfrozen,
                                        accentColor = stageAccent,
                                        bodyFont = bodyFont,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            previewUnfrozen = false
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MimicStageModeOption(
                                        label = if (isArabic) "معاينة 60d الكاملة" else "60d Full Preview",
                                        selected = previewUnfrozen,
                                        accentColor = stageAccent,
                                        bodyFont = bodyFont,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            previewUnfrozen = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mimic_preview_mode_chip")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatMimicThawBadge(
                                            streakDays = stageStreakDays,
                                            thawProgress = thawState.thawProgress,
                                            isArabic = isArabic
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = stageAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "المس المجسم للتفاعل" else "Tap stage to pulse",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textTertiary,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = aura.borderMuted)

                            // Cumulative 0 -> 60 Day Thaw Progress Bar
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) "مؤشر الذوبان التراكمي" else "Freeze-Thaw Progression",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    )
                                    Text(
                                        text = "${uiState.streakDays.coerceIn(0, MIMIC_MAX_THAW_STREAK_DAYS)} / $MIMIC_MAX_THAW_STREAK_DAYS ${if (isArabic) "يوم" else "days"}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { realThawState.thawProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = stageAccent,
                                    trackColor = aura.progressTrack,
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            // 3-Column Bento Metrics Strip (Vertical layout inside tiles prevents horizontal overflow)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MimicMetricBentoTile(
                                    icon = Icons.Default.LocalFireDepartment,
                                    valueText = "${uiState.streakDays}",
                                    labelText = if (isArabic) "أيام السلسلة" else "Day Streak",
                                    tint = aura.accentEmerald,
                                    bodyFont = bodyFont,
                                    modifier = Modifier.weight(1f)
                                )
                                MimicMetricBentoTile(
                                    icon = Icons.Default.Shield,
                                    valueText = "${uiState.shieldsCount}",
                                    labelText = if (isArabic) "الدروع" else "Shields",
                                    tint = aura.accentCyan,
                                    bodyFont = bodyFont,
                                    modifier = Modifier.weight(1f)
                                )
                                MimicMetricBentoTile(
                                    icon = Icons.Default.VpnKey,
                                    valueText = "${forgeState.flameShieldsCount}",
                                    labelText = if (isArabic) "دروع اللهب" else "Flame Labs",
                                    tint = aura.accentGold,
                                    bodyFont = bodyFont,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenFlameShieldLabs()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Direct CTA when previewing a different or hidden Mimic
                            AnimatedVisibility(
                                visible = !isPreviewEquipped,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                val previewTierName = if (isArabic) previewCostTier.nameAr else previewCostTier.nameEn
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isPreviewUnlocked) {
                                            streakViewModel.equipHomeMimic(previewedMimic, isArabic = isArabic)
                                            streakViewModel.setHomeMimicEnabled(true, isArabic = isArabic)
                                            showFeedback(
                                                if (isArabic) "تم تجهيز ${previewedMimic.displayNameAr}"
                                                else "Equipped ${previewedMimic.displayNameEn}"
                                            )
                                        } else {
                                            val ok = streakViewModel.purchaseHomeMimic(previewedMimic, isArabic = isArabic)
                                            showFeedback(
                                                if (ok) {
                                                    if (isArabic) "تم فتح وتجهيز ${previewedMimic.displayNameAr}"
                                                    else "Unlocked & equipped ${previewedMimic.displayNameEn}"
                                                } else {
                                                    if (isArabic) "تحتاج ${previewedMimic.shieldsCost} درع و ${previewedMimic.costAmount} $previewTierName"
                                                    else "Requires ${previewedMimic.shieldsCost} Shields & ${previewedMimic.costAmount} $previewTierName"
                                                }
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isPreviewUnlocked -> aura.accentEmerald
                                            canAffordPreview -> aura.accentGold
                                            else -> aura.surfaceSubtle
                                        },
                                        contentColor = when {
                                            isPreviewUnlocked -> aura.primaryCtaContent
                                            canAffordPreview -> Color(0xFF07090D)
                                            else -> aura.textSecondary
                                        }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isPreviewUnlocked -> Icons.Default.AutoAwesome
                                            canAffordPreview -> Icons.Default.VpnKey
                                            else -> Icons.Default.Lock
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            isPreviewUnlocked -> if (isArabic) "تجهيز هذا المجسم للرئيسية" else "Equip This Mimic to Home"
                                            canAffordPreview -> if (isArabic) "فتح وتجهيز الآن" else "Unlock & Equip Now"
                                            else -> if (isArabic) "يتطلب ${previewedMimic.shieldsCost} درع + ${previewedMimic.costAmount} $previewTierName"
                                            else "Needs ${previewedMimic.shieldsCost} Shields + ${previewedMimic.costAmount} $previewTierName"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = bodyFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Unified Collection Header & Filter Chips (Eliminates duplicate horizontal + vertical catalog)
                item(key = "collection_header_and_filters") {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isArabic) "معرض مجسمات الـ Mimic" else "Mimic Collection",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            )
                            Text(
                                text = if (isArabic) {
                                    "عاين أي مجسم في المسرح العلوي أو جهّزه مباشرة على الشاشة الرئيسية"
                                } else {
                                    "Inspect any centerpiece on the live stage above or equip it to Home"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    fontSize = 12.5.sp
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MimicFilterCategory.entries.forEach { category ->
                                val isSelected = selectedFilter == category
                                val count = when (category) {
                                    MimicFilterCategory.ALL -> HomeMimicItem.entries.size
                                    MimicFilterCategory.UNLOCKED -> unlockedCount
                                    MimicFilterCategory.LOCKED -> lockedCount
                                }
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = category
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) aura.accentEmeraldSoft else aura.surfaceSubtle,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) aura.accentEmerald.copy(alpha = 0.65f) else aura.borderSubtle
                                    ),
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) category.labelAr else category.labelEn,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = bodyFont,
                                                color = if (isSelected) aura.accentEmerald else aura.textPrimary,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                fontSize = 12.5.sp
                                            ),
                                            maxLines = 1
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected) aura.accentEmerald.copy(alpha = 0.2f) else aura.surfaceCard
                                        ) {
                                            Text(
                                                text = "$count",
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = bodyFont,
                                                    color = if (isSelected) aura.accentEmerald else aura.textSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Empty state if filter yields 0 items (e.g., all unlocked!)
                if (filteredMimics.isEmpty()) {
                    item(key = "empty_filter_state") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = aura.surfaceCard,
                            border = BorderStroke(1.dp, aura.borderSubtle),
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = aura.accentEmerald,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (isArabic) "جميع المجسمات مفتوحة لديك!" else "All Mimics Unlocked!",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isArabic) {
                                        "لقد حصلت على كل مجسمات الشعلة المتاحة."
                                    } else {
                                        "You already own every Mimic centerpiece in the sanctuary."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textSecondary
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 4. Clean Non-Overlapping Collection Cards
                items(filteredMimics, key = { "catalog_${it.id}" }) { mimic ->
                    val isEquipped = isMimicVisible && equippedMimic == mimic
                    val isBeingPreviewed = previewedMimic == mimic
                    val isPurchased = mimic.isUnlockedByDefault || purchasedMimicIds.contains(mimic.id)
                    val isUnlocked = isPurchased || isPremiumActivated
                    val primary = Color(mimic.primaryAccentHex)
                    val secondary = Color(mimic.secondaryAccentHex)
                    val costTier = mimic.costTier ?: ForgeKeyTier.SILVER
                    val availableKeys = forgeState.getKeyCount(costTier)
                    val canAffordShields = uiState.shieldsCount >= mimic.shieldsCost
                    val canAffordKeys = availableKeys >= mimic.costAmount
                    val canAfford = isUnlocked || (canAffordShields && canAffordKeys)
                    val tierName = if (isArabic) costTier.nameAr else costTier.nameEn

                    GlassSurface(
                        defaultRadiusDp = 22f,
                        fallbackColor = aura.surfaceCard,
                        fallbackBorder = BorderStroke(
                            width = when {
                                isEquipped -> 1.6.dp
                                isBeingPreviewed -> 1.35.dp
                                else -> 1.dp
                            },
                            brush = Brush.linearGradient(
                                when {
                                    isEquipped || isBeingPreviewed -> listOf(primary, secondary)
                                    else -> listOf(aura.borderSubtle, primary.copy(alpha = 0.25f))
                                }
                            )
                        ),
                        accentColor = primary,
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .testTag("mimic_catalog_card_${mimic.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Clipped circular OLED medallion
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(CircleShape)
                                        .clipToBounds()
                                        .background(Color(0xFF000000))
                                        .border(
                                            width = if (isEquipped || isBeingPreviewed) 1.4.dp else 1.dp,
                                            color = primary.copy(alpha = if (isEquipped || isBeingPreviewed) 0.85f else 0.35f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HomeMimicLiveCanvasPreview(
                                        mimicItem = mimic,
                                        streakDays = MIMIC_MAX_THAW_STREAK_DAYS,
                                        dailyProgress = uiState.dailyProgress,
                                        isPlayerActive = isPlayerActive,
                                        isCompact = true,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clipToBounds()
                                    )
                                }

                                // Cleanly stacked Title -> Badges -> Subtitle -> Cost (zero horizontal crowding)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) mimic.displayNameAr else mimic.displayNameEn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MimicRarityBadge(
                                            rarity = mimic.rarity,
                                            isArabic = isArabic,
                                            bodyFont = bodyFont
                                        )
                                        if (isEquipped) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = aura.accentEmeraldSoft,
                                                border = BorderStroke(0.75.dp, aura.accentEmerald.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    text = if (isArabic) "نشط حالياً" else "Active",
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = bodyFont,
                                                        color = aura.accentEmerald,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.5.sp
                                                    ),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (isArabic) mimic.subtitleAr else mimic.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (!isUnlocked) {
                                        Text(
                                            text = if (isArabic) {
                                                "التكلفة: ${mimic.shieldsCost} درع + ${mimic.costAmount} × $tierName"
                                            } else {
                                                "Cost: ${mimic.shieldsCost} Shields + ${mimic.costAmount} × $tierName"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                color = if (canAfford) aura.accentEmerald else aura.accentGold,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Clean two-button action bar (Preview on stage + Equip/Unlock)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        previewedMimic = mimic
                                        scope.launch {
                                            listState.animateScrollToItem(0)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isBeingPreviewed) primary else aura.borderSubtle
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CenterFocusStrong,
                                        contentDescription = if (isArabic) "معاينة" else "Inspect",
                                        tint = if (isBeingPreviewed) primary else aura.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBeingPreviewed) {
                                            if (isArabic) "يُعرض الآن" else "On Stage"
                                        } else {
                                            if (isArabic) "معاينة" else "Inspect"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = if (isBeingPreviewed) primary else aura.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        previewedMimic = mimic
                                        if (isUnlocked) {
                                            streakViewModel.equipHomeMimic(mimic, isArabic = isArabic)
                                            streakViewModel.setHomeMimicEnabled(true, isArabic = isArabic)
                                            showFeedback(
                                                if (isArabic) "تم تجهيز ${mimic.displayNameAr}"
                                                else "Equipped ${mimic.displayNameEn}"
                                            )
                                        } else {
                                            val ok = streakViewModel.purchaseHomeMimic(mimic, isArabic = isArabic)
                                            showFeedback(
                                                if (ok) {
                                                    if (isArabic) "تم فتح وتجهيز ${mimic.displayNameAr}"
                                                    else "Unlocked & equipped ${mimic.displayNameEn}"
                                                } else {
                                                    if (isArabic) "تحتاج ${mimic.shieldsCost} درع و ${mimic.costAmount} $tierName لفتح هذا المجسم"
                                                    else "Requires ${mimic.shieldsCost} Shields & ${mimic.costAmount} $tierName"
                                                }
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isEquipped -> aura.accentEmerald
                                            isUnlocked -> aura.surfaceSubtle
                                            canAfford -> aura.accentGold
                                            else -> aura.surfaceSubtle
                                        },
                                        contentColor = when {
                                            isEquipped -> aura.primaryCtaContent
                                            isUnlocked -> aura.textPrimary
                                            canAfford -> Color(0xFF07090D)
                                            else -> aura.textSecondary
                                        }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("mimic_action_${mimic.id}")
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isEquipped -> Icons.Default.CheckCircle
                                            isUnlocked -> Icons.Default.AutoAwesome
                                            canAfford -> Icons.Default.VpnKey
                                            else -> Icons.Default.Lock
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isEquipped -> if (isArabic) "مُجهّز ✓" else "Equipped ✓"
                                            isUnlocked -> if (isArabic) "تجهيز للرئيسية" else "Equip"
                                            canAfford -> if (isArabic) "فتح وتجهيز" else "Unlock & Equip"
                                            else -> if (isArabic) "مقفل • يتطلب موارد" else "Locked"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = bodyFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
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
    }
}

@Composable
private fun MimicSanctuaryTopBar(
    streakDays: Int,
    flameShieldsCount: Int,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onBackClick: () -> Unit,
    onLabsClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val pillBg = if (glassConfig.enabled) aura.surfaceSubtle.copy(alpha = 0.65f) else aura.iconButtonBg

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(aura.background.copy(alpha = 0.92f))
            .stableStatusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("mimic_sanctuary_back_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(pillBg)
                        .border(1.dp, aura.borderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = if (isArabic) "واحة الـ Mimic" else "Mimic Sanctuary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = aura.textPrimary,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabic) "معرض الشعلة والتفاعل الحي" else "Interactive centerpieces",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textSecondary,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onLabsClick,
                shape = CircleShape,
                color = aura.accentEmeraldSoft,
                border = BorderStroke(1.dp, aura.accentEmerald.copy(alpha = 0.45f)),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("mimic_flame_labs_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = if (isArabic) "مختبر دروع اللهب" else "Flame Shield Labs",
                        tint = aura.accentEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${streakDays}d · $flameShieldsCount",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Bold,
                            color = aura.textPrimary,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 0.75.dp,
            color = aura.borderMuted,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun MimicSanctuaryBottomRoadmapBar(
    unlockedLevel: Int,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onOpenRoadmap: () -> Unit
) {
    val aura = MaterialTheme.aura

    Surface(
        color = aura.bottomBarBg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(thickness = 0.75.dp, color = aura.borderMuted)
            Button(
                onClick = onOpenRoadmap,
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.accentEmerald,
                    contentColor = aura.primaryCtaContent
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp)
                    .testTag("mimic_open_roadmap_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Route,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isArabic) "خريطة النقاط (XP Roadmap)" else "Open XP Roadmap",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = CircleShape,
                    color = aura.primaryCtaContent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Lv.$unlockedLevel",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = bodyFont,
                            color = aura.primaryCtaContent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MimicStageModeOption(
    label: String,
    selected: Boolean,
    accentColor: Color,
    bodyFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) aura.surfaceCard else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)) else null,
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = bodyFont,
                    color = if (selected) accentColor else aura.textSecondary,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MimicRarityBadge(
    rarity: StoreItemRarity,
    isArabic: Boolean,
    bodyFont: FontFamily
) {
    val aura = MaterialTheme.aura
    val tint = when (rarity) {
        StoreItemRarity.FREE -> aura.accentEmerald
        StoreItemRarity.COMMON -> aura.accentCyan
        StoreItemRarity.RARE -> Color(0xFF38BDF8)
        StoreItemRarity.EPIC -> aura.accentViolet
        StoreItemRarity.MYTHIC -> aura.accentGold
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.45f))
    ) {
        Text(
            text = if (isArabic) rarity.labelAr else rarity.labelEn,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = bodyFont,
                color = tint,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun MimicMetricBentoTile(
    icon: ImageVector,
    valueText: String,
    labelText: String,
    tint: Color,
    bodyFont: FontFamily,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val aura = MaterialTheme.aura
    val tileModifier = modifier.defaultMinSize(minHeight = 68.dp)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = aura.surfaceSubtle,
        border = BorderStroke(0.75.dp, aura.borderSubtle),
        modifier = if (onClick != null) {
            tileModifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
        } else {
            tileModifier
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1
                )
            }
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = bodyFont,
                    color = aura.textSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
