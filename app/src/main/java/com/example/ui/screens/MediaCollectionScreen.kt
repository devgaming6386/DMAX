package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MediaItemEntity
import com.example.data.model.SortOption
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MediaItemCard
import com.example.ui.components.MediaThumbnailBox
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoTimeStyle
import com.example.ui.theme.devaCrystalBanner
import com.example.ui.theme.devaGlassCard
import com.example.ui.theme.devaGlassChip
import com.example.ui.theme.devaGlassOrb
import com.example.util.formatDurationMs
import com.example.viewmodel.SectionSubFilter

enum class MediaSectionMode {
    VIDEOS,
    SONGS
}

@Composable
fun VideosScreen(
    videoItems: List<MediaItemEntity>,
    continueVideos: List<MediaItemEntity>,
    currentMediaId: Long?,
    searchQuery: String,
    selectedFilter: SectionSubFilter,
    sortOption: SortOption,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (SectionSubFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onPlayMedia: (MediaItemEntity) -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPickVideo: () -> Unit,
    onOpenVideoStream: () -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onPlayNext: (MediaItemEntity) -> Unit,
    onAddToQueue: (MediaItemEntity) -> Unit,
    onAddToPlaylist: (MediaItemEntity) -> Unit,
    onShowInfo: (MediaItemEntity) -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier,
    linkedFoldersCount: Int = 0,
    isScanning: Boolean = false,
    onScanFolder: () -> Unit = {},
    onRescanFolders: () -> Unit = {}
) {
    MediaCollectionScreen(
        mode = MediaSectionMode.VIDEOS,
        mediaItems = videoItems,
        continueItems = continueVideos,
        currentMediaId = currentMediaId,
        searchQuery = searchQuery,
        selectedFilter = selectedFilter,
        sortOption = sortOption,
        onSearchQueryChange = onSearchQueryChange,
        onFilterChange = onFilterChange,
        onSortChange = onSortChange,
        onPlayMedia = onPlayMedia,
        onPlayAll = onPlayAll,
        onShuffleAll = onShuffleAll,
        onPickPrimaryMedia = onPickVideo,
        onOpenStreamDialog = onOpenVideoStream,
        onToggleFavorite = onToggleFavorite,
        onPlayNext = onPlayNext,
        onAddToQueue = onAddToQueue,
        onAddToPlaylist = onAddToPlaylist,
        onShowInfo = onShowInfo,
        onDeleteMedia = onDeleteMedia,
        modifier = modifier,
        linkedFoldersCount = linkedFoldersCount,
        isScanning = isScanning,
        onScanFolder = onScanFolder,
        onRescanFolders = onRescanFolders
    )
}

@Composable
fun SongsScreen(
    songItems: List<MediaItemEntity>,
    continueSongs: List<MediaItemEntity>,
    currentMediaId: Long?,
    searchQuery: String,
    selectedFilter: SectionSubFilter,
    sortOption: SortOption,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (SectionSubFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onPlayMedia: (MediaItemEntity) -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPickSong: () -> Unit,
    onOpenAudioStream: () -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onPlayNext: (MediaItemEntity) -> Unit,
    onAddToQueue: (MediaItemEntity) -> Unit,
    onAddToPlaylist: (MediaItemEntity) -> Unit,
    onShowInfo: (MediaItemEntity) -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier,
    linkedFoldersCount: Int = 0,
    isScanning: Boolean = false,
    onScanFolder: () -> Unit = {},
    onRescanFolders: () -> Unit = {}
) {
    MediaCollectionScreen(
        mode = MediaSectionMode.SONGS,
        mediaItems = songItems,
        continueItems = continueSongs,
        currentMediaId = currentMediaId,
        searchQuery = searchQuery,
        selectedFilter = selectedFilter,
        sortOption = sortOption,
        onSearchQueryChange = onSearchQueryChange,
        onFilterChange = onFilterChange,
        onSortChange = onSortChange,
        onPlayMedia = onPlayMedia,
        onPlayAll = onPlayAll,
        onShuffleAll = onShuffleAll,
        onPickPrimaryMedia = onPickSong,
        onOpenStreamDialog = onOpenAudioStream,
        onToggleFavorite = onToggleFavorite,
        onPlayNext = onPlayNext,
        onAddToQueue = onAddToQueue,
        onAddToPlaylist = onAddToPlaylist,
        onShowInfo = onShowInfo,
        onDeleteMedia = onDeleteMedia,
        modifier = modifier,
        linkedFoldersCount = linkedFoldersCount,
        isScanning = isScanning,
        onScanFolder = onScanFolder,
        onRescanFolders = onRescanFolders
    )
}

@Composable
private fun MediaCollectionScreen(
    mode: MediaSectionMode,
    mediaItems: List<MediaItemEntity>,
    continueItems: List<MediaItemEntity>,
    currentMediaId: Long?,
    searchQuery: String,
    selectedFilter: SectionSubFilter,
    sortOption: SortOption,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (SectionSubFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onPlayMedia: (MediaItemEntity) -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPickPrimaryMedia: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onToggleFavorite: (MediaItemEntity) -> Unit,
    onPlayNext: (MediaItemEntity) -> Unit,
    onAddToQueue: (MediaItemEntity) -> Unit,
    onAddToPlaylist: (MediaItemEntity) -> Unit,
    onShowInfo: (MediaItemEntity) -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit,
    modifier: Modifier = Modifier,
    linkedFoldersCount: Int = 0,
    isScanning: Boolean = false,
    onScanFolder: () -> Unit = {},
    onRescanFolders: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var sortMenuOpen by remember { mutableStateOf(false) }

    val isVideos = mode == MediaSectionMode.VIDEOS
    val prefix = if (isVideos) "videos" else "songs"
    val primaryAccent = if (isVideos) AmberGold else ElectricCyan
    val secondaryAccent = if (isVideos) ElectricCyan else CoralRose
    val sectionTitle = if (isVideos) strings.resolvedNavVideos else strings.resolvedNavSongs
    val sectionSubtitle = if (isVideos) {
        "Crystal 4K Cinema • ${mediaItems.size} ${strings.tracksCount}"
    } else {
        "Crystal Hi-Fi Soundstage • ${mediaItems.size} ${strings.tracksCount}"
    }
    val primaryIcon = if (isVideos) Icons.Default.VideoLibrary else Icons.Default.MusicNote
    val primaryPickLabel = if (isVideos) strings.pickVideo else strings.pickAudioOrFile
    val streamLabel = if (isVideos) strings.streamTypeVideo else strings.streamTypeAudio
    val bannerDrawable = if (isVideos) R.drawable.img_hero_cinema else R.drawable.img_audio_disc_art
    val favCount = remember(mediaItems) { mediaItems.count { it.isFavorite } }
    val streamCount = remember(mediaItems) { mediaItems.count { it.mediaType.isStream } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("${prefix}_screen_root"),
        contentPadding = PaddingValues(bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header & Crystal Glass Hero Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(
                                    1.4.dp,
                                    Brush.linearGradient(listOf(primaryAccent, secondaryAccent)),
                                    CircleShape
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.devamax_logo_fg),
                                contentDescription = strings.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.headlineMedium.merge(
                                    TextStyle(
                                        fontWeight = FontWeight.ExtraBold,
                                        brush = Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.onBackground,
                                                primaryAccent,
                                                secondaryAccent
                                            )
                                        )
                                    )
                                )
                            )
                            Text(
                                text = sectionSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = secondaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .devaGlassCard(
                                shape = CircleShape,
                                accentColor = primaryAccent,
                                secondaryAccent = secondaryAccent,
                                highlighted = true
                            )
                            .clickable(onClick = onPickPrimaryMedia)
                            .testTag("${prefix}_add_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = primaryPickLabel,
                                tint = primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.add,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Dedicated Crystal Glass Stage Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .devaCrystalBanner(
                            shape = RoundedCornerShape(26.dp),
                            accentColor = primaryAccent,
                            secondaryAccent = secondaryAccent
                        )
                ) {
                    Image(
                        painter = painterResource(id = bannerDrawable),
                        contentDescription = sectionTitle,
                        contentScale = ContentScale.Crop,
                        alpha = if (isVideos) 0.24f else 0.18f,
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatGlassBadge(
                                    icon = primaryIcon,
                                    text = "${mediaItems.size}",
                                    accent = primaryAccent
                                )
                                StatGlassBadge(
                                    icon = Icons.Default.Favorite,
                                    text = "$favCount",
                                    accent = CoralRose
                                )
                                StatGlassBadge(
                                    icon = Icons.Default.Link,
                                    text = "$streamCount",
                                    accent = secondaryAccent
                                )
                            }

                            if (linkedFoldersCount > 0) {
                                Row(
                                    modifier = Modifier
                                        .devaGlassChip(selected = false, accentColor = secondaryAccent)
                                        .clickable(enabled = !isScanning, onClick = onRescanFolders)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("${prefix}_rescan_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = strings.rescanFolders,
                                        tint = secondaryAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.rescanFolders,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = secondaryAccent
                                    )
                                }
                            } else {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.38f),
                                    shape = CircleShape,
                                    modifier = Modifier.border(
                                        0.7.dp,
                                        Color.White.copy(alpha = 0.22f),
                                        CircleShape
                                    )
                                ) {
                                    Text(
                                        text = if (isVideos) "4K • HDR" else "HI-FI • 24-BIT",
                                        style = MonoTimeStyle,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Section-only Quick Action Tiles
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GlassActionTile(
                                    icon = primaryIcon,
                                    label = primaryPickLabel,
                                    accent = primaryAccent,
                                    onClick = onPickPrimaryMedia,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(if (isVideos) "quick_pick_video" else "quick_pick_audio")
                                )
                                GlassActionTile(
                                    icon = Icons.Default.FolderOpen,
                                    label = strings.scanFolder,
                                    accent = secondaryAccent,
                                    onClick = onScanFolder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("${prefix}_scan_folder")
                                )
                            }
                            GlassActionTile(
                                icon = Icons.Default.Link,
                                label = streamLabel,
                                accent = if (isVideos) ElectricCyan else AmberGold,
                                onClick = onOpenStreamDialog,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("${prefix}_stream_url")
                            )
                        }
                    }
                }

                if (isScanning) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = primaryAccent
                    )
                }
            }
        }

        // Frosted Search & Sort Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = if (isVideos) strings.tabVideos else strings.resolvedNavSongs,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = primaryAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = strings.close)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.62f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        focusedBorderColor = primaryAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${prefix}_search_input")
                )

                Box {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .devaGlassCard(shape = RoundedCornerShape(18.dp), accentColor = primaryAccent)
                            .clickable { sortMenuOpen = true }
                            .testTag("${prefix}_sort_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = strings.sortBy,
                            tint = primaryAccent
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false }
                    ) {
                        val options = listOf(
                            SortOption.RECENT to strings.sortRecent,
                            SortOption.TITLE to strings.sortTitle,
                            SortOption.DURATION to strings.sortDuration,
                            SortOption.MOST_PLAYED to strings.sortMostPlayed
                        )
                        options.forEach { (opt, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        label,
                                        fontWeight = if (opt == sortOption) FontWeight.Bold else FontWeight.Normal,
                                        color = if (opt == sortOption) primaryAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    sortMenuOpen = false
                                    onSortChange(opt)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Section-scoped Sub-Filter Pills (All, Favorites, Streams — strictly inside this tab)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    SectionSubFilter.ALL to if (isVideos) strings.resolvedNavVideos else strings.resolvedNavSongs,
                    SectionSubFilter.FAVORITES to strings.tabFavorites,
                    SectionSubFilter.STREAMS to strings.tabStreams
                )
                items(tabs) { (filter, label) ->
                    val selected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .devaGlassChip(selected = selected, accentColor = primaryAccent)
                            .clickable { onFilterChange(filter) }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                            .testTag("${prefix}_filter_${filter.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Continue Watching (Videos only) or Continue Listening (Songs only)
        if (continueItems.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.continuePlaying,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueItems, key = { "cont_${prefix}_${it.id}" }) { item ->
                            ContinueSectionCard(
                                media = item,
                                accent = primaryAccent,
                                onClick = { onPlayMedia(item) }
                            )
                        }
                    }
                }
            }
        }

        // Play All & Shuffle Action Bar (plays only this section's items)
        if (mediaItems.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlayAll,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${prefix}_play_all_btn"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryAccent)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.playAll)
                    }
                    OutlinedButton(
                        onClick = onShuffleAll,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${prefix}_shuffle_all_btn"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.shuffleAll)
                    }
                }
            }
        }

        // Section Media Cards or Section-specific Empty State
        if (mediaItems.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .devaGlassCard(
                            shape = RoundedCornerShape(26.dp),
                            accentColor = primaryAccent,
                            secondaryAccent = secondaryAccent
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = if (isVideos) R.drawable.img_empty_library else R.drawable.img_audio_disc_art
                        ),
                        contentDescription = sectionTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                RoundedCornerShape(20.dp)
                            )
                    )
                    Text(
                        text = if (isVideos) strings.tabVideos else strings.resolvedNavSongs,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.emptyLibrarySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPickPrimaryMedia,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryAccent)
                        ) {
                            Icon(primaryIcon, null)
                            Spacer(Modifier.width(6.dp))
                            Text(primaryPickLabel)
                        }
                        OutlinedButton(
                            onClick = onScanFolder,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.FolderOpen, null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.scanFolder)
                        }
                    }
                }
            }
        } else {
            items(mediaItems, key = { "${prefix}_${it.id}" }) { item ->
                MediaItemCard(
                    media = item,
                    isCurrentlyPlaying = item.id == currentMediaId,
                    onClick = { onPlayMedia(item) },
                    onToggleFavorite = { onToggleFavorite(item) },
                    onPlayNext = { onPlayNext(item) },
                    onAddToQueue = { onAddToQueue(item) },
                    onAddToPlaylist = { onAddToPlaylist(item) },
                    onShowInfo = { onShowInfo(item) },
                    onDelete = { onDeleteMedia(item) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun StatGlassBadge(
    icon: ImageVector,
    text: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .devaGlassOrb(accentColor = accent, shape = CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Text(text = text, style = MonoTimeStyle, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun GlassActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .devaGlassCard(shape = RoundedCornerShape(16.dp), accentColor = accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .devaGlassOrb(accentColor = accent, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ContinueSectionCard(
    media: MediaItemEntity,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(188.dp)
            .devaGlassCard(
                shape = RoundedCornerShape(22.dp),
                accentColor = accent
            )
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                MediaThumbnailBox(
                    media = media,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadiusDp = 16
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = formatDurationMs(media.lastPositionMs),
                        style = MonoTimeStyle,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = media.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (media.durationMs > 0L) {
                Spacer(Modifier.height(6.dp))
                val progress = (media.lastPositionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        accent,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}
