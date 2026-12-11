package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding

/**
 * Unified Obsidian + Champagne-Gold cinema header palette matching WatchScreen's top banner
 * pixel-for-pixel across Home, Watch, Listen, and My Space.
 */
@Immutable
data class AuraUnifiedHeaderPalette(
    val isDark: Boolean,
    val bgBase: Color,
    val warmGlowColor: Color,
    val tabStripBg: Color,
    val tabStripHairline: Color,
    val activePillTop: Color,
    val activePillBottom: Color,
    val activePillBorder: Color,
    val activeTabText: Color,
    val inactiveTabText: Color,
    val brandGoldLight: Color,
    val brandGoldDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentAmber: Color,
    val textMuted: Color = textSecondary,
    val cardBorder: Color = tabStripHairline,
    val badgeBorder: Color = activePillBorder,
    val progressTrack: Color = tabStripHairline,
    val progressFill: Color = activeTabText,
    val surfaceCard: Color = tabStripBg,
    val surfaceElevated: Color = tabStripBg
)

@Composable
fun rememberAuraUnifiedHeaderPalette(): AuraUnifiedHeaderPalette {
    val aura = MaterialTheme.aura
    return remember(aura.isDark) {
        if (aura.isDark) {
            AuraUnifiedHeaderPalette(
                isDark = true,
                bgBase = Color(0xFF0E0C0B),
                warmGlowColor = Color(0x42C86A22),
                tabStripBg = Color(0xFF171513),
                tabStripHairline = Color(0x16FFFFFF),
                activePillTop = Color(0xFF3E372F),
                activePillBottom = Color(0xFF26221D),
                activePillBorder = Color(0xFF6E6152),
                activeTabText = Color(0xFFF6F2EB),
                inactiveTabText = Color(0xFF9C9389),
                brandGoldLight = Color(0xFFE7CA98),
                brandGoldDark = Color(0xFF9B7440),
                textPrimary = Color(0xFFF4F0EA),
                textSecondary = Color(0xFFA8A097),
                accentAmber = Color(0xFFD99F4B),
                textMuted = Color(0xFF7D756D),
                cardBorder = Color(0x22FFFFFF),
                badgeBorder = Color(0xFF6B635B),
                progressTrack = Color(0x4DFFFFFF),
                progressFill = Color(0xFFF8F4EE),
                surfaceCard = Color(0xFF171513),
                surfaceElevated = Color(0xFF1E1B18)
            )
        } else {
            AuraUnifiedHeaderPalette(
                isDark = false,
                bgBase = Color(0xFFF8F5F0),
                warmGlowColor = Color(0x26D6964E),
                tabStripBg = Color(0xFFEFEAE2),
                tabStripHairline = Color(0x14000000),
                activePillTop = Color(0xFF3A3229),
                activePillBottom = Color(0xFF231E18),
                activePillBorder = Color(0xFF6A5B49),
                activeTabText = Color(0xFFFAF6F0),
                inactiveTabText = Color(0xFF6D655C),
                brandGoldLight = Color(0xFFD1A463),
                brandGoldDark = Color(0xFF8A6230),
                textPrimary = Color(0xFF181512),
                textSecondary = Color(0xFF5D564E),
                accentAmber = Color(0xFFB57722),
                textMuted = Color(0xFF857D74),
                cardBorder = Color(0x1A000000),
                badgeBorder = Color(0xFF998F84),
                progressTrack = Color(0x336A5B49),
                progressFill = Color(0xFFB57722),
                surfaceCard = Color(0xFFFFFFFF),
                surfaceElevated = Color(0xFFFFFFFF)
            )
        }
    }
}

enum class AuraBrandEmblemKind {
    HOME,
    LISTEN,
    MY_SPACE
}

@Immutable
data class AuraUnifiedTabItem(
    val id: String,
    val label: String,
    val activeLabel: String = label,
    val isSelected: Boolean = false,
    val leadingIcon: ImageVector? = null,
    val leadingIconTint: Color? = null,
    val testTag: String? = null,
    val onClick: () -> Unit
)

