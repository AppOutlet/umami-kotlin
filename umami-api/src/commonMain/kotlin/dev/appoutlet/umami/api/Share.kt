package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.SearchResponse
import dev.appoutlet.umami.domain.SharePage
import dev.appoutlet.umami.domain.ShareParameters
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Provides functionalities for interacting with Share pages in the Umami API.
 *
 * @param api The [UmamiApi] instance used for making HTTP requests.
 */
class Share(private val api: UmamiApi) {

    /**
     * Retrieves a paginated list of share pages for a website.
     *
     * @param websiteId The unique identifier of the website.
     * @param search Optional search string to filter share pages by.
     * @param page Optional page number for pagination.
     * @param pageSize Optional number of results per page.
     * @return A [SearchResponse] containing a list of [SharePage] objects.
     */
    suspend fun getWebsiteShares(
        websiteId: String,
        search: String? = null,
        page: Int? = null,
        pageSize: Int? = null,
    ): SearchResponse<SharePage> = api.httpClient.get("websites/$websiteId/shares") {
        parameter("search", search)
        parameter("page", page)
        parameter("pageSize", pageSize)
    }.body()

    /**
     * Creates a new share page for a website.
     *
     * @param websiteId The unique identifier of the website to share.
     * @param name The name for the share page.
     * @param parameters The configuration parameters of the share page.
     * @return The created [SharePage] object.
     */
    suspend fun createWebsiteShare(
        websiteId: String,
        name: String,
        parameters: ShareParameters = ShareParameters(),
    ): SharePage = api.httpClient.post("websites/$websiteId/shares") {
        setBody(CreateWebsiteShareRequest(name = name, parameters = parameters))
    }.body()

    /**
     * Creates a new share page for any shareable entity.
     *
     * @param entityId The unique identifier of the entity to share.
     * @param shareType The type of entity being shared (`1` website, `2` link, `3` pixel, `4` board).
     * @param name The name for the share page.
     * @param slug An optional custom slug for the share page. A random one is generated when omitted.
     * @param parameters The configuration parameters of the share page.
     * @return The created [SharePage] object.
     */
    suspend fun createShare(
        entityId: String,
        shareType: Int,
        name: String,
        slug: String? = null,
        parameters: ShareParameters = ShareParameters(),
    ): SharePage = api.httpClient.post("share") {
        setBody(
            CreateShareRequest(
                entityId = entityId,
                shareType = shareType,
                name = name,
                slug = slug,
                parameters = parameters,
            ),
        )
    }.body()

    /**
     * Retrieves a single share page from the Umami API by its ID.
     *
     * @param shareId The unique identifier of the share page.
     * @return The [SharePage] object matching the provided ID.
     */
    suspend fun getShare(shareId: String): SharePage = api.httpClient.get("share/id/$shareId").body()

    /**
     * Updates an existing share page.
     *
     * @param shareId The unique identifier of the share page to update.
     * @param name The new name for the share page.
     * @param slug The new slug for the share page.
     * @param parameters The new configuration parameters of the share page.
     * @return The updated [SharePage] object.
     */
    suspend fun updateShare(
        shareId: String,
        name: String,
        slug: String,
        parameters: ShareParameters = ShareParameters(),
    ): SharePage = api.httpClient.post("share/id/$shareId") {
        setBody(UpdateShareRequest(name = name, slug = slug, parameters = parameters))
    }.body()

    /**
     * Deletes a share page from the Umami API.
     *
     * @param shareId The unique identifier of the share page to delete.
     */
    suspend fun deleteShare(shareId: String) {
        api.httpClient.delete("share/id/$shareId")
    }

    @Serializable
    internal data class CreateWebsiteShareRequest(
        @SerialName("name")
        val name: String,
        @SerialName("parameters")
        val parameters: ShareParameters,
    )

    @Serializable
    internal data class CreateShareRequest(
        @SerialName("entityId")
        val entityId: String,
        @SerialName("shareType")
        val shareType: Int,
        @SerialName("name")
        val name: String,
        @SerialName("slug")
        val slug: String? = null,
        @SerialName("parameters")
        val parameters: ShareParameters,
    )

    @Serializable
    internal data class UpdateShareRequest(
        @SerialName("name")
        val name: String,
        @SerialName("slug")
        val slug: String,
        @SerialName("parameters")
        val parameters: ShareParameters,
    )
}

/**
 * Extension function to provide easy access to [Share] functionalities from an [UmamiApi] instance.
 *
 * @return An instance of [Share].
 */
fun UmamiApi.share(): Share = Share(this)
