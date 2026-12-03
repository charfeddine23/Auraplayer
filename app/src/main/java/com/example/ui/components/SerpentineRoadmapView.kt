package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.RoadmapXpState
import com.example.data.model.VaultLevelMilestone
import com.example.data.model.VaultProgressionRegistry
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.resolvedCornerDp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private data class AmbientParticle(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val color: Color,
    val phase: Float
)

// Alternating 6-beat serpentine curve that keeps orbs safely away from center-screen
// so every level card enjoys generous width beside its orb without overlapping.
private val SERPENTINE_WAVE_PATTERN = floatArrayOf(0.80f, 0.85f, 0.79f, 0.21f, 0.15f, 0.20f)

private fun snakeNodeXFraction(index: Int): Float {
    return SERPENTINE_WAVE_PATTERN[index % SERPENTINE_WAVE_PATTERN.size]
}

private fun cubicBezierPoint(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    t: Float
): Offset {
    val u = 1f - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    return Offset(
        x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
        y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
    )
}

/**
 * Full 365-Level Continuous Serpentine Game Roadmap with 60fps Canvas plasma paths,
 * traveling energy pulses, pulsing RPG beacon ring, and spacious readable milestone cards.
 */
@Composable
fun SerpentineRoadmapView(
    xpState: RoadmapXpState,
    streakDays: Int,
    claimedLevels: Set<Int>,
    isArabic: Boolean,
    onClaimLevel: (level: Int, shieldsReward: Int) -> Unit,
    onClaimAllReady: (levelsWithRewards: List<Pair<Int, Int>>) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val allMilestones = remember {
        (1..VaultProgressionRegistry.MAX_ROADMAP_LEVEL).map { lvl -> VaultProgressionRegistry.getMilestone(lvl) }
    }

    val unlockedLevel = xpState.unlockedLevel
    val activeFocusLevel = if (xpState.isMaxLevelReached) {
        VaultProgressionRegistry.MAX_ROADMAP_LEVEL
    } else {
        xpState.targetLevel
    }

    val focusIndex = remember(activeFocusLevel, allMilestones.size) {
        val exact = (activeFocusLevel - 1).coerceIn(0, allMilestones.lastIndex)
        if (exact > 0) exact - 1 else 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = focusIndex)

    LaunchedEffect(focusIndex) {
        listState.scrollToItem(focusIndex)
    }

    val readyToClaim = remember(unlockedLevel, claimedLevels) {
        allMilestones
            .filter { it.level <= unlockedLevel && !claimedLevels.contains(it.level) }
            .map { it.level to it.shieldsReward }
    }

    // Live 60fps Game Animations
    val infiniteTransition = rememberInfiniteTransition(label = "roadmap_game_fx")
    val energyFlow by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "energy_flow"
    )
    val beaconPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_pulse"
    )
    val orbitalRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbital_rotation"
    )
    val starDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_drift"
    )

    val ambientParticles = remember {
        val colors = listOf(
            Color(0xFF00F2FE),
            Color(0xFFFFD700),
            Color(0xFF34D399),
            Color(0xFFA78BFA),
            Color(0xFFFF6D00)
        )
        List(32) { idx ->
            AmbientParticle(
                xFraction = ((idx * 37 + 13) % 94 + 3) / 100f,
                yOffset = ((idx * 53 + 7) % 100) / 100f,
                radiusDp = 1.4f + (idx % 3) * 0.9f,
                speedFactor = 0.6f + (idx % 4) * 0.25f,
                color = colors[idx % colors.size],
                phase = (idx * 0.42f)
            )
        }
    }

    val density = LocalDensity.current
    var hudHeightPx by remember { mutableIntStateOf(0) }
    val hudHeightDp = if (hudHeightPx > 0) {
        with(density) { hudHeightPx.toDp() }
    } else {
        176.dp
    }
    val extraHideSlidePx = remember(density) { with(density) { 12.dp.toPx() } }
    val maxCollapsePx = if (hudHeightPx > 0) {
        hudHeightPx.toFloat() + extraHideSlidePx
    } else {
        with(density) { 188.dp.toPx() }
    }
    val collapseOffsetPx = remember { Animatable(0f) }
    val smoothCollapseSpec = remember {
        tween<Float>(
            durationMillis = 380,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        )
    }

    LaunchedEffect(maxCollapsePx) {
        if (collapseOffsetPx.value > maxCollapsePx) {
            collapseOffsetPx.snapTo(maxCollapsePx)
        }
    }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        if (listState.firstVisibleItemIndex == 0 &&
            listState.firstVisibleItemScrollOffset == 0 &&
            collapseOffsetPx.targetValue > 0f
        ) {
            collapseOffsetPx.animateTo(0f, animationSpec = smoothCollapseSpec)
        }
    }

    LaunchedEffect(listState.isScrollInProgress, maxCollapsePx) {
        if (!listState.isScrollInProgress && maxCollapsePx > 0f && !collapseOffsetPx.isRunning) {
            val current = collapseOffsetPx.value
            if (current > 0.5f && current < maxCollapsePx - 0.5f) {
                val atVeryTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < maxCollapsePx
                val target = if (atVeryTop || current < maxCollapsePx * 0.45f) 0f else maxCollapsePx
                collapseOffsetPx.animateTo(target, animationSpec = smoothCollapseSpec)
            }
        }
    }

    val hudNestedScrollConnection = remember(maxCollapsePx, smoothCollapseSpec) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && consumed.y != 0f && maxCollapsePx > 0f) {
                    val next = (collapseOffsetPx.value - consumed.y).coerceIn(0f, maxCollapsePx)
                    if (abs(next - collapseOffsetPx.value) > 0.25f) {
                        scope.launch {
                            collapseOffsetPx.snapTo(next)
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (maxCollapsePx > 0f) {
                    when {
                        available.y < -280f -> {
                            scope.launch {
                                collapseOffsetPx.animateTo(maxCollapsePx, animationSpec = smoothCollapseSpec)
                            }
                        }
                        available.y > 280f -> {
                            scope.launch {
                                collapseOffsetPx.animateTo(0f, animationSpec = smoothCollapseSpec)
                            }
                        }
                    }
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(hudNestedScrollConnection)
            .clipToBounds()
    ) {
        // Live Ambient Game Starfield & Rising Luminous Motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            ambientParticles.forEach { p ->
                val driftY = (p.yOffset - starDrift * p.speedFactor).let { raw ->
                    val mod = raw % 1f
                    if (mod < 0f) mod + 1f else mod
                }
                val twinkle = 0.25f + 0.65f * ((sin(starDrift * 2f * PI.toFloat() + p.phase) + 1f) / 2f)
                val center = Offset(
                    x = size.width * p.xFraction + sin(starDrift * 2f * PI.toFloat() + p.phase) * 8.dp.toPx(),
                    y = size.height * driftY
                )
                drawCircle(
                    color = p.color.copy(alpha = twinkle * 0.28f),
                    radius = (p.radiusDp * 2.6f).dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = p.color.copy(alpha = twinkle * 0.85f),
                    radius = p.radiusDp.dp.toPx(),
                    center = center
                )
            }
        }

        // Continuous 365-Level Winding Snake Path (fixed top padding so items never jump on HUD hide/show)
        val bottomBarPad = LocalFloatingBottomBarPadding.current
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("serpentine_365_roadmap_list"),
            contentPadding = PaddingValues(top = hudHeightDp + 12.dp, bottom = 40.dp + bottomBarPad)
        ) {
            itemsIndexed(
                items = allMilestones,
                key = { _, item -> "snake_lvl_${item.level}" }
            ) { index, item ->
                val isUnlocked = unlockedLevel >= item.level
                val isCurrent = item.level == activeFocusLevel
                val isClaimed = claimedLevels.contains(item.level)

                SerpentineLevelNodeRow(
                    index = index,
                    totalCount = allMilestones.size,
                    item = item,
                    isUnlocked = isUnlocked,
                    isCurrent = isCurrent,
                    isClaimed = isClaimed,
                    xpState = xpState,
                    energyFlow = energyFlow,
                    beaconPulse = beaconPulse,
                    orbitalRotation = orbitalRotation,
                    isArabic = isArabic,
                    onClaimClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClaimLevel(item.level, item.shieldsReward)
                    }
                )
            }
        }

        val isHudHidden = maxCollapsePx > 0f && collapseOffsetPx.value >= maxCollapsePx - 1f
        // Overlaid XP Roadmap HUD Header — solid opaque card that glides smoothly with scroll
        RoadmapHudBar(
            xpState = xpState,
            streakDays = streakDays,
            unclaimedCount = readyToClaim.size,
            isArabic = isArabic,
            onJumpToLevel = { targetLvl ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val exact = (targetLvl - 1).coerceIn(0, allMilestones.lastIndex)
                val scrollIdx = if (targetLvl == activeFocusLevel && exact > 0) exact - 1 else exact
                scope.launch {
                    if (targetLvl == 1) {
                        collapseOffsetPx.animateTo(0f, animationSpec = smoothCollapseSpec)
                    }
                    listState.animateScrollToItem(scrollIdx)
                }
            },
            onClaimAllReady = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClaimAllReady(readyToClaim)
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f)
                .onSizeChanged { size ->
                    if (size.height > 0 && hudHeightPx != size.height) {
                        hudHeightPx = size.height
                    }
                }
                .then(
                    if (isHudHidden) {
                        Modifier.clearAndSetSemantics {}
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    translationY = -collapseOffsetPx.value
                }
        )
    }
}

