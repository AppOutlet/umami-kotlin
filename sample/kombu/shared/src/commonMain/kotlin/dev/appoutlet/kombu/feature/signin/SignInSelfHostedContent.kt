package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_instance_url_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_hide
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_password_show
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_self_hosted_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_username_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_welcome

@Composable
internal fun SignInSelfHostedContent(state: SignInFormState, enabled: Boolean, onSignIn: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_welcome,
            subtitle = Res.string.sign_in_self_hosted_subtitle,
        )
        SignInSelfHostedFields(state = state, enabled = enabled, onSignIn = onSignIn)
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
