package dev.appoutlet.kombu.feature.signin

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.appoutlet.kombu.core.ui.theme.KombuTheme
import io.kotest.matchers.shouldBe
import org.jetbrains.compose.resources.getString
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_title
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_error_generic
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_submit
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_welcome
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SignInScreenTest {
    @Test
    fun `should show a loading indicator while checking the session`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen(state = SignInState.Loading, onEvent = {}) } }

        onNodeWithTag("SignInLoadingScreen").assertIsDisplayed()
        onNodeWithTag("SignInInstanceUrl").assertDoesNotExist()
        onNodeWithTag("SignInSubmit").assertDoesNotExist()
    }

    @Test
    fun `should render the self hosted sign in form`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen(state = SignInState.Idle, onEvent = {}) } }

        onNodeWithTag("SignInLoadingScreen").assertDoesNotExist()
        onNodeWithText(getString(Res.string.sign_in_welcome)).assertIsDisplayed()
        onNodeWithTag("SignInInstanceUrl").assertIsDisplayed()
        onNodeWithTag("SignInUsername").assertIsDisplayed()
        onNodeWithTag("SignInPassword").assertIsDisplayed()
        onNodeWithText(getString(Res.string.sign_in_submit)).assertIsDisplayed()
    }

    @Test
    fun `should switch to the cloud sign in form`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen(state = SignInState.Idle, onEvent = {}) } }

        onNodeWithTag("SignInModeCloud").performClick()

        onNodeWithText(getString(Res.string.sign_in_cloud_title)).assertIsDisplayed()
        onNodeWithTag("SignInApiKey").assertIsDisplayed()
    }

    @Test
    fun `should dispatch the self hosted sign in event`() = runComposeUiTest {
        val events = mutableListOf<SignInEvent>()

        setContent {
            KombuTheme {
                SignInScreen(
                    state = SignInState.Idle,
                    onEvent = { events += it },
                )
            }
        }

        onNodeWithTag("SignInInstanceUrl").performTextInput("https://analytics.example.com")
        onNodeWithTag("SignInUsername").performTextInput("you@example.com")
        onNodeWithTag("SignInPassword").performTextInput("secret")
        onNodeWithTag("SignInSubmit").performClick()

        events.last() shouldBe SignInEvent.SignInSelfHostedEvent(
            url = "https://analytics.example.com",
            username = "you@example.com",
            password = "secret",
        )
    }

    @Test
    fun `should dispatch the cloud sign in event`() = runComposeUiTest {
        val events = mutableListOf<SignInEvent>()

        setContent {
            KombuTheme {
                SignInScreen(
                    state = SignInState.Idle,
                    onEvent = { events += it },
                )
            }
        }

        onNodeWithTag("SignInModeCloud").performClick()
        onNodeWithTag("SignInApiKey").performTextInput("api-key")
        onNodeWithTag("SignInSubmit").performClick()

        events.last() shouldBe SignInEvent.SignInCloud("api-key")
    }

    @Test
    fun `should not dispatch an event when the form is blank`() = runComposeUiTest {
        val events = mutableListOf<SignInEvent>()

        setContent {
            KombuTheme {
                SignInScreen(
                    state = SignInState.Idle,
                    onEvent = { events += it },
                )
            }
        }

        onNodeWithTag("SignInSubmit").performClick()

        events shouldBe emptyList()
    }

    @Test
    fun `should disable the form while submitting`() = runComposeUiTest {
        setContent {
            KombuTheme {
                SignInScreen(
                    state = SignInState.Submitting,
                    onEvent = {},
                )
            }
        }

        onNodeWithTag("SignInLoading").assertIsDisplayed()
        onNodeWithTag("SignInSubmit").assertIsNotEnabled()
        onNodeWithTag("SignInInstanceUrl").assertIsNotEnabled()
    }

    @Test
    fun `should show an error message`() = runComposeUiTest {
        setContent {
            KombuTheme {
                SignInScreen(
                    state = SignInState.Error(Res.string.sign_in_error_generic),
                    onEvent = {},
                )
            }
        }

        onNodeWithText(getString(Res.string.sign_in_error_generic)).assertIsDisplayed()
    }
}
