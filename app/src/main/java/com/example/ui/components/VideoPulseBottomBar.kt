// Developed by Charfeddine Ka
package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.aura
import kotlin.math.roundToInt
import kotlin.random.Random

val LocalFloatingBottomBarPadding = staticCompositionLocalOf { 0.dp }

enum class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    WATCH("Watch", Icons.Filled.SmartDisplay, Icons.Outlined.SmartDisplay),
    LISTEN("Listen", Icons.Filled.Headphones, Icons.Outlined.Headphones),
    SHORT("Short", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    MY_SPACE("My space", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun VideoPulseBottomBar(
    currentDestination: NavDestination,
    onDestinationSelected: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val destinations = remember { NavDestination.entries }
    val selectedIndex = destinations.indexOf(currentDestination).coerceAtLeast(0)
    val grainBitmap = remember { createFilmGrainBitmap(sizePx = 128) }

    val effectiveGlassConfig = remember(glassConfig, aura.isDark) {
        if (glassConfig.enabled) {
            glassConfig
        } else {
            LiquidGlassConfig(
                enabled = true,
                cornerRadiusDp = 34f,
                blurIntensityDp = 18f,
                refractionPx = 22f,
                specularRim = 0.68f,
                tintScrim = if (aura.isDark) 0.40f else 0.44f,
                accentGlow = 0.22f,
                edgeFalloff = 0.28f,
                lensZoom = 1.03f,
                refractionCurve = 2.1f,
                dispersion = 0.06f
            )
        }
    }
    val useRealBackdropGlass = currentDestination != NavDestination.SHORT
    val barTintColor = if (aura.isDark || currentDestination == NavDestination.SHORT) {
        Color(0xFF0C1220)
    } else {
        Color(0xFFF6FAFF)
    }

    // Enforce strictly left-to-right item ordering regardless of locale or RTL layout
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                .height(68.dp)
        ) {
            if (useRealBackdropGlass) {
                LiquidGlassBackdropSurface(
                    config = effectiveGlassConfig,
                    isCircle = true,
                    tintColor = barTintColor,
                    accentColor = aura.accentCyan,
                    useBackdropCapture = true,
                    minOpacity = 0f,
                    modifier = Modifier.fillMaxSize()
                ) {
                    VideoPulseBottomBarInner(
                        currentDestination = currentDestination,
                        destinations = destinations,
                        selectedIndex = selectedIndex,
                        grainBitmap = grainBitmap,
                        isLightGlass = !aura.isDark,
                        haptic = haptic,
                        onDestinationSelected = onDestinationSelected
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF0B0B0D).copy(alpha = 0.56f))
                        .border(
                            width = 1.2.dp,
                            brush = Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.52f),
                                0.45f to Color.White.copy(alpha = 0.10f),
                                1.0f to Color.White.copy(alpha = 0.26f)
                            ),
                            shape = CircleShape
                        )
                ) {
                    VideoPulseBottomBarInner(
                        currentDestination = currentDestination,
                        destinations = destinations,
                        selectedIndex = selectedIndex,
                        grainBitmap = grainBitmap,
                        isLightGlass = false,
                        haptic = haptic,
                        onDestinationSelected = onDestinationSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoPulseBottomBarInner(
    currentDestination: NavDestination,
    destinations: List<NavDestination>,
    selectedIndex: Int,
    grainBitmap: ImageBitmap,
    isLightGlass: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onDestinationSelected: (NavDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
    ) {
            // Smooth Specular Top-Lip Glass Sheen (no circular spots or blur bleed)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = if (isLightGlass) 0.42f else 0.16f),
                            0.42f to Color.White.copy(alpha = if (isLightGlass) 0.10f else 0.03f),
                            1.0f to Color.Transparent
                        )
                    )
            )

            // Subtle Chromatic Edge Refraction Tint along Curved Rim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            0.0f to Color(0xFF38BDF8).copy(alpha = if (isLightGlass) 0.16f else 0.14f),
                            0.25f to Color.White.copy(alpha = if (isLightGlass) 0.30f else 0.10f),
                            0.50f to Color.White.copy(alpha = if (isLightGlass) 0.18f else 0.06f),
                            0.78f to Color(0xFFA855F7).copy(alpha = if (isLightGlass) 0.14f else 0.12f),
                            1.0f to Color(0xFF38BDF8).copy(alpha = if (isLightGlass) 0.16f else 0.14f)
                        ),
                        shape = CircleShape
                    )
            )

            // Subtle Film Grain Texture (0.025f alpha)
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

            // Interactive Tab Track with Smooth 60-90 FPS Sliding Selection Pill
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                val tabWidth = maxWidth / destinations.size
                val indicatorOffsetX by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "liquid_glass_pill_offset"
                )

                // Moving Active Liquid Glass Capsule Pill
                val pillFillColors = if (isLightGlass) {
                    listOf(
                        Color(0xFF0F172A).copy(alpha = 0.11f),
                        Color(0xFF0F172A).copy(alpha = 0.05f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.10f)
                    )
                }
                val pillBorderColors = if (isLightGlass) {
                    listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color(0xFF0F172A).copy(alpha = 0.14f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.06f)
                    )
                }
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(pillFillColors))
                        .border(
                            width = 0.85.dp,
                            brush = Brush.verticalGradient(pillBorderColors),
                            shape = CircleShape
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEach { destination ->
                        val isSelected = destination == currentDestination
                        val interactionSource = remember { MutableInteractionSource() }

                        val contentBase = if (isLightGlass) Color(0xFF0F172A) else Color.White
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) contentBase else contentBase.copy(alpha = 0.65f),
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            label = "tab_content_color"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "tab_icon_scale"
                        )
                        val glowAlpha by animateFloatAsState(
                            targetValue = if (isSelected) 0.32f else 0f,
                            animationSpec = tween(durationMillis = 220),
                            label = "tab_glow_alpha"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    if (!isSelected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDestinationSelected(destination)
                                    }
                                }
                                .testTag("nav_item_${destination.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .scale(iconScale)
                                    .padding(horizontal = 2.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label,
                                        tint = contentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 11.sp,
                                        color = contentColor,
                                        letterSpacing = 0.1.sp
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

private fun createFilmGrainBitmap(sizePx: Int): ImageBitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val rng = Random(20261124)
    val pixels = IntArray(sizePx * sizePx)
    for (i in pixels.indices) {
        val lum = rng.nextInt(140, 256)
        val alpha = rng.nextInt(90, 256)
        pixels[i] = (alpha shl 24) or (lum shl 16) or (lum shl 8) or lum
    }
    bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    return bmp.asImageBitmap()
}

@Composable
fun BottomEdgeFadeInGlass(
    height: Dp = 68.dp,
    modifier: Modifier = Modifier,
    baseBackgroundColor: Color = MaterialTheme.aura.background,
    frostedSurfaceColor: Color = MaterialTheme.aura.surfaceElevated,
    isDark: Boolean = MaterialTheme.aura.isDark
) {
    val glassEnabled = LocalLiquidGlassConfig.current.enabled
    val alphaScale = if (glassEnabled) 0.26f else 0.34f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        // Compact frosted-diffusion glass layer rising gently along the bottom edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
                .blur(radius = 16.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.46f to frostedSurfaceColor.copy(alpha = (if (isDark) 0.16f else 0.22f) * alphaScale),
                            0.78f to baseBackgroundColor.copy(alpha = (if (isDark) 0.44f else 0.52f) * alphaScale),
                            1.0f to baseBackgroundColor.copy(alpha = (if (isDark) 0.72f else 0.80f) * alphaScale)
                        )
                    )
                )
        )

        // Tighter vertical fade veil at the bottom edge behind the floating pill
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.40f to baseBackgroundColor.copy(alpha = 0.10f * alphaScale),
                            0.70f to baseBackgroundColor.copy(alpha = 0.36f * alphaScale),
                            0.90f to baseBackgroundColor.copy(alpha = 0.62f * alphaScale),
                            1.0f to baseBackgroundColor.copy(alpha = 0.80f * alphaScale)
                        )
                    )
                )
        )
    }
}

