package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TrackedEpisodeEntity
import com.example.data.local.TrackedSeriesSummary
import com.example.data.model.LocalDeviceVideo
import com.example.data.preferences.VideoProgressInfo
import com.example.data.util.EpisodeParser
import com.example.ui.components.PinnedBadgePill
import com.example.ui.components.formatCleanTitle
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.stableStatusBarsPadding

internal enum class WatchBrowseTab(
    val labelEn: String,
    val labelAr: String,
    val activeLabelEn: String = labelEn,
    val activeLabelAr: String = labelAr
) {
    FOLDERS("Folders", "المجلدات", "FOLDERS", "المجلدات"),
    EXPLORE("Explore", "استكشاف", "EXPLORE", "استكشاف"),
    SERIES("Series", "المسلسلات", "SERIES", "المسلسلات"),
    ALL_VIDEOS("Videos", "الفيديوهات", "VIDEOS", "الفيديوهات"),
    MY_LIST("My List", "قائمتي", "MY LIST", "قائمتي")
}

@Immutable
internal data class WatchCinemaPalette(
    val isDark: Boolean,
    val bgBase: Color,
    val warmGlowColor: Color,
    val tabStripBg: Color,
    val tabStripHairline: Color,
    val activePillTop: Color,
    val activePillBottom: Color,
    val activePillBorder: Color,
    val activeTabText: Color,
    val inactiveTabText: Color,
    val brandGoldLight: Color,
    val brandGoldDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentAmber: Color,
    val cardBorder: Color,
    val badgeBorder: Color,
    val progressTrack: Color,
    val progressFill: Color,
    val starFilled: Color,
    val starEmpty: Color,
    val surfaceMenu: Color
)

@Composable
internal fun rememberWatchCinemaPalette(): WatchCinemaPalette {
    val aura = MaterialTheme.aura
    return remember(aura.isDark) {
        if (aura.isDark) {
            WatchCinemaPalette(
                isDark = true,
                bgBase = Color(0xFF0E0C0B),
                warmGlowColor = Color(0x42C86A22),
                tabStripBg = Color(0xFF171513),
                tabStripHairline = Color(0x16FFFFFF),
                activePillTop = Color(0xFF3E372F),
                activePillBottom = Color(0xFF26221D),
                activePillBorder = Color(0xFF6E6152),
                activeTabText = Color(0xFFF6F2EB),
                inactiveTabText = Color(0xFF9C9389),
                brandGoldLight = Color(0xFFE7CA98),
                brandGoldDark = Color(0xFF9B7440),
                textPrimary = Color(0xFFF4F0EA),
                textSecondary = Color(0xFFA8A097),
                textMuted = Color(0xFF7D756D),
                accentAmber = Color(0xFFD99F4B),
                cardBorder = Color(0x22FFFFFF),
                badgeBorder = Color(0xFF6B635B),
                progressTrack = Color(0x4DFFFFFF),
                progressFill = Color(0xFFF8F4EE),
                starFilled = Color(0xFFE0A94F),
                starEmpty = Color(0xFF4F4841),
                surfaceMenu = Color(0xFF1E1B18)
            )
        } else {
            WatchCinemaPalette(
                isDark = false,
                bgBase = Color(0xFFF8F5F0),
                warmGlowColor = Color(0x26D6964E),
                tabStripBg = Color(0xFFEFEAE2),
                tabStripHairline = Color(0x14000000),
                activePillTop = Color(0xFF3A3229),
                activePillBottom = Color(0xFF231E18),
                activePillBorder = Color(0xFF6A5B49),
                activeTabText = Color(0xFFFAF6F0),
                inactiveTabText = Color(0xFF6D655C),
                brandGoldLight = Color(0xFFD1A463),
                brandGoldDark = Color(0xFF8A6230),
                textPrimary = Color(0xFF181512),
                textSecondary = Color(0xFF5D564E),
                textMuted = Color(0xFF857D74),
                accentAmber = Color(0xFFB57722),
                cardBorder = Color(0x1A000000),
                badgeBorder = Color(0xFF998F84),
                progressTrack = Color(0x40FFFFFF),
                progressFill = Color(0xFFFFFFFF),
                starFilled = Color(0xFFD08B28),
                starEmpty = Color(0xFFD5CDC2),
                surfaceMenu = Color(0xFFFFFFFF)
            )
        }
    }
}

