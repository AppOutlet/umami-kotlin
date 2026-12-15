package dev.appoutlet.kombu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.appoutlet.kombu.core.navigation.AppNavigator
import dev.appoutlet.kombu.core.navigation.LocalNavigator
import dev.appoutlet.kombu.core.navigation.NavigationAggregator
import dev.appoutlet.kombu.core.navigation.Navigator
import dev.appoutlet.kombu.core.navigation.Route
import dev.appoutlet.kombu.core.navigation.getSavedStateConfiguration
import dev.appoutlet.kombu.core.umami.UnauthorizedSessionEvents
import dev.appoutlet.kombu.feature.signin.SignInRoute
import org.koin.compose.koinInject

@Suppress("UNCHECKED_CAST")
@Composable
fun Navigation() {
    val navigationAggregator = koinInject<NavigationAggregator>()

    val config = remember(navigationAggregator) {
        getSavedStateConfiguration(navigationAggregator.navigation)
    }

    val backStack = rememberNavBackStack(configuration = config, SignInRoute) as NavBackStack<Route>
    val navigator = remember(backStack) { AppNavigator(backStack) }

    ClearSessionOnUnauthorized(navigator, backStack)

    ChronologicalBrowserNavigation(backStack = { backStack })

    CompositionLocalProvider(LocalNavigator provides navigator) {
        NavDisplay(
            modifier = Modifier.testTag("Navigation"),
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                navigationAggregator.navigation.forEach { it.setup(this) }
            },
        )
    }
}

@Composable
private fun ClearSessionOnUnauthorized(navigator: Navigator, backStack: NavBackStack<Route>) {
    LaunchedEffect(navigator) {
        UnauthorizedSessionEvents.events.collect {
            if (backStack.lastOrNull() != SignInRoute) {
                navigator.setRoot(SignInRoute)
            }
        }
    }
}

@Composable
expect fun ChronologicalBrowserNavigation(backStack: () -> NavBackStack<Route>)
