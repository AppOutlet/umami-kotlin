package dev.appoutlet.umami.api

fun Auth.Login.Request.Companion.fixture(
    username: String = "testuser",
    password: String = "testpassword",
): Auth.Login.Request = Auth.Login.Request(
    username = username,
    password = password,
)
