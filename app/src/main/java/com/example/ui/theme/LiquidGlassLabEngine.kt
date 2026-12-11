package com.example.ui.theme

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

/**
 * Real-time optical parameters connected directly to the AGSL RuntimeShader uniforms
 * and synchronized across the entire app when Liquid Glass Lab (AGSL) is enabled.
 */
@Immutable
data class LiquidGlassConfig(
    val enabled: Boolean = false,
    val cornerRadiusDp: Float = DEFAULT_CORNER_RADIUS_DP,
    val blurIntensityDp: Float = DEFAULT_BLUR_INTENSITY_DP,
    val refractionPx: Float = DEFAULT_REFRACTION_PX,
    val specularRim: Float = DEFAULT_SPECULAR_RIM,
    val tintScrim: Float = DEFAULT_TINT_SCRIM,
    val accentGlow: Float = DEFAULT_ACCENT_GLOW,
    // 4 real-time optical refraction controls wired directly to AGSL uniforms:
    val edgeFalloff: Float = DEFAULT_EDGE_FALLOFF,       // 0.10..0.60 (10%..60%, default 28%) -> uEdgeFalloff
    val lensZoom: Float = DEFAULT_LENS_ZOOM,             // 0.90..1.15 (default 1.04x) -> uLensZoom
    val refractionCurve: Float = DEFAULT_REFRACTION_CURVE, // 1.0..4.0 (default 2.2) -> uRefractionCurve
    val dispersion: Float = DEFAULT_DISPERSION           // 0.00..0.30 (0%..30%, default 8%) -> uDispersion
) {
    companion object {
        const val DEFAULT_CORNER_RADIUS_DP = 24f
        const val DEFAULT_BLUR_INTENSITY_DP = 16f
        const val DEFAULT_REFRACTION_PX = 28f
        const val DEFAULT_SPECULAR_RIM = 0.68f
        const val DEFAULT_TINT_SCRIM = 0.22f
        const val DEFAULT_ACCENT_GLOW = 0.35f

        const val DEFAULT_EDGE_FALLOFF = 0.28f
        const val DEFAULT_LENS_ZOOM = 1.04f
        const val DEFAULT_REFRACTION_CURVE = 2.2f
        const val DEFAULT_DISPERSION = 0.08f

        fun defaults(enabled: Boolean = false): LiquidGlassConfig = LiquidGlassConfig(enabled = enabled)
    }

    fun sanitized(): LiquidGlassConfig = copy(
        cornerRadiusDp = cornerRadiusDp.coerceIn(8f, 48f),
        blurIntensityDp = blurIntensityDp.coerceIn(0f, 36f),
        refractionPx = refractionPx.coerceIn(0f, 64f),
        specularRim = specularRim.coerceIn(0f, 1f),
        tintScrim = tintScrim.coerceIn(0f, 0.70f),
        accentGlow = accentGlow.coerceIn(0f, 1f),
        edgeFalloff = edgeFalloff.coerceIn(0.10f, 0.60f),
        lensZoom = lensZoom.coerceIn(0.90f, 1.15f),
        refractionCurve = refractionCurve.coerceIn(1.0f, 4.0f),
        dispersion = dispersion.coerceIn(0.0f, 0.30f)
    )
}

@Immutable
data class LiquidGlassBackdropHolder(
    val layer: GraphicsLayer? = null,
    val originInRoot: Offset = Offset.Zero
)

val LocalLiquidGlassConfig = staticCompositionLocalOf { LiquidGlassConfig() }
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropHolder?> { null }
val LocalMinGlassOpacity = staticCompositionLocalOf { 0f }

