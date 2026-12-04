package dev.appoutlet.kombu.feature.websites

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.appoutlet.kombu.core.ui.PlaceholderScreen

@Composable
fun WebsitesScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Websites",
        hint = "Manage and switch between your websites here.",
        modifier = modifier,
    )
}
