package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.model.LocalAudioTrack
import com.example.data.util.LocalMediaScanner
import com.example.ui.theme.AuraPalette
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.aura
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import android.graphics.Color as AndroidColor

@Immutable
internal data class AlbumDynamicPalette(
    val topMesh: Color,
    val centerMesh: Color,
    val bottomMesh: Color,
    val vibrantPrimary: Color,
    val vibrantSecondary: Color,
    val glowHighlight: Color,
    val deepShadowTint: Color
)

@Composable
internal fun rememberAnimatedAlbumPalette(
    context: Context,
    track: LocalAudioTrack,
    coverBitmap: Bitmap?,
    aura: AuraPalette
): AlbumDynamicPalette {
    val fallback = remember(aura.accentCyan, aura.accentViolet) {
        buildFallbackPalette(
            fallbackPrimary = aura.accentCyan,
            fallbackSecondary = aura.accentViolet
        )
    }

    var targetPalette by remember { mutableStateOf(fallback) }

    LaunchedEffect(track.id, track.albumCoverRes, track.albumArtUri, coverBitmap) {
        targetPalette = loadAndExtractAlbumPalette(
            context = context,
            track = track,
            coverBitmap = coverBitmap,
            fallback = fallback
        )
    }

    val colorAnimSpec = remember {
        tween<Color>(durationMillis = 900, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
    }

    val topMesh by animateColorAsState(targetPalette.topMesh, colorAnimSpec, label = "mesh_top")
    val centerMesh by animateColorAsState(targetPalette.centerMesh, colorAnimSpec, label = "mesh_center")
    val bottomMesh by animateColorAsState(targetPalette.bottomMesh, colorAnimSpec, label = "mesh_bottom")
    val vibrantPrimary by animateColorAsState(targetPalette.vibrantPrimary, colorAnimSpec, label = "vibrant_1")
    val vibrantSecondary by animateColorAsState(targetPalette.vibrantSecondary, colorAnimSpec, label = "vibrant_2")
    val glowHighlight by animateColorAsState(targetPalette.glowHighlight, colorAnimSpec, label = "glow")
    val deepShadowTint by animateColorAsState(targetPalette.deepShadowTint, colorAnimSpec, label = "shadow")

    return AlbumDynamicPalette(
        topMesh = topMesh,
        centerMesh = centerMesh,
        bottomMesh = bottomMesh,
        vibrantPrimary = vibrantPrimary,
        vibrantSecondary = vibrantSecondary,
        glowHighlight = glowHighlight,
        deepShadowTint = deepShadowTint
    )
}

private fun buildFallbackPalette(
    fallbackPrimary: Color,
    fallbackSecondary: Color
): AlbumDynamicPalette {
    val deepBase = Color(0xFF1A262B)
    return AlbumDynamicPalette(
        topMesh = tuneVelvetTone(lerp(deepBase, fallbackPrimary, 0.38f), targetMinV = 0.18f, targetMaxV = 0.36f),
        centerMesh = tuneVelvetTone(lerp(deepBase, fallbackSecondary, 0.35f), targetMinV = 0.22f, targetMaxV = 0.44f),
        bottomMesh = tuneVelvetTone(lerp(Color(0xFF0E1318), fallbackPrimary, 0.22f), targetMinV = 0.11f, targetMaxV = 0.24f),
        vibrantPrimary = tuneBrightAccent(fallbackPrimary),
        vibrantSecondary = tuneBrightAccent(fallbackSecondary),
        glowHighlight = lerp(tuneBrightAccent(fallbackPrimary), Color.White, 0.35f),
        deepShadowTint = tuneVelvetTone(fallbackPrimary, targetMinV = 0.08f, targetMaxV = 0.22f)
    )
}

private suspend fun loadAndExtractAlbumPalette(
    context: Context,
    track: LocalAudioTrack,
    coverBitmap: Bitmap?,
    fallback: AlbumDynamicPalette
): AlbumDynamicPalette {
    var decodedResourceBitmap: Bitmap? = null
    val sourceBitmap: Bitmap? = when {
        coverBitmap != null && !coverBitmap.isRecycled -> coverBitmap
        track.albumArtUri != null || (track.isFromDevice && !track.audioUri.isNullOrBlank()) -> withContext(Dispatchers.IO) {
            LocalMediaScanner.extractAudioCoverArt(
                context = context,
                audioUriStr = track.audioUri,
                albumArtUriStr = track.albumArtUri
            )
        }
        else -> withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = 4
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeResource(context.resources, track.albumCoverRes, opts)
            }.getOrNull().also { decodedResourceBitmap = it }
        }
    }

    if (sourceBitmap == null || sourceBitmap.isRecycled) {
        return fallback
    }

    return try {
        extractAlbumPaletteFromBitmap(bitmap = sourceBitmap, fallback = fallback)
    } finally {
        val toRecycle = decodedResourceBitmap
        if (toRecycle != null && toRecycle !== coverBitmap && !toRecycle.isRecycled) {
            toRecycle.recycle()
        }
    }
}

