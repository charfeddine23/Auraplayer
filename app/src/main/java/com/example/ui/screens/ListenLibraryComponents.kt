package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.QueueMusic
import com.example.data.model.LocalAudioTrack
import com.example.data.preferences.UserAudioPlaylist
import com.example.data.util.LocalMediaScanner
import com.example.ui.components.WatchEditorialMicroBadge
import com.example.ui.components.WatchEditorialSectionHeader
import com.example.ui.components.rememberAuraUnifiedHeaderPalette
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LiquidGlassBackdropSurface
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LocalAuraPowerSave
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun LibraryTopUtilityBar(
    isArabic: Boolean,
    trackCount: Int,
    minutesListened: Long,
    onHistoryClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val glassConfig = LocalLiquidGlassConfig.current
    val pillBorderBrush = Brush.linearGradient(
        colors = listOf(aura.borderBrushStart, aura.borderBrushEnd)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(aura.accentEmerald, aura.accentCyan))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Headphones,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = if (isArabic) "الصوتيات" else "Listen",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = aura.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabic) {
                        "$trackCount مقطع · $minutesListened د"
                    } else {
                        "$trackCount tracks · ${minutesListened}m"
                    },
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

        ListenFloatingGlassPillSurface(
            useBackdropCapture = true
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onHistoryClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listen_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = if (isArabic) "سجل الاستماع" else "Listening History",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listen_profile_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(aura.accentEmerald.copy(alpha = if (aura.isDark) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = if (isArabic) "استوديو الصوت" else "Audio Studio",
                            tint = aura.accentEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SoundwaveArcsEmblem(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = (h * 0.14f).coerceAtLeast(2.4f)

        val arcs = listOf(
            Triple(0.06f, 0.24f, 0.16f),
            Triple(0.14f, 0.50f, 0.13f),
            Triple(0.24f, 0.76f, 0.10f)
        )

        arcs.forEach { (insetFactor, yFactor, curveDepth) ->
            val startX = w * insetFactor
            val endX = w * (1f - insetFactor)
            val yBase = h * yFactor
            val path = Path().apply {
                moveTo(startX, yBase + h * curveDepth * 0.45f)
                quadraticBezierTo(
                    w * 0.5f,
                    yBase - h * curveDepth,
                    endX,
                    yBase + h * curveDepth * 0.45f
                )
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
internal fun ListeningExperienceCarousel(
    isArabic: Boolean,
    minutesListened: Long,
    totalPlays: Int,
    memberSince: String,
    topTrack: LocalAudioTrack,
    topTrackPlays: Int,
    libraryTrackCount: Int,
    onTopSongClick: () -> Unit,
    onStatsCardClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val glassConfig = LocalLiquidGlassConfig.current
    val cardRadiusDp = if (glassConfig.enabled) glassConfig.cornerRadiusDp else 14f
    val cardShape = RoundedCornerShape(cardRadiusDp.dp)
    val numberFmt = NumberFormat.getIntegerInstance(Locale.US)
    val minutesFormatted = numberFmt.format(minutesListened.coerceAtLeast(0L))
    val playsFormatted = numberFmt.format(totalPlays.coerceAtLeast(0))

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Card 1: Minutes Listened & Listener Badge
        item {
            Surface(
                shape = cardShape,
                color = if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard,
                border = if (glassConfig.enabled) null else BorderStroke(0.8.dp, headerPalette.cardBorder),
                modifier = Modifier
                    .width(296.dp)
                    .height(198.dp)
                    .clip(cardShape)
                    .liquidGlassSurface(
                        config = glassConfig,
                        cornerRadiusDp = cardRadiusDp,
                        accentColor = aura.ambientPrimary,
                        useBackdropCapture = false
                    )
                    .clickable(onClick = onStatsCardClick)
                    .testTag("listen_stats_minutes_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    aura.ambientPrimary.copy(
                                        alpha = when {
                                            glassConfig.enabled -> 0.24f
                                            aura.isDark -> 0.34f
                                            else -> 0.22f
                                        }
                                    ),
                                    if (glassConfig.enabled) Color.Transparent else aura.surfaceElevated,
                                    if (glassConfig.enabled) Color.Transparent else aura.surfaceCard
                                ),
                                start = Offset(120f, 0f),
                                end = Offset(720f, 520f)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = if (isArabic) "نبض الاستماع" else "AUDIO PULSE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SoundwaveArcsEmblem(
                                color = headerPalette.accentAmber,
                                modifier = Modifier.size(width = 34.dp, height = 26.dp)
                            )
                        }

                        Column {
                            Text(
                                text = minutesFormatted,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    letterSpacing = (-0.5).sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isArabic) "دقيقة استماع" else "MINUTES LISTENED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                WatchEditorialMicroBadge(
                                    text = if (isArabic) "استوديو الصوت" else "AUDIO STUDIO",
                                    isArabic = isArabic,
                                    accent = true
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isArabic) "$playsFormatted تشغيل" else "$playsFormatted plays",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textSecondary,
                                        fontSize = 11.5.sp,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isArabic) "المكتبة" else "LIBRARY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = bodyFont,
                                        color = aura.textTertiary,
                                        letterSpacing = if (isArabic) 0.sp else 0.8.sp,
                                        fontSize = 9.sp
                                    )
                                )
                                Text(
                                    text = memberSince,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 2: Top Song (peeking card from right)
        item {
            Surface(
                shape = cardShape,
                color = if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard,
                border = if (glassConfig.enabled) null else BorderStroke(0.8.dp, headerPalette.cardBorder),
                modifier = Modifier
                    .width(280.dp)
                    .height(198.dp)
                    .clip(cardShape)
                    .liquidGlassSurface(
                        config = glassConfig,
                        cornerRadiusDp = cardRadiusDp,
                        accentColor = aura.ambientSecondary,
                        useBackdropCapture = false
                    )
                    .clickable(onClick = onTopSongClick)
                    .testTag("listen_stats_top_song_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    aura.ambientSecondary.copy(
                                        alpha = when {
                                            glassConfig.enabled -> 0.24f
                                            aura.isDark -> 0.34f
                                            else -> 0.22f
                                        }
                                    ),
                                    if (glassConfig.enabled) Color.Transparent else aura.surfaceElevated,
                                    if (glassConfig.enabled) Color.Transparent else aura.surfaceCard
                                ),
                                start = Offset(80f, 0f),
                                end = Offset(720f, 520f)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "الأكثر استماعاً" else "TOP TRACK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                fontSize = 11.sp
                            )
                        )

                        Column {
                            Text(
                                text = topTrack.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    lineHeight = 26.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isArabic) "الأغنية الأكثر استماعاً" else "MOST PLAYED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            WatchEditorialMicroBadge(
                                text = if (isArabic) "$topTrackPlays تشغيل" else "$topTrackPlays PLAYS",
                                isArabic = isArabic,
                                accent = true
                            )
                            Text(
                                text = topTrack.artist,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Card 3: Library Summary Card
        item {
            Surface(
                shape = cardShape,
                color = if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard,
                border = if (glassConfig.enabled) null else BorderStroke(0.8.dp, headerPalette.cardBorder),
                modifier = Modifier
                    .width(248.dp)
                    .height(198.dp)
                    .clip(cardShape)
                    .liquidGlassSurface(
                        config = glassConfig,
                        cornerRadiusDp = cardRadiusDp,
                        accentColor = aura.accentCyan,
                        useBackdropCapture = false
                    )
                    .clickable(onClick = onStatsCardClick)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    aura.accentCyanSoft,
                                    if (glassConfig.enabled) Color.Transparent else aura.surfaceElevated,
                                    if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "مكتبة الصوت" else "YOUR AUDIO VAULT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                fontSize = 11.sp
                            )
                        )

                        Column {
                            Text(
                                text = libraryTrackCount.toString(),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    color = aura.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            Text(
                                text = if (isArabic) "مقطوعات متوفرة" else "TRACKS IN LIBRARY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = bodyFont,
                                    color = aura.textSecondary,
                                    letterSpacing = if (isArabic) 0.sp else 1.0.sp,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Text(
                            text = if (isArabic) "معادل الصوت والمؤقت متاحان" else "Spatial Audio & EQ Studio",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = bodyFont,
                                color = aura.textSecondary,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LibraryMenuSection(
    isArabic: Boolean,
    localMusicCount: Int,
    likedSongsCount: Int,
    onLocalMusicClick: () -> Unit,
    onLikedSongsClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val rowFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    Column(modifier = Modifier.fillMaxWidth()) {
        LibraryMenuRow(
            icon = Icons.Rounded.Folder,
            iconTint = aura.accentCyan,
            title = if (isArabic) "الموسيقى المحلية" else "Local Music",
            count = localMusicCount,
            isArabic = isArabic,
            onClick = onLocalMusicClick,
            testTag = "listen_menu_local_music"
        )
        HorizontalDivider(
            modifier = Modifier.padding(start = 62.dp, end = 20.dp),
            thickness = 0.6.dp,
            color = aura.borderMuted
        )
        LibraryMenuRow(
            icon = Icons.Rounded.Favorite,
            iconTint = aura.accentFlame,
            title = if (isArabic) "الأغاني المعجب بها" else "Liked Songs",
            count = likedSongsCount,
            isArabic = isArabic,
            onClick = onLikedSongsClick,
            testTag = "listen_menu_liked_songs"
        )
    }
}

@Composable
private fun LibraryMenuRow(
    icon: ImageVector,
    title: String,
    count: Int,
    isArabic: Boolean,
    onClick: () -> Unit,
    testTag: String,
    iconTint: Color = MaterialTheme.aura.textPrimary
) {
    val aura = MaterialTheme.aura
    val rowFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = if (aura.isDark) 0.14f else 0.10f))
                .border(0.8.dp, iconTint.copy(alpha = 0.36f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = rowFont,
                color = aura.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp
            ),
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            WatchEditorialMicroBadge(
                text = count.toString(),
                isArabic = isArabic,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = aura.textTertiary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
internal fun LibraryPlaylistsSection(
    isArabic: Boolean,
    playlists: List<UserAudioPlaylist>,
    onNewPlaylistClick: () -> Unit,
    onOpenUserPlaylist: (UserAudioPlaylist) -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val glassConfig = LocalLiquidGlassConfig.current
    val newPlaylistRadius = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(10f, 36f) else 12f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        WatchEditorialSectionHeader(
            title = if (isArabic) "قوائم التشغيل" else "Playlists",
            isArabic = isArabic,
            actionLabel = if (isArabic) "قائمة جديدة" else "New playlist",
            onActionClick = onNewPlaylistClick
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Card: '+' New Playlist
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(newPlaylistRadius.dp),
                    color = if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard,
                    border = if (glassConfig.enabled) {
                        null
                    } else {
                        BorderStroke(0.8.dp, headerPalette.cardBorder)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.96f)
                        .clip(RoundedCornerShape(newPlaylistRadius.dp))
                        .liquidGlassSurface(
                            config = glassConfig,
                            cornerRadiusDp = newPlaylistRadius,
                            useBackdropCapture = false
                        )
                        .clickable(onClick = onNewPlaylistClick)
                        .testTag("listen_new_playlist_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        aura.accentCyanSoft.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = if (isArabic) "إنشاء قائمة تشغيل" else "New playlist",
                            tint = headerPalette.accentAmber,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isArabic) "قائمة جديدة" else "New playlist",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = if (isArabic) "إنشاء قائمة مخصصة" else "Create a custom mix",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textTertiary,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        // User Created Playlists
        if (playlists.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
        }

        playlists.forEach { userPlaylist ->
            PlaylistSummaryRow(
                icon = Icons.Rounded.QueueMusic,
                iconTint = headerPalette.accentAmber,
                title = userPlaylist.name,
                subtitle = if (isArabic) {
                    "${userPlaylist.trackIds.size} مقطع"
                } else {
                    "${userPlaylist.trackIds.size} tracks"
                },
                isArabic = isArabic,
                onClick = { onOpenUserPlaylist(userPlaylist) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PlaylistSummaryRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val glassConfig = LocalLiquidGlassConfig.current
    val rowRadius = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(10f, 32f) else 12f
    Surface(
        shape = RoundedCornerShape(rowRadius.dp),
        color = if (glassConfig.enabled) Color.Transparent else headerPalette.surfaceCard,
        border = if (glassConfig.enabled) null else BorderStroke(0.8.dp, headerPalette.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(rowRadius.dp))
            .liquidGlassSurface(
                config = glassConfig,
                cornerRadiusDp = rowRadius,
                accentColor = iconTint,
                useBackdropCapture = false
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(aura.accentCyanSoft)
                    .border(0.8.dp, iconTint.copy(alpha = 0.30f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = bodyFont,
                        color = aura.textSecondary,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    )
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
}

@Composable
internal fun FloatingMiniPlayerCircleButton(
    track: LocalAudioTrack,
    isPlaying: Boolean,
    isArabic: Boolean,
    dockImpulseNonce: Int = 0,
    hasMultipleTracks: Boolean = false,
    onSwipeNext: () -> Unit = {},
    onSwipePrevious: () -> Unit = {},
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestHasMultipleTracks by rememberUpdatedState(hasMultipleTracks)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)

    var extractedBitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf(LocalMediaScanner.getCachedAudioCoverArt(track.audioUri, track.albumArtUri))
    }

    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        extractedBitmap = if (track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
            withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(
                    context = context,
                    audioUriStr = track.audioUri,
                    albumArtUriStr = track.albumArtUri
                )
            }
        } else {
            null
        }
    }

    val dockScale = remember { Animatable(1f) }
    val dockRipple = remember { Animatable(0f) }
    val swipeNudgeX = remember { Animatable(0f) }

    LaunchedEffect(dockImpulseNonce) {
        if (dockImpulseNonce > 0) {
            launch {
                dockScale.snapTo(1.24f)
                dockScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.52f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            launch {
                dockRipple.snapTo(0.01f)
                dockRipple.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 520,
                        easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                    )
                )
                dockRipple.snapTo(0f)
            }
        }
    }

    val powerSave = LocalAuraPowerSave.current
    val shouldAnimateDisc = isPlaying &&
        powerSave.isAppInForeground &&
        !powerSave.suppressAmbientAnimations &&
        !powerSave.isUltraBatterySaverActive
    val (discRotation, pulseScale) = if (shouldAnimateDisc) {
        val infiniteTransition = rememberInfiniteTransition(label = "mini_player_disc")
        val rot by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "disc_rotation"
        )
        val pulse by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "disc_pulse"
        )
        rot to pulse
    } else {
        0f to 1f
    }
    val actionLabel = if (isArabic) {
        "فتح مشغل الموسيقى الرئيسي: ${track.title}"
    } else {
        "Open full music player: ${track.title}"
    }

    Box(
        modifier = modifier
            .size(70.dp)
            .pointerInput(Unit) {
                val velocityTracker = VelocityTracker()
                val maxNudgePx = 36.dp.toPx()
                val thresholdPx = 22.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    velocityTracker.resetTracking()
                    var prevX = down.position.x
                    var prevY = down.position.y
                    velocityTracker.addPosition(down.uptimeMillis, down.position)
                    var isSwiping = false
                    var totalDx = 0f
                    var totalDy = 0f
                    val touchSlop = viewConfiguration.touchSlop
                    val pointerId = down.id

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (change.changedToUpIgnoreConsumed()) break
                        val dx = change.position.x - prevX
                        val dy = change.position.y - prevY
                        prevX = change.position.x
                        prevY = change.position.y
                        velocityTracker.addPosition(change.uptimeMillis, change.position)

                        if (!isSwiping) {
                            totalDx += dx
                            totalDy += dy
                            if (kotlin.math.abs(totalDx) > touchSlop && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                isSwiping = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (kotlin.math.abs(totalDy) > touchSlop) {
                                break
                            }
                        }
                        if (isSwiping) {
                            change.consume()
                            val nextX = (swipeNudgeX.value + dx).coerceIn(-maxNudgePx, maxNudgePx)
                            scope.launch { swipeNudgeX.snapTo(nextX) }
                        }
                    }

                    if (isSwiping) {
                        val vx = velocityTracker.calculateVelocity().x
                        val offset = swipeNudgeX.value
                        if (latestHasMultipleTracks) {
                            when {
                                offset < -thresholdPx || vx < -420f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    latestOnSwipeNext()
                                }
                                offset > thresholdPx || vx > 420f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    latestOnSwipePrevious()
                                }
                            }
                        }
                        scope.launch {
                            swipeNudgeX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.62f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }
                }
            }
            .graphicsLayer {
                translationX = swipeNudgeX.value
                scaleX = dockScale.value
                scaleY = dockScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                aura.accentCyan.copy(alpha = 0.36f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
        }

        val rippleProgress = dockRipple.value
        if (rippleProgress > 0.005f) {
            Canvas(modifier = Modifier.requiredSize(104.dp)) {
                val outerRadius = (31.dp.toPx()) + (21.dp.toPx() * rippleProgress)
                val fade = (1f - rippleProgress).coerceIn(0f, 1f)
                drawCircle(
                    color = aura.accentCyan.copy(alpha = fade * 0.72f),
                    radius = outerRadius,
                    style = Stroke(width = (3.dp.toPx() * fade).coerceAtLeast(0.8f))
                )
            }
        }

        val activeGlobalGlass = LocalLiquidGlassConfig.current
        val discGlassConfig = remember(activeGlobalGlass) {
            if (activeGlobalGlass.enabled) {
                activeGlobalGlass
            } else {
                LiquidGlassConfig(
                    enabled = true,
                    cornerRadiusDp = 34f,
                    blurIntensityDp = 14f,
                    refractionPx = 22f,
                    specularRim = 0.84f,
                    tintScrim = 0.16f,
                    accentGlow = 0.44f,
                    edgeFalloff = 0.34f,
                    lensZoom = 1.06f,
                    refractionCurve = 2.2f,
                    dispersion = 0.12f
                )
            }
        }

        val ringBrush = if (isPlaying) {
            Brush.sweepGradient(
                colors = listOf(
                    aura.accentCyan.copy(alpha = 0.90f),
                    Color.White.copy(alpha = 0.78f),
                    aura.accentViolet.copy(alpha = 0.85f),
                    aura.ambientTertiary.copy(alpha = 0.85f),
                    aura.accentCyan.copy(alpha = 0.90f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.65f),
                    aura.borderBrushStart,
                    aura.borderBrushEnd
                )
            )
        }

        LiquidGlassBackdropSurface(
            config = discGlassConfig,
            isCircle = true,
            accentColor = aura.accentCyan,
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .border(
                    width = if (isPlaying) 2.0.dp else 1.25.dp,
                    brush = ringBrush,
                    shape = CircleShape
                )
                .semantics { contentDescription = actionLabel }
                .clickable(
                    role = Role.Button,
                    onClickLabel = actionLabel,
                    onClick = onOpenFullPlayer
                )
                .testTag("listen_mini_player")
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Translucent spinning vinyl artwork
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                        .clip(CircleShape)
                        .graphicsLayer {
                            rotationZ = if (isPlaying) discRotation else 0f
                            alpha = 0.76f
                        }
                ) {
                    when {
                        extractedBitmap != null && !extractedBitmap!!.isRecycled -> {
                            Image(
                                bitmap = extractedBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        track.albumArtUri != null &&
                            !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                            AsyncImage(
                                model = track.albumArtUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        !track.isFromDevice -> {
                            Image(
                                painter = painterResource(id = track.albumCoverRes),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(aura.surfaceCard.copy(alpha = 0.55f))
                            )
                        }
                    }
                }

                // Crystal specular sheen & subtle vinyl grooves
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension * 0.5f
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.34f),
                                Color.Transparent,
                                aura.accentCyan.copy(alpha = 0.16f)
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        )
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.22f),
                        radius = radius * 0.72f,
                        style = Stroke(width = 0.75.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.16f),
                        radius = radius * 0.52f,
                        style = Stroke(width = 0.65.dp.toPx())
                    )
                }

                // Frosted glass center spindle hub
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.32f),
                                    Color.Black.copy(alpha = 0.34f)
                                )
                            )
                        )
                        .border(0.9.dp, Color.White.copy(alpha = 0.58f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = if (isPlaying) aura.accentCyan else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun FloatingMiniPlayerCapsuleBar(
    track: LocalAudioTrack,
    isPlaying: Boolean,
    isArabic: Boolean,
    progress: Float,
    hasMultipleTracks: Boolean = false,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSwipeNext: () -> Unit = onSkipNext,
    onSwipePrevious: () -> Unit = {},
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestHasMultipleTracks by rememberUpdatedState(hasMultipleTracks)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)

    var extractedBitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf(LocalMediaScanner.getCachedAudioCoverArt(track.audioUri, track.albumArtUri))
    }
    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        extractedBitmap = if (track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
            withContext(Dispatchers.IO) {
                LocalMediaScanner.extractAudioCoverArt(
                    context = context,
                    audioUriStr = track.audioUri,
                    albumArtUriStr = track.albumArtUri
                )
            }
        } else {
            null
        }
    }

    val swipeNudgeX = remember { Animatable(0f) }
    val glassConfig = LocalLiquidGlassConfig.current
    val capsuleRadiusDp = if (glassConfig.enabled) glassConfig.cornerRadiusDp.coerceIn(10f, 22f) else 14f
    val capsuleShape = RoundedCornerShape(capsuleRadiusDp.dp)
    val cardColor = when {
        glassConfig.enabled -> Color.Transparent
        aura.isDark -> aura.surfaceElevated
        else -> aura.surfaceCard
    }
    val borderColor = aura.borderSubtle
    val actionLabel = if (isArabic) {
        "فتح مشغل الموسيقى الرئيسي: ${track.title}"
    } else {
        "Open full music player: ${track.title}"
    }

    val capsuleGesturesModifier = modifier
        .fillMaxWidth()
        .height(62.dp)
        .pointerInput(Unit) {
            val velocityTracker = VelocityTracker()
            val maxNudgePx = 56.dp.toPx()
            val thresholdPx = 36.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                velocityTracker.resetTracking()
                var prevX = down.position.x
                var prevY = down.position.y
                velocityTracker.addPosition(down.uptimeMillis, down.position)
                var isSwiping = false
                var totalDx = 0f
                var totalDy = 0f
                val touchSlop = viewConfiguration.touchSlop
                val pointerId = down.id

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (change.changedToUpIgnoreConsumed()) break
                    val dx = change.position.x - prevX
                    val dy = change.position.y - prevY
                    prevX = change.position.x
                    prevY = change.position.y
                    velocityTracker.addPosition(change.uptimeMillis, change.position)

                    if (!isSwiping) {
                        totalDx += dx
                        totalDy += dy
                        if (kotlin.math.abs(totalDx) > touchSlop && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                            isSwiping = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (kotlin.math.abs(totalDy) > touchSlop) {
                            break
                        }
                    }
                    if (isSwiping) {
                        change.consume()
                        val nextX = (swipeNudgeX.value + dx).coerceIn(-maxNudgePx, maxNudgePx)
                        scope.launch { swipeNudgeX.snapTo(nextX) }
                    }
                }

                if (isSwiping) {
                    val vx = velocityTracker.calculateVelocity().x
                    val offset = swipeNudgeX.value
                    if (latestHasMultipleTracks) {
                        when {
                            offset < -thresholdPx || vx < -460f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnSwipeNext()
                            }
                            offset > thresholdPx || vx > 460f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestOnSwipePrevious()
                            }
                        }
                    }
                    scope.launch {
                        swipeNudgeX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.68f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            }
        }
        .graphicsLayer {
            translationX = swipeNudgeX.value
        }
        .clip(capsuleShape)
        .semantics { contentDescription = actionLabel }
        .clickable(
            role = Role.Button,
            onClickLabel = actionLabel,
            onClick = onOpenFullPlayer
        )
        .testTag("listen_mini_player_capsule")

    if (glassConfig.enabled) {
        LiquidGlassBackdropSurface(
            config = glassConfig,
            cornerRadiusDp = capsuleRadiusDp,
            minOpacity = 0.95f,
            modifier = capsuleGesturesModifier
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(aura.surfaceCard)
                    ) {
                        when {
                            extractedBitmap != null && !extractedBitmap!!.isRecycled -> {
                                Image(
                                    bitmap = extractedBitmap!!.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            track.albumArtUri != null &&
                                !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                                AsyncImage(
                                    model = track.albumArtUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            !track.isFromDevice -> {
                                Image(
                                    painter = painterResource(id = track.albumCoverRes),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = aura.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val miniFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = miniFont,
                                color = aura.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = miniFont,
                                color = aura.textSecondary,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_capsule_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) {
                                if (isArabic) "إيقاف مؤقت" else "Pause"
                            } else {
                                if (isArabic) "تشغيل" else "Play"
                            },
                            tint = aura.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipNext()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_capsule_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastForward,
                            contentDescription = if (isArabic) "الأغنية التالية" else "Next track",
                            tint = aura.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(aura.accentCyan, aura.accentViolet)
                                )
                            )
                    )
                }
            }
        }
        return
    }

    Surface(
        shape = capsuleShape,
        color = cardColor,
        border = BorderStroke(0.9.dp, borderColor),
        shadowElevation = 14.dp,
        modifier = capsuleGesturesModifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(aura.surfaceCard)
                ) {
                    when {
                        extractedBitmap != null && !extractedBitmap!!.isRecycled -> {
                            Image(
                                bitmap = extractedBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        track.albumArtUri != null &&
                            !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                            AsyncImage(
                                model = track.albumArtUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        !track.isFromDevice -> {
                            Image(
                                painter = painterResource(id = track.albumCoverRes),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = aura.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.textSecondary,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePlayPause()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_capsule_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) {
                            if (isArabic) "إيقاف مؤقت" else "Pause"
                        } else {
                            if (isArabic) "تشغيل" else "Play"
                        },
                        tint = aura.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipNext()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_capsule_next")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = if (isArabic) "الأغنية التالية" else "Next track",
                        tint = aura.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Subtle playback progress line along the bottom edge of the capsule
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(aura.accentCyan, aura.accentViolet)
                            )
                        )
                )
            }
        }
    }
}
