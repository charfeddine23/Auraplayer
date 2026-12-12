package com.example.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import kotlin.math.min

enum class LiquidGlassPreset(
    val titleEn: String,
    val titleAr: String,
    val blurDp: Float,
    val refractionPx: Float,
    val specularRim: Float,
    val tintScrim: Float,
    val accentGlow: Float,
    val dispersion: Float
) {
    SUBTLE(
        titleEn = "Soft Mist",
        titleAr = "ضبابي ناعم",
        blurDp = 12f,
        refractionPx = 9f,
        specularRim = 0.50f,
        tintScrim = 0.28f,
        accentGlow = 0.16f,
        dispersion = 0.14f
    ),
    STANDARD(
        titleEn = "Liquid Gold",
        titleAr = "الذهبي السائل",
        blurDp = 18f,
        refractionPx = 16f,
        specularRim = 0.72f,
        tintScrim = 0.34f,
        accentGlow = 0.24f,
        dispersion = 0.28f
    ),
    ULTRA(
        titleEn = "Crystal Lens",
        titleAr = "عدسة بلورية",
        blurDp = 24f,
        refractionPx = 24f,
        specularRim = 0.90f,
        tintScrim = 0.38f,
        accentGlow = 0.34f,
        dispersion = 0.42f
    )
}

@Immutable
data class LiquidGlassConfig(
    val enabled: Boolean = true,
    val cornerRadiusDp: Float = 20f,
    val blurIntensityDp: Float = 18f,
    val refractionPx: Float = 16f,
    val specularRim: Float = 0.72f,
    val tintScrim: Float = 0.34f,
    val accentGlow: Float = 0.24f,
    val edgeFalloff: Float = 0.65f,
    val lensZoom: Float = 1.03f,
    val refractionCurve: Float = 1.35f,
    val dispersion: Float = 0.28f,
    val preset: LiquidGlassPreset = LiquidGlassPreset.STANDARD
) {
    companion object {
        fun fromPreset(
            enabled: Boolean = true,
            preset: LiquidGlassPreset = LiquidGlassPreset.STANDARD,
            cornerRadiusDp: Float = 20f
        ): LiquidGlassConfig = LiquidGlassConfig(
            enabled = enabled,
            cornerRadiusDp = cornerRadiusDp,
            blurIntensityDp = preset.blurDp,
            refractionPx = preset.refractionPx,
            specularRim = preset.specularRim,
            tintScrim = preset.tintScrim,
            accentGlow = preset.accentGlow,
            edgeFalloff = 0.65f,
            lensZoom = 1.03f,
            refractionCurve = 1.35f,
            dispersion = preset.dispersion,
            preset = preset
        )
    }
}

@Immutable
data class LiquidGlassBackdropHolder(
    val layer: GraphicsLayer? = null,
    val originInRoot: Offset = Offset.Zero
)

val LocalLiquidGlassConfig = staticCompositionLocalOf { LiquidGlassConfig() }
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropHolder?> { null }
val LocalMinGlassOpacity = staticCompositionLocalOf { 0f }

private const val LIQUID_GLASS_REFRACTION_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float cornerRadius;
uniform float refractionPx;
uniform float edgeFalloff;
uniform float lensZoom;
uniform float refractionCurve;
uniform float dispersion;