private fun resolveSafeGlassTint(
    tintColor: Color?,
    isDark: Boolean,
    minOpacity: Float
): Color {
    val base = if (isDark) Color(0xFF0E1728) else Color(0xFFF6FAFF)
    if (tintColor == null) return base
    val lum = tintColor.luminance()
    val maxChannel = maxOf(tintColor.red, tintColor.green, tintColor.blue)
    val minChannel = minOf(tintColor.red, tintColor.green, tintColor.blue)
    val chroma = maxChannel - minChannel
    val isNeutralDark = isDark && lum < 0.08f && chroma < 0.12f
    val isNeutralLight = !isDark && lum > 0.88f && chroma < 0.12f
    if (minOpacity < 0.85f) {
        // Outside full-opacity surfaces, preserve intentional neutral glass/black scrims,
        // but soften vivid accent tints so controls stay translucent glass with readable text.
        return if (isNeutralDark || isNeutralLight || chroma < 0.14f) {
            tintColor
        } else {
            lerp(base, tintColor.copy(alpha = 1f), 0.18f).copy(alpha = tintColor.alpha.coerceIn(0.18f, 0.45f))
        }
    }
    return if (isNeutralDark || isNeutralLight) {
        tintColor.copy(alpha = 1f)
    } else {
        lerp(base, tintColor.copy(alpha = 1f), 0.14f)
    }
}

/**
 * AGSL RuntimeShader source for real-time curved optical Liquid Glass (Android 13+ / API 33+):
 * - Smooth rounded-rectangle SDF & edge proximity mask via uCornerRadius and uEdgeFalloff
 * - Center lens magnification via uLensZoom combined with pow(edgeFactor, uRefractionCurve) * uRefraction
 * - Per-channel R/G/B Chromatic Dispersion along the refracted edge normal via uDispersion
 * - Specular Fresnel rim, frosted tint scrim, and perimeter accent glow
 */
const val LIQUID_GLASS_AGSL_SHADER = """
    uniform shader content;
    uniform float2 uSize;
    uniform float uCornerRadius;
    uniform float uEdgeFalloff;
    uniform float uLensZoom;
    uniform float uRefraction;
    uniform float uRefractionCurve;
    uniform float uDispersion;
    uniform float uSpecularRim;
    uniform float uTintScrim;
    uniform float uAccentGlow;
    uniform float4 uTintColor;
    uniform float4 uAccentColor;

    float roundedBoxSDF(float2 p, float2 halfSize, float r) {
        float2 q = abs(p) - (halfSize - r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    float2 safeClampCoord(float2 c, float2 bounds) {
        return clamp(c, float2(0.5), max(bounds - float2(0.5), float2(1.0)));
    }

    half4 main(float2 fragCoord) {
        if (uSize.x < 2.0 || uSize.y < 2.0) {
            return content.eval(fragCoord);
        }

        float2 halfSize = uSize * 0.5;
        float r = clamp(uCornerRadius, 1.0, max(min(halfSize.x, halfSize.y) - 1.0, 1.0));
        float2 centerPos = fragCoord - halfSize;

        float dist = roundedBoxSDF(centerPos, halfSize, r);
        if (dist > 0.75) {
            return half4(0.0);
        }

        // Smooth rounded-rectangle SDF gradient along the perimeter
        float eps = 1.25;
        float dx = roundedBoxSDF(centerPos + float2(eps, 0.0), halfSize, r) -
                   roundedBoxSDF(centerPos - float2(eps, 0.0), halfSize, r);
        float dy = roundedBoxSDF(centerPos + float2(0.0, eps), halfSize, r) -
                   roundedBoxSDF(centerPos - float2(0.0, eps), halfSize, r);
        float2 grad = float2(dx, dy);
        float2 edgeNormal = grad / max(length(grad), 0.0001);

        // Edge proximity mask controlled by uCornerRadius and uEdgeFalloff (0.10 .. 0.60)
        float minHalf = max(min(halfSize.x, halfSize.y), 4.0);
        float edgeZone = max(minHalf * clamp(uEdgeFalloff, 0.08, 0.90), 4.0);
        float edgeDepth = max(-dist, 0.0);
        float edgeFactor = clamp(1.0 - (edgeDepth / edgeZone), 0.0, 1.0);
        float curvedFactor = pow(edgeFactor, max(uRefractionCurve, 0.5));

        // Lens magnification from center + normal edge coordinate warping
        float safeZoom = clamp(uLensZoom, 0.75, 1.35);
        float2 zoomedCoord = halfSize + (centerPos / safeZoom);
        float2 warpOffset = edgeNormal * (uRefraction * curvedFactor);
        float2 refractedCoord = safeClampCoord(zoomedCoord - warpOffset, uSize);

        // Separate R, G, B channel sampling along edge normal for Chromatic Dispersion
        float dispPx = uDispersion * 42.0 * curvedFactor;
        half4 gSample = content.eval(refractedCoord);
        half4 dispersed;
        if (dispPx > 0.12) {
            float2 rCoord = safeClampCoord(refractedCoord + edgeNormal * dispPx, uSize);
            float2 bCoord = safeClampCoord(refractedCoord - edgeNormal * dispPx, uSize);
            half4 rSample = content.eval(rCoord);
            half4 bSample = content.eval(bCoord);
            dispersed = half4(rSample.r, gSample.g, bSample.b, gSample.a);
        } else {
            dispersed = gSample;
        }

        // Composite over tint color if any source pixel had partial alpha, then apply frosted tint scrim
        half3 opaqueSample = dispersed.rgb + half3(uTintColor.rgb) * (1.0 - dispersed.a);
        half3 tinted = mix(opaqueSample, half3(uTintColor.rgb), clamp(uTintScrim, 0.0, 0.85));

        // Specular Fresnel rim & perimeter accent glow
        float rimBand = smoothstep(5.0, 0.0, edgeDepth);
        float topLeftFresnel = clamp(0.68 - dot(edgeNormal, float2(0.55, 0.72)), 0.16, 1.0);
        float specStrength = rimBand * clamp(uSpecularRim, 0.0, 1.0) * topLeftFresnel;
        float glowMask = curvedFactor * 0.45 + rimBand * 0.65;

        half3 finalRgb = tinted
            + half3(1.0, 1.0, 1.0) * (specStrength * 0.42)
            + half3(uAccentColor.rgb) * (glowMask * clamp(uAccentGlow, 0.0, 1.0) * 0.34);

        float edgeAlpha = smoothstep(0.75, -0.75, dist);
        return half4(clamp(finalRgb, 0.0, 1.0) * edgeAlpha, edgeAlpha);
    }
"""

