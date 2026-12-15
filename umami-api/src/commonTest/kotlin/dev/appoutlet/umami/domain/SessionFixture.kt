package dev.appoutlet.umami.domain

fun Session.Companion.fixture(
    token: String = "550e8400-e29b-41d4-a716-446655440400",
    authKey: String? = "550e8400-e29b-41d4-a716-446655440401",
    shareToken: String? = "550e8400-e29b-41d4-a716-446655440402",
    user: User = User.fixture(),
): Session = Session(
    token = token,
    authKey = authKey,
    shareToken = shareToken,
    user = user,
)
