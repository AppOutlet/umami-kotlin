package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.testing.getUmamiApiInstance
import dev.appoutlet.umami.testing.respond
import io.kotest.matchers.shouldBe
import io.ktor.client.plugins.HttpSendInterceptor
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class HttpSendInterceptorsTest {

    private val testUser = User.fixture()

    @Test
    fun `custom interceptor should wrap the request and return the downstream response`() = runTest {
        val events = mutableListOf<String>()

        val interceptor: HttpSendInterceptor = { request ->
            events += "before"
            val call = execute(request)
            events += "after"
            call.response.status.value shouldBe 200
            call
        }

        val api = getUmamiApiInstance(
            "/api/auth/verify" to { respond(testUser) },
            httpSendInterceptors = listOf(interceptor),
        )

        api.auth().verify() shouldBe testUser
        events shouldBe listOf("before", "after")
    }

    @Test
    fun `interceptors should run in list order with the first one outermost`() = runTest {
        val events = mutableListOf<String>()

        fun recording(name: String): HttpSendInterceptor = { request ->
            events += "$name-before"
            val call = execute(request)
            events += "$name-after"
            call
        }

        val api = getUmamiApiInstance(
            "/api/auth/verify" to { respond(testUser) },
            httpSendInterceptors = listOf(recording("first"), recording("second")),
        )

        api.auth().verify()

        events shouldBe listOf("first-before", "second-before", "second-after", "first-after")
    }

    @Test
    fun `configured headers should still be sent when a custom interceptor is installed`() = runTest {
        val interceptor: HttpSendInterceptor = { request -> execute(request) }

        val api = getUmamiApiInstance(
            "/api/auth/verify" to { request ->
                request.headers[HttpHeaders.Authorization] shouldBe "Bearer test-token"
                respond(testUser)
            },
            httpSendInterceptors = listOf(interceptor),
        )
        api.headers.put(HttpHeaders.Authorization, "Bearer test-token")

        api.auth().verify() shouldBe testUser
    }

    @Test
    fun `requests should work without any custom interceptor`() = runTest {
        val api = getUmamiApiInstance(
            "/api/auth/verify" to { respond(testUser) },
        )

        api.auth().verify() shouldBe testUser
    }
}
