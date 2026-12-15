package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.kombu.core.umami.AuthSessionStore
import dev.appoutlet.kombu.core.umami.KSafeHeaders
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.Session
import org.koin.core.annotation.Single

/**
 * Validates Umami credentials, persists the resulting [AuthSession], and restores a stored session
 * at app launch.
 *
 * Sign-in callers provide the [UmamiApi] client that matches the sign-in choice. Session restoration
 * rebuilds that client from the persisted credential and validates it with `auth/verify`.
 */
@Open
@Single
internal class AuthRepository(
    private val authSessionStore: AuthSessionStore,
    private val kSafeHeaders: KSafeHeaders,
) {

    suspend fun signInToCloud(api: UmamiApi, apiKey: String): Session {
        val session = api.auth().login(apiKey)
        authSessionStore.save(AuthSession(AuthType.CLOUD, session, instanceUrl = null, apiKey = apiKey))
        return session
    }

    suspend fun signInToSelfHosted(api: UmamiApi, instanceUrl: String, username: String, password: String): Session {
        val session = api.auth().login(username, password)
        authSessionStore.save(AuthSession(AuthType.SELF_HOSTED, session, instanceUrl))
        return session
    }

    suspend fun verify(api: UmamiApi) = api.auth().verify()

    suspend fun getCurrentAuthSession() = authSessionStore.get()

    suspend fun clearStoredAuthSession() {
        authSessionStore.clear()
        kSafeHeaders.clear()
    }
}
