package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LocalAudioTrack
import com.example.data.util.LocalMediaScanner
import com.example.ui.components.LocalFloatingBottomBarPadding
import com.example.ui.components.WatchEditorialEmptyCard
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.AuraAtmosphericLayer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LiquidGlassBackdropHolder
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassBackdrop
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LocalMinGlassOpacity
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.stableStatusBarsPadding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class HistoryTab(val labelEn: String, val labelAr: String) {
    SONGS("Songs", "الأغاني"),
    ARTISTS("Artists", "الفنانون"),
    ALBUMS("Albums", "الألبومات")
}

private enum class HistorySort(val labelEn: String, val labelAr: String) {
    RECENT("Most Recent", "الأحدث أولاً"),
    TITLE("Title (A-Z)", "الاسم (أ-ي)"),
    ARTIST("Artist", "الفنان"),
    DURATION("Duration", "المدة")
}

@Composable
internal fun ListenHistoryScreen(
    isArabic: Boolean,
    tracks: List<LocalAudioTrack>,
    currentTrackId: String,
    isPlaying: Boolean,
    downloadedIds: Set<String>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onPlayTrack: (LocalAudioTrack, List<LocalAudioTrack>) -> Unit,
    onPlaySequential: (List<LocalAudioTrack>) -> Unit = { list -> list.firstOrNull()?.let { onPlayTrack(it, list) } },
    onShufflePlay: (List<LocalAudioTrack>) -> Unit,
    onToggleDownload: (LocalAudioTrack) -> Unit,
    onToggleBatchDownload: (List<LocalAudioTrack>, Boolean) -> Unit,
    onQueueNext: (LocalAudioTrack) -> Unit,
    onAddToQueue: (LocalAudioTrack) -> Unit,
    onAddToPlaylist: (LocalAudioTrack) -> Unit,
    onToggleFavorite: (LocalAudioTrack) -> Unit,
    onEditMetadata: (LocalAudioTrack) -> Unit,
    onRemoveFromHistory: (LocalAudioTrack) -> Unit,
    onClearAllHistory: () -> Unit,
    onOpenProfileStudio: () -> Unit,
    onMissingCoverResolve: (LocalAudioTrack) -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    val bottomDockPadding = LocalFloatingBottomBarPadding.current

    var selectedTab by remember { mutableStateOf(HistoryTab.SONGS) }
    var selectedSort by remember { mutableStateOf(HistorySort.RECENT) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSortMenu by remember { mutableStateOf(false) }
    var activeFilterLabel by remember { mutableStateOf<String?>(null) }
    var activeFilterTracks by remember { mutableStateOf<List<LocalAudioTrack>?>(null) }

    BackHandler {
        when {
            activeFilterTracks != null -> {
                activeFilterTracks = null
                activeFilterLabel = null
            }
            isSearchVisible -> {
                isSearchVisible = false
                searchQuery = ""
            }
            else -> onBack()
        }
    }

    val baseTracks = activeFilterTracks ?: tracks
    val filteredSortedTracks = remember(baseTracks, searchQuery, selectedSort) {
        val q = searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            baseTracks
        } else {
            baseTracks.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true) ||
                    it.album.contains(q, ignoreCase = true)
            }
        }
        when (selectedSort) {
            HistorySort.RECENT -> filtered
            HistorySort.TITLE -> filtered.sortedBy { it.title.lowercase(Locale.getDefault()) }
            HistorySort.ARTIST -> filtered.sortedBy { it.artist.lowercase(Locale.getDefault()) }
            HistorySort.DURATION -> filtered.sortedByDescending { it.durationSeconds }
        }
    }

    val totalSeconds = remember(baseTracks) {
        baseTracks.sumOf { it.durationSeconds.toLong() }
    }
    val durationFormatted = remember(totalSeconds, isArabic) {
        val hours = totalSeconds / 3600L
        val mins = (totalSeconds % 3600L) / 60L
        if (hours > 0L) {
            if (isArabic) "${hours}س ${mins}د" else "${hours}h ${mins}m"
        } else {
            if (isArabic) "${mins} دقيقة" else "$mins min"
        }
    }

    val allDownloaded = remember(filteredSortedTracks, downloadedIds) {
        filteredSortedTracks.isNotEmpty() && filteredSortedTracks.all { downloadedIds.contains(it.id) }
    }

    val glassConfig = LocalLiquidGlassConfig.current
    val powerSave = LocalAuraPowerSave.current
    val captureHistoryGlassBackdrop = !powerSave.isUltraBatterySaverActive
    val historyBackdropLayer = rememberGraphicsLayer()
    var historyBackdropOrigin by remember { mutableStateOf(Offset.Zero) }
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val screenBg = aura.background
    val floatingPillBg = aura.surfaceElevated
    val heroCardBg = aura.surfaceCard
    val capsuleTrackBg = aura.surfaceSubtle
    val activeTabBg = if (aura.isDark) Color(0xFF3E372F) else Color(0xFFFFFFFF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            headerPalette.warmGlowColor,
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.20f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.24f, size.height * 0.20f)
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("listen_history_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    historyBackdropOrigin = coords.positionInRoot()
                }
                .then(
                    if (captureHistoryGlassBackdrop) {
                        Modifier.drawWithContent {
                            historyBackdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(historyBackdropLayer)
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
        if (glassConfig.enabled) {
            AuraAtmosphericLayer()
        }
        CompositionLocalProvider(LocalMinGlassOpacity provides 0.95f) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = bottomDockPadding + 104.dp)
        ) {
            // 1. Centered Hero Card (square rounded cover/collage card matching screenshot)
            item(key = "history_hero_card") {
                Spacer(modifier = Modifier.stableStatusBarsPadding())
                Spacer(modifier = Modifier.height(52.dp))

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    GlassSurface(
                        defaultRadiusDp = 12f,
                        useAgslBackdrop = true,
                        fallbackColor = heroCardBg,
                        fallbackBorder = BorderStroke(
                            0.8.dp,
                            headerPalette.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .widthIn(max = 260.dp)
                            .aspectRatio(1f)
                            .clickable(enabled = filteredSortedTracks.isNotEmpty()) {
                                filteredSortedTracks.firstOrNull()?.let {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPlayTrack(it, filteredSortedTracks)
                                }
                            }
                            .testTag("history_hero_card")
                    ) {
                        val collageTracks = remember(baseTracks) { baseTracks.take(4) }
                        when {
                            collageTracks.size >= 4 -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        HistoryTrackThumbnail(
                                            track = collageTracks[0],
                                            onMissingCoverResolve = onMissingCoverResolve,
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                        HistoryTrackThumbnail(
                                            track = collageTracks[1],
                                            onMissingCoverResolve = onMissingCoverResolve,
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                    }
                                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        HistoryTrackThumbnail(
                                            track = collageTracks[2],
                                            onMissingCoverResolve = onMissingCoverResolve,
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                        HistoryTrackThumbnail(
                                            track = collageTracks[3],
                                            onMissingCoverResolve = onMissingCoverResolve,
                                            modifier = Modifier.weight(1f).fillMaxHeight()
                                        )
                                    }
                                }
                            }
                            collageTracks.isNotEmpty() -> {
                                HistoryTrackThumbnail(
                                    track = collageTracks.first(),
                                    onMissingCoverResolve = onMissingCoverResolve,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = aura.textTertiary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(72.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // 2. Centered Title, Subtitle & Track/Duration Stats
            item(key = "history_title_summary") {
                val summaryFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeFilterLabel ?: if (isArabic) "سجل الاستماع" else "Listening history",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = summaryFont,
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) {
                            "الأغاني والمقاطع الصوتية التي استمعت إليها مؤخراً"
                        } else {
                            "Recently played songs and audio from your library"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = summaryFont,
                            color = aura.textSecondary,
                            fontSize = 14.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) {
                            "${baseTracks.size} مقطع · $durationFormatted"
                        } else {
                            "${baseTracks.size} Tracks · $durationFormatted"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = summaryFont,
                            color = aura.textTertiary,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            // 3. Play | Shuffle | Download-All Action Bar (matches exact open 3-action row in screenshot)
            item(key = "history_actions_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = filteredSortedTracks.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPlaySequential(filteredSortedTracks)
                            }
                            .testTag("history_play_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = aura.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تشغيل" else "Play",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = filteredSortedTracks.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onShufflePlay(filteredSortedTracks)
                            }
                            .testTag("history_shuffle_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = null,
                            tint = aura.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "عشوائي" else "Shuffle",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            )
                        )
                    }

                    IconButton(
                        onClick = {
                            if (filteredSortedTracks.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleBatchDownload(filteredSortedTracks, !allDownloaded)
                            }
                        },
                        enabled = filteredSortedTracks.isNotEmpty(),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_download_all_button")
                    ) {
                        Icon(
                            imageVector = if (allDownloaded) Icons.Default.DownloadDone else Icons.Outlined.Download,
                            contentDescription = if (isArabic) "حفظ الكل" else "Save all offline",
                            tint = aura.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 4. Watch-matched Bronzed Capsule Tab Strip (Songs | Artists | Albums)
            item(key = "history_segmented_tabs") {
                val tabFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerPalette.tabStripBg)
                ) {
                    HorizontalDivider(thickness = 0.7.dp, color = headerPalette.tabStripHairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab && activeFilterTracks == null
                            val tabText = if (isArabic) tab.labelAr else tab.labelEn
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(50))
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            headerPalette.activePillTop,
                                                            headerPalette.activePillBottom
                                                        )
                                                    )
                                                )
                                                .border(
                                                    0.9.dp,
                                                    headerPalette.activePillBorder,
                                                    RoundedCornerShape(50)
                                                )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedTab = tab
                                        activeFilterTracks = null
                                        activeFilterLabel = null
                                    }
                                    .testTag("history_tab_${tab.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isSelected && !isArabic) tabText.uppercase() else tabText,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = tabFont,
                                        color = if (isSelected) headerPalette.activeTabText else headerPalette.inactiveTabText,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = if (isSelected) 12.sp else 12.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.7.dp, color = headerPalette.tabStripHairline)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 5. Expandable Search Field
            item(key = "history_search_field") {
                AnimatedVisibility(visible = isSearchVisible) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = aura.textSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isArabic) "مسح" else "Clear",
                                        tint = aura.textSecondary
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = if (isArabic) "ابحث في سجل الاستماع..." else "Search history...",
                                color = aura.textTertiary,
                                fontSize = 14.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = aura.textPrimary,
                            unfocusedTextColor = aura.textPrimary,
                            focusedBorderColor = aura.accentCyan,
                            unfocusedBorderColor = aura.borderSubtle,
                            focusedContainerColor = aura.surfaceCard,
                            unfocusedContainerColor = aura.surfaceCard
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )
                }
            }

            // 6. Content List (Songs / Artists / Albums)
            when {
                filteredSortedTracks.isEmpty() -> {
                    item(key = "history_empty_state") {
                        WatchEditorialEmptyCard(
                            icon = Icons.Default.History,
                            title = if (searchQuery.isNotBlank()) {
                                if (isArabic) "لا توجد نتائج مطابقة" else "No matching tracks"
                            } else {
                                if (isArabic) "سجل الاستماع فارغ حالياً" else "History is empty"
                            },
                            subtitle = if (isArabic) {
                                "المقاطع التي تشغّلها ستظهر هنا تلقائياً"
                            } else {
                                "Tracks you listen to will automatically appear here."
                            },
                            isArabic = isArabic,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                    }
                }

                selectedTab == HistoryTab.SONGS || activeFilterTracks != null -> {
                    itemsIndexed(
                        items = filteredSortedTracks,
                        key = { index, track -> "hist_${track.id}_$index" }
                    ) { _, track ->
                        val isCurrent = track.id == currentTrackId
                        val isSaved = downloadedIds.contains(track.id)
                        val isFavorite = favoriteIds.contains(track.id)
                        HistorySongRow(
                            track = track,
                            isCurrent = isCurrent,
                            isPlaying = isPlaying,
                            isDownloaded = isSaved,
                            isFavorite = isFavorite,
                            isArabic = isArabic,
                            onPlay = { onPlayTrack(track, filteredSortedTracks) },
                            onToggleDownload = { onToggleDownload(track) },
                            onQueueNext = { onQueueNext(track) },
                            onAddToQueue = { onAddToQueue(track) },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                            onToggleFavorite = { onToggleFavorite(track) },
                            onEditMetadata = { onEditMetadata(track) },
                            onRemoveFromHistory = { onRemoveFromHistory(track) },
                            onMissingCoverResolve = onMissingCoverResolve
                        )
                    }
                }

                selectedTab == HistoryTab.ARTISTS -> {
                    val groupedArtists = filteredSortedTracks
                        .groupBy { it.artist.ifBlank { if (isArabic) "فنان غير معروف" else "Unknown Artist" } }
                        .entries
                        .sortedBy { it.key.lowercase(Locale.getDefault()) }

                    items(groupedArtists, key = { "hist_artist_${it.key}" }) { (artistName, artistTracks) ->
                        HistoryGroupRow(
                            title = artistName,
                            subtitle = if (isArabic) "${artistTracks.size} مقطع" else "${artistTracks.size} tracks",
                            leadingTrack = artistTracks.firstOrNull(),
                            onClick = {
                                activeFilterLabel = artistName
                                activeFilterTracks = artistTracks
                            },
                            onMissingCoverResolve = onMissingCoverResolve
                        )
                    }
                }

                selectedTab == HistoryTab.ALBUMS -> {
                    val groupedAlbums = filteredSortedTracks
                        .groupBy { it.album.ifBlank { it.folderName }.ifBlank { if (isArabic) "ألبوم غير معروف" else "Unknown Album" } }
                        .entries
                        .sortedBy { it.key.lowercase(Locale.getDefault()) }

                    items(groupedAlbums, key = { "hist_album_${it.key}" }) { (albumName, albumTracks) ->
                        val rep = albumTracks.first()
                        HistoryGroupRow(
                            title = albumName,
                            subtitle = if (isArabic) {
                                "${rep.artist} · ${albumTracks.size} مقاطع"
                            } else {
                                "${rep.artist} · ${albumTracks.size} tracks"
                            },
                            leadingTrack = rep,
                            onClick = {
                                activeFilterLabel = albumName
                                activeFilterTracks = albumTracks
                            },
                            onMissingCoverResolve = onMissingCoverResolve
                        )
                    }
                }
            }
        }
        }
        }

        // Top Floating Controls (Back circle + Search / Sort / Profile pill with VideoPulseBottomBar glass)
        CompositionLocalProvider(
            LocalLiquidGlassBackdrop provides if (captureHistoryGlassBackdrop) {
                LiquidGlassBackdropHolder(layer = historyBackdropLayer, originInRoot = historyBackdropOrigin)
            } else {
                null
            }
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .stableStatusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                ListenFloatingGlassPillSurface(
                    useBackdropCapture = captureHistoryGlassBackdrop,
                    modifier = Modifier.size(40.dp)
                ) {}
                IconButton(
                    onClick = {
                        if (activeFilterTracks != null) {
                            activeFilterTracks = null
                            activeFilterLabel = null
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listen_history_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Box {
                Box(
                    modifier = Modifier.height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ListenFloatingGlassPillSurface(
                        useBackdropCapture = captureHistoryGlassBackdrop,
                        modifier = Modifier
                            .matchParentSize()
                            .padding(vertical = 3.dp)
                    ) {}
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                isSearchVisible = !isSearchVisible
                                if (!isSearchVisible) searchQuery = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listen_history_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = if (isArabic) "بحث" else "Search",
                                tint = aura.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listen_history_sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = if (isArabic) "ترتيب وخيارات" else "Sort & Options",
                                tint = aura.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onOpenProfileStudio,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listen_history_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(aura.surfaceSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = if (isArabic) "استوديو الصوت" else "Audio Studio",
                                    tint = aura.accentEmerald,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    modifier = Modifier.background(aura.dialogBg)
                ) {
                    HistorySort.entries.forEach { sort ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isArabic) sort.labelAr else sort.labelEn,
                                    color = aura.textPrimary
                                )
                            },
                            trailingIcon = {
                                if (selectedSort == sort) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = aura.accentCyan
                                    )
                                }
                            },
                            onClick = {
                                selectedSort = sort
                                showSortMenu = false
                            }
                        )
                    }
                    if (tracks.isNotEmpty()) {
                        HorizontalDivider(color = aura.borderMuted)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isArabic) "مسح سجل الاستماع" else "Clear listening history",
                                    color = aura.accentDanger
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = null,
                                    tint = aura.accentDanger
                                )
                            },
                            onClick = {
                                showSortMenu = false
                                onClearAllHistory()
                            }
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HistorySongRow(
    track: LocalAudioTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isDownloaded: Boolean,
    isFavorite: Boolean,
    isArabic: Boolean,
    onPlay: () -> Unit,
    onToggleDownload: () -> Unit,
    onQueueNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEditMetadata: () -> Unit,
    onRemoveFromHistory: () -> Unit,
    onMissingCoverResolve: (LocalAudioTrack) -> Unit
) {
    val aura = MaterialTheme.aura
    var showMenu by remember { mutableStateOf(false) }

    val durationText = remember(track.durationSeconds) {
        if (track.durationSeconds > 0) {
            String.format(Locale.US, "%d:%02d", track.durationSeconds / 60, track.durationSeconds % 60)
        } else {
            ""
        }
    }
    val subtitleLine = remember(track.artist, track.album, track.folderName, track.isFromDevice, isArabic) {
        val secondarySource = track.album.ifBlank {
            track.folderName.ifBlank { if (isArabic) "مكتبتي" else "Local Music" }
        }
        "${track.artist} · $secondarySource"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onPlay)
            .padding(start = 16.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .glassContainer(
                    defaultRadiusDp = 8f,
                    fallbackBg = aura.surfaceCard
                )
        ) {
            HistoryTrackThumbnail(
                track = track,
                onMissingCoverResolve = onMissingCoverResolve,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (isCurrent) aura.accentCyan else aura.textPrimary,
                    fontWeight = if (isCurrent && isPlaying) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 15.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitleLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textSecondary,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (durationText.isNotEmpty()) {
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = aura.textSecondary,
                    fontSize = 12.5.sp
                )
            )
            Spacer(modifier = Modifier.width(2.dp))
        }

        IconButton(
            onClick = onToggleDownload,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Outlined.Download,
                contentDescription = if (isDownloaded) "Downloaded" else "Save offline",
                tint = aura.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = if (isArabic) "خيارات" else "More options",
                    tint = aura.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(aura.dialogBg)
            ) {
                DropdownMenuItem(
                    text = { Text(if (isArabic) "تشغيل تالياً" else "Play next", color = aura.textPrimary) },
                    leadingIcon = { Icon(Icons.Default.PlayArrow, null, tint = aura.textPrimary) },
                    onClick = { showMenu = false; onQueueNext() }
                )
                DropdownMenuItem(
                    text = { Text(if (isArabic) "إضافة إلى قائمة الانتظار" else "Add to queue", color = aura.textPrimary) },
                    leadingIcon = { Icon(Icons.Default.QueueMusic, null, tint = aura.textPrimary) },
                    onClick = { showMenu = false; onAddToQueue() }
                )
                DropdownMenuItem(
                    text = { Text(if (isArabic) "إضافة إلى قائمة تشغيل" else "Add to playlist", color = aura.textPrimary) },
                    leadingIcon = { Icon(Icons.Default.PlaylistAdd, null, tint = aura.textPrimary) },
                    onClick = { showMenu = false; onAddToPlaylist() }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isFavorite) {
                                if (isArabic) "إزالة من المفضلة" else "Remove from favorites"
                            } else {
                                if (isArabic) "إضافة إلى المفضلة" else "Add to favorites"
                            },
                            color = aura.textPrimary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            null,
                            tint = if (isFavorite) aura.accentFlame else aura.textPrimary
                        )
                    },
                    onClick = { showMenu = false; onToggleFavorite() }
                )
                DropdownMenuItem(
                    text = { Text(if (isArabic) "تعديل معلومات الأغنية" else "Edit song info", color = aura.textPrimary) },
                    leadingIcon = { Icon(Icons.Default.Edit, null, tint = aura.textPrimary) },
                    onClick = { showMenu = false; onEditMetadata() }
                )
                HorizontalDivider(color = aura.borderMuted)
                DropdownMenuItem(
                    text = { Text(if (isArabic) "إزالة من السجل" else "Remove from history", color = aura.accentDanger) },
                    leadingIcon = { Icon(Icons.Default.Close, null, tint = aura.accentDanger) },
                    onClick = { showMenu = false; onRemoveFromHistory() }
                )
            }
        }
    }
}