private suspend fun extractAlbumPaletteFromBitmap(
    bitmap: Bitmap,
    fallback: AlbumDynamicPalette
): AlbumDynamicPalette = withContext(Dispatchers.Default) {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return@withContext fallback

    val grid = 28
    val stepX = (width.toFloat() / grid).coerceAtLeast(1f)
    val stepY = (height.toFloat() / grid).coerceAtLeast(1f)

    val bucketCount = 24
    val bucketWeight = FloatArray(bucketCount)
    val bucketR = FloatArray(bucketCount)
    val bucketG = FloatArray(bucketCount)
    val bucketB = FloatArray(bucketCount)
    val hsv = FloatArray(3)

    // Sample top, middle, and bottom region averages to craft authentic Apple-Music-style vertical mesh depth
    var topR = 0f; var topG = 0f; var topB = 0f; var topW = 0f
    var midR = 0f; var midG = 0f; var midB = 0f; var midW = 0f
    var botR = 0f; var botG = 0f; var botB = 0f; var botW = 0f

    for (gy in 0 until grid) {
        val py = min(height - 1, (gy * stepY).toInt())
        val yNorm = gy.toFloat() / (grid - 1).coerceAtLeast(1)
        for (gx in 0 until grid) {
            val px = min(width - 1, (gx * stepX).toInt())
            val pixel = bitmap.getPixel(px, py)
            if (AndroidColor.alpha(pixel) < 128) continue

            AndroidColor.colorToHSV(pixel, hsv)
            val sat = hsv[1]
            val valBright = hsv[2]

            val r = AndroidColor.red(pixel).toFloat()
            val g = AndroidColor.green(pixel).toFloat()
            val b = AndroidColor.blue(pixel).toFloat()

            // Give subtle tint weight even to dark-tinted pixels (e.g. Metallica teal/black cover)
            val regionWeight = 0.45f + sat * 1.4f + valBright * 0.35f
            when {
                yNorm < 0.34f -> {
                    topR += r * regionWeight; topG += g * regionWeight; topB += b * regionWeight; topW += regionWeight
                }
                yNorm < 0.68f -> {
                    midR += r * regionWeight; midG += g * regionWeight; midB += b * regionWeight; midW += regionWeight
                }
                else -> {
                    botR += r * regionWeight; botG += g * regionWeight; botB += b * regionWeight; botW += regionWeight
                }
            }

            if (valBright < 0.07f || (sat < 0.08f && valBright > 0.92f)) continue
            val chromaWeight = (sat * sat * 2.2f + 0.16f) * (0.4f + valBright * 0.8f)
            val bucketIdx = ((hsv[0] / 360f) * bucketCount).toInt().coerceIn(0, bucketCount - 1)
            bucketWeight[bucketIdx] += chromaWeight
            bucketR[bucketIdx] += r * chromaWeight
            bucketG[bucketIdx] += g * chromaWeight
            bucketB[bucketIdx] += b * chromaWeight
        }
    }

    fun avgOr(r: Float, g: Float, b: Float, w: Float, defaultColor: Color): Color {
        return if (w > 0f) {
            Color(
                red = (r / w).toInt().coerceIn(0, 255),
                green = (g / w).toInt().coerceIn(0, 255),
                blue = (b / w).toInt().coerceIn(0, 255)
            )
        } else {
            defaultColor
        }
    }

    val avgTop = avgOr(topR, topG, topB, topW, fallback.topMesh)
    val avgMid = avgOr(midR, midG, midB, midW, fallback.centerMesh)
    val avgBot = avgOr(botR, botG, botB, botW, fallback.bottomMesh)

    var primaryBucket = -1
    var bestPrimaryScore = 0f
    for (i in 0 until bucketCount) {
        if (bucketWeight[i] > bestPrimaryScore) {
            bestPrimaryScore = bucketWeight[i]
            primaryBucket = i
        }
    }

    val rawPrimary = if (primaryBucket != -1 && bestPrimaryScore > 0.04f) {
        Color(
            red = (bucketR[primaryBucket] / bucketWeight[primaryBucket]).toInt().coerceIn(0, 255),
            green = (bucketG[primaryBucket] / bucketWeight[primaryBucket]).toInt().coerceIn(0, 255),
            blue = (bucketB[primaryBucket] / bucketWeight[primaryBucket]).toInt().coerceIn(0, 255)
        )
    } else {
        avgMid
    }

    var secondaryBucket = -1
    var bestSecondaryScore = 0f
    for (i in 0 until bucketCount) {
        if (primaryBucket == -1) break
        val bucketDist = min(abs(i - primaryBucket), bucketCount - abs(i - primaryBucket))
        if (bucketDist >= 3 && bucketWeight[i] > bestSecondaryScore) {
            bestSecondaryScore = bucketWeight[i]
            secondaryBucket = i
        }
    }

    val rawSecondary = if (secondaryBucket != -1 && bestSecondaryScore > bestPrimaryScore * 0.12f) {
        Color(
            red = (bucketR[secondaryBucket] / bucketWeight[secondaryBucket]).toInt().coerceIn(0, 255),
            green = (bucketG[secondaryBucket] / bucketWeight[secondaryBucket]).toInt().coerceIn(0, 255),
            blue = (bucketB[secondaryBucket] / bucketWeight[secondaryBucket]).toInt().coerceIn(0, 255)
        )
    } else {
        shiftHue(rawPrimary, 34f)
    }

    // Craft rich velvety tones that preserve the exact moody warmth/coolness of the album cover
    val topMesh = tuneVelvetTone(lerp(avgTop, rawPrimary, 0.34f), targetMinV = 0.22f, targetMaxV = 0.42f)
    val centerMesh = tuneVelvetTone(lerp(avgMid, rawSecondary, 0.30f), targetMinV = 0.26f, targetMaxV = 0.50f)
    val bottomMesh = tuneVelvetTone(lerp(avgBot, rawPrimary, 0.25f), targetMinV = 0.16f, targetMaxV = 0.34f)

    val vibrantPrimary = tuneBrightAccent(rawPrimary)
    val vibrantSecondary = tuneBrightAccent(rawSecondary)
    val glowHighlight = lerp(vibrantPrimary, Color.White, 0.40f)
    val deepShadowTint = tuneVelvetTone(lerp(rawPrimary, Color.Black, 0.4f), targetMinV = 0.08f, targetMaxV = 0.22f)

    AlbumDynamicPalette(
        topMesh = topMesh,
        centerMesh = centerMesh,
        bottomMesh = bottomMesh,
        vibrantPrimary = vibrantPrimary,
        vibrantSecondary = vibrantSecondary,
        glowHighlight = glowHighlight,
        deepShadowTint = deepShadowTint
    )
}

