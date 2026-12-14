package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.SearchResponse
import dev.appoutlet.umami.domain.Team
import dev.appoutlet.umami.domain.User
import dev.appoutlet.umami.domain.Website
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.testing.getUmamiApiInstance
import dev.appoutlet.umami.testing.respond
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class AdminTest {

    @Test
    fun `getUsers returns search response`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(User.fixture()))

        val api = getUmamiApiInstance(
            "/api/admin/users" to { request ->
                request.url.encodedPath shouldBe "/api/admin/users"
                respond(mockResponse)
            },
        )

        val response = api.admin().getUsers()
        response shouldBe mockResponse
    }

    @Test
    fun `getWebsites returns search response`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(Website.fixture()))

        val api = getUmamiApiInstance(
            "/api/admin/websites" to { request ->
                request.url.encodedPath shouldBe "/api/admin/websites"
                respond(mockResponse)
            },
        )

        val response = api.admin().getWebsites()
        response shouldBe mockResponse
    }

    @Test
    fun `getUsers passes parameters correctly`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(User.fixture()))

        val api = getUmamiApiInstance(
            "/api/admin/users" to { request ->
                request.url.encodedPath shouldBe "/api/admin/users"
                request.url.parameters["search"] shouldBe "test"
                request.url.parameters["page"] shouldBe "2"
                request.url.parameters["pageSize"] shouldBe "20"
                respond(mockResponse)
            },
        )

        api.admin().getUsers(search = "test", page = 2, pageSize = 20)
    }

    @Test
    fun `getWebsites passes parameters correctly`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(Website.fixture()))

        val api = getUmamiApiInstance(
            "/api/admin/websites" to { request ->
                request.url.encodedPath shouldBe "/api/admin/websites"
                request.url.parameters["search"] shouldBe "test"
                request.url.parameters["page"] shouldBe "2"
                request.url.parameters["pageSize"] shouldBe "20"
                respond(mockResponse)
            },
        )

        api.admin().getWebsites(search = "test", page = 2, pageSize = 20)
    }

    @Test
    fun `getTeams returns search response`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(Team.fixture()))

        val api = getUmamiApiInstance(
            "/api/admin/teams" to { request ->
                request.url.encodedPath shouldBe "/api/admin/teams"
                request.url.parameters["search"] shouldBe "test"
                request.url.parameters["page"] shouldBe "2"
                request.url.parameters["pageSize"] shouldBe "20"
                respond(mockResponse)
            },
        )

        val response = api.admin().getTeams(search = "test", page = 2, pageSize = 20)
        response shouldBe mockResponse
    }
}
