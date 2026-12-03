package dev.appoutlet.umami.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * Represents a share page in the Umami analytics platform.
 *
 * A share page exposes a read-only view of a website, link, pixel or board to anyone with its
 * public slug. This data class maps to the share object returned by the share API endpoints.
 *
 * @see <a href="https://umami.is/docs/api/share">Umami API Docs</a>
 */
@Serializable
data class SharePage(
    /**
     * The unique identifier of the share (UUID format).
     */
    @SerialName("id")
    val id: String,

    /**
     * The unique identifier of the entity being shared (UUID format).
     */
    @SerialName("entityId")
    val entityId: String,

    /**
     * The type of entity being shared.
     *
     * Known values are `1` (website), `2` (link), `3` (pixel) and `4` (board).
     */
    @SerialName("shareType")
    val shareType: Int,

    /**
     * The name of the share page.
     */
    @SerialName("name")
    val name: String,

    /**
     * The public slug used to access the share page.
     */
    @SerialName("slug")
    val slug: String,

    /**
     * The configuration parameters of the share page.
     */
    @SerialName("parameters")
    val parameters: ShareParameters = ShareParameters(),

    /**
     * The timestamp when the share was created (ISO 8601 format).
     */
    @SerialName("createdAt")
    val createdAt: Instant,

    /**
     * The timestamp when the share was last updated (ISO 8601 format).
     */
    @SerialName("updatedAt")
    val updatedAt: Instant,
)
