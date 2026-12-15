package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.testing.respond
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.domain.fixture
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.milliseconds

class UmamiRepositoryTest {
    private val mockKSafeHeaders = mock<KSafeHeaders>()
    private val repository = UmamiRepository(mockKSafeHeaders, unauthorizedHttpSendInterceptor = UnauthorizedHttpSendInterceptor())
    private val user = User.fixture()

    @Test
    fun `should create a cloud api with the cloud base url and stored headers`() = runTest {
        everySuspend { mockKSafeHeaders.entries() } returns mapOf("x-umami-api-key" to "test-api-key").entries

        val api = repository.createCloudUmamiApi {
            httpClientEngine = MockEngine { request ->
                request.url.toString() shouldBe "https://api.umami.is/v1/auth/verify"
                request.headers["x-umami-api-key"] shouldBe "test-api-key"
                respond(user)
            }
        }

        api.auth().verify() shouldBe user

        verifySuspend(exactly(1)) { mockKSafeHeaders.entries() }
    }

    @Test
    fun `should create a self hosted api with the instance url and stored headers`() = runTest {
        everySuspend { mockKSafeHeaders.entries() } returns mapOf(
            HttpHeaders.Authorization to "Bearer test-token",
        ).entries

        val api = repository.createSelfHostedUmamiApi("https://analytics.example.com") {
            httpClientEngine = MockEngine { request ->
                request.url.toString() shouldBe "https://analytics.example.com/api/auth/verify"
                request.headers[HttpHeaders.Authorization] shouldBe "Bearer test-token"
                respond(user)
            }
        }

        api.auth().verify() shouldBe user

        verifySuspend(exactly(1)) { mockKSafeHeaders.entries() }
    }

    @Test
    fun `should apply the custom config to the created api`() = runTest {
        everySuspend { mockKSafeHeaders.entries() } returns emptySet()
        var configApplied = false

        val api = repository.createCloudUmamiApi {
            configApplied = true
            httpClientEngine = MockEngine { respond(user) }
        }

        api.auth().verify()

        configApplied shouldBe true
    }

    @Test
    fun `should broadcast an unauthorized event when a cloud client receives a 401`() = runTest {
        drainUnauthorizedEvents()
        everySuspend { mockKSafeHeaders.entries() } returns emptySet()

        val api = repository.createCloudUmamiApi {
            httpClientEngine = MockEngine { respond("", HttpStatusCode.Unauthorized) }
        }

        assertFailsWith<ClientRequestException> { api.auth().verify() }

        receiveUnauthorizedEvent() shouldBe Unit
    }

    @Test
    fun `should broadcast an unauthorized event when a self hosted client receives a 401`() = runTest {
        drainUnauthorizedEvents()
        everySuspend { mockKSafeHeaders.entries() } returns emptySet()

        val api = repository.createSelfHostedUmamiApi("https://analytics.example.com") {
            httpClientEngine = MockEngine { respond("", HttpStatusCode.Unauthorized) }
        }

        assertFailsWith<ClientRequestException> { api.auth().verify() }

        receiveUnauthorizedEvent() shouldBe Unit
    }

    // The conflated channel holds at most one pending event; consuming it clears stale state
    // left over from previous tests.
    private suspend fun drainUnauthorizedEvents() {
        withTimeoutOrNull(1.milliseconds) { UnauthorizedSessionEvents.events.first() }
    }

    private suspend fun receiveUnauthorizedEvent(): Unit? =
        withTimeoutOrNull(100.milliseconds) { UnauthorizedSessionEvents.events.first() }
}
