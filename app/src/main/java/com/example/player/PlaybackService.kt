package com.example.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PlayerSessionBridge {
    private val _audioSessionId = MutableStateFlow(0)
    val audioSessionId: StateFlow<Int> = _audioSessionId.asStateFlow()

    private val _cues = MutableStateFlow<List<Cue>>(emptyList())
    val cues: StateFlow<List<Cue>> = _cues.asStateFlow()

    private val _tracks = MutableStateFlow(Tracks.EMPTY)
    val tracks: StateFlow<Tracks> = _tracks.asStateFlow()

    private val _videoSize = MutableStateFlow(VideoSize.UNKNOWN)
    val videoSize: StateFlow<VideoSize> = _videoSize.asStateFlow()

    @Volatile
    private var sharedPlayer: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    fun getOrCreatePlayer(context: Context): ExoPlayer {
        sharedPlayer?.let { return it }
        synchronized(this) {
            sharedPlayer?.let { return it }
            val appCtx = context.applicationContext
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()

            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    15_000,
                    50_000,
                    1_200,
                    2_500
                )
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()

            val renderersFactory = DefaultRenderersFactory(appCtx)
                .setEnableDecoderFallback(true)

            val player = ExoPlayer.Builder(appCtx, renderersFactory)
                .setLoadControl(loadControl)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .setWakeMode(C.WAKE_MODE_LOCAL)
                .build()

            if (player.audioSessionId != C.AUDIO_SESSION_ID_UNSET) {
                _audioSessionId.value = player.audioSessionId
            }

            player.addListener(object : Player.Listener {
                override fun onAudioSessionIdChanged(audioSessionId: Int) {
                    _audioSessionId.value = audioSessionId
                }

                override fun onCues(cueGroup: CueGroup) {
                    _cues.value = cueGroup.cues
                }

                override fun onTracksChanged(tracks: Tracks) {
                    _tracks.value = tracks
                }

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    _videoSize.value = videoSize
                }
            })

            sharedPlayer = player
            return player
        }
    }

    fun releasePlayer() {
        synchronized(this) {
            sharedPlayer?.release()
            sharedPlayer = null
            _audioSessionId.value = 0
            _cues.value = emptyList()
            _tracks.value = Tracks.EMPTY
            _videoSize.value = VideoSize.UNKNOWN
        }
    }
}

class PlaybackService : Service() {

    private var platformMediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var isForegroundStarted = false

    private val syncListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlatformSessionAndNotification()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            updatePlatformSessionAndNotification()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePlatformSessionAndNotification()
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val player = PlayerSessionBridge.getOrCreatePlayer(this)
        exoPlayer = player
        player.addListener(syncListener)

        platformMediaSession = MediaSession(this, "DevaMaxMediaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    exoPlayer?.play()
                }

                override fun onPause() {
                    exoPlayer?.pause()
                }

                override fun onSkipToNext() {
                    exoPlayer?.let { p -> if (p.hasNextMediaItem()) p.seekToNextMediaItem() }
                }

                override fun onSkipToPrevious() {
                    exoPlayer?.let { p ->
                        if (p.currentPosition > 3000L || !p.hasPreviousMediaItem()) p.seekTo(0L)
                        else p.seekToPreviousMediaItem()
                    }
                }

                override fun onSeekTo(pos: Long) {
                    exoPlayer?.seekTo(pos)
                }

                override fun onStop() {
                    exoPlayer?.pause()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    isForegroundStarted = false
                    stopSelf()
                }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                exoPlayer?.let { p -> if (p.isPlaying) p.pause() else p.play() }
            }
            ACTION_PREV -> {
                exoPlayer?.let { p ->
                    if (p.currentPosition > 3000L || !p.hasPreviousMediaItem()) p.seekTo(0L)
                    else p.seekToPreviousMediaItem()
                }
            }
            ACTION_NEXT -> {
                exoPlayer?.let { p -> if (p.hasNextMediaItem()) p.seekToNextMediaItem() }
            }
            ACTION_STOP -> {
                exoPlayer?.pause()
                stopForeground(STOP_FOREGROUND_REMOVE)
                isForegroundStarted = false
                stopSelf()
                return START_NOT_STICKY
            }
        }
        updatePlatformSessionAndNotification()
        return START_STICKY
    }

    private fun updatePlatformSessionAndNotification() {
        val player = exoPlayer ?: return
        val session = platformMediaSession ?: return
        val item = player.currentMediaItem
        val title = item?.mediaMetadata?.title?.toString() ?: getString(R.string.app_name)
        val artist = item?.mediaMetadata?.artist?.toString() ?: "DevaMax"
        val duration = player.duration.takeIf { it > 0L } ?: 0L

        val stateCode = when {
            player.isPlaying -> PlaybackState.STATE_PLAYING
            player.playbackState == Player.STATE_BUFFERING -> PlaybackState.STATE_BUFFERING
            player.playbackState == Player.STATE_ENDED -> PlaybackState.STATE_STOPPED
            else -> PlaybackState.STATE_PAUSED
        }

        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP

        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(stateCode, player.currentPosition.coerceAtLeast(0L), player.playbackParameters.speed)
                .build()
        )
        session.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, duration)
                .build()
        )

        if (player.mediaItemCount == 0) return

        val notification = buildMediaNotification(title, artist, player.isPlaying, session.sessionToken)
        if (player.isPlaying) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                isForegroundStarted = true
            }
        } else if (isForegroundStarted) {
            val nm = getSystemService(NotificationManager::class.java)
            runCatching { nm?.notify(NOTIFICATION_ID, notification) }
            stopForeground(STOP_FOREGROUND_DETACH)
            isForegroundStarted = false
        }
    }

    private fun buildMediaNotification(
        title: String,
        artist: String,
        isPlaying: Boolean,
        token: MediaSession.Token
    ): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val prevAction = Notification.Action.Builder(
            android.R.drawable.ic_media_previous,
            "Previous",
            servicePendingIntent(ACTION_PREV, 1)
        ).build()

        val playPauseAction = Notification.Action.Builder(
            if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            if (isPlaying) "Pause" else "Play",
            servicePendingIntent(ACTION_PLAY_PAUSE, 2)
        ).build()

        val nextAction = Notification.Action.Builder(
            android.R.drawable.ic_media_next,
            "Next",
            servicePendingIntent(ACTION_NEXT, 3)
        ).build()

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setSmallIcon(R.drawable.ic_devamax_notif)
            .setContentTitle(title)
            .setContentText(artist)
            .setContentIntent(contentIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(token)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()
    }

    private fun servicePendingIntent(action: String, reqCode: Int): PendingIntent {
        val intent = Intent(this, PlaybackService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "DevaMax Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Media playback controls"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = exoPlayer
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        exoPlayer?.removeListener(syncListener)
        platformMediaSession?.run {
            isActive = false
            release()
        }
        platformMediaSession = null
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "devamax_playback"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_PLAY_PAUSE = "com.example.player.ACTION_PLAY_PAUSE"
        const val ACTION_PREV = "com.example.player.ACTION_PREV"
        const val ACTION_NEXT = "com.example.player.ACTION_NEXT"
        const val ACTION_STOP = "com.example.player.ACTION_STOP"
    }
}
