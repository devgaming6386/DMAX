package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.EqBandUi
import com.example.data.model.EqPresetUi
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.MonoTimeStyle
import com.example.util.formatFreqHz
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    eqEnabled: Boolean,
    bands: List<EqBandUi>,
    presets: List<EqPresetUi>,
    selectedPresetId: Int,
    bassStrength: Int,
    virtualizerStrength: Int,
    preampGainMb: Int,
    playbackSpeed: Float,
    playbackPitch: Float,
    sleepRemainingSec: Int,
    sleepAfterTrack: Boolean,
    onToggleEq: (Boolean) -> Unit,
    onSelectPreset: (EqPresetUi) -> Unit,
    onUpdateBand: (Int, Int) -> Unit,
    onBassChange: (Int) -> Unit,
    onVirtualizerChange: (Int) -> Unit,
    onPreampChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSetSleepMinutes: (Int) -> Unit,
    onToggleSleepEndOfTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Master Studio Console Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    )
                    .border(
                        0.8.dp,
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                            )
                        ),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.GraphicEq,
                                contentDescription = strings.equalizerTitle,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = strings.equalizerTitle,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = strings.eqEnabled,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    Switch(
                        checked = eqEnabled,
                        onCheckedChange = onToggleEq,
                        modifier = Modifier.testTag("eq_master_switch")
                    )
                }
            }
        }

        // EQ Presets Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.eqPreset,
                    style = MaterialTheme.typography.titleMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets, key = { it.id }) { preset ->
                        val selected = preset.id == selectedPresetId
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    CircleShape
                                )
                                .clickable { onSelectPreset(preset) }
                                .padding(horizontal = 15.dp, vertical = 8.dp)
                                .testTag("eq_preset_${preset.id}")
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Frequency Response Curve + Vertical Console Faders
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EqCurveVisualizer(
                        bands = bands,
                        enabled = eqEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(
                                0.6.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                RoundedCornerShape(16.dp)
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bands.forEach { band ->
                            VerticalEqFader(
                                band = band,
                                enabled = eqEnabled,
                                onLevelChange = { onUpdateBand(band.index, it) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("eq_band_slider_${band.index}")
                            )
                        }
                    }
                }
            }
        }

        // Rotary Arc Gauges + Fine Sliders (Bass Boost, 3D Surround, Preamp)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StudioArcGauge(
                            label = strings.bassBoost,
                            valueText = "${bassStrength / 10}%",
                            fraction = bassStrength / 1000f,
                            accent = MaterialTheme.colorScheme.primary,
                            enabled = eqEnabled
                        )
                        StudioArcGauge(
                            label = strings.virtualizer3d,
                            valueText = "${virtualizerStrength / 10}%",
                            fraction = virtualizerStrength / 1000f,
                            accent = MaterialTheme.colorScheme.secondary,
                            enabled = eqEnabled
                        )
                        StudioArcGauge(
                            label = strings.preampGain,
                            valueText = "+${preampGainMb / 100}dB",
                            fraction = preampGainMb / 1500f,
                            accent = MaterialTheme.colorScheme.tertiary,
                            enabled = eqEnabled
                        )
                    }

                    FxSliderRow(
                        label = strings.bassBoost,
                        valueText = "${bassStrength / 10}%",
                        value = bassStrength.toFloat(),
                        range = 0f..1000f,
                        enabled = eqEnabled,
                        onValueChange = { onBassChange(it.roundToInt()) }
                    )
                    FxSliderRow(
                        label = strings.virtualizer3d,
                        valueText = "${virtualizerStrength / 10}%",
                        value = virtualizerStrength.toFloat(),
                        range = 0f..1000f,
                        enabled = eqEnabled,
                        onValueChange = { onVirtualizerChange(it.roundToInt()) }
                    )
                    FxSliderRow(
                        label = strings.preampGain,
                        valueText = "+${preampGainMb / 100} dB",
                        value = preampGainMb.toFloat(),
                        range = 0f..1500f,
                        enabled = eqEnabled,
                        onValueChange = { onPreampChange(it.roundToInt()) }
                    )
                }
            }
        }

        // Speed & Pitch Control
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Speed, null, tint = MaterialTheme.colorScheme.secondary)
                        Text(strings.speedControl, style = MaterialTheme.typography.titleMedium)
                    }
                    FxSliderRow(
                        label = strings.speedControl,
                        valueText = String.format("%.2fx", playbackSpeed),
                        value = playbackSpeed,
                        range = 0.25f..3.0f,
                        enabled = true,
                        onValueChange = onSpeedChange
                    )
                    FxSliderRow(
                        label = strings.pitchControl,
                        valueText = String.format("%.2fx", playbackPitch),
                        value = playbackPitch,
                        range = 0.5f..1.5f,
                        enabled = true,
                        onValueChange = onPitchChange
                    )
                }
            }
        }

        // Sleep Timer Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        0.8.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Timer, null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.sleepTimer, style = MaterialTheme.typography.titleMedium)
                        }
                        if (sleepRemainingSec > 0) {
                            Text(
                                text = String.format("%02d:%02d", sleepRemainingSec / 60, sleepRemainingSec % 60),
                                style = MonoTimeStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val minutesList = listOf(0, 5, 10, 15, 30, 45, 60)
                        items(minutesList) { min ->
                            FilterChip(
                                selected = if (min == 0) sleepRemainingSec == 0 && !sleepAfterTrack else false,
                                onClick = { onSetSleepMinutes(min) },
                                label = {
                                    Text(if (min == 0) strings.sleepTimerOff else "$min ${strings.minutesShort}")
                                }
                            )
                        }
                        item {
                            FilterChip(
                                selected = sleepAfterTrack,
                                onClick = onToggleSleepEndOfTrack,
                                label = { Text(strings.sleepEndOfTrack) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalEqFader(
    band: EqBandUi,
    enabled: Boolean,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val dbVal = band.levelMb / 100f
    val span = (band.maxLevelMb - band.minLevelMb).coerceAtLeast(1)
    val norm = ((band.levelMb - band.minLevelMb).toFloat() / span.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = String.format("%+.0f", dbVal),
            style = MonoTimeStyle,
            color = if (enabled) primary else MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .width(44.dp)
                .weight(1f)
                .pointerInput(band.index, band.minLevelMb, band.maxLevelMb, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val frac = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        val level = (band.minLevelMb + frac * span).roundToInt()
                        onLevelChange(level)
                    }
                }
                .pointerInput(band.index, band.minLevelMb, band.maxLevelMb, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures { change, _ ->
                        change.consume()
                        val frac = (1f - (change.position.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        val level = (band.minLevelMb + frac * span).roundToInt()
                        onLevelChange(level)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackW = 8.dp.toPx()
                val centerX = size.width / 2f
                val topPad = 10.dp.toPx()
                val bottomPad = 10.dp.toPx()
                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val thumbY = topPad + (1f - norm) * usableH
                val midY = topPad + usableH / 2f

                // Track background
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(centerX - trackW / 2f, topPad),
                    size = Size(trackW, usableH),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )

                // Active fill from center or bottom
                val fillTop = minOf(thumbY, midY)
                val fillHeight = kotlin.math.abs(thumbY - midY).coerceAtLeast(2f)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        if (enabled) listOf(primary, secondary) else listOf(Color.Gray, Color.Gray)
                    ),
                    topLeft = Offset(centerX - trackW / 2f, fillTop),
                    size = Size(trackW, fillHeight),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )

                // Center 0dB tick
                drawLine(
                    color = Color.White.copy(alpha = 0.35f),
                    start = Offset(centerX - 12.dp.toPx(), midY),
                    end = Offset(centerX + 12.dp.toPx(), midY),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Glowing fader cap
                if (enabled) {
                    drawCircle(
                        color = primary.copy(alpha = 0.28f),
                        radius = 15.dp.toPx(),
                        center = Offset(centerX, thumbY)
                    )
                }
                drawCircle(
                    color = if (enabled) primary else Color.Gray,
                    radius = 9.dp.toPx(),
                    center = Offset(centerX, thumbY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(centerX, thumbY)
                )
            }
        }

        Text(
            text = formatFreqHz(band.centerFreqHz),
            style = MonoTimeStyle,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun StudioArcGauge(
    label: String,
    valueText: String,
    fraction: Float,
    accent: Color,
    enabled: Boolean
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(76.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                drawArc(
                    color = trackColor,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (enabled) accent else Color.Gray,
                    startAngle = 135f,
                    sweepAngle = 270f * fraction.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = valueText,
                style = MonoTimeStyle,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EqCurveVisualizer(
    bands: List<EqBandUi>,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        val midY = size.height / 2f
        drawLine(
            color = gridColor.copy(alpha = 0.6f),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.5f
        )
        if (bands.size < 2) return@Canvas

        val points = bands.mapIndexed { idx, band ->
            val x = idx.toFloat() / (bands.size - 1).toFloat() * size.width
            val norm = ((band.levelMb - band.minLevelMb).toFloat() /
                (band.maxLevelMb - band.minLevelMb).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val y = size.height - (norm * size.height)
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        if (enabled) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(
                        primary.copy(alpha = 0.28f),
                        secondary.copy(alpha = 0.03f)
                    )
                )
            )
        }

        drawPath(
            path = strokePath,
            brush = Brush.horizontalGradient(
                if (enabled) listOf(primary, secondary) else listOf(gridColor, gridColor)
            ),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        points.forEach { pt ->
            if (enabled) {
                drawCircle(
                    color = primary.copy(alpha = 0.25f),
                    radius = 16f,
                    center = pt
                )
            }
            drawCircle(
                color = if (enabled) primary else gridColor,
                radius = 8f,
                center = pt
            )
            drawCircle(
                color = Color.White,
                radius = 3f,
                center = pt
            )
        }
    }
}

@Composable
private fun FxSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueText,
                style = MonoTimeStyle,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            enabled = enabled
        )
    }
}
