package dev.appoutlet.kombu.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.appoutlet.kombu.core.ui.PlaceholderScreen

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Settings",
        hint = "Account, team and application settings will live here.",
        modifier = modifier,
    )
}
