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
    shape: Shape = RoundedCornerShape(24.dp),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryAccent: Color = MaterialTheme.colorScheme.secondary,
    highlighted: Boolean = false,
    borderWidth: Dp = if (highlighted) 1.3.dp else 0.95.dp
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val baseColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.36f else 0.48f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.62f else 0.78f)
    }
    val topSheen = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.68f)
    val midSheen = if (isDark) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.22f)
    val rimGlow = if (isDark) accentColor.copy(alpha = 0.08f) else secondaryAccent.copy(alpha = 0.06f)
    val borderTop = if (isDark) Color.White.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.90f)
    val borderTail = if (isDark) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f)

    return this
        .clip(shape)
        .background(baseColor)
        .background(
            Brush.verticalGradient(
                listOf(topSheen, midSheen, rimGlow)
            )
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(
                    if (highlighted) accentColor.copy(alpha = 0.90f) else borderTop,
                    accentColor.copy(alpha = if (highlighted) 0.58f else 0.32f),
                    secondaryAccent.copy(alpha = if (highlighted) 0.54f else 0.26f),
                    borderTail
                )
            ),
            shape = shape
        )
}

@Composable
fun Modifier.devaCrystalBanner(
    shape: Shape = RoundedCornerShape(28.dp),
    accentColor: Color = AmberGold,
    secondaryAccent: Color = ElectricCyan
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return this
        .clip(shape)
        .background(
            if (isDark) Color(0xFF0A142B).copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f)
        )
        .background(
            Brush.linearGradient(
                listOf(
                    secondaryAccent.copy(alpha = if (isDark) 0.16f else 0.12f),
                    Color.White.copy(alpha = if (isDark) 0.07f else 0.45f),
                    accentColor.copy(alpha = if (isDark) 0.14f else 0.10f)
                )
            )
        )
        .border(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.48f else 0.92f),
                    secondaryAccent.copy(alpha = 0.60f),
                    accentColor.copy(alpha = 0.62f),
                    Color.White.copy(alpha = if (isDark) 0.14f else 0.40f)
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
        accentColor.copy(alpha = if (isDark) 0.24f else 0.18f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.56f else 0.78f)
    }
    val sheen = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.55f)
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.95f), ElectricCyan.copy(alpha = 0.75f)))
    } else {
        Brush.horizontalGradient(
            listOf(
                if (isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.75f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
            )
        )
    }

    return this
        .clip(shape)
        .background(bg)
        .background(Brush.verticalGradient(listOf(sheen, Color.Transparent)))
        .border(width = if (selected) 1.2.dp else 0.85.dp, brush = borderBrush, shape = shape)
}

@Composable
fun Modifier.devaGlassOrb(
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return this
        .clip(shape)
        .background(accentColor.copy(alpha = if (isDark) 0.20f else 0.15f))
        .background(
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = if (isDark) 0.18f else 0.48f), Color.Transparent)
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.44f else 0.85f),
                    accentColor.copy(alpha = 0.48f)
                )
            ),
            shape = shape
        )
}
