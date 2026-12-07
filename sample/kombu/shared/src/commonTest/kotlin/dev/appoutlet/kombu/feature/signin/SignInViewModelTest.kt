package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.testing.ViewModelTest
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
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_api_key
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_credentials
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_generic
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_host
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class SignInViewModelTest : ViewModelTest<SignInViewModel, SignInState, SignInSideEffect>() {
    private val authRepository = mock<AuthRepository>()
    private val umamiRepository = mock<UmamiRepository>()
    private val signInOrchestrator = SignInOrchestrator(authRepository, umamiRepository)
    private val api = UmamiApi {
        httpClientEngine = MockEngine { respond("") }
        logger = NoOpLogger
    }
    private val session = Session(
        token = "test-token",
        user = User(
            id = "user-id",
            username = "testuser",
            role = "admin",
            createdAt = Instant.parse("2023-01-01T00:00:00Z"),
        ),
    )

    override fun createViewModel() = SignInViewModel(signInOrchestrator).also {
        everySuspend { authRepository.getCurrentAuthSession() } returns null
    }

    @Test
    fun `should start in the loading state`() {
        viewModel.container.stateFlow.value shouldBe SignInState.Loading
    }

    @Test
    fun `should go to main when a stored session is restored`() {
        everySuspend { authRepository.getCurrentAuthSession() } returns AuthSession(AuthType.CLOUD, session)
        every { umamiRepository.createCloudUmamiApi(any()) } returns api
        everySuspend { authRepository.verify(api) } returns session.user

        assert {
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) { authRepository.getCurrentAuthSession() }
            verifySuspend(exactly(1)) { authRepository.verify(api) }
        }
    }

    @Test
    fun `should show the sign in form when there is no stored session`() {
        assert {
            expectInternalState(SignInState.Idle)
            verifySuspend(exactly(1)) { authRepository.getCurrentAuthSession() }
        }
    }

    @Test
    fun `should go to main on a successful cloud sign in`() {
        every { umamiRepository.createCloudUmamiApi(any()) } returns api
        everySuspend { authRepository.signInToCloud(api, "api-key") } returns session

        assert {
            expectInternalState(SignInState.Idle)
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Idle)
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) { authRepository.signInToCloud(api, "api-key") }
        }
    }

    @Test
    fun `should go to main on a successful self hosted sign in`() {
        val instanceUrl = "https://analytics.example.com"
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api
        everySuspend {
            authRepository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")
        } returns session

        assert {
            expectInternalState(SignInState.Idle)
            viewModel.onEvent(
                SignInEvent.SignInSelfHostedEvent(
                    url = instanceUrl,
                    username = "you@example.com",
                    password = "secret",
                ),
            )

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Idle)
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) {
                authRepository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")
            }
        }
    }

    @Test
    fun `should surface an api key error when cloud sign in is rejected`() {
        every { umamiRepository.createCloudUmamiApi(any()) } returns api

        assert {
            val exception = clientRequestException(HttpStatusCode.Unauthorized)
            everySuspend { authRepository.signInToCloud(api, "api-key") } calls { throw exception }

            expectInternalState(SignInState.Idle)
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_api_key))
        }
    }

    @Test
    fun `should surface a credentials error when self hosted sign in is rejected`() {
        val instanceUrl = "https://analytics.example.com"
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api

        assert {
            val exception = clientRequestException(HttpStatusCode.Unauthorized)
            everySuspend {
                authRepository.signInToSelfHosted(api, instanceUrl, "you@example.com", "wrong-password")
            } calls { throw exception }

            expectInternalState(SignInState.Idle)
            viewModel.onEvent(
                SignInEvent.SignInSelfHostedEvent(
                    url = instanceUrl,
                    username = "you@example.com",
                    password = "wrong-password",
                ),
            )

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_credentials))
        }
    }

    @Test
    fun `should surface a host error when the server is unreachable`() {
        every { umamiRepository.createCloudUmamiApi(any()) } returns api
        everySuspend { authRepository.signInToCloud(api, "api-key") } calls {
            throw UnresolvedAddressException()
        }

        assert {
            expectInternalState(SignInState.Idle)
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_host))
        }
    }

    @Test
    fun `should surface a generic error when sign in fails`() {
        val instanceUrl = "https://analytics.example.com"
        every { umamiRepository.createSelfHostedUmamiApi(instanceUrl, any()) } returns api
        everySuspend {
            authRepository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")
        } calls {
            throw IllegalStateException("boom")
        }

        assert {
            expectInternalState(SignInState.Idle)
            viewModel.onEvent(
                SignInEvent.SignInSelfHostedEvent(
                    url = instanceUrl,
                    username = "you@example.com",
                    password = "secret",
                ),
            )

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_generic))
        }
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
