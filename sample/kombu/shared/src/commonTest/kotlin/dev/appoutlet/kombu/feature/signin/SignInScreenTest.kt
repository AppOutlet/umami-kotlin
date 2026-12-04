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
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_submit
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_welcome
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SignInScreenTest {
    @Test
    fun `should render the self hosted sign in form`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen() } }

        onNodeWithText(getString(Res.string.sign_in_welcome)).assertIsDisplayed()
        onNodeWithTag("SignInInstanceUrl").assertIsDisplayed()
        onNodeWithTag("SignInUsername").assertIsDisplayed()
        onNodeWithTag("SignInPassword").assertIsDisplayed()
        onNodeWithText(getString(Res.string.sign_in_submit)).assertIsDisplayed()
    }

    @Test
    fun `should switch to the cloud sign in form`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen() } }

        onNodeWithTag("SignInModeCloud").performClick()

        onNodeWithText(getString(Res.string.sign_in_cloud_title)).assertIsDisplayed()
        onNodeWithTag("SignInApiKey").assertIsDisplayed()
    }

    @Test
    fun `should keep typed values in the form state`() = runComposeUiTest {
        val state = SignInFormState()
        setContent { KombuTheme { SignInScreen(state = state) } }

        onNodeWithTag("SignInInstanceUrl").performTextInput("https://analytics.example.com")
        onNodeWithTag("SignInUsername").performTextInput("you@example.com")
        onNodeWithTag("SignInPassword").performTextInput("secret")

        state.instanceUrl shouldBe "https://analytics.example.com"
        state.username shouldBe "you@example.com"
        state.password shouldBe "secret"
    }

    @Test
    fun `should disable the form while loading`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen(loading = true) } }

        onNodeWithTag("SignInLoading").assertIsDisplayed()
        onNodeWithTag("SignInSubmit").assertIsNotEnabled()
        onNodeWithTag("SignInInstanceUrl").assertIsNotEnabled()
    }

    @Test
    fun `should disable the form when not enabled`() = runComposeUiTest {
        setContent { KombuTheme { SignInScreen(enabled = false) } }

        onNodeWithTag("SignInSubmit").assertIsNotEnabled()
        onNodeWithTag("SignInPassword").assertIsNotEnabled()
    }
}
