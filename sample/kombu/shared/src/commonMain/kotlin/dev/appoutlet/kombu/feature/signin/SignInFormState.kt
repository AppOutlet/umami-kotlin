package dev.appoutlet.kombu.feature.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Authentication mode offered by the sign-in screen.
 */
enum class SignInMode {
    SELF_HOSTED,
    CLOUD,
}

/**
 * Local UI state for [SignInScreen]. Hoisted so the later authentication integration can drive
 * the form and read its values without changing the screen layout.
 */
@Stable
class SignInFormState(
    mode: SignInMode = SignInMode.SELF_HOSTED,
    instanceUrl: String = "",
    username: String = "",
    password: String = "",
    apiKey: String = "",
    passwordVisible: Boolean = false,
) {
    var mode by mutableStateOf(mode)
    var instanceUrl by mutableStateOf(instanceUrl)
    var username by mutableStateOf(username)
    var password by mutableStateOf(password)
    var apiKey by mutableStateOf(apiKey)
    var passwordVisible by mutableStateOf(passwordVisible)

    companion object {
        val Saver: Saver<SignInFormState, Any> = listSaver(
            save = {
                listOf(
                    it.mode.name,
                    it.instanceUrl,
                    it.username,
                    it.password,
                    it.apiKey,
                    it.passwordVisible,
                )
            },
            restore = {
                SignInFormState(
                    mode = SignInMode.valueOf(it[0] as String),
                    instanceUrl = it[1] as String,
                    username = it[2] as String,
                    password = it[3] as String,
                    apiKey = it[4] as String,
                    passwordVisible = it[5] as Boolean,
                )
            },
        )
    }
}

@Composable
fun rememberSignInFormState(): SignInFormState = rememberSaveable(saver = SignInFormState.Saver) { SignInFormState() }
