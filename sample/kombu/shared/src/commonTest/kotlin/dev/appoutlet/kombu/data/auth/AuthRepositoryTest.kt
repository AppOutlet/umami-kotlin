package dev.appoutlet.kombu.data.auth

import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.util.logger.UmamiLogger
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

    private val repository = AuthRepository()

    @Test
    fun `should authenticate a cloud api key`() = runTest {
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
    }

    @Test
    fun `should fail to authenticate an invalid cloud api key`() = runTest {
        val api = umamiApi(engine = MockEngine { unauthorized() })

        assertFailsWith<ClientRequestException> {
            repository.signInToCloud(api, "invalid-api-key")
        }
    }

    @Test
    fun `should authenticate with self hosted credentials`() = runTest {
        val api = umamiApi(
            engine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/login"
                respondOk()
            },
            baseUrl = BaseUrl.SelfHosted("https://analytics.example.com"),
        )

        val session = repository.signInToSelfHosted(api, "you@example.com", "secret")

        session.token shouldBe "unused-token"
        session.user.username shouldBe "testuser"
    }

    @Test
    fun `should fail to authenticate with invalid self hosted credentials`() = runTest {
        val api = umamiApi(
            engine = MockEngine { unauthorized() },
            baseUrl = BaseUrl.SelfHosted("https://analytics.example.com"),
        )

        assertFailsWith<ClientRequestException> {
            repository.signInToSelfHosted(api, "you@example.com", "wrong-password")
        }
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
