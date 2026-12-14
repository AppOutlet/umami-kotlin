package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.testing.clientRequestException
import dev.appoutlet.kombu.core.umami.UmamiRepository
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.kombu.data.auth.model.fixture
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.util.logger.UmamiLogger
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class SignInOrchestratorTest {
    private val mockAuthRepository = mock<AuthRepository>()
    private val mockUmamiRepository = mock<UmamiRepository>()
    private val orchestrator = SignInOrchestrator(mockAuthRepository, mockUmamiRepository)
    private val api = UmamiApi()
    private val session = Session.fixture()

    @Test
    fun `should return null when no session is stored`() = runTest {
        everySuspend { mockAuthRepository.getCurrentAuthSession() } returns null

        orchestrator.getCurrentSession() shouldBe null

        verifyNoMoreCalls(mockUmamiRepository)
    }

    @Test
    fun `should restore a cloud session when verification succeeds`() = runTest {
        everySuspend { mockAuthRepository.getCurrentAuthSession() } returns AuthSession.fixture()
        every { mockUmamiRepository.createCloudUmamiApi() } returns api
        everySuspend { mockAuthRepository.verify(api) } returns session.user

        orchestrator.getCurrentSession() shouldBe session

        verify(exactly(1)) { mockUmamiRepository.createCloudUmamiApi() }
        verifySuspend(exactly(0)) { mockAuthRepository.clearStoredAuthSession() }
    }

    @Test
    fun `should restore a self hosted session from the stored instance url`() = runTest {
        val expectedAuthSession = AuthSession.fixture(authType = AuthType.SELF_HOSTED)
        val instanceUrl = requireNotNull(expectedAuthSession.instanceUrl)
        everySuspend { mockAuthRepository.getCurrentAuthSession() } returns expectedAuthSession
        every { mockUmamiRepository.createSelfHostedUmamiApi(instanceUrl) } returns api
        everySuspend { mockAuthRepository.verify(api) } returns session.user

        orchestrator.getCurrentSession() shouldBe session

        verify(exactly(1)) { mockUmamiRepository.createSelfHostedUmamiApi(instanceUrl) }
    }

    @Test
    fun `should clear the stored session when verification is unauthorized`() = runTest {
        everySuspend { mockAuthRepository.getCurrentAuthSession() } returns AuthSession.fixture()
        every { mockUmamiRepository.createCloudUmamiApi() } returns api
        everySuspend { mockAuthRepository.clearStoredAuthSession() } returns Unit
        everySuspend { mockAuthRepository.verify(api) } calls {
            throw clientRequestException(HttpStatusCode.Unauthorized)
        }

        orchestrator.getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { mockAuthRepository.clearStoredAuthSession() }
    }

    @Test
    fun `should clear the stored session when the instance url is missing`() = runTest {
        everySuspend { mockAuthRepository.getCurrentAuthSession() } returns AuthSession.fixture(
            authType = AuthType.SELF_HOSTED,
            instanceUrl = null,
        )
        everySuspend { mockAuthRepository.clearStoredAuthSession() } returns Unit

        orchestrator.getCurrentSession() shouldBe null

        verifySuspend(exactly(1)) { mockAuthRepository.clearStoredAuthSession() }
        verifyNoMoreCalls(mockUmamiRepository)
    }
}
