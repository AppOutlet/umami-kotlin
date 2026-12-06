package dev.appoutlet.kombu.feature.signin

import androidx.lifecycle.ViewModel
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.umami.UmamiRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.KoinViewModel
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_api_key
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_credentials
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_generic
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_host

/**
 * MVI ViewModel for the sign-in screen.
 *
 * The screen sends the chosen sign-in mode together with its arguments. Cloud and self-hosted
 * sign-ins have separate paths, each creating the matching Umami API client and authenticating it
 * through [AuthRepository].
 */
@KoinViewModel
internal class SignInViewModel(
    private val authRepository: AuthRepository,
    private val umamiRepository: UmamiRepository,
) : ViewModel(), OrbitContainerHost<SignInState, SignInState, SignInSideEffect> {

    override val container = orbitContainer<SignInState, SignInSideEffect>(
        initialState = SignInState.Idle,
    ) { }

    fun onEvent(event: SignInEvent) {
        when (event) {
            is SignInEvent.SignInCloud -> onSignInCloud(event.apiKey)
            is SignInEvent.SignInSelfHostedEvent -> onSignInSelfHosted(event)
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun onSignInCloud(apiKey: String) = intent {
        reduce { SignInState.Submitting }

        val api = umamiRepository.createCloudUmamiApi()
        try {
            authRepository.signInToCloud(api, apiKey)
            reduce { SignInState.Idle }
            postSideEffect(SignInSideEffect.GoToMain)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: ClientRequestException) {
            reduce { SignInState.Error(Res.string.sign_in_error_api_key) }
        } catch (exception: UnresolvedAddressException) {
            reduce { SignInState.Error(Res.string.sign_in_error_host) }
        } catch (exception: Exception) {
            reduce { SignInState.Error(Res.string.sign_in_error_generic) }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun onSignInSelfHosted(event: SignInEvent.SignInSelfHostedEvent) = intent {
        reduce { SignInState.Submitting }

        val api = umamiRepository.createSelfHostedUmamiApi(event.url)
        try {
            authRepository.signInToSelfHosted(api, event.username, event.password)
            reduce { SignInState.Idle }
            postSideEffect(SignInSideEffect.GoToMain)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: ClientRequestException) {
            reduce { SignInState.Error(Res.string.sign_in_error_credentials) }
        } catch (exception: UnresolvedAddressException) {
            reduce { SignInState.Error(Res.string.sign_in_error_host) }
        } catch (exception: Exception) {
            reduce { SignInState.Error(Res.string.sign_in_error_generic) }
        }
    }
}
