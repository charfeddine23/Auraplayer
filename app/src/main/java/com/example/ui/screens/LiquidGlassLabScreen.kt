package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidGlassBackdropHolder
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassBackdrop
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.aura
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.resolvedCornerDp
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import java.util.Locale
import kotlin.math.roundToInt

private data class OpticsShowcaseCard(
    val titleEn: String,
    val titleAr: String,
    val colors: List<Color>,
    val tag: String
)

private enum class LabControlsTab { ALL, OPTICS, SURFACE }

private data class GlassLabPreset(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val accentColor: Color,
    val apply: (LiquidGlassConfig) -> LiquidGlassConfig
)

@Composable
fun LiquidGlassLabScreen(
    streakViewModel: StreakViewModel,
    isArabic: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val config by streakViewModel.liquidGlassConfig.collectAsState()

    var selectedTab by remember { mutableStateOf(LabControlsTab.ALL) }
    var lensOffsetX by remember { mutableFloatStateOf(0f) }
    var lensOffsetY by remember { mutableFloatStateOf(0f) }

    val backdropLayer = rememberGraphicsLayer()
    var stageOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    BackHandler {
        onBack()
    }

    val previewConfig = remember(config) {
        // Always preview live AGSL shader optics inside the Studio stage
        config.copy(enabled = true)
    }

    val presets = remember(aura) {
        listOf(
            GlassLabPreset(
                id = "default",
                labelEn = "Balanced",
                labelAr = "متوازن",
                accentColor = aura.accentCyan,
                apply = { current -> LiquidGlassConfig.defaults(enabled = current.enabled) }
            ),
            GlassLabPreset(
                id = "crystal",
                labelEn = "Clear Crystal",
                labelAr = "كريستال نقي",
                accentColor = Color(0xFF38BDF8),
                apply = { current ->
                    current.copy(
                        cornerRadiusDp = 24f,
                        blurIntensityDp = 10f,
                        refractionPx = 32f,
                        specularRim = 0.85f,
                        tintScrim = 0.12f,
                        accentGlow = 0.32f,
                        edgeFalloff = 0.24f,
                        lensZoom = 1.06f,
                        refractionCurve = 2.4f,
                        dispersion = 0.06f
                    )
                }
            ),
            GlassLabPreset(
                id = "thick_lens",
                labelEn = "Thick Lens",
                labelAr = "عدسة سميكة",
                accentColor = aura.accentEmerald,
                apply = { current ->
                    current.copy(
                        cornerRadiusDp = 28f,
                        blurIntensityDp = 16f,
                        refractionPx = 46f,
                        specularRim = 0.78f,
                        tintScrim = 0.18f,
                        accentGlow = 0.42f,
                        edgeFalloff = 0.44f,
                        lensZoom = 1.12f,
                        refractionCurve = 1.7f,
                        dispersion = 0.12f
                    )
                }
            ),
            GlassLabPreset(
                id = "prism",
                labelEn = "Prism RGB",
                labelAr = "منشور لوني",
                accentColor = Color(0xFFFB7185),
                apply = { current ->
                    current.copy(
                        cornerRadiusDp = 26f,
                        blurIntensityDp = 12f,
                        refractionPx = 42f,
                        specularRim = 0.90f,
                        tintScrim = 0.16f,
                        accentGlow = 0.60f,
                        edgeFalloff = 0.36f,
                        lensZoom = 1.08f,
                        refractionCurve = 2.0f,
                        dispersion = 0.24f
                    )
                }
            ),
            GlassLabPreset(
                id = "frosted",
                labelEn = "Soft Frost",
                labelAr = "ضبابي ناعم",
                accentColor = aura.accentViolet,
                apply = { current ->
                    current.copy(
                        cornerRadiusDp = 20f,
                        blurIntensityDp = 26f,
                        refractionPx = 18f,
                        specularRim = 0.56f,
                        tintScrim = 0.32f,
                        accentGlow = 0.28f,
                        edgeFalloff = 0.28f,
                        lensZoom = 1.02f,
                        refractionCurve = 2.6f,
                        dispersion = 0.04f
                    )
                }
            )
        )
    }

    val showcaseCards = remember {
        listOf(
            OpticsShowcaseCard(
                titleEn = "Prismatic Spectrum",
                titleAr = "طيف التشتت اللوني",
                colors = listOf(Color(0xFF00F2FE), Color(0xFFFF007F), Color(0xFFFFB703)),
                tag = "RGB PRISM"
            ),
            OpticsShowcaseCard(
                titleEn = "Bioluminescent Reef",
                titleAr = "موجة الشعاب المضيئة",
                colors = listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF818CF8)),
                tag = "CURVE BEND"
            ),
            OpticsShowcaseCard(
                titleEn = "Solar Flare Horizon",
                titleAr = "أفق التوهج الشمسي",
                colors = listOf(Color(0xFFFF6B35), Color(0xFFEC4899), Color(0xFF7C3AED)),
                tag = "LENS ZOOM"
            ),
            OpticsShowcaseCard(
                titleEn = "Emerald Matrix",
                titleAr = "مصفوفة الزمرد",
                colors = listOf(Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFF3B82F6)),
                tag = "SDF EDGE"
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .clickable(enabled = false) {}
            .testTag("liquid_glass_lab_screen")
    ) {
        AuraAtmosphericLayer()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // 1. Clean Top Header Bar (Back + Title + Quick Reset + Apply App-Wide Switch)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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
                            .clip(CircleShape)
                            .liquidGlassSurface(
                                config = config,
                                isCircle = true,
                                useBackdropCapture = false
                            )
                            .then(
                                if (!config.enabled) {
                                    Modifier
                                        .background(aura.iconButtonBg)
                                        .border(0.9.dp, aura.borderSubtle, CircleShape)
                                } else Modifier
                            )
                            .testTag("liquid_glass_lab_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = aura.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Liquid Glass Lab (AGSL)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (isArabic) "معاينة وتعديل فوري دون حجب الشاشة" else "Live split studio • 60–90 FPS AGSL"
                            } else {
                                if (isArabic) "استوديو الزجاج المباشر (أندرويد < 13)" else "Live Glass Studio (Compatibility)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.accentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = aura.accentFlame.copy(alpha = 0.14f),
                    border = BorderStroke(0.9.dp, aura.accentFlame.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            lensOffsetX = 0f
                            lensOffsetY = 0f
                            streakViewModel.resetLiquidGlassOpticsToDefaults()
                        }
                        .testTag("optics_reset_defaults_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = if (isArabic) "إعادة تعيين" else "Reset",
                            tint = aura.accentFlame,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isArabic) "افتراضي" else "Reset",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = aura.accentFlame,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // 2. App-Wide Toggle Card
            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                GlassSurface(
                    defaultRadiusDp = 18f,
                    fallbackColor = aura.surfaceCard,
                    fallbackBorder = BorderStroke(
                        1.dp,
                        if (config.enabled) aura.accentCyan.copy(alpha = 0.72f) else aura.borderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                streakViewModel.setLiquidGlassEnabled(!config.enabled)
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BlurOn,
                                contentDescription = null,
                                tint = if (config.enabled) aura.accentCyan else aura.textSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "تفعيل الزجاج على كامل التطبيق" else "Apply Liquid Glass App-Wide",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                )
                                Text(
                                    text = if (config.enabled) {
                                        if (isArabic) "مفعّل الآن • كل التطبيق زجاجي بالكامل" else "Active • Entire app is live glass"
                                    } else {
                                        if (isArabic) "اضبط الشفافية بالأسفل ثم فعّله هنا" else "Tune optics below, toggle on when ready"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (config.enabled) aura.accentCyan else aura.textSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                streakViewModel.setLiquidGlassEnabled(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = aura.accentCyan,
                                uncheckedThumbColor = aura.textSecondary,
                                uncheckedTrackColor = aura.surfaceSubtle
                            ),
                            modifier = Modifier.testTag("lab_global_glass_switch")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Pinned Live AGSL Optical Stage (ALWAYS visible while adjusting controls underneath!)
            val stageRadiusDp = config.resolvedCornerDp(22f, minDp = 14f, maxDp = 30f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(stageRadiusDp.dp))
                    .border(1.dp, aura.borderSubtle, RoundedCornerShape(stageRadiusDp.dp))
                    .onGloballyPositioned { coords ->
                        stageOriginInRoot = coords.positionInRoot()
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            backdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdropLayer)
                        }
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(showcaseCards) { idx, card ->
                            OpticsShowcaseBackdropCard(card = card, index = idx, isArabic = isArabic)
                        }
                    }
                }

                val stageBackdropHolder = remember(backdropLayer, stageOriginInRoot) {
                    LiquidGlassBackdropHolder(layer = backdropLayer, originInRoot = stageOriginInRoot)
                }
                CompositionLocalProvider(LocalLiquidGlassBackdrop provides stageBackdropHolder) {
                    LiquidGlassBackdropSurface(
                        config = previewConfig,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(lensOffsetX.roundToInt(), lensOffsetY.roundToInt()) }
                            .widthIn(max = 310.dp)
                            .fillMaxWidth(0.84f)
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    lensOffsetX = (lensOffsetX + dragAmount.x).coerceIn(-90f, 90f)
                                    lensOffsetY = (lensOffsetY + dragAmount.y).coerceIn(-46f, 46f)
                                }
                            }
                            .testTag("agsl_floating_lens_preview")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = aura.accentCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "عدسة المعاينة الحية (اسحب)" else "Live AGSL Lens (Drag)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (isArabic) "مرّر الخلفية" else "Swipe BG",
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OpticsMiniBadge(
                                    label = "Falloff ${(config.edgeFalloff * 100f).roundToInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                                OpticsMiniBadge(
                                    label = "Zoom ${String.format(Locale.US, "%.2fx", config.lensZoom)}",
                                    modifier = Modifier.weight(1f)
                                )
                                OpticsMiniBadge(
                                    label = "Curve ${String.format(Locale.US, "%.1f", config.refractionCurve)}",
                                    modifier = Modifier.weight(1f)
                                )
                                OpticsMiniBadge(
                                    label = "RGB ${(config.dispersion * 100f).roundToInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Quick Presets Strip + Filter Tabs
            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                presets.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = preset.accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(0.9.dp, preset.accentColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                streakViewModel.updateLiquidGlassConfig(preset.apply)
                            }
                            .testTag("glass_preset_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) preset.labelAr else preset.labelEn,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (!aura.isDark && preset.accentColor == Color.White) aura.textPrimary else preset.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    LabControlsTab.ALL to (if (isArabic) "الكل (10)" else "All (10)"),
                    LabControlsTab.OPTICS to (if (isArabic) "البصريات (4)" else "Optics (4)"),
                    LabControlsTab.SURFACE to (if (isArabic) "السطح (6)" else "Surface (6)")
                ).forEach { (tab, label) ->
                    val selected = selectedTab == tab
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) aura.accentCyan.copy(alpha = 0.22f) else aura.surfaceCard.copy(alpha = maxOf(aura.surfaceCard.alpha, 0.95f)),
                        border = BorderStroke(
                            1.dp,
                            if (selected) aura.accentCyan else aura.borderMuted
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTab = tab
                            }
                            .testTag("lab_tab_${tab.name.lowercase(Locale.US)}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) aura.accentCyan else aura.textSecondary,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Real-Time Sliders Area directly beneath preview (zero modal popup blocking)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == LabControlsTab.ALL || selectedTab == LabControlsTab.OPTICS) {
                    item(key = "section_optics") {
                        GlassSurface(
                            defaultRadiusDp = 18f,
                            fallbackColor = aura.surfaceCard,
                            fallbackBorder = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.42f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "عناصر الانكسار البصري (AGSL Uniforms)" else "OPTICAL REFRACTION CONTROLS",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = aura.accentCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    )
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Edge Falloff (تدرج الحافة)" else "Edge Falloff",
                                    uniformName = "uEdgeFalloff",
                                    valueText = "${(config.edgeFalloff * 100f).roundToInt()}%",
                                    value = config.edgeFalloff,
                                    valueRange = 0.10f..0.60f,
                                    stepAmount = 0.02f,
                                    accentColor = aura.accentCyan,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(edgeFalloff = v) }
                                    },
                                    sliderTag = "slider_edge_falloff"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Lens Magnification (تكبير العدسة)" else "Lens Magnification",
                                    uniformName = "uLensZoom",
                                    valueText = String.format(Locale.US, "%.2fx", config.lensZoom),
                                    value = config.lensZoom,
                                    valueRange = 0.90f..1.15f,
                                    stepAmount = 0.01f,
                                    accentColor = aura.accentEmerald,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(lensZoom = v) }
                                    },
                                    sliderTag = "slider_lens_zoom"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Refraction Curve (منحنى الانكسار)" else "Refraction Curve",
                                    uniformName = "uRefractionCurve",
                                    valueText = String.format(Locale.US, "%.1f", config.refractionCurve),
                                    value = config.refractionCurve,
                                    valueRange = 1.0f..4.0f,
                                    stepAmount = 0.1f,
                                    accentColor = aura.accentViolet,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(refractionCurve = v) }
                                    },
                                    sliderTag = "slider_refraction_curve"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Chromatic Dispersion (التشتت اللوني)" else "Chromatic Dispersion",
                                    uniformName = "uDispersion",
                                    valueText = "${(config.dispersion * 100f).roundToInt()}%",
                                    value = config.dispersion,
                                    valueRange = 0.00f..0.30f,
                                    stepAmount = 0.01f,
                                    accentColor = Color(0xFFFB7185),
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(dispersion = v) }
                                    },
                                    sliderTag = "slider_chromatic_dispersion"
                                )
                            }
                        }
                    }
                }

                if (selectedTab == LabControlsTab.ALL || selectedTab == LabControlsTab.SURFACE) {
                    item(key = "section_surface") {
                        GlassSurface(
                            defaultRadiusDp = 18f,
                            fallbackColor = aura.surfaceCard,
                            fallbackBorder = BorderStroke(0.9.dp, aura.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "ضوابط الزجاج والتوهج الأساسية" else "SURFACE & SHADER CONTROLS",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = aura.textSecondary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Corner Radius (استدارة الزوايا)" else "Corner Radius",
                                    uniformName = "uCornerRadius",
                                    valueText = "${config.cornerRadiusDp.roundToInt()}dp",
                                    value = config.cornerRadiusDp,
                                    valueRange = 8f..48f,
                                    stepAmount = 2f,
                                    accentColor = aura.accentCyan,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(cornerRadiusDp = v) }
                                    },
                                    sliderTag = "slider_corner_radius"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Blur Intensity (شدة التمويه)" else "Blur Intensity",
                                    uniformName = "blurEffect",
                                    valueText = "${config.blurIntensityDp.roundToInt()}dp",
                                    value = config.blurIntensityDp,
                                    valueRange = 0f..36f,
                                    stepAmount = 2f,
                                    accentColor = aura.accentCyan,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(blurIntensityDp = v) }
                                    },
                                    sliderTag = "slider_blur_intensity"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "AGSL Refraction (قوة الانكسار)" else "AGSL Refraction",
                                    uniformName = "uRefraction",
                                    valueText = "${config.refractionPx.roundToInt()}px",
                                    value = config.refractionPx,
                                    valueRange = 0f..64f,
                                    stepAmount = 2f,
                                    accentColor = aura.accentViolet,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(refractionPx = v) }
                                    },
                                    sliderTag = "slider_agsl_refraction"
                                )

                                HorizontalDivider(thickness = 0.6.dp, color = aura.borderMuted)

                                OpticControlSliderRow(
                                    title = if (isArabic) "Specular Rim (بريق الحافة)" else "Specular Rim",
                                    uniformName = "uSpecularRim",
                                    valueText = "${(config.specularRim * 100f).roundToInt()}%",
                                    value = config.specularRim,
                                    valueRange = 0f..1f,
                                    stepAmount = 0.05f,
                                    accentColor = Color.White,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(specularRim = v) }
                                    },
                                    sliderTag = "slider_specular_rim"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Tint Scrim (تعتيم الزجاج)" else "Tint Scrim",
                                    uniformName = "uTintScrim",
                                    valueText = "${(config.tintScrim * 100f).roundToInt()}%",
                                    value = config.tintScrim,
                                    valueRange = 0f..0.70f,
                                    stepAmount = 0.04f,
                                    accentColor = aura.textSecondary,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(tintScrim = v) }
                                    },
                                    sliderTag = "slider_tint_scrim"
                                )

                                OpticControlSliderRow(
                                    title = if (isArabic) "Accent Glow (توهج الألوان)" else "Accent Glow",
                                    uniformName = "uAccentGlow",
                                    valueText = "${(config.accentGlow * 100f).roundToInt()}%",
                                    value = config.accentGlow,
                                    valueRange = 0f..1f,
                                    stepAmount = 0.05f,
                                    accentColor = aura.accentGold,
                                    onValueChange = { v ->
                                        streakViewModel.updateLiquidGlassConfig { it.copy(accentGlow = v) }
                                    },
                                    sliderTag = "slider_accent_glow"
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
}

