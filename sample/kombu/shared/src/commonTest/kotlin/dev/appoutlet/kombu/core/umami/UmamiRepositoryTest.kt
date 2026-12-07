package dev.appoutlet.kombu.core.umami

import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.util.logger.UmamiLogger
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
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

class UmamiRepositoryTest {
    private val kSafeHeaders = mock<KSafeHeaders>()
    private val repository = UmamiRepository(kSafeHeaders)

    @Test
    fun `should create a cloud api with the cloud base url and stored headers`() = runTest {
        everySuspend { kSafeHeaders.entries() } returns mapOf("x-umami-api-key" to "test-api-key").entries

        val api = repository.createCloudUmamiApi {
            httpClientEngine = MockEngine { request ->
                request.url.toString() shouldBe "https://api.umami.is/v1/auth/verify"
                request.headers["x-umami-api-key"] shouldBe "test-api-key"
                respondUser()
            }
            logger = NoOpLogger
        }

        api.auth().verify().username shouldBe "testuser"

        verifySuspend(exactly(1)) { kSafeHeaders.entries() }
    }

    @Test
    fun `should create a self hosted api with the instance url and stored headers`() = runTest {
        everySuspend { kSafeHeaders.entries() } returns mapOf(
            HttpHeaders.Authorization to "Bearer test-token",
        ).entries

        val api = repository.createSelfHostedUmamiApi("https://analytics.example.com") {
            httpClientEngine = MockEngine { request ->
                request.url.toString() shouldBe "https://analytics.example.com/api/auth/verify"
                request.headers[HttpHeaders.Authorization] shouldBe "Bearer test-token"
                respondUser()
            }
            logger = NoOpLogger
        }

        api.auth().verify().username shouldBe "testuser"

        verifySuspend(exactly(1)) { kSafeHeaders.entries() }
    }

    @Test
    fun `should apply the custom config to the created api`() = runTest {
        everySuspend { kSafeHeaders.entries() } returns emptySet()
        var configApplied = false

        val api = repository.createCloudUmamiApi {
            configApplied = true
            httpClientEngine = MockEngine { respondUser() }
            logger = NoOpLogger
        }

        api.auth().verify()

        configApplied shouldBe true
    }

    private object NoOpLogger : UmamiLogger {
        override fun log(severity: UmamiLogger.Severity, message: String, throwable: Throwable?) = Unit
    }

    private companion object {
        val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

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
