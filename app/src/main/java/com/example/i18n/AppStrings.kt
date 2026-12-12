package com.example.i18n

import androidx.compose.runtime.Immutable

@Immutable
data class AppStrings(
    val appName: String = "DevaMax",
    val navVideos: String = "Videos",
    val navSongs: String = "Songs",
    val navPlaylists: String = "Playlists",
    val navEqualizer: String = "Equalizer",
    val navSettings: String = "Settings",
    val tabAll: String = "All",
    val tabVideos: String = "Videos",
    val tabMusic: String = "Music",
    val tabFavorites: String = "Favorites",
    val tabStreams: String = "Streams",
    val searchHint: String = "Search videos, songs, artists...",
    val addMedia: String = "Add Media",
    val pickVideo: String = "Pick Video",
    val pickAudioOrFile: String = "Pick Audio / File",
    val addStreamUrl: String = "Stream URL",
    val streamUrlTitle: String = "Open Network Stream",
    val streamUrlHint: String = "https://... (MP4, MP3, M3U8, MPD)",
    val streamNameHint: String = "Title (Optional)",
    val streamTypeVideo: String = "Video Stream",
    val streamTypeAudio: String = "Audio Stream",
    val cancel: String = "Cancel",
    val playNow: String = "Play",
    val add: String = "Add",
    val save: String = "Save",
    val delete: String = "Delete",
    val rename: String = "Rename",
    val close: String = "Close",
    val ok: String = "OK",
    val reset: String = "Reset",
    val emptyLibraryTitle: String = "Your Cinema & Soundstage Awaits",
    val emptyLibrarySubtitle: String = "Import videos, lossless music, or paste an HLS/DASH stream URL to start.",
    val continuePlaying: String = "Continue Watching & Listening",
    val allMediaCount: String = "Media Collection",
    val sortBy: String = "Sort By",
    val sortTitle: String = "Name (A-Z)",
    val sortRecent: String = "Recently Added",
    val sortDuration: String = "Duration",
    val sortMostPlayed: String = "Most Played",
    val playAll: String = "Play All",
    val shuffleAll: String = "Shuffle",
    val playlistsTitle: String = "Playlists",
    val createPlaylist: String = "New Playlist",
    val playlistNameHint: String = "Playlist name",
    val emptyPlaylists: String = "No playlists yet. Create one to organize your favorite tracks and films.",
    val addToPlaylist: String = "Add to Playlist",
    val tracksCount: String = "items",
    val equalizerTitle: String = "Studio Equalizer",
    val eqEnabled: String = "Audio FX Engine",
    val eqPreset: String = "Preset",
    val bassBoost: String = "Bass Boost",
    val virtualizer3d: String = "3D Surround",
    val preampGain: String = "Volume Boost",
    val speedControl: String = "Playback Speed",
    val pitchControl: String = "Audio Pitch",
    val sleepTimer: String = "Sleep Timer",
    val sleepTimerOff: String = "Off",
    val sleepEndOfTrack: String = "End of track",
    val minutesShort: String = "min",
    val lockScreen: String = "Lock Controls",
    val unlockScreen: String = "Tap to Unlock",
    val aspectRatio: String = "Aspect Ratio",
    val aspectFit: String = "Fit",
    val aspectCrop: String = "Zoom",
    val aspectFill: String = "Stretch",
    val pipMode: String = "PiP Mode",
    val rotateScreen: String = "Rotate",
    val audioTracks: String = "Audio Track",
    val subtitleTracks: String = "Subtitles",
    val loadExternalSubtitle: String = "Load .SRT / .VTT File",
    val subtitleSize: String = "Subtitle Size",
    val subtitleSync: String = "Subtitle Sync",
    val subtitleOff: String = "Off",
    val abLoop: String = "A-B Loop",
    val setPointA: String = "Set A",
    val setPointB: String = "Set B",
    val clearLoop: String = "Clear A-B",
    val bookmarks: String = "Bookmarks",
    val addBookmark: String = "Add Bookmark",
    val bookmarkHint: String = "Chapter / Note",
    val queue: String = "Play Queue",
    val playNext: String = "Play Next",
    val mediaInfo: String = "Media Details",
    val backgroundPlay: String = "Background Audio",
    val repeatMode: String = "Repeat",
    val shuffleMode: String = "Shuffle",
    val brightnessLabel: String = "Brightness",
    val volumeLabel: String = "Volume",
    val settingsTitle: String = "Settings",
    val languageSetting: String = "App Language",
    val languageSubtitle: String = "24 World & Indian Languages",
    val searchLanguage: String = "Search language...",
    val themeSetting: String = "Appearance Theme",
    val themeDark: String = "Obsidian Dark",
    val themeAmoled: String = "AMOLED Black",
    val themeLight: String = "Daylight",
    val themeSystem: String = "System Default",
    val skipDurationSetting: String = "Double-Tap Seek",
    val autoResumeSetting: String = "Resume Playback",
    val autoPlayNextSetting: String = "Auto-Play Next",
    val gestureControlsSetting: String = "Swipe Volume & Brightness",
    val clearHistory: String = "Clear Watch History",
    val nowPlaying: String = "Now Playing",
    val noTrackLoaded: String = "Select any video or audio to play",
    val unknownArtist: String = "DevaMax Studio",
    val formatLabel: String = "Format",
    val durationLabel: String = "Duration",
    val sourceLabel: String = "Source",
    val resolutionLabel: String = "Resolution",
    val sampleBuiltIn: String = "Built-in Studio Sample",
    val scanFolder: String = "Scan Folder",
    val mediaAccessTitle: String = "Phone Media Access",
    val mediaAccessSubtitle: String = "Allow Movies & Music folders once for auto-sync, or pick multiple videos & songs from Downloads and anywhere.",
    val linkedFoldersCount: String = "Linked Folders",
    val rescanFolders: String = "Rescan",
    val openAppPermissions: String = "App Info & Notifications",
    val notificationPermission: String = "Playback Notification",
    val grantPermission: String = "Allow",
    val autoDiscoverTitle: String = "Load All Phone Videos & Songs",
    val autoDiscoverSubtitle: String = "Android uses safe folder access or the media picker instead of broad file permissions. Allow a folder below or select videos & songs directly.",
    val allowMoviesFolder: String = "Movies & Videos",
    val allowMusicFolder: String = "Music & Songs",
    val allowDcimFolder: String = "Camera / DCIM",
    val allowPicturesFolder: String = "Pictures / Status",
    val anyFolder: String = "Other Folder",
    val pickAnyVideos: String = "Select Videos (All Folders)",
    val pickAnyAudio: String = "Select Songs / Audio",
    val permissionsHubTitle: String = "Permissions & Media Hub",
    val permissionsHubBadge: String = "Permissions",
    val permissionGrantedLabel: String = "Allowed",
    val notNow: String = "Not Now"
) {
    val resolvedNavVideos: String get() = navVideos.ifBlank { tabVideos }
    val resolvedNavSongs: String get() = navSongs.ifBlank { tabMusic }
}