@Composable
fun VideoPulseNavigationRail(
    currentDestination: NavDestination,
    onDestinationSelected: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val haptic = LocalHapticFeedback.current
    val destinations = remember { NavDestination.entries }
    val selectedIndex = destinations.indexOf(currentDestination).coerceAtLeast(0)
    val railRadiusDp = 28f
    val railShape = RoundedCornerShape(railRadiusDp.dp)
    val isLightGlass = !aura.isDark && currentDestination != NavDestination.SHORT && glassConfig.enabled

    val effectiveGlassConfig = remember(glassConfig, aura.isDark) {
        if (glassConfig.enabled) {
            glassConfig
        } else {
            LiquidGlassConfig(
                enabled = true,
                cornerRadiusDp = railRadiusDp,
                blurIntensityDp = 18f,
                refractionPx = 22f,
                specularRim = 0.65f,
                tintScrim = if (aura.isDark) 0.40f else 0.44f,
                accentGlow = 0.22f,
                edgeFalloff = 0.28f,
                lensZoom = 1.03f,
                refractionCurve = 2.1f,
                dispersion = 0.06f
            )
        }
    }
    val useRealBackdropGlass = currentDestination != NavDestination.SHORT
    val railTintColor = if (aura.isDark || currentDestination == NavDestination.SHORT) {
        Color(0xFF0C1220)
    } else {
        Color(0xFFF6FAFF)
    }

    Box(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(86.dp)
            .fillMaxHeight()
    ) {
        if (useRealBackdropGlass) {
            LiquidGlassBackdropSurface(
                config = effectiveGlassConfig,
                cornerRadiusDp = railRadiusDp,
                isCircle = false,
                tintColor = railTintColor,
                accentColor = aura.accentCyan,
                useBackdropCapture = true,
                minOpacity = 0f,
                modifier = Modifier.fillMaxSize()
            ) {
                VideoPulseNavigationRailInner(
                    currentDestination = currentDestination,
                    destinations = destinations,
                    selectedIndex = selectedIndex,
                    isLightGlass = !aura.isDark,
                    haptic = haptic,
                    onDestinationSelected = onDestinationSelected
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(railShape)
                    .background(Color(0xFF0B0B0D).copy(alpha = 0.56f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.38f),
                            0.5f to Color.White.copy(alpha = 0.08f),
                            1.0f to Color.White.copy(alpha = 0.22f)
                        ),
                        shape = railShape
                    )
            ) {
                VideoPulseNavigationRailInner(
                    currentDestination = currentDestination,
                    destinations = destinations,
                    selectedIndex = selectedIndex,
                    isLightGlass = false,
                    haptic = haptic,
                    onDestinationSelected = onDestinationSelected
                )
            }
        }
    }
}

