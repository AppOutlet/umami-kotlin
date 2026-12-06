package dev.appoutlet.kombu

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import dev.nucleusframework.application.DecoratedWindow
import dev.nucleusframework.application.nucleusApplication
import dev.nucleusframework.window.TitleBar

fun main(args: Array<String>) = nucleusApplication(args = args, dockIconFollowsWindows = true) {
    DecoratedWindow(
        onCloseRequest = ::exitApplication,
        title = "Kombu",
        state = rememberWindowState(size = DpSize(width = 1000.dp, height = 700.dp)),
        minimumSize = DpSize(width = 460.dp, height = 640.dp),
    ) {
        Box {
            App()
            TitleBar(style = getTransparentTitleBarStyle())
        }
    }
}
