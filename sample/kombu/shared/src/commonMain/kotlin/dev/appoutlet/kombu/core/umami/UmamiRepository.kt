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
 */
@Open
@Single
internal class UmamiRepository(private val kSafeHeaders: KSafeHeaders) {
    fun createCloudUmamiApi(): UmamiApi = createCloudUmamiApi(umamiApiConfig = {})

    fun createCloudUmamiApi(umamiApiConfig: UmamiApiConfig.() -> Unit): UmamiApi = UmamiApi {
        baseUrl = BaseUrl.Cloud
        headers = kSafeHeaders
        umamiApiConfig()
    }

    fun createSelfHostedUmamiApi(baseUrl: String): UmamiApi = createSelfHostedUmamiApi(baseUrl, {})

    fun createSelfHostedUmamiApi(baseUrl: String, umamiApiConfig: UmamiApiConfig.() -> Unit): UmamiApi = UmamiApi {
        this.baseUrl = BaseUrl.SelfHosted(baseUrl)
        headers = kSafeHeaders
        umamiApiConfig()
    }
}
