package com.ppk.easytopup.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appShapes

@Composable
fun EtShimmerBox(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
) {
    val colors = MaterialTheme.appColorScheme
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerShift",
    )
    val base = colors.surfaceVariant
    val highlight = Color.White.copy(alpha = if (colors.background.luminance() > 0.5f) 0.55f else 0.18f)
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift - 200f, 0f),
        end = Offset(shift + 200f, 200f),
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(brush, MaterialTheme.appShapes.medium),
    )
}

@Composable
fun EtShimmerColumn(
    lines: Int = 4,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(lines) { index ->
            EtShimmerBox(height = if (index == 0) 28.dp else 16.dp)
        }
    }
}

private fun Color.luminance(): Float {
    val r = red
    val g = green
    val b = blue
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}
