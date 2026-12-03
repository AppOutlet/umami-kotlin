package dev.appoutlet.kombu.feature.signin

import androidx.navigation3.runtime.EntryProviderScope
import dev.appoutlet.kombu.core.navigation.Route
import dev.appoutlet.kombu.core.navigation.RouteRegistry
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.Test

class SignInNavigationTest {
    @AfterTest
    fun clearRouteRegistry() = RouteRegistry.clear()

    @Test
    fun `should expose the sign in route metadata`() {
        val navigation = SignInNavigation()

        navigation.routeKey shouldBe "signin"
        navigation.routeClass shouldBe SignInRoute::class
        navigation.restore(emptyMap()) shouldBe SignInRoute
    }

    @Test
    fun `should register the sign in route in the route registry`() {
        SignInNavigation().setup(
            EntryProviderScope<Route> { error("Unexpected fallback for $it") },
        )

        RouteRegistry.restore(SignInRoute.key, emptyMap()) shouldBe SignInRoute
    }
}
