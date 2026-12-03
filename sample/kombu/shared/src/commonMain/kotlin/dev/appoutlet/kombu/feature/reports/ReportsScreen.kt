package dev.appoutlet.kombu.feature.reports

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.appoutlet.kombu.core.ui.PlaceholderScreen

@Composable
fun ReportsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Reports",
        hint = "Generated reports and exports will be listed here.",
        modifier = modifier,
    )
}
