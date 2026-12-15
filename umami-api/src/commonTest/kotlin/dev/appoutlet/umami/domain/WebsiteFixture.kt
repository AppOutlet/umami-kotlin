package dev.appoutlet.umami.domain

import kotlin.time.Instant

fun Website.Companion.fixture(
    id: String = "550e8400-e29b-41d4-a716-446655440500",
    name: String = "Umami Website",
    domain: String = "umami.is",
    shareId: String? = "550e8400-e29b-41d4-a716-446655440501",
    resetAt: Instant? = Instant.parse("2025-10-27T18:50:54.079Z"),
    userId: String = "550e8400-e29b-41d4-a716-446655440100",
    teamId: String? = "550e8400-e29b-41d4-a716-446655440300",
    createdBy: String = "550e8400-e29b-41d4-a716-446655440100",
    createdAt: Instant = Instant.parse("2025-10-27T18:50:54.079Z"),
    updatedAt: Instant? = Instant.parse("2025-10-27T18:50:54.079Z"),
    deletedAt: Instant? = Instant.parse("2025-10-27T18:50:54.079Z"),
    user: User? = User.fixture(),
    team: Team? = Team.fixture(),
): Website = Website(
    id = id,
    name = name,
    domain = domain,
    shareId = shareId,
    resetAt = resetAt,
    userId = userId,
    teamId = teamId,
    createdBy = createdBy,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    user = user,
    team = team,
)
