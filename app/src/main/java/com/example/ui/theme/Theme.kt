package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val labelEn: String, val labelAr: String) {
    DARK("Dark", "الوضع الليلي"),
    LIGHT("Light", "الوضع النهاري"),
    SYSTEM("System", "حسب النظام")
}

enum class AppLanguage(val labelEn: String, val labelAr: String, val isRtl: Boolean) {
    ARABIC("Arabic", "العربية", true),
    ENGLISH("English", "English", false)
}

@Immutable
data class AuraPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundAlt: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val surfaceGlass: Color,
    val dialogBg: Color,
    val bottomBarBg: Color,
    val iconButtonBg: Color,
    val borderSubtle: Color,
    val borderMuted: Color,
    val progressTrack: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentCyan: Color,
    val accentCyanSoft: Color,
    val accentViolet: Color,
    val accentEmerald: Color,
    val accentEmeraldSoft: Color,
    val accentGold: Color,
    val accentGoldBg: Color,
    val accentFlame: Color,
    val accentFlameSoft: Color,
    val accentDanger: Color,
    val primaryCtaBg: Color,
    val primaryCtaContent: Color,
    val unselectedChipBg: Color,
    val storeTheme: StoreTheme = StoreTheme.DEFAULT,
    val ambientPrimary: Color = accentCyan,
    val ambientSecondary: Color = accentViolet,
    val ambientTertiary: Color = accentFlame,
    val isGlassStyle: Boolean = false,
    val isNeumorphic: Boolean = false,
    val hasGridBackdrop: Boolean = false,
    val borderBrushStart: Color = borderSubtle,
    val borderBrushEnd: Color = borderMuted
)

val DarkAuraPalette = AuraPalette(
    isDark = true,
    background = Color(0xFF0E0C0B),
    backgroundAlt = Color(0xFF090807),
    surfaceCard = Color(0xEB171513),
    surfaceElevated = Color(0xF21E1B18),
    surfaceSubtle = Color(0xCC26221D),
    surfaceGlass = Color(0x1AFFFFFF),
    dialogBg = Color(0xF71A1714),
    bottomBarBg = Color(0xF512100E),
    iconButtonBg = Color(0x22FFFFFF),
    borderSubtle = Color(0x4D6E6152),
    borderMuted = Color(0x18FFFFFF),
    progressTrack = Color(0x33FFFFFF),
    textPrimary = Color(0xFFF4F0EA),
    textSecondary = Color(0xFFA8A097),
    textTertiary = Color(0xFF7D756D),
    accentCyan = Color(0xFFD99F4B),
    accentCyanSoft = Color(0x26D99F4B),
    accentViolet = Color(0xFFC88A36),
    accentEmerald = Color(0xFFE7CA98),
    accentEmeraldSoft = Color(0x26D99F4B),
    accentGold = Color(0xFFE7CA98),
    accentGoldBg = Color(0x26E7CA98),
    accentFlame = Color(0xFFD99F4B),
    accentFlameSoft = Color(0x28C86A22),
    accentDanger = Color(0xFFFCA5A5),
    primaryCtaBg = Color(0xFFD99F4B),
    primaryCtaContent = Color(0xFF14110E),
    unselectedChipBg = Color(0xFF1E1B18)
)

val LightAuraPalette = AuraPalette(
    isDark = false,
    background = Color(0xFFF8F5F0),
    backgroundAlt = Color(0xFFEFEAE2),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFEFEAE2),
    surfaceGlass = Color(0x10181512),
    dialogBg = Color(0xFCFAF7F2),
    bottomBarBg = Color(0xFAF8F5F0),
    iconButtonBg = Color(0x123A3229),
    borderSubtle = Color(0x3D6A5B49),
    borderMuted = Color(0x1A000000),
    progressTrack = Color(0xFFE3DDD4),
    textPrimary = Color(0xFF181512),
    textSecondary = Color(0xFF5D564E),
    textTertiary = Color(0xFF857D74),
    accentCyan = Color(0xFFB57722),
    accentCyanSoft = Color(0x1CB57722),
    accentViolet = Color(0xFF8A6230),
    accentEmerald = Color(0xFFB57722),
    accentEmeraldSoft = Color(0x1AB57722),
    accentGold = Color(0xFFD1A463),
    accentGoldBg = Color(0x1FD1A463),
    accentFlame = Color(0xFFC2591C),
    accentFlameSoft = Color(0x1AC86A22),
    accentDanger = Color(0xFFDC2626),
    primaryCtaBg = Color(0xFF2B241D),
    primaryCtaContent = Color(0xFFFAF6F0),
    unselectedChipBg = Color(0xFFEAE4DA)
)