private fun tuneVelvetTone(color: Color, targetMinV: Float, targetMaxV: Float): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    hsv[1] = hsv[1].coerceIn(0.24f, 0.72f)
    hsv[2] = hsv[2].coerceIn(targetMinV, targetMaxV)
    return Color(AndroidColor.HSVToColor(hsv))
}

private fun tuneBrightAccent(color: Color): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    hsv[1] = hsv[1].coerceIn(0.45f, 0.88f)
    hsv[2] = hsv[2].coerceIn(0.68f, 0.96f)
    return Color(AndroidColor.HSVToColor(hsv))
}

private fun shiftHue(color: Color, degrees: Float): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    hsv[0] = (hsv[0] + degrees + 360f) % 360f
    return Color(AndroidColor.HSVToColor(hsv))
}

/**
 * Full-bleed velvety Apple-Music / BitChord living mesh backdrop derived directly from album art.
 */
@Composable
internal fun LuxuryAmbientBackdrop(
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    palette: AlbumDynamicPalette,
    isPlaying: Boolean
) {
    val powerSave = LocalAuraPowerSave.current
    val shouldAnimate = isPlaying &&
        powerSave.isAppInForeground &&
        !powerSave.isUltraBatterySaverActive &&
        !powerSave.suppressAmbientAnimations
    val (orbitPhase, breathe) = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "luxury_ambient_mesh")
        val orbit by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mesh_orbit"
        )
        val breathVal by infiniteTransition.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mesh_breathe"
        )
        orbit to breathVal
    } else {
        0.5f to 1.0f
    }
    val motionEnergy by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.45f,
        animationSpec = tween(750),
        label = "mesh_energy"
    )

    // Base deep gradient wash
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.topMesh,
                        palette.centerMesh,
                        lerp(palette.centerMesh, palette.bottomMesh, 0.55f),
                        palette.bottomMesh
                    )
                )
            )
    )

    // Slow drifting radial color clouds
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dx = cos(orbitPhase) * w * 0.14f * motionEnergy
        val dy = sin(orbitPhase * 0.85f) * h * 0.08f * motionEnergy

        // Warm upper mesh bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrantPrimary.copy(alpha = 0.24f * motionEnergy),
                    palette.topMesh.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                radius = w * 0.92f * breathe
            ),
            center = Offset(w * 0.25f + dx, h * 0.22f + dy)
        )

        // Mid-right complementary cloud
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrantSecondary.copy(alpha = 0.22f * motionEnergy),
                    palette.centerMesh.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                radius = w * 0.95f
            ),
            center = Offset(w * 0.78f - dx * 0.9f, h * 0.48f - dy)
        )

        // Soft top-to-bottom contrast veil so lyrics & timestamps stay ultra-crisp on any bright album cover
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.26f),
                    Color.Black.copy(alpha = 0.14f),
                    Color.Black.copy(alpha = 0.22f),
                    Color.Black.copy(alpha = 0.40f)
                )
            )
        )
    }
}

