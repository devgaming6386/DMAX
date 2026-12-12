package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.MediaItemEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsForLanguage
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.MediaTechnicalInfoDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.StreamUrlDialog
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRose
import com.example.ui.theme.DevaMaxTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.devaGlassCard
import com.example.viewmodel.DevaMaxViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object VideosRoute
@Serializable object SongsRoute
@Serializable object PlaylistsRoute
@Serializable object EqualizerRoute
@Serializable object SettingsRoute
@Serializable object NowPlayingRoute

@Composable
fun DevaMaxApp(
    viewModel: DevaMaxViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
    onVideoPlayingChanged: (Boolean) -> Unit = {}
) {
    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { stringsForLanguage(prefs.language) }
    val layoutDirection = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val videoItems by viewModel.videoItems.collectAsStateWithLifecycle()
    val songItems by viewModel.songItems.collectAsStateWithLifecycle()
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val continueVideos by viewModel.continueVideos.collectAsStateWithLifecycle()
    val continueSongs by viewModel.continueSongs.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val videoSearchQuery by viewModel.videoSearchQuery.collectAsStateWithLifecycle()
    val videoSubFilter by viewModel.videoSubFilter.collectAsStateWithLifecycle()
    val videoSortOption by viewModel.videoSortOption.collectAsStateWithLifecycle()
    val songSearchQuery by viewModel.songSearchQuery.collectAsStateWithLifecycle()
    val songSubFilter by viewModel.songSubFilter.collectAsStateWithLifecycle()
    val songSortOption by viewModel.songSortOption.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val activePlayer by viewModel.activePlayer.collectAsStateWithLifecycle()
    val eqBands by viewModel.eqBands.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val importStatusMessage by viewModel.importStatusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(importStatusMessage) {
        val msg = importStatusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearImportStatus()
        }
    }

    val currentMediaId = playbackState.currentMedia?.id
    val bookmarksFlow = remember(currentMediaId) {
        if (currentMediaId != null) viewModel.observeBookmarks(currentMediaId) else flowOf(emptyList())
    }
    val bookmarks by bookmarksFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var showStreamDialog by remember { mutableStateOf(false) }
    var streamDefaultIsVideo by remember { mutableStateOf(true) }
    var playlistPickerTarget by remember { mutableStateOf<MediaItemEntity?>(null) }
    var infoDialogTarget by remember { mutableStateOf<MediaItemEntity?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importMediaUris(uris, preferredIsVideo = true, autoPlayFirst = false)
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importMediaUris(uris, preferredIsVideo = null, autoPlayFirst = false)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            viewModel.linkAndScanFolder(treeUri)
        }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachExternalSubtitle(uri)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isOnPlayerScreen = currentDestination?.hasRoute<NowPlayingRoute>() == true

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshLibraryOnResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launchPickVideos = {
        videoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        )
    }
    val launchPickAudioFiles = {
        audioFilePickerLauncher.launch(arrayOf("audio/*", "video/*", "application/ogg"))
    }
    val launchScanFolder = {
        folderPickerLauncher.launch(null)
    }

    var showLaunchSplash by rememberSaveable { mutableStateOf(!isInPipMode) }

    LaunchedEffect(showLaunchSplash) {
        if (showLaunchSplash) {
            delay(800L)
            showLaunchSplash = false
        }
    }

    val isActiveVideoPlayback = isOnPlayerScreen &&
        playbackState.isPlaying &&
        playbackState.currentMedia?.mediaType?.isVideo == true
    LaunchedEffect(isActiveVideoPlayback) {
        onVideoPlayingChanged(isActiveVideoPlayback)
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalAppLanguage provides prefs.language,
        LocalLayoutDirection provides layoutDirection
    ) {
        DevaMaxTheme(themeMode = prefs.themeMode) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val useNavRail = maxWidth >= 600.dp
                val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f

                if (!isOnPlayerScreen) {
                    AmbientGlowBackdrop(isDarkSurface = isDarkSurface)
                }

                val navItems = listOf(
                    Triple(VideosRoute, strings.resolvedNavVideos, Pair(Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary)),
                    Triple(SongsRoute, strings.resolvedNavSongs, Pair(Icons.Filled.MusicNote, Icons.Outlined.MusicNote)),
                    Triple(PlaylistsRoute, strings.navPlaylists, Pair(Icons.AutoMirrored.Filled.QueueMusic, Icons.AutoMirrored.Outlined.QueueMusic)),
                    Triple(EqualizerRoute, strings.navEqualizer, Pair(Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq)),
                    Triple(SettingsRoute, strings.navSettings, Pair(Icons.Filled.Settings, Icons.Outlined.Settings))
                )

                val navigateTopLevel: (Any) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo<VideosRoute> { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (!isOnPlayerScreen && !useNavRail) 136.dp else 16.dp)
                        )
                    },
                    contentWindowInsets = if (isOnPlayerScreen) WindowInsets(0) else WindowInsets.safeDrawing
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (!isOnPlayerScreen && useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                navItems.forEach { (route, label, icons) ->
                                    val selected = when (route) {
                                        is VideosRoute -> currentDestination?.hasRoute<VideosRoute>() == true
                                        is SongsRoute -> currentDestination?.hasRoute<SongsRoute>() == true
                                        is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true
                                        is EqualizerRoute -> currentDestination?.hasRoute<EqualizerRoute>() == true
                                        is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                        else -> false
                                    }
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${route::class.simpleName}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            NavHost(
                                navController = navController,
                                startDestination = VideosRoute,
                                enterTransition = { fadeIn(tween(200)) },
                                exitTransition = { fadeOut(tween(180)) }
                            ) {
                                composable<VideosRoute> {
                                    VideosScreen(
                                        videoItems = videoItems,
                                        continueVideos = continueVideos,
                                        currentMediaId = currentMediaId,
                                        searchQuery = videoSearchQuery,
                                        selectedFilter = videoSubFilter,
                                        sortOption = videoSortOption,
                                        onSearchQueryChange = viewModel::setVideoSearchQuery,
                                        onFilterChange = viewModel::setVideoSubFilter,
                                        onSortChange = viewModel::setVideoSortOption,
                                        onPlayMedia = { media ->
                                            val queue = videoItems.ifEmpty { allMedia.filter { it.mediaType.isVideo } }
                                            viewModel.playMedia(media, queue)
                                            navController.navigate(NowPlayingRoute)
                                        },
                                        onPlayAll = {
                                            val list = videoItems.ifEmpty { allMedia.filter { it.mediaType.isVideo } }
                                            if (list.isNotEmpty()) {
                                                viewModel.playMedia(list.first(), list)
                                                navController.navigate(NowPlayingRoute)
                                            }
                                        },
                                        onShuffleAll = {
                                            val list = videoItems.ifEmpty { allMedia.filter { it.mediaType.isVideo } }.shuffled()
                                            if (list.isNotEmpty()) {
                                                viewModel.playMedia(list.first(), list)
                                                navController.navigate(NowPlayingRoute)
                                            }
                                        },
                                        onPickVideo = launchPickVideos,
                                        onOpenVideoStream = {
                                            streamDefaultIsVideo = true
                                            showStreamDialog = true
                                        },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNextInQueue,
                                        onAddToQueue = viewModel::addToQueue,
                                        onAddToPlaylist = { playlistPickerTarget = it },
                                        onShowInfo = { infoDialogTarget = it },
                                        onDeleteMedia = viewModel::deleteMedia,
                                        linkedFoldersCount = prefs.linkedFolderUris.size,
                                        isScanning = isScanning,
                                        onScanFolder = launchScanFolder,
                                        onRescanFolders = viewModel::rescanLinkedFolders
                                    )
                                }

                                composable<SongsRoute> {
                                    SongsScreen(
                                        songItems = songItems,
                                        continueSongs = continueSongs,
                                        currentMediaId = currentMediaId,
                                        searchQuery = songSearchQuery,
                                        selectedFilter = songSubFilter,
                                        sortOption = songSortOption,
                                        onSearchQueryChange = viewModel::setSongSearchQuery,
                                        onFilterChange = viewModel::setSongSubFilter,
                                        onSortChange = viewModel::setSongSortOption,
                                        onPlayMedia = { media ->
                                            val queue = songItems.ifEmpty { allMedia.filter { !it.mediaType.isVideo } }
                                            viewModel.playMedia(media, queue)
                                            navController.navigate(NowPlayingRoute)
                                        },
                                        onPlayAll = {
                                            val list = songItems.ifEmpty { allMedia.filter { !it.mediaType.isVideo } }
                                            if (list.isNotEmpty()) {
                                                viewModel.playMedia(list.first(), list)
                                                navController.navigate(NowPlayingRoute)
                                            }
                                        },
                                        onShuffleAll = {
                                            val list = songItems.ifEmpty { allMedia.filter { !it.mediaType.isVideo } }.shuffled()
                                            if (list.isNotEmpty()) {
                                                viewModel.playMedia(list.first(), list)
                                                navController.navigate(NowPlayingRoute)
                                            }
                                        },
                                        onPickSong = launchPickAudioFiles,
                                        onOpenAudioStream = {
                                            streamDefaultIsVideo = false
                                            showStreamDialog = true
                                        },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNextInQueue,
                                        onAddToQueue = viewModel::addToQueue,
                                        onAddToPlaylist = { playlistPickerTarget = it },
                                        onShowInfo = { infoDialogTarget = it },
                                        onDeleteMedia = viewModel::deleteMedia,
                                        linkedFoldersCount = prefs.linkedFolderUris.size,
                                        isScanning = isScanning,
                                        onScanFolder = launchScanFolder,
                                        onRescanFolders = viewModel::rescanLinkedFolders
                                    )
                                }

                                composable<PlaylistsRoute> {
                                    PlaylistsScreen(
                                        playlists = playlists,
                                        onCreatePlaylist = { viewModel.createPlaylist(it) },
                                        onRenamePlaylist = viewModel::renamePlaylist,
                                        onDeletePlaylist = viewModel::deletePlaylist,
                                        onPlayPlaylist = { items, idx, _ ->
                                            if (items.isNotEmpty()) {
                                                viewModel.playMedia(items[idx], items)
                                                navController.navigate(NowPlayingRoute)
                                            }
                                        },
                                        onRemoveFromPlaylist = viewModel::removeFromPlaylist
                                    )
                                }

                                composable<EqualizerRoute> {
                                    EqualizerScreen(
                                        eqEnabled = prefs.eqEnabled,
                                        bands = eqBands,
                                        presets = viewModel.eqPresets,
                                        selectedPresetId = prefs.eqPresetId,
                                        bassStrength = prefs.bassBoostStrength,
                                        virtualizerStrength = prefs.virtualizerStrength,
                                        preampGainMb = prefs.preampGainMb,
                                        playbackSpeed = playbackState.playbackSpeed,
                                        playbackPitch = playbackState.playbackPitch,
                                        sleepRemainingSec = playbackState.sleepTimerRemainingSec,
                                        sleepAfterTrack = playbackState.sleepAfterCurrentTrack,
                                        onToggleEq = viewModel::setEqEnabled,
                                        onSelectPreset = viewModel::selectEqPreset,
                                        onUpdateBand = viewModel::updateEqBand,
                                        onBassChange = viewModel::setBassBoost,
                                        onVirtualizerChange = viewModel::setVirtualizer,
                                        onPreampChange = viewModel::setPreampGain,
                                        onSpeedChange = viewModel::setPlaybackSpeed,
                                        onPitchChange = viewModel::setPlaybackPitch,
                                        onSetSleepMinutes = viewModel::setSleepTimerMinutes,
                                        onToggleSleepEndOfTrack = viewModel::toggleSleepAfterCurrentTrack
                                    )
                                }

                                composable<SettingsRoute> {
                                    SettingsScreen(
                                        preferences = prefs,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onSelectTheme = viewModel::setThemeMode,
                                        onSetSkipSeconds = viewModel::setSkipSeconds,
                                        onSetAutoResume = viewModel::setAutoResume,
                                        onSetAutoPlayNext = viewModel::setAutoPlayNext,
                                        onSetGestureControls = viewModel::setGestureControls,
                                        onSetBackgroundPlay = viewModel::setBackgroundPlay,
                                        onUpdateSubtitleStyle = viewModel::updateSubtitleStyle,
                                        onClearHistory = viewModel::clearHistory,
                                        isScanning = isScanning,
                                        onScanFolder = launchScanFolder,
                                        onRescanFolders = viewModel::rescanLinkedFolders,
                                        onUnlinkFolder = viewModel::unlinkFolder,
                                        onPickVideo = launchPickVideos,
                                        onPickAudio = launchPickAudioFiles
                                    )
                                }

                                composable<NowPlayingRoute>(
                                    enterTransition = {
                                        slideInVertically(tween(260)) { it / 5 } + fadeIn(tween(240))
                                    },
                                    exitTransition = {
                                        slideOutVertically(tween(220)) { it / 5 } + fadeOut(tween(200))
                                    },
                                    popEnterTransition = {
                                        slideInVertically(tween(260)) { it / 5 } + fadeIn(tween(240))
                                    },
                                    popExitTransition = {
                                        slideOutVertically(tween(220)) { it / 5 } + fadeOut(tween(200))
                                    }
                                ) {
                                    NowPlayingScreen(
                                        player = activePlayer,
                                        playbackState = playbackState,
                                        preferences = prefs,
                                        bookmarks = bookmarks,
                                        isInPipMode = isInPipMode,
                                        onBack = { navController.popBackStack() },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSeekTo = viewModel::seekTo,
                                        onSeekBy = viewModel::seekBy,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        onToggleFavorite = {
                                            playbackState.currentMedia?.let { viewModel.toggleFavorite(it) }
                                        },
                                        onCycleRepeat = viewModel::cycleRepeatMode,
                                        onToggleShuffle = viewModel::toggleShuffle,
                                        onCycleAspectRatio = viewModel::cycleAspectRatio,
                                        onSpeedChange = viewModel::setPlaybackSpeed,
                                        onPitchChange = viewModel::setPlaybackPitch,
                                        onSelectAudioTrack = { opt ->
                                            viewModel.selectTrackOption(androidx.media3.common.C.TRACK_TYPE_AUDIO, opt)
                                        },
                                        onSelectSubtitleTrack = { opt ->
                                            viewModel.selectTrackOption(androidx.media3.common.C.TRACK_TYPE_TEXT, opt)
                                        },
                                        onDisableSubtitles = {
                                            viewModel.disableTrackType(androidx.media3.common.C.TRACK_TYPE_TEXT)
                                        },
                                        onLoadExternalSubtitle = {
                                            subtitlePickerLauncher.launch(arrayOf("*/*"))
                                        },
                                        onSetPointA = viewModel::setPointA,
                                        onSetPointB = viewModel::setPointB,
                                        onClearAbLoop = viewModel::clearAbLoop,
                                        onAddBookmark = { label ->
                                            playbackState.currentMedia?.let { m ->
                                                viewModel.addBookmark(m.id, playbackState.currentPositionMs, label)
                                            }
                                        },
                                        onDeleteBookmark = viewModel::deleteBookmark,
                                        onJumpQueueIndex = viewModel::jumpToQueueIndex,
                                        onRemoveQueueIndex = viewModel::removeFromQueue,
                                        onEnterPip = onEnterPip,
                                        onOpenEqualizer = {
                                            navController.navigate(EqualizerRoute) {
                                                popUpTo<VideosRoute> { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onFetchTechInfo = viewModel::getCurrentMediaTechnicalInfo
                                    )
                                }
                            }

                            // Floating MiniPlayer + Frosted Dock on Compact/Medium screens
                            if (!isOnPlayerScreen && !useNavRail) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                                                )
                                            )
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        playbackState.currentMedia?.let { current ->
                                            MiniPlayerBar(
                                                media = current,
                                                isPlaying = playbackState.isPlaying,
                                                positionMs = playbackState.currentPositionMs,
                                                durationMs = playbackState.durationMs,
                                                onOpenPlayer = { navController.navigate(NowPlayingRoute) },
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext
                                            )
                                        }
                                        FloatingBottomDock(
                                            navItems = navItems,
                                            isSelected = { route ->
                                                when (route) {
                                                    is VideosRoute -> currentDestination?.hasRoute<VideosRoute>() == true
                                                    is SongsRoute -> currentDestination?.hasRoute<SongsRoute>() == true
                                                    is PlaylistsRoute -> currentDestination?.hasRoute<PlaylistsRoute>() == true
                                                    is EqualizerRoute -> currentDestination?.hasRoute<EqualizerRoute>() == true
                                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                                    else -> false
                                                }
                                            },
                                            onSelect = navigateTopLevel
                                        )
                                    }
                                }
                            }

                            // Floating MiniPlayer on Wide screens (NavRail layout)
                            if (!isOnPlayerScreen && useNavRail && playbackState.currentMedia != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .widthIn(max = 560.dp)
                                        .padding(bottom = 12.dp)
                                ) {
                                    MiniPlayerBar(
                                        media = playbackState.currentMedia!!,
                                        isPlaying = playbackState.isPlaying,
                                        positionMs = playbackState.currentPositionMs,
                                        durationMs = playbackState.durationMs,
                                        onOpenPlayer = { navController.navigate(NowPlayingRoute) },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(
                    visible = showLaunchSplash && !isInPipMode,
                    enter = fadeIn(tween(120)),
                    exit = fadeOut(tween(420)) + scaleOut(
                        targetScale = 1.07f,
                        animationSpec = tween(420, easing = FastOutSlowInEasing)
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DevaMaxLaunchOverlay(appName = strings.appName)
                }
            }

            if (showStreamDialog) {
                StreamUrlDialog(
                    defaultIsVideo = streamDefaultIsVideo,
                    onDismiss = { showStreamDialog = false },
                    onConfirm = { url, title, isVideo ->
                        showStreamDialog = false
                        viewModel.addAndPlayStream(url, title, isVideo, autoPlay = true)
                        navController.navigate(NowPlayingRoute)
                    }
                )
            }

            playlistPickerTarget?.let { target ->
                AddToPlaylistDialog(
                    playlists = playlists,
                    onDismiss = { playlistPickerTarget = null },
                    onSelectPlaylist = { pid -> viewModel.addToPlaylist(pid, target.id) },
                    onCreateNewPlaylist = { name -> viewModel.createPlaylist(name, target.id) }
                )
            }

            infoDialogTarget?.let { target ->
                MediaTechnicalInfoDialog(
                    media = target,
                    techInfo = if (target.id == playbackState.currentMedia?.id) viewModel.getCurrentMediaTechnicalInfo() else null,
                    onDismiss = { infoDialogTarget = null }
                )
            }
        }
    }
}

