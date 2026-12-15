package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.api.UmamiApiConfig
import org.koin.core.annotation.Single

/**
 * Data-layer entry point for Umami API clients.
 *
 * Cloud clients use [BaseUrl.Cloud]; self-hosted clients are created from the instance URL entered
 * by the user.
 *
 * Every client installs the unauthorized interceptor, so a `401` from any call (including
 * sign-in and launch-verification calls) broadcasts a session-invalidation event. The UI
 * decides how to react based on the current route — see `ClearSessionOnUnauthorized` in
 * `Navigation`.
 */
@Open
@Single
internal class UmamiRepository(
    private val kSafeHeaders: KSafeHeaders,
    private val unauthorizedHttpSendInterceptor: UnauthorizedHttpSendInterceptor,
) {
    fun createCloudUmamiApi(): UmamiApi = createCloudUmamiApi(umamiApiConfig = {})

    fun createCloudUmamiApi(umamiApiConfig: UmamiApiConfig.() -> Unit): UmamiApi =
        createUmamiApi(BaseUrl.Cloud, umamiApiConfig)

    fun createSelfHostedUmamiApi(baseUrl: String): UmamiApi = createSelfHostedUmamiApi(baseUrl, {})

    fun createSelfHostedUmamiApi(baseUrl: String, umamiApiConfig: UmamiApiConfig.() -> Unit): UmamiApi =
        createUmamiApi(BaseUrl.SelfHosted(baseUrl), umamiApiConfig)

    private fun createUmamiApi(
        baseUrl: BaseUrl,
        umamiApiConfig: UmamiApiConfig.() -> Unit,
    ): UmamiApi = UmamiApi {
        this.baseUrl = baseUrl
        headers = kSafeHeaders
        httpSendInterceptors = listOf(unauthorizedHttpSendInterceptor.interceptor)
        umamiApiConfig()
    }
}
