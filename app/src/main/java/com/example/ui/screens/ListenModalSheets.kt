package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LocalAudioTrack
import com.example.data.preferences.UserAudioPlaylist
import com.example.data.util.LocalMediaScanner
import com.example.media.TrackLyricsResult
import com.example.ui.theme.aura
import com.example.ui.theme.GlassAlertDialog
import com.example.ui.theme.GlassModalBottomSheet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.glassContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

internal enum class LibraryCollectionSheetType {
    HISTORY,
    FAVORITES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryTrackCollectionSheet(
    type: LibraryCollectionSheetType,
    isArabic: Boolean,
    tracks: List<LocalAudioTrack>,
    currentTrackId: String,
    isPlaying: Boolean,
    downloadedIds: Set<String>,
    onDismiss: () -> Unit,
    onPlayTrack: (LocalAudioTrack) -> Unit,
    onToggleDownload: (LocalAudioTrack) -> Unit
) {
    val aura = MaterialTheme.aura
    val sheetBg = aura.dialogBg
    val title = when (type) {
        LibraryCollectionSheetType.HISTORY -> if (isArabic) "سجل الاستماع" else "Listening History"
        LibraryCollectionSheetType.FAVORITES -> if (isArabic) "الأغاني المعجب بها" else "Liked Songs"
    }

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = sheetBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isArabic) "${tracks.size} مقاطع" else "${tracks.size} tracks",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.textSecondary
                        )
                    )
                }

            }

            Spacer(modifier = Modifier.height(14.dp))

            if (tracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassContainer(
                            defaultRadiusDp = 16f,
                            fallbackBg = aura.surfaceSubtle
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = aura.textSecondary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (type) {
                                LibraryCollectionSheetType.HISTORY -> if (isArabic) "لم تستمع لأي مقطع بعد" else "Your listening history will appear here"
                                LibraryCollectionSheetType.FAVORITES -> if (isArabic) "لم تعجب بأي أغنية بعد" else "No liked songs yet"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = aura.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks, key = { idx, t -> "${t.id}_$idx" }) { _, track ->
                        val isCurrent = track.id == currentTrackId
                        val isSaved = downloadedIds.contains(track.id)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 14f,
                                    fallbackBg = if (isCurrent) aura.surfaceElevated else aura.surfaceCard,
                                    fallbackBorder = BorderStroke(
                                        if (isCurrent) 1.3.dp else 0.8.dp,
                                        if (isCurrent) aura.accentCyan else aura.borderSubtle
                                    ),
                                    tintColor = null,
                                    accentColor = if (isCurrent) aura.accentCyan else null
                                )
                                .clickable { onPlayTrack(track) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(aura.surfaceSubtle)
                                ) {
                                    if (track.albumArtUri != null) {
                                        AsyncImage(
                                            model = track.albumArtUri,
                                            contentDescription = track.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = track.albumCoverRes),
                                            contentDescription = track.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isCurrent) aura.accentCyan else aura.textPrimary,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} · ${track.durationSeconds / 60}:${String.format(Locale.US, "%02d", track.durationSeconds % 60)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = aura.textSecondary,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleDownload(track) }) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.DownloadDone else Icons.Default.PlaylistAdd,
                                        contentDescription = if (isSaved) "Saved" else "Save",
                                        tint = if (isSaved) aura.accentEmerald else aura.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (isCurrent && isPlaying) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = "Playing",
                                        tint = aura.accentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryProfileAndStudioSheet(
    isArabic: Boolean,
    minutesListened: Long,
    totalPlays: Int,
    memberSince: String,
    playlistsCount: Int,
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenFiles: () -> Unit,
    onScanDeviceMusic: () -> Unit
) {
    val aura = MaterialTheme.aura
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (isArabic) "استوديو الصوت" else "Audio Studio",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isArabic) {
                    "$minutesListened دقيقة استماع · $totalPlays تشغيل · $playlistsCount قائمة"
                } else {
                    "$minutesListened min listened · $totalPlays plays · $playlistsCount playlists"
                },
                style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))

            StudioActionTile(
                icon = Icons.Default.Tune,
                title = if (isArabic) "معادل الصوت والصوت المحيطي" else "Equalizer & Spatial Audio",
                subtitle = if (isArabic) "ضبط الترددات وتضخيم البيس" else "5-band EQ, Bass Boost & 3D Surround",
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StudioActionTile(
                icon = Icons.Default.Timer,
                title = if (isArabic) "مؤقت النوم الذكي" else "Smart Sleep Timer",
                subtitle = if (isArabic) "إيقاف تلقائي مع خفض الصوت تدريجياً" else "Auto fade-out playback timer",
                onClick = {
                    onDismiss()
                    onOpenSleepTimer()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StudioActionTile(
                icon = Icons.Default.FolderOpen,
                title = if (isArabic) "استيراد ملفات صوتية من الهاتف" else "Import Audio Files from Storage",
                subtitle = if (isArabic) "اختر MP3 / M4A / FLAC مباشرة" else "Pick MP3, M4A, FLAC or WAV tracks",
                onClick = {
                    onDismiss()
                    onOpenFiles()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StudioActionTile(
                icon = Icons.Default.Refresh,
                title = if (isArabic) "فحص تخزين الجهاز" else "Scan Device Music Library",
                subtitle = if (isArabic) "تحديث قائمة الملفات الصوتية المحلية" else "Refresh MediaStore audio tracks",
                onClick = {
                    onDismiss()
                    onScanDeviceMusic()
                }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StudioActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassContainer(
                defaultRadiusDp = 14f,
                fallbackBg = aura.surfaceCard,
                fallbackBorder = BorderStroke(0.7.dp, aura.borderSubtle)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = aura.accentCyan,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = aura.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = aura.textSecondary,
                        fontSize = 12.sp
                    )
                )
            }
        }
    }
}

@Composable
internal fun CreateAudioPlaylistDialog(
    isArabic: Boolean,
    availableTracks: List<LocalAudioTrack>,
    initialSelectedTrackId: String? = null,
    initialSelectedTrackIds: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onCreate: (name: String, selectedTrackIds: List<String>) -> Unit
) {
    val aura = MaterialTheme.aura
    var name by remember { mutableStateOf("") }
    val selectedIds = remember(initialSelectedTrackId, initialSelectedTrackIds) {
        mutableStateListOf<String>().apply {
            if (!initialSelectedTrackId.isNullOrBlank()) {
                add(initialSelectedTrackId)
            }
            initialSelectedTrackIds.forEach { id ->
                if (id.isNotBlank() && id !in this) add(id)
            }
        }
    }

    GlassAlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        title = {
            Text(
                text = if (isArabic) "إنشاء قائمة تشغيل جديدة" else "New Playlist",
                color = aura.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isArabic) "اسم القائمة (مثلاً: سهرة)" else "Playlist name",
                            color = aura.textTertiary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = aura.textPrimary,
                        unfocusedTextColor = aura.textPrimary,
                        focusedBorderColor = aura.accentCyan,
                        unfocusedBorderColor = aura.borderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isArabic) "اختر المقاطع:" else "Select tracks:",
                    style = MaterialTheme.typography.labelMedium.copy(color = aura.textSecondary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    itemsIndexed(availableTracks) { _, track ->
                        val checked = selectedIds.contains(track.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (checked) selectedIds.remove(track.id) else selectedIds.add(track.id)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (checked) aura.accentCyan else aura.textTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = track.title,
                                color = aura.textPrimary,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim().ifBlank {
                        if (isArabic) "قائمتي" else "My Playlist"
                    }
                    onCreate(trimmed, selectedIds.toList())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.primaryCtaBg,
                    contentColor = aura.primaryCtaContent
                )
            ) {
                Text(
                    text = if (isArabic) "إنشاء" else "Create",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    color = aura.textSecondary
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UserPlaylistDetailSheet(
    playlist: UserAudioPlaylist,
    tracks: List<LocalAudioTrack>,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onPlayTrack: (LocalAudioTrack) -> Unit,
    onDeletePlaylist: () -> Unit
) {
    val aura = MaterialTheme.aura
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isArabic) "${tracks.size} مقاطع" else "${tracks.size} tracks",
                        style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary)
                    )
                }
                IconButton(onClick = onDeletePlaylist) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = if (isArabic) "حذف القائمة" else "Delete playlist",
                        tint = aura.accentDanger
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (tracks.isEmpty()) {
                Text(
                    text = if (isArabic) "القائمة فارغة حالياً." else "No tracks in this playlist yet.",
                    color = aura.textSecondary,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks) { _, track ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = aura.surfaceCard,
                                    fallbackBorder = BorderStroke(0.6.dp, aura.borderSubtle)
                                )
                                .clickable { onPlayTrack(track) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = aura.accentCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        color = aura.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artist,
                                        color = aura.textSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayQueueBottomSheet(
    isArabic: Boolean,
    playlist: List<LocalAudioTrack>,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    onDismiss: () -> Unit,
    onSelectTrackIndex: (Int) -> Unit
) {
    val aura = MaterialTheme.aura
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (isArabic) "قائمة الانتظار (${playlist.size} أغانٍ)" else "Play Queue (${playlist.size} tracks)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = aura.textPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
            ) {
                itemsIndexed(playlist) { index, track ->
                    val isCurrent = index == currentTrackIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .glassContainer(
                                defaultRadiusDp = 12f,
                                fallbackBg = if (isCurrent) aura.surfaceElevated else aura.surfaceSubtle,
                                fallbackBorder = BorderStroke(
                                    if (isCurrent) 1.3.dp else 1.dp,
                                    if (isCurrent) aura.accentCyan else aura.borderMuted
                                ),
                                tintColor = null,
                                accentColor = if (isCurrent) aura.accentCyan else null
                            )
                            .clickable { onSelectTrackIndex(index) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCurrent && isPlaying) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (isCurrent) aura.accentCyan else aura.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isCurrent) aura.accentCyan else aura.textPrimary,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.artist} • ${track.durationSeconds / 60}:${String.format(Locale.US, "%02d", track.durationSeconds % 60)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = aura.textSecondary,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LyricsSearchBottomSheet(
    isArabic: Boolean,
    track: LocalAudioTrack,
    initialQuery: String,
    onDismiss: () -> Unit,
    onSearchOnline: suspend (String) -> List<TrackLyricsResult>,
    onRetryAutoSearch: () -> Unit,
    onApplyResult: (TrackLyricsResult) -> Unit
) {
    val aura = MaterialTheme.aura
    val scope = rememberCoroutineScope()
    var query by remember(track.id) { mutableStateOf(initialQuery) }
    var isLoading by remember(track.id) { mutableStateOf(true) }
    var results by remember(track.id) { mutableStateOf<List<TrackLyricsResult>>(emptyList()) }
    var hasSearchedOnce by remember(track.id) { mutableStateOf(false) }

    fun executeSearch(searchText: String) {
        val trimmed = searchText.trim()
        if (trimmed.isBlank()) return
        scope.launch {
            isLoading = true
            results = onSearchOnline(trimmed)
            hasSearchedOnce = true
            isLoading = false
        }
    }

    LaunchedEffect(track.id) {
        if (query.isNotBlank()) {
            executeSearch(query)
        } else {
            isLoading = false
        }
    }

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "محرك البحث التلقائي عن الكلمات" else "Automatic Lyrics Search Engine",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isArabic) "بحث فوري عن كلمات متزامنة عبر LRCLIB" else "Instant synced & plain lyrics powered by LRCLIB",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.textSecondary,
                            fontSize = 11.5.sp
                        )
                    )
                }
                TextButton(
                    onClick = {
                        onRetryAutoSearch()
                        onDismiss()
                    }
                ) {
                    Text(
                        text = if (isArabic) "تلقائي" else "Auto Match",
                        color = aura.accentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isArabic) "اسم الأغنية أو الفنان..." else "Song title or artist...",
                            color = aura.textTertiary
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { executeSearch(query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = aura.textPrimary,
                        unfocusedTextColor = aura.textPrimary,
                        focusedBorderColor = aura.accentCyan,
                        unfocusedBorderColor = aura.borderSubtle
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { executeSearch(query) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = aura.accentCyan,
                        contentColor = aura.primaryCtaContent
                    ),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = if (isArabic) "بحث" else "Search"
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = aura.accentCyan, strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isArabic) "جاري البحث عن كلمات الأغنية..." else "Searching lyrics catalog...",
                                color = aura.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                results.isEmpty() && hasSearchedOnce -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassContainer(
                                defaultRadiusDp = 14f,
                                fallbackBg = aura.surfaceSubtle
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = aura.textSecondary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isArabic) "لا توجد نتائج مطابقة. جرّب كتابة اسم الأغنية فقط." else "No matching lyrics found. Try simplifying the song title.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = aura.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(results) { _, item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassContainer(
                                        defaultRadiusDp = 14f,
                                        fallbackBg = aura.surfaceCard,
                                        fallbackBorder = BorderStroke(0.8.dp, aura.borderSubtle)
                                    )
                                    .clickable {
                                        onApplyResult(item)
                                        onDismiss()
                                    }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.matchedTitle ?: track.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = aura.textPrimary,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val durLabel = item.durationSec?.let { d ->
                                                " · ${d / 60}:${String.format(Locale.US, "%02d", d % 60)}"
                                            } ?: ""
                                            Text(
                                                text = "${item.matchedArtist ?: track.artist}$durLabel",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = aura.textSecondary,
                                                    fontSize = 11.5.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier.glassContainer(
                                                defaultRadiusDp = 8f,
                                                fallbackBg = if (item.isTimeSynced) aura.surfaceElevated else aura.surfaceSubtle,
                                                fallbackBorder = BorderStroke(
                                                    1.dp,
                                                    if (item.isTimeSynced) aura.accentCyan else aura.borderMuted
                                                ),
                                                tintColor = null,
                                                accentColor = if (item.isTimeSynced) aura.accentCyan else null
                                            )
                                        ) {
                                            Text(
                                                text = if (item.isTimeSynced) {
                                                    if (isArabic) "متزامنة" else "SYNCED"
                                                } else {
                                                    if (isArabic) "نصية" else "PLAIN"
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (item.isTimeSynced) aura.accentCyan else aura.textSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                    val preview = item.plainLines.take(2).joinToString(" / ")
                                    if (preview.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = preview,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = aura.textTertiary,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SongOptionsBottomSheet(
    isArabic: Boolean,
    track: LocalAudioTrack,
    isDownloaded: Boolean,
    onDismiss: () -> Unit,
    onScanDeviceMusic: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLyricsSearch: () -> Unit,
    onEditMetadata: () -> Unit,
    onDownloadHdCover: () -> Unit,
    onToggleDownload: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onPlayNext: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    var sheetCoverBitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf<Bitmap?>(null)
    }
    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        sheetCoverBitmap = if (track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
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

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = aura.surfaceSubtle
                ) {
                    when {
                        sheetCoverBitmap != null && !sheetCoverBitmap!!.isRecycled -> {
                            Image(
                                bitmap = sheetCoverBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop
                            )
                        }
                        track.albumArtUri != null && !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                            AsyncImage(
                                model = track.albumArtUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = track.albumCoverRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = aura.textPrimary,
                            fontSize = 15.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.accentCyan,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(aura.borderSubtle)
            )
            Spacer(modifier = Modifier.height(8.dp))

            MusicOptionItem(
                icon = Icons.Default.Edit,
                title = if (isArabic) "تعديل معلومات الأغنية" else "Edit song info",
                onClick = {
                    onDismiss()
                    onEditMetadata()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.ImageSearch,
                title = if (isArabic) "تحميل غلاف الأغنية بأعلى دقة" else "Download Ultra-HD Song Cover",
                onClick = {
                    onDismiss()
                    onDownloadHdCover()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.Search,
                title = if (isArabic) "البحث عن كلمات الأغنية (تلقائي / يدوي)" else "Search song lyrics",
                onClick = {
                    onDismiss()
                    onOpenLyricsSearch()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.Tune,
                title = if (isArabic) "معادل الصوت والصوت المحيطي (EQ)" else "Equalizer & Spatial Audio",
                onClick = {
                    onDismiss()
                    onOpenEqualizer()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.Timer,
                title = if (isArabic) "مؤقت النوم الذكي" else "Sleep timer",
                onClick = {
                    onDismiss()
                    onOpenSleepTimer()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.FolderOpen,
                title = if (isArabic) "فتح ملفات صوتية من الجهاز" else "Open audio files",
                onClick = {
                    onDismiss()
                    onOpenFiles()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.Refresh,
                title = if (isArabic) "مسح والبحث عن كل موسيقى الهاتف" else "Scan all device music",
                onClick = {
                    onDismiss()
                    onScanDeviceMusic()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.PlaylistAdd,
                title = if (isArabic) "إضافة إلى قائمة التشغيل" else "Add to playlist",
                onClick = {
                    onDismiss()
                    onAddToPlaylistClick()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.PlayArrow,
                title = if (isArabic) "تشغيل التالي" else "Play next",
                onClick = {
                    onDismiss()
                    onPlayNext()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.DownloadDone,
                title = if (isDownloaded) {
                    if (isArabic) "محفوظة في التنزيلات" else "Saved to Downloads"
                } else {
                    if (isArabic) "حفظ في التنزيلات" else "Save to Downloads"
                },
                onClick = {
                    onDismiss()
                    onToggleDownload()
                }
            )
            MusicOptionItem(
                icon = Icons.Default.LibraryMusic,
                title = if (isArabic) "الألبوم: ${track.album}" else "Album: ${track.album}",
                onClick = {
                    onDismiss()
                    onShowMessage(if (isArabic) "الألبوم: ${track.album}" else "Album: ${track.album}")
                }
            )
            MusicOptionItem(
                icon = Icons.Default.Info,
                title = if (isArabic) "معلومات الأغنية" else "Song info",
                onClick = {
                    onDismiss()
                    onShowMessage("Duration: ${track.durationSeconds}s • 320 kbps")
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SleepTimerBottomSheet(
    isArabic: Boolean,
    sleepTimerMinutes: Int,
    sleepTimerRemainingSeconds: Int,
    onDismiss: () -> Unit,
    onSelectMinutes: (Int, String) -> Unit
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "مؤقت النوم الذكي" else "Smart Sleep Timer",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = aura.textPrimary
                    )
                )
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = aura.accentGold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isArabic) "يتلاشى الصوت تدريجياً ليتوقف التشغيل بسلاسة أثناء النوم" else "Audio gently fades out and stops playback automatically",
                style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary, fontSize = 12.sp)
            )
            Spacer(modifier = Modifier.height(18.dp))

            val timerOptions = listOf(
                Pair(15, if (isArabic) "15 دقيقة" else "15 minutes"),
                Pair(30, if (isArabic) "30 دقيقة" else "30 minutes"),
                Pair(60, if (isArabic) "60 دقيقة (ساعة واحدة)" else "60 minutes (1 hour)"),
                Pair(-1, if (isArabic) "نهاية المقطع الحالي" else "End of current track"),
                Pair(0, if (isArabic) "إلغاء المؤقت (إيقاف)" else "Turn off timer")
            )

            timerOptions.forEach { (minutes, label) ->
                val isSelected = (minutes == sleepTimerMinutes && (minutes != 0 || sleepTimerRemainingSeconds == 0))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .glassContainer(
                            defaultRadiusDp = 12f,
                            fallbackBg = if (isSelected) aura.surfaceElevated else aura.surfaceSubtle,
                            fallbackBorder = BorderStroke(1.25.dp, if (isSelected) aura.accentGold else aura.borderMuted),
                            tintColor = null,
                            accentColor = if (isSelected) aura.accentGold else null
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectMinutes(minutes, label)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isSelected) aura.accentGold else aura.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = aura.accentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EqualizerBottomSheet(
    isArabic: Boolean,
    selectedPreset: String,
    eqBands: MutableList<Float>,
    isSpatialAudioEnabled: Boolean,
    bassBoostPercent: Int,
    isCrossfadeEnabled: Boolean,
    crossfadeDurationSeconds: Int,
    onDismiss: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleSpatialAudio: (Boolean) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onToggleCrossfade: (Boolean) -> Unit,
    onCrossfadeDurationChange: (Int) -> Unit
) {
    val aura = MaterialTheme.aura
    val haptic = LocalHapticFeedback.current
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "معادل الصوت والصوت المحيطي" else "Equalizer & Spatial Audio",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = aura.textPrimary
                    )
                )
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = aura.accentCyan,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isArabic) "الملفات الصوتية الجاهزة" else "AUDIO PROFILES",
                style = MaterialTheme.typography.labelSmall.copy(color = aura.accentCyan, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf("Bass Boost", "Vocal", "Flat", "Electronic")
                presets.forEach { preset ->
                    val isSelected = selectedPreset == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .glassContainer(
                                defaultRadiusDp = 10f,
                                fallbackBg = if (isSelected) aura.surfaceElevated else aura.surfaceSubtle,
                                fallbackBorder = BorderStroke(1.25.dp, if (isSelected) aura.accentCyan else aura.borderMuted),
                                tintColor = null,
                                accentColor = if (isSelected) aura.accentCyan else null
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(preset)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset,
                            modifier = Modifier.padding(vertical = 7.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) aura.accentCyan else aura.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val bandFrequencies = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
            Text(
                text = if (isArabic) "نطاقات التردد (5 Bands)" else "FREQUENCY BANDS (5 BANDS)",
                style = MaterialTheme.typography.labelSmall.copy(color = aura.accentCyan, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            bandFrequencies.forEachIndexed { index, freq ->
                val value = eqBands.getOrElse(index) { 0f }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = freq,
                        modifier = Modifier.width(62.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                    Slider(
                        value = value,
                        valueRange = -12f..12f,
                        onValueChange = { newVal ->
                            eqBands[index] = newVal
                            onSelectPreset("Custom")
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = aura.accentCyan,
                            activeTrackColor = aura.accentCyan,
                            inactiveTrackColor = aura.progressTrack
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${if (value >= 0) "+" else ""}${value.toInt()}dB",
                        modifier = Modifier.width(44.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (value != 0f) aura.accentCyan else aura.textSecondary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "الصوت المحيطي المكاني (Spatial 3D Audio)" else "Spatial 3D Audio & Surround",
                        style = MaterialTheme.typography.bodyMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isArabic) "محاكاة مسرح صوتي سينمائي 360° غامر" else "Virtual 360° immersive binaural acoustic room",
                        style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary, fontSize = 11.sp)
                    )
                }
                Switch(
                    checked = isSpatialAudioEnabled,
                    onCheckedChange = onToggleSpatialAudio,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = aura.accentCyan
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "مضخم البيس (Bass Boost)" else "Bass Boost Strength",
                    style = MaterialTheme.typography.bodyMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "$bassBoostPercent%",
                    style = MaterialTheme.typography.labelSmall.copy(color = aura.accentCyan, fontWeight = FontWeight.Bold)
                )
            }
            Slider(
                value = bassBoostPercent.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { onBassBoostChange(it.toInt()) },
                colors = SliderDefaults.colors(
                    thumbColor = aura.accentCyan,
                    activeTrackColor = aura.accentCyan,
                    inactiveTrackColor = aura.progressTrack
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.7.dp, color = aura.borderMuted)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = if (isArabic) "التلاشي المتداخل (Crossfade)" else "Crossfade Playback",
                        style = MaterialTheme.typography.bodyMedium.copy(color = aura.textPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isArabic) "دمج نهاية الأغنية تدريجياً مع بداية الأغنية التالية" else "Smoothly blend the end of a song into the next",
                        style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary, fontSize = 11.sp)
                    )
                }
                Switch(
                    checked = isCrossfadeEnabled,
                    onCheckedChange = { enabled ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleCrossfade(enabled)
                    },
                    modifier = Modifier.testTag("player_crossfade_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = aura.accentCyan
                    )
                )
            }

            AnimatedVisibility(visible = isCrossfadeEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "مدة التلاشي المتداخل" else "Crossfade duration",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = aura.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Box(
                            modifier = Modifier.glassContainer(
                                defaultRadiusDp = 8f,
                                fallbackBg = aura.surfaceElevated,
                                fallbackBorder = BorderStroke(1.1.dp, aura.accentCyan),
                                tintColor = null,
                                accentColor = aura.accentCyan
                            )
                        ) {
                            Text(
                                text = if (isArabic) "$crossfadeDurationSeconds ثانية" else "${crossfadeDurationSeconds}s",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = aura.accentCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    Slider(
                        value = crossfadeDurationSeconds.coerceIn(1, 12).toFloat(),
                        valueRange = 1f..12f,
                        steps = 10,
                        onValueChange = { value ->
                            val rounded = value.roundToInt().coerceIn(1, 12)
                            if (rounded != crossfadeDurationSeconds) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCrossfadeDurationChange(rounded)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = aura.accentCyan,
                            activeTrackColor = aura.accentCyan,
                            inactiveTrackColor = aura.progressTrack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_crossfade_duration_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "1 ث" else "1s",
                            style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
                        )
                        Text(
                            text = if (isArabic) "6 ث" else "6s",
                            style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
                        )
                        Text(
                            text = if (isArabic) "12 ث" else "12s",
                            style = MaterialTheme.typography.labelSmall.copy(color = aura.textSecondary, fontSize = 10.sp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MusicOptionItem(
    icon: ImageVector,
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val aura = MaterialTheme.aura
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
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
                tint = aura.accentCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp
                )
            )
        }
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditSongMetadataSheet(
    isArabic: Boolean,
    track: LocalAudioTrack,
    onDismiss: () -> Unit,
    onDownloadHdCover: () -> Unit,
    onResetMetadata: () -> Unit,
    onSaveMetadata: (title: String, artist: String, album: String, pickedCoverUri: Uri?) -> Unit
) {
    val aura = MaterialTheme.aura
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var titleText by remember(track.id) { mutableStateOf(track.title) }
    var artistText by remember(track.id) { mutableStateOf(track.artist) }
    var albumText by remember(track.id) { mutableStateOf(track.album) }
    var pickedCoverUri by remember(track.id) { mutableStateOf<Uri?>(null) }

    var existingBitmap by remember(track.id, track.audioUri, track.albumArtUri) {
        mutableStateOf(LocalMediaScanner.getCachedAudioCoverArt(track.audioUri, track.albumArtUri))
    }
    LaunchedEffect(track.id, track.audioUri, track.albumArtUri) {
        existingBitmap = if (track.isFromDevice && (track.audioUri != null || track.albumArtUri != null)) {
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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
        }
    }

    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = aura.accentCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تعديل معلومات الأغنية" else "Edit Song Info",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = aura.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onResetMetadata()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("edit_metadata_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = null,
                        tint = aura.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArabic) "استعادة" else "Reset",
                        color = aura.textSecondary,
                        fontSize = 12.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Editable Cover Artwork Preview
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = aura.surfaceCard,
                border = BorderStroke(1.dp, aura.accentCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("edit_metadata_cover_preview")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        pickedCoverUri != null -> {
                            AsyncImage(
                                model = pickedCoverUri,
                                contentDescription = titleText,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        existingBitmap != null && !existingBitmap!!.isRecycled -> {
                            Image(
                                bitmap = existingBitmap!!.asImageBitmap(),
                                contentDescription = titleText,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        track.albumArtUri != null &&
                            !track.albumArtUri.startsWith("content://media/external/audio/albumart") -> {
                            AsyncImage(
                                model = track.albumArtUri,
                                contentDescription = titleText,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = track.albumCoverRes),
                                contentDescription = titleText,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.68f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = if (isArabic) "تغيير الغلاف" else "Change cover",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("edit_metadata_pick_cover_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = aura.accentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "صورة من المعرض" else "Gallery Cover",
                        color = aura.accentCyan,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                }

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDownloadHdCover()
                    },
                    modifier = Modifier.testTag("edit_metadata_auto_hd_cover_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ImageSearch,
                        contentDescription = null,
                        tint = aura.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "جلب غلاف HD" else "Fetch HD Cover",
                        color = aura.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = aura.textPrimary,
                unfocusedTextColor = aura.textPrimary,
                focusedBorderColor = aura.accentCyan,
                unfocusedBorderColor = aura.borderSubtle,
                focusedLabelColor = aura.accentCyan,
                unfocusedLabelColor = aura.textSecondary,
                cursorColor = aura.accentCyan
            )

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text(if (isArabic) "اسم الأغنية" else "Song Title") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_metadata_title_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = artistText,
                onValueChange = { artistText = it },
                label = { Text(if (isArabic) "اسم الفنان" else "Artist") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_metadata_artist_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = albumText,
                onValueChange = { albumText = it },
                label = { Text(if (isArabic) "الألبوم" else "Album") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onSaveMetadata(titleText, artistText, albumText, pickedCoverUri)
                        onDismiss()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_metadata_album_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isArabic) "إلغاء" else "Cancel",
                        color = aura.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSaveMetadata(titleText, artistText, albumText, pickedCoverUri)
                        onDismiss()
                    },
                    enabled = titleText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = aura.primaryCtaBg,
                        contentColor = aura.primaryCtaContent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .heightIn(min = 48.dp)
                        .testTag("edit_metadata_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "حفظ التعديلات" else "Save Changes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilteredTracksCollectionSheet(
    title: String,
    subtitle: String,
    isArabic: Boolean,
    tracks: List<LocalAudioTrack>,
    currentTrackId: String,
    isPlaying: Boolean,
    downloadedIds: Set<String>,
    onDismiss: () -> Unit,
    onPlayTrack: (LocalAudioTrack) -> Unit,
    onToggleDownload: (LocalAudioTrack) -> Unit
) {
    val aura = MaterialTheme.aura
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$subtitle · ${if (isArabic) "${tracks.size} مقاطع" else "${tracks.size} tracks"}",
                style = MaterialTheme.typography.bodySmall.copy(color = aura.textSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (tracks.isEmpty()) {
                Text(
                    text = if (isArabic) "لا توجد مقاطع مطابقة حالياً." else "No matching tracks found.",
                    color = aura.textSecondary,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks, key = { idx, t -> "${t.id}_$idx" }) { _, track ->
                        val isCurrent = track.id == currentTrackId
                        val isSaved = downloadedIds.contains(track.id)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 14f,
                                    fallbackBg = if (isCurrent) aura.surfaceElevated else aura.surfaceCard,
                                    fallbackBorder = BorderStroke(
                                        if (isCurrent) 1.3.dp else 0.8.dp,
                                        if (isCurrent) aura.accentCyan else aura.borderSubtle
                                    ),
                                    tintColor = null,
                                    accentColor = if (isCurrent) aura.accentCyan else null
                                )
                                .clickable { onPlayTrack(track) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(aura.surfaceSubtle)
                                ) {
                                    if (track.albumArtUri != null) {
                                        AsyncImage(
                                            model = track.albumArtUri,
                                            contentDescription = track.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = track.albumCoverRes),
                                            contentDescription = track.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isCurrent) aura.accentCyan else aura.textPrimary,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} · ${track.durationSeconds / 60}:${String.format(Locale.US, "%02d", track.durationSeconds % 60)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = aura.textSecondary,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleDownload(track) }) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.DownloadDone else Icons.Default.PlaylistAdd,
                                        contentDescription = if (isSaved) "Saved" else "Save",
                                        tint = if (isSaved) aura.accentEmerald else aura.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (isCurrent && isPlaying) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = "Playing",
                                        tint = aura.accentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTrackToPlaylistSheet(
    isArabic: Boolean,
    track: LocalAudioTrack,
    playlists: List<UserAudioPlaylist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (UserAudioPlaylist) -> Unit,
    onCreateNewPlaylist: () -> Unit
) {
    val aura = MaterialTheme.aura
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (isArabic) "إضافة إلى قائمة التشغيل" else "Add to playlist",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodySmall.copy(color = aura.accentCyan),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassContainer(
                        defaultRadiusDp = 14f,
                        fallbackBg = aura.surfaceElevated,
                        fallbackBorder = BorderStroke(1.25.dp, aura.accentCyan),
                        tintColor = null,
                        accentColor = aura.accentCyan
                    )
                    .clickable {
                        onDismiss()
                        onCreateNewPlaylist()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = aura.accentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isArabic) "إنشاء قائمة تشغيل جديدة" else "Create new playlist",
                        color = aura.accentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            if (playlists.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(playlists, key = { _, p -> p.id }) { _, pl ->
                        val alreadyIn = pl.trackIds.contains(track.id)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassContainer(
                                    defaultRadiusDp = 12f,
                                    fallbackBg = aura.surfaceCard,
                                    fallbackBorder = BorderStroke(0.7.dp, aura.borderSubtle)
                                )
                                .clickable {
                                    onSelectPlaylist(pl)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QueueMusic,
                                        contentDescription = null,
                                        tint = aura.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = pl.name,
                                            color = aura.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isArabic) "${pl.trackIds.size} مقاطع" else "${pl.trackIds.size} tracks",
                                            color = aura.textSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                                if (alreadyIn) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = aura.accentEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun SongInfoDetailsDialog(
    isArabic: Boolean,
    track: LocalAudioTrack,
    isDownloaded: Boolean,
    onDismiss: () -> Unit,
    onEditMetadata: () -> Unit
) {
    val aura = MaterialTheme.aura
    val mins = track.durationSeconds / 60
    val secs = track.durationSeconds % 60
    val formattedDur = String.format(Locale.US, "%d:%02d", mins, secs)

    GlassAlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.dialogBg,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = aura.accentCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "معلومات الأغنية" else "Song Info",
                    color = aura.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SongInfoDetailRow(
                    label = if (isArabic) "العنوان" else "Title",
                    value = track.title
                )
                SongInfoDetailRow(
                    label = if (isArabic) "الفنان" else "Artist",
                    value = track.artist
                )
                SongInfoDetailRow(
                    label = if (isArabic) "الألبوم" else "Album",
                    value = track.album.ifBlank { if (isArabic) "غير محدد" else "Unknown" }
                )
                SongInfoDetailRow(
                    label = if (isArabic) "المدة" else "Duration",
                    value = formattedDur
                )
                SongInfoDetailRow(
                    label = if (isArabic) "المجلد / المصدر" else "Source",
                    value = track.folderName.ifBlank { if (isArabic) "الموسيقى المحلية" else "Local Music" }
                )
                SongInfoDetailRow(
                    label = if (isArabic) "التنزيلات" else "Downloads",
                    value = if (isDownloaded) {
                        if (isArabic) "محفوظة على الجهاز" else "Saved to Downloads"
                    } else {
                        if (isArabic) "غير محفوظة" else "Not saved"
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onEditMetadata()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = aura.accentCyan,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "تعديل" else "Edit",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isArabic) "إغلاق" else "Close",
                    color = aura.textSecondary
                )
            }
        }
    )
}

@Composable
private fun SongInfoDetailRow(
    label: String,
    value: String
) {
    val aura = MaterialTheme.aura
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = aura.textTertiary,
                fontSize = 11.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = aura.textPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
