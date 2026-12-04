package dev.appoutlet.kombu.core.ui.modifier

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

@Composable
actual fun windowDecorationPadding() : Dp {
    val density = LocalDensity.current

    return with(density) {
        WindowInsets.statusBars.getTop(density).toDp()
    }
}
