package dev.appoutlet.kombu.feature.insights

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.appoutlet.kombu.core.ui.PlaceholderScreen

@Composable
fun InsightsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Insights",
        hint = "Traffic insights and visitor behaviour will appear here.",
        modifier = modifier,
    )
}
