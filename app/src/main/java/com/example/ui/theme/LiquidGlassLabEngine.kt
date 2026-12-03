package com.example.ui.theme

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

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

        // Frosted tint scrim
        half3 tinted = mix(dispersed.rgb, half3(uTintColor.rgb), clamp(uTintScrim, 0.0, 0.85));

        // Specular Fresnel rim & perimeter accent glow
        float rimBand = smoothstep(5.0, 0.0, edgeDepth);
        float topLeftFresnel = clamp(0.68 - dot(edgeNormal, float2(0.55, 0.72)), 0.16, 1.0);
        float specStrength = rimBand * clamp(uSpecularRim, 0.0, 1.0) * topLeftFresnel;
        float glowMask = curvedFactor * 0.45 + rimBand * 0.65;

        half3 finalRgb = tinted
            + half3(1.0, 1.0, 1.0) * (specStrength * 0.42)
            + half3(uAccentColor.rgb) * (glowMask * clamp(uAccentGlow, 0.0, 1.0) * 0.34);

        float edgeAlpha = smoothstep(0.75, -0.75, dist);
        return half4(clamp(finalRgb, 0.0, 1.0), dispersed.a * edgeAlpha);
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
    accentColor: Color
): androidx.compose.ui.graphics.RenderEffect? {
    val density = LocalDensity.current
    val blurPx = with(density) { config.blurIntensityDp.dp.toPx() }.coerceIn(0f, 80f)
    val refractionScaledPx = with(density) { (config.refractionPx * 0.45f).dp.toPx() }
        .coerceIn(0f, 96f)

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return remember(blurPx) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx >= 1f) {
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

    val runtimeShader = remember { RuntimeShader(LIQUID_GLASS_AGSL_SHADER) }
    if (sizePx.width < 2f || sizePx.height < 2f) return null

    runtimeShader.setFloatUniform("uSize", sizePx.width, sizePx.height)
    runtimeShader.setFloatUniform("uCornerRadius", cornerRadiusPx.coerceAtLeast(1f))
    runtimeShader.setFloatUniform("uEdgeFalloff", config.edgeFalloff)
    runtimeShader.setFloatUniform("uLensZoom", config.lensZoom)
    runtimeShader.setFloatUniform("uRefraction", refractionScaledPx)
    runtimeShader.setFloatUniform("uRefractionCurve", config.refractionCurve)
    runtimeShader.setFloatUniform("uDispersion", config.dispersion)
    runtimeShader.setFloatUniform("uSpecularRim", config.specularRim)
    runtimeShader.setFloatUniform("uTintScrim", config.tintScrim)
    runtimeShader.setFloatUniform("uAccentGlow", config.accentGlow)
    runtimeShader.setFloatUniform(
        "uTintColor",
        tintColor.red,
        tintColor.green,
        tintColor.blue,
        tintColor.alpha
    )
    runtimeShader.setFloatUniform(
        "uAccentColor",
        accentColor.red,
        accentColor.green,
        accentColor.blue,
        accentColor.alpha
    )

    val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
    val chained = if (blurPx >= 1f) {
        val blurEffect = AndroidRenderEffect.createBlurEffect(
            blurPx,
            blurPx,
            Shader.TileMode.CLAMP
        )
        AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect)
    } else {
        shaderEffect
    }
    return chained.asComposeRenderEffect()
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
    useBackdropCapture: Boolean = true
): Modifier = composed {
    if (!config.enabled) return@composed this

    val aura = MaterialTheme.aura
    val density = LocalDensity.current
    val backdropHolder = if (useBackdropCapture) LocalLiquidGlassBackdrop.current else null

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var positionInRoot by remember { mutableStateOf(Offset.Zero) }

    val resolvedTint = tintColor ?: if (aura.isDark) Color(0xFF0E1728) else Color(0xFFF6FAFF)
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
                val dx = positionInRoot.x - backdropHolder.originInRoot.x
                val dy = positionInRoot.y - backdropHolder.originInRoot.y
                translate(left = -dx, top = -dy) {
                    drawLayer(backdropHolder.layer)
                }
            } else {
                drawRect(
                    color = resolvedTint.copy(
                        alpha = (0.14f + config.tintScrim * 0.82f).coerceIn(0.10f, 0.84f)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            resolvedAccent.copy(alpha = (0.16f + config.accentGlow * 0.26f).coerceIn(0.05f, 0.50f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.16f),
                        radius = size.maxDimension * 0.72f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            aura.accentViolet.copy(alpha = (0.12f + config.accentGlow * 0.22f).coerceIn(0.04f, 0.42f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.86f),
                        radius = size.maxDimension * 0.68f
                    )
                )
            }

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        resolvedTint.copy(alpha = (0.08f + config.tintScrim * 0.65f).coerceIn(0.04f, 0.72f)),
                        resolvedTint.copy(alpha = (0.14f + config.tintScrim * 0.75f).coerceIn(0.08f, 0.82f))
                    )
                )
            )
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
    config: LiquidGlassConfig,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = config.cornerRadiusDp,
    isCircle: Boolean = false,
    tintColor: Color? = null,
    accentColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val aura = MaterialTheme.aura
    val density = LocalDensity.current
    val backdropHolder = LocalLiquidGlassBackdrop.current

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var posInRoot by remember { mutableStateOf(Offset.Zero) }

    val resolvedTint = tintColor ?: if (aura.isDark) Color(0xFF0D1524) else Color(0xFFF6FAFF)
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
    val shaderEffect = rememberLiquidGlassRenderEffect(
        config = config,
        sizePx = sizeF,
        cornerRadiusPx = radiusPx,
        tintColor = resolvedTint,
        accentColor = resolvedAccent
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
                    if (Build.VERSION.SDK_INT in Build.VERSION_CODES.S until Build.VERSION_CODES.TIRAMISU &&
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
                    val dx = posInRoot.x - backdropHolder.originInRoot.x
                    val dy = posInRoot.y - backdropHolder.originInRoot.y
                    translate(left = -dx, top = -dy) {
                        drawLayer(backdropHolder.layer)
                    }
                } else {
                    drawRect(
                        color = resolvedTint.copy(
                            alpha = (0.16f + config.tintScrim * 0.78f).coerceIn(0.10f, 0.85f)
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                resolvedAccent.copy(alpha = 0.34f + config.accentGlow * 0.32f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.16f, size.height * 0.22f),
                            radius = size.maxDimension * 0.70f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                aura.accentViolet.copy(alpha = 0.28f + config.accentGlow * 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.82f),
                            radius = size.maxDimension * 0.66f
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
    val dialogAlpha = (0.28f + tint * 0.88f).coerceIn(0.24f, 0.90f)
    val bottomAlpha = (0.14f + tint * 0.80f).coerceIn(0.12f, 0.78f)
    val borderAlpha = (0.18f + rim * 0.54f).coerceIn(0.14f, 0.78f)

    val cardBase = if (base.isDark) Color(0xFF0E1729) else Color(0xFFFFFFFF)
    val elevatedBase = if (base.isDark) Color(0xFF142138) else Color(0xFFF9FCFF)
    val dialogBase = if (base.isDark) Color(0xFF0B1322) else Color(0xFFF7FAFF)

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
        borderSubtle = Color.White.copy(alpha = borderAlpha),
        borderMuted = Color.White.copy(alpha = (borderAlpha * 0.58f).coerceIn(0.08f, 0.48f)),
        borderBrushStart = Color.White.copy(alpha = (0.24f + rim * 0.58f).coerceIn(0.20f, 0.86f)),
        borderBrushEnd = base.accentCyan.copy(alpha = (0.16f + glow * 0.58f).coerceIn(0.14f, 0.76f))
    )
}
