package dev.appoutlet.umami.api

internal fun EventRequest.Companion.fixture(
    type: String = EventType.Identify.value,
    payload: EventPayload = EventPayload.fixture(),
): EventRequest = EventRequest(
    type = type,
    payload = payload,
)

internal fun EventPayload.Companion.fixture(
    website: String = "website-id",
    data: Map<String, String?>? = mapOf("key" to "value"),
    hostname: String? = "umami.is",
    language: String? = "en-US",
    referrer: String? = "https://umami.is",
    screen: String? = "1920x1080",
    title: String? = "Umami",
    url: String? = "https://umami.is",
    name: String? = "event-name",
    tag: String? = "tag",
    ip: String? = "192.168.1.1",
    userAgent: String? = "user-agent-string",
    timestamp: Long? = 1234567890L,
    id: String? = "event-id",
): EventPayload = EventPayload(
    website = website,
    data = data,
    hostname = hostname,
    language = language,
    referrer = referrer,
    screen = screen,
    title = title,
    url = url,
    name = name,
    tag = tag,
    ip = ip,
    userAgent = userAgent,
    timestamp = timestamp,
    id = id,
)