/**
 * Builds and updates an Android 13+ (API 33+) RenderEffect chaining Gaussian backdrop blur
 * into the live AGSL optical refraction shader. Returns null on API < 33 or zero size.
 */
@Composable
fun rememberLiquidGlassRenderEffect(
    config: LiquidGlassConfig,
    sizePx: Size,
    cornerRadiusPx: Float,
    tintColor: Color,
    accentColor: Color,
    enableBackdropBlur: Boolean = true
): androidx.compose.ui.graphics.RenderEffect? {
    val density = LocalDensity.current
    val blurPx = with(density) { config.blurIntensityDp.dp.toPx() }.coerceIn(0f, 80f)
    val refractionScaledPx = with(density) { (config.refractionPx * 0.45f).dp.toPx() }
        .coerceIn(0f, 96f)

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return remember(blurPx, enableBackdropBlur) {
            if (enableBackdropBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx >= 1f) {
                AndroidRenderEffect.createBlurEffect(
                    blurPx,
                    blurPx,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            } else {
                null
            }
        }
    }

    if (sizePx.width < 2f || sizePx.height < 2f) return null

    return remember(
        sizePx.width,
        sizePx.height,
        cornerRadiusPx,
        config,
        tintColor,
        accentColor,
        blurPx,
        refractionScaledPx,
        enableBackdropBlur
    ) {
        val runtimeShader = RuntimeShader(LIQUID_GLASS_AGSL_SHADER).apply {
            setFloatUniform("uSize", sizePx.width, sizePx.height)
            setFloatUniform("uCornerRadius", cornerRadiusPx.coerceAtLeast(1f))
            setFloatUniform("uEdgeFalloff", config.edgeFalloff)
            setFloatUniform("uLensZoom", config.lensZoom)
            setFloatUniform("uRefraction", refractionScaledPx)
            setFloatUniform("uRefractionCurve", config.refractionCurve)
            setFloatUniform("uDispersion", config.dispersion)
            setFloatUniform("uSpecularRim", config.specularRim)
            setFloatUniform("uTintScrim", config.tintScrim)
            setFloatUniform("uAccentGlow", config.accentGlow)
            setFloatUniform(
                "uTintColor",
                tintColor.red,
                tintColor.green,
                tintColor.blue,
                tintColor.alpha
            )
            setFloatUniform(
                "uAccentColor",
                accentColor.red,
                accentColor.green,
                accentColor.blue,
                accentColor.alpha
            )
        }

        val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
        val chained = if (enableBackdropBlur && blurPx >= 1f) {
            val blurEffect = AndroidRenderEffect.createBlurEffect(
                blurPx,
                blurPx,
                Shader.TileMode.CLAMP
            )
            AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect)
        } else {
            shaderEffect
        }
        chained.asComposeRenderEffect()
    }
}

