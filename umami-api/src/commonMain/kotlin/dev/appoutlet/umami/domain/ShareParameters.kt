package dev.appoutlet.umami.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents the configurable parameters of a [SharePage].
 *
 * Parameters control which sections of the shared dashboard are visible to visitors and how the
 * page is themed. All values are nullable so that omitted parameters are not sent to the API when
 * creating or updating a share.
 *
 * @see <a href="https://umami.is/docs/api/share">Umami API Docs</a>
 */
@Serializable
data class ShareParameters(
    /**
     * Whether visitors are allowed to change the filters of the shared dashboard.
     */
    @SerialName("allowFilter")
    val allowFilter: Boolean? = null,

    /**
     * The theme used by the shared dashboard.
     */
    @SerialName("theme")
    val theme: ShareTheme? = null,

    /**
     * Whether the overview section is visible.
     */
    @SerialName("overview")
    val overview: Boolean? = null,

    /**
     * Whether the events section is visible.
     */
    @SerialName("events")
    val events: Boolean? = null,

    /**
     * Whether the sessions section is visible.
     */
    @SerialName("sessions")
    val sessions: Boolean? = null,

    /**
     * Whether the compare section is visible.
     */
    @SerialName("compare")
    val compare: Boolean? = null,

    /**
     * Whether the breakdown section is visible.
     */
    @SerialName("breakdown")
    val breakdown: Boolean? = null,

    /**
     * Whether the goals section is visible.
     */
    @SerialName("goals")
    val goals: Boolean? = null,

    /**
     * Whether the funnels section is visible.
     */
    @SerialName("funnels")
    val funnels: Boolean? = null,

    /**
     * Whether the journeys section is visible.
     */
    @SerialName("journeys")
    val journeys: Boolean? = null,

    /**
     * Whether the retention section is visible.
     */
    @SerialName("retention")
    val retention: Boolean? = null,

    /**
     * Whether the UTM section is visible.
     */
    @SerialName("utm")
    val utm: Boolean? = null,

    /**
     * Whether the revenue section is visible.
     */
    @SerialName("revenue")
    val revenue: Boolean? = null,

    /**
     * Whether the attribution section is visible.
     */
    @SerialName("attribution")
    val attribution: Boolean? = null,

    /**
     * Whether the realtime section is visible.
     */
    @SerialName("realtime")
    val realtime: Boolean? = null,

    /**
     * Whether the performance section is visible.
     */
    @SerialName("performance")
    val performance: Boolean? = null,
)

/**
 * The theme applied to a shared dashboard.
 */
@Serializable
enum class ShareTheme {
    /**
     * Light theme.
     */
    @SerialName("light")
    LIGHT,

    /**
     * Dark theme.
     */
    @SerialName("dark")
    DARK,
}
