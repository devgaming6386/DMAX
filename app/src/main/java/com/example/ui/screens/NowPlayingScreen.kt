package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.ContentFrame
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.model.MediaTechnicalInfo
import com.example.data.model.RepeatModeUi
import com.example.data.model.TrackOptionUi
import com.example.data.prefs.UserPreferences
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MediaTechnicalInfoDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoTimeStyle
import com.example.util.formatDurationMs
import com.example.viewmodel.PlaybackUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private fun Modifier.playerGlassPanel(
    shape: Shape = RoundedCornerShape(24.dp),
    baseAlpha: Float = 0.48f,
    highlightAlpha: Float = 0.16f,
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(Color(0xFF0A1020).copy(alpha = baseAlpha))
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = highlightAlpha),
                Color.White.copy(alpha = 0.03f),
                Color.Transparent
            )
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.46f),
                ElectricCyan.copy(alpha = 0.24f),
                AmberGold.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.10f)
            )
        ),
        shape = shape
    )

private fun Modifier.playerGlassOrb(
    baseAlpha: Float = 0.44f
): Modifier = this
    .clip(CircleShape)
    .background(Color(0xFF0C1324).copy(alpha = baseAlpha))
    .background(
        Brush.radialGradient(
            listOf(
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.02f)
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.52f),
                ElectricCyan.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.12f)
            )
        ),
        shape = CircleShape
    )

