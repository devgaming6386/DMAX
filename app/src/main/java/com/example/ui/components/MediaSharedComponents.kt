package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.MediaItemEntity
import com.example.data.local.PlaylistWithMedia
import com.example.data.model.MediaTechnicalInfo
import com.example.data.model.MediaType
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoTimeStyle
import com.example.ui.theme.devaGlassCard
import com.example.ui.theme.devaGlassOrb
import com.example.util.extractVideoThumbnail
import com.example.util.formatDurationMs
import kotlinx.coroutines.isActive

@Composable
fun MediaThumbnailBox(
    media: MediaItemEntity,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Int = 14
) {
    val context = LocalContext.current
    val videoBitmap by produceState<Bitmap?>(initialValue = null, key1 = media.uri, key2 = media.mediaType) {
        value = if (media.mediaType == MediaType.VIDEO) {
            extractVideoThumbnail(context, media.uri)
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadiusDp.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            videoBitmap != null -> {
                Image(
                    bitmap = videoBitmap!!.asImageBitmap(),
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !media.mediaType.isVideo -> {
                Image(
                    painter = painterResource(id = R.drawable.img_audio_disc_art),
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Icon(
                    imageVector = if (media.mediaType.isStream) Icons.Default.Podcasts else Icons.Default.Videocam,
                    contentDescription = media.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun MediaItemCard(
    media: MediaItemEntity,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShowInfo: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .devaGlassCard(
                shape = RoundedCornerShape(20.dp),
                accentColor = if (media.mediaType.isVideo) AmberGold else ElectricCyan,
                secondaryAccent = ElectricCyan,
                highlighted = isCurrentlyPlaying
            )
            .clickable(onClick = onClick)
            .testTag("media_card_${media.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(64.dp)) {
                    MediaThumbnailBox(
                        media = media,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isCurrentlyPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedEqualizerBars(
                                isPlaying = true,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val badgeLabel = when (media.mediaType) {
                            MediaType.VIDEO -> strings.tabVideos.uppercase()
                            MediaType.AUDIO -> strings.tabMusic.uppercase()
                            MediaType.STREAM_VIDEO, MediaType.STREAM_AUDIO -> strings.tabStreams.uppercase()
                        }
                        Surface(
                            color = if (media.mediaType.isVideo) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (media.mediaType.isVideo) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (media.resolution.isNotBlank()) {
                            Text(
                                text = media.resolution,
                                style = MonoTimeStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = media.artist.ifBlank {
                                if (media.isBuiltInSample) strings.sampleBuiltIn else strings.unknownArtist
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (media.durationMs > 0L) {
                            Text(
                                text = "• ${formatDurationMs(media.durationMs)}",
                                style = MonoTimeStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${media.id}")
                ) {
                    Icon(
                        imageVector = if (media.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = strings.tabFavorites,
                        tint = if (media.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("more_btn_${media.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.playNext) },
                            leadingIcon = { Icon(Icons.Default.PlayArrow, null) },
                            onClick = {
                                menuExpanded = false
                                onPlayNext()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.queue) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, null) },
                            onClick = {
                                menuExpanded = false
                                onAddToQueue()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.addToPlaylist) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) },
                            onClick = {
                                menuExpanded = false
                                onAddToPlaylist()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.mediaInfo) },
                            leadingIcon = { Icon(Icons.Default.Info, null) },
                            onClick = {
                                menuExpanded = false
                                onShowInfo()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.delete, color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            if (media.durationMs > 0L && media.lastPositionMs > 2000L) {
                val progress = (media.lastPositionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun AnimatedEqualizerBars(
    isPlaying: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(510), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        modifier = modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val heights = if (isPlaying) listOf(bar1, bar2, bar3) else listOf(0.35f, 0.55f, 0.35f)
        heights.forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((18f * fraction).dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    media: MediaItemEntity,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var miniDiscAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, media.mediaType) {
        if (!isPlaying || media.mediaType.isVideo) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    miniDiscAngle = (miniDiscAngle + 42f * dt) % 360f
                }
                lastNanos = nanos
            }
        }
    }

    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.36f),
                        AmberGold.copy(alpha = 0.35f),
                        ElectricCyan.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.10f)
                    )
                ),
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onOpenPlayer)
            .testTag("mini_player_bar"),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f),
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        shape = shape
    ) {
        Column(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MediaThumbnailBox(
                    media = media,
                    cornerRadiusDp = if (!media.mediaType.isVideo) 24 else 14,
                    modifier = Modifier
                        .size(46.dp)
                        .graphicsLayer {
                            if (!media.mediaType.isVideo) rotationZ = miniDiscAngle
                        }
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = media.artist.ifBlank { strings.nowPlaying },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedEqualizerBars(
                    isPlaying = isPlaying,
                    barColor = MaterialTheme.colorScheme.secondary
                )

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.testTag("mini_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else strings.playNow,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.testTag("mini_skip_next")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (durationMs > 0L) {
                val targetFrac = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                val smoothFrac by animateFloatAsState(
                    targetValue = targetFrac,
                    animationSpec = tween(durationMillis = 110),
                    label = "mini_progress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(smoothFrac)
                            .height(3.dp)
                            .background(Brush.horizontalGradient(listOf(AmberGold, ElectricCyan)))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMediaSheet(
    onDismiss: () -> Unit,
    onScanFolder: () -> Unit,
    onPickVideos: () -> Unit,
    onPickAudioFiles: () -> Unit,
    onOpenStreamDialog: () -> Unit
) {
    val strings = LocalAppStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.addMedia,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            SheetOptionRow(
                icon = Icons.Default.FolderOpen,
                title = strings.scanFolder,
                subtitle = "Music, Movies, Download, DCIM (All Videos & Songs)",
                accent = AmberGold,
                testTag = "sheet_scan_folder",
                onClick = {
                    onDismiss()
                    onScanFolder()
                }
            )
            SheetOptionRow(
                icon = Icons.Default.VideoFile,
                title = strings.pickVideo,
                subtitle = "MP4, MKV, WebM, MOV",
                accent = MaterialTheme.colorScheme.primary,
                testTag = "sheet_pick_video",
                onClick = {
                    onDismiss()
                    onPickVideos()
                }
            )
            SheetOptionRow(
                icon = Icons.Default.AudioFile,
                title = strings.pickAudioOrFile,
                subtitle = "MP3, FLAC, WAV, AAC, OGG, Video Files",
                accent = MaterialTheme.colorScheme.secondary,
                testTag = "sheet_pick_audio",
                onClick = {
                    onDismiss()
                    onPickAudioFiles()
                }
            )
            SheetOptionRow(
                icon = Icons.Default.Link,
                title = strings.addStreamUrl,
                subtitle = "HTTP / HTTPS / HLS (.m3u8) / DASH (.mpd)",
                accent = MaterialTheme.colorScheme.tertiary,
                testTag = "sheet_add_stream",
                onClick = {
                    onDismiss()
                    onOpenStreamDialog()
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SheetOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent)
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StreamUrlDialog(
    onDismiss: () -> Unit,
    onConfirm: (url: String, title: String, isVideo: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var isVideo by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.streamUrlTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(strings.streamUrlHint) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.streamNameHint) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_title_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isVideo,
                        onClick = { isVideo = true },
                        label = { Text(strings.streamTypeVideo) },
                        leadingIcon = { Icon(Icons.Default.Videocam, null, Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = !isVideo,
                        onClick = { isVideo = false },
                        label = { Text(strings.streamTypeAudio) },
                        leadingIcon = { Icon(Icons.Default.MusicNote, null, Modifier.size(16.dp)) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(url, title, isVideo) },
                enabled = url.isNotBlank(),
                modifier = Modifier.testTag("stream_confirm_btn")
            ) {
                Text(strings.playNow)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun AddToPlaylistDialog(
    playlists: List<PlaylistWithMedia>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Long) -> Unit,
    onCreateNewPlaylist: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var newName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addToPlaylist) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(strings.playlistNameHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            if (newName.isNotBlank()) {
                                onCreateNewPlaylist(newName)
                                onDismiss()
                            }
                        }
                    ) {
                        Text(strings.add)
                    }
                }
                if (playlists.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.height(180.dp)) {
                        items(playlists, key = { it.playlist.id }) { pl ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectPlaylist(pl.playlist.id)
                                        onDismiss()
                                    },
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pl.playlist.name, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${pl.items.size} ${strings.tracksCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
fun MediaTechnicalInfoDialog(
    media: MediaItemEntity,
    techInfo: MediaTechnicalInfo?,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.mediaInfo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Title", media.title)
                InfoRow(strings.durationLabel, formatDurationMs(techInfo?.durationMs ?: media.durationMs))
                InfoRow(strings.formatLabel, (techInfo?.mimeType ?: media.mimeType).ifBlank { "Auto" })
                val res = techInfo?.resolution?.ifBlank { media.resolution } ?: media.resolution
                if (res.isNotBlank()) {
                    InfoRow(strings.resolutionLabel, res)
                }
                techInfo?.let { info ->
                    if (info.videoCodec.isNotBlank()) {
                        InfoRow("Video Codec", info.videoCodec)
                    }
                    if (info.audioCodec.isNotBlank()) {
                        InfoRow("Audio Codec", info.audioCodec)
                    }
                    if (info.sampleRateHz > 0) {
                        InfoRow("Sample Rate", "${info.sampleRateHz} Hz (${info.channelCount}ch)")
                    }
                    if (info.bitrateBps > 0) {
                        InfoRow("Bitrate", "${info.bitrateBps / 1000} kbps")
                    }
                }
                InfoRow(strings.sourceLabel, media.uri)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MediaPermissionGuideDialog(
    onDismiss: () -> Unit,
    onAllowMovies: () -> Unit,
    onAllowMusic: () -> Unit,
    onAllowDcim: () -> Unit,
    onAllowOtherFolder: () -> Unit,
    onPickVideos: () -> Unit,
    onPickAudio: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AmberGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = AmberGold
                    )
                }
                Text(
                    text = strings.autoDiscoverTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.autoDiscoverSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onAllowMovies,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_allow_movies_btn")
                ) {
                    Icon(Icons.Default.VideoFile, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.allowMoviesFolder)
                }
                OutlinedButton(
                    onClick = onAllowMusic,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_allow_music_btn")
                ) {
                    Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.allowMusicFolder)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAllowDcim,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.allowDcimFolder, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onAllowOtherFolder,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.anyFolder, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onPickVideos,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_pick_videos_btn")
                ) {
                    Icon(Icons.Default.Videocam, null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.pickAnyVideos, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onPickAudio,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_pick_audio_btn")
                ) {
                    Icon(Icons.Default.AudioFile, null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.pickAnyAudio, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("guide_dismiss_btn")
            ) {
                Text(strings.notNow)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsHubSheet(
    linkedFolderUris: Set<String>,
    isScanning: Boolean,
    onDismiss: () -> Unit,
    onAllowMovies: () -> Unit,
    onAllowMusic: () -> Unit,
    onAllowDcim: () -> Unit,
    onAllowPictures: () -> Unit,
    onAllowOtherFolder: () -> Unit,
    onPickVideos: () -> Unit,
    onPickAudio: () -> Unit,
    onRescanFolders: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val decodedFolders = remember(linkedFolderUris) {
        linkedFolderUris.map { Uri.decode(it).lowercase() }
    }
    val hasMovies = decodedFolders.any { it.contains(":movies") || it.endsWith("/movies") }
    val hasMusic = decodedFolders.any { it.contains(":music") || it.endsWith("/music") }
    val hasDcim = decodedFolders.any { it.contains(":dcim") || it.endsWith("/dcim") }
    val hasPictures = decodedFolders.any { it.contains(":pictures") || it.endsWith("/pictures") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .devaGlassOrb(accentColor = AmberGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, null, tint = AmberGold)
                    }
                    Column {
                        Text(
                            text = strings.permissionsHubTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${linkedFolderUris.size} ${strings.linkedFoldersCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
                IconButton(
                    onClick = onRescanFolders,
                    enabled = !isScanning,
                    modifier = Modifier.testTag("hub_rescan_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = strings.rescanFolders, tint = ElectricCyan)
                }
            }

            Text(
                text = strings.autoDiscoverSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PermissionActionRow(
                icon = Icons.Default.VideoFile,
                title = strings.allowMoviesFolder,
                subtitle = "Movies / Films • Auto-Sync",
                accent = ElectricCyan,
                isGranted = hasMovies,
                grantedLabel = strings.permissionGrantedLabel,
                allowLabel = strings.grantPermission,
                testTag = "hub_allow_movies",
                onClick = onAllowMovies
            )

            PermissionActionRow(
                icon = Icons.Default.MusicNote,
                title = strings.allowMusicFolder,
                subtitle = "Music / MP3 / FLAC • Auto-Sync",
                accent = CoralRose,
                isGranted = hasMusic,
                grantedLabel = strings.permissionGrantedLabel,
                allowLabel = strings.grantPermission,
                testTag = "hub_allow_music",
                onClick = onAllowMusic
            )

            PermissionActionRow(
                icon = Icons.Default.Videocam,
                title = strings.allowDcimFolder,
                subtitle = "Camera Videos & Recordings",
                accent = AmberGold,
                isGranted = hasDcim,
                grantedLabel = strings.permissionGrantedLabel,
                allowLabel = strings.grantPermission,
                testTag = "hub_allow_dcim",
                onClick = onAllowDcim
            )

            PermissionActionRow(
                icon = Icons.Default.PhotoLibrary,
                title = strings.allowPicturesFolder,
                subtitle = "Pictures / Status / Reels",
                accent = ElectricCyan,
                isGranted = hasPictures,
                grantedLabel = strings.permissionGrantedLabel,
                allowLabel = strings.grantPermission,
                testTag = "hub_allow_pictures",
                onClick = onAllowPictures
            )

            PermissionActionRow(
                icon = Icons.Default.FolderOpen,
                title = strings.anyFolder,
                subtitle = "SD Card / Telegram / Custom Subfolder",
                accent = AmberGold,
                isGranted = linkedFolderUris.size > (listOf(hasMovies, hasMusic, hasDcim, hasPictures).count { it }),
                grantedLabel = strings.permissionGrantedLabel,
                allowLabel = strings.scanFolder,
                testTag = "hub_allow_other",
                onClick = onAllowOtherFolder
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                PermissionActionRow(
                    icon = Icons.Default.Notifications,
                    title = strings.notificationPermission,
                    subtitle = "Lock screen & notification controls",
                    accent = ElectricCyan,
                    isGranted = hasNotifPermission,
                    grantedLabel = strings.permissionGrantedLabel,
                    allowLabel = strings.grantPermission,
                    testTag = "hub_allow_notif",
                    onClick = {
                        if (!hasNotifPermission) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            runCatching { context.startActivity(intent) }
                        }
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onPickVideos()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_pick_videos")
                ) {
                    Text(strings.pickAnyVideos, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onPickAudio()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_pick_audio")
                ) {
                    Text(strings.pickAnyAudio, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PermissionActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    isGranted: Boolean,
    grantedLabel: String,
    allowLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .devaGlassCard(
                shape = RoundedCornerShape(16.dp),
                accentColor = if (isGranted) ElectricCyan else accent,
                highlighted = isGranted
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .devaGlassOrb(accentColor = accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isGranted) {
                Surface(
                    color = ElectricCyan.copy(alpha = 0.18f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                        Text(
                            text = grantedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            } else {
                Surface(
                    color = accent.copy(alpha = 0.2f),
                    shape = CircleShape
                ) {
                    Text(
                        text = allowLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