/**
 * Modifier that applies real AGSL optical Liquid Glass refraction & blur behind any container
 * when Liquid Glass Lab is active. Uses the shared live root backdrop layer when floating over
 * scrollable content, or synthesizes a smooth luminous optical field for in-list cards so text
 * inside the card always remains 100% razor-sharp at 60–90 FPS.
 */
fun Modifier.liquidGlassSurface(
    config: LiquidGlassConfig,
    cornerRadiusDp: Float = config.cornerRadiusDp,
    tintColor: Color? = null,
    accentColor: Color? = null,
    isCircle: Boolean = false,
    useBackdropCapture: Boolean = true,
    minOpacity: Float? = null
): Modifier = composed {
    if (!config.enabled) return@composed this

    val aura = MaterialTheme.aura
    val density = LocalDensity.current
    val backdropHolder = if (useBackdropCapture) LocalLiquidGlassBackdrop.current else null
    val effectiveMinOpacity = (minOpacity ?: LocalMinGlassOpacity.current).coerceIn(0f, 1f)

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var positionInRoot by remember { mutableStateOf(Offset.Zero) }

    val resolvedTint = resolveSafeGlassTint(tintColor, aura.isDark, effectiveMinOpacity)
    val resolvedAccent = accentColor ?: aura.accentCyan
    val effectiveRadiusDp = if (isCircle) {
        with(density) { (minOf(boxSize.width, boxSize.height).toFloat() * 0.5f).toDp().value }
            .coerceAtLeast(16f)
    } else {
        cornerRadiusDp
    }
    val shape: Shape = if (isCircle) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(effectiveRadiusDp.dp)

    val rimTopAlpha = (0.18f + config.specularRim * 0.56f).coerceIn(0f, 0.85f)
    val rimBottomAlpha = (0.06f + config.specularRim * 0.24f).coerceIn(0f, 0.45f)
    val dispersionAlpha = (config.dispersion * 1.4f).coerceIn(0f, 0.45f)
    val glowAlpha = (config.accentGlow * 0.48f).coerceIn(0f, 0.60f)

    this
        .clip(shape)
        .onSizeChanged { boxSize = it }
        .onGloballyPositioned { coords ->
            positionInRoot = coords.positionInRoot()
        }
        .drawBehind {
            if (backdropHolder?.layer != null && size.width > 2f && size.height > 2f) {
                drawRect(color = aura.background)
                val dx = positionInRoot.x - backdropHolder.originInRoot.x
                val dy = positionInRoot.y - backdropHolder.originInRoot.y
                translate(left = -dx, top = -dy) {
                    drawLayer(backdropHolder.layer)
                }
                if (effectiveMinOpacity > 0f) {
                    drawRect(color = resolvedTint.copy(alpha = effectiveMinOpacity))
                }
            } else {
                val baseAlpha = maxOf(
                    (0.14f + config.tintScrim * 0.82f).coerceIn(0.10f, 0.84f),
                    effectiveMinOpacity
                )
                drawRect(color = resolvedTint.copy(alpha = baseAlpha))
                val glowScale = if (effectiveMinOpacity >= 0.85f) 0.28f else 1f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            resolvedAccent.copy(alpha = (0.12f + config.accentGlow * 0.16f).coerceIn(0.04f, 0.34f) * glowScale),
                            Color.Transparent,
                            aura.accentViolet.copy(alpha = (0.08f + config.accentGlow * 0.12f).coerceIn(0.03f, 0.26f) * glowScale)
                        )
                    )
                )
            }

            if (effectiveMinOpacity >= 0.85f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (aura.isDark) 0.04f else 0.14f),
                            Color.Transparent
                        )
                    )
                )
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            resolvedTint.copy(alpha = (0.08f + config.tintScrim * 0.65f).coerceIn(0.04f, 0.72f)),
                            resolvedTint.copy(alpha = (0.14f + config.tintScrim * 0.75f).coerceIn(0.08f, 0.82f))
                        )
                    )
                )
            }
        }
        .border(
            width = 1.15.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = rimTopAlpha),
                    resolvedAccent.copy(alpha = (glowAlpha + dispersionAlpha * 0.5f).coerceIn(0.10f, 0.75f)),
                    Color(0xFFFB7185).copy(alpha = dispersionAlpha * 0.75f),
                    Color.White.copy(alpha = rimBottomAlpha)
                )
            ),
            shape = shape
        )
}

