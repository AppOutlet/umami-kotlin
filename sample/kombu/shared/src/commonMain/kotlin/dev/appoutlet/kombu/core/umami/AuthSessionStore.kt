package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.data.auth.model.AuthSession
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Single

/**
 * Persists the authenticated [AuthSession] for later restoration.
 */
internal interface AuthSessionStore {
    suspend fun save(authSession: AuthSession)
    suspend fun get(): AuthSession?
    suspend fun clear()
}

/**
 * [AuthSessionStore] backed by KSafe encrypted storage.
 */
@Single
internal class SessionStore(private val kSafe: KSafe) : AuthSessionStore {
    override suspend fun save(authSession: AuthSession) {
        kSafe.put(AUTH_SESSION_KEY, authSession)
    }

    override suspend fun get(): AuthSession? = kSafe.get<AuthSession?>(AUTH_SESSION_KEY, null)

    override suspend fun clear() {
        kSafe.delete(AUTH_SESSION_KEY)
    }

    private companion object {
        const val AUTH_SESSION_KEY = "authSession"
    }
}
