package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CyberAvatarConfig
import com.example.data.model.LocalAudioTrack
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.preferences.VideoProgressInfo
import com.example.data.util.LocalMediaScanner
import com.example.ui.components.CyberAvatarPortraitCanvas
import com.example.ui.components.allCatalogMediaItems
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.viewmodel.StreakUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal enum class HomeFilterTab(
    val labelEn: String,
    val labelAr: String
) {
    RECENTLY("Recently", "حديثاً"),
    TODAY("Today", "اليوم"),
    UPCOMING("Upcoming", "القادمة"),
    LATER("Later", "المكافآت")
}

internal data class HomeTaskCardModel(
    val id: String,
    val badgeText: String,
    val title: String,
    val progress: Float,
    val gradientStart: Color,
    val gradientEnd: Color,
    val testTag: String? = null,
    val onClick: () -> Unit
)

internal data class HomeActivityMenuAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

internal data class HomeActivityRowModel(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val testTag: String? = null,
    val onClick: () -> Unit,
    val menuActions: List<HomeActivityMenuAction>
)

@Composable
internal fun HomeTopBar(
    isArabic: Boolean,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onTuneClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val menuWrapperMod = Modifier.size(48.dp)
        Box(
            modifier = menuWrapperMod
                .clip(CircleShape)
                .then(
                    if (glassConfig.enabled) {
                        Modifier.background(aura.surfaceSubtle.copy(alpha = 0.45f))
                    } else {
                        Modifier
                    }
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMenuClick()
                }
                .testTag("home_menu_button"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val strokePx = 2.4.dp.toPx()
                drawLine(
                    color = aura.textPrimary,
                    start = Offset(x = 1.dp.toPx(), y = size.height * 0.34f),
                    end = Offset(x = size.width - 1.dp.toPx(), y = size.height * 0.34f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = aura.textPrimary,
                    start = Offset(x = 1.dp.toPx(), y = size.height * 0.66f),
                    end = Offset(x = size.width * 0.62f, y = size.height * 0.66f),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSearchClick()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = if (isArabic) "بحث" else "Search",
                    tint = aura.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTuneClick()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_tune_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = if (isArabic) "الإعدادات" else "Settings",
                    tint = aura.textPrimary,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }
}

@Composable
internal fun HomeGreetingHeader(
    displayName: String,
    cyberAvatarConfig: CyberAvatarConfig,
    isArabic: Boolean,
    bodyFont: FontFamily,
    onAvatarClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val deepIndigo = if (aura.isDark) Color(0xFF4235B5) else Color(0xFF2D248A)
    val equippedAvatar = cyberAvatarConfig.equippedAvatar

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAvatarClick()
            }
            .padding(vertical = 4.dp)
            .testTag("home_greeting_header"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(deepIndigo),
            contentAlignment = Alignment.Center
        ) {
            if (equippedAvatar != null) {
                CyberAvatarPortraitCanvas(
                    avatar = equippedAvatar,
                    modifier = Modifier.fillMaxSize(),
                    isCompact = true,
                    showAuraFrame = cyberAvatarConfig.isAuraFrameEnabled
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = displayName,
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            val greetingAnnotated = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = aura.textPrimary
                    )
                ) {
                    append(if (isArabic) "أهلاً، " else "Hi, ")
                }
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.ExtraBold,
                        color = aura.textPrimary
                    )
                ) {
                    append(displayName)
                }
            }

            Text(
                text = greetingAnnotated,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = bodyFont,
                    fontSize = 21.sp,
                    lineHeight = 26.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (isArabic) "مرحباً بعودتك" else "Welcome back",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = bodyFont,
                    color = aura.textSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun HomeFeaturedTaskCard(
    card: HomeTaskCardModel,
    isArabic: Boolean,
    bodyFont: FontFamily
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "home_card_scale"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = card.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "home_card_progress"
    )
    val pct = (card.progress.coerceIn(0f, 1f) * 100f).toInt()
    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .width(178.dp)
            .height(216.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(card.gradientStart, card.gradientEnd),
                    start = Offset(0f, 0f),
                    end = Offset(480f, 560f)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    card.onClick()
                }
            )
            .then(if (card.testTag != null) Modifier.testTag(card.testTag) else Modifier)
    ) {
        // Subtle geometric circles/arcs echoing the clean editorial card artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringColor = Color.White.copy(alpha = 0.08f)
            val accentRingColor = Color.White.copy(alpha = 0.14f)

            // Large sweeping arc bottom-left
            drawCircle(
                color = ringColor,
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.08f, size.height * 0.92f),
                style = Stroke(width = 24.dp.toPx())
            )
            // Small floating ring top-left
            drawCircle(
                color = accentRingColor,
                radius = 9.dp.toPx(),
                center = Offset(size.width * 0.19f, size.height * 0.25f),
                style = Stroke(width = 3.dp.toPx())
            )
            // Medium floating ring mid-right
            drawCircle(
                color = accentRingColor,
                radius = 15.dp.toPx(),
                center = Offset(size.width * 0.80f, size.height * 0.58f),
                style = Stroke(width = 4.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top-right translucent pill badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.52f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = card.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = bodyFont,
                            color = Color.White.copy(alpha = 0.94f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }

            // Center title
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = bodyFont,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.5.sp,
                    lineHeight = 23.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Bottom progress block
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "التقدم" else "Progress",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = bodyFont,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp
                        )
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedProgress.coerceAtLeast(0.04f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
internal fun HomeActivityRowCard(
    item: HomeActivityRowModel,
    bodyFont: FontFamily,
    isArabic: Boolean
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }

    val deepIndigo = if (aura.isDark) Color(0xFF4235B5) else Color(0xFF2D248A)
    val cardBg = if (aura.isDark) aura.surfaceCard else Color(0xFFF1F4FA)
    val cornerRadius = 22f
    val baseModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 76.dp)
        .then(if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier)

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    item.onClick()
                }
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(deepIndigo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textSecondary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showMenu = true
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = if (isArabic) "خيارات" else "More options",
                        tint = aura.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = aura.dialogBg
                ) {
                    item.menuActions.forEach { action ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = aura.accentViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenu = false
                                action.onClick()
                            }
                        )
                    }
                }
            }
        }
    }

    if (glassConfig.enabled) {
        GlassSurface(
            defaultRadiusDp = cornerRadius,
            minGlassRadiusDp = 16f,
            maxGlassRadiusDp = 28f,
            fallbackColor = cardBg,
            fallbackBorder = BorderStroke(1.dp, aura.borderSubtle),
            accentColor = aura.accentViolet,
            modifier = baseModifier
        ) {
            rowContent()
        }
    } else {
        Surface(
            shape = RoundedCornerShape(cornerRadius.dp),
            color = cardBg,
            border = if (aura.isDark) BorderStroke(1.dp, aura.borderSubtle) else null,
            modifier = baseModifier
        ) {
            rowContent()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeQuickMenuSheet(
    isArabic: Boolean,
    bodyFont: FontFamily,
    onDismiss: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenFlameShieldLabs: () -> Unit,
    onOpenShieldFarming: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    val aura = MaterialTheme.aura
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val shortcuts = listOf(
        Triple(Icons.Rounded.Lock, if (isArabic) "الخزنة السرية والمتجر" else "Secret Vault & Store", onOpenVault),
        Triple(Icons.Rounded.LocalFireDepartment, if (isArabic) "مختبر درع اللهب" else "Flame Shield Labs", onOpenFlameShieldLabs),
        Triple(Icons.Rounded.Shield, if (isArabic) "توليد الدروع الذكي" else "Smart Shield Farming", onOpenShieldFarming),
        Triple(Icons.Rounded.BarChart, if (isArabic) "الإحصائيات والتقارير" else "Statistics & Analytics", onOpenStatistics),
        Triple(Icons.Rounded.CheckCircle, if (isArabic) "خريطة المستويات (XP)" else "XP Roadmap & Levels", onOpenRoadmap),
        Triple(Icons.Rounded.Settings, if (isArabic) "إعدادات التطبيق" else "System Settings", onOpenSystemSettings)
    )

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        accentColor = aura.accentViolet,
        modifier = Modifier.testTag("home_quick_menu_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "الوصول السريع" else "Quick Navigation",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            shortcuts.forEach { (icon, label, action) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = aura.surfaceSubtle,
                    border = BorderStroke(1.dp, aura.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onDismiss()
                            action()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2D248A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = aura.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeSearchSheet(
    isArabic: Boolean,
    bodyFont: FontFamily,
    audioTracks: List<LocalAudioTrack>,
    onDismiss: () -> Unit,
    onPlayMedia: (MediaItem) -> Unit,
    onPlayAudioTrack: (LocalAudioTrack) -> Unit
) {
    val context = LocalContext.current
    val aura = MaterialTheme.aura
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var deviceVideos by remember { mutableStateOf<List<LocalDeviceVideo>>(emptyList()) }

    LaunchedEffect(Unit) {
        if (LocalMediaScanner.hasStorageOrVideoPermission(context)) {
            deviceVideos = withContext(Dispatchers.IO) {
                LocalMediaScanner.scanDeviceVideos(context)
            }
        }
    }

    val catalogVideos = remember { allCatalogMediaItems() }
    val trimmed = query.trim().lowercase(Locale.getDefault())

    val filteredDeviceVideos = remember(deviceVideos, trimmed) {
        if (trimmed.isEmpty()) deviceVideos.take(6)
        else deviceVideos.filter { it.title.lowercase(Locale.getDefault()).contains(trimmed) }.take(8)
    }

    val filteredAudio = remember(audioTracks, trimmed) {
        if (trimmed.isEmpty()) audioTracks.take(5)
        else audioTracks.filter {
            it.title.lowercase(Locale.getDefault()).contains(trimmed) ||
                it.artist.lowercase(Locale.getDefault()).contains(trimmed)
        }.take(8)
    }

    val filteredCatalog = remember(catalogVideos, trimmed) {
        if (trimmed.isEmpty()) emptyList()
        else catalogVideos.filter {
            it.title.lowercase(Locale.getDefault()).contains(trimmed) ||
                (it.titleArabic?.lowercase(Locale.getDefault())?.contains(trimmed) == true)
        }.take(6)
    }

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        accentColor = aura.accentViolet,
        modifier = Modifier.testTag("home_search_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "ابحث في الفيديوهات والصوتيات" else "Search Videos & Audio",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isArabic) "اكتب اسم الفيديو أو المقطع الصوتي..." else "Search videos, tracks, or artists...",
                        fontFamily = bodyFont
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isArabic) "مسح" else "Clear"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = aura.accentViolet,
                    unfocusedBorderColor = aura.borderSubtle,
                    focusedTextColor = aura.textPrimary,
                    unfocusedTextColor = aura.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredDeviceVideos, key = { "dev_${it.id}" }) { vid ->
                    SearchResultRow(
                        icon = Icons.Rounded.PlayArrow,
                        title = vid.title,
                        subtitle = "${vid.durationText} • ${vid.folderName}",
                        bodyFont = bodyFont,
                        onClick = {
                            onDismiss()
                            onPlayMedia(vid.toSearchMediaItem())
                        }
                    )
                }

                items(filteredAudio, key = { "aud_${it.id}" }) { track ->
                    SearchResultRow(
                        icon = Icons.Rounded.MusicNote,
                        title = track.title,
                        subtitle = track.artist,
                        bodyFont = bodyFont,
                        onClick = {
                            onDismiss()
                            onPlayAudioTrack(track)
                        }
                    )
                }

                items(filteredCatalog, key = { "cat_${it.id}" }) { media ->
                    SearchResultRow(
                        icon = Icons.Rounded.PlayArrow,
                        title = if (isArabic && !media.titleArabic.isNullOrBlank()) media.titleArabic else media.title,
                        subtitle = media.seasonsOrDuration,
                        bodyFont = bodyFont,
                        onClick = {
                            onDismiss()
                            onPlayMedia(media)
                        }
                    )
                }

                if (filteredDeviceVideos.isEmpty() && filteredAudio.isEmpty() && filteredCatalog.isEmpty()) {
                    item {
                        Text(
                            text = if (isArabic) "لا توجد نتائج مطابقة." else "No matching videos or audio tracks.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary
                            ),
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    bodyFont: FontFamily,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = aura.surfaceSubtle,
        border = BorderStroke(1.dp, aura.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2D248A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DailyGoalBreakdownSheet(
    uiState: StreakUiState,
    isArabic: Boolean,
    bodyFont: FontFamily,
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
                            imageVector = if (uiState.isGoalCompletedToday) Icons.Rounded.CheckCircle else Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isArabic) "الهدف اليومي" else "Daily Goal",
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
                                if (isArabic) "حافظ على سلسلتك اليومية بتحقيق أحد الشرطين يومياً:" else "Keep your daily Streak by achieving either condition daily:"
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
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            DailyGoalConditionCard(
                icon = Icons.Rounded.PlayArrow,
                title = if (isArabic) "مشاهدة لمدة 5 دقائق" else "Watch for 5 minutes",
                progressText = String.format(Locale.US, "%02d:%02d / 05:00", watchMin, watchSec),
                progress = uiState.watchProgress,
                isCompleted = uiState.isWatchGoalCompleted,
                accentColor = if (uiState.isWatchGoalCompleted) aura.accentEmerald else aura.accentCyan,
                isArabic = isArabic,
                bodyFont = bodyFont
            )

            DailyGoalConditionCard(
                icon = Icons.Rounded.Headphones,
                title = if (isArabic) "أو الاستماع إلى الأغاني لمدة 60 دقيقة" else "Or listen to songs for 60 minutes",
                progressText = String.format(Locale.US, "%02d:%02d / 60:00", listenMin, listenSec),
                progress = uiState.listenProgress,
                isCompleted = uiState.isListenGoalCompleted,
                accentColor = if (uiState.isListenGoalCompleted) aura.accentEmerald else aura.accentViolet,
                isArabic = isArabic,
                bodyFont = bodyFont
            )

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
                        "ملاحظة: يكفي إتمام شرط واحد فقط منهما لإضافة يوم جديد إلى عداد السلسلة."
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
    icon: ImageVector,
    title: String,
    progressText: String,
    progress: Float,
    isCompleted: Boolean,
    accentColor: Color,
    isArabic: Boolean,
    bodyFont: FontFamily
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
                            imageVector = if (isCompleted) Icons.Rounded.Check else icon,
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
                    text = if (isArabic) {
                        if (isCompleted) "مكتمل ✓" else progressText
                    } else {
                        if (isCompleted) "Done ✓" else progressText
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

internal fun formatHistoryTimestamp(timestampMs: Long, isArabic: Boolean): String {
    if (timestampMs <= 0L) return if (isArabic) "اليوم" else "Today"
    val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
    val formatter = SimpleDateFormat("dd MMMM yyyy", locale)
    return formatter.format(Date(timestampMs))
}

internal fun VideoProgressInfo.toResumableMediaItem(): MediaItem {
    return MediaItem(
        id = id,
        title = title,
        titleArabic = title,
        posterRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        backdropRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        uriString = uriString,
        initialSeekPositionMs = positionMs.takeIf { it > 0L },
        progress = progress
    )
}

private fun LocalDeviceVideo.toSearchMediaItem(): MediaItem {
    return MediaItem(
        id = id,
        title = title,
        titleArabic = title,
        subtitleBadge = "OFFLINE MEDIA",
        episodesFreeBadge = resolutionText,
        year = "Local",
        seasonsOrDuration = durationText,
        maturityRating = "All",
        qualityTag = resolutionText,
        genresText = "Local Storage • $sizeText",
        description = "Offline video file ready for playback.",
        posterRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        backdropRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        uriString = uriString
    )
}
