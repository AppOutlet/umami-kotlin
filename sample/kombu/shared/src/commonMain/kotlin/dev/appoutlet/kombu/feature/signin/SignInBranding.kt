package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.appoutlet.kombu.BuildKonfig
import dev.appoutlet.kombu.core.ui.modifier.widthInCompact
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.common_app_name
import umami_kotlin.sample.kombu.shared.generated.resources.ic_launcher
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_headline
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_subheadline
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_version

/**
 * Full-height brand panel shown beside the form on wide screens.
 */
@Composable
internal fun SignInBrandPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.primary)
            .padding(MaterialTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        SignInBrandMark(labelColor = MaterialTheme.colorScheme.onPrimary)

        Column(
            modifier = Modifier.widthInCompact(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.sign_in_brand_headline),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                text = stringResource(Res.string.sign_in_brand_subheadline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f),
                modifier = Modifier.widthIn(max = 390.dp),
            )
        }
        Text(
            text = stringResource(Res.string.sign_in_brand_version, BuildKonfig.versionName),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f),
        )
    }
}

/**
 * Compact brand header shown above the form on narrow screens.
 */
@Composable
internal fun SignInMobileHeader(modifier: Modifier = Modifier) {
    SignInBrandMark(
        modifier = modifier.fillMaxWidth().testTag("SignInMobileHeader").padding(bottom = MaterialTheme.spacing.large),
        labelColor = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun SignInBrandMark(labelColor: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_launcher),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )

        Text(
            text = stringResource(Res.string.common_app_name),
            style = MaterialTheme.typography.titleLarge,
            color = labelColor,
        )
    }
}
