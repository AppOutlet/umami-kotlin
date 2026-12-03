package dev.appoutlet.kombu.feature.signin

import androidx.compose.runtime.Composable
import dev.appoutlet.kombu.core.navigation.Navigation
import dev.appoutlet.kombu.core.navigation.Route
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Single

/**
 * Sign-in destination of the Kombu sample.
 */
@Single
internal class SignInNavigation : Navigation<SignInRoute> {
    override val routeKey = SignInRoute.key
    override val routeClass = SignInRoute::class
    override val routeSerializer = SignInRoute.serializer()

    @Composable
    override fun Content(route: SignInRoute) {
        SignInScreen()
    }

    override fun restore(parameters: Map<String, String?>) = SignInRoute
}

@Serializable
object SignInRoute : Route {
    override val key: String = "signin"

    override fun toMap(): Map<String, String?> = emptyMap()
}