val LocalAuraPalette = staticCompositionLocalOf { DarkAuraPalette }

@Immutable
data class AuraPowerSaveState(
    val autoUltraBatterySaverEnabled: Boolean = true,
    val isUltraBatterySaverActive: Boolean = false,
    val isAppInForeground: Boolean = true,
    val suppressAmbientAnimations: Boolean = false
)

val LocalAuraPowerSave = staticCompositionLocalOf { AuraPowerSaveState() }

val MaterialTheme.aura: AuraPalette
    @Composable
    get() = LocalAuraPalette.current

private val VideoPulseColorScheme = darkColorScheme(
    primary = Color(0xFFD99F4B),
    onPrimary = Color(0xFF14110E),
    primaryContainer = Color(0xFF26221D),
    onPrimaryContainer = Color(0xFFF4F0EA),
    secondary = Color(0xFFE7CA98),
    onSecondary = Color(0xFF14110E),
    secondaryContainer = Color(0xFF1E1B18),
    onSecondaryContainer = Color(0xFFF4F0EA),
    tertiary = Color(0xFF9B7440),
    onTertiary = Color(0xFF14110E),
    background = Color(0xFF0E0C0B),
    onBackground = Color(0xFFF4F0EA),
    surface = Color(0xFF171513),
    onSurface = Color(0xFFF4F0EA),
    surfaceVariant = Color(0xFF1E1B18),
    onSurfaceVariant = Color(0xFFA8A097),
    outline = Color(0xFF6E6152),
    outlineVariant = Color(0xFF3E372F)
)

private val LightPulseColorScheme = lightColorScheme(
    primary = Color(0xFFB57722),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFEAE2),
    onPrimaryContainer = Color(0xFF231E18),
    secondary = Color(0xFF8A6230),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAE3D8),
    onSecondaryContainer = Color(0xFF231E18),
    tertiary = Color(0xFFD1A463),
    onTertiary = Color(0xFF181512),
    background = Color(0xFFF8F5F0),
    onBackground = Color(0xFF181512),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF181512),
    surfaceVariant = Color(0xFFEFEAE2),
    onSurfaceVariant = Color(0xFF5D564E),
    outline = Color(0xFFD4CCC0),
    outlineVariant = Color(0xFFE6DFD5)
)

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    storeTheme: StoreTheme = StoreTheme.DEFAULT,
    liquidGlassConfig: LiquidGlassConfig = LiquidGlassConfig(),
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemInDark
    }

    val rawAuraPalette = auraPaletteFor(storeTheme, isDark)
    val baseAuraPalette = rawAuraPalette.copy(
        dialogBg = if (rawAuraPalette.dialogBg.alpha < 0.95f) rawAuraPalette.dialogBg.copy(alpha = 0.95f) else rawAuraPalette.dialogBg
    )
    val auraPalette = applyLiquidGlassToPalette(baseAuraPalette, liquidGlassConfig)
    val baseScheme = if (storeTheme == StoreTheme.DEFAULT) {
        if (isDark) VideoPulseColorScheme else LightPulseColorScheme
    } else {
        materialColorSchemeFor(storeTheme, isDark, auraPalette)
    }
    val colorScheme = if (liquidGlassConfig.enabled) {
        baseScheme.copy(
            surface = auraPalette.surfaceCard,
            surfaceVariant = auraPalette.surfaceElevated,
            surfaceContainerLowest = auraPalette.surfaceSubtle,
            surfaceContainerLow = auraPalette.surfaceSubtle,
            surfaceContainer = auraPalette.surfaceCard,
            surfaceContainerHigh = auraPalette.dialogBg,
            surfaceContainerHighest = auraPalette.surfaceElevated,
            outline = auraPalette.borderSubtle,
            outlineVariant = auraPalette.borderMuted
        )
    } else {
        baseScheme
    }

    CompositionLocalProvider(
        LocalAuraPalette provides auraPalette,
        LocalLiquidGlassConfig provides liquidGlassConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(isArabic = isArabic),
            content = content
        )
    }
}
