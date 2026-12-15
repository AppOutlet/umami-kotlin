package dev.appoutlet.kombu.data.auth.model

import dev.appoutlet.umami.domain.Session
import kotlinx.serialization.Serializable

/**
 * Persisted authentication state.
 *
 * [instanceUrl] is the self-hosted instance entered on the Sign In screen and is `null` for
 * Umami Cloud sessions. [apiKey] is the Cloud API key and is `null` for self-hosted sessions.
 */
@Serializable
internal data class AuthSession(
    val authType: AuthType,
    val session: Session,
    val instanceUrl: String? = null,
    val apiKey: String? = null,
)
