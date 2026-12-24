package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

/**
 * Adds a clear, high-contrast focus ring to discovery targets navigated with a TV remote.
 * It remains keyboard-accessible on other form factors without changing touch behaviour.
 */
fun Modifier.cineverseTvFocusable(): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val focusColor = MaterialTheme.colorScheme.primary
    this
        .onFocusChanged { isFocused = it.isFocused }
        .border(
            width = if (isFocused) 3.dp else 0.dp,
            color = if (isFocused) focusColor else Color.Transparent,
            shape = shape
        )
        .focusable()
}
