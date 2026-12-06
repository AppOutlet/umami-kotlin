package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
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
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

class AuthRepositoryTest {

    private val authSessionStore = mock<AuthSessionStore>()
    private val repository = AuthRepository(authSessionStore)

    @Test
    fun `should authenticate and persist a cloud api key`() = runTest {
        everySuspend { authSessionStore.save(any()) } returns Unit

        val apiKey = "test-api-key"
        val api = umamiApi(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/v1/me"
                request.headers["x-umami-api-key"] shouldBe apiKey
                respondOk()
            },
        )

        val session = repository.signInToCloud(api, apiKey)

        session.token shouldBe "unused-token"
        session.user.username shouldBe "testuser"
        verifySuspend(exactly(1)) {
            authSessionStore.save(AuthSession(AuthType.CLOUD, session, instanceUrl = null))
        }
    }

    @Test
    fun `should not persist anything when cloud authentication fails`() = runTest {
        val api = umamiApi(engine = MockEngine { unauthorized() })

        assertFailsWith<ClientRequestException> {
            repository.signInToCloud(api, "invalid-api-key")
        }

        verifySuspend(exactly(0)) { authSessionStore.save(any()) }
    }

    @Test
    fun `should authenticate and persist self hosted credentials`() = runTest {
        everySuspend { authSessionStore.save(any()) } returns Unit

        val instanceUrl = "https://analytics.example.com"
        val api = umamiApi(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/login"
                respondOk()
            },
            baseUrl = BaseUrl.SelfHosted(instanceUrl),
        )

        val session = repository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")

        session.token shouldBe "unused-token"
        session.user.username shouldBe "testuser"
        verifySuspend(exactly(1)) {
            authSessionStore.save(AuthSession(AuthType.SELF_HOSTED, session, instanceUrl))
        }
    }

    @Test
    fun `should not persist anything when self hosted authentication fails`() = runTest {
        val instanceUrl = "https://analytics.example.com"
        val api = umamiApi(
            engine = MockEngine { unauthorized() },
            baseUrl = BaseUrl.SelfHosted(instanceUrl),
        )

        assertFailsWith<ClientRequestException> {
            repository.signInToSelfHosted(api, instanceUrl, "you@example.com", "wrong-password")
        }

        verifySuspend(exactly(0)) { authSessionStore.save(any()) }
    }

    private fun umamiApi(engine: MockEngine, baseUrl: BaseUrl = BaseUrl.Cloud) = UmamiApi {
        httpClientEngine = engine
        this.baseUrl = baseUrl
        logger = object : UmamiLogger {
            override fun log(severity: UmamiLogger.Severity, message: String, throwable: Throwable?) = Unit
        }
    }

    private companion object {
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

        fun MockRequestHandleScope.unauthorized() = respond(
            content = "",
            status = HttpStatusCode.Unauthorized,
            headers = jsonHeaders,
        )

        fun MockRequestHandleScope.respondOk() = respond(
            content = """
                {
                    "token": "unused-token",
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