@Composable
private fun VideoPulseNavigationRailInner(
    currentDestination: NavDestination,
    destinations: List<NavDestination>,
    selectedIndex: Int,
    isLightGlass: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onDestinationSelected: (NavDestination) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        val itemHeight = (maxHeight / destinations.size).coerceAtLeast(52.dp)
        val indicatorOffsetY by animateDpAsState(
            targetValue = itemHeight * selectedIndex,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "liquid_glass_rail_offset"
        )
        val pillShape = RoundedCornerShape(18.dp)
        val railPillFillColors = if (isLightGlass) {
            listOf(
                Color(0xFF0F172A).copy(alpha = 0.11f),
                Color(0xFF0F172A).copy(alpha = 0.05f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.10f)
            )
        }
        val railPillBorderColors = if (isLightGlass) {
            listOf(
                Color.White.copy(alpha = 0.72f),
                Color(0xFF0F172A).copy(alpha = 0.14f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.06f)
            )
        }

        Box(
            modifier = Modifier
                .offset(y = indicatorOffsetY)
                .fillMaxWidth()
                .height(itemHeight)
                .padding(vertical = 3.dp)
                .clip(pillShape)
                .background(Brush.verticalGradient(railPillFillColors))
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(railPillBorderColors),
                    shape = pillShape
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            destinations.forEach { destination ->
                val isSelected = destination == currentDestination
                val interactionSource = remember { MutableInteractionSource() }
                val contentBase = if (isLightGlass) Color(0xFF0F172A) else Color.White
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) contentBase else contentBase.copy(alpha = 0.65f),
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    label = "rail_tab_content_color"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.06f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "rail_tab_icon_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(pillShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDestinationSelected(destination)
                            }
                        }
                        .testTag("nav_item_${destination.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .scale(iconScale)
                            .padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = destination.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 10.5.sp,
                                color = contentColor
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun VideoPulseBottomBarPreview() {
    var selected by remember { mutableStateOf(NavDestination.MY_SPACE) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(Color(0xFF060608)),
        contentAlignment = Alignment.BottomCenter
    ) {
        BottomEdgeFadeInGlass(
            height = 112.dp,
            baseBackgroundColor = Color(0xFF060608),
            frostedSurfaceColor = Color(0xFF141418),
            isDark = true
        )
        VideoPulseBottomBar(
            currentDestination = selected,
            onDestinationSelected = { selected = it }
        )
    }
}
