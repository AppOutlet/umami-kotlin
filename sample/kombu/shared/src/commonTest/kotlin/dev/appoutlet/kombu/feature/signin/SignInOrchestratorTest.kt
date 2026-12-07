package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.umami.AuthSessionStore
import dev.appoutlet.kombu.core.umami.UmamiRepository
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.util.logger.UmamiLogger
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class SignInOrchestratorTest {
    private val authSessionStore = mock<AuthSessionStore>()
    private val authRepository = AuthRepository(authSessionStore)
    private val umamiRepository = mock<UmamiRepository>()

    private fun orchestrator() = SignInOrchestrator(authRepository, umamiRepository)

    @Test
    fun `should return null when no session is stored`() = runTest {
        everySuspend { authSessionStore.get() } returns null

        orchestrator().getCurrentSession() shouldBe null

        verify(exactly(0)) { umamiRepository.createCloudUmamiApi(any()) }
        verify(exactly(0)) { umamiRepository.createSelfHostedUmamiApi(any(), any()) }
    }

    @Test
    fun `should restore a cloud session when verification succeeds`() = runTest {
        everySuspend { authSessionStore.get() } returns AuthSession(AuthType.CLOUD, session, apiKey = "test-api-key")
        every { umamiRepository.createCloudUmamiApi(any()) } returns api(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/v1/auth/verify"
                respondUser()
            },
        )

        orchestrator().getCurrentSession() shouldBe session

        verify(exactly(1)) { umamiRepository.createCloudUmamiApi(any()) }
        verifySuspend(exactly(0)) { authSessionStore.clear() }
    }

    @Test
    fun `should restore a self hosted session from the stored instance url`() = runTest {
        val instanceUrl = "https://analytics.example.com"
        everySuspend { authSessionStore.get() } returns AuthSession(
            AuthType.SELF_HOSTED,
            session,
            instanceUrl = instanceUrl,
        )
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/verify"
                respondUser()
            },
            baseUrl = BaseUrl.SelfHosted(instanceUrl),
        )

        orchestrator().getCurrentSession() shouldBe session

        verify(exactly(1)) { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) }
        verifySuspend(exactly(0)) { authSessionStore.clear() }
    }

    @Test
    fun `should clear the stored session when verification is unauthorized`() = runTest {
        everySuspend { authSessionStore.get() } returns AuthSession(AuthType.CLOUD, session, apiKey = "test-api-key")
        everySuspend { authSessionStore.clear() } returns Unit
        every { umamiRepository.createCloudUmamiApi(any()) } returns api(
            engine = MockEngine { unauthorized() },
        )

        orchestrator().getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { authSessionStore.clear() }
    }

    @Test
    fun `should clear the stored self hosted session when the instance url is missing`() = runTest {
        everySuspend { authSessionStore.get() } returns AuthSession(AuthType.SELF_HOSTED, session)
        everySuspend { authSessionStore.clear() } returns Unit

        orchestrator().getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { authSessionStore.clear() }
        verify(exactly(0)) { umamiRepository.createSelfHostedUmamiApi(any(), any()) }
    }

    @Test
    fun `should sign in to cloud with a cloud api client`() = runTest {
        everySuspend { authSessionStore.save(any()) } returns Unit
        every { umamiRepository.createCloudUmamiApi(any()) } returns api(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/v1/me"
                request.headers["x-umami-api-key"] shouldBe "test-api-key"
                respondSession()
            },
        )

        orchestrator().signInToCloud("test-api-key")

        verify(exactly(1)) { umamiRepository.createCloudUmamiApi(any()) }
        verifySuspend(exactly(1)) {
            authSessionStore.save(AuthSession(AuthType.CLOUD, session, instanceUrl = null, apiKey = "test-api-key"))
        }
    }

    @Test
    fun `should sign in to self hosted with a self hosted api client`() = runTest {
        val instanceUrl = "https://analytics.example.com"
        everySuspend { authSessionStore.save(any()) } returns Unit
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/login"
                respondSession()
            },
            baseUrl = BaseUrl.SelfHosted(instanceUrl),
        )

        orchestrator().signInToSelfHosted(instanceUrl, "you@example.com", "secret")

        verify(exactly(1)) { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) }
        verifySuspend(exactly(1)) {
            authSessionStore.save(AuthSession(AuthType.SELF_HOSTED, session, instanceUrl))
        }
    }

    private fun api(engine: MockEngine, baseUrl: BaseUrl = BaseUrl.Cloud) = UmamiApi {
        httpClientEngine = engine
        this.baseUrl = baseUrl
        logger = NoOpLogger
    }

    private object NoOpLogger : UmamiLogger {
        override fun log(severity: UmamiLogger.Severity, message: String, throwable: Throwable?) = Unit
    }

    private companion object {
        val session = Session(
            token = "test-token",
            user = User(
                id = "user-id-123",
                username = "testuser",
                role = "admin",
                createdAt = Instant.parse("2023-01-01T00:00:00Z"),
            ),
        )
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

        fun MockRequestHandleScope.unauthorized() = respond(
            content = "",
            status = HttpStatusCode.Unauthorized,
            headers = jsonHeaders,
        )

        fun MockRequestHandleScope.respondSession() = respond(
            content = """
                {
                    "token": "test-token",
                    "user": {
                        "id": "user-id-123",
                        "username": "testuser",
                        "role": "admin",
                        "createdAt": "2023-01-01T00:00:00Z"
                    }
                }
            """.trimIndent(),
            status = HttpStatusCode.OK,
            headers = jsonHeaders,
        )

        fun MockRequestHandleScope.respondUser() = respond(
            content = """
                {
                    "id": "user-id-123",
                    "username": "testuser",
                    "role": "admin",
                    "createdAt": "2023-01-01T00:00:00Z"
                }
            """.trimIndent(),
            status = HttpStatusCode.OK,
            headers = jsonHeaders,
        )
    }
}