@Composable
fun AuraUnifiedTopBanner(
    palette: AuraUnifiedHeaderPalette,
    emblemKind: AuraBrandEmblemKind,
    brandTitle: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = palette.bgBase,
    trailingActions: @Composable RowScope.() -> Unit
) {
    val brandFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
            .stableStatusBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            AuraBrandMetallicEmblem(
                kind = emblemKind,
                palette = palette
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = brandTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = brandFont,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    letterSpacing = if (isArabic) 0.sp else (-0.3).sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            content = trailingActions
        )
    }
}

@Composable
fun AuraUnifiedHairlineTabStrip(
    palette: AuraUnifiedHeaderPalette,
    tabs: List<AuraUnifiedTabItem>,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    stripColor: Color = palette.tabStripBg
) {
    val haptic = LocalHapticFeedback.current
    val tabFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(stripColor)
    ) {
        HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab.isSelected
                val displayLabel = if (isSelected) tab.activeLabel else tab.label
                val itemModifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    .clip(RoundedCornerShape(50))
                    .then(
                        if (isSelected) {
                            Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(palette.activePillTop, palette.activePillBottom)
                                    )
                                )
                                .border(0.9.dp, palette.activePillBorder, RoundedCornerShape(50))
                        } else {
                            Modifier
                        }
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tab.onClick()
                    }
                    .padding(horizontal = 11.dp, vertical = 7.dp)
                    .let { mod ->
                        if (tab.testTag != null) mod.testTag(tab.testTag) else mod
                    }

                Box(
                    modifier = itemModifier,
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (tab.leadingIcon != null) {
                            Icon(
                                imageVector = tab.leadingIcon,
                                contentDescription = null,
                                tint = tab.leadingIconTint ?: if (isSelected) palette.brandGoldLight else palette.accentAmber,
                                modifier = Modifier.size(13.5.dp)
                            )
                        }
                        Text(
                            text = displayLabel,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = tabFont,
                                color = if (isSelected) palette.activeTabText else palette.inactiveTabText,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = if (isSelected) 11.5.sp else 12.sp,
                                letterSpacing = if (isSelected && !isArabic) 0.45.sp else 0.sp
                            )
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
    }
}

@Composable
fun AuraBrandMetallicEmblem(
    kind: AuraBrandEmblemKind,
    palette: AuraUnifiedHeaderPalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val goldBrush = Brush.linearGradient(
                colors = listOf(palette.brandGoldLight, palette.brandGoldDark),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
            val cutoutColor = palette.bgBase.copy(alpha = 0.80f)

            // Soft champagne-gold ambient halo behind logo matching WatchBrandPlayEmblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.brandGoldLight.copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.50f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.50f, h * 0.50f)
            )

            when (kind) {
                AuraBrandEmblemKind.HOME -> {
                    // Chamfered diamond prism outer shell with inner Aura pulse-wave cutout
                    val outer = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.88f, h * 0.50f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(w * 0.12f, h * 0.50f)
                        close()
                    }
                    drawPath(
                        path = outer,
                        brush = goldBrush,
                        style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(path = outer, brush = goldBrush)

                    val pulse = Path().apply {
                        moveTo(w * 0.25f, h * 0.52f)
                        lineTo(w * 0.38f, h * 0.52f)
                        lineTo(w * 0.45f, h * 0.35f)
                        lineTo(w * 0.54f, h * 0.65f)
                        lineTo(w * 0.62f, h * 0.46f)
                        lineTo(w * 0.75f, h * 0.46f)
                    }
                    drawPath(
                        path = pulse,
                        color = cutoutColor,
                        style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                AuraBrandEmblemKind.LISTEN -> {
                    // Chamfered octagonal audio crest with 3 precision equalizer bars cutout
                    val outer = Path().apply {
                        moveTo(w * 0.33f, h * 0.13f)
                        lineTo(w * 0.67f, h * 0.13f)
                        lineTo(w * 0.87f, h * 0.33f)
                        lineTo(w * 0.87f, h * 0.67f)
                        lineTo(w * 0.67f, h * 0.87f)
                        lineTo(w * 0.33f, h * 0.87f)
                        lineTo(w * 0.13f, h * 0.67f)
                        lineTo(w * 0.13f, h * 0.33f)
                        close()
                    }
                    drawPath(
                        path = outer,
                        brush = goldBrush,
                        style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(path = outer, brush = goldBrush)

                    // Left bar
                    drawLine(
                        color = cutoutColor,
                        start = Offset(w * 0.34f, h * 0.41f),
                        end = Offset(w * 0.34f, h * 0.59f),
                        strokeWidth = w * 0.095f,
                        cap = StrokeCap.Round
                    )
                    // Center taller bar
                    drawLine(
                        color = cutoutColor,
                        start = Offset(w * 0.50f, h * 0.30f),
                        end = Offset(w * 0.50f, h * 0.70f),
                        strokeWidth = w * 0.095f,
                        cap = StrokeCap.Round
                    )
                    // Right bar
                    drawLine(
                        color = cutoutColor,
                        start = Offset(w * 0.66f, h * 0.38f),
                        end = Offset(w * 0.66f, h * 0.62f),
                        strokeWidth = w * 0.095f,
                        cap = StrokeCap.Round
                    )
                }

                AuraBrandEmblemKind.MY_SPACE -> {
                    // Chamfered 6-point hexagonal sanctuary shield with inner jewel diamond cutout
                    val outer = Path().apply {
                        moveTo(w * 0.50f, h * 0.11f)
                        lineTo(w * 0.85f, h * 0.30f)
                        lineTo(w * 0.85f, h * 0.70f)
                        lineTo(w * 0.50f, h * 0.89f)
                        lineTo(w * 0.15f, h * 0.70f)
                        lineTo(w * 0.15f, h * 0.30f)
                        close()
                    }
                    drawPath(
                        path = outer,
                        brush = goldBrush,
                        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(path = outer, brush = goldBrush)

                    val jewel = Path().apply {
                        moveTo(w * 0.50f, h * 0.30f)
                        lineTo(w * 0.66f, h * 0.50f)
                        lineTo(w * 0.50f, h * 0.70f)
                        lineTo(w * 0.34f, h * 0.50f)
                        close()
                    }
                    drawPath(path = jewel, color = cutoutColor)
                }
            }
        }
    }
}

/**
 * Editorial section header matching Watch's RECENTLY ADDED / CONTINUE WATCHING row style.
 */
@Composable
fun WatchEditorialSectionHeader(
    title: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val palette = rememberAuraUnifiedHeaderPalette()
    val sectionFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isArabic) title else title.uppercase(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = sectionFont,
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = if (isArabic) 0.sp else 0.75.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionLabel,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onActionClick()
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = sectionFont,
                    color = palette.accentAmber,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                )
            )
        }
    }
}

