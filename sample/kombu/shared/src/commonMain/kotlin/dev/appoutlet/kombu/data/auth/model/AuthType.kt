package dev.appoutlet.kombu.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
enum class AuthType {
    CLOUD,
    SELF_HOSTED,
}