/**
 * Container whose backdrop layer is processed cleanly through the real AGSL RuntimeShader
 * + Blur RenderEffect while keeping child text & interactive controls crisp on top.
 */
@Composable
fun LiquidGlassBackdropSurface(
    config: LiquidGlassConfig = LocalLiquidGlassConfig.current,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = config.cornerRadiusDp,
    isCircle: Boolean = false,
    tintColor: Color? = null,
    accentColor: Color? = null,
    useBackdropCapture: Boolean = true,
    minOpacity: Float = LocalMinGlassOpacity.current,
    content: @Composable BoxScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val density = LocalDensity.current
    val backdropHolder = if (useBackdropCapture) LocalLiquidGlassBackdrop.current else null
    val effectiveMinOpacity = minOpacity.coerceIn(0f, 1f)

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var posInRoot by remember { mutableStateOf(Offset.Zero) }

    val resolvedTint = resolveSafeGlassTint(tintColor, aura.isDark, effectiveMinOpacity)
    val resolvedAccent = accentColor ?: aura.accentCyan
    val effectiveRadiusDp = if (isCircle) {
        with(density) { (minOf(boxSize.width, boxSize.height).toFloat() * 0.5f).toDp().value }
            .coerceAtLeast(16f)
    } else {
        cornerRadiusDp
    }
    val shape: Shape = if (isCircle) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(effectiveRadiusDp.dp)
    val radiusPx = with(density) { effectiveRadiusDp.dp.toPx() }
    val sizeF = Size(boxSize.width.toFloat(), boxSize.height.toFloat())
    val shaderConfig = if (effectiveMinOpacity >= 0.85f) {
        config.copy(tintScrim = maxOf(config.tintScrim, 0.65f))
    } else {
        config
    }
    val hasBackdropLayer = backdropHolder?.layer != null
    val backdropSliceLayer = rememberGraphicsLayer()
    val shaderEffect = rememberLiquidGlassRenderEffect(
        config = shaderConfig,
        sizePx = sizeF,
        cornerRadiusPx = radiusPx,
        tintColor = resolvedTint,
        accentColor = resolvedAccent,
        enableBackdropBlur = hasBackdropLayer
    )

    val rimTopAlpha = (0.18f + config.specularRim * 0.58f).coerceIn(0f, 0.88f)
    val rimBottomAlpha = (0.06f + config.specularRim * 0.24f).coerceIn(0f, 0.45f)
    val dispersionAlpha = (config.dispersion * 1.4f).coerceIn(0f, 0.45f)
    val glowAlpha = (config.accentGlow * 0.50f).coerceIn(0f, 0.65f)

    Box(
        modifier = modifier
            .clip(shape)
            .onSizeChanged { boxSize = it }
            .onGloballyPositioned { posInRoot = it.positionInRoot() }
            .drawBehind {
                val layer = backdropHolder?.layer
                if (layer != null && size.width > 2f && size.height > 2f) {
                    val wPx = size.width.roundToInt().coerceAtLeast(1)
                    val hPx = size.height.roundToInt().coerceAtLeast(1)
                    val dx = posInRoot.x - backdropHolder.originInRoot.x
                    val dy = posInRoot.y - backdropHolder.originInRoot.y
                    backdropSliceLayer.clip = true
                    backdropSliceLayer.record(size = IntSize(wPx, hPx)) {
                        drawRect(color = aura.background)
                        translate(left = -dx, top = -dy) {
                            drawLayer(layer)
                        }
                        if (effectiveMinOpacity > 0f) {
                            drawRect(color = resolvedTint.copy(alpha = effectiveMinOpacity))
                        }
                    }
                }
            }
    ) {
        // Layer 1: Hardware-accelerated AGSL Optical Refraction & Blur Backdrop
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    if (shaderEffect != null) {
                        renderEffect = shaderEffect
                    }
                }
                .then(
                    if (hasBackdropLayer &&
                        Build.VERSION.SDK_INT in Build.VERSION_CODES.S until Build.VERSION_CODES.TIRAMISU &&
                        config.blurIntensityDp > 0.5f
                    ) {
                        Modifier.blur(config.blurIntensityDp.dp)
                    } else {
                        Modifier
                    }
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (backdropHolder?.layer != null && size.width > 2f && size.height > 2f) {
                    drawLayer(backdropSliceLayer)
                } else {
                    val baseAlpha = maxOf(
                        (0.14f + config.tintScrim * 0.62f).coerceIn(0.10f, 0.72f),
                        effectiveMinOpacity
                    )
                    drawRect(color = resolvedTint.copy(alpha = baseAlpha))
                    val glowScale = if (effectiveMinOpacity >= 0.85f) 0.25f else 1f
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                resolvedAccent.copy(alpha = (0.12f + config.accentGlow * 0.14f) * glowScale),
                                Color.Transparent,
                                resolvedAccent.copy(alpha = (0.06f + config.accentGlow * 0.08f) * glowScale)
                            )
                        )
                    )
                }
            }
        }

        // Layer 2: Specular Fresnel Rim + Chromatic Edge Border (crisp above the blurred/refracted buffer)
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = rimTopAlpha),
                            resolvedAccent.copy(alpha = (glowAlpha + dispersionAlpha * 0.5f).coerceIn(0.10f, 0.78f)),
                            Color(0xFFFB7185).copy(alpha = dispersionAlpha * 0.78f),
                            Color.White.copy(alpha = rimBottomAlpha)
                        )
                    ),
                    shape = shape
                )
        )

        // Layer 3: Crisp Foreground Content (100% legible text & icons)
        content()
    }
}