@Composable
private fun HistoryGroupRow(
    title: String,
    subtitle: String,
    leadingTrack: LocalAudioTrack?,
    onClick: () -> Unit,
    onMissingCoverResolve: (LocalAudioTrack) -> Unit
) {
    val aura = MaterialTheme.aura
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .glassContainer(
                    defaultRadiusDp = 10f,
                    fallbackBg = aura.surfaceCard
                )
        ) {
            if (leadingTrack != null) {
                HistoryTrackThumbnail(
                    track = leadingTrack,
                    onMissingCoverResolve = onMissingCoverResolve,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Default.Album, null, tint = aura.textSecondary, modifier = Modifier.size(24.dp))
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = aura.textSecondary,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = aura.textTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HistoryTrackThumbnail(
    track: LocalAudioTrack,
    onMissingCoverResolve: (LocalAudioTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    var extractedBitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf<Bitmap?>(null)
    }

    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        if (track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
            val decoded = withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(
                    context = context,
                    audioUriStr = track.audioUri,
                    albumArtUriStr = track.albumArtUri
                )
            }
            extractedBitmap = decoded
            if (decoded == null) {
                onMissingCoverResolve(track)
            }
        } else {
            extractedBitmap = null
        }
    }

    when {
        extractedBitmap != null && !extractedBitmap!!.isRecycled -> {
            Image(
                bitmap = extractedBitmap!!.asImageBitmap(),
                contentDescription = track.title,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        track.albumArtUri != null &&
            !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
            AsyncImage(
                model = track.albumArtUri,
                contentDescription = track.title,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        !track.isFromDevice -> {
            Image(
                painter = painterResource(id = track.albumCoverRes),
                contentDescription = track.title,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            Box(
                modifier = modifier.background(aura.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = track.title,
                    tint = aura.textTertiary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
