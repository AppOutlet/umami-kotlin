package dev.appoutlet.umami.api

fun EventResponse.Companion.fixture(
    cache: String? = "event-cache-token",
    sessionId: String? = "session-id",
    visitId: String? = "visit-id",
    beep: String? = "beep",
): EventResponse = EventResponse(
    cache = cache,
    sessionId = sessionId,
    visitId = visitId,
    beep = beep,
)
