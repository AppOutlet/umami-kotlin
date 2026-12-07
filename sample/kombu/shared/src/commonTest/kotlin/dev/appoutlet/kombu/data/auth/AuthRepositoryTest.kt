package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.core.umami.AuthSessionStore
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.kombu.data.auth.model.fixture
import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.util.logger.UmamiLogger
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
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

class AuthRepositoryTest {

    private val authSessionStore = mock<AuthSessionStore>()
    private val repository = AuthRepository(authSessionStore)

    @Test
    fun `should persist a cloud session with the api key`() = runTest {
        everySuspend { authSessionStore.save(any()) } returns Unit
        val apiKey = "test-api-key"
        val api = umamiApi(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/v1/me"
                request.headers["x-umami-api-key"] shouldBe apiKey
                respondSession()
            },
        )

        val session = repository.signInToCloud(api, apiKey)

        session.user.username shouldBe "testuser"
        verifySuspend(exactly(1)) {
            authSessionStore.save(
                AuthSession.fixture(
                    authType = AuthType.CLOUD,
                    session = session,
                    instanceUrl = null,
                    apiKey = apiKey,
                ),
            )
        }
    }

    @Test
    fun `should persist a self hosted session with the instance url`() = runTest {
        everySuspend { authSessionStore.save(any()) } returns Unit
        val instanceUrl = "https://analytics.example.com"
        val api = umamiApi(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/login"
                respondSession()
            },
            baseUrl = BaseUrl.SelfHosted(instanceUrl),
        )

        val session = repository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")

        session.user.username shouldBe "testuser"
        verifySuspend(exactly(1)) {
            authSessionStore.save(
                AuthSession.fixture(
                    authType = AuthType.SELF_HOSTED,
                    session = session,
                    instanceUrl = instanceUrl,
                    apiKey = null,
                ),
            )
        }
    }

    private fun umamiApi(engine: MockEngine, baseUrl: BaseUrl = BaseUrl.Cloud) = UmamiApi {
        httpClientEngine = engine
        this.baseUrl = baseUrl
        logger = NoOpLogger
    }

    private object NoOpLogger : UmamiLogger {
        override fun log(severity: UmamiLogger.Severity, message: String, throwable: Throwable?) = Unit
    }

    private companion object {
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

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
    }
}
