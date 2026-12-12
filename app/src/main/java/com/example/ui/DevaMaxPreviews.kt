package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.data.local.MediaItemEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistWithMedia
import com.example.data.model.EqBandUi
import com.example.data.model.EqPresetUi
import com.example.data.model.MediaType
import com.example.data.model.SortOption
import com.example.data.prefs.UserPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.englishStrings
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.DevaMaxTheme
import com.example.viewmodel.SectionSubFilter

private val previewSongs = listOf(
    MediaItemEntity(
        id = 1L,
        uri = "content://media/external/audio/1",
        title = "Ambient Horizon (Studio Master)",
        artist = "DevaMax Acoustic Lab",
        album = "Reference Audio",
        mediaType = MediaType.AUDIO,
        durationMs = 215_000L,
        lastPositionMs = 48_000L,
        isFavorite = true,
        isBuiltInSample = true
    )
)

private val previewVideos = listOf(
    MediaItemEntity(
        id = 2L,
        uri = "content://media/external/video/2",
        title = "Crystal Horizon 4K HDR",
        artist = "DevaMax Cinema",
        mediaType = MediaType.VIDEO,
        durationMs = 412_000L,
        resolution = "3840x2160",
        lastPositionMs = 92_000L
    )
)

@Composable
private fun PreviewShell(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppStrings provides englishStrings(),
        LocalAppLanguage provides AppLanguage.ENGLISH
    ) {
        DevaMaxTheme(themeMode = AppThemeMode.DARK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                content()
            }
        }
    }
}

@Preview(name = "Launch Splash", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DevaMaxLaunchOverlayPreview() {
    PreviewShell {
        DevaMaxLaunchOverlay(appName = "DevaMax")
    }
}

@Preview(name = "Videos Crystal Glass", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun VideosScreenPreview() {
    PreviewShell {
        VideosScreen(
            videoItems = previewVideos,
            continueVideos = previewVideos,
            currentMediaId = 2L,
            searchQuery = "",
            selectedFilter = SectionSubFilter.ALL,
            sortOption = SortOption.RECENT,
            onSearchQueryChange = {},
            onFilterChange = {},
            onSortChange = {},
            onPlayMedia = {},
            onPlayAll = {},
            onShuffleAll = {},
            onPickVideo = {},
            onOpenVideoStream = {},
            onToggleFavorite = {},
            onPlayNext = {},
            onAddToQueue = {},
            onAddToPlaylist = {},
            onShowInfo = {},
            onDeleteMedia = {}
        )
    }
}

@Preview(name = "Songs Crystal Glass", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SongsScreenPreview() {
    PreviewShell {
        SongsScreen(
            songItems = previewSongs,
            continueSongs = previewSongs,
            currentMediaId = 1L,
            searchQuery = "",
            selectedFilter = SectionSubFilter.ALL,
            sortOption = SortOption.RECENT,
            onSearchQueryChange = {},
            onFilterChange = {},
            onSortChange = {},
            onPlayMedia = {},
            onPlayAll = {},
            onShuffleAll = {},
            onPickSong = {},
            onOpenAudioStream = {},
            onToggleFavorite = {},
            onPlayNext = {},
            onAddToQueue = {},
            onAddToPlaylist = {},
            onShowInfo = {},
            onDeleteMedia = {}
        )
    }
}

@Preview(name = "Playlists", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PlaylistsScreenPreview() {
    PreviewShell {
        PlaylistsScreen(
            playlists = listOf(
                PlaylistWithMedia(
                    playlist = PlaylistEntity(id = 1L, name = "Late Night Acoustic"),
                    items = previewSongs
                )
            ),
            onCreatePlaylist = {},
            onRenamePlaylist = { _, _ -> },
            onDeletePlaylist = {},
            onPlayPlaylist = { _, _, _ -> },
            onRemoveFromPlaylist = { _, _ -> }
        )
    }
}

@Preview(name = "Equalizer", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EqualizerScreenPreview() {
    PreviewShell {
        EqualizerScreen(
            eqEnabled = true,
            bands = listOf(
                EqBandUi(0, 60, 450, -1500, 1500),
                EqBandUi(1, 230, 200, -1500, 1500),
                EqBandUi(2, 910, -100, -1500, 1500),
                EqBandUi(3, 3600, 250, -1500, 1500),
                EqBandUi(4, 14000, 400, -1500, 1500)
            ),
            presets = listOf(
                EqPresetUi(0, "Flat", listOf(0, 0, 0, 0, 0)),
                EqPresetUi(1, "Bass Boost", listOf(600, 400, 0, -100, 0)),
                EqPresetUi(2, "Cinema", listOf(450, 200, -100, 250, 400))
            ),
            selectedPresetId = 2,
            bassStrength = 420,
            virtualizerStrength = 340,
            preampGainMb = 300,
            playbackSpeed = 1.0f,
            playbackPitch = 1.0f,
            sleepRemainingSec = 0,
            sleepAfterTrack = false,
            onToggleEq = {},
            onSelectPreset = {},
            onUpdateBand = { _, _ -> },
            onBassChange = {},
            onVirtualizerChange = {},
            onPreampChange = {},
            onSpeedChange = {},
            onPitchChange = {},
            onSetSleepMinutes = {},
            onToggleSleepEndOfTrack = {}
        )
    }
}

@Preview(name = "Settings", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenPreview() {
    PreviewShell {
        SettingsScreen(
            preferences = UserPreferences(),
            onSelectLanguage = {},
            onSelectTheme = {},
            onSetSkipSeconds = {},
            onSetAutoResume = {},
            onSetAutoPlayNext = {},
            onSetGestureControls = {},
            onSetBackgroundPlay = {},
            onUpdateSubtitleStyle = { _, _, _ -> },
            onClearHistory = {}
        )
    }
}