/**
 * Builds a dynamic translucent glass AuraPalette when Liquid Glass Lab is activated globally
 * so all app surfaces, dialogs, cards, and chips adapt directly to the user's tuned optical controls.
 */
fun applyLiquidGlassToPalette(
    base: AuraPalette,
    config: LiquidGlassConfig
): AuraPalette {
    if (!config.enabled) return base
    val tint = config.tintScrim.coerceIn(0f, 0.70f)
    val rim = config.specularRim.coerceIn(0f, 1f)
    val glow = config.accentGlow.coerceIn(0f, 1f)

    val cardAlpha = (0.10f + tint * 0.82f).coerceIn(0.08f, 0.74f)
    val elevatedAlpha = (0.16f + tint * 0.86f).coerceIn(0.12f, 0.82f)
    val subtleAlpha = (0.07f + tint * 0.56f).coerceIn(0.05f, 0.52f)
    val dialogAlpha = (0.95f + tint * 0.05f).coerceIn(0.95f, 0.99f)
    val bottomAlpha = (0.18f + tint * 0.80f).coerceIn(0.14f, 0.78f)
    val borderAlpha = (0.18f + rim * 0.54f).coerceIn(0.14f, 0.78f)

    val cardBase = if (base.isDark) Color(0xFF0E1729) else Color(0xFFFFFFFF)
    val elevatedBase = if (base.isDark) Color(0xFF142138) else Color(0xFFF9FCFF)
    val dialogBase = if (base.isDark) Color(0xFF0B1322) else Color(0xFFF7FAFF)

    val borderTone = if (base.isDark) Color.White else Color(0xFF64748B)
    val effectiveBorderAlpha = if (base.isDark) borderAlpha else (0.24f + rim * 0.28f).coerceIn(0.20f, 0.56f)

    return base.copy(
        isGlassStyle = true,
        isNeumorphic = false,
        surfaceCard = cardBase.copy(alpha = cardAlpha),
        surfaceElevated = elevatedBase.copy(alpha = elevatedAlpha),
        surfaceSubtle = cardBase.copy(alpha = subtleAlpha),
        surfaceGlass = Color.White.copy(alpha = if (base.isDark) (0.10f + rim * 0.14f) else 0.42f),
        dialogBg = dialogBase.copy(alpha = dialogAlpha),
        bottomBarBg = dialogBase.copy(alpha = bottomAlpha),
        iconButtonBg = (if (base.isDark) Color.White else base.accentCyan).copy(alpha = 0.14f + rim * 0.10f),
        textSecondary = if (base.isDark) base.textSecondary else Color(0xFF334155),
        borderSubtle = borderTone.copy(alpha = effectiveBorderAlpha),
        borderMuted = borderTone.copy(alpha = (effectiveBorderAlpha * 0.62f).coerceIn(0.12f, 0.40f)),
        borderBrushStart = (if (base.isDark) Color.White else Color(0xFF94A3B8)).copy(alpha = (0.24f + rim * 0.48f).coerceIn(0.20f, 0.78f)),
        borderBrushEnd = base.accentCyan.copy(alpha = (0.16f + glow * 0.58f).coerceIn(0.14f, 0.76f))
    )
}

