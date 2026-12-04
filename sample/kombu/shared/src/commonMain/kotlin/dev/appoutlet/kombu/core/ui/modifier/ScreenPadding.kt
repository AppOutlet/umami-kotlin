package dev.appoutlet.kombu.core.ui.modifier

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import dev.appoutlet.kombu.core.ui.theme.spacing

@Composable
fun Modifier.screenPadding(): Modifier {
    val horizontalPadding = getDefaultScreenPadding()
    val topPadding = getTopPadding()

    return padding(start = horizontalPadding, end = horizontalPadding, top = topPadding)
}

@Composable
private fun getDefaultScreenPadding(): Dp {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    val isCompact = windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND).not()

    val defaultScreenPadding by animateDpAsState(
        targetValue = if (isCompact) {
            MaterialTheme.spacing.small
        } else {
            MaterialTheme.spacing.medium
        },
    )

    return defaultScreenPadding
}

@Composable
private fun getTopPadding() = getDefaultScreenPadding() + windowDecorationPadding()

@Composable
expect fun windowDecorationPadding(): Dp
