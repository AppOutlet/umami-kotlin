package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.SearchResponse
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.Team
import dev.appoutlet.umami.domain.Website
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.testing.getUmamiApiInstance
import dev.appoutlet.umami.testing.respond
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class MeTest {

    @Test
    fun `getSession returns session`() = runTest {
        val expectedSession = Session.fixture()

        val api = getUmamiApiInstance(
            "/api/me" to { respond(expectedSession) },
        )

        val actualSession = api.me().getSession()

        actualSession shouldBe expectedSession
    }

    @Test
    fun `getTeams returns teams`() = runTest {
        val expectedTeams = SearchResponse.fixture(data = listOf(Team.fixture()))

        val api = getUmamiApiInstance(
            "/api/me/teams" to { respond(expectedTeams) },
        )

        val actualTeams = api.me().getTeams()

        actualTeams shouldBe expectedTeams
    }

    @Test
    fun `getWebsites returns websites and passes parameters correctly`() = runTest {
        val expectedWebsites = SearchResponse.fixture(data = listOf(Website.fixture()))

        val api = getUmamiApiInstance(
            "/api/me/websites" to { request ->
                request.url.parameters["includeTeams"] shouldBe "true"
                respond(expectedWebsites)
            },
        )

        val actualWebsites = api.me().getWebsites(includeTeams = true)

        actualWebsites shouldBe expectedWebsites
    }
}