@Composable
private fun AmbientGlowBackdrop(isDarkSurface: Boolean) {
    val amberAlpha = if (isDarkSurface) 0.16f else 0.09f
    val cyanAlpha = if (isDarkSurface) 0.14f else 0.08f
    val roseAlpha = if (isDarkSurface) 0.09f else 0.05f
    Canvas(modifier = Modifier.fillMaxSize()) {
        val topRightCenter = Offset(x = size.width * 0.9f, y = size.height * 0.08f)
        val topRightRadius = size.maxDimension * 0.55f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AmberGold.copy(alpha = amberAlpha), Color.Transparent),
                center = topRightCenter,
                radius = topRightRadius
            ),
            radius = topRightRadius,
            center = topRightCenter
        )

        val midCenter = Offset(x = size.width * 0.78f, y = size.height * 0.48f)
        val midRadius = size.maxDimension * 0.46f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoralRose.copy(alpha = roseAlpha), Color.Transparent),
                center = midCenter,
                radius = midRadius
            ),
            radius = midRadius,
            center = midCenter
        )

        val bottomLeftCenter = Offset(x = size.width * 0.12f, y = size.height * 0.85f)
        val bottomLeftRadius = size.maxDimension * 0.58f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricCyan.copy(alpha = cyanAlpha), Color.Transparent),
                center = bottomLeftCenter,
                radius = bottomLeftRadius
            ),
            radius = bottomLeftRadius,
            center = bottomLeftCenter
        )
    }
}

