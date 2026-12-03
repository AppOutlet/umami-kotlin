package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_hint
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_footnote
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_title
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_cloud
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_self_hosted
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_hide
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_show
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_self_hosted_footnote
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_self_hosted_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_submit
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_welcome

private val SignInWideLayoutBreakpoint = 840.dp
private val SignInFormMaxWidth = 460.dp
private val SignInBrandPanelWeight = 0.48f
private val SignInFormPanelWeight = 0.52f
private val SignInSubmitMinHeight = 48.dp
private val SignInProgressSize = 20.dp
private val SignInProgressStrokeWidth = 2.dp
private val SignInModeWeight = 1f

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
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (maxWidth >= SignInWideLayoutBreakpoint) {
            SignInWideLayout(
                state = state,
                enabled = enabled,
                loading = loading,
                onSignIn = onSignIn,
            )
        } else {
            SignInCompactLayout(
                state = state,
                enabled = enabled,
                loading = loading,
                onSignIn = onSignIn,
            )
        }
    }
}

@Composable
private fun SignInWideLayout(state: SignInFormState, enabled: Boolean, loading: Boolean, onSignIn: () -> Unit) {
    Row(Modifier.fillMaxSize()) {
        SignInBrandPanel(
            modifier = Modifier
                .fillMaxHeight()
                .weight(SignInBrandPanelWeight),
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(SignInFormPanelWeight),
            contentAlignment = Alignment.Center,
        ) {
            SignInForm(
                state = state,
                enabled = enabled,
                loading = loading,
                onSignIn = onSignIn,
                modifier = Modifier
                    .widthIn(max = SignInFormMaxWidth)
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.extraLarge),
            )
        }
    }
}

@Composable
private fun SignInCompactLayout(state: SignInFormState, enabled: Boolean, loading: Boolean, onSignIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SignInMobileHeader()
        SignInForm(
            state = state,
            enabled = enabled,
            loading = loading,
            onSignIn = onSignIn,
            modifier = Modifier
                .widthIn(max = SignInFormMaxWidth)
                .fillMaxWidth()
                .padding(
                    start = MaterialTheme.spacing.medium,
                    top = MaterialTheme.spacing.large,
                    end = MaterialTheme.spacing.medium,
                    bottom = MaterialTheme.spacing.extraLarge,
                ),
        )
    }
}

@Composable
private fun SignInForm(
    state: SignInFormState,
    enabled: Boolean,
    loading: Boolean,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val controlsEnabled = enabled && !loading
    val isCloud = state.mode == SignInMode.CLOUD

    Column(
        modifier = modifier.testTag("SignInScreen"),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        SignInFormHeader(isCloud = isCloud)

        SignInModeSelector(
            selectedMode = state.mode,
            enabled = controlsEnabled,
            onModeSelected = { state.mode = it },
        )

        when (state.mode) {
            SignInMode.SELF_HOSTED -> SignInSelfHostedFields(
                state = state,
                enabled = controlsEnabled,
                onSignIn = onSignIn,
            )

            SignInMode.CLOUD -> SignInCloudFields(state = state, enabled = controlsEnabled)
        }

        SignInSubmitButton(loading = loading, enabled = controlsEnabled, onClick = onSignIn)

        SignInFormFootnote(isCloud = isCloud)
    }
}

@Composable
private fun SignInFormHeader(isCloud: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
        Text(
            text = if (isCloud) {
                stringResource(Res.string.sign_in_cloud_title)
            } else {
                stringResource(Res.string.sign_in_welcome)
            },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = if (isCloud) {
                stringResource(Res.string.sign_in_cloud_subtitle)
            } else {
                stringResource(Res.string.sign_in_self_hosted_subtitle)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SignInFormFootnote(isCloud: Boolean) {
    Text(
        text = if (isCloud) {
            stringResource(Res.string.sign_in_cloud_footnote)
        } else {
            stringResource(Res.string.sign_in_self_hosted_footnote)
        },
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
                    .weight(SignInModeWeight)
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
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SignInSubmitMinHeight)
            .testTag("SignInSubmit"),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(SignInProgressSize)
                    .testTag("SignInLoading"),
                strokeWidth = SignInProgressStrokeWidth,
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
