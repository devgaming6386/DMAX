package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.Cue
import androidx.media3.common.util.UnstableApi
import com.example.data.local.BookmarkEntity
import com.example.data.local.DevaMaxDatabase
import com.example.data.local.MediaItemEntity
import com.example.data.local.PlaylistWithMedia
import com.example.data.model.AspectRatioMode
import com.example.data.model.EqBandUi
import com.example.data.model.EqPresetUi
import com.example.data.model.MediaTechnicalInfo
import com.example.data.model.MediaType
import com.example.data.model.RepeatModeUi
import com.example.data.model.SortOption
import com.example.data.model.TrackOptionUi
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesRepository
import com.example.data.repository.MediaRepository
import com.example.i18n.AppLanguage
import com.example.player.AudioFxEngine
import com.example.player.PlaybackService
import com.example.player.PlayerSessionBridge
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

enum class SectionSubFilter {
    ALL,
    FAVORITES,
    STREAMS
}

data class PlaybackUiState(
    val currentMedia: MediaItemEntity? = null,
    val queue: List<MediaItemEntity> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val repeatMode: RepeatModeUi = RepeatModeUi.OFF,
    val shuffleEnabled: Boolean = false,
    val aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    val abLoopStartMs: Long? = null,
    val abLoopEndMs: Long? = null,
    val sleepTimerRemainingSec: Int = 0,
    val sleepAfterCurrentTrack: Boolean = false,
    val activeCues: List<Cue> = emptyList(),
    val audioTracks: List<TrackOptionUi> = emptyList(),
    val subtitleTracks: List<TrackOptionUi> = emptyList(),
    val videoSize: VideoSize = VideoSize.UNKNOWN,
    val playerError: String? = null
)

class DevaMaxViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = DevaMaxDatabase.getInstance(appContext)
    private val repository = MediaRepository(appContext, database.devaMaxDao())
    private val prefsRepo = UserPreferencesRepository(appContext)
    private val audioFxEngine = AudioFxEngine()

    val userPreferences: StateFlow<UserPreferences> = prefsRepo.preferences.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        UserPreferences()
    )

    val allMedia: StateFlow<List<MediaItemEntity>> = repository.allMedia.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val continueVideos: StateFlow<List<MediaItemEntity>> = repository.continuePlaying
        .combine(MutableStateFlow(Unit)) { items, _ -> items.filter { it.mediaType.isVideo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val continueSongs: StateFlow<List<MediaItemEntity>> = repository.continuePlaying
        .combine(MutableStateFlow(Unit)) { items, _ -> items.filter { !it.mediaType.isVideo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistWithMedia>> = repository.playlists.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _videoSearchQuery = MutableStateFlow("")
    val videoSearchQuery: StateFlow<String> = _videoSearchQuery.asStateFlow()

    private val _videoSubFilter = MutableStateFlow(SectionSubFilter.ALL)
    val videoSubFilter: StateFlow<SectionSubFilter> = _videoSubFilter.asStateFlow()

    private val _videoSortOption = MutableStateFlow(SortOption.RECENT)
    val videoSortOption: StateFlow<SortOption> = _videoSortOption.asStateFlow()

    private val _songSearchQuery = MutableStateFlow("")
    val songSearchQuery: StateFlow<String> = _songSearchQuery.asStateFlow()

    private val _songSubFilter = MutableStateFlow(SectionSubFilter.ALL)
    val songSubFilter: StateFlow<SectionSubFilter> = _songSubFilter.asStateFlow()

    private val _songSortOption = MutableStateFlow(SortOption.RECENT)
    val songSortOption: StateFlow<SortOption> = _songSortOption.asStateFlow()

    val videoItems: StateFlow<List<MediaItemEntity>> = combine(
        allMedia,
        _videoSearchQuery,
        _videoSubFilter,
        _videoSortOption
    ) { items, query, filter, sort ->
        filterAndSortSection(items.filter { it.mediaType.isVideo }, query, filter, sort)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val songItems: StateFlow<List<MediaItemEntity>> = combine(
        allMedia,
        _songSearchQuery,
        _songSubFilter,
        _songSortOption
    ) { items, query, filter, sort ->
        filterAndSortSection(items.filter { !it.mediaType.isVideo }, query, filter, sort)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun filterAndSortSection(
        sectionItems: List<MediaItemEntity>,
        query: String,
        filter: SectionSubFilter,
        sort: SortOption
    ): List<MediaItemEntity> {
        val q = query.trim()
        val filtered = sectionItems.filter { item ->
            val matchesFilter = when (filter) {
                SectionSubFilter.ALL -> true
                SectionSubFilter.FAVORITES -> item.isFavorite
                SectionSubFilter.STREAMS -> item.mediaType.isStream
            }
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.artist.contains(q, ignoreCase = true) ||
                item.album.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
        return when (sort) {
            SortOption.TITLE -> filtered.sortedBy { it.title.lowercase(Locale.ROOT) }
            SortOption.RECENT -> filtered.sortedByDescending { it.addedAt }
            SortOption.DURATION -> filtered.sortedByDescending { it.durationMs }
            SortOption.MOST_PLAYED -> filtered.sortedByDescending { it.playCount }
        }
    }

    private val _playbackState = MutableStateFlow(PlaybackUiState())
    val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

    private val _activePlayer = MutableStateFlow<Player?>(null)
    val activePlayer: StateFlow<Player?> = _activePlayer.asStateFlow()

    private val _eqBands = MutableStateFlow(audioFxEngine.buildUiBands(listOf(0, 0, 0, 0, 0)))
    val eqBands: StateFlow<List<EqBandUi>> = _eqBands.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _importStatusMessage = MutableStateFlow<String?>(null)
    val importStatusMessage: StateFlow<String?> = _importStatusMessage.asStateFlow()

    val eqPresets: List<EqPresetUi> = audioFxEngine.builtInPresets

    private var positionJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var lastSavedPosTickMs: Long = 0L
    private var lastAutoRefreshMs: Long = 0L

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.value = _playbackState.value.copy(isPlaying = isPlaying)
            if (!isPlaying) {
                saveCurrentProgressNow()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = _activePlayer.value ?: return
            val buffering = playbackState == Player.STATE_BUFFERING
            val dur = player.duration.takeIf { it > 0L } ?: _playbackState.value.durationMs
            _playbackState.value = _playbackState.value.copy(
                isBuffering = buffering,
                durationMs = dur
            )
            val current = _playbackState.value.currentMedia
            if (playbackState == Player.STATE_READY && current != null && dur > 0L) {
                val vs = player.videoSize
                val res = if (vs.width > 0 && vs.height > 0) "${vs.width}x${vs.height}" else current.resolution
                if (current.durationMs != dur || current.resolution != res) {
                    viewModelScope.launch {
                        repository.updateMediaSpecs(current.id, dur, res)
                    }
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val player = _activePlayer.value ?: return
            val idx = player.currentMediaItemIndex
            val queue = _playbackState.value.queue
            val matched = queue.getOrNull(idx)
                ?: mediaItem?.mediaId?.toLongOrNull()?.let { id -> queue.firstOrNull { it.id == id } }

            if (_playbackState.value.sleepAfterCurrentTrack &&
                reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO
            ) {
                player.pause()
                _playbackState.value = _playbackState.value.copy(sleepAfterCurrentTrack = false)
            }

            _playbackState.value = _playbackState.value.copy(
                currentMedia = matched,
                currentIndex = if (idx in queue.indices) idx else _playbackState.value.currentIndex,
                durationMs = player.duration.takeIf { it > 0L } ?: (matched?.durationMs ?: 0L),
                abLoopStartMs = null,
                abLoopEndMs = null,
                playerError = null
            )
            matched?.let { item ->
                viewModelScope.launch { repository.recordPlay(item.id) }
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            parseTracks(tracks)
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            _playbackState.value = _playbackState.value.copy(videoSize = videoSize)
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            val mode = when (repeatMode) {
                Player.REPEAT_MODE_ONE -> RepeatModeUi.ONE
                Player.REPEAT_MODE_ALL -> RepeatModeUi.ALL
                else -> RepeatModeUi.OFF
            }
            _playbackState.value = _playbackState.value.copy(repeatMode = mode)
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playbackState.value = _playbackState.value.copy(shuffleEnabled = shuffleModeEnabled)
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _playbackState.value = _playbackState.value.copy(
                playbackSpeed = playbackParameters.speed,
                playbackPitch = playbackParameters.pitch
            )
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackState.value = _playbackState.value.copy(
                isBuffering = false,
                playerError = error.localizedMessage ?: "Playback error"
            )
        }
    }

    init {
        viewModelScope.launch {
            repository.seedBuiltInSamplesIfEmpty()
            refreshLibraryInternal(showUpToDateMessage = false)
        }
        viewModelScope.launch(Dispatchers.Main) {
            runCatching { connectToPlaybackService() }
        }
        observePlayerBridge()
        observeEqPreferences()
        startPositionTicker()
    }

    private fun connectToPlaybackService() {
        val player = PlayerSessionBridge.getOrCreatePlayer(appContext)
        player.addListener(playerListener)
        _activePlayer.value = player
        parseTracks(player.currentTracks)
    }

    private fun ensurePlaybackServiceStarted() {
        val serviceIntent = Intent(appContext, PlaybackService::class.java)
        runCatching {
            ContextCompat.startForegroundService(appContext, serviceIntent)
        }.onFailure {
            runCatching { appContext.startService(serviceIntent) }
        }
    }

    private fun observePlayerBridge() {
        viewModelScope.launch {
            PlayerSessionBridge.cues.collectLatest { cues ->
                _playbackState.value = _playbackState.value.copy(activeCues = cues)
            }
        }
        viewModelScope.launch {
            PlayerSessionBridge.tracks.collectLatest { tracks ->
                parseTracks(tracks)
            }
        }
        viewModelScope.launch {
            PlayerSessionBridge.videoSize.collectLatest { size ->
                _playbackState.value = _playbackState.value.copy(videoSize = size)
            }
        }
        viewModelScope.launch {
            PlayerSessionBridge.audioSessionId.collectLatest { sessionId ->
                if (sessionId > 0) {
                    val prefs = userPreferences.value
                    val gains = parseEqGains(prefs.eqCustomGainsCsv)
                    val bands = audioFxEngine.attachToSession(
                        audioSessionId = sessionId,
                        enabled = prefs.eqEnabled,
                        bandGainsMb = gains,
                        bassStrength = prefs.bassBoostStrength,
                        virtualizerStrength = prefs.virtualizerStrength,
                        preampGainMb = prefs.preampGainMb
                    )
                    _eqBands.value = bands
                }
            }
        }
    }

    private fun observeEqPreferences() {
        viewModelScope.launch {
            userPreferences.collectLatest { prefs ->
                val gains = parseEqGains(prefs.eqCustomGainsCsv)
                val sessionId = PlayerSessionBridge.audioSessionId.value
                if (sessionId > 0) {
                    val bands = audioFxEngine.attachToSession(
                        audioSessionId = sessionId,
                        enabled = prefs.eqEnabled,
                        bandGainsMb = gains,
                        bassStrength = prefs.bassBoostStrength,
                        virtualizerStrength = prefs.virtualizerStrength,
                        preampGainMb = prefs.preampGainMb
                    )
                    _eqBands.value = bands
                } else {
                    _eqBands.value = audioFxEngine.buildUiBands(gains)
                }
            }
        }
    }

    private fun startPositionTicker() {
        positionJob?.cancel()
        positionJob = viewModelScope.launch {
            while (isActive) {
                val player = _activePlayer.value
                val playing = player?.isPlaying == true
                if (player != null) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration.takeIf { it > 0L } ?: _playbackState.value.durationMs
                    val current = _playbackState.value
                    if (current.currentPositionMs != pos ||
                        current.durationMs != dur ||
                        current.isPlaying != playing
                    ) {
                        _playbackState.value = current.copy(
                            currentPositionMs = pos,
                            durationMs = dur,
                            isPlaying = playing
                        )
                    }

                    val a = current.abLoopStartMs
                    val b = current.abLoopEndMs
                    if (a != null && b != null && b > a && pos >= b && playing) {
                        player.seekTo(a)
                    }

                    val now = System.currentTimeMillis()
                    if (playing && now - lastSavedPosTickMs >= 3000L) {
                        lastSavedPosTickMs = now
                        current.currentMedia?.let { media ->
                            repository.savePosition(media.id, pos)
                        }
                    }
                }
                delay(if (playing) 100L else 350L)
            }
        }
    }

    fun observeBookmarks(mediaId: Long): Flow<List<BookmarkEntity>> =
        repository.observeBookmarks(mediaId)

    fun setVideoSearchQuery(query: String) {
        _videoSearchQuery.value = query
    }

    fun setVideoSubFilter(filter: SectionSubFilter) {
        _videoSubFilter.value = filter
    }

    fun setVideoSortOption(option: SortOption) {
        _videoSortOption.value = option
    }

    fun setSongSearchQuery(query: String) {
        _songSearchQuery.value = query
    }

    fun setSongSubFilter(filter: SectionSubFilter) {
        _songSubFilter.value = filter
    }

    fun setSongSortOption(option: SortOption) {
        _songSortOption.value = option
    }

    fun clearImportStatus() {
        _importStatusMessage.value = null
    }

    fun importMediaUris(uris: List<Uri>, preferredIsVideo: Boolean? = null, autoPlayFirst: Boolean = false) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = uris.map { uri ->
                repository.importLocalUri(uri, preferredIsVideo)
            }
            if (imported.isNotEmpty()) {
                if (imported.any { it.mediaType.isVideo }) {
                    _videoSubFilter.value = SectionSubFilter.ALL
                }
                if (imported.any { !it.mediaType.isVideo }) {
                    _songSubFilter.value = SectionSubFilter.ALL
                }
                _importStatusMessage.value = "${imported.size} media item(s) added"
            }
            if (autoPlayFirst && imported.isNotEmpty()) {
                val firstItem = imported.first()
                val sameTypeQueue = repository.allMedia.first()
                    .filter { it.mediaType.isVideo == firstItem.mediaType.isVideo }
                playMedia(firstItem, sameTypeQueue)
            }
        }
    }

    fun markMediaPromptSeen() {
        viewModelScope.launch {
            prefsRepo.setHasSeenMediaPrompt(true)
        }
    }

    fun refreshLibraryOnResume() {
        val now = System.currentTimeMillis()
        if (_isScanning.value || now - lastAutoRefreshMs < 8_000L) return
        viewModelScope.launch {
            val added = refreshLibraryInternal(showUpToDateMessage = false)
            if (added > 0) {
                _importStatusMessage.value = "$added new media file(s) loaded"
            }
        }
    }

    private suspend fun refreshLibraryInternal(showUpToDateMessage: Boolean): Int {
        lastAutoRefreshMs = System.currentTimeMillis()
        var totalAdded = 0
        totalAdded += runCatching { repository.scanAccessibleMediaStore() }.getOrDefault(0)
        val activePersisted = runCatching {
            appContext.contentResolver.persistedUriPermissions
                .filter { it.isReadPermission }
                .map { it.uri.toString() }
                .toSet()
        }.getOrNull()
        val folders = prefsRepo.preferences.first().linkedFolderUris
        folders.forEach { folderStr ->
            if (activePersisted != null && folderStr !in activePersisted) {
                prefsRepo.removeLinkedFolderUri(folderStr)
            } else {
                totalAdded += runCatching {
                    repository.scanDocumentTree(folderStr.toUri())
                }.getOrDefault(0)
            }
        }
        if (totalAdded > 0) {
            _videoSubFilter.value = SectionSubFilter.ALL
            _songSubFilter.value = SectionSubFilter.ALL
        }
        if (showUpToDateMessage) {
            _importStatusMessage.value = if (totalAdded > 0) {
                "$totalAdded new media file(s) added"
            } else {
                "All linked folders are up to date"
            }
        }
        return totalAdded
    }

    fun linkAndScanFolder(treeUri: Uri) {
        viewModelScope.launch {
            _isScanning.value = true
            try {
                prefsRepo.setHasSeenMediaPrompt(true)
                prefsRepo.addLinkedFolderUri(treeUri.toString())
                val added = repository.scanDocumentTree(treeUri)
                _videoSubFilter.value = SectionSubFilter.ALL
                _songSubFilter.value = SectionSubFilter.ALL
                _importStatusMessage.value = if (added > 0) {
                    "$added media file(s) found & added"
                } else {
                    "Folder linked • Library is up to date"
                }
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun rescanLinkedFolders() {
        viewModelScope.launch {
            _isScanning.value = true
            try {
                refreshLibraryInternal(showUpToDateMessage = true)
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun unlinkFolder(uriString: String) {
        viewModelScope.launch {
            prefsRepo.removeLinkedFolderUri(uriString)
        }
    }

    fun addAndPlayStream(url: String, title: String, isVideoStream: Boolean, autoPlay: Boolean = true) {
        if (url.isBlank()) return
        viewModelScope.launch {
            val item = repository.addStreamUrl(url, title, isVideoStream)
            if (autoPlay) {
                val all = repository.allMedia.first()
                playMedia(item, all)
            }
        }
    }

    fun handleIncomingViewUri(uri: Uri, mimeType: String?) {
        val isVideo = mimeType?.startsWith("video/") == true ||
            uri.toString().endsWith(".mp4", ignoreCase = true) ||
            uri.toString().endsWith(".mkv", ignoreCase = true) ||
            uri.toString().endsWith(".webm", ignoreCase = true)
        viewModelScope.launch {
            val item = if (uri.scheme == "http" || uri.scheme == "https") {
                repository.addStreamUrl(uri.toString(), uri.lastPathSegment ?: "Stream", isVideo)
            } else {
                repository.importLocalUri(uri, isVideo)
            }
            playMedia(item, listOf(item))
        }
    }

    fun playMedia(item: MediaItemEntity, queueSource: List<MediaItemEntity>? = null) {
        viewModelScope.launch {
            val player = _activePlayer.value ?: PlayerSessionBridge.getOrCreatePlayer(appContext)
            val queue = if (!queueSource.isNullOrEmpty()) queueSource else listOf(item)
            val startIndex = queue.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
            val mediaItems = queue.map { toMedia3Item(it) }
            val startPos = if (userPreferences.value.autoResume && item.lastPositionMs > 2000L &&
                (item.durationMs <= 0L || item.lastPositionMs < item.durationMs - 3000L)
            ) {
                item.lastPositionMs
            } else {
                0L
            }

            _playbackState.value = _playbackState.value.copy(
                currentMedia = item,
                queue = queue,
                currentIndex = startIndex,
                durationMs = item.durationMs,
                currentPositionMs = startPos,
                abLoopStartMs = null,
                abLoopEndMs = null,
                playerError = null
            )

            player.setMediaItems(mediaItems, startIndex, startPos)
            player.prepare()
            player.play()
            ensurePlaybackServiceStarted()
            repository.recordPlay(item.id)
        }
    }

    fun togglePlayPause() {
        val player = _activePlayer.value ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
            ensurePlaybackServiceStarted()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = _activePlayer.value ?: return
        val maxDur = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val clamped = positionMs.coerceIn(0L, maxDur)
        player.seekTo(clamped)
        _playbackState.value = _playbackState.value.copy(currentPositionMs = clamped)
    }

    fun seekBy(deltaMs: Long) {
        val player = _activePlayer.value ?: return
        seekTo(player.currentPosition + deltaMs)
    }

    fun skipNext() {
        val player = _activePlayer.value ?: return
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
        }
    }

    fun skipPrevious() {
        val player = _activePlayer.value ?: return
        if (player.currentPosition > 3000L || !player.hasPreviousMediaItem()) {
            player.seekTo(0L)
        } else {
            player.seekToPreviousMediaItem()
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val player = _activePlayer.value ?: return
        if (index in _playbackState.value.queue.indices) {
            player.seekToDefaultPosition(index)
            player.play()
        }
    }

    fun playNextInQueue(item: MediaItemEntity) {
        val player = _activePlayer.value ?: return
        val currentQueue = _playbackState.value.queue.toMutableList()
        if (currentQueue.isEmpty()) {
            playMedia(item, listOf(item))
            return
        }
        val insertIdx = (player.currentMediaItemIndex + 1).coerceIn(0, currentQueue.size)
        currentQueue.add(insertIdx, item)
        player.addMediaItem(insertIdx, toMedia3Item(item))
        _playbackState.value = _playbackState.value.copy(queue = currentQueue)
    }

    fun addToQueue(item: MediaItemEntity) {
        val player = _activePlayer.value ?: return
        val currentQueue = _playbackState.value.queue.toMutableList()
        if (currentQueue.isEmpty()) {
            playMedia(item, listOf(item))
            return
        }
        currentQueue.add(item)
        player.addMediaItem(toMedia3Item(item))
        _playbackState.value = _playbackState.value.copy(queue = currentQueue)
    }

    fun removeFromQueue(index: Int) {
        val player = _activePlayer.value ?: return
        val currentQueue = _playbackState.value.queue.toMutableList()
        if (index !in currentQueue.indices || currentQueue.size <= 1) return
        currentQueue.removeAt(index)
        player.removeMediaItem(index)
        _playbackState.value = _playbackState.value.copy(
            queue = currentQueue,
            currentIndex = player.currentMediaItemIndex
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        val player = _activePlayer.value ?: return
        val clamped = speed.coerceIn(0.25f, 3.0f)
        player.playbackParameters = PlaybackParameters(clamped, _playbackState.value.playbackPitch)
        _playbackState.value = _playbackState.value.copy(playbackSpeed = clamped)
    }

    fun setPlaybackPitch(pitch: Float) {
        val player = _activePlayer.value ?: return
        val clamped = pitch.coerceIn(0.5f, 1.5f)
        player.playbackParameters = PlaybackParameters(_playbackState.value.playbackSpeed, clamped)
        _playbackState.value = _playbackState.value.copy(playbackPitch = clamped)
    }

    fun cycleRepeatMode() {
        val player = _activePlayer.value ?: return
        val next = when (_playbackState.value.repeatMode) {
            RepeatModeUi.OFF -> Player.REPEAT_MODE_ALL
            RepeatModeUi.ALL -> Player.REPEAT_MODE_ONE
            RepeatModeUi.ONE -> Player.REPEAT_MODE_OFF
        }
        player.repeatMode = next
    }

    fun toggleShuffle() {
        val player = _activePlayer.value ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    fun cycleAspectRatio() {
        val values = AspectRatioMode.entries
        val next = values[(_playbackState.value.aspectRatioMode.ordinal + 1) % values.size]
        _playbackState.value = _playbackState.value.copy(aspectRatioMode = next)
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _playbackState.value = _playbackState.value.copy(aspectRatioMode = mode)
    }

    fun setPointA() {
        val pos = _activePlayer.value?.currentPosition ?: _playbackState.value.currentPositionMs
        _playbackState.value = _playbackState.value.copy(abLoopStartMs = pos)
    }

    fun setPointB() {
        val pos = _activePlayer.value?.currentPosition ?: _playbackState.value.currentPositionMs
        val a = _playbackState.value.abLoopStartMs ?: 0L
        if (pos > a) {
            _playbackState.value = _playbackState.value.copy(abLoopEndMs = pos)
        }
    }

    fun clearAbLoop() {
        _playbackState.value = _playbackState.value.copy(abLoopStartMs = null, abLoopEndMs = null)
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _playbackState.value = _playbackState.value.copy(
                sleepTimerRemainingSec = 0,
                sleepAfterCurrentTrack = false
            )
            return
        }
        val totalSec = minutes * 60
        _playbackState.value = _playbackState.value.copy(
            sleepTimerRemainingSec = totalSec,
            sleepAfterCurrentTrack = false
        )
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSec
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                _playbackState.value = _playbackState.value.copy(sleepTimerRemainingSec = remaining)
            }
            if (remaining <= 0) {
                _activePlayer.value?.pause()
            }
        }
    }

    fun toggleSleepAfterCurrentTrack() {
        sleepTimerJob?.cancel()
        val next = !_playbackState.value.sleepAfterCurrentTrack
        _playbackState.value = _playbackState.value.copy(
            sleepTimerRemainingSec = 0,
            sleepAfterCurrentTrack = next
        )
    }

    fun attachExternalSubtitle(subtitleUri: Uri) {
        val current = _playbackState.value.currentMedia ?: return
        val player = _activePlayer.value ?: return
        viewModelScope.launch {
            val uriStr = subtitleUri.toString()
            repository.updateSubtitleUri(current.id, uriStr)
            val updated = current.copy(subtitleUri = uriStr)
            val updatedQueue = _playbackState.value.queue.map {
                if (it.id == updated.id) updated else it
            }
            val pos = player.currentPosition
            val wasPlaying = player.isPlaying
            val idx = _playbackState.value.currentIndex.coerceAtLeast(0)
            _playbackState.value = _playbackState.value.copy(
                currentMedia = updated,
                queue = updatedQueue
            )
            player.setMediaItems(updatedQueue.map { toMedia3Item(it) }, idx, pos)
            player.prepare()
            if (wasPlaying) player.play()
        }
    }

    fun selectTrackOption(trackType: Int, option: TrackOptionUi) {
        val player = _activePlayer.value ?: return
        val tracks = player.currentTracks
        val group = tracks.groups.getOrNull(option.groupIndex) ?: return
        val override = TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex)
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(trackType, false)
            .setOverrideForType(override)
            .build()
    }

    fun disableTrackType(trackType: Int) {
        val player = _activePlayer.value ?: return
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(trackType, true)
            .build()
    }

    @OptIn(UnstableApi::class)
    private fun parseTracks(tracks: Tracks) {
        val audioList = mutableListOf<TrackOptionUi>()
        val subList = mutableListOf<TrackOptionUi>()

        tracks.groups.forEachIndexed { gIdx, group ->
            val type = group.type
            if (type != C.TRACK_TYPE_AUDIO && type != C.TRACK_TYPE_TEXT) return@forEachIndexed
            for (tIdx in 0 until group.length) {
                val fmt = group.getTrackFormat(tIdx)
                val lang = fmt.language?.let { code ->
                    Locale.forLanguageTag(code).displayName.ifBlank { code }
                }
                val labelParts = listOfNotNull(
                    fmt.label?.takeIf { it.isNotBlank() },
                    lang?.takeIf { it.isNotBlank() },
                    if (type == C.TRACK_TYPE_AUDIO && fmt.channelCount > 0) "${fmt.channelCount}ch" else null
                )
                val label = labelParts.distinct().joinToString(" • ").ifBlank {
                    if (type == C.TRACK_TYPE_AUDIO) "Audio Track ${audioList.size + 1}"
                    else "Subtitle ${subList.size + 1}"
                }
                val item = TrackOptionUi(
                    id = "${gIdx}_$tIdx",
                    groupIndex = gIdx,
                    trackIndex = tIdx,
                    label = label,
                    language = fmt.language,
                    isSelected = group.isTrackSelected(tIdx),
                    isSupported = group.isTrackSupported(tIdx)
                )
                if (type == C.TRACK_TYPE_AUDIO) audioList.add(item) else subList.add(item)
            }
        }
        _playbackState.value = _playbackState.value.copy(
            audioTracks = audioList,
            subtitleTracks = subList
        )
    }

    @OptIn(UnstableApi::class)
    fun getCurrentMediaTechnicalInfo(): MediaTechnicalInfo? {
        val current = _playbackState.value.currentMedia ?: return null
        val player = _activePlayer.value
        val tracks = player?.currentTracks ?: Tracks.EMPTY
        var vCodec = ""
        var aCodec = ""
        var bitrate = 0
        var sampleRate = 0
        var channels = 0
        var resolution = current.resolution

        tracks.groups.forEach { group ->
            for (i in 0 until group.length) {
                if (group.isTrackSelected(i)) {
                    val f = group.getTrackFormat(i)
                    if (group.type == C.TRACK_TYPE_VIDEO) {
                        vCodec = f.codecs ?: f.sampleMimeType ?: ""
                        if (f.width > 0 && f.height > 0) resolution = "${f.width}x${f.height}"
                        if (f.bitrate > 0) bitrate += f.bitrate
                    } else if (group.type == C.TRACK_TYPE_AUDIO) {
                        aCodec = f.codecs ?: f.sampleMimeType ?: ""
                        if (f.sampleRate > 0) sampleRate = f.sampleRate
                        if (f.channelCount > 0) channels = f.channelCount
                        if (f.bitrate > 0) bitrate += f.bitrate
                    }
                }
            }
        }
        return MediaTechnicalInfo(
            title = current.title,
            uri = current.uri,
            mimeType = current.mimeType,
            durationMs = _playbackState.value.durationMs.takeIf { it > 0L } ?: current.durationMs,
            resolution = resolution,
            audioCodec = aCodec,
            videoCodec = vCodec,
            bitrateBps = bitrate,
            sampleRateHz = sampleRate,
            channelCount = channels
        )
    }

    fun toggleFavorite(item: MediaItemEntity) {
        viewModelScope.launch {
            val next = !item.isFavorite
            repository.toggleFavorite(item.id, next)
            val current = _playbackState.value.currentMedia
            if (current?.id == item.id) {
                _playbackState.value = _playbackState.value.copy(
                    currentMedia = current.copy(isFavorite = next)
                )
            }
        }
    }

    fun deleteMedia(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.deleteMedia(item.id)
        }
    }

    fun createPlaylist(name: String, initialMediaId: Long? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val pid = repository.createPlaylist(name)
            if (initialMediaId != null) {
                repository.addToPlaylist(pid, initialMediaId)
            }
        }
    }

    fun renamePlaylist(playlistId: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.renamePlaylist(playlistId, name) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addToPlaylist(playlistId: Long, mediaId: Long) {
        viewModelScope.launch { repository.addToPlaylist(playlistId, mediaId) }
    }

    fun removeFromPlaylist(playlistId: Long, mediaId: Long) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, mediaId) }
    }

    fun addBookmark(mediaId: Long, positionMs: Long, label: String) {
        viewModelScope.launch { repository.addBookmark(mediaId, positionMs, label) }
    }

    fun deleteBookmark(bookmarkId: Long) {
        viewModelScope.launch { repository.deleteBookmark(bookmarkId) }
    }

    // EQ & Audio FX
    fun setEqEnabled(enabled: Boolean) {
        val prefs = userPreferences.value
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = enabled,
                presetId = prefs.eqPresetId,
                gainsCsv = prefs.eqCustomGainsCsv,
                bassStrength = prefs.bassBoostStrength,
                virtualizerStrength = prefs.virtualizerStrength,
                preampGainMb = prefs.preampGainMb
            )
        }
    }

    fun selectEqPreset(preset: EqPresetUi) {
        val prefs = userPreferences.value
        val bandCount = _eqBands.value.size.coerceAtLeast(5)
        val gains = List(bandCount) { idx -> preset.bandGainsMb.getOrElse(idx) { 0 } }
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = prefs.eqEnabled,
                presetId = preset.id,
                gainsCsv = gains.joinToString(","),
                bassStrength = prefs.bassBoostStrength,
                virtualizerStrength = prefs.virtualizerStrength,
                preampGainMb = prefs.preampGainMb
            )
        }
    }

    fun updateEqBand(bandIndex: Int, levelMb: Int) {
        val prefs = userPreferences.value
        val current = _eqBands.value.map { it.levelMb }.toMutableList()
        if (bandIndex in current.indices) {
            current[bandIndex] = levelMb
        }
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = prefs.eqEnabled,
                presetId = 10, // Custom
                gainsCsv = current.joinToString(","),
                bassStrength = prefs.bassBoostStrength,
                virtualizerStrength = prefs.virtualizerStrength,
                preampGainMb = prefs.preampGainMb
            )
        }
    }

    fun setBassBoost(strength: Int) {
        val prefs = userPreferences.value
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = prefs.eqEnabled,
                presetId = prefs.eqPresetId,
                gainsCsv = prefs.eqCustomGainsCsv,
                bassStrength = strength.coerceIn(0, 1000),
                virtualizerStrength = prefs.virtualizerStrength,
                preampGainMb = prefs.preampGainMb
            )
        }
    }

    fun setVirtualizer(strength: Int) {
        val prefs = userPreferences.value
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = prefs.eqEnabled,
                presetId = prefs.eqPresetId,
                gainsCsv = prefs.eqCustomGainsCsv,
                bassStrength = prefs.bassBoostStrength,
                virtualizerStrength = strength.coerceIn(0, 1000),
                preampGainMb = prefs.preampGainMb
            )
        }
    }

    fun setPreampGain(gainMb: Int) {
        val prefs = userPreferences.value
        viewModelScope.launch {
            prefsRepo.updateEqSettings(
                enabled = prefs.eqEnabled,
                presetId = prefs.eqPresetId,
                gainsCsv = prefs.eqCustomGainsCsv,
                bassStrength = prefs.bassBoostStrength,
                virtualizerStrength = prefs.virtualizerStrength,
                preampGainMb = gainMb.coerceIn(0, 1500)
            )
        }
    }

    // Settings mutations
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setSkipSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepo.setSkipSeconds(seconds) }
    }

    fun setAutoResume(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoResume(enabled) }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoPlayNext(enabled) }
    }

    fun setGestureControls(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setGestureControls(enabled) }
    }

    fun setBackgroundPlay(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBackgroundPlay(enabled) }
    }

    fun updateSubtitleStyle(fontSizeSp: Float, bgAlpha: Float, colorHex: Long) {
        viewModelScope.launch { prefsRepo.updateSubtitleStyle(fontSizeSp, bgAlpha, colorHex) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun onAppBackgrounded() {
        saveCurrentProgressNow()
        if (!userPreferences.value.backgroundPlayEnabled &&
            _playbackState.value.currentMedia?.mediaType?.isVideo == true
        ) {
            _activePlayer.value?.pause()
        }
    }

    private fun saveCurrentProgressNow() {
        val current = _playbackState.value.currentMedia ?: return
        val pos = _activePlayer.value?.currentPosition ?: _playbackState.value.currentPositionMs
        viewModelScope.launch {
            repository.savePosition(current.id, pos)
        }
    }

    private fun toMedia3Item(entity: MediaItemEntity): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(entity.title)
            .setArtist(entity.artist.ifBlank { "DevaMax" })
            .setAlbumTitle(entity.album)
            .build()

        val builder = MediaItem.Builder()
            .setMediaId(entity.id.toString())
            .setUri(entity.uri.toUri())
            .setMediaMetadata(metadata)

        if (!entity.subtitleUri.isNullOrBlank()) {
            val subUri = entity.subtitleUri.toUri()
            val subMime = if (entity.subtitleUri.endsWith(".vtt", ignoreCase = true)) {
                MimeTypes.TEXT_VTT
            } else {
                MimeTypes.APPLICATION_SUBRIP
            }
            val subConfig = MediaItem.SubtitleConfiguration.Builder(subUri)
                .setMimeType(subMime)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            builder.setSubtitleConfigurations(listOf(subConfig))
        }
        return builder.build()
    }

    private fun parseEqGains(csv: String): List<Int> {
        return csv.split(",").mapNotNull { it.trim().toIntOrNull() }
            .ifEmpty { listOf(0, 0, 0, 0, 0) }
    }

    override fun onCleared() {
        saveCurrentProgressNow()
        positionJob?.cancel()
        sleepTimerJob?.cancel()
        _activePlayer.value?.removeListener(playerListener)
        audioFxEngine.release()
        super.onCleared()
    }
}
