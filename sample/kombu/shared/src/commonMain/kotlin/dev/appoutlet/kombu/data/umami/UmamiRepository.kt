package dev.appoutlet.kombu.data.umami

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import org.koin.core.annotation.Single

/**
 * Data-layer entry point for Umami API clients.
 *
 * Cloud clients use [BaseUrl.Cloud]; self-hosted clients are created from the instance URL entered
 * by the user.
 */
@Open
@Single
internal class UmamiRepository {
    fun createCloudUmamiApi(): UmamiApi = UmamiApi {
        baseUrl = BaseUrl.Cloud
    }

    fun createSelfHostedUmamiApi(baseUrl: String): UmamiApi = UmamiApi {
        this.baseUrl = BaseUrl.SelfHosted(baseUrl)
    }
}
