package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * High-contrast selected/focused treatment for TV remote and keyboard navigation.
 * The warm accent fill, thick outline and slight scale make the current target
 * easy to locate from a distance without changing touch interaction behaviour.
 */
fun Modifier.cineverseTvFocusable(): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val focusColor = MaterialTheme.colorScheme.primary
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.045f else 1f,
        animationSpec = tween(durationMillis = 130),
        label = "cineverseTvFocusScale"
    )
    this
        .onFocusChanged { isFocused = it.isFocused }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(
            color = focusColor.copy(alpha = if (isFocused) 0.20f else 0f),
            shape = shape
        )
        .border(
            width = if (isFocused) 4.dp else 0.dp,
            color = if (isFocused) focusColor else focusColor.copy(alpha = 0f),
            shape = shape
        )
}