/**
 * Tiny animated 3-4 bar spectrum indicator shown on the active "Now playing" row in Queue.
 */
@Composable
internal fun MiniPlayingBars(
    isPlaying: Boolean,
    color: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val powerSave = LocalAuraPowerSave.current
    val shouldAnimate = isPlaying &&
        powerSave.isAppInForeground &&
        !powerSave.isUltraBatterySaverActive &&
        !powerSave.suppressAmbientAnimations
    val phase = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "mini_eq_bars")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mini_eq_phase"
        ).value
    } else {
        1.1f
    }
    val level by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.2f,
        animationSpec = tween(320),
        label = "mini_eq_level"
    )

    Canvas(
        modifier = modifier
            .width(16.dp)
            .height(14.dp)
    ) {
        val count = 3
        val barWidth = size.width / 5.5f
        val step = size.width / count
        for (i in 0 until count) {
            val wave = ((sin(phase + i * 1.4f) + 1f) * 0.5f)
            val amp = (0.28f + wave * 0.72f * level).coerceIn(0.22f, 1f)
            val barH = size.height * amp
            val x = i * step + (step - barWidth) * 0.5f
            val y = size.height - barH
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)
            )
        }
    }
}

/**
 * Soft colored ambient halo directly beneath the centered album artwork.
 */
