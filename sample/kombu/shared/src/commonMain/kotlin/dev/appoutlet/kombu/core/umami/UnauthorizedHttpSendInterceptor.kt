package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.kombu.core.logging.logger
import io.ktor.client.plugins.HttpSendInterceptor
import io.ktor.http.HttpStatusCode
import org.koin.core.annotation.Single

/**
 * Detects `401 Unauthorized` responses and broadcasts them on [UnauthorizedSessionEvents].
 * Installed on every client created through `UmamiRepository`, including sign-in style
 * calls (login, API-key validation, launch verification); the UI reacts based on the
 * current route — see `ClearSessionOnUnauthorized` in `Navigation`.
 *
 * The response is always returned untouched, so `expectSuccess` still throws to the
 * original caller.
 */
@Open
@Single
internal class UnauthorizedHttpSendInterceptor {

    private val log by logger()

    val interceptor: HttpSendInterceptor = { request ->
        val call = execute(request)

        if (call.response.status == HttpStatusCode.Unauthorized) {
            log.w { "401 Unauthorized from ${request.url.build().encodedPath}" }
            UnauthorizedSessionEvents.notifyUnauthorized()
        }

        call
    }
}
