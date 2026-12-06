package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.Session
import org.koin.core.annotation.Single

/**
 * Validates Umami credentials and persists the resulting [AuthSession].
 *
 * Callers provide the [UmamiApi] client that matches the sign-in choice. The resulting [Session]
 * is returned and any transport or authentication failure propagates to the caller.
 */
@Open
@Single
internal class AuthRepository(private val authSessionStore: AuthSessionStore) {

    suspend fun signInToCloud(api: UmamiApi, apiKey: String): Session {
        val session = api.auth().login(apiKey)
        authSessionStore.save(AuthSession(AuthType.CLOUD, session, instanceUrl = null))
        return session
    }

    suspend fun signInToSelfHosted(
        api: UmamiApi,
        instanceUrl: String,
        username: String,
        password: String,
    ): Session {
        val session = api.auth().login(username, password)
        authSessionStore.save(AuthSession(AuthType.SELF_HOSTED, session, instanceUrl))
        return session
    }
}
