package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.testing.ViewModelTest
import dev.appoutlet.kombu.core.testing.clientRequestException
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.fixture
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_api_key
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_credentials
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_generic
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_host
import kotlin.test.Test

internal class SignInViewModelTest : ViewModelTest<SignInViewModel, SignInState, SignInSideEffect>() {
    private val mockSignInOrchestrator = mock<SignInOrchestrator>(mode = MockMode.autoUnit)

    override fun createViewModel() = SignInViewModel(mockSignInOrchestrator).also {
        everySuspend { mockSignInOrchestrator.getCurrentSession() } returns null
    }

    @Test
    fun `should start in the loading state`() {
        viewModel.container.stateFlow.value shouldBe SignInState.Loading
    }

    @Test
    fun `should go to main when a stored session is restored`() {
        everySuspend { mockSignInOrchestrator.getCurrentSession() } returns Session.fixture()

        assert {
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) { mockSignInOrchestrator.getCurrentSession() }
        }
    }

    @Test
    fun `should show the sign in form when there is no stored session`() {
        assert {
            expectInternalState(SignInState.Idle)
            verifySuspend(exactly(1)) { mockSignInOrchestrator.getCurrentSession() }
        }
    }

    @Test
    fun `should go to main on a successful cloud sign in`() {
        everySuspend { mockSignInOrchestrator.signInToCloud("api-key") } returns Unit

        assert {
            expectInternalState(SignInState.Idle)
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Idle)
            expectSideEffect(SignInSideEffect.GoToMain)
            verifySuspend(exactly(1)) { mockSignInOrchestrator.signInToCloud("api-key") }
        }
    }

    @Test
    fun `should go to main on a successful self hosted sign in`() {
        val instanceUrl = "https://analytics.example.com"
        everySuspend {
            mockSignInOrchestrator.signInToSelfHosted(instanceUrl, "you@example.com", "secret")
        } returns Unit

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
                mockSignInOrchestrator.signInToSelfHosted(instanceUrl, "you@example.com", "secret")
            }
        }
    }

    @Test
    fun `should surface an api key error when cloud sign in is rejected`() {
        assert {
            val exception = clientRequestException(HttpStatusCode.Unauthorized)
            everySuspend { mockSignInOrchestrator.signInToCloud("api-key") } calls { throw exception }

            expectInternalState(SignInState.Idle)
            viewModel.onEvent(SignInEvent.SignInCloud("api-key"))

            expectInternalState(SignInState.Submitting)
            expectInternalState(SignInState.Error(Res.string.sign_in_error_api_key))
        }
    }

    @Test
    fun `should surface a credentials error when self hosted sign in is rejected`() {
        val instanceUrl = "https://analytics.example.com"

        assert {
            val exception = clientRequestException(HttpStatusCode.Unauthorized)
            everySuspend {
                mockSignInOrchestrator.signInToSelfHosted(instanceUrl, "you@example.com", "wrong-password")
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
        everySuspend { mockSignInOrchestrator.signInToCloud("api-key") } calls {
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
        everySuspend {
            mockSignInOrchestrator.signInToSelfHosted(instanceUrl, "you@example.com", "secret")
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
}
