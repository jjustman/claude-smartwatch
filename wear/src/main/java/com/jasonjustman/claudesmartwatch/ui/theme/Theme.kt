package com.jasonjustman.claudesmartwatch.ui.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.MaterialTheme

/**
 * Wear Material 3 defaults. Watch faces are OLED-black for battery, so the
 * stock dark scheme is the right baseline — only the accent is ours.
 */
@Composable
fun ClaudeWatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
