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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import dev.appoutlet.kombu.core.ui.modifier.screenPadding
import dev.appoutlet.kombu.core.ui.modifier.widthInCompact
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_footnote
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_cloud
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_mode_self_hosted
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_submit

private val SignInFormPanelMinWidth = 400.dp

/**
 * Sign-in screen for the Kombu sample, supporting self-hosted credentials and Umami Cloud API
 * keys. The selected mode and the form values live in Compose only; [SignInState] models just the
 * sign-in operation.
 */
@Composable
fun SignInScreen(state: SignInState, onEvent: (SignInEvent) -> Unit, modifier: Modifier = Modifier) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SignInContent(
            state = state,
            onEvent = onEvent,
            showBrandPanel = windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND),
        )
    }
}

@Composable
private fun SignInContent(state: SignInState, onEvent: (SignInEvent) -> Unit, showBrandPanel: Boolean) {
    val signInFormMaxWidth by animateDpAsState(
        targetValue = if (showBrandPanel) {
            SignInFormPanelMinWidth
        } else {
            WIDTH_DP_EXPANDED_LOWER_BOUND.dp
        },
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
            AnimatedContent(targetState = state  is SignInState.Loading) { isLoading ->
                if (isLoading) {
                    SignInLoading(modifier = Modifier.fillMaxSize())
                } else {
                    SignInForm(
                        state = state,
                        onEvent = onEvent,
                        showHeader = showBrandPanel.not(),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .screenPadding(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignInLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.testTag("SignInLoadingScreen"),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun SignInForm(
    state: SignInState,
    onEvent: (SignInEvent) -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean,
) {
    val controlsEnabled = state !is SignInState.Submitting
    val errorMessage = (state as? SignInState.Error)?.message

    var mode by remember { mutableStateOf(SignInMode.SELF_HOSTED) }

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
                selectedMode = mode,
                enabled = controlsEnabled,
                onModeSelected = { mode = it },
            )

            AnimatedContent(
                targetState = mode,
                modifier = Modifier.fillMaxWidth(),
                label = "SignInModeContent",
            ) { selectedMode ->
                when (selectedMode) {
                    SignInMode.SELF_HOSTED -> SignInSelfHostedContent(
                        enabled = controlsEnabled,
                        loading = state is SignInState.Submitting,
                        error = errorMessage,
                        onSubmit = { instanceUrl, username, password ->
                            onEvent(
                                SignInEvent.SignInSelfHostedEvent(
                                    url = instanceUrl,
                                    username = username,
                                    password = password,
                                ),
                            )
                        },
                    )

                    SignInMode.CLOUD -> SignInCloudContent(
                        enabled = controlsEnabled,
                        loading = state is SignInState.Submitting,
                        error = errorMessage,
                        onSubmit = { apiKey -> onEvent(SignInEvent.SignInCloud(apiKey)) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SignInFormHeader(title: StringResource, subtitle: StringResource) {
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
internal fun SignInErrorMessage(message: StringResource) {
    Text(
        text = stringResource(message),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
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
internal fun SignInSubmitButton(loading: Boolean, enabled: Boolean, onClick: () -> Unit) {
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
