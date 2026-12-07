package dev.appoutlet.umami.domain

import kotlin.time.Instant

fun Link.Companion.fixture(
    id: String = "550e8400-e29b-41d4-a716-446655440600",
    name: String = "Umami Link",
    url: String = "https://umami.is",
    slug: String = "umami-link",
    userId: String = "550e8400-e29b-41d4-a716-446655440100",
    teamId: String? = "550e8400-e29b-41d4-a716-446655440300",
    createdAt: Instant = Instant.parse("2025-10-27T18:50:54.079Z"),
    updatedAt: Instant = Instant.parse("2025-10-27T18:50:54.079Z"),
    deletedAt: Instant? = Instant.parse("2025-10-27T18:50:54.079Z"),
): Link = Link(
    id = id,
    name = name,
    url = url,
    slug = slug,
    userId = userId,
    teamId = teamId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)
