package dev.appoutlet.umami.domain

import kotlin.time.Instant

fun SharePage.Companion.fixture(
    id: String = "550e8400-e29b-41d4-a716-446655440010",
    entityId: String = "550e8400-e29b-41d4-a716-446655440011",
    shareType: Int = 1,
    name: String = "Public dashboard",
    slug: String = "public-dashboard",
    parameters: ShareParameters = ShareParameters.fixture(),
    createdAt: Instant = Instant.parse("2025-10-27T18:50:54.079Z"),
    updatedAt: Instant = Instant.parse("2025-10-27T18:50:54.079Z"),
): SharePage = SharePage(
    id = id,
    entityId = entityId,
    shareType = shareType,
    name = name,
    slug = slug,
    parameters = parameters,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
