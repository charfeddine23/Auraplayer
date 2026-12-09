package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.model.MediaRepository
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.util.EpisodeParser
import com.example.data.util.LocalMediaScanner
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.resolvedCornerDp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Highly Polished, Production-Grade "Continue Watching" (متابعة المشاهدة) Component.
 *
 * Visual & Interaction Highlights:
 * 1. Liquid Glass Dark Mode: Deep obsidian container with breathing radial neon aura,
 *    specular glass border gradient, and top light refraction beam.
 * 2. 16:9 Cinematic Video Thumbnail: Vibrant preview with depth glow, live timestamp tag, and central glass play glyph.
 * 3. Neon Wave Progress Bar: Dynamic multi-gradient fill.
 * 4. Dual Quick Actions: Primary "Resume Play" pill with animated sheen + "Start Over (0:00)" reset option.
 * 5. Ultra-Smooth Interactive Swipe-to-Dismiss & Silky Vertical Space Recovery:
 *    - 1:1 physics-based horizontal drag with velocity flick support, tilt, scale, and fade.
 *    - Clean immediate dismissal with silky shrinkVertically so items below glide smoothly upward.
 */
@Composable
fun ContinueWatchingSection(
    localVideos: List<LocalDeviceVideo>,
    onPlayMedia: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    isArabic: Boolean = true,
    visible: Boolean = true,
    isDismissed: Boolean? = null,
    onDismiss: (() -> Unit)? = null,
    hideFileExtensions: Boolean? = null,
    vaultedKeys: Set<String> = emptySet()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val aura = MaterialTheme.aura
    val prefsRepo = remember { StreakPreferencesRepository.getInstance(context) }

    // Read stored playback history & preferences
    var lastWatched by remember { mutableStateOf(prefsRepo.getLastWatched()) }
    val effectiveHideFileExtensions = hideFileExtensions ?: remember { prefsRepo.getHideFileExtensions() }

    // State machine for dismissal & gestures (supports hoisted or internal state)
    var internalDismissed by remember { mutableStateOf(false) }
    val effectiveDismissed = isDismissed ?: internalDismissed
    var isDismissing by remember { mutableStateOf(false) }

    // Animation physics controllers
    val dragOffsetX = remember { Animatable(0f) }
    val cardScale = remember { Animatable(1f) }
    val cardAlpha = remember { Animatable(1f) }
    val cardRotation = remember { Animatable(0f) }

    // Auto-refresh last watched playback state
    LaunchedEffect(Unit, localVideos.size) {
        lastWatched = prefsRepo.getLastWatched()
    }

    // Breathing pulse for live resume radar dot & button sheen
    val powerSave = LocalAuraPowerSave.current
    val shouldPulseRadar = powerSave.isAppInForeground &&
        !powerSave.isUltraBatterySaverActive &&
        !powerSave.suppressAmbientAnimations
    val (radarPulse, buttonGlowAlpha) = if (shouldPulseRadar) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse_radar")
        val radar by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "radar_pulse"
        )
        val glow by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "button_glow"
        )
        radar to glow
    } else {
        0.7f to 0.55f
    }

    // Resolve active media item (excluding any video hidden in Private Vault)
    val visibleLocalVideos = remember(localVideos, vaultedKeys) {
        if (vaultedKeys.isEmpty()) localVideos
        else localVideos.filterNot { vid ->
            vaultedKeys.contains(prefsRepo.canonicalVideoKey(vid.id, vid.uriString)) ||
                vaultedKeys.contains(vid.id)
        }
    }
    val effectiveLastWatched = remember(lastWatched, vaultedKeys) {
        lastWatched?.takeUnless { lw ->
            vaultedKeys.contains(prefsRepo.canonicalVideoKey(lw.id, lw.uriString)) ||
                vaultedKeys.contains(lw.id)
        }
    }
    val resolvedItem: ResolvedContinueWatchingItem? = remember(effectiveLastWatched, visibleLocalVideos) {
        if (effectiveLastWatched != null && effectiveLastWatched.durationMs > 0L) {
            val lw = effectiveLastWatched
            val matchingLocal = visibleLocalVideos.find { it.id == lw.id || it.uriString == lw.uriString }
            val mediaItem = matchingLocal?.toMediaItem() ?: MediaItem(
                id = lw.id,
                title = lw.title,
                titleArabic = lw.title,
                subtitleBadge = "OFFLINE MEDIA",
                episodesFreeBadge = "Resume",
                year = "Local",
                seasonsOrDuration = formatTimeMs(lw.durationMs),
                qualityTag = "1080p FHD",
                description = "Offline video resume playback.",
                posterRes = if (lw.thumbnailRes != 0) lw.thumbnailRes else R.drawable.img_hero_poster,
                backdropRes = if (lw.thumbnailRes != 0) lw.thumbnailRes else R.drawable.img_hero_poster,
                uriString = lw.uriString
            )

            val isCamera = if (matchingLocal != null) {
                EpisodeParser.isCameraVideo(matchingLocal)
            } else {
                EpisodeParser.isCameraVideo(uriString = lw.uriString)
            }

            ResolvedContinueWatchingItem(
                mediaItem = mediaItem,
                title = lw.title,
                durationMs = lw.durationMs,
                positionMs = lw.positionMs,
                progress = lw.progress,
                progressPercent = lw.progressPercent,
                remainingMs = lw.remainingMs,
                bitmap = matchingLocal?.bitmap
                    ?: LocalMediaScanner.getMemoryCachedThumbnail(matchingLocal?.uriString ?: lw.uriString),
                posterRes = if (lw.thumbnailRes != 0) lw.thumbnailRes else R.drawable.img_hero_poster,
                isLocal = true,
                isCameraFolder = isCamera
            )
        } else {
            val fallback = MediaRepository.continueWatchingList.firstOrNull()
            if (fallback != null) {
                val totalMs = 72 * 60 * 1000L
                val posMs = (totalMs * fallback.progress).toLong()
                val remMs = totalMs - posMs
                ResolvedContinueWatchingItem(
                    mediaItem = fallback,
                    title = if (isArabic && fallback.titleArabic != null) fallback.titleArabic else fallback.title,
                    durationMs = totalMs,
                    positionMs = posMs,
                    progress = fallback.progress,
                    progressPercent = (fallback.progress * 100).toInt(),
                    remainingMs = remMs,
                    bitmap = null,
                    posterRes = fallback.posterRes,
                    isLocal = false
                )
            } else {
                null
            }
        }
    }

    val isCardVisible = visible && !effectiveDismissed && resolvedItem != null

    // Reset physics smoothly if card becomes visible again (e.g. new video played)
    LaunchedEffect(isCardVisible, resolvedItem?.mediaItem?.id) {
        if (isCardVisible) {
            isDismissing = false
            dragOffsetX.snapTo(0f)
            cardScale.snapTo(1f)
            cardAlpha.snapTo(1f)
            cardRotation.snapTo(0f)
        }
    }

    val markDismissed: () -> Unit = {
        if (onDismiss != null) {
            onDismiss()
        } else {
            internalDismissed = true
        }
    }

    // Function to trigger smooth dismiss via close button (immediate collapse + silky fade)
    val executeDismiss: () -> Unit = {
        if (!isDismissing && !effectiveDismissed) {
            isDismissing = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scope.launch {
                launch { cardScale.animateTo(0.92f, tween(220, easing = FastOutSlowInEasing)) }
                launch { cardAlpha.animateTo(0f, tween(170, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))) }
                delay(70)
                markDismissed()
                isDismissing = false
            }
        }
    }

    val smoothExitEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    Column(modifier = modifier.fillMaxWidth()) {
        // The Main Continue Watching Card with silky vertical expand/collapse so lists glide smoothly
        AnimatedVisibility(
            visible = isCardVisible,
            enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
            exit = fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = tween(320, easing = smoothExitEasing)
                )
        ) {
            resolvedItem?.let { item ->
                val displayTitle = formatCleanTitle(item.title, effectiveHideFileExtensions)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = cardAlpha.value * (1f - (abs(dragOffsetX.value) / 720f)).coerceIn(0f, 1f)
                            val dragScale = (1f - (abs(dragOffsetX.value) / 2200f)).coerceIn(0.93f, 1f)
                            scaleX = cardScale.value * dragScale
                            scaleY = cardScale.value * dragScale
                            translationX = dragOffsetX.value
                            rotationZ = cardRotation.value + (dragOffsetX.value / 55f).coerceIn(-3.5f, 3.5f)
                        }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .pointerInput(item.mediaItem.id) {
                            val velocityTracker = VelocityTracker()
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    velocityTracker.resetTracking()
                                },
                                onDragCancel = {
                                    scope.launch {
                                        dragOffsetX.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                },
                                onDragEnd = {
                                    scope.launch {
                                        val distanceThreshold = with(density) { 88.dp.toPx() }
                                        val velocityThreshold = with(density) { 450.dp.toPx() }
                                        val minFlickDistance = with(density) { 28.dp.toPx() }
                                        val velocityX = velocityTracker.calculateVelocity().x
                                        val shouldDismiss = abs(dragOffsetX.value) > distanceThreshold ||
                                            (abs(velocityX) > velocityThreshold && abs(dragOffsetX.value) > minFlickDistance)

                                        if (shouldDismiss && !isDismissing) {
                                            isDismissing = true
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val exitDirection = when {
                                                dragOffsetX.value != 0f -> if (dragOffsetX.value > 0f) 1f else -1f
                                                velocityX >= 0f -> 1f
                                                else -> -1f
                                            }
                                            val flyOutDistance = with(density) { 420.dp.toPx() } * exitDirection
                                            launch {
                                                cardAlpha.animateTo(0f, tween(150, easing = FastOutLinearInEasing))
                                            }
                                            launch {
                                                cardScale.animateTo(0.92f, tween(150, easing = FastOutLinearInEasing))
                                            }
                                            dragOffsetX.animateTo(flyOutDistance, tween(150, easing = FastOutLinearInEasing))
                                            markDismissed()
                                            isDismissing = false
                                        } else {
                                            dragOffsetX.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    if (!isDismissing) {
                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                        scope.launch {
                                            dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                                        }
                                    }
                                }
                            )
                        }
                        // Liquid Glass Outer Container Styling
                        .let { mod ->
                            val glassConfig = LocalLiquidGlassConfig.current
                            if (glassConfig.enabled) {
                                val r = glassConfig.resolvedCornerDp(22f, minDp = 12f, maxDp = 34f)
                                mod.liquidGlassSurface(
                                    config = glassConfig,
                                    cornerRadiusDp = r,
                                    accentColor = aura.accentCyan,
                                    useBackdropCapture = true
                                )
                            } else {
                                mod
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(aura.surfaceCard)
                                    .drawBehind {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    aura.accentCyan.copy(alpha = (if (aura.isDark) 0.16f else 0.08f) * radarPulse),
                                                    Color(0xFF007CF0).copy(alpha = if (aura.isDark) 0.08f else 0.04f),
                                                    Color.Transparent
                                                ),
                                                radius = size.maxDimension * 0.75f
                                            ),
                                            center = Offset(size.width * 0.25f, size.height * 0.5f)
                                        )
                                        drawLine(
                                            brush = Brush.horizontalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    aura.textPrimary.copy(alpha = if (aura.isDark) 0.35f else 0.15f),
                                                    aura.accentCyan.copy(alpha = 0.65f),
                                                    aura.accentViolet.copy(alpha = 0.25f),
                                                    Color.Transparent
                                                )
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(size.width, 0f),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                    .border(
                                        border = BorderStroke(
                                            width = 0.9.dp,
                                            color = aura.borderSubtle.copy(alpha = 0.72f)
                                        ),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                            }
                        }
                        .testTag("continue_watching_container")
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    // Header Bar: Neon Radar Dot, Title, Progress Badge & Smooth Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Pulsing neon live resume beacon
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(aura.accentCyanSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .scale(radarPulse)
                                        .clip(CircleShape)
                                        .background(aura.accentCyan.copy(alpha = 0.4f))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(aura.accentCyan)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (isArabic) "متابعة المشاهدة" else "Continue Watching",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = aura.textPrimary,
                                    fontSize = 13.5.sp
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // High-contrast completion pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(aura.accentCyanSoft)
                                    .border(BorderStroke(0.9.dp, aura.accentCyan.copy(alpha = 0.5f)), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "${item.progressPercent}% تم" else "${item.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = aura.accentCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }

                        // Smooth Dismiss Action Button (X)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(aura.iconButtonBg)
                                .clickable { executeDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "إخفاء مؤقت" else "Dismiss",
                                tint = aura.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(11.dp))

                    // Main Content Row: 16:9 Cinematic Video Thumbnail + Metadata & Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Cinematic Thumbnail Card
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF141C2E))
                                .border(BorderStroke(1.dp, PulseCyan.copy(alpha = 0.35f)), RoundedCornerShape(14.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPlayMedia(item.mediaItem)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.bitmap != null) {
                                Image(
                                    bitmap = item.bitmap.asImageBitmap(),
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.High
                                )
                            } else if (item.posterRes != 0 && item.posterRes != R.drawable.img_hero_poster) {
                                Image(
                                    painter = painterResource(item.posterRes),
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                SmartFallbackCover(
                                    title = item.title,
                                    showText = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Dark contrast scrim gradient
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x33000000), Color(0xCC080F1D))
                                        )
                                    )
                            )

                            // Central Frosted Play Glyph
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x80000000))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            val episodeInfo = remember(item.title, item.isCameraFolder) {
                                if (item.isCameraFolder) null else EpisodeParser.parse(item.title)
                            }
                            if (episodeInfo != null) {
                                LuxuryEpisodeThumbnailBadge(
                                    episodeInfo = episodeInfo,
                                    isArabic = isArabic,
                                    compact = true,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(4.dp)
                                )
                            }

                            // Timestamp badge at bottom corner
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xD9000000))
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = formatTimeMs(item.positionMs),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // 2. Metadata, Progress Bar, and Dual Action Controls
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 4.dp)
                        ) {
                            SmoothMarqueeTitleText(
                                text = displayTitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = aura.textPrimary,
                                    fontSize = 13.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Timestamp & remaining duration
                            Text(
                                text = if (isArabic) {
                                    "${formatTimeMs(item.positionMs)} / ${formatTimeMs(item.durationMs)} • متبقي ${formatTimeMs(item.remainingMs)}"
                                } else {
                                    "${formatTimeMs(item.positionMs)} / ${formatTimeMs(item.durationMs)} • ${formatTimeMs(item.remainingMs)} left"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = aura.textSecondary,
                                    fontSize = 10.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            // Glowing Neon Wave Progress Bar with playhead dot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(aura.progressTrack)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(item.progress.coerceIn(0.02f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(aura.accentCyan, Color(0xFF007CF0), aura.accentViolet)
                                            )
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Dual Action Row: Quick Resume Pill + Restart (0:00) Option
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Primary Action: Glowing Resume Pill
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(aura.accentCyan, Color(0xFF007CF0))
                                            )
                                        )
                                        .drawBehind {
                                            drawRect(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = 0.25f * buttonGlowAlpha),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                        }
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPlayMedia(item.mediaItem)
                                        }
                                        .testTag("continue_watching_resume_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val resumeContentColor = if (aura.isDark) Color(0xFF080F1D) else Color.White
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = resumeContentColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isArabic) "استئناف" else "Resume",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = resumeContentColor,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                // Secondary Action: Start from Beginning (0:00)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = aura.surfaceSubtle,
                                    border = BorderStroke(0.8.dp, aura.borderSubtle),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            // Reset playback start point to 0 and play
                                            onPlayMedia(item.mediaItem.copy(initialSeekPositionMs = 0L))
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Replay,
                                            contentDescription = if (isArabic) "إعادة البدء" else "Start Over",
                                            tint = aura.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isArabic) "من البداية" else "From Start",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = aura.textPrimary,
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
            }
        }
    }
}

/**
 * Resolved model combining local or catalog media info with playback timestamps
 */
data class ResolvedContinueWatchingItem(
    val mediaItem: MediaItem,
    val title: String,
    val durationMs: Long,
    val positionMs: Long,
    val progress: Float,
    val progressPercent: Int,
    val remainingMs: Long,
    val bitmap: Bitmap?,
    val posterRes: Int,
    val isLocal: Boolean,
    val isCameraFolder: Boolean = false
)

/**
 * Formats raw milliseconds to [HH:]MM:SS representation
 */
fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

/**
 * Strips video extensions (.mp4, .mkv, .avi, etc.) when hideExt is enabled
 */
fun formatCleanTitle(rawTitle: String, hideExt: Boolean): String {
    return if (hideExt) {
        rawTitle.replace(Regex("\\.(mp4|mkv|avi|mov|flv|webm|ts|m4v|3gp|wmv)$", RegexOption.IGNORE_CASE), "")
    } else {
        rawTitle
    }
}

private fun LocalDeviceVideo.toMediaItem(): MediaItem {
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
