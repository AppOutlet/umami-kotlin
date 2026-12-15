package dev.appoutlet.kombu.feature.signin

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.kombu.core.logging.logger
import dev.appoutlet.kombu.core.umami.UmamiRepository
import dev.appoutlet.kombu.data.auth.AuthRepository
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.domain.Session
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import org.koin.core.annotation.Factory

@Open
@Factory
internal class SignInOrchestrator(
    private val authRepository: AuthRepository,
    private val umamiRepository: UmamiRepository,
) {
    private val log by logger()

    suspend fun getCurrentSession(): Session? {
        val authSession = authRepository.getCurrentAuthSession() ?: return null
        return verifyStoredSession(authSession)
    }

    private suspend fun verifyStoredSession(authSession: AuthSession): Session? {
        val api = createAuthenticatedApi(authSession)

        if (api == null) {
            authRepository.clearStoredAuthSession()
            return null
        }

        return try {
            val user = authRepository.verify(api)
            log.i { "User authenticated ${user.username}" }
            authSession.session
        } catch (exception: ClientRequestException) {
            if (exception.response.status == HttpStatusCode.Unauthorized) {
                authRepository.clearStoredAuthSession()
            }

            null
        }
    }

    private fun createAuthenticatedApi(authSession: AuthSession): UmamiApi? = when (authSession.authType) {
        AuthType.CLOUD -> umamiRepository.createCloudUmamiApi()
        AuthType.SELF_HOSTED -> createAuthenticatedSelfHostedApi(authSession)
    }

    private fun createAuthenticatedSelfHostedApi(authSession: AuthSession): UmamiApi? {
        val baseUrl = authSession.instanceUrl ?: return null
        return umamiRepository.createSelfHostedUmamiApi(baseUrl = baseUrl)
    }

    suspend fun signInToCloud(apiKey: String) {
        val api = umamiRepository.createCloudUmamiApi()
        authRepository.signInToCloud(api, apiKey)
    }

    suspend fun signInToSelfHosted(url: String, username: String, password: String) {
        val api = umamiRepository.createSelfHostedUmamiApi(url)
        authRepository.signInToSelfHosted(api, url, username, password)
    }
}
