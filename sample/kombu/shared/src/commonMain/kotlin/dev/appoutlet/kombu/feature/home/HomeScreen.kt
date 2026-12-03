package dev.appoutlet.kombu.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.appoutlet.kombu.core.ui.PlaceholderScreen

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Home",
        hint = "Your analytics overview will live here.",
        modifier = modifier,
    )
}