float sdRoundedBox(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 fragCoord) {
    float2 safeRes = max(resolution, float2(2.0));
    float2 halfSize = safeRes * 0.5;
    float safeRadius = clamp(cornerRadius, 1.0, min(halfSize.x, halfSize.y));
    float2 centered = fragCoord - halfSize;
    float dist = sdRoundedBox(centered, halfSize, safeRadius);

    float rimBand = max(safeRadius * 0.90, 20.0);
    float edgeDepth = clamp(-dist, 0.0, rimBand);
    float edgeNorm = 1.0 - smoothstep(0.0, rimBand, edgeDepth);
    float curvedRim = pow(edgeNorm, max(refractionCurve, 0.35));

    float eps = 1.5;
    float nx = sdRoundedBox(centered + float2(eps, 0.0), halfSize, safeRadius)
             - sdRoundedBox(centered - float2(eps, 0.0), halfSize, safeRadius);
    float ny = sdRoundedBox(centered + float2(0.0, eps), halfSize, safeRadius)
             - sdRoundedBox(centered - float2(0.0, eps), halfSize, safeRadius);
    float2 grad = float2(nx, ny);
    float gradLen = length(grad);
    float2 normal = gradLen > 0.0001 ? (grad / gradLen) : float2(0.0);

    float2 zoomedCoord = halfSize + (centered / max(lensZoom, 0.85));
    float falloffScale = mix(1.0, 0.48, clamp(edgeFalloff, 0.0, 1.0));
    float2 refractOffset = -normal * (refractionPx * curvedRim * falloffScale);
    float2 baseSample = mix(fragCoord, zoomedCoord, 1.0 - edgeNorm * 0.35) + refractOffset;
    float dispShift = dispersion * refractionPx * 0.24 * curvedRim;

    float2 maxCoord = safeRes - float2(1.0);
    float2 coordR = clamp(baseSample + normal * dispShift, float2(0.0), maxCoord);
    float2 coordG = clamp(baseSample, float2(0.0), maxCoord);
    float2 coordB = clamp(baseSample - normal * dispShift, float2(0.0), maxCoord);

    half r = content.eval(coordR).r;
    half g = content.eval(coordG).g;
    half b = content.eval(coordB).b;
    half a = content.eval(coordG).a;
    return half4(r, g, b, a);
}
"""

private fun buildLiquidGlassRenderEffect(
    config: LiquidGlassConfig,
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    blurRadiusPx: Float
): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    if (widthPx < 4f || heightPx < 4f) return null

    val clampedBlur = blurRadiusPx.coerceIn(0f, 72f)
    val blurEffect = if (clampedBlur >= 0.75f) {
        runCatching {
            android.graphics.RenderEffect.createBlurEffect(
                clampedBlur,
                clampedBlur,
                android.graphics.Shader.TileMode.CLAMP
            )
        }.getOrNull()
    } else {
        null
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && config.refractionPx > 0.5f) {
        val shaderEffect = runCatching {
            val shader = RuntimeShader(LIQUID_GLASS_REFRACTION_AGSL)
            shader.setFloatUniform("resolution", widthPx, heightPx)
            shader.setFloatUniform(
                "cornerRadius",
                cornerRadiusPx.coerceIn(1f, min(widthPx, heightPx) * 0.5f)
            )
            shader.setFloatUniform("refractionPx", config.refractionPx.coerceIn(0f, 48f))
            shader.setFloatUniform("edgeFalloff", config.edgeFalloff.coerceIn(0f, 1f))
            shader.setFloatUniform("lensZoom", config.lensZoom.coerceIn(0.95f, 1.15f))
            shader.setFloatUniform("refractionCurve", config.refractionCurve.coerceIn(0.5f, 2.5f))
            shader.setFloatUniform("dispersion", config.dispersion.coerceIn(0f, 1f))
            val refract = android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "content")
            if (blurEffect != null) {
                android.graphics.RenderEffect.createChainEffect(refract, blurEffect)
            } else {
                refract
            }
        }.getOrNull()
        if (shaderEffect != null) {
            return shaderEffect.asComposeRenderEffect()
        }
    }

    return blurEffect?.asComposeRenderEffect()
}

private fun DrawScope.drawLiquidGlassOverlay(
    config: LiquidGlassConfig,
    aura: AuraPalette,
    tintColor: Color?,
    accentColor: Color?,
    isCircle: Boolean,
    cornerRadiusPx: Float,
    hasBackdrop: Boolean,
    effectiveMinOpacity: Float
) {
    val isDark = aura.isDark || (tintColor != null && tintColor != Color.Transparent &&
        (tintColor.red * 0.299f + tintColor.green * 0.587f + tintColor.blue * 0.114f) < 0.35f)
    val baseTint = when {
        tintColor != null && tintColor != Color.Transparent -> tintColor
        isDark -> Color(0xFF14110E)
        else -> Color(0xFFFDFBF7)
    }
    val resolvedAccent = accentColor ?: aura.accentGold

    val glassBaseAlpha = when {
        hasBackdrop -> {
            val target = if (isDark) (0.48f + config.tintScrim * 0.58f) else (0.62f + config.tintScrim * 0.42f)
            maxOf(target, effectiveMinOpacity).coerceIn(0.32f, 0.96f)
        }
        else -> {
            val target = if (isDark) (0.76f + config.tintScrim * 0.30f) else (0.86f + config.tintScrim * 0.20f)
            maxOf(target, effectiveMinOpacity).coerceIn(0.68f, 0.98f)
        }
    }

    // 1. Frosted obsidian / warm ivory translucent body
    drawRect(color = baseTint.copy(alpha = glassBaseAlpha))

    // 2. Subtle Watch Champagne Gold internal luminous glow (top-left depth sheen)
    val glowStrength = config.accentGlow.coerceIn(0f, 0.6f)
    if (glowStrength > 0.01f) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    resolvedAccent.copy(alpha = (if (isDark) 0.16f else 0.11f) * (glowStrength / 0.24f).coerceIn(0.35f, 1.4f)),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.18f, size.height * 0.08f),
                radius = maxOf(size.maxDimension * 0.85f, 1f)
            )
        )
    }

    // 3. Curved Glass Specular Top-Lip Sheen
    val rimStrength = config.specularRim.coerceIn(0f, 1f)
    if (rimStrength > 0.02f) {
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = (if (isDark) 0.16f else 0.46f) * rimStrength),
                0.36f to Color.White.copy(alpha = (if (isDark) 0.03f else 0.14f) * rimStrength),
                0.78f to Color.Transparent,
                1.0f to resolvedAccent.copy(alpha = (if (isDark) 0.07f else 0.05f) * rimStrength)
            )
        )
    }

    // 4. Specular Bevel Rim Stroke (Top ivory-gold lip fading into subtle obsidian/stone rim)
    val strokePx = 1.1.dp.toPx()
    val halfStroke = strokePx * 0.5f
    val borderBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color.White.copy(alpha = (if (isDark) 0.42f else 0.92f) * rimStrength.coerceAtLeast(0.35f)),
            0.28f to resolvedAccent.copy(alpha = (if (isDark) 0.36f else 0.42f) * rimStrength.coerceAtLeast(0.4f)),
            0.68f to (if (isDark) Color.White else aura.borderSubtle).copy(alpha = if (isDark) 0.10f else 0.36f),
            1.0f to resolvedAccent.copy(alpha = (if (isDark) 0.28f else 0.32f) * rimStrength.coerceAtLeast(0.35f))
        ),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    val effectiveRadius = if (isCircle) min(size.width, size.height) * 0.5f else cornerRadiusPx
    drawRoundRect(
        brush = borderBrush,
        topLeft = Offset(halfStroke, halfStroke),
        size = Size(
            (size.width - strokePx).coerceAtLeast(1f),
            (size.height - strokePx).coerceAtLeast(1f)
        ),
        cornerRadius = CornerRadius(effectiveRadius, effectiveRadius),
        style = Stroke(width = strokePx)
    )
}

fun LiquidGlassConfig.resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float {
    if (!enabled) return defaultDp
    val delta = (cornerRadiusDp - 20f) * 0.45f
    return (defaultDp + delta).coerceIn(minDp, maxDp)
}

@Composable
fun resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float = LocalLiquidGlassConfig.current.resolvedCornerDp(defaultDp, minDp, maxDp)

fun Modifier.liquidGlassSurface(
    config: LiquidGlassConfig = LiquidGlassConfig(),
    cornerRadiusDp: Float = 18f,
    tintColor: Color? = null,
    accentColor: Color? = null,
    isCircle: Boolean = false,
    useBackdropCapture: Boolean = false,
    minOpacity: Float? = null
): Modifier = composed {
    if (!config.enabled) return@composed this

    val aura = MaterialTheme.aura
    val backdropHolder = LocalLiquidGlassBackdrop.current
    val powerSave = LocalAuraPowerSave.current
    val effectiveMinOpacity = (minOpacity ?: LocalMinGlassOpacity.current).coerceIn(0f, 1f)
    val density = LocalDensity.current

    val resolvedRadiusDp = if (isCircle) cornerRadiusDp else config.resolvedCornerDp(cornerRadiusDp, 8f, 38f)
    val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(resolvedRadiusDp.dp)

    val canSampleBackdrop = useBackdropCapture &&
        backdropHolder?.layer != null &&
        !powerSave.isUltraBatterySaverActive

    var boxPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var boxSizePx by remember { mutableStateOf(IntSize.Zero) }
    val filteredBackdropLayer = rememberGraphicsLayer()

    val blurPx = with(density) { config.blurIntensityDp.dp.toPx() }
    val cornerPx = with(density) { resolvedRadiusDp.dp.toPx() }
    val composeEffect = remember(
        canSampleBackdrop,
        boxSizePx,
        cornerPx,
        blurPx,
        config.refractionPx,
        config.edgeFalloff,
        config.lensZoom,
        config.refractionCurve,
        config.dispersion
    ) {
        if (!canSampleBackdrop) null
        else buildLiquidGlassRenderEffect(
            config = config,
            widthPx = boxSizePx.width.toFloat(),
            heightPx = boxSizePx.height.toFloat(),
            cornerRadiusPx = cornerPx,
            blurRadiusPx = blurPx
        )
    }

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            boxPosInRoot = coords.positionInRoot()
            boxSizePx = coords.size
        }
        .drawWithContent {
            val layer = backdropHolder?.layer
            val shouldSampleNow = canSampleBackdrop &&
                layer != null &&
                size.width >= 2f &&
                size.height >= 2f

            if (shouldSampleNow && layer != null) {
                filteredBackdropLayer.clip = true
                filteredBackdropLayer.renderEffect = composeEffect
                filteredBackdropLayer.record {
                    translate(
                        left = backdropHolder.originInRoot.x - boxPosInRoot.x,
                        top = backdropHolder.originInRoot.y - boxPosInRoot.y
                    ) {
                        drawLayer(layer)
                    }
                }
                drawLayer(filteredBackdropLayer)
            }

            drawLiquidGlassOverlay(
                config = config,
                aura = aura,
                tintColor = tintColor,
                accentColor = accentColor,
                isCircle = isCircle,
                cornerRadiusPx = cornerPx,
                hasBackdrop = shouldSampleNow,
                effectiveMinOpacity = effectiveMinOpacity
            )

            drawContent()
        }
}

@Composable
fun LiquidGlassBackdropSurface(
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 18f,
    isCircle: Boolean = false,
    tintColor: Color? = null,
    accentColor: Color? = null,
    useBackdropCapture: Boolean = false,
    minOpacity: Float = LocalMinGlassOpacity.current,
    content: @Composable BoxScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val backdropHolder = LocalLiquidGlassBackdrop.current
    val powerSave = LocalAuraPowerSave.current
    val density = LocalDensity.current
    val effectiveMinOpacity = minOpacity.coerceIn(0f, 1f)

    if (!config.enabled) {
        val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(cornerRadiusDp.dp)
        val bg = tintColor ?: aura.surfaceCard
        val resolvedBg = if (effectiveMinOpacity > 0f && bg != Color.Transparent && bg.alpha >= 0.45f) {
            bg.copy(alpha = maxOf(bg.alpha, effectiveMinOpacity))
        } else {
            bg
        }
        Surface(
            shape = shape,
            color = resolvedBg,
            border = BorderStroke(0.8.dp, (accentColor ?: aura.borderSubtle).copy(alpha = 0.45f)),
            modifier = modifier
        ) {
            Box(content = content)
        }
        return
    }

    val resolvedRadiusDp = if (isCircle) cornerRadiusDp else config.resolvedCornerDp(cornerRadiusDp, 8f, 38f)
    val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(resolvedRadiusDp.dp)
    val canSampleBackdrop = useBackdropCapture &&
        backdropHolder?.layer != null &&
        !powerSave.isUltraBatterySaverActive

    var boxPosInRoot by remember { mutableStateOf(Offset.Zero) }
    var boxSizePx by remember { mutableStateOf(IntSize.Zero) }
    val blurPx = with(density) { config.blurIntensityDp.dp.toPx() }
    val cornerPx = with(density) { resolvedRadiusDp.dp.toPx() }

    val composeEffect = remember(
        canSampleBackdrop,
        boxSizePx,
        cornerPx,
        blurPx,
        config.refractionPx,
        config.edgeFalloff,
        config.lensZoom,
        config.refractionCurve,
        config.dispersion
    ) {
        if (!canSampleBackdrop) null
        else buildLiquidGlassRenderEffect(
            config = config,
            widthPx = boxSizePx.width.toFloat(),
            heightPx = boxSizePx.height.toFloat(),
            cornerRadiusPx = cornerPx,
            blurRadiusPx = blurPx
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .onGloballyPositioned { coords ->
                boxPosInRoot = coords.positionInRoot()
                boxSizePx = coords.size
            }
    ) {
        val backdropLayer = backdropHolder?.layer
        if (canSampleBackdrop && backdropLayer != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        clip = true
                        if (composeEffect != null) {
                            renderEffect = composeEffect
                        }
                    }
                    .drawBehind {
                        translate(
                            left = backdropHolder.originInRoot.x - boxPosInRoot.x,
                            top = backdropHolder.originInRoot.y - boxPosInRoot.y
                        ) {
                            drawLayer(backdropLayer)
                        }
                    }
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawLiquidGlassOverlay(
                        config = config,
                        aura = aura,
                        tintColor = tintColor,
                        accentColor = accentColor,
                        isCircle = isCircle,
                        cornerRadiusPx = cornerPx,
                        hasBackdrop = canSampleBackdrop && backdropLayer != null,
                        effectiveMinOpacity = effectiveMinOpacity
                    )
                }
        )

        content()
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    defaultRadiusDp: Float = 18f,
    minGlassRadiusDp: Float = 10f,
    maxGlassRadiusDp: Float = 32f,
    fallbackColor: Color = MaterialTheme.aura.surfaceCard,
    fallbackBorder: BorderStroke? = BorderStroke(0.8.dp, MaterialTheme.aura.borderSubtle),
    tonalElevation: Dp = 0.dp,
    useAgslBackdrop: Boolean = false,
    useBackdropCapture: Boolean = useAgslBackdrop,
    tintColor: Color? = null,
    accentColor: Color? = null,
    minOpacity: Float = LocalMinGlassOpacity.current,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    val effectiveMin = minOpacity.coerceIn(0f, 1f)

    if (!config.enabled) {
        val shape = RoundedCornerShape(defaultRadiusDp.dp)
        val resolvedFallback = if (effectiveMin > 0f && fallbackColor != Color.Transparent && fallbackColor.alpha >= 0.45f) {
            fallbackColor.copy(alpha = maxOf(fallbackColor.alpha, effectiveMin))
        } else {
            fallbackColor
        }
        Surface(
            shape = shape,
            color = resolvedFallback,
            border = fallbackBorder,
            tonalElevation = tonalElevation,
            modifier = modifier
        ) {
            Box(content = content)
        }
        return
    }

    val resolvedCorner = config.resolvedCornerDp(defaultRadiusDp, minGlassRadiusDp, maxGlassRadiusDp)
    val resolvedTint = tintColor ?: fallbackColor.takeIf { it != Color.Transparent && it != Color.Unspecified }
    LiquidGlassBackdropSurface(
        config = config,
        cornerRadiusDp = resolvedCorner,
        isCircle = false,
        tintColor = resolvedTint,
        accentColor = accentColor,
        useBackdropCapture = useBackdropCapture,
        minOpacity = effectiveMin,
        modifier = modifier,
        content = content
    )
}

fun Modifier.glassContainer(
    defaultRadiusDp: Float = 18f,
    isCircle: Boolean = false,
    fallbackBg: Color = Color.Unspecified,
    fallbackBorder: BorderStroke? = null,
    tintColor: Color? = null,
    accentColor: Color? = null,
    useBackdropCapture: Boolean = false,
    minOpacity: Float? = null
): Modifier = composed {
    val aura = MaterialTheme.aura
    val config = LocalLiquidGlassConfig.current
    val effectiveMin = (minOpacity ?: LocalMinGlassOpacity.current).coerceIn(0f, 1f)

    if (!config.enabled) {
        val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(defaultRadiusDp.dp)
        val rawBg = if (fallbackBg == Color.Unspecified) aura.surfaceCard else fallbackBg
        val bg = if (effectiveMin > 0f && rawBg != Color.Transparent && rawBg.alpha >= 0.45f) {
            rawBg.copy(alpha = maxOf(rawBg.alpha, effectiveMin))
        } else {
            rawBg
        }
        return@composed this
            .clip(shape)
            .background(bg, shape)
            .then(if (fallbackBorder != null) Modifier.border(fallbackBorder, shape) else Modifier)
    }

    val resolvedTint = when {
        tintColor != null && tintColor != Color.Unspecified -> tintColor
        fallbackBg != Color.Unspecified && fallbackBg != Color.Transparent -> fallbackBg
        else -> null
    }
    this.liquidGlassSurface(
        config = config,
        cornerRadiusDp = defaultRadiusDp,
        tintColor = resolvedTint,
        accentColor = accentColor,
        isCircle = isCircle,
        useBackdropCapture = useBackdropCapture,
        minOpacity = effectiveMin
    )
}

@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.aura.dialogBg,
    accentColor: Color? = null,
    properties: DialogProperties = DialogProperties()
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val resolvedAccent = accentColor ?: aura.accentGold
    val safeContainer = if (containerColor != Color.Transparent) {
        val floor = if (glassConfig.enabled) 0.92f else 0.96f
        containerColor.copy(alpha = maxOf(containerColor.alpha, floor))
    } else {
        containerColor
    }
    val dialogBorder = if (glassConfig.enabled) {
        BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (aura.isDark) 0.30f else 0.85f),
                    resolvedAccent.copy(alpha = 0.42f),
                    resolvedAccent.copy(alpha = 0.16f)
                )
            )
        )
    } else {
        null
    }
    CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier.then(
                if (dialogBorder != null) {
                    Modifier.border(
                        dialogBorder,
                        RoundedCornerShape(glassConfig.resolvedCornerDp(28f, 18f, 32f).dp)
                    )
                } else {
                    Modifier
                }
            ),
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            shape = RoundedCornerShape(glassConfig.resolvedCornerDp(28f, 18f, 32f).dp),
            containerColor = safeContainer,
            properties = properties
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor: Color = MaterialTheme.aura.dialogBg,
    contentColor: Color = MaterialTheme.aura.textPrimary,
    accentColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val resolvedAccent = accentColor ?: aura.accentGold
    val safeContainer = if (containerColor != Color.Transparent) {
        val floor = if (glassConfig.enabled) 0.92f else 0.96f
        containerColor.copy(alpha = maxOf(containerColor.alpha, floor))
    } else {
        containerColor
    }
    val topCornerDp = glassConfig.resolvedCornerDp(26f, 16f, 34f)
    CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = topCornerDp.dp, topEnd = topCornerDp.dp),
            containerColor = safeContainer,
            contentColor = contentColor,
            modifier = modifier.then(
                if (glassConfig.enabled) {
                    Modifier.border(
                        width = 0.9.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                resolvedAccent.copy(alpha = 0.42f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(topStart = topCornerDp.dp, topEnd = topCornerDp.dp)
                    )
                } else {
                    Modifier
                }
            ),
            content = content
        )
    }
}
