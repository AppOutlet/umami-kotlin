package dev.appoutlet.kombu.feature.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import dev.appoutlet.kombu.core.navigation.LocalNavigator
import dev.appoutlet.kombu.core.navigation.Navigation
import dev.appoutlet.kombu.core.navigation.Route
import dev.appoutlet.kombu.feature.main.MainRoute
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.Single
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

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
        val viewModel = koinViewModel<SignInViewModel>()
        val state by viewModel.collectAsState()
        val navigator = LocalNavigator.current

        SignInScreen(
            state = state,
            onEvent = viewModel::onEvent,
        )

        viewModel.collectSideEffect { sideEffect ->
            when (sideEffect) {
                SignInSideEffect.GoToMain -> navigator.setRoot(MainRoute)
            }
        }
    }

    override fun restore(parameters: Map<String, String?>) = SignInRoute
}

@Serializable
object SignInRoute : Route {
    override val key: String = "signin"

    override fun toMap(): Map<String, String?> = emptyMap()
}
