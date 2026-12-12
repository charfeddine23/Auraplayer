package com.example.ui.theme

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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

@Immutable
data class LiquidGlassConfig(
    val enabled: Boolean = false,
    val cornerRadiusDp: Float = 18f
)

@Immutable
data class LiquidGlassBackdropHolder(
    val layer: GraphicsLayer? = null,
    val originInRoot: Offset = Offset.Zero
)

val LocalLiquidGlassConfig = staticCompositionLocalOf { LiquidGlassConfig() }
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropHolder?> { null }
val LocalMinGlassOpacity = staticCompositionLocalOf { 0f }

fun LiquidGlassConfig.resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float = defaultDp

@Composable
fun resolvedCornerDp(
    defaultDp: Float,
    minDp: Float = 10f,
    maxDp: Float = 36f
): Float = defaultDp

fun Modifier.liquidGlassSurface(
    config: LiquidGlassConfig = LiquidGlassConfig(),
    cornerRadiusDp: Float = 18f,
    tintColor: Color? = null,
    accentColor: Color? = null,
    isCircle: Boolean = false,
    useBackdropCapture: Boolean = false,
    minOpacity: Float? = null
): Modifier = this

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
    val shape: Shape = if (isCircle) CircleShape else RoundedCornerShape(cornerRadiusDp.dp)
    val bg = tintColor ?: aura.surfaceCard
    Surface(
        shape = shape,
        color = if (minOpacity > 0f && bg != Color.Transparent && bg.alpha >= 0.45f) {
            bg.copy(alpha = maxOf(bg.alpha, minOpacity.coerceIn(0f, 1f)))
        } else {
            bg
        },
        border = BorderStroke(0.8.dp, (accentColor ?: aura.borderSubtle).copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Box(content = content)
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
    val shape = RoundedCornerShape(defaultRadiusDp.dp)
    val effectiveMin = minOpacity.coerceIn(0f, 1f)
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
    val effectiveMin = (minOpacity ?: LocalMinGlassOpacity.current).coerceIn(0f, 1f)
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
    val safeContainer = if (containerColor != Color.Transparent) {
        containerColor.copy(alpha = maxOf(containerColor.alpha, 0.96f))
    } else {
        containerColor
    }
    CompositionLocalProvider(LocalMinGlassOpacity provides 0.96f) {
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
    val safeContainer = if (containerColor != Color.Transparent) {
        containerColor.copy(alpha = maxOf(containerColor.alpha, 0.96f))
    } else {
        containerColor
    }
    CompositionLocalProvider(LocalMinGlassOpacity provides 0.96f) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = safeContainer,
            contentColor = contentColor,
            modifier = modifier,
            content = content
        )
    }
}