/**
 * Outlined 0.8dp micro-badge matching Watch's compact metadata tag pill.
 */
@Composable
fun WatchEditorialMicroBadge(
    text: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    val palette = rememberAuraUnifiedHeaderPalette()
    val font = if (isArabic && !text.any { it.isDigit() }) CairoFontFamily else PlusJakartaSansFontFamily
    Box(
        modifier = modifier
            .border(
                width = 0.8.dp,
                color = if (accent) palette.accentAmber.copy(alpha = 0.65f) else palette.badgeBorder,
                shape = RoundedCornerShape(3.dp)
            )
            .padding(horizontal = 5.dp, vertical = 1.5.dp)
    ) {
        Text(
            text = text,
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = font,
                color = if (accent) palette.accentAmber else palette.textSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

/**
 * Sleek 3dp ivory/amber progress hairline matching Watch's Continue Watching card indicator.
 */
@Composable
fun WatchEditorialProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    heightDp: Float = 3f
) {
    val palette = rememberAuraUnifiedHeaderPalette()
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(CircleShape)
            .background(palette.progressTrack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceAtLeast(0.04f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(palette.progressFill)
        )
    }
}

/**
 * Minimal Obsidian + Champagne-Gold empty state matching Watch's clean showcase cards.
 */
@Composable
fun WatchEditorialEmptyCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null
) {
    val palette = rememberAuraUnifiedHeaderPalette()
    val font = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceCard,
        border = BorderStroke(0.8.dp, palette.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(palette.accentAmber.copy(alpha = if (palette.isDark) 0.14f else 0.10f))
                    .border(0.8.dp, palette.activePillBorder.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accentAmber,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = font,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = font,
                    color = palette.textSecondary,
                    fontSize = 12.5.sp
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (!primaryActionLabel.isNullOrBlank() && onPrimaryAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPrimaryAction()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentAmber,
                        contentColor = Color(0xFF14110E)
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text(
                        text = primaryActionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

