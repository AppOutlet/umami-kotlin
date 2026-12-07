package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.umami.UmamiRepository
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.util.logger.UmamiLogger
import dev.mokkery.answering.calls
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
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class SignInOrchestratorTest {
    private val authRepository = mock<AuthRepository>()
    private val umamiRepository = mock<UmamiRepository>()
    private val orchestrator = SignInOrchestrator(authRepository, umamiRepository)
    private val api = UmamiApi()
    private val session = Session(
        token = "test-token",
        user = User(
            id = "user-id-123",
            username = "testuser",
            role = "admin",
            createdAt = Instant.parse("2023-01-01T00:00:00Z"),
        ),
    )

    @Test
    fun `should return null when no session is stored`() = runTest {
        everySuspend { authRepository.getCurrentAuthSession() } returns null

        orchestrator.getCurrentSession() shouldBe null

        verify(exactly(0)) { umamiRepository.createCloudUmamiApi(any()) }
    }

    @Test
    fun `should restore a cloud session when verification succeeds`() = runTest {
        everySuspend { authRepository.getCurrentAuthSession() } returns AuthSession(
            AuthType.CLOUD,
            session,
            apiKey = "test-api-key",
        )
        every { umamiRepository.createCloudUmamiApi(any()) } returns api
        everySuspend { authRepository.verify(api) } returns session.user

        orchestrator.getCurrentSession() shouldBe session

        verify(exactly(1)) { umamiRepository.createCloudUmamiApi(any()) }
        verifySuspend(exactly(0)) { authRepository.clearStoredAuthSession() }
    }

    @Test
    fun `should restore a self hosted session from the stored instance url`() = runTest {
        val instanceUrl = "https://analytics.example.com"
        everySuspend { authRepository.getCurrentAuthSession() } returns AuthSession(
            AuthType.SELF_HOSTED,
            session,
            instanceUrl = instanceUrl,
        )
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api
        everySuspend { authRepository.verify(api) } returns session.user

        orchestrator.getCurrentSession() shouldBe session

        verify(exactly(1)) { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) }
    }

    @Test
    fun `should clear the stored session when verification is unauthorized`() = runTest {
        everySuspend { authRepository.getCurrentAuthSession() } returns AuthSession(
            AuthType.CLOUD,
            session,
            apiKey = "test-api-key",
        )
        every { umamiRepository.createCloudUmamiApi(any()) } returns api
        everySuspend { authRepository.clearStoredAuthSession() } returns Unit
        everySuspend { authRepository.verify(api) } calls {
            throw clientRequestException(HttpStatusCode.Unauthorized)
        }

        orchestrator.getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { authRepository.clearStoredAuthSession() }
    }

    @Test
    fun `should clear the stored session when the instance url is missing`() = runTest {
        everySuspend { authRepository.getCurrentAuthSession() } returns AuthSession(AuthType.SELF_HOSTED, session)
        everySuspend { authRepository.clearStoredAuthSession() } returns Unit

        orchestrator.getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { authRepository.clearStoredAuthSession() }
        verify(exactly(0)) { umamiRepository.createSelfHostedUmamiApi(any(), any()) }
    }

    private suspend fun clientRequestException(status: HttpStatusCode): ClientRequestException {
        val api = UmamiApi {
            httpClientEngine = MockEngine { respond("", status) }
            logger = NoOpLogger
        }

        return assertFailsWith { api.auth().verify() }
    }

    private object NoOpLogger : UmamiLogger {
        override fun log(severity: UmamiLogger.Severity, message: String, throwable: Throwable?) = Unit
    }
}
