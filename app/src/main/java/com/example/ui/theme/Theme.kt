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
    background = Color(0xFF08100C),
    backgroundAlt = Color(0xFF050B08),
    surfaceCard = Color(0xEB0F1A14),
    surfaceElevated = Color(0xF214231B),
    surfaceSubtle = Color(0x80182B21),
    surfaceGlass = Color(0x1AFFFFFF),
    dialogBg = Color(0xF70E1813),
    bottomBarBg = Color(0xF5070E0A),
    iconButtonBg = Color(0x22FFFFFF),
    borderSubtle = Color(0x28A7F3D0),
    borderMuted = Color(0x18FFFFFF),
    progressTrack = Color(0x26FFFFFF),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF9FB4A8),
    textTertiary = Color(0xFF6B8476),
    accentCyan = Color(0xFF22C55E),
    accentCyanSoft = Color(0x2622C55E),
    accentViolet = Color(0xFF10B981),
    accentEmerald = Color(0xFF4ADE80),
    accentEmeraldSoft = Color(0x2617A34A),
    accentGold = Color(0xFFFBBF24),
    accentGoldBg = Color(0x26FBBF24),
    accentFlame = Color(0xFFFF7A1A),
    accentFlameSoft = Color(0x28FF7A1A),
    accentDanger = Color(0xFFFCA5A5),
    primaryCtaBg = Color(0xFF17A34A),
    primaryCtaContent = Color(0xFFFFFFFF),
    unselectedChipBg = Color(0x3316281F)
)

val LightAuraPalette = AuraPalette(
    isDark = false,
    background = Color(0xFFFAFDFB),
    backgroundAlt = Color(0xFFF0F6F2),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFEFF6F1),
    surfaceGlass = Color(0x100F172A),
    dialogBg = Color(0xFCFFFFFF),
    bottomBarBg = Color(0xFAFFFFFF),
    iconButtonBg = Color(0x1214532D),
    borderSubtle = Color(0xFFD5E4DA),
    borderMuted = Color(0xFFE6EFE9),
    progressTrack = Color(0xFFDDECE3),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textTertiary = Color(0xFF64748B),
    accentCyan = Color(0xFF17A34A),
    accentCyanSoft = Color(0x1817A34A),
    accentViolet = Color(0xFF0D7A3E),
    accentEmerald = Color(0xFF17A34A),
    accentEmeraldSoft = Color(0x1A17A34A),
    accentGold = Color(0xFFB45309),
    accentGoldBg = Color(0x1CD97706),
    accentFlame = Color(0xFFC2410C),
    accentFlameSoft = Color(0x1AEA580C),
    accentDanger = Color(0xFFDC2626),
    primaryCtaBg = Color(0xFF17A34A),
    primaryCtaContent = Color(0xFFFFFFFF),
    unselectedChipBg = Color(0xFFEAF3ED)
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
    primary = EmeraldVibrant,
    onPrimary = Color(0xFF052010),
    primaryContainer = Charcoal800,
    onPrimaryContainer = TextPrimary,
    secondary = MintAccent,
    onSecondary = TextPrimary,
    secondaryContainer = Charcoal850,
    onSecondaryContainer = TextPrimary,
    tertiary = PulseAmber,
    onTertiary = TextDark,
    background = Charcoal900,
    onBackground = TextPrimary,
    surface = Charcoal850,
    onSurface = TextPrimary,
    surfaceVariant = Charcoal800,
    onSurfaceVariant = TextSecondary,
    outline = Charcoal700,
    outlineVariant = Charcoal600
)

private val LightPulseColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    background = Color(0xFFFAFDFB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEFF6F1),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD5E4DA),
    outlineVariant = Color(0xFFE6EFE9)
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
