package dev.appoutlet.kombu.feature.main

import androidx.compose.runtime.Composable
import dev.appoutlet.kombu.core.navigation.Navigation
import dev.appoutlet.kombu.core.navigation.Route
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Single

/**
 * Authenticated main destination of the Kombu sample.
 */
@Single
internal class MainNavigation : Navigation<MainRoute> {
    override val routeKey = MainRoute.key
    override val routeClass = MainRoute::class
    override val routeSerializer = MainRoute.serializer()

    @Composable
    override fun Content(route: MainRoute) {
        MainScreen()
    }

    override fun restore(parameters: Map<String, String?>) = MainRoute
}

@Serializable
object MainRoute : Route {
    override val key: String = "main"

    override fun toMap(): Map<String, String?> = emptyMap()
}