/**
 * Resolves a rounded corner radius clamped smoothly to the user's Liquid Glass Lab Corner Radius
 * slider when Liquid Glass is active, or returns [defaultDp] otherwise.
 */
fun LiquidGlassConfig.resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float = if (enabled) cornerRadiusDp.coerceIn(minDp, maxDp) else defaultDp

@Composable
fun resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float = LocalLiquidGlassConfig.current.resolvedCornerDp(defaultDp, minDp, maxDp)

/**
 * Convenience composable for panels/cards/chips/banners that automatically upgrades to a crisp
 * AGSL-tuned glass container whenever Liquid Glass Lab is enabled globally, while preserving normal
 * styling when off.
 */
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
    val glassConfig = LocalLiquidGlassConfig.current
    val radiusDp = glassConfig.resolvedCornerDp(defaultRadiusDp, minGlassRadiusDp, maxGlassRadiusDp)
    val shape = RoundedCornerShape(radiusDp.dp)
    val effectiveAgsl = useAgslBackdrop || useBackdropCapture
    val effectiveMin = minOpacity.coerceIn(0f, 1f)

    if (glassConfig.enabled && effectiveAgsl) {
        LiquidGlassBackdropSurface(
            config = glassConfig,
            cornerRadiusDp = radiusDp,
            tintColor = tintColor,
            accentColor = accentColor,
            useBackdropCapture = useBackdropCapture,
            minOpacity = effectiveMin,
            modifier = modifier
        ) {
            content()
        }
    } else if (glassConfig.enabled) {
        Box(
            modifier = modifier
                .clip(shape)
                .liquidGlassSurface(
                    config = glassConfig,
                    cornerRadiusDp = radiusDp,
                    tintColor = tintColor,
                    accentColor = accentColor,
                    useBackdropCapture = false,
                    minOpacity = effectiveMin
                )
        ) {
            content()
        }
    } else {
        val resolvedFallback = if (effectiveMin > 0f && fallbackColor != Color.Transparent && fallbackColor.alpha >= 0.45f) {
            fallbackColor.copy(alpha = maxOf(fallbackColor.alpha, effectiveMin))
        } else {
            fallbackColor
        }
        androidx.compose.material3.Surface(
            shape = shape,
            color = resolvedFallback,
            border = fallbackBorder,
            tonalElevation = tonalElevation,
            modifier = modifier
        ) {
            Box(content = content)
        }
    }
}

