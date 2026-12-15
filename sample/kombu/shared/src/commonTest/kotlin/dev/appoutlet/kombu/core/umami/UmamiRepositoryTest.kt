package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.testing.respond
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.domain.fixture
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.HttpSendInterceptor
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class UmamiRepositoryTest {
    private val mockKSafeHeaders = mock<KSafeHeaders>()
    private val mockUnauthorizedHttpSendInterceptor = mock<UnauthorizedHttpSendInterceptor>()
    private val repository = UmamiRepository(mockKSafeHeaders, mockUnauthorizedHttpSendInterceptor)
    private val user = User.fixture()

    private val passthroughInterceptor: HttpSendInterceptor = { request -> execute(request) }

    @Test
    fun `should create a cloud api with the cloud base url and stored headers`() = runTest {
        stubPassthroughInterceptor()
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
        stubPassthroughInterceptor()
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
        stubPassthroughInterceptor()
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
    fun `should install the given interceptor on cloud clients`() = runTest {
        var interceptorUsed = false
        every { mockUnauthorizedHttpSendInterceptor.interceptor } returns { request ->
            interceptorUsed = true
            execute(request)
        }
        everySuspend { mockKSafeHeaders.entries() } returns emptySet()

        val api = repository.createCloudUmamiApi {
            httpClientEngine = MockEngine { respond(user) }
        }

        api.auth().verify()

        interceptorUsed shouldBe true
    }

    @Test
    fun `should install the given interceptor on self hosted clients`() = runTest {
        var interceptorUsed = false
        every { mockUnauthorizedHttpSendInterceptor.interceptor } returns { request ->
            interceptorUsed = true
            execute(request)
        }
        everySuspend { mockKSafeHeaders.entries() } returns emptySet()

        val api = repository.createSelfHostedUmamiApi("https://analytics.example.com") {
            httpClientEngine = MockEngine { respond(user) }
        }

        api.auth().verify()

        interceptorUsed shouldBe true
    }

    private fun stubPassthroughInterceptor() {
        every { mockUnauthorizedHttpSendInterceptor.interceptor } returns passthroughInterceptor
    }
}
