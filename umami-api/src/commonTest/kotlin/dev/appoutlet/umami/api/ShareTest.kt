package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.SearchResponse
import dev.appoutlet.umami.domain.SharePage
import dev.appoutlet.umami.domain.ShareParameters
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.testing.body
import dev.appoutlet.umami.testing.getUmamiApiInstance
import dev.appoutlet.umami.testing.respond
import io.kotest.matchers.shouldBe
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ShareTest {

    @Test
    fun `getWebsiteShares returns search response`() = runTest {
        val websiteId = "website-id"
        val mockResponse = SearchResponse(
            data = listOf(SharePage.fixture()),
            count = 1,
            page = 1,
            pageSize = 10,
        )

        val api = getUmamiApiInstance(
            "/api/websites/$websiteId/shares" to { request ->
                request.method shouldBe HttpMethod.Get
                request.url.encodedPath shouldBe "/api/websites/$websiteId/shares"
                respond(mockResponse)
            },
        )

        val response = api.share().getWebsiteShares(websiteId)
        response shouldBe mockResponse
    }

    @Test
    fun `getWebsiteShares passes parameters correctly`() = runTest {
        val websiteId = "website-id"
        val mockResponse = SearchResponse<SharePage>(
            data = emptyList(),
            count = 0,
            page = 2,
            pageSize = 20,
        )

        val api = getUmamiApiInstance(
            "/api/websites/$websiteId/shares" to { request ->
                request.method shouldBe HttpMethod.Get
                request.url.encodedPath shouldBe "/api/websites/$websiteId/shares"
                request.url.parameters["search"] shouldBe "umami"
                request.url.parameters["page"] shouldBe "2"
                request.url.parameters["pageSize"] shouldBe "20"
                respond(mockResponse)
            },
        )

        api.share().getWebsiteShares(websiteId, search = "umami", page = 2, pageSize = 20)
    }

    @Test
    fun `createWebsiteShare creates share`() = runTest {
        val websiteId = "website-id"
        val name = "Public dashboard"
        val parameters = ShareParameters.fixture()
        val fixtureShare = SharePage.fixture()

        val api = getUmamiApiInstance(
            "/api/websites/$websiteId/shares" to { request ->
                request.method shouldBe HttpMethod.Post
                request.url.encodedPath shouldBe "/api/websites/$websiteId/shares"
                val body = request.body<Share.CreateWebsiteShareRequest>()
                body.name shouldBe name
                body.parameters shouldBe parameters
                respond(fixtureShare)
            },
        )

        val response = api.share().createWebsiteShare(
            websiteId = websiteId,
            name = name,
            parameters = parameters,
        )
        response shouldBe fixtureShare
    }

    @Test
    fun `createShare creates share`() = runTest {
        val entityId = "website-id"
        val shareType = 1
        val name = "Public dashboard"
        val slug = "public-dashboard"
        val parameters = ShareParameters.fixture()
        val fixtureShare = SharePage.fixture()

        val api = getUmamiApiInstance(
            "/api/share" to { request ->
                request.method shouldBe HttpMethod.Post
                request.url.encodedPath shouldBe "/api/share"
                val body = request.body<Share.CreateShareRequest>()
                body.entityId shouldBe entityId
                body.shareType shouldBe shareType
                body.name shouldBe name
                body.slug shouldBe slug
                body.parameters shouldBe parameters
                respond(fixtureShare)
            },
        )

        val response = api.share().createShare(
            entityId = entityId,
            shareType = shareType,
            name = name,
            slug = slug,
            parameters = parameters,
        )
        response shouldBe fixtureShare
    }

    @Test
    fun `createShare omits slug by default`() = runTest {
        val entityId = "website-id"
        val fixtureShare = SharePage.fixture()

        val api = getUmamiApiInstance(
            "/api/share" to { request ->
                val body = request.body<Share.CreateShareRequest>()
                body.slug shouldBe null
                respond(fixtureShare)
            },
        )

        api.share().createShare(
            entityId = entityId,
            shareType = 1,
            name = "Public dashboard",
        )
    }

    @Test
    fun `getShare returns share page`() = runTest {
        val shareId = "share-id"
        val fixtureShare = SharePage.fixture()

        val api = getUmamiApiInstance(
            "/api/share/id/$shareId" to { request ->
                request.method shouldBe HttpMethod.Get
                request.url.encodedPath shouldBe "/api/share/id/$shareId"
                respond(fixtureShare)
            },
        )

        val response = api.share().getShare(shareId)
        response shouldBe fixtureShare
    }

    @Test
    fun `updateShare updates share`() = runTest {
        val shareId = "share-id"
        val name = "Updated dashboard"
        val slug = "updated-dashboard"
        val parameters = ShareParameters.fixture(allowFilter = false)
        val fixtureShare = SharePage.fixture()

        val api = getUmamiApiInstance(
            "/api/share/id/$shareId" to { request ->
                request.method shouldBe HttpMethod.Post
                request.url.encodedPath shouldBe "/api/share/id/$shareId"
                val body = request.body<Share.UpdateShareRequest>()
                body.name shouldBe name
                body.slug shouldBe slug
                body.parameters shouldBe parameters
                respond(fixtureShare)
            },
        )

        val response = api.share().updateShare(
            shareId = shareId,
            name = name,
            slug = slug,
            parameters = parameters,
        )
        response shouldBe fixtureShare
    }

    @Test
    fun `deleteShare deletes share`() = runTest {
        val shareId = "share-id"

        val api = getUmamiApiInstance(
            "/api/share/id/$shareId" to { request ->
                request.method shouldBe HttpMethod.Delete
                request.url.encodedPath shouldBe "/api/share/id/$shareId"
                respond(Unit)
            },
        )

        api.share().deleteShare(shareId)
    }
}