@Composable
internal fun Modifier.behindCoverLuxuryGlow(
    palette: AlbumDynamicPalette,
    isPlaying: Boolean
): Modifier {
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.45f,
        animationSpec = tween(550),
        label = "cover_glow_alpha"
    )

    return this.drawBehind {
        val minDim = size.minDimension
        val center = Offset(size.width * 0.5f, size.height * 0.54f)
        val spreadRadius = minDim * 0.72f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrantPrimary.copy(alpha = 0.22f * glowAlpha),
                    palette.vibrantSecondary.copy(alpha = 0.16f * glowAlpha),
                    palette.deepShadowTint.copy(alpha = 0.34f * glowAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = spreadRadius
            ),
            center = center,
            radius = spreadRadius
        )
    }
}

private fun tuneLightSurfaceAccent(color: Color): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    val hue = hsv[0]
    hsv[1] = hsv[1].coerceIn(0.62f, 0.92f)
    // Keep yellows/chartreuse/cyans deeper on white/frosted porcelain so text & borders stay legible
    val maxV = if (hue in 40f..170f) 0.44f else 0.52f
    hsv[2] = hsv[2].coerceIn(0.28f, maxV)
    return Color(AndroidColor.HSVToColor(hsv))
}

private fun tuneDarkSurfaceAccent(color: Color): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    hsv[1] = hsv[1].coerceIn(0.48f, 0.88f)
    // Lift ultra-dark navy/crimson hues so text, icons & borders remain luminous on obsidian surfaces
    hsv[2] = hsv[2].coerceIn(0.74f, 0.96f)
    return Color(AndroidColor.HSVToColor(hsv))
}

internal fun rememberCoverAdaptedAuraPalette(
    baseAura: AuraPalette,
    albumPalette: AlbumDynamicPalette
): AuraPalette {
    return if (baseAura.isDark) {
        val darkPrimary = tuneDarkSurfaceAccent(albumPalette.vibrantPrimary)
        val darkSecondary = tuneDarkSurfaceAccent(albumPalette.vibrantSecondary)
        val deepSurface = lerp(Color(0xFF0E0C0B), albumPalette.bottomMesh, 0.16f)
        val elevatedSurface = lerp(Color(0xFF1E1B18), albumPalette.centerMesh, 0.14f)
        val tintedCard = lerp(Color(0xFF171513), albumPalette.topMesh, 0.14f)
        val ctaBg = Color(0xFFF4F0EA)
        baseAura.copy(
            background = lerp(Color(0xFF0E0C0B), albumPalette.bottomMesh, 0.35f),
            backgroundAlt = lerp(Color(0xFF090807), albumPalette.bottomMesh, 0.25f),
            surfaceCard = tintedCard.copy(alpha = 0.84f),
            surfaceElevated = elevatedSurface.copy(alpha = 0.90f),
            surfaceSubtle = lerp(Color(0xFF26221D), darkPrimary, 0.08f).copy(alpha = 0.88f),
            surfaceGlass = Color(0xFF1E1B18).copy(alpha = 0.72f),
            dialogBg = deepSurface.copy(alpha = 0.97f),
            bottomBarBg = lerp(Color(0xFF12100E), albumPalette.bottomMesh, 0.20f).copy(alpha = 0.95f),
            iconButtonBg = darkPrimary.copy(alpha = 0.12f),
            borderSubtle = darkPrimary.copy(alpha = 0.44f),
            borderMuted = darkPrimary.copy(alpha = 0.22f),
            progressTrack = darkPrimary.copy(alpha = 0.22f),
            accentCyan = darkPrimary,
            accentCyanSoft = lerp(Color(0xFF1E1B18), darkPrimary, 0.18f).copy(alpha = 0.92f),
            accentViolet = darkSecondary,
            primaryCtaBg = ctaBg,
            primaryCtaContent = Color(0xFF14110E),
            unselectedChipBg = elevatedSurface.copy(alpha = 0.62f),
            ambientPrimary = darkPrimary,
            ambientSecondary = darkSecondary,
            ambientTertiary = albumPalette.glowHighlight,
            borderBrushStart = darkPrimary.copy(alpha = 0.65f),
            borderBrushEnd = darkSecondary.copy(alpha = 0.35f)
        )
    } else {
        val lightPrimary = tuneLightSurfaceAccent(albumPalette.vibrantPrimary)
        val lightSecondary = tuneLightSurfaceAccent(albumPalette.vibrantSecondary)
        val ctaBg = Color(0xFF0F172A)
        baseAura.copy(
            background = lerp(baseAura.background, albumPalette.vibrantPrimary, 0.12f),
            backgroundAlt = lerp(baseAura.backgroundAlt, albumPalette.vibrantSecondary, 0.12f),
            surfaceCard = lerp(Color.White, albumPalette.glowHighlight, 0.07f).copy(alpha = 0.92f),
            surfaceElevated = lerp(Color.White, albumPalette.vibrantPrimary, 0.06f).copy(alpha = 0.96f),
            surfaceSubtle = lerp(Color(0xFFF3F6FB), lightPrimary, 0.07f).copy(alpha = 0.94f),
            surfaceGlass = Color.White.copy(alpha = 0.84f),
            dialogBg = lerp(Color.White, albumPalette.glowHighlight, 0.06f).copy(alpha = 0.98f),
            bottomBarBg = lerp(Color.White, albumPalette.vibrantPrimary, 0.06f).copy(alpha = 0.96f),
            iconButtonBg = lightPrimary.copy(alpha = 0.10f),
            borderSubtle = lightPrimary.copy(alpha = 0.42f),
            borderMuted = lightPrimary.copy(alpha = 0.20f),
            progressTrack = lightPrimary.copy(alpha = 0.18f),
            accentCyan = lightPrimary,
            accentCyanSoft = lerp(Color.White, lightPrimary, 0.11f).copy(alpha = 0.94f),
            accentViolet = lightSecondary,
            primaryCtaBg = ctaBg,
            primaryCtaContent = Color.White,
            unselectedChipBg = lerp(baseAura.unselectedChipBg, lightPrimary, 0.06f),
            ambientPrimary = lightPrimary,
            ambientSecondary = lightSecondary,
            ambientTertiary = albumPalette.glowHighlight,
            borderBrushStart = lightPrimary.copy(alpha = 0.56f),
            borderBrushEnd = lightSecondary.copy(alpha = 0.30f)
        )
    }
}