@Composable
private fun RoadmapHudBar(
    xpState: RoadmapXpState,
    streakDays: Int,
    unclaimedCount: Int,
    isArabic: Boolean,
    onJumpToLevel: (Int) -> Unit,
    onClaimAllReady: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val unlockedLevel = xpState.unlockedLevel
    val activeFocusLevel = if (xpState.isMaxLevelReached) {
        VaultProgressionRegistry.MAX_ROADMAP_LEVEL
    } else {
        xpState.targetLevel
    }
    val xpProgressRatio = xpState.levelProgressFraction
    val xpPercentInt = (xpProgressRatio * 100f).toInt().coerceIn(0, 100)
    val streakRewardTodayOrNext = VaultProgressionRegistry.streakDayXpReward((streakDays + 1).coerceAtLeast(1))
    val currentXpText = VaultProgressionRegistry.formatXpNumber(xpState.currentLevelXp)
    val reqXpText = VaultProgressionRegistry.formatXpNumber(xpState.requiredLevelXp)

    val glassConfig = LocalLiquidGlassConfig.current
    val solidHudContainerColor = aura.surfaceCard
        .compositeOver(aura.background.copy(alpha = 1f))
        .copy(alpha = 1f)

    GlassSurface(
        defaultRadiusDp = 20f,
        minGlassRadiusDp = 12f,
        maxGlassRadiusDp = 30f,
        fallbackColor = solidHudContainerColor,
        fallbackBorder = BorderStroke(
            1.1.dp,
            Brush.horizontalGradient(
                listOf(
                    aura.accentCyan.copy(alpha = 0.55f),
                    aura.accentGold.copy(alpha = 0.55f),
                    aura.accentViolet.copy(alpha = 0.5f)
                )
            )
        ),
        useAgslBackdrop = true,
        accentColor = aura.accentCyan,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(aura.accentCyanSoft, aura.accentCyan.copy(alpha = 0.1f)))
                            )
                            .border(1.2.dp, if (xpState.isMaxLevelReached) aura.accentGold else aura.accentCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (xpState.isMaxLevelReached) Icons.Default.EmojiEvents else Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (xpState.isMaxLevelReached) aura.accentGold else aura.accentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "خريطة المستويات (XP): $unlockedLevel / 365" else "XP Roadmap: LVL $unlockedLevel / 365",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        )
                        Text(
                            text = if (xpState.isMaxLevelReached) {
                                if (isArabic) "👑 وصلت إلى قمة الـ 365 مستوى بنظام الـ XP!" else "👑 365-Level XP Peak Conquered!"
                            } else {
                                if (isArabic) {
                                    "XP المستوى ${xpState.targetLevel} (مستقل غير تراكمي): $currentXpText / $reqXpText XP"
                                } else {
                                    "Lvl ${xpState.targetLevel} XP (Non-cumulative): $currentXpText / $reqXpText XP"
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (xpState.isMaxLevelReached) aura.accentGold else aura.accentCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                if (unclaimedCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = aura.accentGoldBg,
                        border = BorderStroke(1.dp, aura.accentGold),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onClaimAllReady)
                            .testTag("roadmap_claim_all_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "استلام الكل ($unclaimedCount)" else "Claim ($unclaimedCount)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = aura.accentGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Independent Current-Level XP Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { xpProgressRatio },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (xpState.isMaxLevelReached) aura.accentGold else aura.accentCyan,
                    trackColor = aura.progressTrack
                )
                Text(
                    text = "$xpPercentInt%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (xpState.isMaxLevelReached) aura.accentGold else aura.accentCyan,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dual XP Earning Channels: Streak XP (100 -> 36,500 fixed) & Watch Time XP (10 XP/min)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = aura.accentFlameSoft,
                    border = BorderStroke(0.8.dp, aura.accentFlame.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = aura.accentFlame,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isArabic) {
                                val nextXpStr = VaultProgressionRegistry.formatXpNumber(streakRewardTodayOrNext)
                                if (streakDays >= 365) "السترايك: 36,500 XP ثابت" else "السترايك القادم: +$nextXpStr XP"
                            } else {
                                val nextXpStr = VaultProgressionRegistry.formatXpNumber(streakRewardTodayOrNext)
                                if (streakDays >= 365) "Streak: 36,500 XP max" else "Next Streak: +$nextXpStr XP"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = aura.accentEmeraldSoft,
                    border = BorderStroke(0.8.dp, aura.accentEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = aura.accentEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) {
                                "المشاهدة: 10 XP/د (${xpState.watchXpSecondsAccum}ث)"
                            } else {
                                "Watch: 10 XP/min (${xpState.watchXpSecondsAccum}s)"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick-Warp Stage Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = aura.accentCyanSoft,
                    border = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onJumpToLevel(activeFocusLevel) }
                        .testTag("roadmap_locate_me_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = aura.accentCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "هدفي ($activeFocusLevel)" else "Target ($activeFocusLevel)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = aura.accentCyan,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                listOf(1, 30, 100, 200, 365).forEach { stage ->
                    Box(
                        modifier = Modifier
                            .glassContainer(
                                defaultRadiusDp = 10f,
                                fallbackBg = aura.unselectedChipBg,
                                fallbackBorder = BorderStroke(0.8.dp, aura.borderSubtle),
                                accentColor = if (stage == 365) aura.accentGold else aura.accentCyan
                            )
                            .clickable { onJumpToLevel(stage) }
                    ) {
                        Text(
                            text = if (stage == 365) "👑 365" else "LVL $stage",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (stage == 365) aura.accentGold else aura.textSecondary,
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

@Composable
private fun SerpentineLevelNodeRow(
    index: Int,
    totalCount: Int,
    item: VaultLevelMilestone,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isClaimed: Boolean,
    xpState: RoadmapXpState,
    energyFlow: Float,
    beaconPulse: Float,
    orbitalRotation: Float,
    isArabic: Boolean,
    onClaimClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val orbSize = if (item.isMajor || isCurrent) 58.dp else 48.dp
    val currXFraction = snakeNodeXFraction(index)
    val prevXFraction = if (index > 0) snakeNodeXFraction(index - 1) else currXFraction
    val nextXFraction = if (index < totalCount - 1) snakeNodeXFraction(index + 1) else currXFraction

    val tierAccent = when {
        item.level >= 201 -> aura.accentGold
        item.level >= 101 -> aura.accentViolet
        item.level >= 31 -> if (aura.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        else -> aura.accentCyan
    }
    val lockedTrackColor = if (aura.isDark) Color(0xFF283548) else aura.borderSubtle

    val nodeIcon = when (item.iconType) {
        "trophy", "legend" -> Icons.Default.EmojiEvents
        "crown", "master" -> Icons.Default.WorkspacePremium
        "diamond" -> Icons.Default.Diamond
        "flame", "sparkle", "aura" -> Icons.Default.LocalFireDepartment
        else -> Icons.Default.Shield
    }

    val parentLayoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Force LTR coordinates for pixel-accurate alignment between Canvas Bezier curves and Cards
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val containerWidth = maxWidth
            val orbCenterDp = containerWidth * currXFraction
            val orbOffsetX = (orbCenterDp - (orbSize / 2)).coerceIn(10.dp, containerWidth - orbSize - 10.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .defaultMinSize(minHeight = 148.dp)
            ) {
                // 1. Live Glowing Serpentine Bezier Snake Track Canvas (matches measured row height)
                Canvas(modifier = Modifier.matchParentSize()) {
                val widthPx = size.width
                val heightPx = size.height
                val centerY = heightPx / 2f
                val currX = currXFraction * widthPx
                val prevX = prevXFraction * widthPx
                val nextX = nextXFraction * widthPx

                // Incoming upper half from previous node
                if (index > 0) {
                    val isPrevSegmentActive = xpState.unlockedLevel >= item.level
                    val isFrontier = isCurrent
                    drawSnakeHalfCurve(
                        start = Offset(0.5f * (prevX + currX), 0f),
                        c1 = Offset(0.25f * prevX + 0.75f * currX, 0.125f * heightPx),
                        c2 = Offset(currX, 0.25f * heightPx),
                        end = Offset(currX, centerY),
                        isUnlocked = isPrevSegmentActive,
                        isFrontier = isFrontier,
                        accentColor = tierAccent,
                        lockedColor = lockedTrackColor,
                        energyFlow = energyFlow
                    )
                }

                // Outgoing lower half toward next node
                if (index < totalCount - 1) {
                    val isNextSegmentActive = xpState.unlockedLevel >= item.level + 1
                    val isFrontier = xpState.unlockedLevel == item.level
                    drawSnakeHalfCurve(
                        start = Offset(currX, centerY),
                        c1 = Offset(currX, 0.75f * heightPx),
                        c2 = Offset(0.75f * currX + 0.25f * nextX, 0.875f * heightPx),
                        end = Offset(0.5f * (currX + nextX), heightPx),
                        isUnlocked = isNextSegmentActive,
                        isFrontier = isFrontier,
                        accentColor = tierAccent,
                        lockedColor = lockedTrackColor,
                        energyFlow = energyFlow
                    )
                }

                // Pulsing Shockwave + Orbital Ring around Active Player or Major Boss Node
                if (isCurrent) {
                    val waveRadius = (orbSize.toPx() * 0.52f) + beaconPulse * 18.dp.toPx()
                    drawCircle(
                        color = Color(0xFFFFD700).copy(alpha = (1f - beaconPulse) * 0.65f),
                        radius = waveRadius,
                        center = Offset(currX, centerY),
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                }

                if (isCurrent || (item.isMajor && isUnlocked)) {
                    rotate(degrees = orbitalRotation, pivot = Offset(currX, centerY)) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFFFFD700),
                                    aura.accentCyan,
                                    Color.Transparent,
                                    Color(0xFFFFD700)
                                ),
                                center = Offset(currX, centerY)
                            ),
                            radius = (orbSize.toPx() * 0.60f),
                            center = Offset(currX, centerY),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            )
                        )
                    }
                }
            }

            // 2. Positioned Game Level Orb on the Snake Curve
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = orbOffsetX)
                    .size(orbSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFFF6D00)))
                            isClaimed -> Brush.radialGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
                            isUnlocked && item.isMajor -> Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFF00F2FE)))
                            isUnlocked -> Brush.radialGradient(listOf(Color(0xFF00F2FE), Color(0xFF0284C7)))
                            !aura.isDark && item.isMajor -> Brush.radialGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
                            !aura.isDark -> Brush.radialGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0)))
                            item.isMajor -> Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
                            else -> Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
                        }
                    )
                    .border(
                        width = if (isCurrent || item.isMajor) 2.2.dp else 1.5.dp,
                        color = when {
                            isCurrent -> Color.White
                            isClaimed -> Color(0xFF6EE7B7)
                            isUnlocked -> tierAccent
                            item.isMajor -> aura.accentGold.copy(alpha = 0.6f)
                            else -> aura.borderSubtle
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = isUnlocked && !isClaimed, onClick = onClaimClick)
                    .testTag("snake_node_orb_${item.level}"),
                contentAlignment = Alignment.Center
            ) {
                val unlockedOrbContent = Color(0xFF07090D)
                val lockedOrbContent = if (aura.isDark) Color(0xFFCBD5E1) else aura.textPrimary
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!isUnlocked) {
                        Icon(
                            imageVector = if (item.isMajor) Icons.Default.Star else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (item.isMajor) aura.accentGold else aura.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    } else if (isClaimed) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = unlockedOrbContent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = nodeIcon,
                            contentDescription = null,
                            tint = unlockedOrbContent,
                            modifier = Modifier.size(if (item.isMajor) 17.dp else 15.dp)
                        )
                    }
                    Text(
                        text = "${item.level}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isUnlocked) unlockedOrbContent else lockedOrbContent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (item.level >= 100) 10.sp else 11.5.sp
                        )
                    )
                }
            }

            // "ACTIVE TARGET / YOU ARE HERE" Floating Beacon Tag
            if (isCurrent) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFD700),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = (orbCenterDp - 34.dp).coerceIn(10.dp, containerWidth - 92.dp),
                            y = 6.dp
                        )
                ) {
                    Text(
                        text = if (xpState.isMaxLevelReached) {
                            if (isArabic) "القمة 👑" else "MAX 👑"
                        } else {
                            if (isArabic) "الهدف 🎯" else "NEXT 🎯"
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF07090D),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }

            // 3. Spacious Side Milestone Info & Claim Card
            // Compute and apply padding strictly inside LayoutDirection.Ltr so Arabic (RTL)
            // never mirrors start/end padding onto the same side as the mission circle.
            val isOrbOnRight = currXFraction >= 0.50f
            val screenMargin = 14.dp
            val orbGap = 16.dp
            val cardLeftPadding = if (isOrbOnRight) screenMargin else (orbOffsetX + orbSize + orbGap)
            val cardRightPadding = if (isOrbOnRight) ((containerWidth - orbOffsetX) + orbGap) else screenMargin

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(
                        start = cardLeftPadding,
                        end = cardRightPadding,
                        top = 10.dp,
                        bottom = 10.dp
                    )
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides parentLayoutDirection) {
                    val milestoneBorderColor = when {
                        isCurrent -> aura.accentGold
                        isClaimed -> aura.accentEmerald.copy(alpha = 0.5f)
                        isUnlocked -> tierAccent.copy(alpha = 0.85f)
                        item.isMajor -> aura.accentGold.copy(alpha = 0.45f)
                        else -> aura.borderSubtle
                    }
                    val milestoneBgColor = when {
                        isCurrent -> aura.surfaceElevated
                        isUnlocked -> aura.surfaceCard
                        else -> if (aura.isDark) Color(0xDC0E1422) else aura.surfaceSubtle
                    }
                    GlassSurface(
                        defaultRadiusDp = 18f,
                        minGlassRadiusDp = 10f,
                        maxGlassRadiusDp = 28f,
                        fallbackColor = milestoneBgColor,
                        fallbackBorder = BorderStroke(
                            width = if (isCurrent || item.isMajor || (isUnlocked && !isClaimed)) 1.4.dp else 1.dp,
                            color = milestoneBorderColor
                        ),
                        tintColor = when {
                            isCurrent -> aura.accentGold.copy(alpha = 0.14f)
                            isClaimed -> aura.accentEmerald.copy(alpha = 0.10f)
                            isUnlocked -> tierAccent.copy(alpha = 0.10f)
                            else -> null
                        },
                        accentColor = milestoneBorderColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isArabic) item.titleAr else item.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isUnlocked) aura.textPrimary else aura.textSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isUnlocked) aura.accentCyanSoft else aura.unselectedChipBg,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isUnlocked) aura.accentCyan.copy(alpha = 0.6f) else aura.borderSubtle
                                )
                            ) {
                                Text(
                                    text = "+${item.shieldsReward} 🛡️",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isUnlocked) aura.accentCyan else aura.textSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Text(
                            text = if (isArabic) item.descriptionAr else item.descriptionEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.textSecondary,
                                fontSize = 10.5.sp,
                                lineHeight = 14.5.sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Independent XP requirement pill + live per-level progress bar for active target
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isUnlocked -> aura.accentEmeraldSoft
                                isCurrent -> aura.accentCyanSoft
                                else -> aura.unselectedChipBg
                            },
                            border = BorderStroke(
                                0.8.dp,
                                when {
                                    isUnlocked -> aura.accentEmerald.copy(alpha = 0.5f)
                                    isCurrent -> aura.accentCyan.copy(alpha = 0.65f)
                                    else -> aura.borderSubtle
                                }
                            )
                        ) {
                            val reqText = VaultProgressionRegistry.formatXpNumber(item.requiredXp)
                            Text(
                                text = if (isCurrent && !isUnlocked) {
                                    val curText = VaultProgressionRegistry.formatXpNumber(xpState.currentLevelXp)
                                    "⚡ $curText / $reqText XP"
                                } else {
                                    if (isArabic) "⚡ المطلوب: $reqText XP" else "⚡ Req: $reqText XP"
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = when {
                                        isUnlocked -> aura.accentEmerald
                                        isCurrent -> aura.accentCyan
                                        else -> aura.textSecondary
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                )
                            )
                        }

                        if (isCurrent && !isUnlocked) {
                            LinearProgressIndicator(
                                progress = { xpState.levelProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = aura.accentGold,
                                trackColor = aura.progressTrack
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            when {
                                isUnlocked && !isClaimed -> {
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = aura.accentCyanSoft,
                                        border = BorderStroke(1.dp, aura.accentCyan),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable(onClick = onClaimClick)
                                            .testTag("claim_level_reward_${item.level}")
                                    ) {
                                        Text(
                                            text = if (isArabic) "🎁 استلام" else "🎁 Claim",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = aura.accentCyan,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                                isClaimed -> {
                                    Text(
                                        text = if (isArabic) "تم الاستلام ✓" else "Claimed ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = aura.accentEmerald,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                }
                                isCurrent -> {
                                    Text(
                                        text = if (isArabic) "⚡ جاري جمع XP (${(xpState.levelProgressFraction * 100).toInt()}%)" else "⚡ Collecting XP (${(xpState.levelProgressFraction * 100).toInt()}%)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = aura.accentGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                                else -> {
                                    Text(
                                        text = if (isArabic) "🔒 المستوى ${item.level}" else "🔒 LVL ${item.level}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = aura.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }

                            if (item.isMajor) {
                                Text(
                                    text = if (isArabic) "★ محطة كبرى" else "★ MAJOR",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = aura.accentGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    )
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

private fun DrawScope.drawSnakeHalfCurve(
    start: Offset,
    c1: Offset,
    c2: Offset,
    end: Offset,
    isUnlocked: Boolean,
    isFrontier: Boolean,
    accentColor: Color,
    lockedColor: Color,
    energyFlow: Float
) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
    }

    if (isUnlocked || isFrontier) {
        val primaryColor = if (isFrontier) Color(0xFFFFD700) else accentColor
        val secondaryColor = if (isUnlocked) Color(0xFF10B981) else Color(0xFF00F2FE)

        // 1. Wide outer ambient plasma bloom
        drawPath(
            path = path,
            color = primaryColor.copy(alpha = 0.22f),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
        )
        // 2. Mid neon beam
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(secondaryColor, primaryColor)),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )
        // 3. Crisp bright energy core
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.65f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // 4. Animated traveling plasma orbs flowing down the curve
        val orb1 = cubicBezierPoint(start, c1, c2, end, energyFlow)
        val orb2T = (energyFlow + 0.5f) % 1f
        val orb2 = cubicBezierPoint(start, c1, c2, end, orb2T)

        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = 3.6.dp.toPx(),
            center = orb1
        )
        drawCircle(
            color = primaryColor.copy(alpha = 0.5f),
            radius = 7.dp.toPx(),
            center = orb1
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = 2.8.dp.toPx(),
            center = orb2
        )
    } else {
        // Locked dashed track
        drawPath(
            path = path,
            color = lockedColor,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
            )
        )
    }
}