@Composable
fun NowPlayingScreen(
    player: Player?,
    playbackState: PlaybackUiState,
    preferences: UserPreferences,
    bookmarks: List<BookmarkEntity>,
    isInPipMode: Boolean,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSelectAudioTrack: (TrackOptionUi) -> Unit,
    onSelectSubtitleTrack: (TrackOptionUi) -> Unit,
    onDisableSubtitles: () -> Unit,
    onLoadExternalSubtitle: () -> Unit,
    onSetPointA: () -> Unit,
    onSetPointB: () -> Unit,
    onClearAbLoop: () -> Unit,
    onAddBookmark: (String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onJumpQueueIndex: (Int) -> Unit,
    onRemoveQueueIndex: (Int) -> Unit,
    onEnterPip: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onFetchTechInfo: () -> MediaTechnicalInfo?,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val media = playbackState.currentMedia
    val strings = LocalAppStrings.current
    var showTracksSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showAbBookmarksSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    if (media == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .playerGlassPanel(RoundedCornerShape(24.dp))
                    .padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.noTrackLoaded, style = MaterialTheme.typography.titleMedium, color = Color.White)
                IconButton(onClick = onBack, modifier = Modifier.playerGlassOrb()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        }
        return
    }

    if (media.mediaType.isVideo) {
        VideoPlayerSurfaceUi(
            player = player,
            playbackState = playbackState,
            preferences = preferences,
            isInPipMode = isInPipMode,
            onBack = onBack,
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onSeekBy = onSeekBy,
            onSkipNext = onSkipNext,
            onSkipPrevious = onSkipPrevious,
            onToggleFavorite = onToggleFavorite,
            onCycleAspectRatio = onCycleAspectRatio,
            onEnterPip = onEnterPip,
            onOpenTracks = { showTracksSheet = true },
            onOpenSpeed = { showSpeedSheet = true },
            onOpenAbBookmarks = { showAbBookmarksSheet = true },
            onOpenQueue = { showQueueSheet = true },
            onOpenInfo = { showInfoDialog = true },
            modifier = modifier
        )
    } else {
        AudioPlayerStageUi(
            playbackState = playbackState,
            onBack = onBack,
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onSkipNext = onSkipNext,
            onSkipPrevious = onSkipPrevious,
            onToggleFavorite = onToggleFavorite,
            onCycleRepeat = onCycleRepeat,
            onToggleShuffle = onToggleShuffle,
            onOpenSpeed = { showSpeedSheet = true },
            onOpenAbBookmarks = { showAbBookmarksSheet = true },
            onOpenQueue = { showQueueSheet = true },
            onOpenEqualizer = onOpenEqualizer,
            onOpenInfo = { showInfoDialog = true },
            modifier = modifier
        )
    }

    if (showTracksSheet) {
        TracksBottomSheet(
            audioTracks = playbackState.audioTracks,
            subtitleTracks = playbackState.subtitleTracks,
            onSelectAudio = onSelectAudioTrack,
            onSelectSubtitle = onSelectSubtitleTrack,
            onDisableSubtitles = onDisableSubtitles,
            onLoadExternalSubtitle = onLoadExternalSubtitle,
            onDismiss = { showTracksSheet = false }
        )
    }

    if (showSpeedSheet) {
        SpeedPitchBottomSheet(
            speed = playbackState.playbackSpeed,
            pitch = playbackState.playbackPitch,
            onSpeedChange = onSpeedChange,
            onPitchChange = onPitchChange,
            onDismiss = { showSpeedSheet = false }
        )
    }

    if (showAbBookmarksSheet) {
        AbLoopAndBookmarksSheet(
            currentPositionMs = playbackState.currentPositionMs,
            abStartMs = playbackState.abLoopStartMs,
            abEndMs = playbackState.abLoopEndMs,
            bookmarks = bookmarks,
            onSetA = onSetPointA,
            onSetB = onSetPointB,
            onClearAb = onClearAbLoop,
            onAddBookmark = onAddBookmark,
            onSeekTo = onSeekTo,
            onDeleteBookmark = onDeleteBookmark,
            onDismiss = { showAbBookmarksSheet = false }
        )
    }

    if (showQueueSheet) {
        QueueBottomSheet(
            queue = playbackState.queue,
            currentIndex = playbackState.currentIndex,
            onJumpTo = onJumpQueueIndex,
            onRemoveAt = onRemoveQueueIndex,
            onDismiss = { showQueueSheet = false }
        )
    }

    if (showInfoDialog) {
        MediaTechnicalInfoDialog(
            media = media,
            techInfo = onFetchTechInfo(),
            onDismiss = { showInfoDialog = false }
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoPlayerSurfaceUi(
    player: Player?,
    playbackState: PlaybackUiState,
    preferences: UserPreferences,
    isInPipMode: Boolean,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenTracks: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenAbBookmarks: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val view = LocalView.current
    val strings = LocalAppStrings.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var videoZoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var hudMessage by remember { mutableStateOf<String?>(null) }
    var hudIconType by remember { mutableIntStateOf(0) }
    var hudFraction by remember { mutableFloatStateOf(-1f) }
    var gestureSeq by remember { mutableIntStateOf(0) }

    var isSeeking by remember { mutableStateOf(false) }
    var seekPreviewMs by remember { mutableLongStateOf(0L) }

    val latestPosMs by rememberUpdatedState(playbackState.currentPositionMs)
    val latestDurMs by rememberUpdatedState(playbackState.durationMs)

    val animatedZoom by animateFloatAsState(
        targetValue = videoZoom,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "video_zoom"
    )
    val animatedPan by animateOffsetAsState(
        targetValue = panOffset,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "video_pan"
    )

    DisposableEffect(playbackState.isPlaying) {
        view.keepScreenOn = playbackState.isPlaying
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(controlsVisible, playbackState.isPlaying, isLocked, isSeeking) {
        if (controlsVisible && playbackState.isPlaying && !isLocked && !isSeeking) {
            delay(4000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(gestureSeq) {
        if (gestureSeq > 0) {
            delay(950L)
            hudMessage = null
            hudFraction = -1f
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val boxWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boxHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        if (player != null) {
            ContentFrame(
                player = player,
                contentScale = playbackState.aspectRatioMode.contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = animatedZoom
                        scaleY = animatedZoom
                        translationX = animatedPan.x
                        translationY = animatedPan.y
                    }
            )
        }

        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked, preferences.skipSeconds) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                val skipMs = preferences.skipSeconds * 1000L
                                if (offset.x < boxWidthPx / 2f) {
                                    onSeekBy(-skipMs)
                                    hudIconType = 3
                                    hudFraction = -1f
                                    hudMessage = "-${preferences.skipSeconds}s"
                                } else {
                                    onSeekBy(skipMs)
                                    hudIconType = 3
                                    hudFraction = -1f
                                    hudMessage = "+${preferences.skipSeconds}s"
                                }
                                gestureSeq++
                            }
                        )
                    }
                    .pointerInput(isLocked, preferences.gestureControlsEnabled) {
                        if (!isLocked && preferences.gestureControlsEnabled) {
                            var dragStartX = 0f
                            var verticalMode = 0
                            var startBrightness = 0.5f
                            var startVol = 0
                            var seekAccumMs = 0L

                            detectDragGestures(
                                onDragStart = { start ->
                                    dragStartX = start.x
                                    verticalMode = 0
                                    seekAccumMs = 0L
                                    val lp = activity?.window?.attributes
                                    startBrightness = if (lp != null && lp.screenBrightness >= 0f) lp.screenBrightness else 0.5f
                                    startVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (verticalMode == 0) {
                                        verticalMode = if (abs(dragAmount.x) > abs(dragAmount.y)) 1
                                        else if (dragStartX < boxWidthPx / 2f) 2 else 3
                                    }
                                    when (verticalMode) {
                                        1 -> {
                                            seekAccumMs += (dragAmount.x / boxWidthPx * 90_000f).toLong()
                                            val target = (latestPosMs + seekAccumMs)
                                                .coerceIn(0L, latestDurMs.coerceAtLeast(0L))
                                            hudIconType = 3
                                            hudFraction = if (latestDurMs > 0L) (target.toFloat() / latestDurMs.toFloat()).coerceIn(0f, 1f) else -1f
                                            val sign = if (seekAccumMs >= 0) "+" else "-"
                                            hudMessage = "${formatDurationMs(target)} ($sign${abs(seekAccumMs / 1000)}s)"
                                            gestureSeq++
                                        }
                                        2 -> {
                                            val delta = -dragAmount.y / boxHeightPx
                                            startBrightness = (startBrightness + delta).coerceIn(0.05f, 1.0f)
                                            activity?.window?.let { win ->
                                                val lp = win.attributes
                                                lp.screenBrightness = startBrightness
                                                win.attributes = lp
                                            }
                                            hudIconType = 1
                                            hudFraction = startBrightness
                                            hudMessage = "${strings.brightnessLabel} ${(startBrightness * 100).toInt()}%"
                                            gestureSeq++
                                        }
                                        3 -> {
                                            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                            val stepsDelta = (-dragAmount.y / (boxHeightPx * 0.6f) * maxVol)
                                            if (abs(stepsDelta) >= 0.4f) {
                                                startVol = (startVol + stepsDelta.toInt()).coerceIn(0, maxVol)
                                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, startVol, 0)
                                            }
                                            val frac = startVol.toFloat() / maxVol.toFloat()
                                            hudIconType = 2
                                            hudFraction = frac
                                            hudMessage = "${strings.volumeLabel} ${(frac * 100).toInt()}%"
                                            gestureSeq++
                                        }
                                    }
                                },
                                onDragEnd = {
                                    if (verticalMode == 1 && abs(seekAccumMs) > 400L) {
                                        onSeekTo((latestPosMs + seekAccumMs).coerceIn(0L, latestDurMs.coerceAtLeast(0L)))
                                    }
                                }
                            )
                        }
                    }
                    .pointerInput(isLocked) {
                        if (!isLocked) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                if (abs(zoom - 1f) > 0.025f) {
                                    videoZoom = (videoZoom * zoom).coerceIn(1f, 3f)
                                    if (videoZoom <= 1.03f) {
                                        videoZoom = 1f
                                        panOffset = Offset.Zero
                                    }
                                } else if (videoZoom > 1.05f) {
                                    val maxPanX = (boxWidthPx * (videoZoom - 1f)) * 0.5f
                                    val maxPanY = (boxHeightPx * (videoZoom - 1f)) * 0.5f
                                    panOffset = Offset(
                                        (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                        (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                }
                            }
                        }
                    }
            )
        }

        // Frosted Glass Subtitles Capsule
        if (playbackState.activeCues.isNotEmpty()) {
            val subtitleText = playbackState.activeCues.mapNotNull { it.text?.toString() }.joinToString("\n")
            if (subtitleText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            bottom = if (controlsVisible && !isInPipMode) 148.dp else 28.dp,
                            start = 24.dp,
                            end = 24.dp
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0E19).copy(alpha = preferences.subtitleBgAlpha.coerceIn(0.25f, 0.9f)))
                        .border(0.7.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = subtitleText,
                        color = Color(preferences.subtitleTextColorHex),
                        fontSize = if (isInPipMode) 11.sp else preferences.subtitleFontSizeSp.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (playbackState.isBuffering) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .playerGlassOrb(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    strokeWidth = 3.dp,
                    color = AmberGold
                )
            }
        }

        // Frosted Glass Gesture HUD Pill
        AnimatedVisibility(
            visible = hudMessage != null && !isInPipMode,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .playerGlassPanel(RoundedCornerShape(22.dp), baseAlpha = 0.58f, highlightAlpha = 0.22f)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hudIconType == 1 || hudIconType == 2) {
                        Icon(
                            imageVector = if (hudIconType == 1) Icons.Default.Brightness6 else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (hudIconType == 1) AmberGold else ElectricCyan
                        )
                    }
                    Text(
                        text = hudMessage ?: "",
                        style = MonoTimeStyle.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                if (hudFraction in 0f..1f) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hudFraction)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(AmberGold, ElectricCyan)))
                        )
                    }
                }
            }
        }

        // Zoom Reset Glass Pill when zoomed in
        AnimatedVisibility(
            visible = videoZoom > 1.05f && !isLocked && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .playerGlassPanel(CircleShape, baseAlpha = 0.56f)
                    .clickable {
                        videoZoom = 1f
                        panOffset = Offset.Zero
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.CenterFocusWeak, null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = "${String.format(Locale.US, "%.1f", videoZoom)}x",
                    style = MonoTimeStyle,
                    color = Color.White
                )
            }
        }

        // Frosted Unlock Screen Pill
        if (isLocked && !isInPipMode) {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .playerGlassPanel(CircleShape, baseAlpha = 0.60f, highlightAlpha = 0.22f)
                        .clickable { isLocked = false }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                        .testTag("unlock_controls_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.LockOpen, null, tint = AmberGold)
                    Text(strings.unlockScreen, color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Main Video Frosted Glass Overlay
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPipMode,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            ) {
                // Frosted Top Glass Toolbar Pill
                AnimatedVisibility(
                    visible = controlsVisible && !isLocked,
                    enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) { -it / 2 } + fadeIn(),
                    exit = slideOutVertically { -it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .playerGlassPanel(RoundedCornerShape(22.dp), baseAlpha = 0.46f, highlightAlpha = 0.18f)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playbackState.currentMedia?.title ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (playbackState.videoSize.width > 0) {
                                    Text(
                                        text = "${playbackState.videoSize.width}x${playbackState.videoSize.height}",
                                        style = MonoTimeStyle,
                                        color = ElectricCyan
                                    )
                                }
                                if (playbackState.playbackSpeed != 1f) {
                                    Text(
                                        text = "${playbackState.playbackSpeed}x",
                                        style = MonoTimeStyle,
                                        color = AmberGold
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onOpenTracks, modifier = Modifier.testTag("video_tracks_btn")) {
                            Icon(Icons.Default.Subtitles, strings.subtitleTracks, tint = Color.White)
                        }
                        IconButton(onClick = onOpenSpeed, modifier = Modifier.testTag("video_speed_btn")) {
                            Icon(Icons.Default.Speed, strings.speedControl, tint = Color.White)
                        }
                        IconButton(onClick = onEnterPip, modifier = Modifier.testTag("video_pip_btn")) {
                            Icon(Icons.Default.PictureInPictureAlt, strings.pipMode, tint = Color.White)
                        }
                        IconButton(onClick = {
                            activity?.let { act ->
                                val isLand = act.resources.configuration.orientation ==
                                    android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                act.requestedOrientation = if (isLand) {
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                }
                            }
                        }) {
                            Icon(Icons.Default.ScreenRotation, strings.rotateScreen, tint = Color.White)
                        }
                    }
                }

                // Center Frosted Glass Transport Orbs
                AnimatedVisibility(
                    visible = controlsVisible && !isLocked,
                    enter = scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f)) + fadeIn(),
                    exit = scaleOut(targetScale = 0.9f) + fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(26.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .playerGlassOrb(baseAlpha = 0.48f)
                                .clickable { onSeekBy(-preferences.skipSeconds * 1000L) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Replay10, "Rewind", tint = Color.White, modifier = Modifier.size(30.dp))
                        }

                        // Frosted Luminous Glass Ring around Play/Pause
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .playerGlassOrb(baseAlpha = 0.36f)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AmberGold, ElectricCyan)))
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("video_play_pause_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color(0xFF0A0D16),
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .playerGlassOrb(baseAlpha = 0.48f)
                                .clickable { onSeekBy(preferences.skipSeconds * 1000L) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Forward10, "Forward", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                }

                // Bottom Frosted Glass Dock with Smooth Scrubbing Slider
                AnimatedVisibility(
                    visible = controlsVisible && !isLocked,
                    enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .playerGlassPanel(RoundedCornerShape(24.dp), baseAlpha = 0.52f, highlightAlpha = 0.18f)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        val dur = playbackState.durationMs.coerceAtLeast(1L)
                        val displayPos = if (isSeeking) seekPreviewMs else playbackState.currentPositionMs

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDurationMs(displayPos),
                                style = MonoTimeStyle,
                                color = AmberGold
                            )
                            Text(
                                text = formatDurationMs(playbackState.durationMs),
                                style = MonoTimeStyle,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Slider(
                            value = displayPos.toFloat().coerceIn(0f, dur.toFloat()),
                            onValueChange = {
                                isSeeking = true
                                seekPreviewMs = it.toLong()
                            },
                            onValueChangeFinished = {
                                val target = seekPreviewMs
                                isSeeking = false
                                onSeekTo(target)
                            },
                            valueRange = 0f..dur.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = AmberGold,
                                activeTrackColor = AmberGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                            ),
                            modifier = Modifier.testTag("video_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row {
                                IconButton(onClick = { isLocked = true }) {
                                    Icon(Icons.Default.Lock, strings.lockScreen, tint = Color.White)
                                }
                                IconButton(onClick = onCycleAspectRatio) {
                                    Icon(Icons.Default.AspectRatio, strings.aspectRatio, tint = Color.White)
                                }
                                IconButton(onClick = onOpenAbBookmarks) {
                                    Icon(
                                        Icons.Default.Bookmark,
                                        strings.bookmarks,
                                        tint = if (playbackState.abLoopStartMs != null) AmberGold else Color.White
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = onSkipPrevious) {
                                    Icon(Icons.Default.SkipPrevious, "Previous", tint = Color.White)
                                }
                                IconButton(onClick = onSkipNext) {
                                    Icon(Icons.Default.SkipNext, "Next", tint = Color.White)
                                }
                                IconButton(onClick = onToggleFavorite) {
                                    Icon(
                                        imageVector = if (playbackState.currentMedia?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = strings.tabFavorites,
                                        tint = if (playbackState.currentMedia?.isFavorite == true) MaterialTheme.colorScheme.tertiary else Color.White
                                    )
                                }
                                IconButton(onClick = onOpenQueue) {
                                    Icon(Icons.AutoMirrored.Filled.QueueMusic, strings.queue, tint = Color.White)
                                }
                                IconButton(onClick = onOpenInfo) {
                                    Icon(Icons.Default.Info, strings.mediaInfo, tint = Color.White)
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
private fun AudioPlayerStageUi(
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenAbBookmarks: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val media = playbackState.currentMedia ?: return

    // Continuous smooth frame-driven rotation & spectrum phase (never snaps back to 0 on pause)
    var discRotation by remember { mutableFloatStateOf(0f) }
    var pulsePhase by remember { mutableFloatStateOf(0f) }
    val spectrumActivity by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 1f else 0.16f,
        animationSpec = tween(durationMillis = 360),
        label = "spectrum_activity"
    )
    val tonearmAngle by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 22f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 210f),
        label = "tonearm_angle"
    )

    LaunchedEffect(playbackState.isPlaying) {
        if (!playbackState.isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((nanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    discRotation = (discRotation + 26f * dtSec) % 360f
                    pulsePhase = (pulsePhase + 4.2f * dtSec) % (Math.PI.toFloat() * 2f)
                }
                lastNanos = nanos
            }
        }
    }

    var isSeeking by remember { mutableStateOf(false) }
    var seekPreviewMs by remember { mutableLongStateOf(0L) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070A13))
    ) {
        // Blurred Ambient Artwork Layer for Rich Glass Refraction
        val backdropModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.fillMaxSize().blur(52.dp)
        } else {
            Modifier.fillMaxSize()
        }
        Image(
            painter = painterResource(id = R.drawable.img_audio_disc_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.36f,
            modifier = backdropModifier
        )

        // Atmospheric Dark Scrim + Ambient Radial Spotlights
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0E1B).copy(alpha = 0.58f),
                            Color(0xFF080C17).copy(alpha = 0.72f),
                            Color(0xFF060911).copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        AmberGold.copy(alpha = if (playbackState.isPlaying) 0.24f else 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.33f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.33f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        ElectricCyan.copy(alpha = if (playbackState.isPlaying) 0.18f else 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.52f),
                    radius = size.width * 0.56f
                ),
                radius = size.width * 0.56f,
                center = Offset(size.width * 0.2f, size.height * 0.52f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Frosted Glass Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .playerGlassPanel(RoundedCornerShape(22.dp), baseAlpha = 0.40f, highlightAlpha = 0.16f)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("audio_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.nowPlaying.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberGold
                    )
                    if (playbackState.sleepTimerRemainingSec > 0) {
                        Text(
                            text = "${strings.sleepTimer}: ${playbackState.sleepTimerRemainingSec / 60}m",
                            style = MonoTimeStyle,
                            color = ElectricCyan
                        )
                    }
                }
                IconButton(onClick = onOpenInfo) {
                    Icon(Icons.Default.Info, contentDescription = strings.mediaInfo, tint = Color.White)
                }
            }

            // Glass Vinyl Turntable Stage + Animated Tonearm
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // Outer Frosted Glass Turntable Platter
                Box(
                    modifier = Modifier
                        .size(268.dp)
                        .playerGlassOrb(baseAlpha = 0.30f)
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(
                                listOf(
                                    AmberGold.copy(alpha = 0.72f),
                                    ElectricCyan.copy(alpha = 0.72f),
                                    Color.White.copy(alpha = 0.40f),
                                    AmberGold.copy(alpha = 0.72f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(234.dp)
                            .clip(CircleShape)
                            .graphicsLayer { rotationZ = discRotation },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_audio_disc_art),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Center metallic spindle hole
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0C101B))
                                .border(2.dp, AmberGold.copy(alpha = 0.85f), CircleShape)
                        )
                    }

                    // Diagonal Static Glass Specular Glint across Platter
                    Canvas(modifier = Modifier.fillMaxSize().clip(CircleShape)) {
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.20f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(size.width * 0.12f, size.height * 0.16f),
                            end = Offset(size.width * 0.56f, size.height * 0.52f),
                            strokeWidth = 34.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Animated Turntable Tonearm overlay
                Canvas(
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-14).dp, y = 12.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.78f, 0.16f)
                            rotationZ = tonearmAngle
                        }
                ) {
                    val pivot = Offset(size.width * 0.78f, size.height * 0.16f)
                    val elbow = Offset(size.width * 0.66f, size.height * 0.62f)
                    val tip = Offset(size.width * 0.34f, size.height * 0.90f)

                    drawCircle(color = Color(0xFF1F273F), radius = 14.dp.toPx(), center = pivot)
                    drawCircle(color = AmberGold, radius = 6.dp.toPx(), center = pivot)
                    drawLine(
                        color = Color(0xFFE3E9FA),
                        start = pivot,
                        end = elbow,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFE3E9FA),
                        start = elbow,
                        end = tip,
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        color = ElectricCyan,
                        topLeft = Offset(tip.x - 6.dp.toPx(), tip.y - 4.dp.toPx()),
                        size = Size(12.dp.toPx(), 16.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }

            // Dual-Mirrored Neon Spectrum Visualizer
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(vertical = 4.dp)
            ) {
                val barCount = 32
                val gap = 5f
                val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
                val midY = size.height * 0.62f
                for (i in 0 until barCount) {
                    val wave = abs(sin(pulsePhase + i * 0.42f) * cos(pulsePhase * 0.5f + i * 0.2f))
                    val amp = (0.14f + 0.86f * wave * spectrumActivity).coerceIn(0.14f, 1f)
                    val upH = midY * amp
                    val downH = (size.height - midY) * amp * 0.75f
                    val x = i * (barW + gap)
                    val color = if (i < barCount / 2) AmberGold else ElectricCyan
                    drawRoundRect(
                        color = color.copy(alpha = 0.92f),
                        topLeft = Offset(x, midY - upH),
                        size = Size(barW, upH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = color.copy(alpha = 0.26f),
                        topLeft = Offset(x, midY + 2f),
                        size = Size(barW, downH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            // Frosted Glass Control Deck (Track Title + Smooth Scrubber + Transport + Tools)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .playerGlassPanel(RoundedCornerShape(28.dp), baseAlpha = 0.48f, highlightAlpha = 0.16f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = media.artist.ifBlank { strings.unknownArtist },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("audio_fav_btn")) {
                        Icon(
                            imageVector = if (media.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = strings.tabFavorites,
                            tint = if (media.isFavorite) MaterialTheme.colorScheme.tertiary else Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                // Smooth Scrubbing Timeline Slider
                Column {
                    val dur = playbackState.durationMs.coerceAtLeast(1L)
                    val displayPos = if (isSeeking) seekPreviewMs else playbackState.currentPositionMs
                    Slider(
                        value = displayPos.toFloat().coerceIn(0f, dur.toFloat()),
                        onValueChange = {
                            isSeeking = true
                            seekPreviewMs = it.toLong()
                        },
                        onValueChangeFinished = {
                            val target = seekPreviewMs
                            isSeeking = false
                            onSeekTo(target)
                        },
                        valueRange = 0f..dur.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = AmberGold,
                            activeTrackColor = AmberGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.testTag("audio_seek_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatDurationMs(displayPos), style = MonoTimeStyle, color = AmberGold)
                        Text(formatDurationMs(playbackState.durationMs), style = MonoTimeStyle, color = Color.White.copy(alpha = 0.8f))
                    }
                }

                // Primary Glass Transport Orbs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("audio_shuffle_btn")) {
                        Icon(
                            Icons.Default.Shuffle,
                            strings.shuffleMode,
                            tint = if (playbackState.shuffleEnabled) AmberGold else Color.White.copy(alpha = 0.7f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .playerGlassOrb(baseAlpha = 0.40f)
                            .clickable(onClick = onSkipPrevious),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .playerGlassOrb(baseAlpha = 0.34f)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AmberGold, ElectricCyan)))
                            .clickable(onClick = onTogglePlayPause)
                            .testTag("audio_play_pause_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color(0xFF0A0D16),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .playerGlassOrb(baseAlpha = 0.40f)
                            .clickable(onClick = onSkipNext),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = onCycleRepeat, modifier = Modifier.testTag("audio_repeat_btn")) {
                        val icon = if (playbackState.repeatMode == RepeatModeUi.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
                        Icon(
                            icon,
                            strings.repeatMode,
                            tint = if (playbackState.repeatMode != RepeatModeUi.OFF) ElectricCyan else Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                // Studio Tool Glass Pill Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .playerGlassPanel(RoundedCornerShape(18.dp), baseAlpha = 0.34f, highlightAlpha = 0.12f, borderWidth = 0.7.dp)
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenEqualizer, modifier = Modifier.testTag("audio_eq_btn")) {
                        Icon(Icons.Default.GraphicEq, strings.equalizerTitle, tint = ElectricCyan)
                    }
                    IconButton(onClick = onOpenSpeed, modifier = Modifier.testTag("audio_speed_btn")) {
                        Icon(Icons.Default.Speed, strings.speedControl, tint = Color.White)
                    }
                    IconButton(onClick = onOpenAbBookmarks, modifier = Modifier.testTag("audio_ab_btn")) {
                        Icon(
                            Icons.Default.Loop,
                            strings.abLoop,
                            tint = if (playbackState.abLoopStartMs != null) AmberGold else Color.White.copy(alpha = 0.75f)
                        )
                    }
                    IconButton(onClick = onOpenQueue, modifier = Modifier.testTag("audio_queue_btn")) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, strings.queue, tint = Color.White)
                    }
                }
            }
        }
    }
}
