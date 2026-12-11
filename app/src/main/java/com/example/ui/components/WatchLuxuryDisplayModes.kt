package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LocalDeviceVideo
import com.example.data.preferences.VideoProgressInfo
import com.example.data.util.EpisodeParser
import com.example.ui.screens.FolderCoverArtwork
import com.example.ui.screens.NewVideoBadgePill
import com.example.ui.screens.SelectionCheckBadge
import com.example.ui.screens.VideoFolder
import com.example.ui.screens.VideoPosterContent
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer
import com.example.ui.theme.resolvedCornerDp

@Composable
private fun LuxuryCardProgressRule(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Color.Black.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(
                        listOf(aura.accentGold, aura.accentCyan)
                    )
                )
        )
    }
}

@Composable
private fun LuxuryBorderModifier(
    radiusDp: Float,
    isSelected: Boolean,
    isPinned: Boolean
): Modifier {
    val aura = MaterialTheme.aura
    val glassEnabled = LocalLiquidGlassConfig.current.enabled
    val shape = RoundedCornerShape(resolvedCornerDp(radiusDp).dp)
    return if (glassEnabled) {
        Modifier
            .liquidGlassSurfaceFallback(radiusDp = radiusDp)
            .then(
                if (isSelected || isPinned) {
                    Modifier.border(
                        width = if (isSelected) 2.dp else 1.2.dp,
                        color = if (isSelected) aura.accentCyan else aura.accentGold.copy(alpha = 0.78f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
    } else {
        Modifier
            .background(aura.surfaceCard)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> aura.accentCyan
                    isPinned -> aura.accentGold.copy(alpha = 0.70f)
                    else -> aura.borderSubtle
                },
                shape = shape
            )
    }
}

@Composable
private fun Modifier.liquidGlassSurfaceFallback(radiusDp: Float): Modifier {
    val aura = MaterialTheme.aura
    return this.glassContainer(
        defaultRadiusDp = radiusDp,
        fallbackBg = aura.surfaceCard,
        useBackdropCapture = false
    )
}

// ============================================================================
// 1. CINEMA MODE — Widescreen Theater Screening Showcase
// ============================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderCinemaCard(
    folder: VideoFolder,
    isArabic: Boolean,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    coverFilePath: String? = null,
    leadThumbnailImage: ImageBitmap? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(20f).dp)
    val leadVideo = folder.videos.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(LuxuryBorderModifier(20f, isSelected, isPinned))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .testTag("folder_cinema_card_${folder.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.02f)
            ) {
                FolderCoverArtwork(
                    folder = folder,
                    coverFilePath = coverFilePath,
                    leadVideo = leadVideo,
                    leadThumbnailImage = leadThumbnailImage,
                    aspectRatio = 2.02f
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x55000000),
                                    Color.Transparent,
                                    Color(0xCC060912)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xB3090D16),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, aura.accentGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isArabic) "صالة المجلد" else "THEATER SUITE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (isPinned) PinnedBadgePill(compact = true)
                        if (isSelected) SelectionCheckBadge(compact = true)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0E0C0B))
                        .border(0.8.dp, aura.accentGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = aura.accentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = buildString {
                            append(if (isArabic) "${folder.count} مقطع" else "${folder.count} CLIPS")
                            if (folder.totalSize.isNotBlank()) {
                                append("  •  ")
                                append(folder.totalSize)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.textSecondary,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.4.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = aura.accentCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoCinemaCard(
    video: LocalDeviceVideo,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap? = null,
    savedProgress: VideoProgressInfo? = null,
    hideFileExtensions: Boolean = false,
    isNewVideo: Boolean = false,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    onPlay: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(14f).dp)
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(LuxuryBorderModifier(14f, isSelected, isPinned))
            .combinedClickable(onClick = onPlay, onLongClick = onLongPress)
            .testTag("video_cinema_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.02f)
            ) {
                VideoPosterContent(
                    video = video,
                    aspectRatio = 2.02f,
                    thumbnailImage = thumbnailImage
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x44000000),
                                    Color.Transparent,
                                    Color(0xB80E0C0B)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isPinned) PinnedBadgePill(compact = true)
                    if (isNewVideo) NewVideoBadgePill(compact = true)
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (episodeInfo != null) {
                        LuxuryEpisodeThumbnailBadge(
                            episodeInfo = episodeInfo,
                            isArabic = isArabic,
                            compact = true
                        )
                    }
                    if (isSelected) SelectionCheckBadge(compact = true)
                }

                // Centered screening medallion
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xA60E0C0B))
                        .border(1.1.dp, Color.White.copy(alpha = 0.48f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Timecode slate
                Surface(
                    color = Color(0xCC0E0C0B),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = video.durationText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                if (savedProgress != null && savedProgress.progress > 0.02f) {
                    LuxuryCardProgressRule(
                        progress = savedProgress.progress,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            // Director's spec strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SmoothMarqueeTitleText(
                        text = formatCleanTitle(video.title, hideFileExtensions),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = aura.surfaceSubtle,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.7.dp, aura.accentCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = video.resolutionText,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                color = aura.accentCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = "${video.folderName.ifBlank { "Media" }}  •  ${video.sizeText}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.textSecondary,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 2. ATELIER MODE — Architectural Boutique Mat Gallery
// ============================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderAtelierCard(
    folder: VideoFolder,
    isArabic: Boolean,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    coverFilePath: String? = null,
    leadThumbnailImage: ImageBitmap? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(18f).dp)
    val innerShape = RoundedCornerShape(resolvedCornerDp(12f).dp)
    val leadVideo = folder.videos.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(LuxuryBorderModifier(18f, isSelected, isPinned))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(7.dp)
            .testTag("folder_atelier_card_${folder.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
                    .clip(innerShape)
                    .border(0.7.dp, aura.borderMuted, innerShape)
            ) {
                FolderCoverArtwork(
                    folder = folder,
                    coverFilePath = coverFilePath,
                    leadVideo = leadVideo,
                    leadThumbnailImage = leadThumbnailImage,
                    aspectRatio = 0.92f
                )

                Surface(
                    color = Color(0xC9080B13),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = aura.accentGold,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "${folder.count}",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                        )
                    }
                }

                if (isPinned || isSelected) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isPinned) PinnedBadgePill(compact = true)
                        if (isSelected) SelectionCheckBadge(compact = true)
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = folder.name,
                modifier = Modifier.padding(horizontal = 3.dp),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(5.dp))
            HorizontalDivider(thickness = 0.6.dp, color = aura.borderMuted)
            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "${folder.count} فيديو" else "${folder.count} clips",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = aura.accentCyan,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum"
                    )
                )
                if (folder.totalSize.isNotBlank()) {
                    Text(
                        text = folder.totalSize,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = aura.textSecondary,
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoAtelierCard(
    video: LocalDeviceVideo,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap? = null,
    savedProgress: VideoProgressInfo? = null,
    hideFileExtensions: Boolean = false,
    isNewVideo: Boolean = false,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    onPlay: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(18f).dp)
    val innerShape = RoundedCornerShape(resolvedCornerDp(12f).dp)
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(LuxuryBorderModifier(18f, isSelected, isPinned))
            .combinedClickable(onClick = onPlay, onLongClick = onLongPress)
            .padding(7.dp)
            .testTag("video_atelier_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.06f)
                    .clip(innerShape)
                    .border(0.7.dp, aura.borderMuted, innerShape)
            ) {
                VideoPosterContent(
                    video = video,
                    aspectRatio = 1.06f,
                    thumbnailImage = thumbnailImage
                )

                if (isPinned || isNewVideo) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isPinned) PinnedBadgePill(compact = true)
                        if (isNewVideo) NewVideoBadgePill(compact = true)
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (episodeInfo != null) {
                        LuxuryEpisodeThumbnailBadge(episodeInfo = episodeInfo, isArabic = isArabic, compact = true)
                    }
                    if (isSelected) SelectionCheckBadge(compact = true)
                }

                Surface(
                    color = Color(0xC9060912),
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = video.durationText,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (savedProgress != null && savedProgress.progress > 0.02f) {
                    LuxuryCardProgressRule(
                        progress = savedProgress.progress,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SmoothMarqueeTitleText(
                text = formatCleanTitle(video.title, hideFileExtensions),
                modifier = Modifier.padding(horizontal = 3.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            )

            Spacer(modifier = Modifier.height(5.dp))
            HorizontalDivider(thickness = 0.6.dp, color = aura.borderMuted)
            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = video.resolutionText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = aura.accentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    )
                )
                Text(
                    text = video.sizeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = aura.textSecondary,
                        fontSize = 9.5.sp,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }
    }
}

// ============================================================================
// 3. TIMELINE MODE — Executive Spine & Architectural Stream
// ============================================================================

@Composable
private fun TimelineSpineRail(
    isAccent: Boolean,
    isPinned: Boolean,
    isLast: Boolean
) {
    val aura = MaterialTheme.aura
    val nodeColor = when {
        isAccent -> aura.accentCyan
        isPinned -> aura.accentGold
        else -> aura.textSecondary.copy(alpha = 0.65f)
    }
    Column(
        modifier = Modifier
            .width(22.dp)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(22.dp)
                .background(aura.borderSubtle)
        )
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(nodeColor.copy(alpha = 0.22f))
                .border(1.8.dp, nodeColor, CircleShape)
        )
        if (!isLast) {
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(
                            listOf(nodeColor.copy(alpha = 0.45f), aura.borderSubtle)
                        )
                    )
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderTimelineRow(
    folder: VideoFolder,
    isArabic: Boolean,
    isLast: Boolean = false,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    coverFilePath: String? = null,
    leadThumbnailImage: ImageBitmap? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(16f).dp)
    val leadVideo = folder.videos.firstOrNull()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        TimelineSpineRail(isAccent = isSelected, isPinned = isPinned, isLast = isLast)
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
                .clip(shape)
                .then(LuxuryBorderModifier(16f, isSelected, isPinned))
                .combinedClickable(onClick = onClick, onLongClick = onLongPress)
                .testTag("folder_timeline_card_${folder.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    FolderCoverArtwork(
                        folder = folder,
                        coverFilePath = coverFilePath,
                        leadVideo = leadVideo,
                        leadThumbnailImage = leadThumbnailImage,
                        aspectRatio = 1.5f
                    )
                    if (isPinned) {
                        PinnedBadgePill(
                            compact = true,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(4.dp)
                        )
                    }
                    if (isSelected) {
                        SelectionCheckBadge(
                            compact = true,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = aura.surfaceSubtle,
                            shape = RoundedCornerShape(5.dp),
                            border = BorderStroke(0.7.dp, aura.accentCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isArabic) "${folder.count} مقطع" else "${folder.count} Videos",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = aura.accentCyan,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                        if (folder.totalSize.isNotBlank()) {
                            Text(
                                text = folder.totalSize,
                                color = aura.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = aura.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoTimelineRow(
    video: LocalDeviceVideo,
    isArabic: Boolean,
    isLast: Boolean = false,
    thumbnailImage: ImageBitmap? = null,
    savedProgress: VideoProgressInfo? = null,
    hideFileExtensions: Boolean = false,
    isNewVideo: Boolean = false,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    onPlay: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(16f).dp)
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }
    val hasProgress = savedProgress != null && savedProgress.progress > 0.02f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        TimelineSpineRail(isAccent = isSelected || hasProgress, isPinned = isPinned, isLast = isLast)
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
                .clip(shape)
                .then(LuxuryBorderModifier(16f, isSelected, isPinned))
                .combinedClickable(onClick = onPlay, onLongClick = onLongPress)
                .testTag("video_timeline_card_${video.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(102.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    VideoPosterContent(
                        video = video,
                        aspectRatio = 1.59f,
                        thumbnailImage = thumbnailImage
                    )
                    if (episodeInfo != null) {
                        LuxuryEpisodeThumbnailBadge(
                            episodeInfo = episodeInfo,
                            isArabic = isArabic,
                            compact = true,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(3.dp)
                        )
                    }
                    if (isSelected) {
                        SelectionCheckBadge(
                            compact = true,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                        )
                    }
                    Surface(
                        color = Color(0xCC060912),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = video.durationText,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (hasProgress && savedProgress != null) {
                        LuxuryCardProgressRule(
                            progress = savedProgress.progress,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    SmoothMarqueeTitleText(
                        text = formatCleanTitle(video.title, hideFileExtensions),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isPinned) PinnedBadgePill(compact = true)
                        if (isNewVideo) NewVideoBadgePill(compact = true)
                        Text(
                            text = "${video.resolutionText} · ${video.sizeText}",
                            color = aura.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (video.folderName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = video.folderName,
                            color = aura.accentCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 4. MONOLITH MODE — Ultra-Luxury Full-Bleed Architectural Glass Slab
// ============================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderMonolithCard(
    folder: VideoFolder,
    isArabic: Boolean,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    coverFilePath: String? = null,
    leadThumbnailImage: ImageBitmap? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(22f).dp)
    val leadVideo = folder.videos.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.38f)
            .clip(shape)
            .then(LuxuryBorderModifier(22f, isSelected, isPinned))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .testTag("folder_monolith_card_${folder.id}")
    ) {
        FolderCoverArtwork(
            folder = folder,
            coverFilePath = coverFilePath,
            leadVideo = leadVideo,
            leadThumbnailImage = leadThumbnailImage,
            aspectRatio = 1.38f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x40000000),
                            Color.Transparent,
                            Color(0xB804070E)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isPinned) PinnedBadgePill(compact = true)
        }

        if (isSelected) {
            SelectionCheckBadge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )
        }

        // Recessed Frosted Monolith Dock Plate
        Surface(
            color = Color(0xD90A0F1A),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.20f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(if (isArabic) "${folder.count} مقاطع" else "${folder.count} Videos")
                            if (folder.totalSize.isNotBlank()) {
                                append("  ·  ")
                                append(folder.totalSize)
                            }
                        },
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(aura.accentGold.copy(alpha = 0.22f))
                        .border(1.dp, aura.accentGold.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = aura.accentGold,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoMonolithCard(
    video: LocalDeviceVideo,
    isArabic: Boolean,
    thumbnailImage: ImageBitmap? = null,
    savedProgress: VideoProgressInfo? = null,
    hideFileExtensions: Boolean = false,
    isNewVideo: Boolean = false,
    isPinned: Boolean = false,
    isSelected: Boolean = false,
    onPlay: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val aura = MaterialTheme.aura
    val shape = RoundedCornerShape(resolvedCornerDp(22f).dp)
    val episodeInfo = remember(video.id, video.title, video.folderName, video.relativePath, video.uriString) {
        EpisodeParser.parseForVideo(video)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.38f)
            .clip(shape)
            .then(LuxuryBorderModifier(22f, isSelected, isPinned))
            .combinedClickable(onClick = onPlay, onLongClick = onLongPress)
            .testTag("video_monolith_card_${video.id}")
    ) {
        VideoPosterContent(
            video = video,
            aspectRatio = 1.38f,
            thumbnailImage = thumbnailImage
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x40000000),
                            Color.Transparent,
                            Color(0xB804070E)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isPinned) PinnedBadgePill(compact = true)
            if (isNewVideo) NewVideoBadgePill(compact = true)
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (episodeInfo != null) {
                LuxuryEpisodeThumbnailBadge(episodeInfo = episodeInfo, isArabic = isArabic, compact = true)
            }
            if (isSelected) SelectionCheckBadge(compact = true)
        }

        // Recessed Frosted Monolith Dock Plate
        Surface(
            color = Color(0xD90A0F1A),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.20f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SmoothMarqueeTitleText(
                            text = formatCleanTitle(video.title, hideFileExtensions),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${video.resolutionText}  ·  ${video.durationText}  ·  ${video.sizeText}",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(aura.accentCyan.copy(alpha = 0.22f))
                            .border(1.dp, aura.accentCyan.copy(alpha = 0.78f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (savedProgress != null && savedProgress.progress > 0.02f) {
                    LuxuryCardProgressRule(progress = savedProgress.progress)
                }
            }
        }
    }
}