@Composable
internal fun WatchCinemaTopHeader(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    activeFolder: VideoFolder?,
    visibleVideosCount: Int,
    isSearchOpen: Boolean,
    onBackFromFolder: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val smoothEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val brandFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily

    Row(
        modifier = modifier
            .fillMaxWidth()
            .stableStatusBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            AnimatedContent(
                targetState = activeFolder != null,
                transitionSpec = {
                    (fadeIn(tween(220, easing = smoothEasing)) +
                        scaleIn(initialScale = 0.88f, animationSpec = tween(220, easing = smoothEasing))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.88f, animationSpec = tween(140)))
                },
                label = "cinema_header_left"
            ) { inFolder ->
                if (inFolder) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBackFromFolder()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = palette.textPrimary
                        )
                    }
                } else {
                    WatchBrandPlayEmblem(palette = palette)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            AnimatedContent(
                targetState = activeFolder,
                transitionSpec = {
                    (slideInVertically(tween(220, easing = smoothEasing)) { it / 3 } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(150)) { -it / 3 } + fadeOut(tween(130)))
                },
                label = "cinema_header_title"
            ) { folder ->
                if (folder != null) {
                    Column {
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = brandFont,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                fontSize = 18.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) "${folder.count} فيديو" else "${folder.count} videos",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = brandFont,
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                } else {
                    Text(
                        text = if (isArabic) "أورا واتش" else "AuraWatch",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = brandFont,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            letterSpacing = if (isArabic) 0.sp else (-0.3).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleSearch()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("watch_search_button")
            ) {
                Icon(
                    imageVector = if (isSearchOpen) Icons.Rounded.Close else Icons.Outlined.Search,
                    contentDescription = if (isArabic) "بحث" else "Search",
                    tint = if (isSearchOpen) palette.accentAmber else palette.textPrimary.copy(alpha = 0.88f),
                    modifier = Modifier.size(23.dp)
                )
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSettings()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("watch_settings_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = if (isArabic) "إعدادات Watch والقوائم" else "Watch settings",
                    tint = palette.textPrimary.copy(alpha = 0.88f),
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}

@Composable
private fun WatchBrandPlayEmblem(
    palette: WatchCinemaPalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft champagne-gold ambient halo behind logo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.brandGoldLight.copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.48f, h * 0.5f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.48f, h * 0.5f)
            )

            // Outer chamfered play-shield triangle
            val outer = Path().apply {
                moveTo(w * 0.14f, h * 0.16f)
                lineTo(w * 0.88f, h * 0.50f)
                lineTo(w * 0.14f, h * 0.84f)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    colors = listOf(palette.brandGoldLight, palette.brandGoldDark),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(
                    width = w * 0.14f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    colors = listOf(palette.brandGoldLight, palette.brandGoldDark),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Inner cutout play glyph for crisp metallic depth
            val inner = Path().apply {
                moveTo(w * 0.30f, h * 0.31f)
                lineTo(w * 0.68f, h * 0.50f)
                lineTo(w * 0.30f, h * 0.69f)
                close()
            }
            drawPath(
                path = inner,
                color = palette.bgBase.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
internal fun WatchCinemaCategoryTabs(
    palette: WatchCinemaPalette,
    activeTab: WatchBrowseTab,
    isArabic: Boolean,
    onSelectTab: (WatchBrowseTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tabFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.tabStripBg)
    ) {
        HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WatchBrowseTab.entries.forEach { tab ->
                val isSelected = activeTab == tab
                val label = if (isSelected) {
                    if (isArabic) tab.activeLabelAr else tab.activeLabelEn
                } else {
                    if (isArabic) tab.labelAr else tab.labelEn
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                        .clip(RoundedCornerShape(50))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(palette.activePillTop, palette.activePillBottom)
                                        )
                                    )
                                    .border(0.9.dp, palette.activePillBorder, RoundedCornerShape(50))
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTab(tab)
                        }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                        .testTag("watch_browse_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = tabFont,
                            color = if (isSelected) palette.activeTabText else palette.inactiveTabText,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = if (isSelected) 11.5.sp else 12.sp,
                            letterSpacing = if (isSelected && !isArabic) 0.45.sp else 0.sp
                        )
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.7.dp, color = palette.tabStripHairline)
    }
}

@Composable
internal fun WatchCinemaShowcaseFeed(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    featuredVideos: List<LocalDeviceVideo>,
    continueVideos: List<Pair<LocalDeviceVideo, VideoProgressInfo?>>,
    libraryVideos: List<LocalDeviceVideo>,
    trackedSeries: List<TrackedSeriesSummary> = emptyList(),
    localVideos: List<LocalDeviceVideo> = libraryVideos,
    thumbnailBitmaps: Map<String, ImageBitmap>,
    videoProgressByKey: Map<String, VideoProgressInfo>,
    canonicalKeyProvider: (LocalDeviceVideo) -> String,
    hideFileExtensions: Boolean,
    selectedVideoKeys: Set<String>,
    isVideoPinned: (LocalDeviceVideo) -> Boolean,
    isVideoNew: (LocalDeviceVideo) -> Boolean,
    bottomBarPadding: Dp,
    listState: LazyListState = rememberLazyListState(),
    onPlayVideo: (LocalDeviceVideo, Long?) -> Unit,
    onLongPressVideo: (LocalDeviceVideo) -> Unit,
    onTogglePinVideo: (LocalDeviceVideo) -> Unit,
    onRenameVideo: (LocalDeviceVideo) -> Unit,
    onMoveVideo: (LocalDeviceVideo) -> Unit,
    onHideToVault: (LocalDeviceVideo) -> Unit,
    onShareVideo: (LocalDeviceVideo) -> Unit,
    onShowVideoInfo: (LocalDeviceVideo) -> Unit,
    onRemoveFromContinueWatching: (LocalDeviceVideo) -> Unit,
    onDeleteVideo: (LocalDeviceVideo) -> Unit,
    onOpenAllVideosTab: () -> Unit,
    onOpenSeriesTab: () -> Unit = {},
    onOpenSeriesDetail: (String) -> Unit = {},
    onQuickMarkEpisodeWatched: (TrackedSeriesSummary, TrackedEpisodeEntity) -> Unit = { _, _ -> }
) {
    val sectionFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val libraryColumns = when {
            maxWidth >= 840.dp -> 6
            maxWidth >= 600.dp -> 5
            else -> 4
        }
        val libraryRows = remember(libraryVideos, libraryColumns) {
            libraryVideos.chunked(libraryColumns)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("watch_cinema_showcase_feed"),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = bottomBarPadding + 28.dp
            )
        ) {
            // Section 1: RECENTLY ADDED / FEATURED PORTRAIT CAROUSEL
            if (featuredVideos.isNotEmpty()) {
                item(key = "section_recent_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "أضيف حديثاً" else "RECENTLY ADDED",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = sectionFont,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = if (isArabic) 0.sp else 0.75.sp
                            )
                        )
                    }
                }

                item(key = "section_recent_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = featuredVideos,
                            key = { "featured_${it.id}" }
                        ) { video ->
                            val vidKey = canonicalKeyProvider(video)
                            WatchFeaturedPortraitCard(
                                video = video,
                                palette = palette,
                                isArabic = isArabic,
                                thumbnailImage = thumbnailBitmaps[video.id],
                                hideFileExtensions = hideFileExtensions,
                                isPinned = isVideoPinned(video),
                                isNewVideo = isVideoNew(video),
                                isSelected = selectedVideoKeys.contains(vidKey),
                                onPlay = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayVideo(video, null)
                                },
                                onLongPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLongPressVideo(video)
                                }
                            )
                        }
                    }
                }
            }

            // Section 2: CONTINUE WATCHING LANDSCAPE CAROUSEL
            if (continueVideos.isNotEmpty()) {
                item(key = "section_continue_header") {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "متابعة المشاهدة" else "CONTINUE WATCHING",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = sectionFont,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = if (isArabic) 0.sp else 0.75.sp
                            )
                        )
                    }
                }

                item(key = "section_continue_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = continueVideos,
                            key = { (video, _) -> "continue_${video.id}" }
                        ) { (video, progressInfo) ->
                            val vidKey = canonicalKeyProvider(video)
                            WatchContinueLandscapeCard(
                                video = video,
                                progressInfo = progressInfo,
                                palette = palette,
                                isArabic = isArabic,
                                thumbnailImage = thumbnailBitmaps[video.id],
                                hideFileExtensions = hideFileExtensions,
                                isPinned = isVideoPinned(video),
                                isSelected = selectedVideoKeys.contains(vidKey),
                                onPlay = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayVideo(video, progressInfo?.positionMs?.takeIf { it > 0L })
                                },
                                onPlayFromStart = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayVideo(video, 0L)
                                },
                                onLongPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLongPressVideo(video)
                                },
                                onTogglePin = { onTogglePinVideo(video) },
                                onRename = { onRenameVideo(video) },
                                onMove = { onMoveVideo(video) },
                                onHideToVault = { onHideToVault(video) },
                                onShare = { onShareVideo(video) },
                                onInfo = { onShowVideoInfo(video) },
                                onRemoveFromHistory = { onRemoveFromContinueWatching(video) },
                                onDelete = { onDeleteVideo(video) }
                            )
                        }
                    }
                }
            }

            // Section 2.5: SERIES TRACKER - UP NEXT (when tracking shows)
            if (trackedSeries.any { it.nextUpEpisode != null }) {
                item(key = "section_series_up_next") {
                    WatchExploreUpNextStrip(
                        palette = palette,
                        isArabic = isArabic,
                        trackedSeries = trackedSeries,
                        localVideos = localVideos,
                        onOpenSeriesTab = onOpenSeriesTab,
                        onOpenSeriesDetail = onOpenSeriesDetail,
                        onQuickMarkEpisodeWatched = onQuickMarkEpisodeWatched,
                        onPlayLocalEpisode = { vid -> onPlayVideo(vid, null) }
                    )
                }
            }

            // Section 3: VIDEO LIBRARY 4-COLUMN POSTER GRID
            if (libraryRows.isNotEmpty()) {
                item(key = "section_library_header") {
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "مكتبة الفيديو" else "POPULAR VIDEOS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = sectionFont,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = if (isArabic) 0.sp else 0.75.sp
                            )
                        )
                        Text(
                            text = if (isArabic) "عرض الكل" else "See all",
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenAllVideosTab()
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = sectionFont,
                                color = palette.accentAmber,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                items(
                    items = libraryRows,
                    key = { row -> "lib_row_${row.first().id}" }
                ) { rowVideos ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (colIndex in 0 until libraryColumns) {
                            val video = rowVideos.getOrNull(colIndex)
                            if (video != null) {
                                val vidKey = canonicalKeyProvider(video)
                                val savedProg = videoProgressByKey[vidKey]
                                    ?: videoProgressByKey["raw_id:${video.id}"]
                                WatchLibraryPosterGridCard(
                                    video = video,
                                    palette = palette,
                                    isArabic = isArabic,
                                    thumbnailImage = thumbnailBitmaps[video.id],
                                    savedProgress = savedProg,
                                    hideFileExtensions = hideFileExtensions,
                                    isPinned = isVideoPinned(video),
                                    isSelected = selectedVideoKeys.contains(vidKey),
                                    onPlay = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPlayVideo(video, null)
                                    },
                                    onLongPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onLongPressVideo(video)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WatchFeaturedPortraitCard(
    video: LocalDeviceVideo,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap?,
    hideFileExtensions: Boolean,
    isPinned: Boolean,
    isNewVideo: Boolean,
    isSelected: Boolean,
    onPlay: () -> Unit,
    onLongPress: () -> Unit
) {
    val aura = MaterialTheme.aura
    val cardFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }
    val qualityLabel = remember(video.resolutionText) { compactResolutionTag(video.resolutionText) }
    val tagBadge = remember(episodeInfo, video.title, isArabic) {
        episodeInfo?.formatCompactBadge(isArabic) ?: extractFormatBadge(video.title)
    }
    val cleanTitle = remember(video.title, hideFileExtensions, isArabic) {
        val base = formatCleanTitle(video.title, hideFileExtensions)
        if (isArabic) base else base.uppercase()
    }

    Column(
        modifier = Modifier
            .width(154.dp)
            .combinedClickable(
                onClick = onPlay,
                onLongClick = onLongPress
            )
            .testTag("watch_featured_card_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.71f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (palette.isDark) Color(0xFF1A1714) else Color(0xFFE5DFD5))
                .border(
                    width = if (isSelected) 2.dp else 0.8.dp,
                    color = when {
                        isSelected -> aura.accentCyan
                        isPinned -> palette.accentAmber.copy(alpha = 0.7f)
                        else -> palette.cardBorder
                    },
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            VideoPosterContent(
                video = video,
                aspectRatio = 0.71f,
                thumbnailImage = thumbnailImage
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.28f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x55000000))
                        )
                    )
            )

            if (isPinned || isNewVideo || isSelected) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isPinned) PinnedBadgePill(compact = true)
                    if (isNewVideo) NewVideoBadgePill(compact = true)
                    if (isSelected) SelectionCheckBadge(compact = true)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = cleanTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = cardFont,
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                letterSpacing = if (isArabic) 0.sp else 0.25.sp
            )
        )

        Spacer(modifier = Modifier.height(3.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = qualityLabel,
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = cardFont,
                    color = palette.accentAmber,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                )
            )

            Box(
                modifier = Modifier
                    .border(0.8.dp, palette.badgeBorder, RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = tagBadge,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = cardFont,
                        color = palette.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.8.sp
                    )
                )
            }

            Text(
                text = video.durationText,
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = cardFont,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${video.folderName} | ${video.sizeText}",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = cardFont,
                color = palette.textMuted,
                fontSize = 10.5.sp
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WatchContinueLandscapeCard(
    video: LocalDeviceVideo,
    progressInfo: VideoProgressInfo?,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap?,
    hideFileExtensions: Boolean,
    isPinned: Boolean,
    isSelected: Boolean,
    onPlay: () -> Unit,
    onPlayFromStart: () -> Unit,
    onLongPress: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onHideToVault: () -> Unit,
    onShare: () -> Unit,
    onInfo: () -> Unit,
    onRemoveFromHistory: () -> Unit,
    onDelete: () -> Unit
) {
    val aura = MaterialTheme.aura
    val cardFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }
    val cleanTitle = remember(video.title, hideFileExtensions, isArabic) {
        val base = formatCleanTitle(video.title, hideFileExtensions)
        if (isArabic) base else base.uppercase()
    }
    val progressFraction = (progressInfo?.progress ?: 0f).coerceIn(0f, 1f)
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .width(220.dp)
            .combinedClickable(
                onClick = onPlay,
                onLongClick = onLongPress
            )
            .testTag("watch_continue_card_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.78f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (palette.isDark) Color(0xFF1A1714) else Color(0xFFE5DFD5))
                .border(
                    width = if (isSelected) 2.dp else 0.8.dp,
                    color = when {
                        isSelected -> aura.accentCyan
                        isPinned -> palette.accentAmber.copy(alpha = 0.7f)
                        else -> palette.cardBorder
                    },
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            VideoPosterContent(
                video = video,
                aspectRatio = 1.78f,
                thumbnailImage = thumbnailImage
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x88000000))
                        )
                    )
            )

            if (isSelected) {
                SelectionCheckBadge(
                    compact = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                )
            }

            // Bottom-right episode / duration tag (like S2:E4 in reference)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 7.dp, bottom = 7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xBD0D0B0A))
            ) {
                Text(
                    text = episodeInfo?.formatCompactBadge(isArabic) ?: video.durationText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = cardFont,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            // Bottom edge progress bar
            if (progressFraction > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter)
                        .background(palette.progressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(palette.progressFill)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = cleanTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = cardFont,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = if (isArabic) 0.sp else 0.2.sp
                )
            )

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = if (isArabic) "خيارات الفيديو" else "Video options",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(palette.surfaceMenu)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (progressFraction > 0.02f) {
                                    if (isArabic) "متابعة التشغيل" else "Resume Playback"
                                } else {
                                    if (isArabic) "تشغيل" else "Play"
                                },
                                color = palette.textPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.accentAmber)
                        },
                        onClick = {
                            menuExpanded = false
                            onPlay()
                        }
                    )
                    if (progressFraction > 0.02f) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isArabic) "من البداية" else "Play from Start",
                                    color = palette.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Replay, contentDescription = null, tint = palette.textSecondary)
                            },
                            onClick = {
                                menuExpanded = false
                                onPlayFromStart()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isArabic) "إزالة من المتابعة" else "Remove from Continue",
                                    color = palette.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textSecondary)
                            },
                            onClick = {
                                menuExpanded = false
                                onRemoveFromHistory()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isPinned) {
                                    if (isArabic) "إلغاء التثبيت" else "Unpin"
                                } else {
                                    if (isArabic) "تثبيت بالأعلى" else "Pin to Top"
                                },
                                color = palette.textPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.PushPin, contentDescription = null, tint = palette.accentAmber)
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "إعادة تسمية" else "Rename", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = null, tint = palette.textSecondary) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "نقل لمجلد" else "Move Folder", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileMove, contentDescription = null, tint = palette.textSecondary) },
                        onClick = {
                            menuExpanded = false
                            onMove()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "إخفاء في الخزينة" else "Hide in Vault", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = palette.textSecondary) },
                        onClick = {
                            menuExpanded = false
                            onHideToVault()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "مشاركة" else "Share", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.textSecondary) },
                        onClick = {
                            menuExpanded = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "معلومات" else "Details", color = palette.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.textSecondary) },
                        onClick = {
                            menuExpanded = false
                            onInfo()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "حذف" else "Delete", color = Color(0xFFFF5C77)) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color(0xFFFF5C77)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun WatchLibraryPosterGridCard(
    video: LocalDeviceVideo,
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap?,
    savedProgress: VideoProgressInfo?,
    hideFileExtensions: Boolean,
    isPinned: Boolean,
    isSelected: Boolean,
    onPlay: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val cardFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val cleanTitle = remember(video.title, hideFileExtensions) {
        formatCleanTitle(video.title, hideFileExtensions)
    }
    val filledStars = remember(video.resolutionText) {
        qualityStarCount(video.resolutionText)
    }

    Column(
        modifier = modifier
            .combinedClickable(
                onClick = onPlay,
                onLongClick = onLongPress
            )
            .testTag("watch_library_poster_${video.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(7.dp))
                .background(if (palette.isDark) Color(0xFF1A1714) else Color(0xFFE5DFD5))
                .border(
                    width = if (isSelected) 2.dp else 0.7.dp,
                    color = when {
                        isSelected -> aura.accentCyan
                        isPinned -> palette.accentAmber.copy(alpha = 0.7f)
                        else -> palette.cardBorder
                    },
                    shape = RoundedCornerShape(7.dp)
                )
        ) {
            VideoPosterContent(
                video = video,
                aspectRatio = 0.70f,
                thumbnailImage = thumbnailImage
            )

            if (isSelected) {
                SelectionCheckBadge(
                    compact = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                )
            } else if (isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xBA0D0B0A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = palette.accentAmber,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            if (savedProgress != null && savedProgress.progress > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .align(Alignment.BottomCenter)
                        .background(palette.progressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(savedProgress.progress.coerceIn(0.04f, 1f))
                            .fillMaxHeight()
                            .background(palette.accentAmber)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = cleanTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = cardFont,
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            for (starIdx in 1..5) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (starIdx <= filledStars) palette.starFilled else palette.starEmpty,
                    modifier = Modifier.size(8.5.dp)
                )
            }
        }
    }
}

@Composable
internal fun WatchMyListFeed(
    palette: WatchCinemaPalette,
    isArabic: Boolean,
    pinnedVideos: List<LocalDeviceVideo>,
    bookmarkedVideos: List<LocalDeviceVideo>,
    unwatchedVideos: List<LocalDeviceVideo>,
    thumbnailBitmaps: Map<String, ImageBitmap>,
    videoProgressByKey: Map<String, VideoProgressInfo>,
    canonicalKeyProvider: (LocalDeviceVideo) -> String,
    hideFileExtensions: Boolean,
    selectedVideoKeys: Set<String>,
    isVideoPinned: (LocalDeviceVideo) -> Boolean,
    bottomBarPadding: Dp,
    onPlayVideo: (LocalDeviceVideo) -> Unit,
    onLongPressVideo: (LocalDeviceVideo) -> Unit,
    onBrowseExplore: () -> Unit
) {
    val sectionFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val haptic = LocalHapticFeedback.current
    val combinedEmpty = pinnedVideos.isEmpty() && bookmarkedVideos.isEmpty() && unwatchedVideos.isEmpty()

    if (combinedEmpty) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .padding(bottom = bottomBarPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(palette.tabStripBg)
                        .border(1.dp, palette.activePillBorder.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = null,
                        tint = palette.accentAmber,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = if (isArabic) "قائمتك فارغة حالياً" else "Your List Is Empty",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = sectionFont,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = if (isArabic) {
                        "اضغط مطولاً على أي فيديو لتثبيته هنا أو أضف إشارات مرجعية أثناء المشاهدة."
                    } else {
                        "Long-press any video to pin it here, or add bookmarks during playback."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = sectionFont,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(listOf(palette.activePillTop, palette.activePillBottom))
                        )
                        .border(0.9.dp, palette.activePillBorder, RoundedCornerShape(50))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBrowseExplore()
                        }
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "استكشاف الفيديوهات" else "Explore Videos",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = sectionFont,
                            color = palette.activeTabText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = when {
            maxWidth >= 840.dp -> 6
            maxWidth >= 600.dp -> 5
            else -> 4
        }
        val sections = buildList<Triple<String, String, List<LocalDeviceVideo>>> {
            if (pinnedVideos.isNotEmpty()) {
                add(Triple("pinned", if (isArabic) "المثبتة" else "PINNED", pinnedVideos))
            }
            if (bookmarkedVideos.isNotEmpty()) {
                add(Triple("bookmarked", if (isArabic) "الإشارات المرجعية" else "BOOKMARKED", bookmarkedVideos))
            }
            if (unwatchedVideos.isNotEmpty()) {
                add(Triple("unwatched", if (isArabic) "غير مشاهد" else "UNWATCHED", unwatchedVideos))
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("watch_my_list_feed"),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = bottomBarPadding + 28.dp
            )
        ) {
            sections.forEach { (sectionKey, title, itemsList) ->
                item(key = "mylist_header_$sectionKey") {
                    Text(
                        text = title,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp, top = 6.dp),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = sectionFont,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = if (isArabic) 0.sp else 0.75.sp
                        )
                    )
                }
                val chunkedRows = itemsList.chunked(cols)
                items(
                    count = chunkedRows.size,
                    key = { idx -> "mylist_row_${sectionKey}_${chunkedRows[idx].first().id}" }
                ) { rowIdx ->
                    val rowVideos = chunkedRows[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until cols) {
                            val video = rowVideos.getOrNull(c)
                            if (video != null) {
                                val vidKey = canonicalKeyProvider(video)
                                val savedProg = videoProgressByKey[vidKey]
                                    ?: videoProgressByKey["raw_id:${video.id}"]
                                WatchLibraryPosterGridCard(
                                    video = video,
                                    palette = palette,
                                    isArabic = isArabic,
                                    thumbnailImage = thumbnailBitmaps[video.id],
                                    savedProgress = savedProg,
                                    hideFileExtensions = hideFileExtensions,
                                    isPinned = isVideoPinned(video),
                                    isSelected = selectedVideoKeys.contains(vidKey),
                                    onPlay = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPlayVideo(video)
                                    },
                                    onLongPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onLongPressVideo(video)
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

private fun compactResolutionTag(raw: String): String {
    val upper = raw.uppercase()
    return when {
        upper.contains("2160") || upper.contains("4K") -> "4K UHD"
        upper.contains("1440") || upper.contains("2K") -> "1440p QHD"
        upper.contains("1080") -> "1080p HD"
        upper.contains("720") -> "720p HD"
        upper.contains("480") -> "480p SD"
        else -> raw.ifBlank { "HD" }
    }
}

private fun extractFormatBadge(title: String): String {
    val ext = title.substringAfterLast('.', "").trim().uppercase()
    return if (ext.length in 2..4 && ext.all { it.isLetterOrDigit() }) ext else "HD"
}

private fun qualityStarCount(resolutionText: String): Int {
    val upper = resolutionText.uppercase()
    return when {
        upper.contains("2160") || upper.contains("4K") || upper.contains("1080") -> 5
        upper.contains("720") || upper.contains("1440") -> 4
        else -> 3
    }
}
