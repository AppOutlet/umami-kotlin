package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.auth
import dev.appoutlet.umami.domain.Session
import org.koin.core.annotation.Single

/**
 * Validates Umami credentials.
 *
 * Callers provide the [UmamiApi] client that matches the sign-in choice. The resulting [Session]
 * is returned and any transport or authentication failure propagates to the caller.
 */
@Open
@Single
internal class AuthRepository {

    suspend fun signInToCloud(api: UmamiApi, apiKey: String): Session =
        api.auth().login(apiKey)

    suspend fun signInToSelfHosted(api: UmamiApi, username: String, password: String): Session =
        api.auth().login(username, password)
}
