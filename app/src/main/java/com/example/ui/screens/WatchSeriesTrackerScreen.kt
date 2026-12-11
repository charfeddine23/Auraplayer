package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.LocalSeriesFolderCandidate
import com.example.data.local.SeriesTrackerRepository
import com.example.data.local.SeriesWatchStatus
import com.example.data.local.TrackedEpisodeEntity
import com.example.data.local.TrackedSeriesSummary
import com.example.data.model.LocalDeviceVideo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

internal enum class SeriesTrackerFilter(val labelEn: String, val labelAr: String) {
    UP_NEXT("Up Next", "الحلقة التالية"),
    ALL("All Shows", "الكل"),
    WATCHING("Watching", "أشاهدها"),
    WATCHLIST("Watchlist", "لاحقاً"),
    COMPLETED("Completed", "مكتملة")
}

@Composable
internal fun WatchSeriesTrackerTabFeed(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    trackedSeries: List<TrackedSeriesSummary>,
    localSeriesCandidates: List<LocalSeriesFolderCandidate>,
    localVideos: List<LocalDeviceVideo>,
    thumbnailBitmaps: Map<String, ImageBitmap>,
    busySeriesIds: Set<String>,
    bottomBarPadding: Dp,
    onOpenDiscoverSheet: () -> Unit,
    onOpenSeriesDetail: (String) -> Unit,
    onQuickMarkEpisodeWatched: (TrackedSeriesSummary, TrackedEpisodeEntity) -> Unit,
    onPlayLocalEpisode: (LocalDeviceVideo) -> Unit,
    onSyncLocalFolderCandidate: (LocalSeriesFolderCandidate) -> Unit
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current
    var selectedFilter by remember { mutableStateOf(SeriesTrackerFilter.UP_NEXT) }

    val totalEpisodesWatched = remember(trackedSeries) {
        trackedSeries.sumOf { it.watchedCount }
    }
    val totalEpisodesAll = remember(trackedSeries) {
        trackedSeries.sumOf { it.totalCount }
    }
    val totalMinutesWatched = remember(trackedSeries) {
        trackedSeries.sumOf { it.watchedMinutesTotal }
    }
    val overallFraction = remember(totalEpisodesWatched, totalEpisodesAll) {
        if (totalEpisodesAll > 0) (totalEpisodesWatched.toFloat() / totalEpisodesAll.toFloat()).coerceIn(0f, 1f) else 0f
    }

    val upNextShows = remember(trackedSeries) {
        trackedSeries.filter {
            it.nextUpEpisode != null &&
                it.watchStatus != SeriesWatchStatus.ON_HOLD &&
                it.watchStatus != SeriesWatchStatus.COMPLETED
        }
    }

    val filteredShows = remember(trackedSeries, selectedFilter) {
        when (selectedFilter) {
            SeriesTrackerFilter.UP_NEXT -> trackedSeries
            SeriesTrackerFilter.ALL -> trackedSeries
            SeriesTrackerFilter.WATCHING -> trackedSeries.filter { it.watchStatus == SeriesWatchStatus.WATCHING }
            SeriesTrackerFilter.WATCHLIST -> trackedSeries.filter { it.watchStatus == SeriesWatchStatus.WATCHLIST }
            SeriesTrackerFilter.COMPLETED -> trackedSeries.filter { it.watchStatus == SeriesWatchStatus.COMPLETED || it.isCompleted }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val posterColumns = when {
            maxWidth >= 840.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 3
        }
        val showRows = remember(filteredShows, posterColumns) {
            filteredShows.chunked(posterColumns)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("watch_series_tracker_feed"),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = bottomBarPadding + 28.dp
            )
        ) {
            // 1. Luxury Telemetry Hero Card (TV Time-style stats + Add Show CTA)
            item(key = "series_hero_telemetry") {
                SeriesTelemetryHeroCard(
                    palette = palette,
                    isArabic = isArabic,
                    trackedCount = trackedSeries.size,
                    completedCount = trackedSeries.count { it.isCompleted || it.watchStatus == SeriesWatchStatus.COMPLETED },
                    watchedEpisodes = totalEpisodesWatched,
                    totalEpisodes = totalEpisodesAll,
                    totalMinutesWatched = totalMinutesWatched,
                    overallFraction = overallFraction,
                    onOpenDiscover = onOpenDiscoverSheet,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 2. Smart Auto-Detected Local Folders Strip (if any local series folders detected)
            if (localSeriesCandidates.isNotEmpty()) {
                item(key = "series_local_candidates_header") {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = palette.accentAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "مسلسلات مكتشفة في جهازك" else "DETECTED ON DEVICE",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    letterSpacing = if (isArabic) 0.sp else 0.7.sp
                                )
                            )
                        }
                        Text(
                            text = if (isArabic) "${localSeriesCandidates.size} مجلدات" else "${localSeriesCandidates.size} folders",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                item(key = "series_local_candidates_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = localSeriesCandidates,
                            key = { "cand_${it.folderName}" }
                        ) { candidate ->
                            LocalSeriesCandidateCard(
                                candidate = candidate,
                                palette = palette,
                                isArabic = isArabic,
                                coverBitmap = candidate.coverVideo?.let { thumbnailBitmaps[it.id] },
                                onTrackCandidate = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSyncLocalFolderCandidate(candidate)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Status Filter Strip
            if (trackedSeries.isNotEmpty()) {
                item(key = "series_filter_chips") {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeriesTrackerFilter.entries.forEach { filter ->
                            val isSelected = selectedFilter == filter
                            val label = if (isArabic) filter.labelAr else filter.labelEn
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isSelected) {
                                            Brush.verticalGradient(
                                                listOf(palette.activePillTop, palette.activePillBottom)
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(palette.tabStripBg, palette.tabStripBg)
                                            )
                                        }
                                    )
                                    .border(
                                        width = 0.9.dp,
                                        color = if (isSelected) palette.activePillBorder else palette.cardBorder,
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = filter
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = fontFamily,
                                        color = if (isSelected) palette.activeTabText else palette.inactiveTabText,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 4. Empty State if no tracked shows yet
            if (trackedSeries.isEmpty()) {
                item(key = "series_empty_onboarding") {
                    Spacer(modifier = Modifier.height(22.dp))
                    SeriesEmptyOnboardingCard(
                        palette = palette,
                        isArabic = isArabic,
                        onOpenDiscover = onOpenDiscoverSheet,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                // 5. "UP NEXT" TV Time Episode Cards
                if (selectedFilter == SeriesTrackerFilter.UP_NEXT && upNextShows.isNotEmpty()) {
                    item(key = "series_up_next_header") {
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "الحلقات القادمة للمشاهدة" else "UP NEXT TO WATCH",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    letterSpacing = if (isArabic) 0.sp else 0.75.sp
                                )
                            )
                            Text(
                                text = if (isArabic) "${upNextShows.size} جاهزة" else "${upNextShows.size} queued",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.accentAmber,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    items(
                        items = upNextShows,
                        key = { "upnext_${it.entity.seriesId}" }
                    ) { summary ->
                        val nextEp = summary.nextUpEpisode ?: return@items
                        val matchingLocalVideo = remember(
                            summary.entity.seriesId,
                            summary.entity.linkedFolderName,
                            nextEp.seasonNumber,
                            nextEp.episodeNumber,
                            localVideos
                        ) {
                            SeriesTrackerRepository.findMatchingLocalVideo(
                                series = summary.entity,
                                seasonNumber = nextEp.seasonNumber,
                                episodeNumber = nextEp.episodeNumber,
                                localVideos = localVideos
                            )
                        }
                        SeriesUpNextHeroCard(
                            summary = summary,
                            episode = nextEp,
                            matchingLocalVideo = matchingLocalVideo,
                            palette = palette,
                            isArabic = isArabic,
                            isBusy = busySeriesIds.contains(summary.entity.seriesId),
                            onOpenDetail = { onOpenSeriesDetail(summary.entity.seriesId) },
                            onCheckWatched = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onQuickMarkEpisodeWatched(summary, nextEp)
                            },
                            onPlayLocal = { vid ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPlayLocalEpisode(vid)
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // 6. "MY TRACKED SHOWS" Poster Grid
                item(key = "series_library_grid_header") {
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "مكتبة مسلسلاتي" else "MY TRACKED SHOWS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = if (isArabic) 0.sp else 0.75.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "${filteredShows.size} مسلسل" else "${filteredShows.size} shows",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textSecondary,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (filteredShows.isEmpty()) {
                    item(key = "series_filtered_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.tabStripBg)
                                .border(0.8.dp, palette.cardBorder, RoundedCornerShape(14.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "لا توجد مسلسلات في هذا التصنيف حالياً." else "No shows in this filter yet.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textSecondary
                                )
                            )
                        }
                    }
                } else {
                    items(
                        count = showRows.size,
                        key = { idx -> "series_grid_row_${showRows[idx].first().entity.seriesId}" }
                    ) { rowIdx ->
                        val rowItems = showRows[rowIdx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0 until posterColumns) {
                                val show = rowItems.getOrNull(col)
                                if (show != null) {
                                    TrackedSeriesPosterGridCard(
                                        summary = show,
                                        palette = palette,
                                        isArabic = isArabic,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenSeriesDetail(show.entity.seriesId)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WatchExploreUpNextStrip(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    trackedSeries: List<TrackedSeriesSummary>,
    localVideos: List<LocalDeviceVideo>,
    onOpenSeriesTab: () -> Unit,
    onOpenSeriesDetail: (String) -> Unit,
    onQuickMarkEpisodeWatched: (TrackedSeriesSummary, TrackedEpisodeEntity) -> Unit,
    onPlayLocalEpisode: (LocalDeviceVideo) -> Unit
) {
    val queued = remember(trackedSeries) {
        trackedSeries.filter {
            it.nextUpEpisode != null &&
                it.watchStatus != SeriesWatchStatus.ON_HOLD &&
                it.watchStatus != SeriesWatchStatus.COMPLETED
        }.take(8)
    }
    if (queued.isEmpty()) return

    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LiveTv,
                    contentDescription = null,
                    tint = palette.accentAmber,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isArabic) "تعقب المسلسلات • التالي" else "SERIES TRACKER • UP NEXT",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = fontFamily,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = if (isArabic) 0.sp else 0.75.sp
                    )
                )
            }
            Text(
                text = if (isArabic) "إدارة المسلسلات" else "Manage Series",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSeriesTab()
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = fontFamily,
                    color = palette.accentAmber,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                )
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = queued,
                key = { "explore_upnext_${it.entity.seriesId}" }
            ) { summary ->
                val ep = summary.nextUpEpisode ?: return@items
                val matchingLocal = remember(summary.entity.seriesId, ep.seasonNumber, ep.episodeNumber, localVideos) {
                    SeriesTrackerRepository.findMatchingLocalVideo(
                        series = summary.entity,
                        seasonNumber = ep.seasonNumber,
                        episodeNumber = ep.episodeNumber,
                        localVideos = localVideos
                    )
                }
                SeriesUpNextHeroCard(
                    summary = summary,
                    episode = ep,
                    matchingLocalVideo = matchingLocal,
                    palette = palette,
                    isArabic = isArabic,
                    isBusy = false,
                    onOpenDetail = { onOpenSeriesDetail(summary.entity.seriesId) },
                    onCheckWatched = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onQuickMarkEpisodeWatched(summary, ep)
                    },
                    onPlayLocal = { vid ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlayLocalEpisode(vid)
                    },
                    modifier = Modifier.width(308.dp)
                )
            }
        }
    }
}

@Composable
private fun SeriesTelemetryHeroCard(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    trackedCount: Int,
    completedCount: Int,
    watchedEpisodes: Int,
    totalEpisodes: Int,
    totalMinutesWatched: Int,
    overallFraction: Float,
    onOpenDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current
    val animatedSweep by animateFloatAsState(
        targetValue = overallFraction,
        animationSpec = spring(stiffness = 140f, dampingRatio = 0.85f),
        label = "series_overall_ring"
    )
    val watchTimeFormatted = remember(totalMinutesWatched, isArabic) {
        formatWatchHoursDisplay(totalMinutesWatched, isArabic)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = if (palette.isDark) {
                        listOf(Color(0xFF1D1814), Color(0xFF13100E))
                    } else {
                        listOf(Color(0xFFFAF6F0), Color(0xFFF0EAE1))
                    }
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.accentAmber.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.18f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.18f)
                )
            }
            .border(1.dp, palette.activePillBorder.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Radial Completion Ring
                    Box(
                        modifier = Modifier.size(58.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 5.dp.toPx()
                            val pad = strokeW / 2f
                            drawArc(
                                color = palette.cardBorder.copy(alpha = 0.55f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(palette.brandGoldDark, palette.brandGoldLight, palette.accentAmber)
                                ),
                                startAngle = -90f,
                                sweepAngle = (animatedSweep * 360f).coerceIn(0f, 360f),
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(overallFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = fontFamily,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    Column {
                        Text(
                            text = if (isArabic) "مركز تتبع المسلسلات" else "SERIES TRACKER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = fontFamily,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) {
                                "TVmaze • AniList • ربط مباشر بمكتبتك"
                            } else {
                                "TVmaze • AniList • Synced with device files"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Golden "+ Track Show" CTA pill
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.brandGoldLight, palette.accentAmber)
                            )
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenDiscover()
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("watch_series_add_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color(0xFF14100C),
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (isArabic) "إضافة" else "Track",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = fontFamily,
                            color = Color(0xFF14100C),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Telemetry Metric Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricPill(
                    palette = palette,
                    isArabic = isArabic,
                    label = if (isArabic) "وقت المشاهدة" else "WATCH TIME",
                    value = watchTimeFormatted,
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricPill(
                    palette = palette,
                    isArabic = isArabic,
                    label = if (isArabic) "الحلقات" else "EPISODES",
                    value = "$watchedEpisodes / $totalEpisodes",
                    modifier = Modifier.weight(1f)
                )
                TelemetryMetricPill(
                    palette = palette,
                    isArabic = isArabic,
                    label = if (isArabic) "المسلسلات" else "SHOWS",
                    value = if (completedCount > 0) "$trackedCount ($completedCount ✓)" else "$trackedCount",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryMetricPill(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (palette.isDark) Color(0x45000000) else Color(0x66FFFFFF))
            .border(0.7.dp, palette.cardBorder, RoundedCornerShape(11.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamily,
                color = palette.textMuted,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = if (isArabic) 0.sp else 0.7.sp
            )
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = fontFamily,
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun SeriesUpNextHeroCard(
    summary: TrackedSeriesSummary,
    episode: TrackedEpisodeEntity,
    matchingLocalVideo: LocalDeviceVideo?,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    isBusy: Boolean,
    onOpenDetail: () -> Unit,
    onCheckWatched: () -> Unit,
    onPlayLocal: (LocalDeviceVideo) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val context = LocalContext.current
    val smoothEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val episodeBadge = remember(episode.seasonNumber, episode.episodeNumber, isArabic) {
        val epPad = episode.episodeNumber.toString().padStart(2, '0')
        if (isArabic) "م${episode.seasonNumber} · ح $epPad" else "S${episode.seasonNumber} · E$epPad"
    }
    val cardBg = if (palette.isDark) Color(0xFF171412) else Color(0xFFF6F1EA)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(cardBg)
            .border(0.9.dp, palette.activePillBorder.copy(alpha = 0.55f), RoundedCornerShape(15.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("series_upnext_card_${summary.entity.seriesId}")
    ) {
        // Subtle atmospheric backdrop image if available
        val artworkUrl = episode.stillUrl ?: summary.entity.backdropUrl ?: summary.entity.posterUrl
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(artworkUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (palette.isDark) 0.16f else 0.08f)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Portrait Poster Thumbnail
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .aspectRatio(0.71f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFF231E1A))
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val thumbUrl = summary.entity.posterUrl ?: episode.stillUrl
                    if (!thumbUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(thumbUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = summary.entity.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Tv,
                            contentDescription = null,
                            tint = palette.accentAmber,
                            modifier = Modifier.size(26.dp)
                        )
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
                                .clip(RoundedCornerShape(5.dp))
                                .background(palette.accentAmber.copy(alpha = 0.20f))
                                .border(0.7.dp, palette.accentAmber.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = episodeBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.accentAmber,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }

                        Text(
                            text = "${summary.watchedCount}/${summary.totalCount}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textMuted,
                                fontSize = 10.5.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = summary.entity.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = fontFamily,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    )

                    AnimatedContent(
                        targetState = episode.title,
                        transitionSpec = {
                            fadeIn(tween(220, easing = smoothEasing)) togetherWith fadeOut(tween(140))
                        },
                        label = "upnext_ep_title"
                    ) { epTitle ->
                        Text(
                            text = epTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamily,
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (matchingLocalVideo != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(palette.activePillTop)
                                    .border(0.7.dp, palette.accentAmber.copy(alpha = 0.65f), RoundedCornerShape(50))
                                    .clickable { onPlayLocal(matchingLocalVideo) }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = palette.accentAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isArabic) "تشغيل من الهاتف" else "Play Local",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.activeTabText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        } else if (episode.runtimeMinutes > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isArabic) "${episode.runtimeMinutes} د" else "${episode.runtimeMinutes}m",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = fontFamily,
                                        color = palette.textMuted,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                        }

                        if (episode.airDate.isNotBlank()) {
                            Text(
                                text = episode.airDate,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Prominent Tactile TV Time Checkmark Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(palette.activePillTop, palette.activePillBottom)
                            )
                        )
                        .border(1.1.dp, palette.accentAmber.copy(alpha = 0.8f), CircleShape)
                        .clickable(enabled = !isBusy, onClick = onCheckWatched)
                        .testTag("series_check_next_${summary.entity.seriesId}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = palette.accentAmber,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = if (isArabic) "تعليم كمشاهدة" else "Mark watched",
                            tint = palette.accentAmber,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Bottom gold completion track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(palette.progressTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(summary.progressFraction.coerceAtLeast(0.03f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.brandGoldDark, palette.accentAmber, palette.brandGoldLight)
                            )
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrackedSeriesPosterGridCard(
    summary: TrackedSeriesSummary,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val context = LocalContext.current

    Column(
        modifier = modifier
            .combinedClickable(onClick = onClick)
            .testTag("tracked_series_poster_${summary.entity.seriesId}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (palette.isDark) Color(0xFF1A1613) else Color(0xFFE7E0D6))
                .border(
                    width = 0.85.dp,
                    color = if (summary.isCompleted) palette.accentAmber.copy(alpha = 0.7f) else palette.cardBorder,
                    shape = RoundedCornerShape(10.dp)
                )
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tv,
                        contentDescription = null,
                        tint = palette.accentAmber,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = summary.entity.title,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = fontFamily,
                            color = palette.textSecondary,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // Bottom subtle dark gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.32f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8000000)))
                    )
            )

            // Remaining episodes / Done badge (TV Time signature!)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (summary.isCompleted) Color(0xE62E8B57) else Color(0xE014110E)
                    )
                    .border(
                        0.7.dp,
                        if (summary.isCompleted) Color(0xFF7BE495) else palette.accentAmber.copy(alpha = 0.75f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (summary.isCompleted) {
                        "✓"
                    } else {
                        "${summary.remainingCount}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = fontFamily,
                        color = if (summary.isCompleted) Color.White else palette.brandGoldLight,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            if (summary.entity.isFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFFF6B81),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .size(14.dp)
                )
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter)
                    .background(palette.progressTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(summary.progressFraction.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .background(palette.accentAmber)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = summary.entity.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = fontFamily,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            )
        )

        val subLabel = when {
            summary.isCompleted -> if (isArabic) "مكتمل" else "Completed"
            summary.nextUpEpisode != null -> {
                val epPad = summary.nextUpEpisode.episodeNumber.toString().padStart(2, '0')
                "S${summary.nextUpEpisode.seasonNumber}:E$epPad • ${summary.watchedCount}/${summary.totalCount}"
            }
            else -> "${summary.watchedCount}/${summary.totalCount}"
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = subLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = fontFamily,
                    color = palette.textMuted,
                    fontSize = 10.sp,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier.weight(1f, fill = false)
            )
            if (summary.entity.userRating > 0f) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = palette.accentAmber,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
private fun LocalSeriesCandidateCard(
    candidate: LocalSeriesFolderCandidate,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    coverBitmap: ImageBitmap?,
    onTrackCandidate: () -> Unit
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    Row(
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(palette.tabStripBg)
            .border(0.85.dp, palette.activePillBorder.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
            .clickable(onClick = onTrackCandidate)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(palette.activePillBottom),
            contentAlignment = Alignment.Center
        ) {
            if (coverBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = coverBitmap,
                    contentDescription = candidate.folderName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.FolderSpecial,
                    contentDescription = null,
                    tint = palette.accentAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = candidate.folderName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = fontFamily,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            )
            Text(
                text = if (isArabic) {
                    "${candidate.detectedEpisodesCount} حلقة • اضغط للتتبع"
                } else {
                    "${candidate.detectedEpisodesCount} episodes • Tap to track"
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = fontFamily,
                    color = palette.accentAmber,
                    fontSize = 10.5.sp
                )
            )
        }

        Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = null,
            tint = palette.accentAmber,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SeriesEmptyOnboardingCard(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    onOpenDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.tabStripBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(palette.activePillBottom)
                .border(1.dp, palette.accentAmber.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LiveTv,
                contentDescription = null,
                tint = palette.accentAmber,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isArabic) "ابدأ بتتبع مسلسلاتك والأنمي" else "Start Tracking Your Series",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = fontFamily,
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isArabic) {
                "ابحث عن أي مسلسل أو أنمي عبر TVmaze و AniList، وتابع الحلقات التي شاهدتها مع ربط تلقائي بمقاطع جهازك."
            } else {
                "Search any TV show or anime free via TVmaze & AniList, check off episodes as you watch, and auto-sync with your device videos."
            },
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = fontFamily,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(palette.brandGoldLight, palette.accentAmber)))
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenDiscover()
                }
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = Color(0xFF14100C),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isArabic) "اكتشف وأضف مسلسلاً" else "Discover & Track Shows",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = fontFamily,
                    color = Color(0xFF14100C),
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

private fun formatWatchHoursDisplay(totalMinutes: Int, isArabic: Boolean): String {
    if (totalMinutes <= 0) return if (isArabic) "0 د" else "0h"
    val hoursTotal = totalMinutes / 60
    val minsRem = totalMinutes % 60
    val days = hoursTotal / 24
    val hoursRem = hoursTotal % 24
    return when {
        days > 0 -> if (isArabic) "${days}ي ${hoursRem}س" else "${days}d ${hoursRem}h"
        hoursTotal > 0 -> if (isArabic) "${hoursTotal}س ${minsRem}د" else "${hoursTotal}h ${minsRem}m"
        else -> if (isArabic) "${minsRem} د" else "${minsRem}m"
    }
}
