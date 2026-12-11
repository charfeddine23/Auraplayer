package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.VideoBookmarkGroup
import com.example.data.model.LocalDeviceVideo
import com.example.data.model.MediaItem
import com.example.data.preferences.VideoProgressInfo
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.aura
import com.example.ui.theme.glassContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySpaceWatchlistSheet(
    savedItems: List<MediaItem>,
    thumbMap: Map<String, Bitmap?>,
    isArabic: Boolean,
    onPlayMedia: (MediaItem) -> Unit,
    onRemoveSaved: (MediaItem) -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        contentColor = aura.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "قائمتي المحفوظة" else "Saved Watchlist",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Black,
                            color = aura.textPrimary
                        )
                    )
                    Text(
                        text = if (isArabic) "${savedItems.size} عنصر" else "${savedItems.size} saved titles",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textSecondary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            if (savedItems.isEmpty()) {
                WatchEditorialEmptyCard(
                    icon = Icons.Rounded.Bookmark,
                    title = if (isArabic) "قائمتك فارغة حالياً" else "Your Watchlist is empty",
                    subtitle = if (isArabic) {
                        "اضغط على زر الحفظ في المشغل لإضافة عناوينك المفضلة."
                    } else {
                        "Tap Save on any title to keep your favorites ready here."
                    },
                    isArabic = isArabic
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(savedItems, key = { it.id }) { item ->
                        val bmp = thumbMap[item.id]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = headerPalette.surfaceCard,
                                    fallbackBorder = BorderStroke(0.8.dp, headerPalette.cardBorder)
                                )
                                .clickable {
                                    onDismiss()
                                    onPlayMedia(item)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(88.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(aura.surfaceSubtle)
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            filterQuality = FilterQuality.High,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(
                                                id = if (item.posterRes != 0) item.posterRes else R.drawable.img_hero_poster
                                            ),
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) item.titleArabic ?: item.title else item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.qualityTag} • ${item.seasonsOrDuration}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textSecondary,
                                            fontSize = 11.5.sp
                                        ),
                                        maxLines = 1
                                    )
                                }

                                IconButton(
                                    onClick = { onRemoveSaved(item) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = if (isArabic) "إزالة من القائمة" else "Remove from Watchlist",
                                        tint = aura.accentCyan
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySpaceHistorySheet(
    history: List<VideoProgressInfo>,
    isArabic: Boolean,
    onResumeEntry: (VideoProgressInfo) -> Unit,
    onRemoveEntry: (VideoProgressInfo) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        contentColor = aura.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "سجل المشاهدة" else "Watch History",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Black,
                            color = aura.textPrimary
                        )
                    )
                    Text(
                        text = if (isArabic) "${history.size} سجل حديث" else "${history.size} recent entries",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textSecondary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (history.isNotEmpty()) {
                        TextButton(
                            onClick = onClearAll,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (isArabic) "مسح الكل" else "Clear all",
                                fontFamily = bodyFont,
                                color = aura.accentFlame,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = aura.textSecondary
                        )
                    }
                }
            }

            if (history.isEmpty()) {
                WatchEditorialEmptyCard(
                    icon = Icons.Rounded.History,
                    title = if (isArabic) "لا يوجد سجل مشاهدة بعد" else "No playback history yet",
                    subtitle = if (isArabic) {
                        "ستظهر آخر المقاطع التي شاهدتها هنا لسهولة الاستئناف."
                    } else {
                        "Your recently watched videos will appear here for quick resume."
                    },
                    isArabic = isArabic
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(history, key = { "${it.id}_${it.uriString ?: ""}" }) { entry ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = headerPalette.surfaceCard,
                                    fallbackBorder = BorderStroke(0.8.dp, headerPalette.cardBorder)
                                )
                                .clickable {
                                    onDismiss()
                                    onResumeEntry(entry)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(headerPalette.accentAmber.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = if (isArabic) "استئناف" else "Resume",
                                        tint = headerPalette.accentAmber
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = formatCleanTitle(entry.title, true),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    WatchEditorialProgressBar(
                                        progress = entry.progress
                                    )
                                    Text(
                                        text = "${entry.progressPercent}% • ${formatTimeMs(entry.positionMs)} / ${formatTimeMs(entry.durationMs)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = aura.textSecondary,
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }

                                IconButton(
                                    onClick = { onRemoveEntry(entry) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = if (isArabic) "حذف السجل" else "Remove entry",
                                        tint = aura.textTertiary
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySpaceOfflineMediaSheet(
    localVideos: List<LocalDeviceVideo>,
    bookmarkGroups: List<VideoBookmarkGroup>,
    isArabic: Boolean,
    onPlayLocalVideo: (LocalDeviceVideo) -> Unit,
    onPickLocalVideo: () -> Unit,
    onOpenWatchHub: () -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        contentColor = aura.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "الوسائط المحلية والمجموعات" else "Offline Media & Collections",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Black,
                            color = aura.textPrimary
                        )
                    )
                    Text(
                        text = if (isArabic) {
                            "${localVideos.size} فيديو • ${bookmarkGroups.size} مجموعات علامات"
                        } else {
                            "${localVideos.size} device videos • ${bookmarkGroups.size} bookmarked sets"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textSecondary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenWatchHub()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = aura.primaryCtaBg,
                        contentColor = aura.primaryCtaContent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "فتح مركز المشاهدة" else "Open Watch Hub",
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onPickLocalVideo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, headerPalette.cardBorder),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (isArabic) "اختيار ملف" else "Pick File",
                        fontFamily = bodyFont,
                        color = aura.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (localVideos.isEmpty() && bookmarkGroups.isEmpty()) {
                WatchEditorialEmptyCard(
                    icon = Icons.Rounded.VideoLibrary,
                    title = if (isArabic) "لا توجد ملفات محلية بعد" else "No offline media yet",
                    subtitle = if (isArabic) {
                        "استخدم زر اختيار ملف لإضافة فيديوهاتك أو افتح مركز المشاهدة لمنح الإذن."
                    } else {
                        "Tap Pick File to open a local video directly or visit Watch Hub to scan folders."
                    },
                    isArabic = isArabic
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(localVideos.take(12), key = { it.id }) { video ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = headerPalette.surfaceCard,
                                    fallbackBorder = BorderStroke(0.8.dp, headerPalette.cardBorder)
                                )
                                .clickable {
                                    onDismiss()
                                    onPlayLocalVideo(video)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(aura.surfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val bmp = video.bitmap
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = video.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = aura.accentEmerald
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formatCleanTitle(video.title, true),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${video.folderName} • ${video.durationText} • ${video.sizeText}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = aura.textSecondary,
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySpaceLikedVideosSheet(
    likedVideos: List<LocalDeviceVideo>,
    isArabic: Boolean,
    onPlayLocalVideo: (LocalDeviceVideo) -> Unit,
    onUnlikeVideo: (LocalDeviceVideo) -> Unit,
    onDismiss: () -> Unit
) {
    val aura = MaterialTheme.aura
    val headerPalette = rememberAuraUnifiedHeaderPalette()
    val bodyFont = if (isArabic) CairoFontFamily else PlusJakartaSansFontFamily
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = aura.dialogBg,
        contentColor = aura.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isArabic) "الفيديوهات المعجب بها" else "Liked Videos",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Black,
                            color = aura.textPrimary
                        )
                    )
                    Text(
                        text = if (isArabic) "${likedVideos.size} فيديو" else "${likedVideos.size} liked videos",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = bodyFont,
                            color = aura.textSecondary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = aura.textSecondary
                    )
                }
            }

            if (likedVideos.isEmpty()) {
                WatchEditorialEmptyCard(
                    icon = Icons.Rounded.ThumbUp,
                    title = if (isArabic) "لا توجد فيديوهات معجب بها بعد" else "No liked videos yet",
                    subtitle = if (isArabic) {
                        "اضغط على زر الإعجاب أثناء مشاهدة المقاطع القصيرة لتظهر هنا."
                    } else {
                        "Tap Like while watching Shorts to collect your favorites here."
                    },
                    isArabic = isArabic
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(likedVideos, key = { it.id }) { video ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = headerPalette.surfaceCard,
                                    fallbackBorder = BorderStroke(0.8.dp, headerPalette.cardBorder)
                                )
                                .clickable {
                                    onDismiss()
                                    onPlayLocalVideo(video)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(80.dp)
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(aura.surfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val bmp = video.bitmap
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = video.title,
                                            contentScale = ContentScale.Crop,
                                            filterQuality = FilterQuality.High,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = aura.accentCyan
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = formatCleanTitle(video.title, true),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = bodyFont,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${video.folderName} • ${video.durationText}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = aura.textSecondary,
                                            fontSize = 11.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                }

                                IconButton(
                                    onClick = { onUnlikeVideo(video) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ThumbUp,
                                        contentDescription = if (isArabic) "إزالة الإعجاب" else "Unlike",
                                        tint = aura.accentCyan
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
