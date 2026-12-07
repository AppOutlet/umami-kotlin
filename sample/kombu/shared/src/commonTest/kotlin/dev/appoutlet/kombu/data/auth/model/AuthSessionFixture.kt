package dev.appoutlet.kombu.data.auth.model

import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.fixture

internal fun AuthSession.Companion.fixture(
    authType: AuthType = AuthType.CLOUD,
    session: Session = Session.fixture(),
    instanceUrl: String? = "https://analytics.example.com",
    apiKey: String? = "550e8400-e29b-41d4-a716-446655440403",
): AuthSession = AuthSession(
    authType = authType,
    session = session,
    instanceUrl = instanceUrl,
    apiKey = apiKey,
)
