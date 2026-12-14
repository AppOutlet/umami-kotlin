package dev.appoutlet.kombu.core.testing

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlin.test.assertFailsWith

suspend fun clientRequestException(status: HttpStatusCode): ClientRequestException {
    val client = HttpClient(MockEngine { respond("", status) }) {
        expectSuccess = true
    }
    return try {
        assertFailsWith { client.get("https://localhost") }
    } finally {
        client.close()
    }
}
