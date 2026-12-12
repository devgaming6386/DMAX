package com.example.data.model

import androidx.compose.ui.layout.ContentScale

enum class MediaType {
    VIDEO,
    AUDIO,
    STREAM_VIDEO,
    STREAM_AUDIO;

    val isVideo: Boolean
        get() = this == VIDEO || this == STREAM_VIDEO

    val isStream: Boolean
        get() = this == STREAM_VIDEO || this == STREAM_AUDIO
}

enum class SortOption {
    TITLE,
    RECENT,
    DURATION,
    MOST_PLAYED
}

enum class AspectRatioMode(val contentScale: ContentScale) {
    FIT(ContentScale.Fit),
    CROP(ContentScale.Crop),
    FILL(ContentScale.FillBounds)
}

enum class RepeatModeUi {
    OFF,
    ONE,
    ALL
}

data class TrackOptionUi(
    val id: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean,
    val isSupported: Boolean
)

data class EqBandUi(
    val index: Int,
    val centerFreqHz: Int,
    val levelMb: Int,
    val minLevelMb: Int,
    val maxLevelMb: Int
)

data class EqPresetUi(
    val id: Int,
    val name: String,
    val bandGainsMb: List<Int>
)

data class MediaTechnicalInfo(
    val title: String,
    val uri: String,
    val mimeType: String,
    val durationMs: Long,
    val resolution: String,
    val audioCodec: String,
    val videoCodec: String,
    val bitrateBps: Int,
    val sampleRateHz: Int,
    val channelCount: Int
)
