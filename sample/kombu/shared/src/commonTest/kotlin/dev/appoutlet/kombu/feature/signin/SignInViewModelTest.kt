package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.testing.ViewModelTest
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.umami.UmamiRepository
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.User
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.util.network.UnresolvedAddressException
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_generic
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_host
import kotlin.test.Test
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class SignInViewModelTest : ViewModelTest<SignInViewModel, SignInState, SignInSideEffect>() {
    private val authRepository = mock<AuthRepository>()
    private val umamiRepository = mock<UmamiRepository>()
    private val api = UmamiApi { httpClientEngine = MockEngine { respond("") } }
    private val session = Session(
        token = "test-token",
        user = User(
            id = "user-id",
            username = "testuser",
            role = "admin",
            createdAt = Instant.parse("2023-01-01T00:00:00Z"),
        ),
    )

    override fun createViewModel() = SignInViewModel(
        authRepository = authRepository,
        umamiRepository = umamiRepository,
    )

    @Test
    fun `should go to main on a successful cloud sign in`() {
        every { umamiRepository.createCloudUmamiApi() } returns api
        everySuspend { authRepository.signInToCloud(api, "api-key") } returns session

        assert {
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Idle)
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) { authRepository.signInToCloud(api, "api-key") }
        }
    }

    @Test
    fun `should go to main on a successful self hosted sign in`() {
        every { umamiRepository.createSelfHostedUmamiApi("https://analytics.example.com") } returns api
        everySuspend {
            authRepository.signInToSelfHosted(api, "https://analytics.example.com", "you@example.com", "secret")
        } returns session

        assert {
            viewModel.onEvent(
                SignInEvent.SignInSelfHostedEvent(
                    url = "https://analytics.example.com",
                    username = "you@example.com",
                    password = "secret",
                ),
            )

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Idle)
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) {
                authRepository.signInToSelfHosted(
                    api,
                    "https://analytics.example.com",
                    "you@example.com",
                    "secret",
                )
            }
        }
    }

    @Test
    fun `should surface a host error when the server is unreachable`() {
        every { umamiRepository.createCloudUmamiApi() } returns api
        everySuspend { authRepository.signInToCloud(api, "api-key") } calls {
            throw UnresolvedAddressException()
        }

        assert {
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_host))
        }
    }

    @Test
    fun `should surface a generic error when sign in fails`() {
        every { umamiRepository.createSelfHostedUmamiApi("https://analytics.example.com") } returns api
        everySuspend {
            authRepository.signInToSelfHosted(api, "https://analytics.example.com", "you@example.com", "secret")
        } calls {
            throw IllegalStateException("boom")
        }

        assert {
            viewModel.onEvent(
                SignInEvent.SignInSelfHostedEvent(
                    url = "https://analytics.example.com",
                    username = "you@example.com",
                    password = "secret",
                ),
            )

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_generic))
        }
    }
}
