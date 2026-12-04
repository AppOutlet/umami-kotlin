package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_hint
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_label
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_api_key_placeholder
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_subtitle
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_cloud_title

@Composable
internal fun SignInCloudContent(state: SignInFormState, enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
        SignInFormHeader(
            title = Res.string.sign_in_cloud_title,
            subtitle = Res.string.sign_in_cloud_subtitle,
        )
        SignInCloudFields(state = state, enabled = enabled)
    }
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
