package dev.appoutlet.kombu.feature.signin

import org.jetbrains.compose.resources.StringResource

/**
 * Authentication mode offered by the sign-in screen.
 */
enum class SignInMode {
    SELF_HOSTED,
    CLOUD,
}

/**
 * State of the sign-in screen.
 *
 * Form values are kept in Compose; this state only models the sign-in operation, so invalid
 * combinations such as submitting and showing an error at the same time are impossible.
 */
sealed interface SignInState {
    data object Loading : SignInState
    data object Idle : SignInState
    data object Submitting : SignInState
    data class Error(val message: StringResource) : SignInState
}

/**
 * Sign-in requests emitted by the screen.
 *
 * The selected mode and its arguments live in Compose and are carried by the event itself.
 */
sealed interface SignInEvent {
    data class SignInSelfHostedEvent(val url: String, val username: String, val password: String) : SignInEvent

    data class SignInCloud(val apiKey: String) : SignInEvent
}

/**
 * One-off effects emitted by [SignInViewModel].
 */
sealed interface SignInSideEffect {
    data object GoToMain : SignInSideEffect
}
