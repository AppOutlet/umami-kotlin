package dev.appoutlet.kombu.feature.signin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import dev.appoutlet.kombu.core.ui.modifier.screenPadding
import dev.appoutlet.kombu.core.ui.modifier.widthInCompact
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_hint
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_title
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_footnote
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_cloud
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_self_hosted
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_hide
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_show
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_self_hosted_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_submit
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_welcome

private val SignInFormPanelMinWidth = 400.dp

/**
 * Sign-in screen for the Kombu sample, supporting self-hosted credentials and Umami Cloud API
 * keys. The screen owns only local UI state; submitting the form is delegated to [onSignIn].
 *
 * @param enabled whether the form accepts input. Combine with [loading] through the screen itself.
 * @param loading whether a sign-in attempt is in flight, disabling the form and showing progress.
 */
@Composable
fun SignInScreen(
    modifier: Modifier = Modifier,
    state: SignInFormState = rememberSignInFormState(),
    enabled: Boolean = true,
    loading: Boolean = false,
    onSignIn: () -> Unit = {},
) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SignInContent(
            state = state,
            enabled = enabled,
            loading = loading,
            onSignIn = onSignIn,
            showBrandPanel = windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND),
        )
    }
}

@Composable
private fun SignInContent(
    state: SignInFormState,
    enabled: Boolean,
    loading: Boolean,
    onSignIn: () -> Unit,
    showBrandPanel: Boolean,
) {
    val signInFormMaxWidth by animateDpAsState(
        targetValue = if (showBrandPanel) {
        SignInFormPanelMinWidth
    } else {
        WIDTH_DP_EXPANDED_LOWER_BOUND.dp
    }
    )

    Row {
        AnimatedVisibility(
            modifier = Modifier.weight(1f),
            visible = showBrandPanel,
        ) {
            SignInBrandPanel(
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(Modifier.widthIn(min = SignInFormPanelMinWidth, max = signInFormMaxWidth)) {
            SignInForm(
                state = state,
                enabled = enabled,
                loading = loading,
                onSignIn = onSignIn,
                showHeader = showBrandPanel.not(),
                modifier = Modifier
                    .widthIn(min = 400.dp)
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .screenPadding(),
            )
        }
    }
}

@Composable
private fun SignInForm(
    state: SignInFormState,
    enabled: Boolean,
    loading: Boolean,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean,
) {
    val controlsEnabled = enabled && !loading

    Column(
        modifier = modifier.testTag("SignInScreen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(visible = showHeader) {
            SignInMobileHeader()
        }

        Column(
            modifier = Modifier.widthInCompact(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        ) {
            SignInModeSelector(
                selectedMode = state.mode,
                enabled = controlsEnabled,
                onModeSelected = { state.mode = it },
            )

            AnimatedContent(
                targetState = state.mode,
                modifier = Modifier.fillMaxWidth(),
                label = "SignInModeContent",
            ) { mode ->
                when (mode) {
                    SignInMode.SELF_HOSTED -> SignInSelfHostedContent(
                        state = state,
                        enabled = controlsEnabled,
                        onSignIn = onSignIn,
                    )

                    SignInMode.CLOUD -> SignInCloudContent(
                        state = state,
                        enabled = controlsEnabled,
                    )
                }
            }

            SignInSubmitButton(loading = loading, enabled = controlsEnabled, onClick = onSignIn)
        }
    }
}

@Composable
private fun SignInSelfHostedContent(state: SignInFormState, enabled: Boolean, onSignIn: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_welcome,
            subtitle = Res.string.sign_in_self_hosted_subtitle,
        )
        SignInSelfHostedFields(state = state, enabled = enabled, onSignIn = onSignIn)
    }
}

@Composable
private fun SignInCloudContent(state: SignInFormState, enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_cloud_title,
            subtitle = Res.string.sign_in_cloud_subtitle,
        )
        SignInCloudFields(state = state, enabled = enabled)
    }
}

@Composable
private fun SignInFormHeader(title: StringResource, subtitle: StringResource) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SignInFormFootnote() {
    Text(
        text = stringResource(Res.string.sign_in_footnote),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SignInModeSelector(selectedMode: SignInMode, enabled: Boolean, onModeSelected: (SignInMode) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SignInMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = SignInMode.entries.size,
                ),
                icon = {},
                modifier = Modifier
                    .weight(1f)
                    .testTag(mode.testTag),
            ) {
                Text(text = stringResource(mode.label))
            }
        }
    }
}

@Composable
private fun SignInSelfHostedFields(state: SignInFormState, enabled: Boolean, onSignIn: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        OutlinedTextField(
            value = state.instanceUrl,
            onValueChange = { state.instanceUrl = it },
            label = { Text(stringResource(Res.string.sign_in_instance_url_label)) },
            placeholder = { Text(stringResource(Res.string.sign_in_instance_url_placeholder)) },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("SignInInstanceUrl"),
        )
        OutlinedTextField(
            value = state.username,
            onValueChange = { state.username = it },
            label = { Text(stringResource(Res.string.sign_in_username_label)) },
            placeholder = { Text(stringResource(Res.string.sign_in_username_placeholder)) },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("SignInUsername"),
        )
        SignInPasswordField(state = state, enabled = enabled, onSignIn = onSignIn)
    }
}

@Composable
private fun SignInPasswordField(state: SignInFormState, enabled: Boolean, onSignIn: () -> Unit) {
    OutlinedTextField(
        value = state.password,
        onValueChange = { state.password = it },
        label = { Text(stringResource(Res.string.sign_in_password_label)) },
        placeholder = { Text(stringResource(Res.string.sign_in_password_placeholder)) },
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (state.passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            TextButton(
                onClick = { state.passwordVisible = !state.passwordVisible },
                enabled = enabled,
            ) {
                Text(
                    if (state.passwordVisible) {
                        stringResource(Res.string.sign_in_password_hide)
                    } else {
                        stringResource(Res.string.sign_in_password_show)
                    },
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSignIn() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("SignInPassword"),
    )
}

@Composable
private fun SignInCloudFields(state: SignInFormState, enabled: Boolean) {
    OutlinedTextField(
        value = state.apiKey,
        onValueChange = { state.apiKey = it },
        label = { Text(stringResource(Res.string.sign_in_api_key_label)) },
        placeholder = { Text(stringResource(Res.string.sign_in_api_key_placeholder)) },
        supportingText = { Text(stringResource(Res.string.sign_in_api_key_hint)) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("SignInApiKey"),
    )
}

@Composable
private fun SignInSubmitButton(loading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Column {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("SignInSubmit")
                .padding(bottom = MaterialTheme.spacing.extraSmall),
        ) {
            AnimatedContent(targetState = loading) { isLoading ->
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("SignInLoading"),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.sign_in_submit),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        SignInFormFootnote()
    }
}

private val SignInMode.label: StringResource
    get() = when (this) {
        SignInMode.SELF_HOSTED -> Res.string.sign_in_mode_self_hosted
        SignInMode.CLOUD -> Res.string.sign_in_mode_cloud
    }

private val SignInMode.testTag: String
    get() = when (this) {
        SignInMode.SELF_HOSTED -> "SignInModeSelfHosted"
        SignInMode.CLOUD -> "SignInModeCloud"
    }
