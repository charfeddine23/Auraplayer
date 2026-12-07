package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.preferences.StreakPreferencesRepository
import com.example.data.util.LocalMediaScanner
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.GlassAlertDialog
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import com.example.ui.viewmodel.StreakViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun VaultScreen(
    onBack: () -> Unit,
    isArabic: Boolean = true,
    modifier: Modifier = Modifier,
    streakViewModel: StreakViewModel? = null,
    onPlayMedia: (MediaItem) -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { StreakPreferencesRepository.getInstance(context) }

    val vmVaultIdsState = streakViewModel?.vaultMediaIds?.collectAsState()
    var localFallbackVaultIds by remember { mutableStateOf(prefsRepo.getVaultMediaIds()) }
    val vaultMediaIds: Set<String> = vmVaultIdsState?.value ?: localFallbackVaultIds

    var isUnlocked by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    var showChangePinDialog by remember { mutableStateOf(false) }
    var hasCustomPin by remember {
        mutableStateOf(streakViewModel?.hasCustomVaultPin() ?: prefsRepo.hasCustomVaultPin())
    }

    var allDeviceVideos by remember { mutableStateOf<List<LocalDeviceVideo>>(emptyList()) }
    var isLoadingVideos by remember { mutableStateOf(false) }
    val thumbnailCache = remember { mutableStateMapOf<String, ImageBitmap>() }

    fun triggerPinShake(errorMsg: String) {
        pinError = errorMsg
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            val offsets = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
            delay(220L)
            enteredPin = ""
        }
    }

    fun submitDigit(digit: String) {
        if (enteredPin.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        pinError = null
        val updated = enteredPin + digit
        enteredPin = updated
        if (updated.length == 4) {
            val verified = streakViewModel?.verifyVaultPin(updated) ?: prefsRepo.verifyVaultPin(updated)
            if (verified) {
                isUnlocked = true
                enteredPin = ""
                pinError = null
            } else {
                triggerPinShake(
                    if (isArabic) "رمز PIN غير صحيح" else "Incorrect PIN"
                )
            }
        }
    }

    fun hideUrisToVault(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            val (keysToHide, newlyParsed) = withContext(Dispatchers.IO) {
                val scannedSnapshot = if (LocalMediaScanner.hasStorageOrVideoPermission(context)) {
                    LocalMediaScanner.scanDeviceVideos(context)
                } else {
                    allDeviceVideos
                }
                val keys = ArrayList<String>(uris.size * 2)
                val parsedItems = ArrayList<LocalDeviceVideo>(uris.size)

                uris.forEach { uri ->
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    val resolvedMediaUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        runCatching { MediaStore.getMediaUri(context, uri) }.getOrNull()
                    } else null
                    val parsed = runCatching {
                        LocalMediaScanner.parseUriToLocalVideo(context, resolvedMediaUri ?: uri)
                    }.getOrNull()

                    val matchedDeviceVideo = scannedSnapshot.firstOrNull { candidate ->
                        (resolvedMediaUri != null && candidate.uriString == resolvedMediaUri.toString()) ||
                            (parsed != null &&
                                candidate.title.equals(parsed.title, ignoreCase = true) &&
                                (parsed.sizeText == "Local File" || candidate.sizeText == parsed.sizeText) &&
                                (parsed.durationMs <= 0L || kotlin.math.abs(candidate.durationMs - parsed.durationMs) < 1500L))
                    }

                    if (matchedDeviceVideo != null) {
                        keys.add(prefsRepo.canonicalVideoKey(matchedDeviceVideo.id, matchedDeviceVideo.uriString))
                        keys.add(matchedDeviceVideo.id)
                        parsedItems.add(matchedDeviceVideo)
                    } else if (parsed != null) {
                        keys.add(prefsRepo.canonicalVideoKey(parsed.id, parsed.uriString))
                        resolvedMediaUri?.let { mediaUri ->
                            keys.add(prefsRepo.canonicalVideoKey(parsed.id, mediaUri.toString()))
                        }
                        parsedItems.add(parsed)
                    }
                }
                keys.distinct() to (scannedSnapshot + parsedItems).distinctBy {
                    prefsRepo.canonicalVideoKey(it.id, it.uriString)
                }
            }
            if (keysToHide.isNotEmpty()) {
                if (newlyParsed.isNotEmpty()) {
                    allDeviceVideos = newlyParsed
                }
                if (streakViewModel != null) {
                    streakViewModel.setVideosVaulted(keysToHide, vaulted = true)
                } else {
                    localFallbackVaultIds = prefsRepo.setVaultMediaHidden(keysToHide, hidden = true)
                }
            }
        }
    }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        hideUrisToVault(uris)
    }

    LaunchedEffect(isUnlocked, vaultMediaIds) {
        if (isUnlocked) {
            isLoadingVideos = allDeviceVideos.isEmpty()
            val scanned = withContext(Dispatchers.IO) {
                LocalMediaScanner.scanDeviceVideos(context)
            }
            // Also resolve any vaulted URI keys that might not appear in MediaStore query
            val knownKeys = scanned.mapTo(HashSet()) {
                prefsRepo.canonicalVideoKey(it.id, it.uriString)
            }
            val extraResolved = withContext(Dispatchers.IO) {
                vaultMediaIds.mapNotNull { key ->
                    if (knownKeys.contains(key)) return@mapNotNull null
                    val rawUri = when {
                        key.startsWith("uri:") -> key.removePrefix("uri:")
                        key.startsWith("content://") -> key
                        else -> null
                    } ?: return@mapNotNull null
                    runCatching {
                        LocalMediaScanner.parseUriToLocalVideo(context, Uri.parse(rawUri))
                    }.getOrNull()
                }
            }
            allDeviceVideos = (scanned + extraResolved).distinctBy {
                prefsRepo.canonicalVideoKey(it.id, it.uriString)
            }
            isLoadingVideos = false
        }
    }

    val vaultedVideos = remember(allDeviceVideos, vaultMediaIds) {
        if (vaultMediaIds.isEmpty()) emptyList()
        else allDeviceVideos.filter { vid ->
            val key = prefsRepo.canonicalVideoKey(vid.id, vid.uriString)
            vaultMediaIds.contains(key) || vaultMediaIds.contains(vid.id)
        }
    }

    LaunchedEffect(vaultedVideos) {
        vaultedVideos.forEach { video ->
            val key = prefsRepo.canonicalVideoKey(video.id, video.uriString)
            if (thumbnailCache.containsKey(key)) return@forEach
            val uriStr = video.uriString ?: return@forEach
            val mem = LocalMediaScanner.getMemoryCachedThumbnail(uriStr)
            if (mem != null) {
                thumbnailCache[key] = mem.asImageBitmap()
            } else {
                val bmp: Bitmap? = withContext(Dispatchers.IO) {
                    runCatching {
                        LocalMediaScanner.extractFastVideoThumbnail(
                            context = context,
                            uri = Uri.parse(uriStr),
                            durationMs = video.durationMs
                        )
                    }.getOrNull()
                }
                if (bmp != null && !bmp.isRecycled) {
                    thumbnailCache[key] = bmp.asImageBitmap()
                }
            }
        }
    }

    BackHandler {
        if (showChangePinDialog) {
            showChangePinDialog = false
        } else {
            onBack()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "vault_glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vault_pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(aura.background)
            .testTag("vault_screen")
    ) {
        AuraAtmosphericLayer()

        CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .stableStatusBarsPadding()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBack()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .glassContainer(
                                    isCircle = true,
                                    fallbackBg = aura.iconButtonBg,
                                    useBackdropCapture = true
                                )
                                .testTag("vault_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = aura.textPrimary
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = aura.accentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isArabic) "الخزينة الخاصة" else "Private Vault",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = aura.textPrimary
                                    )
                                )
                            }
                            if (isUnlocked) {
                                Text(
                                    text = if (isArabic) {
                                        "${vaultedVideos.size} فيديو مخفي بأمان"
                                    } else {
                                        "${vaultedVideos.size} secured videos"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = aura.textSecondary,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }

                    if (isUnlocked) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    mediaPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .glassContainer(isCircle = true, fallbackBg = aura.iconButtonBg)
                                    .testTag("vault_add_video_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = if (isArabic) "إخفاء فيديو" else "Hide Video",
                                    tint = aura.accentCyan
                                )
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showChangePinDialog = true
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .glassContainer(isCircle = true, fallbackBg = aura.iconButtonBg)
                                    .testTag("vault_change_pin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = if (isArabic) "تغيير الرمز" else "Change PIN",
                                    tint = aura.textPrimary
                                )
                            }

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isUnlocked = false
                                    enteredPin = ""
                                    pinError = null
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .glassContainer(isCircle = true, fallbackBg = aura.iconButtonBg)
                                    .testTag("vault_lock_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = if (isArabic) "قفل الآن" else "Lock Now",
                                    tint = aura.accentGold
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = isUnlocked,
                    transitionSpec = {
                        fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "vault_state_content"
                ) { unlocked ->
                    if (!unlocked) {
                        // PIN Pad Lock Screen
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassSurface(
                                defaultRadiusDp = 28f,
                                minGlassRadiusDp = 16f,
                                maxGlassRadiusDp = 36f,
                                fallbackColor = aura.surfaceCard,
                                fallbackBorder = BorderStroke(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(
                                            aura.accentCyan.copy(alpha = 0.5f),
                                            aura.accentViolet.copy(alpha = 0.4f)
                                        )
                                    )
                                ),
                                useAgslBackdrop = true,
                                accentColor = aura.accentCyan,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 420.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 26.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        aura.accentCyanSoft,
                                                        aura.accentViolet.copy(alpha = 0.14f)
                                                    )
                                                )
                                            )
                                            .border(1.4.dp, aura.accentCyan.copy(alpha = pulseAlpha), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = aura.accentCyan,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = if (isArabic) "أدخل رمز الخزينة" else "Enter Vault PIN",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = if (!hasCustomPin) {
                                            if (isArabic) "الرمز الافتراضي: 1234 — يمكنك تغييره بعد الفتح" else "Default PIN: 1234 — customize after unlocking"
                                        } else {
                                            if (isArabic) "مقاطعك المخفية محمية برمزك الشخصي" else "Hidden videos are encrypted behind your PIN"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = aura.textSecondary,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    // 4 PIN Dots
                                    Row(
                                        modifier = Modifier
                                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(4) { index ->
                                            val filled = index < enteredPin.length
                                            Box(
                                                modifier = Modifier
                                                    .size(if (filled) 16.dp else 14.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            pinError != null -> Color(0xFFFF5252)
                                                            filled -> aura.accentCyan
                                                            else -> aura.textSecondary.copy(alpha = 0.25f)
                                                        }
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (filled) aura.accentCyan else aura.borderSubtle,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = pinError ?: " ",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = Color(0xFFFF6B6B),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Keypad 3x4
                                    val rows = listOf(
                                        listOf("1", "2", "3"),
                                        listOf("4", "5", "6"),
                                        listOf("7", "8", "9"),
                                        listOf("C", "0", "⌫")
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        rows.forEach { rowDigits ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                rowDigits.forEach { keyLabel ->
                                                    Surface(
                                                        onClick = {
                                                            when (keyLabel) {
                                                                "C" -> {
                                                                    enteredPin = ""
                                                                    pinError = null
                                                                }
                                                                "⌫" -> {
                                                                    if (enteredPin.isNotEmpty()) {
                                                                        enteredPin = enteredPin.dropLast(1)
                                                                        pinError = null
                                                                    }
                                                                }
                                                                else -> submitDigit(keyLabel)
                                                            }
                                                        },
                                                        shape = CircleShape,
                                                        color = if (keyLabel == "C" || keyLabel == "⌫") {
                                                            Color.Transparent
                                                        } else {
                                                            aura.surfaceElevated.copy(alpha = 0.96f)
                                                        },
                                                        border = if (keyLabel == "C" || keyLabel == "⌫") null else BorderStroke(
                                                            0.8.dp,
                                                            aura.borderSubtle.copy(alpha = 0.45f)
                                                        ),
                                                        modifier = Modifier
                                                            .size(62.dp)
                                                            .testTag("vault_pin_key_$keyLabel")
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            if (keyLabel == "⌫") {
                                                                Icon(
                                                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                                    contentDescription = "Backspace",
                                                                    tint = aura.textPrimary,
                                                                    modifier = Modifier.size(22.dp)
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = keyLabel,
                                                                    style = MaterialTheme.typography.titleLarge.copy(
                                                                        color = if (keyLabel == "C") aura.textSecondary else aura.textPrimary,
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontFeatureSettings = "tnum"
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
                    } else {
                        // Unlocked Vault Content
                        when {
                            isLoadingVideos -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = aura.accentCyan)
                                }
                            }
                            vaultedVideos.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassSurface(
                                        defaultRadiusDp = 24f,
                                        fallbackColor = aura.surfaceCard,
                                        fallbackBorder = BorderStroke(1.dp, aura.borderSubtle.copy(alpha = 0.45f)),
                                        useAgslBackdrop = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 460.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(28.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(aura.accentCyanSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VisibilityOff,
                                                    contentDescription = null,
                                                    tint = aura.accentCyan,
                                                    modifier = Modifier.size(34.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = if (isArabic) "الخزينة فارغة حالياً" else "Your Vault is Empty",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = if (isArabic) {
                                                    "اضغط مطولاً على أي فيديو في صفحة المشاهدة واختر إخفاء، أو أضف من هنا لإخفائه برمز PIN."
                                                } else {
                                                    "Long-press any video in Watch and tap Hide to Vault, or pick videos here to keep them private."
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textSecondary,
                                                    lineHeight = 19.sp
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(20.dp))
                                            Button(
                                                onClick = {
                                                    mediaPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = aura.accentCyan,
                                                    contentColor = Color(0xFF061018)
                                                ),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("vault_empty_add_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isArabic) "إخفاء فيديوهات الآن" else "Hide Videos Now",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = vaultedVideos,
                                        key = { prefsRepo.canonicalVideoKey(it.id, it.uriString) }
                                    ) { video ->
                                        val key = prefsRepo.canonicalVideoKey(video.id, video.uriString)
                                        VaultVideoRowCard(
                                            video = video,
                                            thumbnail = thumbnailCache[key],
                                            isArabic = isArabic,
                                            onPlay = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onPlayMedia(video.toVaultMediaItem())
                                            },
                                            onUnhide = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (streakViewModel != null) {
                                                    streakViewModel.setVideosVaulted(
                                                        listOf(key, video.id),
                                                        vaulted = false
                                                    )
                                                } else {
                                                    localFallbackVaultIds = prefsRepo.setVaultMediaHidden(
                                                        listOf(key, video.id),
                                                        hidden = false
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showChangePinDialog) {
            VaultChangePinDialog(
                isArabic = isArabic,
                onDismiss = { showChangePinDialog = false },
                onSavePin = { newPin ->
                    val ok = streakViewModel?.saveVaultPin(newPin) ?: prefsRepo.saveVaultPin(newPin)
                    if (ok) {
                        hasCustomPin = true
                        showChangePinDialog = false
                    }
                    ok
                }
            )
        }
    }
}

@Composable
private fun VaultVideoRowCard(
    video: LocalDeviceVideo,
    thumbnail: ImageBitmap?,
    isArabic: Boolean,
    onPlay: () -> Unit,
    onUnhide: () -> Unit
) {
    val aura = MaterialTheme.aura
    GlassSurface(
        defaultRadiusDp = 18f,
        fallbackColor = aura.surfaceCard,
        fallbackBorder = BorderStroke(0.8.dp, aura.borderSubtle.copy(alpha = 0.45f)),
        useAgslBackdrop = true,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .testTag("vault_video_card_${video.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(aura.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = aura.accentCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC060910),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                ) {
                    Text(
                        text = video.durationText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${video.resolutionText} • ${video.sizeText}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = aura.textSecondary,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(aura.accentCyan.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = if (isArabic) "تشغيل" else "Play",
                        tint = aura.accentCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onUnhide,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(aura.surfaceElevated)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = if (isArabic) "إظهار في المكتبة" else "Restore to Watch",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultChangePinDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSavePin: (String) -> Boolean
) {
    val aura = MaterialTheme.aura
    var pinInput by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
        GlassAlertDialog(
            onDismissRequest = onDismiss,
            containerColor = aura.surfaceCard,
            title = {
                Text(
                    text = if (isArabic) "تعيين رمز PIN جديد" else "Set New Vault PIN",
                    color = aura.textPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(4)
                            pinInput = filtered
                            errorText = null
                        },
                        label = { Text(if (isArabic) "الرمز الجديد (4 أرقام)" else "New 4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = aura.accentCyan,
                            unfocusedBorderColor = aura.borderSubtle,
                            focusedTextColor = aura.textPrimary,
                            unfocusedTextColor = aura.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(4)
                            confirmInput = filtered
                            errorText = null
                        },
                        label = { Text(if (isArabic) "تأكيد الرمز" else "Confirm PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = aura.accentCyan,
                            unfocusedBorderColor = aura.borderSubtle,
                            focusedTextColor = aura.textPrimary,
                            unfocusedTextColor = aura.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = Color(0xFFFF6B6B),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            pinInput.length != 4 -> {
                                errorText = if (isArabic) "يجب أن يتكون الرمز من 4 أرقام" else "PIN must be 4 digits"
                            }
                            pinInput != confirmInput -> {
                                errorText = if (isArabic) "الرمزان غير متطابقين" else "PINs do not match"
                            }
                            !onSavePin(pinInput) -> {
                                errorText = if (isArabic) "تعذر حفظ الرمز" else "Could not save PIN"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = aura.accentCyan,
                        contentColor = Color(0xFF061018)
                    )
                ) {
                    Text(if (isArabic) "حفظ" else "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = aura.textSecondary)
                }
            }
        )
    }
}

private fun LocalDeviceVideo.toVaultMediaItem(): MediaItem {
    return MediaItem(
        id = id,
        title = title,
        titleArabic = title,
        subtitleBadge = "PRIVATE VAULT",
        episodesFreeBadge = resolutionText,
        year = "Vault",
        seasonsOrDuration = durationText,
        maturityRating = "Private",
        qualityTag = resolutionText,
        genresText = "$folderName • $sizeText",
        description = "Protected private vault video.",
        posterRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        backdropRes = if (thumbnailRes != 0) thumbnailRes else R.drawable.img_hero_poster,
        uriString = uriString
    )
}