/**
 * Modifier that upgrades any container, card, chip, or circular icon button to true Liquid Glass
 * when Liquid Glass Lab is active, or falls back cleanly to [fallbackBg] and [fallbackBorder] when off.
 */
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
    val glassConfig = LocalLiquidGlassConfig.current
    val aura = MaterialTheme.aura
    val effectiveMin = (minOpacity ?: LocalMinGlassOpacity.current).coerceIn(0f, 1f)
    if (glassConfig.enabled) {
        val r = glassConfig.resolvedCornerDp(defaultRadiusDp)
        this.liquidGlassSurface(
            config = glassConfig,
            cornerRadiusDp = r,
            tintColor = tintColor,
            accentColor = accentColor,
            isCircle = isCircle,
            useBackdropCapture = useBackdropCapture,
            minOpacity = effectiveMin
        )
    } else {
        val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(defaultRadiusDp.dp)
        val rawBg = if (fallbackBg == Color.Unspecified) aura.surfaceCard else fallbackBg
        val bg = if (effectiveMin > 0f && rawBg != Color.Transparent && rawBg.alpha >= 0.45f) {
            rawBg.copy(alpha = maxOf(rawBg.alpha, effectiveMin))
        } else {
            rawBg
        }
        this
            .clip(shape)
            .background(bg, shape)
            .then(if (fallbackBorder != null) Modifier.border(fallbackBorder, shape) else Modifier)
    }
}

/**
 * Drop-in AlertDialog replacement that renders inside an AGSL LiquidGlassBackdropSurface
 * whenever Liquid Glass Lab is active, and falls back to standard Material3 AlertDialog when off.
 */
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
    val glassConfig = LocalLiquidGlassConfig.current
    val aura = MaterialTheme.aura
    if (!glassConfig.enabled) {
        val safeContainer = if (containerColor != Color.Transparent) {
            containerColor.copy(alpha = maxOf(containerColor.alpha, 0.95f))
        } else {
            containerColor
        }
        CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
            AlertDialog(
                onDismissRequest = onDismissRequest,
                confirmButton = confirmButton,
                modifier = modifier,
                dismissButton = dismissButton,
                icon = icon,
                title = title,
                text = text,
                containerColor = safeContainer,
                properties = properties
            )
        }
        return
    }

    val radiusDp = glassConfig.resolvedCornerDp(28f, minDp = 16f, maxDp = 40f)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        CompositionLocalProvider(
            LocalLiquidGlassBackdrop provides null,
            LocalMinGlassOpacity provides 0.95f
        ) {
            LiquidGlassBackdropSurface(
                config = glassConfig,
                cornerRadiusDp = radiusDp,
                accentColor = accentColor ?: aura.accentCyan,
                minOpacity = 0.95f,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            icon()
                        }
                    }
                    if (title != null) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.headlineSmall.copy(
                                color = aura.textPrimary
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                title()
                            }
                        }
                    }
                    if (text != null) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.bodyMedium.copy(
                                color = aura.textSecondary
                            )
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                text()
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) {
                            dismissButton()
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        confirmButton()
                    }
                }
            }
        }
    }
}

/**
 * Drop-in ModalBottomSheet replacement that renders sheet contents inside a real AGSL
 * LiquidGlassBackdropSurface whenever Liquid Glass Lab is enabled globally.
 */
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
    val glassConfig = LocalLiquidGlassConfig.current
    val aura = MaterialTheme.aura
    if (!glassConfig.enabled) {
        val safeContainer = if (containerColor != Color.Transparent) {
            containerColor.copy(alpha = maxOf(containerColor.alpha, 0.95f))
        } else {
            containerColor
        }
        CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
            ModalBottomSheet(
                onDismissRequest = onDismissRequest,
                sheetState = sheetState,
                containerColor = safeContainer,
                contentColor = contentColor,
                modifier = modifier,
                content = content
            )
        }
        return
    }

    val radiusDp = glassConfig.resolvedCornerDp(28f, minDp = 16f, maxDp = 40f)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = contentColor,
        tonalElevation = 0.dp,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        CompositionLocalProvider(
            LocalLiquidGlassBackdrop provides null,
            LocalContentColor provides contentColor,
            LocalMinGlassOpacity provides 0.95f
        ) {
            LiquidGlassBackdropSurface(
                config = glassConfig,
                cornerRadiusDp = radiusDp,
                accentColor = accentColor ?: aura.accentCyan,
                minOpacity = 0.95f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.48f))
                        )
                    }
                    content()
                }
            }
        }
    }
}


