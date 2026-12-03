package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.LiquidGlassBackdropHolder
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassBackdrop
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import java.util.Locale
import kotlin.math.roundToInt

private data class OpticsShowcaseCard(
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val colors: List<Color>,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassLabScreen(
    streakViewModel: StreakViewModel,
    isArabic: Boolean,
    onBack: () -> Unit,
    openControlsInitially: Boolean = true,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val config by streakViewModel.liquidGlassConfig.collectAsState()

    var showControlsSheet by remember { mutableStateOf(openControlsInitially) }
    var lensOffsetX by remember { mutableFloatStateOf(0f) }
    var lensOffsetY by remember { mutableFloatStateOf(0f) }

    val backdropLayer = rememberGraphicsLayer()
    var stageOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    BackHandler {
        if (showControlsSheet) {
            showControlsSheet = false
        } else {
            onBack()
        }
    }

    val previewConfig = remember(config) {
        // Inside the Lab preview stage, always render the active optical shader even before global toggle is turned on
        config.copy(enabled = true)
    }

    val showcaseCards = remember {
        listOf(
            OpticsShowcaseCard(
                titleEn = "Prismatic Dispersion Array",
                titleAr = "مصفوفة التشتت اللوني",
                subtitleEn = "High-contrast cyan, magenta, and amber spectrum bars to inspect R/G/B edge offset.",
                subtitleAr = "أشرطة ألوان عالية التباين لفحص تشتت RGB على الحواف المنحنية.",
                colors = listOf(Color(0xFF00F2FE), Color(0xFFFF007F), Color(0xFFFFB703)),
                tag = "RGB PRISM"
            ),
            OpticsShowcaseCard(
                titleEn = "Bioluminescent Reef Wave",
                titleAr = "موجة الشعاب المضيئة",
                subtitleEn = "Scroll beneath the lens to verify uEdgeFalloff & uRefractionCurve perimeter bending.",
                subtitleAr = "مرر البطاقات أسفل العدسة لمعاينة انحناء الحواف وتأثير التكبير.",
                colors = listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF818CF8)),
                tag = "CURVE 2.2x"
            ),
            OpticsShowcaseCard(
                titleEn = "Solar Flare Horizon",
                titleAr = "أفق التوهج الشمسي",
                subtitleEn = "Dense warm gradients test uTintScrim balance and crisp uSpecularRim Fresnel edge.",
                subtitleAr = "تدرجات دافئة لاختبار شفافية التعتيم ولمعة الحافة الفضية.",
                colors = listOf(Color(0xFFFF6B35), Color(0xFFEC4899), Color(0xFF7C3AED)),
                tag = "LENS 1.04x"
            ),
            OpticsShowcaseCard(
                titleEn = "Aurora Pulse Telemetry",
                titleAr = "شبكة أورا للقياس البصري",
                subtitleEn = "Fine geometric grid lines reveal subtle barrel/lens zoom inside the glass center.",
                subtitleAr = "خطوط هندسية دقيقة تبرز التكبير البصري في منتصف الزجاج.",
                colors = listOf(Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFF22D3EE)),
                tag = "AGSL 60-90 FPS"
            ),
            OpticsShowcaseCard(
                titleEn = "Emerald Neon Matrix",
                titleAr = "مصفوفة الزمرد النيوني",
                subtitleEn = "Check dark-to-bright transitions along rounded corner SDF boundaries.",
                subtitleAr = "اختبر انتقال الألوان الساطعة عبر الزوايا الدائرية للزجاج.",
                colors = listOf(Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFF3B82F6)),
                tag = "SDF RIM"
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
                .stableStatusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            .background(aura.iconButtonBg)
                            .border(0.9.dp, aura.borderSubtle, CircleShape)
                            .testTag("liquid_glass_lab_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = aura.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Liquid Glass Lab (AGSL)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (isArabic) "محرك AGSL RuntimeShader • انكسار حي" else "AGSL RuntimeShader • Real-time Optics"
                            } else {
                                if (isArabic) "وضع التوافق (أندرويد < 13)" else "Compatibility Glass Mode (< API 33)"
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
                    color = aura.accentCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showControlsSheet = true
                        }
                        .testTag("open_optics_controls_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = if (isArabic) "إعدادات البصريات" else "Optics Controls",
                            tint = aura.accentCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "البصريات" else "Optics",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = aura.accentCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Global App Activation Banner inside Lab
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = aura.surfaceCard,
                border = BorderStroke(1.dp, if (config.enabled) aura.accentCyan.copy(alpha = 0.7f) else aura.borderSubtle),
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
                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "تفعيل الزجاج السائل على كامل التطبيق" else "Apply Liquid Glass App-Wide",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (config.enabled) {
                                    if (isArabic) "مفعّل • كل البطاقات والأشرطة زجاجية حسب ضبطك" else "Active • All cards & bars use live optics"
                                } else {
                                    if (isArabic) "اضغط لتطبيق الإعدادات الزجاجية على التطبيق" else "Tap to transform the entire app to live glass"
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

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Optical Stage: Colorful scrolling cards recorded into backdropLayer + Draggable AGSL Glass Lens on top
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, aura.borderMuted, RoundedCornerShape(24.dp))
                    .onGloballyPositioned { coords ->
                        stageOriginInRoot = coords.positionInRoot()
                    }
            ) {
                // Recorded Scrolling Colorful Backdrop Stage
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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(showcaseCards) { idx, card ->
                            OpticsShowcaseBackdropCard(card = card, index = idx, isArabic = isArabic)
                        }
                        item {
                            Spacer(modifier = Modifier.height(120.dp))
                        }
                    }
                }

                // Floating Draggable AGSL Liquid Glass Lens refracting the scrolling cards underneath at 60-90 FPS
                val stageBackdropHolder = remember(backdropLayer, stageOriginInRoot) {
                    LiquidGlassBackdropHolder(layer = backdropLayer, originInRoot = stageOriginInRoot)
                }
                CompositionLocalProvider(LocalLiquidGlassBackdrop provides stageBackdropHolder) {
                    LiquidGlassBackdropSurface(
                        config = previewConfig,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(lensOffsetX.roundToInt(), lensOffsetY.roundToInt()) }
                            .widthIn(max = 320.dp)
                            .fillMaxWidth(0.84f)
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    lensOffsetX = (lensOffsetX + dragAmount.x).coerceIn(-120f, 120f)
                                    lensOffsetY = (lensOffsetY + dragAmount.y).coerceIn(-260f, 260f)
                                }
                            }
                            .testTag("agsl_floating_lens_preview")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "عدسة الانكسار AGSL" else "AGSL Optical Lens",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (isArabic) "اسحب للمعاينة" else "Drag Me",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Text(
                                text = if (isArabic) {
                                    "مرّر البطاقات الملونة بالأسفل لمراقبة تشتت RGB والعدسة وانحناء الحواف فوراً."
                                } else {
                                    "Scroll the colorful cards underneath to inspect live edge refraction, zoom & RGB dispersion."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    label = "Disp ${(config.dispersion * 100f).roundToInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Quick Action Bar to reopen Optics & Shader Controls sheet anytime
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showControlsSheet = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = aura.accentCyan,
                        contentColor = Color(0xFF06101B)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("open_optics_sheet_cta")
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "ضبط البصريات والشادر (Optics & Shader Controls)" else "Optics & Shader Controls",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showControlsSheet) {
            OpticsAndShaderControlsSheet(
                config = config,
                isArabic = isArabic,
                onConfigChange = { transform ->
                    streakViewModel.updateLiquidGlassConfig(transform)
                },
                onResetDefaults = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    streakViewModel.resetLiquidGlassOpticsToDefaults()
                },
                onDismiss = { showControlsSheet = false }
            )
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
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 10.sp,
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
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0E1320))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = gradient, alpha = 0.34f)
            // Bold chromatic shapes & grid lines that make lens zoom, curve, and RGB dispersion unmistakably visible
            drawCircle(
                color = card.colors[0],
                radius = size.height * 0.42f,
                center = Offset(size.width * 0.18f, size.height * 0.32f),
                alpha = 0.72f
            )
            drawCircle(
                color = card.colors[1],
                radius = size.height * 0.38f,
                center = Offset(size.width * 0.56f, size.height * 0.68f),
                alpha = 0.75f
            )
            drawCircle(
                color = card.colors[2],
                radius = size.height * 0.34f,
                center = Offset(size.width * 0.88f, size.height * 0.30f),
                alpha = 0.78f
            )
            val stripeStep = 28.dp.toPx()
            var x = stripeStep
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += stripeStep
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = 22.dp.toPx(),
                center = Offset(size.width * (0.28f + (index % 3) * 0.22f), size.height * 0.5f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f))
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

            Column {
                Text(
                    text = if (isArabic) card.titleAr else card.titleEn,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = if (isArabic) card.subtitleAr else card.subtitleEn,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpticsAndShaderControlsSheet(
    config: LiquidGlassConfig,
    isArabic: Boolean,
    onConfigChange: ((LiquidGlassConfig) -> LiquidGlassConfig) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        contentColor = aura.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sheet Header with Reset Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Optics & Shader Controls",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                    )
                    Text(
                        text = if (isArabic) "مرتبطة مباشرة بـ AGSL RuntimeShader Uniforms" else "Wired directly to AGSL RuntimeShader uniforms",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.accentCyan,
                            fontSize = 11.5.sp
                        )
                    )
                }

                TextButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.testTag("optics_reset_defaults_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = if (isArabic) "إعادة تعيين" else "Reset",
                        tint = aura.accentFlame,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "إعادة تعيين" else "Reset",
                        color = aura.accentFlame,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Section 1: 4 NEW Real-Time Optical Refraction Uniform Controls
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = aura.surfaceCard,
                border = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.42f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isArabic) "عناصر الانكسار البصري المتقدمة (AGSL Uniforms)" else "OPTICAL REFRACTION CONTROLS",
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
                        accentColor = aura.accentCyan,
                        onValueChange = { v ->
                            onConfigChange { it.copy(edgeFalloff = v) }
                        },
                        sliderTag = "slider_edge_falloff"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Lens Magnification (تكبير العدسة)" else "Lens Magnification",
                        uniformName = "uLensZoom",
                        valueText = String.format(Locale.US, "%.2fx", config.lensZoom),
                        value = config.lensZoom,
                        valueRange = 0.90f..1.15f,
                        accentColor = aura.accentEmerald,
                        onValueChange = { v ->
                            onConfigChange { it.copy(lensZoom = v) }
                        },
                        sliderTag = "slider_lens_zoom"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Refraction Curve (منحنى الانكسار)" else "Refraction Curve",
                        uniformName = "uRefractionCurve",
                        valueText = String.format(Locale.US, "%.1f", config.refractionCurve),
                        value = config.refractionCurve,
                        valueRange = 1.0f..4.0f,
                        accentColor = aura.accentViolet,
                        onValueChange = { v ->
                            onConfigChange { it.copy(refractionCurve = v) }
                        },
                        sliderTag = "slider_refraction_curve"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Chromatic Dispersion (التشتت اللوني)" else "Chromatic Dispersion",
                        uniformName = "uDispersion",
                        valueText = "${(config.dispersion * 100f).roundToInt()}%",
                        value = config.dispersion,
                        valueRange = 0.00f..0.30f,
                        accentColor = Color(0xFFFB7185),
                        onValueChange = { v ->
                            onConfigChange { it.copy(dispersion = v) }
                        },
                        sliderTag = "slider_chromatic_dispersion"
                    )
                }
            }

            // Section 2: Core Glass Surface & Shader Controls
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = aura.surfaceCard,
                border = BorderStroke(0.9.dp, aura.borderSubtle)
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
                        accentColor = aura.accentCyan,
                        onValueChange = { v ->
                            onConfigChange { it.copy(cornerRadiusDp = v) }
                        },
                        sliderTag = "slider_corner_radius"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Blur Intensity (شدة التمويه)" else "Blur Intensity",
                        uniformName = "blurEffect",
                        valueText = "${config.blurIntensityDp.roundToInt()}dp",
                        value = config.blurIntensityDp,
                        valueRange = 0f..36f,
                        accentColor = aura.accentCyan,
                        onValueChange = { v ->
                            onConfigChange { it.copy(blurIntensityDp = v) }
                        },
                        sliderTag = "slider_blur_intensity"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "AGSL Refraction (قوة الانكسار)" else "AGSL Refraction",
                        uniformName = "uRefraction",
                        valueText = "${config.refractionPx.roundToInt()}px",
                        value = config.refractionPx,
                        valueRange = 0f..64f,
                        accentColor = aura.accentViolet,
                        onValueChange = { v ->
                            onConfigChange { it.copy(refractionPx = v) }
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
                        accentColor = Color.White,
                        onValueChange = { v ->
                            onConfigChange { it.copy(specularRim = v) }
                        },
                        sliderTag = "slider_specular_rim"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Tint Scrim (تعتيم الزجاج)" else "Tint Scrim",
                        uniformName = "uTintScrim",
                        valueText = "${(config.tintScrim * 100f).roundToInt()}%",
                        value = config.tintScrim,
                        valueRange = 0f..0.70f,
                        accentColor = aura.textSecondary,
                        onValueChange = { v ->
                            onConfigChange { it.copy(tintScrim = v) }
                        },
                        sliderTag = "slider_tint_scrim"
                    )

                    OpticControlSliderRow(
                        title = if (isArabic) "Accent Glow (توهج الألوان)" else "Accent Glow",
                        uniformName = "uAccentGlow",
                        valueText = "${(config.accentGlow * 100f).roundToInt()}%",
                        value = config.accentGlow,
                        valueRange = 0f..1f,
                        accentColor = aura.accentGold,
                        onValueChange = { v ->
                            onConfigChange { it.copy(accentGlow = v) }
                        },
                        sliderTag = "slider_accent_glow"
                    )
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.accentCyan,
                    contentColor = Color(0xFF06101B)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isArabic) "معاينة وتطبيق" else "Done",
                    fontWeight = FontWeight.Bold
                )
            }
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
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    sliderTag: String
) {
    val aura = MaterialTheme.aura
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
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = valueText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (accentColor == Color.White && !aura.isDark) aura.textPrimary else accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                )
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