@Composable
private fun FloatingBottomDock(
    navItems: List<Triple<Any, String, Pair<ImageVector, ImageVector>>>,
    isSelected: (Any) -> Boolean,
    onSelect: (Any) -> Unit
) {
    val dockShape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .devaGlassCard(shape = dockShape, borderWidth = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (route, label, icons) ->
                val selected = isSelected(route)
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(220),
                    label = "dock_pill_bg"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(220),
                    label = "dock_pill_border"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(220),
                    label = "dock_content_tint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(pillBg)
                        .border(0.8.dp, pillBorder, RoundedCornerShape(18.dp))
                        .clickable { onSelect(route) }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("nav_${route::class.simpleName}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun DevaMaxLaunchOverlay(appName: String) {
    val logoScale = remember { Animatable(0.66f) }
    val titleAlpha = remember { Animatable(0f) }
    val sweepFraction = remember { Animatable(0.08f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(180L)
            titleAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            sweepFraction.animateTo(1f, tween(920, easing = FastOutSlowInEasing))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "launch_rings")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_spin"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000E28)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val glowRadius = size.minDimension * 0.48f * auraPulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.22f),
                        AmberGold.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )

            val outerArcRadius = 112.dp.toPx() * logoScale.value
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(AmberGold, ElectricCyan, Color.Transparent, AmberGold),
                    center = center
                ),
                startAngle = ringRotation,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(center.x - outerArcRadius, center.y - outerArcRadius),
                size = Size(outerArcRadius * 2f, outerArcRadius * 2f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            val innerArcRadius = 92.dp.toPx() * logoScale.value
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(ElectricCyan, Color.Transparent, AmberGold.copy(alpha = 0.7f), ElectricCyan),
                    center = center
                ),
                startAngle = -ringRotation * 1.4f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(center.x - innerArcRadius, center.y - innerArcRadius),
                size = Size(innerArcRadius * 2f, innerArcRadius * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .scale(logoScale.value)
                    .clip(CircleShape)
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.45f),
                                ElectricCyan.copy(alpha = 0.35f),
                                AmberGold.copy(alpha = 0.35f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.devamax_logo_fg),
                    contentDescription = appName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.alpha(titleAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .devaGlassCard(shape = RoundedCornerShape(22.dp), borderWidth = 1.dp)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.headlineMedium.merge(
                                TextStyle(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp,
                                    brush = Brush.horizontalGradient(listOf(AmberGold, Color.White, ElectricCyan))
                                )
                            )
                        )
                        Text(
                            text = "CRYSTAL GLASS • HI-FI & 4K",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(sweepFraction.value)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(ElectricCyan, AmberGold)))
                    )
                }
            }
        }
    }
}


