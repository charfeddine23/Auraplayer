package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

    var previewUnfrozen by remember { mutableStateOf(false) }
    var tapNormalizedPoint by remember { mutableStateOf(Offset.Zero) }
    val tapImpulseAnim = remember { Animatable(0f) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val stageStreakDays = if (previewUnfrozen) MIMIC_MAX_THAW_STREAK_DAYS else uiState.streakDays
    val thawState = rememberMimicThawState(stageStreakDays)

    val unlockedMimics = remember(purchasedMimicIds, isPremiumActivated) {
        HomeMimicItem.entries.filter { item ->
            item.isUnlockedByDefault || isPremiumActivated || purchasedMimicIds.contains(item.id)
        }
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2600L)
            statusMessage = null
        }
    }

    BackHandler {
        onBack()
    }

    val activeAccent = Color(equippedMimic.primaryAccentHex)
    val activeSecondary = Color(equippedMimic.secondaryAccentHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("mimic_sanctuary_screen")
    ) {
        if (aura.isDark || glassConfig.enabled) {
            AuraAtmosphericLayer()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .stableStatusBarsPadding()
        ) {
            // Top Bar (matching 20.dp gutter and 48.dp touch targets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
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
                            .testTag("mimic_sanctuary_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = aura.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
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
                            text = if (isArabic) {
                                "مجسمات الشعلة التفاعلية وحالة الذوبان"
                            } else {
                                "Interactive centerpieces & freeze-thaw engine"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Flame Shield Labs quick pill
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenFlameShieldLabs()
                    },
                    shape = CircleShape,
                    color = if (glassConfig.enabled) Color.Transparent else aura.accentEmeraldSoft,
                    border = BorderStroke(1.dp, aura.accentEmerald.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("mimic_flame_labs_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = if (isArabic) "مختبر دروع اللهب" else "Flame Shield Labs",
                            tint = aura.accentEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.streakDays}d · ${forgeState.flameShieldsCount}",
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

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 4.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Live Interactive Hero Mimic Stage
                item(key = "hero_mimic_stage") {
                    GlassSurface(
                        defaultRadiusDp = 26f,
                        fallbackColor = aura.surfaceCard,
                        fallbackBorder = BorderStroke(
                            width = 1.3.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    activeAccent.copy(alpha = 0.65f),
                                    activeSecondary.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        accentColor = activeAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mimic_hero_stage_card")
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
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) equippedMimic.displayNameAr else equippedMimic.displayNameEn,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = bodyFont,
                                                color = aura.textPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.5.sp
                                            ),
                                            modifier = Modifier.weight(1f, fill = false),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        MimicRarityBadge(
                                            rarity = equippedMimic.rarity,
                                            isArabic = isArabic,
                                            bodyFont = bodyFont
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isArabic) equippedMimic.subtitleAr else equippedMimic.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontSize = 11.5.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
                                        if (isMimicVisible) aura.accentEmerald.copy(alpha = 0.65f) else aura.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("mimic_visibility_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMimicVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (isArabic) "إظهار أو إخفاء المجسم" else "Toggle Mimic visibility",
                                            tint = if (isMimicVisible) aura.accentEmerald else aura.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isMimicVisible) {
                                                if (isArabic) "مفعّل" else "Active"
                                            } else {
                                                if (isArabic) "مخفي" else "Hidden"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                color = if (isMimicVisible) aura.accentEmerald else aura.textSecondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }

                            // Interactive 60 FPS OLED Black Canvas Stage
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(238.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFF000000))
                                    .border(
                                        width = 1.25.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                activeAccent.copy(alpha = 0.65f),
                                                activeSecondary.copy(alpha = 0.50f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .pointerInput(equippedMimic) {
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
                                    mimicItem = equippedMimic,
                                    streakDays = stageStreakDays,
                                    dailyProgress = uiState.dailyProgress,
                                    isPlayerActive = isPlayerActive,
                                    tapImpulse = tapImpulseAnim.value,
                                    tapNormalizedPoint = tapNormalizedPoint,
                                    isCompact = false,
                                    modifier = Modifier.size(214.dp)
                                )

                                // Top-start Thaw Badge
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xC2070B14),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = formatMimicThawBadge(
                                            streakDays = stageStreakDays,
                                            thawProgress = thawState.thawProgress,
                                            isArabic = isArabic
                                        ),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = bodyFont,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    )
                                }

                                // Top-end Mode Switcher (Live Streak vs 60d Unfrozen Preview)
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        previewUnfrozen = !previewUnfrozen
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xC2070B14),
                                    border = BorderStroke(
                                        0.9.dp,
                                        if (previewUnfrozen) activeAccent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                                        .testTag("mimic_preview_mode_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (previewUnfrozen) activeAccent else Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (previewUnfrozen) {
                                                if (isArabic) "معاينة 60d" else "60d Preview"
                                            } else {
                                                if (isArabic) "تفاعل مباشر" else "Live Streak"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = bodyFont,
                                                color = if (previewUnfrozen) activeAccent else Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }

                                // Subtle bottom tap hint
                                Text(
                                    text = if (isArabic) "المس المجسم للتفاعل • 60 FPS" else "Tap to pulse • 60 FPS",
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 8.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = bodyFont,
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = 10.sp
                                    )
                                )
                            }

                            // 0 -> 60 Day Freeze-Thaw Progress Bar
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) "مؤشر الذوبان التراكمي" else "Cumulative Freeze-Thaw Progress",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        )
                                    )
                                    Text(
                                        text = "${uiState.streakDays.coerceIn(0, MIMIC_MAX_THAW_STREAK_DAYS)} / $MIMIC_MAX_THAW_STREAK_DAYS ${if (isArabic) "يوم" else "days"}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = bodyFont,
                                            color = activeAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { thawState.thawProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = activeAccent,
                                    trackColor = aura.progressTrack
                                )
                            }

                            // Quick Stats Strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MimicStatMiniChip(
                                    icon = Icons.Default.LocalFireDepartment,
                                    label = if (isArabic) "${uiState.streakDays} يوم" else "${uiState.streakDays}d Streak",
                                    tint = aura.accentEmerald,
                                    bodyFont = bodyFont,
                                    modifier = Modifier.weight(1f)
                                )
                                MimicStatMiniChip(
                                    icon = Icons.Default.Shield,
                                    label = if (isArabic) "${uiState.shieldsCount} درع" else "${uiState.shieldsCount} Shields",
                                    tint = aura.accentCyan,
                                    bodyFont = bodyFont,
                                    modifier = Modifier.weight(1f)
                                )
                                MimicStatMiniChip(
                                    icon = Icons.Default.VpnKey,
                                    label = if (isArabic) "${forgeState.flameShieldsCount} لهب" else "${forgeState.flameShieldsCount} Flame",
                                    tint = aura.accentGold,
                                    bodyFont = bodyFont,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenFlameShieldLabs() }
                                )
                            }
                        }
                    }
                }

                // 2. Quick Switcher Deck (Unlocked Mimics)
                if (unlockedMimics.isNotEmpty()) {
                    item(key = "quick_switcher_deck") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "التبديل السريع (${unlockedMimics.size})" else "Quick Switcher (${unlockedMimics.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                )
                                Text(
                                    text = if (isArabic) "المجسمات المفتوحة" else "Unlocked items",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(unlockedMimics, key = { "quick_${it.id}" }) { item ->
                                    val isQuickEquipped = isMimicVisible && equippedMimic == item
                                    val primary = Color(item.primaryAccentHex)
                                    val secondary = Color(item.secondaryAccentHex)

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isQuickEquipped) Color(0xFF050811) else Color(0xFF03050A),
                                        border = BorderStroke(
                                            width = if (isQuickEquipped) 1.7.dp else 1.dp,
                                            brush = Brush.linearGradient(
                                                if (isQuickEquipped) listOf(primary, secondary)
                                                else listOf(Color.White.copy(alpha = 0.16f), primary.copy(alpha = 0.3f))
                                            )
                                        ),
                                        modifier = Modifier
                                            .width(134.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                streakViewModel.equipHomeMimic(item, isArabic = isArabic)
                                                streakViewModel.setHomeMimicEnabled(true, isArabic = isArabic)
                                            }
                                            .testTag("mimic_quick_deck_${item.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(78.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF000000))
                                                    .border(
                                                        0.9.dp,
                                                        primary.copy(alpha = if (isQuickEquipped) 0.7f else 0.28f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                HomeMimicLiveCanvasPreview(
                                                    mimicItem = item,
                                                    streakDays = MIMIC_MAX_THAW_STREAK_DAYS,
                                                    dailyProgress = uiState.dailyProgress,
                                                    isPlayerActive = isPlayerActive,
                                                    isCompact = true,
                                                    modifier = Modifier.size(74.dp)
                                                )
                                            }

                                            Text(
                                                text = if (isArabic) item.displayNameAr else item.displayNameEn,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = bodyFont,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = if (isQuickEquipped) {
                                                    if (isArabic) "مُجهّز ✓" else "Equipped ✓"
                                                } else {
                                                    if (isArabic) "تجهيز" else "Equip"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = bodyFont,
                                                    color = if (isQuickEquipped) primary else Color.White.copy(alpha = 0.78f),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Full Mimic Collection Catalog Header
                item(key = "catalog_header") {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isArabic) "معرض مجسمات الـ Mimic" else "All Mimic Centerpieces",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = bodyFont,
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        )
                        Text(
                            text = if (isArabic) {
                                "اختر المجسم الرئيسي أو افتح مجسمات جديدة عبر الدروع والمفاتيح"
                            } else {
                                "Equip an unlocked centerpiece or unlock new ones with Shields & Forge Keys"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                // 4. All 12 Mimic Items
                items(HomeMimicItem.entries, key = { "catalog_${it.id}" }) { mimic ->
                    val isEquipped = isMimicVisible && equippedMimic == mimic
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
                            width = if (isEquipped) 1.6.dp else 1.dp,
                            brush = Brush.linearGradient(
                                if (isEquipped) listOf(primary, secondary)
                                else listOf(aura.borderSubtle, primary.copy(alpha = 0.25f))
                            )
                        ),
                        accentColor = primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mimic_catalog_card_${mimic.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF000000))
                                        .border(
                                            1.dp,
                                            primary.copy(alpha = if (isEquipped) 0.8f else 0.35f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HomeMimicLiveCanvasPreview(
                                        mimicItem = mimic,
                                        streakDays = MIMIC_MAX_THAW_STREAK_DAYS,
                                        dailyProgress = uiState.dailyProgress,
                                        isPlayerActive = isPlayerActive,
                                        isCompact = true,
                                        modifier = Modifier.size(66.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) mimic.displayNameAr else mimic.displayNameEn,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = bodyFont,
                                                color = aura.textPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp
                                            ),
                                            modifier = Modifier.weight(1f, fill = false),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        MimicRarityBadge(
                                            rarity = mimic.rarity,
                                            isArabic = isArabic,
                                            bodyFont = bodyFont
                                        )
                                    }

                                    Text(
                                        text = if (isArabic) mimic.subtitleAr else mimic.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontSize = 11.5.sp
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
                                                color = if (canAfford) aura.accentEmerald else aura.textTertiary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (isUnlocked) {
                                        streakViewModel.equipHomeMimic(mimic, isArabic = isArabic)
                                        streakViewModel.setHomeMimicEnabled(true, isArabic = isArabic)
                                        statusMessage = if (isArabic) {
                                            "تم تجهيز ${mimic.displayNameAr}"
                                        } else {
                                            "Equipped ${mimic.displayNameEn}"
                                        }
                                    } else {
                                        val ok = streakViewModel.purchaseHomeMimic(mimic, isArabic = isArabic)
                                        statusMessage = if (ok) {
                                            if (isArabic) {
                                                "تم فتح وتجهيز ${mimic.displayNameAr}"
                                            } else {
                                                "Unlocked & equipped ${mimic.displayNameEn}"
                                            }
                                        } else {
                                            if (isArabic) {
                                                "تحتاج ${mimic.shieldsCost} درع و ${mimic.costAmount} $tierName لفتح هذا المجسم"
                                            } else {
                                                "Requires ${mimic.shieldsCost} Shields & ${mimic.costAmount} $tierName"
                                            }
                                        }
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
                                        isEquipped -> Color.White
                                        isUnlocked -> aura.textPrimary
                                        canAfford -> Color(0xFF07090D)
                                        else -> aura.textSecondary
                                    }
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        isEquipped -> if (isArabic) "مُجهّز ونشط حالياً ✓" else "Equipped & Active ✓"
                                        isUnlocked -> if (isArabic) "تجهيز المجسم" else "Equip Centerpiece"
                                        canAfford -> if (isArabic) "فتح وتجهيز الآن" else "Unlock & Equip"
                                        else -> if (isArabic) "يتطلب دروع ومفاتيح" else "Locked • Needs Resources"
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
        }

        // Transient feedback banner
        if (statusMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .stableStatusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 68.dp)
                    .glassContainer(
                        defaultRadiusDp = 14f,
                        fallbackBg = aura.dialogBg,
                        fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
                        useBackdropCapture = true
                    )
            ) {
                Text(
                    text = statusMessage!!,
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

        // Bottom CTA Bar leading into XP Roadmap
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            aura.background.copy(alpha = 0.88f),
                            aura.background
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenRoadmap()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.accentEmerald,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(54.dp)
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
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Lv.${xpState.unlockedLevel}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = bodyFont,
                            color = Color.White,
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
private fun MimicRarityBadge(
    rarity: StoreItemRarity,
    isArabic: Boolean,
    bodyFont: androidx.compose.ui.text.font.FontFamily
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
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = bodyFont,
                color = tint,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun MimicStatMiniChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bodyFont: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = aura.surfaceSubtle,
        border = BorderStroke(0.75.dp, aura.borderSubtle),
        modifier = modifier.defaultMinSize(minHeight = 42.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = bodyFont,
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
