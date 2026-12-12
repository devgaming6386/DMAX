package com.example.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import com.example.data.model.EqBandUi
import com.example.data.model.EqPresetUi

class AudioFxEngine {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var boundSessionId: Int = 0

    private val defaultFreqs = listOf(60, 230, 910, 3600, 14000)

    val builtInPresets: List<EqPresetUi> = listOf(
        EqPresetUi(0, "Flat", listOf(0, 0, 0, 0, 0)),
        EqPresetUi(1, "Bass Boost", listOf(600, 400, 0, -100, 0)),
        EqPresetUi(2, "Cinema", listOf(450, 200, -100, 250, 400)),
        EqPresetUi(3, "Classical", listOf(400, 250, -100, 200, 450)),
        EqPresetUi(4, "Dance", listOf(550, 100, 250, 350, 300)),
        EqPresetUi(5, "Hip Hop", listOf(650, 350, -100, 150, 250)),
        EqPresetUi(6, "Jazz", listOf(350, 150, -150, 200, 400)),
        EqPresetUi(7, "Pop", listOf(-100, 250, 450, 250, -100)),
        EqPresetUi(8, "Rock", listOf(500, 250, -150, 300, 500)),
        EqPresetUi(9, "Vocal Clear", listOf(-250, 100, 450, 350, 100)),
        EqPresetUi(10, "Custom", listOf(0, 0, 0, 0, 0))
    )

    fun attachToSession(
        audioSessionId: Int,
        enabled: Boolean,
        bandGainsMb: List<Int>,
        bassStrength: Int,
        virtualizerStrength: Int,
        preampGainMb: Int
    ): List<EqBandUi> {
        if (audioSessionId <= 0) {
            return buildUiBands(bandGainsMb)
        }
        if (boundSessionId != audioSessionId) {
            release()
            boundSessionId = audioSessionId
            runCatching {
                equalizer = Equalizer(0, audioSessionId)
            }
            runCatching {
                bassBoost = BassBoost(0, audioSessionId)
            }
            runCatching {
                virtualizer = Virtualizer(0, audioSessionId)
            }
            runCatching {
                loudnessEnhancer = LoudnessEnhancer(audioSessionId)
            }
        }
        applySettings(enabled, bandGainsMb, bassStrength, virtualizerStrength, preampGainMb)
        return buildUiBands(bandGainsMb)
    }

    fun applySettings(
        enabled: Boolean,
        bandGainsMb: List<Int>,
        bassStrength: Int,
        virtualizerStrength: Int,
        preampGainMb: Int
    ) {
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = enabled
                val count = eq.numberOfBands.toInt()
                val minLevel = eq.bandLevelRange[0].toInt()
                val maxLevel = eq.bandLevelRange[1].toInt()
                for (i in 0 until count) {
                    val target = bandGainsMb.getOrElse(i) { 0 }.coerceIn(minLevel, maxLevel).toShort()
                    eq.setBandLevel(i.toShort(), target)
                }
            }
        }
        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = enabled && bassStrength > 0
                if (bb.strengthSupported) {
                    bb.setStrength(bassStrength.coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            virtualizer?.let { vz ->
                vz.enabled = enabled && virtualizerStrength > 0
                if (vz.strengthSupported) {
                    vz.setStrength(virtualizerStrength.coerceIn(0, 1000).toShort())
                }
            }
        }
        runCatching {
            loudnessEnhancer?.let { le ->
                le.enabled = enabled && preampGainMb > 0
                le.setTargetGain(preampGainMb.coerceIn(0, 1500))
            }
        }
    }

    fun buildUiBands(fallbackGains: List<Int>): List<EqBandUi> {
        val eq = equalizer
        if (eq != null) {
            val result = runCatching {
                val count = eq.numberOfBands.toInt().coerceAtLeast(1)
                val range = eq.bandLevelRange
                val min = range[0].toInt()
                val max = range[1].toInt()
                (0 until count).map { idx ->
                    val freqHz = eq.getCenterFreq(idx.toShort()) / 1000
                    EqBandUi(
                        index = idx,
                        centerFreqHz = freqHz,
                        levelMb = fallbackGains.getOrElse(idx) { eq.getBandLevel(idx.toShort()).toInt() }
                            .coerceIn(min, max),
                        minLevelMb = min,
                        maxLevelMb = max
                    )
                }
            }.getOrNull()
            if (!result.isNullOrEmpty()) return result
        }
        return defaultFreqs.mapIndexed { idx, freq ->
            EqBandUi(
                index = idx,
                centerFreqHz = freq,
                levelMb = fallbackGains.getOrElse(idx) { 0 }.coerceIn(-1500, 1500),
                minLevelMb = -1500,
                maxLevelMb = 1500
            )
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
        boundSessionId = 0
    }
}
