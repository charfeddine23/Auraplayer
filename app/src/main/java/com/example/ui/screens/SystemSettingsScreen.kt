package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ArrowCircleDown
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pending
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.util.SecurityUtils
import com.example.media.ListenPlaybackManager
import com.example.ui.components.AccountRankAndRedeemDialog
import com.example.ui.components.MemberStreakRank
import com.example.ui.components.resolveEarnedTitle
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.aura
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale

private data class SettingsListItemSpec(
    val id: String,
    val icon: ImageVector,
    val titleEn: String,
    val titleAr: String,
    val keywords: String,
    val sheet: ActiveSettingsSheet
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemSettingsScreen(
    streakViewModel: StreakViewModel,
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    isArabic: Boolean = true,
    onOpenEditProfile: () -> Unit = {},
    onOpenStatistics: () -> Unit = {},
    onOpenRoadmap: () -> Unit = {},
    onOpenShieldFarming: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    isCheckingForUpdates: Boolean = false,
    onNavigateToListen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val listenManager = remember(context) { ListenPlaybackManager.getInstance(context) }

    val uiState by streakViewModel.uiState.collectAsState()
    val isPremiumActivated by streakViewModel.isPremiumActivated.collectAsState()
    val activeStoreTheme by streakViewModel.activeStoreTheme.collectAsState()
    val userName by streakViewModel.userName.collectAsState()
    val xpState by streakViewModel.xpState.collectAsState()
    val isFullScreenMode by streakViewModel.isFullScreenMode.collectAsState()
    val glassConfig = LocalLiquidGlassConfig.current

    val totalWatchHours = streakViewModel.getTotalWatchHours()
    val currentRank = remember(uiState.streakDays) { MemberStreakRank.forStreak(uiState.streakDays) }
    val earnedTitle = remember(xpState.unlockedLevel) { resolveEarnedTitle(xpState.unlockedLevel) }

    var isMultiThemeEngineOpen by remember { mutableStateOf(false) }
    var isLiquidGlassLabOpen by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val settingsListState = rememberLazyListState()

    // Persisted Preferences States
    var currentRgbAccent by remember { mutableStateOf(streakViewModel.getRgbAccentColor()) }
    var isOledBlackMode by remember { mutableStateOf(streakViewModel.isOledBlackEnabled()) }
    var isAutoResumeEnabled by remember { mutableStateOf(streakViewModel.getAutoResume()) }
    var defaultPlaybackSpeed by remember { mutableStateOf(streakViewModel.getDefaultSpeed()) }
    var selectedCustomThemeIndex by remember { mutableStateOf(streakViewModel.getSelectedThemePresetIndex()) }
    var eyeProtectionEnabled by remember { mutableStateOf(streakViewModel.isEyeProtectionEnabled()) }
    var backgroundPlayEnabled by remember { mutableStateOf(streakViewModel.isBackgroundPlayEnabled()) }
    var pipModeEnabled by remember { mutableStateOf(streakViewModel.isPipModeEnabled()) }

    // Secret Vault PIN States
    var showVaultAuthDialog by remember { mutableStateOf(false) }
    var showChangeVaultPinDialog by remember { mutableStateOf(false) }
    var isVaultUnlocked by remember { mutableStateOf(false) }
    var vaultPinInput by remember { mutableStateOf("") }
    var newVaultPinInput by remember { mutableStateOf("") }
    var vaultPinError by remember { mutableStateOf<String?>(null) }
    var hasCustomVaultPin by remember { mutableStateOf(streakViewModel.hasCustomVaultPin()) }

    // Premium & Rank Dialog States
    var showPremiumDialog by remember { mutableStateOf(false) }
    var showAccountRankDialog by remember { mutableStateOf(false) }
    var premiumCodeInput by remember { mutableStateOf("") }
    var premiumCodeError by remember { mutableStateOf<String?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2600)
            feedbackMessage = null
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = streakViewModel.exportPreferencesToJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(StandardCharsets.UTF_8))
                            out.flush()
                        } ?: throw IllegalStateException("Unable to open destination file")
                        true
                    }.getOrDefault(false)
                }
                feedbackMessage = if (ok) {
                    if (isArabic) "تم تصدير النسخة الاحتياطية بنجاح" else "JSON backup exported successfully"
                } else {
                    if (isArabic) "تعذر حفظ ملف النسخة الاحتياطية" else "Failed to export backup file"
                }
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val restored = withContext(Dispatchers.IO) {
                    runCatching {
                        val maxBytes = 256 * 1024
                        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                            val out = ByteArrayOutputStream()
                            val buf = ByteArray(4096)
                            var total = 0
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                total += read
                                if (total > maxBytes) {
                                    throw IllegalStateException("Backup file too large")
                                }
                                out.write(buf, 0, read)
                            }
                            out.toByteArray()
                        } ?: throw IllegalStateException("Unable to read backup file")
                        streakViewModel.importPreferencesFromJson(String(bytes, StandardCharsets.UTF_8))
                    }.getOrDefault(false)
                }
                if (restored) {
                    currentRgbAccent = streakViewModel.getRgbAccentColor()
                    isOledBlackMode = streakViewModel.isOledBlackEnabled()
                    isAutoResumeEnabled = streakViewModel.getAutoResume()
                    defaultPlaybackSpeed = streakViewModel.getDefaultSpeed()
                    selectedCustomThemeIndex = streakViewModel.getSelectedThemePresetIndex()
                    eyeProtectionEnabled = streakViewModel.isEyeProtectionEnabled()
                    backgroundPlayEnabled = streakViewModel.isBackgroundPlayEnabled()
                    pipModeEnabled = streakViewModel.isPipModeEnabled()
                    hasCustomVaultPin = streakViewModel.hasCustomVaultPin()
                }
                feedbackMessage = if (restored) {
                    if (isArabic) "تمت استعادة البيانات بنجاح" else "Preferences restored successfully"
                } else {
                    if (isArabic) "ملف غير صالح أو فشلت الاستعادة" else "Invalid backup file or restore failed"
                }
            }
        }
    }

    BackHandler {
        when {
            isLiquidGlassLabOpen -> isLiquidGlassLabOpen = false
            showChangeVaultPinDialog -> showChangeVaultPinDialog = false
            showVaultAuthDialog -> showVaultAuthDialog = false
            showAccountRankDialog -> showAccountRankDialog = false
            showPremiumDialog -> showPremiumDialog = false
            activeSheet != null -> activeSheet = null
            isMultiThemeEngineOpen -> isMultiThemeEngineOpen = false
            searchQuery.isNotEmpty() -> searchQuery = ""
            else -> onBack()
        }
    }

    // Palette closely matching the dark OLED Settings reference while adapting dynamically to Liquid Glass Lab
    val screenBg = if (glassConfig.enabled) aura.background else if (aura.isDark) Color(0xFF000000) else aura.background
    val cardSurface = if (glassConfig.enabled) aura.surfaceCard else if (aura.isDark) Color(0xFF151517) else aura.surfaceCard
    val cardBorder = if (glassConfig.enabled) aura.borderSubtle else if (aura.isDark) Color(0x16FFFFFF) else aura.borderSubtle
    val dividerColor = if (glassConfig.enabled) aura.borderMuted else if (aura.isDark) Color(0x1AFFFFFF) else aura.borderMuted
    val searchFieldBg = if (glassConfig.enabled) aura.surfaceSubtle else if (aura.isDark) Color(0xFF18181B) else aura.surfaceSubtle
    val mutedText = if (glassConfig.enabled) aura.textSecondary else if (aura.isDark) Color(0xFF8E8E93) else aura.textSecondary
    val iconTint = if (aura.isDark) Color(0xFFE5E5EA) else aura.textPrimary
    val chevronTint = if (glassConfig.enabled) aura.textTertiary else if (aura.isDark) Color(0xFF6E6E73) else aura.textTertiary
    val badgeBg = if (glassConfig.enabled) aura.surfaceSubtle else if (aura.isDark) Color(0xFF2C2C2E) else aura.unselectedChipBg
    val backButtonBg = if (glassConfig.enabled) aura.surfaceElevated else if (aura.isDark) Color(0xEB18181B) else aura.surfaceElevated

    val q = searchQuery.trim().lowercase()
    fun matches(vararg terms: String): Boolean {
        if (q.isEmpty()) return true
        return terms.any { it.lowercase().contains(q) }
    }

    val showAccountRow = matches("Account", "profile", "الحساب", "الملف", userName)
    val showPremiumRow = matches("Aura Pulse Premium", "redeem", "membership", "بريميوم", "العضوية", "كود")
    val showRankRow = matches("Rank", "Premium", "Redeem", "Tier", "الرتبة", "بريميوم", "رمز", currentRank.title, earnedTitle.titleEn, earnedTitle.titleAr)
    val showRoadmapRow = matches("XP Roadmap", "Milestones", "Levels", "Rewards", "مسار المستويات", "المستويات", "المكافآت", "خارطة")
    val showShieldFarmingRow = matches("Shield Farming", "Shields", "Vault", "مزرعة الدروع", "الدروع")
    val showAnalyticsRow = matches("Detailed Analytics", "Statistics", "Stats", "الإحصائيات التفصيلية", "الإحصائيات", "التحليلات")
    val showCheckUpdatesRow = matches("Check for Updates", "Updates", "Version", "التحقق من التحديثات", "التحديثات")

    val showEqRow = matches("Equalizer", "audio", "effects", "bass", "spatial", "crossfade", "fade", "المعادل", "الصوت", "المؤثرات", "التلاشي")
    val showAutoResumeRow = matches("Auto-resume", "resume", "playback", "الاستئناف", "التشغيل")
    val showSpeedRow = matches("Default playback speed", "speed", "سرعة", "التشغيل")
    val showDefaultPlayerRow = matches("Default media player", "system", "video", "music", "افتراضي", "مشغل")
    val showBgPlayRow = matches("Background playback", "background", "audio", "الخلفية", "الصوت")

    val mainListItems = remember {
        listOf(
            SettingsListItemSpec(
                id = "downloads",
                icon = Icons.Outlined.ArrowCircleDown,
                titleEn = "Downloads",
                titleAr = "التنزيلات",
                keywords = "downloads offline saved التنزيلات المحفوظة أوفلاين",
                sheet = ActiveSettingsSheet.DOWNLOADS
            ),
            SettingsListItemSpec(
                id = "playback",
                icon = Icons.Outlined.PlayCircle,
                titleEn = "Playback",
                titleAr = "التشغيل",
                keywords = "playback pip timer resume mini bar disc capsule crossfade fade blend التشغيل العائم المؤقت المصغر شريط تلاشي دمج",
                sheet = ActiveSettingsSheet.PLAYBACK
            ),
            SettingsListItemSpec(
                id = "vault",
                icon = Icons.Outlined.Lock,
                titleEn = "Secret Vault & Privacy",
                titleAr = "الخزنة السرية والخصوصية",
                keywords = "vault privacy pin lock content الخزنة القفل الخصوصية",
                sheet = ActiveSettingsSheet.VAULT
            ),
            SettingsListItemSpec(
                id = "appearance",
                icon = Icons.Outlined.Brush,
                titleEn = "Appearance",
                titleAr = "المظهر",
                keywords = "appearance theme dark light oled color mini bar liquid glass agsl optics refraction dispersion المظهر الثيم ليلي نهاري المصغر الزجاج السائل انكسار",
                sheet = ActiveSettingsSheet.APPEARANCE
            ),
            SettingsListItemSpec(
                id = "performance",
                icon = Icons.Outlined.Speed,
                titleEn = "Display & Performance",
                titleAr = "الشاشة والأداء",
                keywords = "performance display fullscreen eye protection notifications الأداء ملء الشاشة",
                sheet = ActiveSettingsSheet.PERFORMANCE
            ),
            SettingsListItemSpec(
                id = "local_music",
                icon = Icons.Outlined.MusicNote,
                titleEn = "Local Music",
                titleAr = "الموسيقى المحلية",
                keywords = "local music scan library audio duration filter exclude folder whatsapp الموسيقى المحلية فحص فلتر مجلدات",
                sheet = ActiveSettingsSheet.LOCAL_MUSIC
            ),
            SettingsListItemSpec(
                id = "storage",
                icon = Icons.Outlined.Storage,
                titleEn = "Storage",
                titleAr = "التخزين",
                keywords = "storage cache clear history التخزين الذاكرة المؤقتة تنظيف",
                sheet = ActiveSettingsSheet.STORAGE
            ),
            SettingsListItemSpec(
                id = "backup",
                icon = Icons.Outlined.Inventory2,
                titleEn = "Backup and Restore",
                titleAr = "النسخ الاحتياطي والاستعادة",
                keywords = "backup restore json export import النسخ الاحتياطي استعادة",
                sheet = ActiveSettingsSheet.BACKUP
            ),
            SettingsListItemSpec(
                id = "misc",
                icon = Icons.Outlined.Pending,
                titleEn = "Miscellaneous",
                titleAr = "خيارات أخرى والتحديثات",
                keywords = "miscellaneous updates statistics roadmap التحديثات الإحصائيات",
                sheet = ActiveSettingsSheet.MISCELLANEOUS
            ),
            SettingsListItemSpec(
                id = "language",
                icon = Icons.Outlined.Language,
                titleEn = "Language",
                titleAr = "اللغة",
                keywords = "language arabic english اللغة العربية الإنجليزية",
                sheet = ActiveSettingsSheet.LANGUAGE
            )
        )
    }

    val filteredMainItems = remember(q, mainListItems) {
        if (q.isEmpty()) mainListItems
        else mainListItems.filter {
            it.titleEn.lowercase().contains(q) ||
                it.titleAr.lowercase().contains(q) ||
                it.keywords.lowercase().contains(q)
        }
    }

    val showThemeEngineCard = matches("Multi-Theme Engine", "themes", "محرك الثيمات", activeStoreTheme.displayName)
    val showAccountProgressSection = showRankRow || showRoadmapRow || showShieldFarmingRow || showAnalyticsRow || showCheckUpdatesRow
    val anyMatches = showAccountRow || showPremiumRow || showAccountProgressSection || showEqRow ||
        showAutoResumeRow || showSpeedRow || showDefaultPlayerRow || showBgPlayRow ||
        filteredMainItems.isNotEmpty() || showThemeEngineCard

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("system_settings_screen")
    ) {
        if (glassConfig.enabled) {
            AuraAtmosphericLayer()
        }
        val settingsDir = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
        AnimatedContent(
            targetState = activeSheet,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(
                        animationSpec = tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                        initialOffsetX = { it * settingsDir }
                    ) + fadeIn(tween(180))) togetherWith (slideOutHorizontally(
                        animationSpec = tween(220),
                        targetOffsetX = { (-it * 0.25f * settingsDir).toInt() }
                    ) + fadeOut(tween(160)))
                } else {
                    (slideInHorizontally(
                        animationSpec = tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                        initialOffsetX = { (-it * 0.25f * settingsDir).toInt() }
                    ) + fadeIn(tween(180))) togetherWith (slideOutHorizontally(
                        animationSpec = tween(220),
                        targetOffsetX = { it * settingsDir }
                    ) + fadeOut(tween(160)))
                } using SizeTransform(clip = false)
            },
            label = "settings_page_navigation",
            modifier = Modifier.fillMaxSize()
        ) { currentPage ->
            if (currentPage == null) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                    LazyColumn(
                        state = settingsListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter)
                            .stableStatusBarsPadding()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 66.dp,
                            bottom = 36.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Large "Settings" Header + Search Bar
                        item(key = "settings_header_search") {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isArabic) "الإعدادات" else "Settings",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 34.sp,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )

                                val searchShapeRadius = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(12f, 24f) else 16f
                                Surface(
                                    shape = RoundedCornerShape(searchShapeRadius.dp),
                                    color = if (glassConfig.enabled) Color.Transparent else searchFieldBg,
                                    border = if (glassConfig.enabled) null else BorderStroke(0.6.dp, cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .liquidGlassSurface(
                                            config = glassConfig,
                                            cornerRadiusDp = searchShapeRadius,
                                            useBackdropCapture = false
                                        )
                                        .testTag("settings_search_bar")
                                ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = if (isArabic) "بحث" else "Search",
                                tint = mutedText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = if (isArabic) "ابحث في الإعدادات" else "Search settings",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = mutedText,
                                            fontSize = 15.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = aura.textPrimary,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    cursorBrush = SolidColor(Color(0xFF30D158)),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (isArabic) "مسح" else "Clear",
                                        tint = mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Top Identity & Membership Card (2-row grouped card)
            if (showAccountRow || showPremiumRow) {
                item(key = "settings_identity_card") {
                    SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                        if (showAccountRow) {
                            val profileSubtitle = String.format(
                                Locale.US,
                                if (isArabic) {
                                    "%sالمستوى %d · %d يوم · %d درع · %.1f ساعة"
                                } else {
                                    "%sLv.%d · %d day streak · %d shields · %.1fh"
                                },
                                if (userName.isBlank()) "" else "$userName · ",
                                xpState.unlockedLevel,
                                uiState.streakDays,
                                uiState.shieldsCount,
                                totalWatchHours
                            )
                            SettingsNavigationRow(
                                icon = Icons.Outlined.Person,
                                title = if (isArabic) "الحساب والملف الشخصي" else "Account & profile",
                                subtitle = profileSubtitle,
                                iconTint = iconTint,
                                titleColor = aura.textPrimary,
                                subtitleColor = mutedText,
                                chevronTint = chevronTint,
                                modifier = Modifier.testTag("settings_account_profile_row"),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenEditProfile()
                                }
                            )
                        }
                        if (showAccountRow && showPremiumRow) {
                            SettingsIndentedDivider(color = dividerColor)
                        }
                        if (showPremiumRow) {
                            SettingsNavigationRow(
                                icon = Icons.Outlined.AutoAwesome,
                                title = "Aura Pulse Premium",
                                subtitle = if (isPremiumActivated) {
                                    if (isArabic) "مفعّلة • جميع المزايا المتقدمة والثيمات مفتوحة" else "Active • All advanced controls and themes unlocked"
                                } else {
                                    if (isArabic) "أدخل كود التفعيل لفتح المزايا المتقدمة" else "Redeem an activation code to unlock advanced controls"
                                },
                                iconTint = if (isPremiumActivated) aura.accentGold else iconTint,
                                titleColor = aura.textPrimary,
                                subtitleColor = mutedText,
                                chevronTint = chevronTint,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    premiumCodeInput = ""
                                    premiumCodeError = null
                                    showPremiumDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // 2b. Account Progress, Rank, Shields, Roadmap, Analytics & Updates (moved from Account hub)
            if (showAccountProgressSection) {
                item(key = "settings_account_progress_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isArabic) "الحساب والتقدم" else "ACCOUNT & PROGRESS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = mutedText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.8.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                            var needsDivider = false

                            if (showRankRow) {
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.EmojiEvents,
                                    title = if (isArabic) "الرتبة ورمز البريميوم" else "Rank & Premium Code",
                                    subtitle = if (isArabic) {
                                        "${currentRank.title} • ${earnedTitle.titleAr}"
                                    } else {
                                        "${currentRank.title} • ${earnedTitle.titleEn}"
                                    },
                                    trailingText = currentRank.title,
                                    iconTint = currentRank.primaryColor,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    modifier = Modifier.testTag("settings_rank_premium_row"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showAccountRankDialog = true
                                    }
                                )
                                needsDivider = true
                            }

                            if (showRoadmapRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.Map,
                                    title = if (isArabic) "مسار المستويات والمكافآت" else "XP Roadmap & Milestones",
                                    trailingText = if (isArabic) "المستوى ${xpState.unlockedLevel}" else "Lv.${xpState.unlockedLevel}",
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    modifier = Modifier.testTag("settings_roadmap_row"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenRoadmap()
                                    }
                                )
                                needsDivider = true
                            }

                            if (showShieldFarmingRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.Shield,
                                    title = if (isArabic) "مزرعة الدروع" else "Shield Farming & Vault",
                                    trailingText = "${uiState.shieldsCount}",
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    modifier = Modifier.testTag("settings_shield_farming_row"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenShieldFarming()
                                    }
                                )
                                needsDivider = true
                            }

                            if (showAnalyticsRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.BarChart,
                                    title = if (isArabic) "الإحصائيات التفصيلية" else "Detailed Analytics",
                                    trailingText = String.format(Locale.US, "%.1fh", totalWatchHours),
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    modifier = Modifier.testTag("settings_analytics_row"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenStatistics()
                                    }
                                )
                                needsDivider = true
                            }

                            if (showCheckUpdatesRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.SystemUpdate,
                                    title = if (isCheckingForUpdates) {
                                        if (isArabic) "جاري التحقق من التحديثات..." else "Checking for updates..."
                                    } else {
                                        if (isArabic) "التحقق من التحديثات" else "Check for Updates"
                                    },
                                    trailingText = "v${BuildConfig.VERSION_NAME}",
                                    iconTint = if (isCheckingForUpdates) aura.accentCyan else iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    modifier = Modifier.testTag("settings_updates_row"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onCheckForUpdates()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Section Header + Audio & Playback Grouped Card
            val showAudioSection = showEqRow || showAutoResumeRow || showSpeedRow || showDefaultPlayerRow || showBgPlayRow
            if (showAudioSection) {
                item(key = "settings_audio_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isArabic) "الصوت وجودة التشغيل" else "AUDIO QUALITY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = mutedText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.8.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                            var needsDivider = false

                            if (showEqRow) {
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.GraphicEq,
                                    title = if (isArabic) "المعادل والمؤثرات" else "Equalizer & effects",
                                    subtitle = if (isArabic) "ضبط ترددات الصوت وتعزيز الجهير والمحيطي" else "Tune 5-band EQ, bass boost, and spatial audio",
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeSheet = ActiveSettingsSheet.EQUALIZER
                                    }
                                )
                                needsDivider = true
                            }

                            if (showAutoResumeRow) {
                                if (needsDivider) SettingsFullDivider(color = dividerColor)
                                // Matches "Direct Source Stream" sleek toggle row in the reference
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val next = !isAutoResumeEnabled
                                            isAutoResumeEnabled = next
                                            streakViewModel.saveAutoResume(next)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isArabic) "الاستئناف التلقائي للتشغيل" else "Auto-resume playback",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.5.sp
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    SettingsPillSwitch(
                                        checked = isAutoResumeEnabled,
                                        activeTrackColor = Color(0xFF30D158),
                                        onCheckedChange = { enabled ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            isAutoResumeEnabled = enabled
                                            streakViewModel.saveAutoResume(enabled)
                                        }
                                    )
                                }
                                needsDivider = true
                            }

                            if (showSpeedRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.Speed,
                                    title = if (isArabic) "السرعة الافتراضية" else "Default speed",
                                    trailingText = "${defaultPlaybackSpeed}x",
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeSheet = ActiveSettingsSheet.SPEED
                                    }
                                )
                                needsDivider = true
                            }

                            if (showDefaultPlayerRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                SettingsNavigationRow(
                                    icon = Icons.Outlined.PlayCircleOutline,
                                    title = if (isArabic) "المشغل الافتراضي" else "Default media player",
                                    badgeText = if (isArabic) "النظام" else "SYSTEM",
                                    trailingText = if (isArabic) "تعيين" else "Configure",
                                    iconTint = iconTint,
                                    titleColor = aura.textPrimary,
                                    subtitleColor = mutedText,
                                    chevronTint = chevronTint,
                                    badgeBg = badgeBg,
                                    modifier = Modifier.testTag("default_media_player_settings_button"),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val opened = runCatching {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                context.startActivity(
                                                    Intent(
                                                        Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                                                        Uri.parse("package:${context.packageName}")
                                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                            } else {
                                                context.startActivity(
                                                    Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                            }
                                            true
                                        }.getOrElse {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                        Uri.parse("package:${context.packageName}")
                                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                )
                                                true
                                            }.getOrDefault(false)
                                        }
                                        if (!opened) {
                                            feedbackMessage = if (isArabic) {
                                                "يرجى فتح إعدادات الهاتف > التطبيقات الافتراضية"
                                            } else {
                                                "Please open Phone Settings > Default Apps"
                                            }
                                        }
                                    }
                                )
                                needsDivider = true
                            }

                            if (showBgPlayRow) {
                                if (needsDivider) SettingsIndentedDivider(color = dividerColor)
                                // Matches bottom green-switch row ("Dolby Atmos") in Screenshot 1
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 64.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (isPremiumActivated) {
                                                val next = !backgroundPlayEnabled
                                                backgroundPlayEnabled = next
                                                streakViewModel.setBackgroundPlayEnabled(next)
                                            } else {
                                                premiumCodeInput = ""
                                                premiumCodeError = null
                                                showPremiumDialog = true
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Headset,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = if (isArabic) "التشغيل في الخلفية" else "Background playback",
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 15.5.sp
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isPremiumActivated) {
                                                    if (isArabic) "استمرار تشغيل الصوت والموسيقى عند إغلاق الشاشة." else "Keep music and audio running seamlessly when the screen locks."
                                                } else {
                                                    if (isArabic) "يتطلب تفعيل Aura Pulse Premium للاستمرار عند قفل الشاشة." else "Requires Aura Pulse Premium to keep audio playing when locked."
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = mutedText,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    SettingsPillSwitch(
                                        checked = backgroundPlayEnabled && isPremiumActivated,
                                        activeTrackColor = Color(0xFF30D158),
                                        onCheckedChange = { enabled ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (isPremiumActivated) {
                                                backgroundPlayEnabled = enabled
                                                streakViewModel.setBackgroundPlayEnabled(enabled)
                                            } else {
                                                premiumCodeInput = ""
                                                premiumCodeError = null
                                                showPremiumDialog = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Main Long Settings List Card (Screenshot 2 structure)
            if (filteredMainItems.isNotEmpty()) {
                item(key = "settings_main_list_card") {
                    SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                        filteredMainItems.forEachIndexed { idx, spec ->
                            val trailing = when (spec.sheet) {
                                ActiveSettingsSheet.APPEARANCE -> if (isArabic) currentThemeMode.labelAr else currentThemeMode.labelEn
                                ActiveSettingsSheet.LANGUAGE -> if (currentLanguage == AppLanguage.ARABIC) "العربية" else "English"
                                else -> null
                            }
                            SettingsNavigationRow(
                                icon = spec.icon,
                                title = if (isArabic) spec.titleAr else spec.titleEn,
                                trailingText = trailing,
                                iconTint = iconTint,
                                titleColor = aura.textPrimary,
                                subtitleColor = mutedText,
                                chevronTint = chevronTint,
                                modifier = Modifier.testTag("settings_row_${spec.id}"),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeSheet = spec.sheet
                                }
                            )
                            if (idx < filteredMainItems.lastIndex) {
                                SettingsIndentedDivider(color = dividerColor)
                            }
                        }
                    }
                }
            }

            // 5. Standalone Bottom Card (Multi-Theme Engine — matches standalone card in Screenshot 2)
            if (showThemeEngineCard) {
                item(key = "settings_theme_engine_card") {
                    SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                        SettingsNavigationRow(
                            icon = Icons.Outlined.Palette,
                            title = if (isArabic) "محرك الثيمات" else "Multi-Theme Engine",
                            trailingText = activeStoreTheme.displayName,
                            iconTint = iconTint,
                            titleColor = aura.textPrimary,
                            subtitleColor = mutedText,
                            chevronTint = chevronTint,
                            modifier = Modifier.testTag("multi_theme_engine_entry"),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isMultiThemeEngineOpen = true
                            }
                        )
                    }
                }
            }

            if (!anyMatches) {
                item(key = "settings_search_empty") {
                    SettingsGroupedCard(containerColor = cardSurface, borderColor = cardBorder) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "لم يتم العثور على إعدادات مطابقة" else "No matching settings found",
                                style = MaterialTheme.typography.bodyMedium.copy(color = mutedText)
                            )
                        }
                    }
                }
            }

            // 6. Centered Footer (version + real interactive shortcuts)
            item(key = "settings_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "aura pulse ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = mutedText,
                                fontSize = 12.sp
                            )
                        )
                        FooterLink(
                            label = if (isCheckingForUpdates) {
                                if (isArabic) "جاري التحقق..." else "Checking..."
                            } else {
                                if (isArabic) "التحديثات" else "Updates"
                            },
                            color = if (isCheckingForUpdates) aura.accentCyan else aura.textPrimary.copy(alpha = 0.85f),
                            onClick = onCheckForUpdates
                        )
                        FooterLink(
                            label = if (isArabic) "الثيمات" else "Themes",
                            color = aura.textPrimary.copy(alpha = 0.85f),
                            onClick = { isMultiThemeEngineOpen = true }
                        )
                        FooterLink(
                            label = if (isArabic) "النسخ الاحتياطي" else "Backup",
                            color = aura.textPrimary.copy(alpha = 0.85f),
                            onClick = { activeSheet = ActiveSettingsSheet.BACKUP }
                        )
                        FooterLink(
                            label = if (isArabic) "الإحصائيات" else "Stats",
                            color = aura.textPrimary.copy(alpha = 0.85f),
                            onClick = onOpenStatistics
                        )
                    }
                    Text(
                        text = if (isArabic) "~مشغل الفيديو والموسيقى المحلي والوسائط دون اتصال" else "~Local Video & Music Media Playback Engine",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = mutedText.copy(alpha = 0.8f),
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    )
                }
                    }
                    }
                    }

                    // Pinned Floating Circular Back Button for Main Settings Page
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .stableStatusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBack()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .liquidGlassSurface(
                                    config = glassConfig,
                                    isCircle = true,
                                    useBackdropCapture = false
                                )
                                .then(
                                    if (!glassConfig.enabled) {
                                        Modifier
                                            .background(backButtonBg)
                                            .border(0.8.dp, cardBorder, CircleShape)
                                    } else Modifier
                                )
                                .testTag("system_settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = aura.textPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else {
                SettingsDetailPageScreen(
                    activeSheet = currentPage,
                    onBack = { activeSheet = null },
                    isArabic = isArabic,
                    haptic = haptic,
                    streakViewModel = streakViewModel,
                    listenManager = listenManager,
                    currentThemeMode = currentThemeMode,
                    onThemeModeChange = onThemeModeChange,
                    currentLanguage = currentLanguage,
                    onLanguageChange = onLanguageChange,
                    isPremiumActivated = isPremiumActivated,
                    currentRgbAccent = currentRgbAccent,
                    onRgbAccentChange = {
                        currentRgbAccent = it
                        streakViewModel.saveRgbAccentColor(it)
                    },
                    isOledBlackMode = isOledBlackMode,
                    onOledBlackChange = {
                        isOledBlackMode = it
                        streakViewModel.saveOledBlackEnabled(it)
                    },
                    isFullScreenMode = isFullScreenMode,
                    isAutoResumeEnabled = isAutoResumeEnabled,
                    onAutoResumeChange = {
                        isAutoResumeEnabled = it
                        streakViewModel.saveAutoResume(it)
                    },
                    defaultPlaybackSpeed = defaultPlaybackSpeed,
                    onDefaultSpeedChange = {
                        defaultPlaybackSpeed = it
                        streakViewModel.saveDefaultSpeed(it)
                    },
                    selectedCustomThemeIndex = selectedCustomThemeIndex,
                    onSelectedCustomThemeIndexChange = {
                        selectedCustomThemeIndex = it
                        streakViewModel.saveSelectedThemePresetIndex(it)
                    },
                    eyeProtectionEnabled = eyeProtectionEnabled,
                    onEyeProtectionChange = {
                        eyeProtectionEnabled = it
                        streakViewModel.setEyeProtectionEnabled(it)
                    },
                    backgroundPlayEnabled = backgroundPlayEnabled,
                    onBackgroundPlayChange = {
                        backgroundPlayEnabled = it
                        streakViewModel.setBackgroundPlayEnabled(it)
                    },
                    pipModeEnabled = pipModeEnabled,
                    onPipModeChange = {
                        pipModeEnabled = it
                        streakViewModel.setPipModeEnabled(it)
                    },
                    isVaultUnlocked = isVaultUnlocked,
                    hasCustomVaultPin = hasCustomVaultPin,
                    onOpenVaultAuth = {
                        vaultPinInput = ""
                        vaultPinError = null
                        showVaultAuthDialog = true
                    },
                    onLockVault = {
                        isVaultUnlocked = false
                        feedbackMessage = if (isArabic) "تم قفل الخزنة" else "Vault locked"
                    },
                    onOpenChangeVaultPin = {
                        newVaultPinInput = ""
                        vaultPinError = null
                        showChangeVaultPinDialog = true
                    },
                    onOpenPremiumDialog = {
                        premiumCodeInput = ""
                        premiumCodeError = null
                        showPremiumDialog = true
                    },
                    onOpenMultiThemeEngine = { isMultiThemeEngineOpen = true },
                    onExportBackup = { exportBackupLauncher.launch("aura_pulse_backup.json") },
                    onRestoreBackup = { restoreBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                    onCheckForUpdates = onCheckForUpdates,
                    isCheckingForUpdates = isCheckingForUpdates,
                    onOpenStatistics = onOpenStatistics,
                    onOpenRoadmap = onOpenRoadmap,
                    onNavigateToListen = onNavigateToListen,
                    onOpenLiquidGlassLab = { isLiquidGlassLabOpen = true },
                    onFeedback = { feedbackMessage = it }
                )
            }
        }

        // Premium Activation Dialog
        if (showPremiumDialog) {
            SettingsPremiumDialog(
                isPremiumActivated = isPremiumActivated,
                isArabic = isArabic,
                premiumCodeInput = premiumCodeInput,
                onPremiumCodeChange = { premiumCodeInput = it },
                premiumCodeError = premiumCodeError,
                onClearError = { premiumCodeError = null },
                onConfirm = {
                    if (isPremiumActivated) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        streakViewModel.setPremiumActivated(false, isArabic = isArabic)
                        showPremiumDialog = false
                    } else if (SecurityUtils.verifyPremiumRedeemCode(premiumCodeInput)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        streakViewModel.setPremiumActivated(true, isArabic = isArabic)
                        premiumCodeInput = ""
                        premiumCodeError = null
                        showPremiumDialog = false
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        premiumCodeError = if (isArabic) "كود التفعيل غير صحيح" else "Invalid redeem code"
                    }
                },
                onDismiss = { showPremiumDialog = false }
            )
        }

        // Rank & Premium Code Dialog (moved from Account hub)
        if (showAccountRankDialog) {
            AccountRankAndRedeemDialog(
                streakDays = uiState.streakDays,
                currentRank = currentRank,
                earnedTitle = earnedTitle,
                isPremiumActivated = isPremiumActivated,
                isArabic = isArabic,
                onActivatePremiumWithCode = {
                    streakViewModel.setPremiumActivated(true, isArabic = isArabic)
                },
                onDeactivatePremium = {
                    streakViewModel.setPremiumActivated(false, isArabic = isArabic)
                },
                onDismiss = { showAccountRankDialog = false }
            )
        }

        // Vault Auth Dialog
        if (showVaultAuthDialog) {
            SettingsVaultPinDialog(
                isChangeMode = false,
                hasCustomVaultPin = hasCustomVaultPin,
                isArabic = isArabic,
                pinInput = vaultPinInput,
                onPinChange = {
                    vaultPinInput = it
                    vaultPinError = null
                },
                pinError = vaultPinError,
                onConfirm = {
                    if (streakViewModel.verifyVaultPin(vaultPinInput)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isVaultUnlocked = true
                        vaultPinInput = ""
                        vaultPinError = null
                        showVaultAuthDialog = false
                        feedbackMessage = if (isArabic) "تم فتح الخزنة السرية" else "Secret vault unlocked"
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vaultPinError = if (isArabic) "رمز PIN غير صحيح" else "Incorrect PIN"
                    }
                },
                onDismiss = { showVaultAuthDialog = false }
            )
        }

        // Change Vault PIN Dialog
        if (showChangeVaultPinDialog) {
            SettingsVaultPinDialog(
                isChangeMode = true,
                hasCustomVaultPin = hasCustomVaultPin,
                isArabic = isArabic,
                pinInput = newVaultPinInput,
                onPinChange = {
                    newVaultPinInput = it
                    vaultPinError = null
                },
                pinError = vaultPinError,
                onConfirm = {
                    if (newVaultPinInput.length == 4 && newVaultPinInput.all { it.isDigit() }) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        streakViewModel.saveVaultPin(newVaultPinInput)
                        hasCustomVaultPin = true
                        newVaultPinInput = ""
                        vaultPinError = null
                        showChangeVaultPinDialog = false
                        feedbackMessage = if (isArabic) "تم حفظ رمز PIN الجديد بأمان" else "New Vault PIN saved securely"
                    } else {
                        vaultPinError = if (isArabic) "أدخل 4 أرقام بالضبط" else "Enter exactly 4 digits"
                    }
                },
                onDismiss = { showChangeVaultPinDialog = false }
            )
        }

        // Bottom Feedback Pill
        AnimatedVisibility(
            visible = feedbackMessage != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp)
        ) {
            val pillRadius = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(12f, 24f) else 16f
            CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
                Surface(
                    shape = RoundedCornerShape(pillRadius.dp),
                    color = if (glassConfig.enabled) Color.Transparent else if (aura.isDark) Color(0xFF1C1C20) else aura.dialogBg.copy(alpha = maxOf(aura.dialogBg.alpha, 0.95f)),
                    border = if (glassConfig.enabled) null else BorderStroke(0.8.dp, cardBorder),
                    shadowElevation = if (glassConfig.enabled) 0.dp else 10.dp,
                    modifier = Modifier.liquidGlassSurface(
                        config = glassConfig,
                        cornerRadiusDp = pillRadius,
                        useBackdropCapture = false,
                        minOpacity = 0.95f
                    )
                ) {
                    Text(
                        text = feedbackMessage ?: "",
                        modifier = Modifier
                            .clickable { feedbackMessage = null }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Multi-Theme Engine Sub-Screen
        AnimatedVisibility(
            visible = isMultiThemeEngineOpen,
            enter = slideInHorizontally(
                animationSpec = tween(290, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                initialOffsetX = { it * settingsDir }
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(240, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)),
                targetOffsetX = { it * settingsDir }
            )
        ) {
            MultiThemeEngineScreen(
                streakViewModel = streakViewModel,
                isArabic = isArabic,
                onBack = { isMultiThemeEngineOpen = false }
            )
        }

        // Liquid Glass Lab (AGSL) Sub-Screen
        AnimatedVisibility(
            visible = isLiquidGlassLabOpen,
            enter = slideInHorizontally(
                animationSpec = tween(290, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                initialOffsetX = { it * settingsDir }
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(240, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)),
                targetOffsetX = { it * settingsDir }
            )
        ) {
            LiquidGlassLabScreen(
                streakViewModel = streakViewModel,
                isArabic = isArabic,
                onBack = { isLiquidGlassLabOpen = false }
            )
        }
    }
}

@Composable
private fun SettingsGroupedCard(
    containerColor: Color,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    val glassConfig = LocalLiquidGlassConfig.current
    if (glassConfig.enabled) {
        LiquidGlassBackdropSurface(
            config = glassConfig,
            cornerRadiusDp = glassConfig.cornerRadiusDp.coerceIn(14f, 30f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = containerColor,
            border = BorderStroke(0.6.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsIndentedDivider(color: Color) {
    HorizontalDivider(
        thickness = 0.6.dp,
        color = color,
        modifier = Modifier.padding(start = 52.dp)
    )
}

@Composable
private fun SettingsFullDivider(color: Color) {
    HorizontalDivider(
        thickness = 0.6.dp,
        color = color
    )
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    trailingText: String? = null,
    iconTint: Color,
    titleColor: Color,
    subtitleColor: Color,
    chevronTint: Color,
    badgeBg: Color = Color(0xFF2C2C2E),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = titleColor,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!badgeText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg
                        ) {
                            Text(
                                text = badgeText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = titleColor.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.4.sp
                                )
                            )
                        }
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = subtitleColor,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = subtitleColor,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = chevronTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun SettingsPillSwitch(
    checked: Boolean,
    activeTrackColor: Color = Color(0xFF30D158),
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeTrackColor else Color(0xFF39393D),
        animationSpec = tween(180),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(180),
        label = "switch_thumb"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun FooterLink(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodySmall.copy(
            color = color,
            fontSize = 12.sp,
            textDecoration = TextDecoration.Underline
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 1.dp)
    )
}