@Composable
private fun OpticsMiniBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.34f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OpticsShowcaseBackdropCard(
    card: OpticsShowcaseCard,
    index: Int,
    isArabic: Boolean
) {
    val gradient = remember(card.colors) {
        Brush.linearGradient(card.colors)
    }
    Box(
        modifier = Modifier
            .width(230.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0E1320))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = gradient, alpha = 0.38f)
            drawCircle(
                color = card.colors[0],
                radius = size.height * 0.44f,
                center = Offset(size.width * 0.18f, size.height * 0.30f),
                alpha = 0.76f
            )
            drawCircle(
                color = card.colors[1],
                radius = size.height * 0.40f,
                center = Offset(size.width * 0.56f, size.height * 0.72f),
                alpha = 0.78f
            )
            drawCircle(
                color = card.colors[2],
                radius = size.height * 0.36f,
                center = Offset(size.width * 0.88f, size.height * 0.28f),
                alpha = 0.80f
            )
            val stripeStep = 24.dp.toPx()
            var x = stripeStep
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += stripeStep
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.58f),
                radius = 20.dp.toPx(),
                center = Offset(size.width * (0.28f + (index % 3) * 0.22f), size.height * 0.5f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.48f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Text(
                    text = card.tag,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                )
            }

            Text(
                text = if (isArabic) card.titleAr else card.titleEn,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OpticControlSliderRow(
    title: String,
    uniformName: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    stepAmount: Float,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    sliderTag: String
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                )
                Text(
                    text = uniformName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = aura.textTertiary,
                        fontSize = 10.sp
                    )
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange((value - stepAmount).coerceIn(valueRange.start, valueRange.endInclusive))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(aura.surfaceSubtle)
                            .border(0.6.dp, aura.borderMuted, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = "Decrease $title",
                            tint = aura.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = valueText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (accentColor == Color.White && !aura.isDark) aura.textPrimary else accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange((value + stepAmount).coerceIn(valueRange.start, valueRange.endInclusive))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(aura.surfaceSubtle)
                            .border(0.6.dp, aura.borderMuted, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Increase $title",
                            tint = aura.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accentColor,
                inactiveTrackColor = aura.progressTrack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTag)
        )
    }
}
