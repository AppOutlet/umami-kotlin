package dev.appoutlet.kombu.core.umami

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Broadcasts session invalidations: an authenticated API call was rejected with
 * `401 Unauthorized`, so the stored credential must be cleared and the user routed
 * back to the sign-in form.
 *
 * The channel is conflated, so a burst of concurrent 401s collapses into a single
 * pending event instead of queueing one per response.
 *
 * This holder deliberately has no Ktor references so UI code can subscribe to it
 * without depending on HTTP types. Producers notify via [notifyUnauthorized].
 */
internal object UnauthorizedSessionEvents {

    private val channel = Channel<Unit>(Channel.CONFLATED)
    val events = channel.receiveAsFlow()

    fun notifyUnauthorized() {
        channel.trySend(Unit)
    }
}
