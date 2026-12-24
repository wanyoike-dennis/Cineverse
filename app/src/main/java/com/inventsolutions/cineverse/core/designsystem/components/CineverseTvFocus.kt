package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.launch

/**
 * High-contrast focus treatment for TV remote and keyboard navigation.
 * Focused targets are also brought into view so D-pad navigation does not
 * leave the active item clipped at the edge of a scrolling container.
 */
fun Modifier.cineverseTvFocusable(): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val focusColor = MaterialTheme.colorScheme.primary
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.075f else 1f,
        animationSpec = tween(durationMillis = 130),
        label = "cineverseTvFocusScale"
    )
    this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onFocusChanged {
            isFocused = it.isFocused
            if (it.isFocused) {
                scope.launch { bringIntoViewRequester.bringIntoView() }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (isFocused) 18.dp else 0.dp,
            shape = shape,
            clip = false
        )
        .clip(shape)
        .background(
            color = focusColor.copy(alpha = if (isFocused) 0.32f else 0f),
            shape = shape
        )
        .border(
            width = if (isFocused) 5.dp else 0.dp,
            color = if (isFocused) androidx.compose.ui.graphics.Color.White else focusColor.copy(alpha = 0f),
            shape = shape
        )
        .border(
            width = if (isFocused) 2.dp else 0.dp,
            color = if (isFocused) focusColor else focusColor.copy(alpha = 0f),
            shape = shape
        )
}
