package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.data.auth.model.AuthSession
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Single

/**
 * Persists the authenticated [AuthSession] for later restoration.
 */
internal interface AuthSessionStore {
    suspend fun save(authSession: AuthSession)
}

/**
 * [AuthSessionStore] backed by KSafe encrypted storage.
 */
@Single
internal class SessionStore(private val kSafe: KSafe) : AuthSessionStore {
    override suspend fun save(authSession: AuthSession) {
        kSafe.put(AUTH_SESSION_KEY, authSession)
    }

    private companion object {
        const val AUTH_SESSION_KEY = "authSession"
    }
}
