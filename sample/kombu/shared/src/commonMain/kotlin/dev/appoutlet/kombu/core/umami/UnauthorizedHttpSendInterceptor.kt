package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.kombu.core.logging.logger
import dev.appoutlet.kombu.data.auth.AuthRepository
import io.ktor.client.plugins.HttpSendInterceptor
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.Single

/**
 * Detects `401 Unauthorized` responses, clears the stored credential, and broadcasts the
 * invalidation on [UnauthorizedSessionEvents]. Installed on every client created through
 * `UmamiRepository`, including sign-in style calls (login, API-key validation, launch
 * verification); the UI reacts based on the current route — see `ClearSessionOnUnauthorized`
 * in `Navigation`.
 *
 * The response is always returned untouched, so `expectSuccess` still throws to the
 * original caller, even if clearing the stored credential fails.
 */
@Open
@Single
internal class UnauthorizedHttpSendInterceptor(
    private val authRepository: AuthRepository,
) {

    private val log by logger()

    val interceptor: HttpSendInterceptor = { request ->
        val call = execute(request)

        if (call.response.status == HttpStatusCode.Unauthorized) {
            log.w { "401 Unauthorized from ${request.url.build().encodedPath}" }
            clearStoredSession()
            UnauthorizedSessionEvents.notifyUnauthorized()
        }

        call
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun clearStoredSession() {
        try {
            authRepository.clearStoredAuthSession()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            log.e("Failed to clear the stored session after a 401 response", exception)
        }
    }
}
