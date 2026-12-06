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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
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
internal fun SignInSelfHostedContent(
    enabled: Boolean,
    loading: Boolean,
    error: StringResource?,
    onSubmit: (instanceUrl: String, username: String, password: String) -> Unit,
) {
    var instanceUrl by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val submit = {
        if (instanceUrl.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
            onSubmit(instanceUrl, username, password)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_welcome,
            subtitle = Res.string.sign_in_self_hosted_subtitle,
        )
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            SignInCredentialsFields(
                instanceUrl = instanceUrl,
                onInstanceUrlChange = { instanceUrl = it },
                username = username,
                onUsernameChange = { username = it },
                enabled = enabled,
            )
            SignInPasswordField(
                password = password,
                onPasswordChange = { password = it },
                enabled = enabled,
                onSubmit = submit,
            )
        }

        if (error != null) {
            SignInErrorMessage(message = error)
        }

        SignInSubmitButton(
            loading = loading,
            enabled = enabled,
            onClick = submit,
        )
    }
}

@Composable
private fun SignInCredentialsFields(
    instanceUrl: String,
    onInstanceUrlChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = instanceUrl,
        onValueChange = onInstanceUrlChange,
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
        value = username,
        onValueChange = onUsernameChange,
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
}

@Composable
private fun SignInPasswordField(
    password: String,
    onPasswordChange: (String) -> Unit,
    enabled: Boolean,
    onSubmit: () -> Unit,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(Res.string.sign_in_password_label)) },
        placeholder = { Text(stringResource(Res.string.sign_in_password_placeholder)) },
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            TextButton(
                onClick = { passwordVisible = !passwordVisible },
                enabled = enabled,
            ) {
                Text(
                    if (passwordVisible) {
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
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("SignInPassword"),
    )
}
