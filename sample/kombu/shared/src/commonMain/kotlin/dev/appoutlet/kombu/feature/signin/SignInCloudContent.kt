package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_hint
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_title

@Composable
internal fun SignInCloudContent(
    enabled: Boolean,
    loading: Boolean,
    error: StringResource?,
    onSubmit: (apiKey: String) -> Unit,
) {
    var apiKey by remember { mutableStateOf("") }

    val submit = {
        if (apiKey.isNotBlank()) {
            onSubmit(apiKey)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_cloud_title,
            subtitle = Res.string.sign_in_cloud_subtitle,
        )
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text(stringResource(Res.string.sign_in_api_key_label)) },
            placeholder = { Text(stringResource(Res.string.sign_in_api_key_placeholder)) },
            supportingText = { Text(stringResource(Res.string.sign_in_api_key_hint)) },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("SignInApiKey"),
        )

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
