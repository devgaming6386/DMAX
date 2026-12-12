package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.devaGlassCard(
    shape: Shape = RoundedCornerShape(22.dp),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryAccent: Color = MaterialTheme.colorScheme.secondary,
    highlighted: Boolean = false,
    borderWidth: Dp = if (highlighted) 1.25.dp else 0.9.dp
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val baseColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.34f else 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.70f else 0.84f)
    }
    val topSheen = if (isDark) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.58f)
    val midSheen = if (isDark) Color.White.copy(alpha = 0.025f) else Color.White.copy(alpha = 0.18f)
    val borderTop = if (isDark) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.85f)
    val borderTail = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    return this
        .clip(shape)
        .background(baseColor)
        .background(
            Brush.verticalGradient(
                listOf(topSheen, midSheen, Color.Transparent)
            )
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(
                    if (highlighted) accentColor.copy(alpha = 0.85f) else borderTop,
                    accentColor.copy(alpha = if (highlighted) 0.55f else 0.28f),
                    secondaryAccent.copy(alpha = if (highlighted) 0.50f else 0.22f),
                    borderTail
                )
            ),
            shape = shape
        )
}

@Composable
fun Modifier.devaGlassChip(
    selected: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = CircleShape
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (selected) {
        accentColor.copy(alpha = if (isDark) 0.22f else 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.62f else 0.82f)
    }
    val sheen = if (isDark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.48f)
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.9f), ElectricCyan.copy(alpha = 0.65f)))
    } else {
        Brush.horizontalGradient(
            listOf(
                if (isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.70f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
        )
    }

    return this
        .clip(shape)
        .background(bg)
        .background(Brush.verticalGradient(listOf(sheen, Color.Transparent)))
        .border(width = if (selected) 1.1.dp else 0.8.dp, brush = borderBrush, shape = shape)
}

@Composable
fun Modifier.devaGlassOrb(
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(13.dp)
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return this
        .clip(shape)
        .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.14f))
        .background(
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = if (isDark) 0.14f else 0.42f), Color.Transparent)
            )
        )
        .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.36f else 0.78f),
                    accentColor.copy(alpha = 0.42f)
                )
            ),
            shape = shape
        )
}
