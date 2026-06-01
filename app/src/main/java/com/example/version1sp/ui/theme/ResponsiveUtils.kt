package com.example.version1sp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

// Baseline screen width (Pixel 9 Pro = 412dp)
private const val BASELINE_WIDTH_DP = 412f

// Scale factor clamped between 0.85 and 1.35 to avoid extreme layouts
val LocalScale = compositionLocalOf { 1f }

/**
 * Returns a [Float] scale factor based on the current screen width.
 * Use this to scale hardcoded dp values proportionally across devices.
 *
 * Example:
 *   val s = LocalScale.current
 *   Modifier.size((66 * s).dp)
 */
@Composable
fun rememberScale(): Float {
    val configuration = LocalConfiguration.current
    return remember(configuration.screenWidthDp) {
        (configuration.screenWidthDp / BASELINE_WIDTH_DP).coerceIn(0.85f, 1.35f)
    }
}