@Composable
internal fun ListenCoverAmbientBackdrop(
    currentTrack: LocalAudioTrack,
    coverBitmap: Bitmap?,
    palette: AlbumDynamicPalette,
    isPlaying: Boolean,
    isDark: Boolean,
    lightBaseBackground: Color
) {
    if (isDark) {
        LuxuryAmbientBackdrop(
            currentTrack = currentTrack,
            coverBitmap = coverBitmap,
            palette = palette,
            isPlaying = isPlaying
        )
        return
    }

    val powerSave = LocalAuraPowerSave.current
    val shouldAnimate = isPlaying &&
        powerSave.isAppInForeground &&
        !powerSave.isUltraBatterySaverActive &&
        !powerSave.suppressAmbientAnimations
    val orbitPhase = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "listen_light_ambient_mesh")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "light_mesh_orbit"
        ).value
    } else {
        0.5f
    }
    val motionEnergy by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.45f,
        animationSpec = tween(750),
        label = "light_mesh_energy"
    )

    val topWash = lerp(lightBaseBackground, palette.vibrantPrimary, 0.24f)
    val midWash = lerp(lightBaseBackground, palette.vibrantSecondary, 0.18f)
    val botWash = lerp(lightBaseBackground, palette.glowHighlight, 0.14f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topWash, midWash, botWash, lightBaseBackground)
                )
            )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dx = cos(orbitPhase) * w * 0.12f * motionEnergy
        val dy = sin(orbitPhase * 0.85f) * h * 0.07f * motionEnergy

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrantPrimary.copy(alpha = 0.22f * motionEnergy),
                    Color.Transparent
                ),
                radius = w * 0.88f
            ),
            center = Offset(w * 0.24f + dx, h * 0.18f + dy)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.vibrantSecondary.copy(alpha = 0.18f * motionEnergy),
                    Color.Transparent
                ),
                radius = w * 0.90f
            ),
            center = Offset(w * 0.82f - dx * 0.8f, h * 0.45f - dy)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.36f)
                )
            )
        )
    }
}