fun englishStrings(): AppStrings = AppStrings()

fun stringsForLanguage(language: AppLanguage): AppStrings {
    return when (language) {
        AppLanguage.ENGLISH -> englishStrings()
        AppLanguage.HINDI -> hindiStrings()
        AppLanguage.BENGALI -> bengaliStrings()
        AppLanguage.MARATHI -> marathiStrings()
        AppLanguage.TAMIL -> tamilStrings()
        AppLanguage.TELUGU -> teluguStrings()
        AppLanguage.GUJARATI -> gujaratiStrings()
        AppLanguage.KANNADA -> kannadaStrings()
        AppLanguage.MALAYALAM -> malayalamStrings()
        AppLanguage.PUNJABI -> punjabiStrings()
        AppLanguage.URDU -> urduStrings()
        AppLanguage.SPANISH -> spanishStrings()
        AppLanguage.FRENCH -> frenchStrings()
        AppLanguage.GERMAN -> germanStrings()
        AppLanguage.PORTUGUESE -> portugueseStrings()
        AppLanguage.ARABIC -> arabicStrings()
        AppLanguage.JAPANESE -> japaneseStrings()
        AppLanguage.KOREAN -> koreanStrings()
        AppLanguage.CHINESE -> chineseStrings()
        AppLanguage.RUSSIAN -> russianStrings()
        AppLanguage.ITALIAN -> italianStrings()
        AppLanguage.TURKISH -> turkishStrings()
        AppLanguage.INDONESIAN -> indonesianStrings()
        AppLanguage.THAI -> thaiStrings()
    }
}
