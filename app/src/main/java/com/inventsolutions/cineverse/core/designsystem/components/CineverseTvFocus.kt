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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.launch

/**
 * High-contrast focus treatment for TV remote and keyboard navigation.
 *
 * Apply this modifier before clickable/focusable so its focus observer is
 * positioned before the focus target. The decoration deliberately does not
 * clip its content: poster titles and metadata remain readable while focused.
 */
fun Modifier.cineverseTvFocusable(): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val focusColor = MaterialTheme.colorScheme.primary
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "cineverseTvFocusScale"
    )

    this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onFocusChanged { state ->
            isFocused = state.isFocused
            if (state.isFocused) {
                scope.launch { bringIntoViewRequester.bringIntoView() }
            }
        }
        .zIndex(if (isFocused) 1f else 0f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            clip = false
        }
        .shadow(
            elevation = if (isFocused) 22.dp else 0.dp,
            shape = shape,
            clip = false
        )
        .background(
            color = if (isFocused) focusColor.copy(alpha = 0.20f) else Color.Transparent,
            shape = shape
        )
        .border(
            width = if (isFocused) 4.dp else 0.dp,
            color = if (isFocused) Color.White else Color.Transparent,
            shape = shape
        )
        .border(
            width = if (isFocused) 2.dp else 0.dp,
            color = if (isFocused) focusColor else Color.Transparent,
            shape = shape
        )
}
