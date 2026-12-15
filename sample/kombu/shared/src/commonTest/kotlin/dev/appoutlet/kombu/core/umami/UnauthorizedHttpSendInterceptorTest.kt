package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.testing.respond
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.domain.fixture
import dev.mokkery.MockMode
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.milliseconds

class UnauthorizedHttpSendInterceptorTest {

    private val user = User.fixture()
    private val mockAuthRepository = mock<AuthRepository>(mode = MockMode.autoUnit)

    @Test
    fun `should broadcast an event on a 401 response`() = runTest {
        drainUnauthorizedEvents()
        val api = apiResponding(HttpStatusCode.Unauthorized)

        assertFailsWith<ClientRequestException> { api.auth().verify() }

        verifySuspend(exactly(1)) { mockAuthRepository.clearStoredAuthSession() }
        receiveUnauthorizedEvent() shouldBe Unit
    }

    @Test
    fun `should not broadcast an event on a successful response`() = runTest {
        drainUnauthorizedEvents()
        val api = UmamiApi {
            httpClientEngine = MockEngine { respond(user) }
            httpSendInterceptors = listOf(UnauthorizedHttpSendInterceptor(mockAuthRepository).interceptor)
        }

        api.auth().verify() shouldBe user

        verifySuspend(exactly(0)) { mockAuthRepository.clearStoredAuthSession() }
        receiveUnauthorizedEvent() shouldBe null
    }

    @Test
    fun `should not broadcast an event on a server error response`() = runTest {
        drainUnauthorizedEvents()
        val api = apiResponding(HttpStatusCode.InternalServerError)

        assertFailsWith<ServerResponseException> { api.auth().verify() }

        verifySuspend(exactly(0)) { mockAuthRepository.clearStoredAuthSession() }
        receiveUnauthorizedEvent() shouldBe null
    }

    @Test
    fun `should collapse a burst of 401 responses into a single pending event`() = runTest {
        drainUnauthorizedEvents()
        val api = apiResponding(HttpStatusCode.Unauthorized)

        assertFailsWith<ClientRequestException> { api.auth().verify() }
        assertFailsWith<ClientRequestException> { api.auth().verify() }

        verifySuspend(exactly(2)) { mockAuthRepository.clearStoredAuthSession() }
        receiveUnauthorizedEvent() shouldBe Unit
        receiveUnauthorizedEvent() shouldBe null
    }

    private fun apiResponding(status: HttpStatusCode): UmamiApi = UmamiApi {
        httpClientEngine = MockEngine { respond("", status) }
        httpSendInterceptors = listOf(UnauthorizedHttpSendInterceptor(mockAuthRepository).interceptor)
    }

    // The conflated channel holds at most one pending event; consuming it clears stale state
    // left over from previous tests.
    private suspend fun drainUnauthorizedEvents() {
        withTimeoutOrNull(1.milliseconds) { UnauthorizedSessionEvents.events.first() }
    }

    private suspend fun receiveUnauthorizedEvent(): Unit? =
        withTimeoutOrNull(100.milliseconds) { UnauthorizedSessionEvents.events.first() }
}