/**
 * Matches the VideoPulseBottomBar frosted Liquid Glass optical formula:
 * curved refraction shader + specular top-lip white sheen + chromatic rim + micro film grain.
 */
@Composable
internal fun ListenFloatingGlassPillSurface(
    modifier: Modifier = Modifier,
    useBackdropCapture: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val isDarkGlass = aura.isDark
    val effectiveGlassConfig = remember(glassConfig, isDarkGlass) {
        if (glassConfig.enabled) {
            glassConfig
        } else {
            LiquidGlassConfig(
                enabled = true,
                cornerRadiusDp = 34f,
                blurIntensityDp = 18f,
                refractionPx = 22f,
                specularRim = 0.68f,
                tintScrim = if (isDarkGlass) 0.30f else 0.34f,
                accentGlow = 0.28f,
                edgeFalloff = 0.30f,
                lensZoom = 1.04f,
                refractionCurve = 2.2f,
                dispersion = 0.08f
            )
        }
    }
    val barTintColor = if (isDarkGlass) Color(0xFF171513) else Color(0xFFF8F5F0)
    val grainBitmap = remember { buildListenGlassGrainBitmap(sizePx = 96) }

    LiquidGlassBackdropSurface(
        config = effectiveGlassConfig,
        isCircle = true,
        tintColor = barTintColor,
        accentColor = aura.accentEmerald,
        useBackdropCapture = useBackdropCapture,
        minOpacity = 0f,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
        ) {
            // Smooth Specular Top-Lip Glass Sheen
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = if (!isDarkGlass) 0.42f else 0.16f),
                            0.42f to Color.White.copy(alpha = if (!isDarkGlass) 0.10f else 0.03f),
                            1.0f to Color.Transparent
                        )
                    )
            )

            // Chromatic Edge Refraction Tint along Curved Rim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            0.0f to Color(0xFFD99F4B).copy(alpha = if (!isDarkGlass) 0.24f else 0.20f),
                            0.25f to Color.White.copy(alpha = if (!isDarkGlass) 0.34f else 0.10f),
                            0.50f to Color.White.copy(alpha = if (!isDarkGlass) 0.20f else 0.06f),
                            0.78f to Color(0xFFE7CA98).copy(alpha = if (!isDarkGlass) 0.22f else 0.18f),
                            1.0f to Color(0xFFD99F4B).copy(alpha = if (!isDarkGlass) 0.24f else 0.20f)
                        ),
                        shape = CircleShape
                    )
            )

            // Subtle Film Grain Texture
            Canvas(modifier = Modifier.matchParentSize()) {
                val tileW = grainBitmap.width
                val tileH = grainBitmap.height
                var y = 0
                while (y < size.height.roundToInt()) {
                    var x = 0
                    while (x < size.width.roundToInt()) {
                        drawImage(
                            image = grainBitmap,
                            dstOffset = IntOffset(x, y),
                            dstSize = IntSize(tileW, tileH),
                            alpha = 0.025f
                        )
                        x += tileW
                    }
                    y += tileH
                }
            }
        }
        content()
    }
}

private fun buildListenGlassGrainBitmap(sizePx: Int): ImageBitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sizePx * sizePx)
    var seed = 0x5A17C93B
    for (i in pixels.indices) {
        seed = seed * 1664525 + 1013904223
        val v = (seed ushr 24) and 0xFF
        val alpha = if (v > 128) (v - 128) / 2 else (128 - v) / 3
        val lum = if (v > 128) 255 else 24
        pixels[i] = (alpha shl 24) or (lum shl 16) or (lum shl 8) or lum
    }
    bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    return bmp.asImageBitmap()
}

internal fun Color.contrastContentColor(): Color {
    return if (this.luminance() > 0.42f) Color(0xFF0A0F18) else Color.White
}

