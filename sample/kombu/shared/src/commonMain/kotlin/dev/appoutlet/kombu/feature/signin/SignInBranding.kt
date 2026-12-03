package dev.appoutlet.kombu.feature.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.appoutlet.kombu.core.ui.theme.spacing
import org.jetbrains.compose.resources.stringResource
import umami_kotlin.sample.kombu.shared.generated.resources.Res
import umami_kotlin.sample.kombu.shared.generated.resources.common_app_name
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_headline
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_mark
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_subheadline
import umami_kotlin.sample.kombu.shared.generated.resources.sign_in_brand_version

private val SignInBrandPanelPadding = 64.dp
private val SignInHeroMaxWidth = 460.dp
private val SignInHeroTextMaxWidth = 390.dp
private val SignInDesktopMarkSize = 40.dp
private val SignInMobileMarkSize = 36.dp
private const val SignInSubtitleAlpha = 0.85f
private const val SignInFooterAlpha = 0.65f

/**
 * Full-height brand panel shown beside the form on wide screens.
 */
@Composable
internal fun SignInBrandPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.primary)
            .padding(SignInBrandPanelPadding),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        SignInBrandMark(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            labelColor = MaterialTheme.colorScheme.onPrimary,
            markSize = SignInDesktopMarkSize,
        )
        Column(
            modifier = Modifier.widthIn(max = SignInHeroMaxWidth),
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
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = SignInSubtitleAlpha),
                modifier = Modifier.widthIn(max = SignInHeroTextMaxWidth),
            )
        }
        Text(
            text = stringResource(Res.string.sign_in_brand_version),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = SignInFooterAlpha),
        )
    }
}

/**
 * Compact brand header shown above the form on narrow screens.
 */
@Composable
internal fun SignInMobileHeader(modifier: Modifier = Modifier) {
    SignInBrandMark(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        labelColor = MaterialTheme.colorScheme.onSurface,
        markSize = SignInMobileMarkSize,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.medium,
            )
            .testTag("SignInMobileHeader"),
    )
}

@Composable
private fun SignInBrandMark(
    containerColor: Color,
    contentColor: Color,
    labelColor: Color,
    markSize: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(markSize)
                .background(containerColor, MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.sign_in_brand_mark),
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
            )
        }
        Text(
            text = stringResource(Res.string.common_app_name),
            style = MaterialTheme.typography.titleLarge,
            color = labelColor,
        )
    }
}
