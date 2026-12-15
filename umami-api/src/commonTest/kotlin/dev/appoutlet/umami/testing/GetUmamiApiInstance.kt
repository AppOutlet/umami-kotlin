package dev.appoutlet.umami.testing

import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.HttpSendInterceptor
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.content.TextContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.serialization.json.Json

val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    prettyPrint = true
    encodeDefaults = true
    explicitNulls = false
}

fun getUmamiApiInstance(
    vararg requests: Pair<String, MockRequestHandleScope.(HttpRequestData) -> HttpResponseData>,
    baseUrl: BaseUrl = BaseUrl.SelfHosted(baseUrl = "http://localhost:3000", prefix = "api"),
    httpSendInterceptors: List<HttpSendInterceptor> = emptyList(),
): UmamiApi {
    val mockEngine = MockEngine { request ->
        mapOf(*requests)[request.url.encodedPath]
            ?.invoke(this, request) ?: error("No mock response defined for ${request.url.encodedPath}")
    }

    return UmamiApi {
        httpClientEngine = mockEngine
        this.baseUrl = baseUrl
        this.httpSendInterceptors = httpSendInterceptors
    }
}

inline fun <reified T> HttpRequestData.body(): T {
    val textJson = (body as TextContent).text
    return json.decodeFromString<T>(textJson)
}

inline fun <reified T> MockRequestHandleScope.respond(content: T): HttpResponseData = respond(
    content = json.encodeToString(content),
    status = HttpStatusCode.OK,
    headers = headersOf(HttpHeaders.ContentType, "application/json"),
)
