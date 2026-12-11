package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.SeriesTrackerRepository
import com.example.data.local.SeriesWatchStatus
import com.example.data.local.TrackedEpisodeEntity
import com.example.data.local.TrackedSeriesSummary
import com.example.data.model.LocalDeviceVideo
import com.example.data.util.OnlineSeriesSearchResult
import com.example.data.util.SeriesSearchCategory
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.stableStatusBarsPadding
import kotlinx.coroutines.delay

@Composable
internal fun WatchSeriesDiscoverOverlay(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    results: List<OnlineSeriesSearchResult>,
    isSearching: Boolean,
    activeCategory: SeriesSearchCategory,
    trackedSeriesIds: Set<String>,
    busySeriesIds: Set<String>,
    onEnsureInitialLoad: () -> Unit,
    onQueryChanged: (String, SeriesSearchCategory) -> Unit,
    onSelectCategory: (SeriesSearchCategory, String) -> Unit,
    onTrackShow: (OnlineSeriesSearchResult) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onEnsureInitialLoad()
    }

    LaunchedEffect(searchText, activeCategory) {
        delay(360)
        onQueryChanged(searchText, activeCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgBase)
            .stableStatusBarsPadding()
            .navigationBarsPadding()
            .testTag("watch_series_discover_overlay")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isArabic) "إغلاق" else "Close",
                    tint = palette.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "اكتشاف وإضافة المسلسلات" else "Discover & Track Shows",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = fontFamily,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                )
                Text(
                    text = if (isArabic) "TVmaze & AniList & Jikan • مجاني بالكامل" else "TVmaze • AniList • Jikan • Free Catalog",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = fontFamily,
                        color = palette.accentAmber,
                        fontSize = 11.sp
                    )
                )
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .defaultMinSize(minHeight = 52.dp),
            placeholder = {
                Text(
                    text = if (isArabic) "ابحث باسم المسلسل أو الأنمي..." else "Search Breaking Bad, Attack on Titan, Severance...",
                    color = palette.textMuted,
                    fontSize = 12.5.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accentAmber
                )
            },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { searchText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.accentAmber,
                unfocusedBorderColor = palette.cardBorder,
                focusedContainerColor = palette.tabStripBg,
                unfocusedContainerColor = palette.tabStripBg,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary
            )
        )

        // Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(SeriesSearchCategory.ALL, "All", "الكل"),
                Triple(SeriesSearchCategory.TV_SHOWS, "TV Series", "مسلسلات"),
                Triple(SeriesSearchCategory.ANIME, "Anime", "أنمي")
            ).forEach { (cat, en, ar) ->
                val selected = activeCategory == cat
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) palette.activePillTop else palette.tabStripBg)
                        .border(
                            0.9.dp,
                            if (selected) palette.activePillBorder else palette.cardBorder,
                            RoundedCornerShape(50)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCategory(cat, searchText)
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) ar else en,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = fontFamily,
                            color = if (selected) palette.activeTabText else palette.inactiveTabText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        if (isSearching && results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = palette.accentAmber)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) "جاري البحث في القاعدة الحرة..." else "Searching catalog...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = fontFamily,
                            color = palette.textSecondary
                        )
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = results,
                    key = { it.seriesId }
                ) { item ->
                    val isTracked = trackedSeriesIds.contains(item.seriesId)
                    val isBusy = busySeriesIds.contains(item.seriesId)
                    DiscoverSeriesResultRow(
                        item = item,
                        isTracked = isTracked,
                        isBusy = isBusy,
                        palette = palette,
                        isArabic = isArabic,
                        onTrackClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTrackShow(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverSeriesResultRow(
    item: OnlineSeriesSearchResult,
    isTracked: Boolean,
    isBusy: Boolean,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    onTrackClick: () -> Unit
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.tabStripBg)
            .border(
                0.9.dp,
                if (isTracked) palette.accentAmber.copy(alpha = 0.65f) else palette.cardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(66.dp)
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF221D19)),
            contentAlignment = Alignment.Center
        ) {
            if (!item.posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(item.posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Rounded.Tv, contentDescription = null, tint = palette.accentAmber)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.activePillBottom)
                        .border(0.6.dp, palette.activePillBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (item.isAnime) "ANIME" else "TV",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.accentAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )
                }
                if (item.yearText.isNotBlank()) {
                    Text(
                        text = item.yearText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.textMuted,
                            fontSize = 10.5.sp
                        )
                    )
                }
                if (item.rating > 0f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = palette.starFilled,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f", item.rating),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.brandGoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = item.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = fontFamily,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            )

            Text(
                text = listOf(item.networkName, item.genresText).filter { it.isNotBlank() }.joinToString(" • "),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = fontFamily,
                    color = palette.textSecondary,
                    fontSize = 11.sp
                )
            )

            if (item.overview.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.overview,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = fontFamily,
                        color = palette.textMuted,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 76.dp, minHeight = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (isTracked) {
                        Brush.verticalGradient(listOf(palette.activePillTop, palette.activePillBottom))
                    } else {
                        Brush.horizontalGradient(listOf(palette.brandGoldLight, palette.accentAmber))
                    }
                )
                .then(
                    if (isTracked) Modifier.border(0.9.dp, palette.accentAmber, RoundedCornerShape(50)) else Modifier
                )
                .clickable(enabled = !isBusy && !isTracked, onClick = onTrackClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isBusy -> CircularProgressIndicator(
                    color = if (isTracked) palette.accentAmber else Color(0xFF14100C),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                isTracked -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentAmber, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (isArabic) "مضاف" else "Added",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = fontFamily,
                            color = palette.accentAmber,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                else -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF14100C), modifier = Modifier.size(15.dp))
                    Text(
                        text = if (isArabic) "تتبع" else "Track",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = fontFamily,
                            color = Color(0xFF14100C),
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun WatchSeriesDetailOverlay(
    summary: TrackedSeriesSummary,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    isBusy: Boolean,
    availableFolders: List<String>,
    localVideos: List<LocalDeviceVideo>,
    onBack: () -> Unit,
    onToggleEpisodeWatched: (TrackedEpisodeEntity, Boolean) -> Unit,
    onMarkSeasonWatched: (Int, Boolean) -> Unit,
    onMarkUpToEpisodeWatched: (TrackedEpisodeEntity) -> Unit,
    onUpdateStatus: (SeriesWatchStatus) -> Unit,
    onUpdateRating: (Float) -> Unit,
    onToggleFavorite: (Boolean) -> Unit,
    onLinkLocalFolder: (String?) -> Unit,
    onRefreshEpisodes: () -> Unit,
    onDeleteSeries: () -> Unit,
    onPlayLocalVideo: (LocalDeviceVideo) -> Unit
) {
    BackHandler(onBack = onBack)
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val seasonNumbers = remember(summary.seasons) {
        summary.seasons.map { it.seasonNumber }.ifEmpty { listOf(1) }
    }
    var selectedSeason by remember(summary.entity.seriesId) {
        mutableIntStateOf(summary.nextUpEpisode?.seasonNumber ?: seasonNumbers.first())
    }
    if (selectedSeason !in seasonNumbers) {
        selectedSeason = seasonNumbers.first()
    }
    val activeSeasonSummary = summary.seasons.firstOrNull { it.seasonNumber == selectedSeason }
    val activeEpisodes = activeSeasonSummary?.episodes.orEmpty()

    var showOverviewExpanded by remember { mutableStateOf(false) }
    var showFolderPickerMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgBase)
            .navigationBarsPadding()
            .testTag("watch_series_detail_overlay")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // 1. Widescreen Backdrop + Overlapping Poster + Actions
            item(key = "detail_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    val heroUrl = summary.entity.backdropUrl ?: summary.entity.posterUrl
                    if (!heroUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(heroUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = summary.entity.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF2B2118), palette.bgBase)
                                    )
                                )
                        )
                    }

                    // Cinematic obsidian fade scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x880E0C0B),
                                        Color(0x440E0C0B),
                                        palette.bgBase
                                    )
                                )
                            )
                    )

                    // Top bar over backdrop
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .stableStatusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x700E0C0B))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isArabic) "رجوع" else "Back",
                                tint = Color.White
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleFavorite(!summary.entity.isFavorite)
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x700E0C0B))
                            ) {
                                Icon(
                                    imageVector = if (summary.entity.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (isArabic) "مفضلة" else "Favorite",
                                    tint = if (summary.entity.isFavorite) Color(0xFFFF6B81) else Color.White
                                )
                            }

                            if (!summary.entity.sourceProvider.equals("LOCAL", ignoreCase = true)) {
                                IconButton(
                                    onClick = onRefreshEpisodes,
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x700E0C0B))
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(
                                            color = palette.accentAmber,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = if (isArabic) "تحديث الحلقات" else "Refresh episodes",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x700E0C0B))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = if (isArabic) "إزالة المسلسل" else "Remove series",
                                    tint = Color(0xFFFF8898)
                                )
                            }
                        }
                    }

                    // Bottom hero info with overlapping portrait poster
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .aspectRatio(0.68f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF211C18))
                                .border(1.2.dp, palette.accentAmber.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!summary.entity.posterUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(summary.entity.posterUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = summary.entity.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.Tv, contentDescription = null, tint = palette.accentAmber, modifier = Modifier.size(28.dp))
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = summary.entity.title,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (summary.entity.rating > 0f) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.accentAmber, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = String.format(java.util.Locale.US, "%.1f", summary.entity.rating),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = palette.brandGoldLight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = listOf(
                                        summary.entity.yearText,
                                        summary.entity.networkName,
                                        summary.entity.statusText
                                    ).filter { it.isNotBlank() }.joinToString(" • "),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                            if (summary.entity.genresText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = summary.entity.genresText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.textMuted,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Progress Bar + Status Pills + Rating Stars + Link Local Folder
            item(key = "detail_controls") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Overall progress bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.tabStripBg)
                            .border(0.8.dp, palette.cardBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "التقدم: ${summary.watchedCount} من ${summary.totalCount} حلقة"
                                } else {
                                    "Progress: ${summary.watchedCount} / ${summary.totalCount} episodes"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Text(
                                text = "${(summary.progressFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = palette.accentAmber,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.progressTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(summary.progressFraction.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(listOf(palette.brandGoldDark, palette.accentAmber, palette.brandGoldLight))
                                    )
                            )
                        }
                    }

                    // Watch Status Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeriesWatchStatus.entries.forEach { st ->
                            val selected = summary.watchStatus == st
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) palette.activePillTop else palette.tabStripBg)
                                    .border(
                                        0.9.dp,
                                        if (selected) palette.accentAmber else palette.cardBorder,
                                        RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onUpdateStatus(st)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) st.labelAr else st.labelEn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = fontFamily,
                                        color = if (selected) palette.accentAmber else palette.textSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }

                    // User Rating & Local Folder Link Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 5-Star interactive rating
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isArabic) "تقييمك:" else "Rate:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textSecondary
                                ),
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            for (star in 1..5) {
                                val filled = summary.entity.userRating >= star.toFloat()
                                Icon(
                                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = "$star stars",
                                    tint = if (filled) palette.accentAmber else palette.textMuted,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val nextRating = if (summary.entity.userRating == star.toFloat()) 0f else star.toFloat()
                                            onUpdateRating(nextRating)
                                        }
                                )
                            }
                        }

                        // Link Local Folder selector
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.tabStripBg)
                                    .border(
                                        0.8.dp,
                                        if (!summary.entity.linkedFolderName.isNullOrBlank()) palette.accentAmber.copy(alpha = 0.65f) else palette.cardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { showFolderPickerMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = palette.accentAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = summary.entity.linkedFolderName
                                        ?: if (isArabic) "ربط بمجلد" else "Link Folder",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            DropdownMenu(
                                expanded = showFolderPickerMenu,
                                onDismissRequest = { showFolderPickerMenu = false },
                                modifier = Modifier.background(palette.surfaceMenu)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isArabic) "تلقائي (حسب الاسم)" else "Auto-Match by Name",
                                            color = palette.textSecondary
                                        )
                                    },
                                    onClick = {
                                        showFolderPickerMenu = false
                                        onLinkLocalFolder(null)
                                    }
                                )
                                availableFolders.forEach { folder ->
                                    DropdownMenuItem(
                                        text = { Text(folder, color = palette.textPrimary) },
                                        onClick = {
                                            showFolderPickerMenu = false
                                            onLinkLocalFolder(folder)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Synopsis
                    if (summary.entity.overview.isNotBlank()) {
                        Text(
                            text = summary.entity.overview,
                            maxLines = if (showOverviewExpanded) 15 else 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showOverviewExpanded = !showOverviewExpanded },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textSecondary,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }

            // 3. Season Selector Strip + Mark Season Watched Action
            item(key = "detail_season_strip") {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.tabStripBg)
                        .padding(vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        seasonNumbers.forEach { sNum ->
                            val sSummary = summary.seasons.firstOrNull { it.seasonNumber == sNum }
                            val selected = selectedSeason == sNum
                            val done = sSummary?.isAllWatched == true
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) palette.activePillTop else palette.bgBase)
                                    .border(
                                        0.9.dp,
                                        if (selected) palette.accentAmber else palette.cardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSeason = sNum
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "الموسم $sNum" else "Season $sNum",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = fontFamily,
                                        color = if (selected) palette.activeTabText else palette.textSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                                if (sSummary != null) {
                                    Text(
                                        text = if (done) "✓" else "${sSummary.watchedCount}/${sSummary.totalCount}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (done) Color(0xFF7BE495) else palette.accentAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (activeSeasonSummary != null && activeSeasonSummary.episodes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "الحلقات (${activeSeasonSummary.watchedCount}/${activeSeasonSummary.totalCount})"
                                } else {
                                    "Episodes (${activeSeasonSummary.watchedCount}/${activeSeasonSummary.totalCount})"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            val markTargetWatched = !activeSeasonSummary.isAllWatched
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(palette.activePillBottom)
                                    .border(0.8.dp, palette.accentAmber.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onMarkSeasonWatched(selectedSeason, markTargetWatched)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    tint = palette.accentAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (markTargetWatched) {
                                        if (isArabic) "تعليم الموسم كاملاً" else "Mark Season Watched"
                                    } else {
                                        if (isArabic) "إلغاء الموسم" else "Unmark Season"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.accentAmber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
            }

            // 4. Episode Checklist Rows
            if (activeEpisodes.isEmpty()) {
                item(key = "detail_no_episodes") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "لا توجد حلقات مسجلة لهذا الموسم." else "No episodes listed for this season.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textSecondary
                            )
                        )
                    }
                }
            } else {
                items(
                    items = activeEpisodes,
                    key = { "${it.seriesId}_${it.seasonNumber}_${it.episodeNumber}" }
                ) { episode ->
                    val matchingLocal = remember(
                        summary.entity.seriesId,
                        summary.entity.linkedFolderName,
                        episode.seasonNumber,
                        episode.episodeNumber,
                        localVideos
                    ) {
                        SeriesTrackerRepository.findMatchingLocalVideo(
                            series = summary.entity,
                            seasonNumber = episode.seasonNumber,
                            episodeNumber = episode.episodeNumber,
                            localVideos = localVideos
                        )
                    }
                    SeriesEpisodeChecklistRow(
                        episode = episode,
                        matchingLocalVideo = matchingLocal,
                        palette = palette,
                        isArabic = isArabic,
                        onToggleWatched = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleEpisodeWatched(episode, !episode.isWatched)
                        },
                        onMarkPreviousUpToHere = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onMarkUpToEpisodeWatched(episode)
                        },
                        onPlayLocal = { vid ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlayLocalVideo(vid)
                        }
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = palette.surfaceMenu,
            title = {
                Text(
                    text = if (isArabic) "إزالة من قائمة التتبع؟" else "Remove Show from Tracker?",
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isArabic) {
                        "سيتم حذف سجل الحلقات لـ \"${summary.entity.title}\" دون المساس بملفات الفيديو في هاتفك."
                    } else {
                        "This removes \"${summary.entity.title}\" and its watch checklist from Tracker. Your device video files are untouched."
                    },
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteSeries()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94358))
                ) {
                    Text(if (isArabic) "إزالة" else "Remove", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SeriesEpisodeChecklistRow(
    episode: TrackedEpisodeEntity,
    matchingLocalVideo: LocalDeviceVideo?,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    onToggleWatched: () -> Unit,
    onMarkPreviousUpToHere: () -> Unit,
    onPlayLocal: (LocalDeviceVideo) -> Unit
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (episode.isWatched) palette.tabStripBg.copy(alpha = 0.72f) else palette.tabStripBg)
            .border(
                0.8.dp,
                if (episode.isWatched) palette.accentAmber.copy(alpha = 0.45f) else palette.cardBorder,
                RoundedCornerShape(13.dp)
            )
            .clickable { expanded = !expanded }
            .padding(11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Still thumbnail or golden number block
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .aspectRatio(1.65f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.activePillBottom)
                    .border(0.7.dp, palette.cardBorder, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!episode.stillUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(episode.stillUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = episode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "E${episode.episodeNumber.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = palette.accentAmber,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                if (matchingLocalVideo != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xCC0D0B0A))
                            .clickable { onPlayLocal(matchingLocalVideo) }
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.accentAmber, modifier = Modifier.size(11.dp))
                            Text(
                                text = if (isArabic) "محلي" else "FILE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${episode.episodeNumber}. ${episode.title}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = fontFamily,
                        color = if (episode.isWatched) palette.textSecondary else palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (episode.airDate.isNotBlank()) {
                        Text(
                            text = episode.airDate,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMuted,
                                fontSize = 10.5.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    if (episode.runtimeMinutes > 0) {
                        Text(
                            text = if (isArabic) "${episode.runtimeMinutes} د" else "${episode.runtimeMinutes}m",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = palette.textMuted,
                                fontSize = 10.5.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Watched Toggle Circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (episode.isWatched) palette.accentAmber else Color.Transparent
                    )
                    .border(
                        width = 1.4.dp,
                        color = if (episode.isWatched) palette.accentAmber else palette.badgeBorder,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleWatched)
                    .testTag("episode_check_${episode.seasonNumber}_${episode.episodeNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = if (episode.isWatched) "Watched" else "Mark watched",
                    tint = if (episode.isWatched) Color(0xFF14100C) else palette.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (episode.overview.isNotBlank()) {
                    Text(
                        text = episode.overview,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = fontFamily,
                            color = palette.textSecondary,
                            lineHeight = 17.sp
                        )
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (matchingLocalVideo != null) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(listOf(palette.brandGoldLight, palette.accentAmber)))
                                .clickable { onPlayLocal(matchingLocalVideo) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF14100C), modifier = Modifier.size(15.dp))
                            Text(
                                text = if (isArabic) "تشغيل الحلقة" else "Play Episode",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = Color(0xFF14100C),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }

                    if (!episode.isWatched && episode.episodeNumber > 1) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.activePillBottom)
                                .border(BorderStroke(0.8.dp, palette.activePillBorder), RoundedCornerShape(8.dp))
                                .clickable(onClick = onMarkPreviousUpToHere)
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = palette.accentAmber, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isArabic) "تعليم كل السابق" else "Mark Previous Watched",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
