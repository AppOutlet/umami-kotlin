package dev.appoutlet.umami.api

import dev.appoutlet.umami.domain.Link
import dev.appoutlet.umami.domain.SearchResponse
import dev.appoutlet.umami.domain.fixture
import dev.appoutlet.umami.testing.getUmamiApiInstance
import dev.appoutlet.umami.testing.respond
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class LinksTest {

    @Test
    fun `getLinks returns search response`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(Link.fixture()))

        val api = getUmamiApiInstance(
            "/api/links" to { request ->
                request.url.encodedPath shouldBe "/api/links"
                respond(mockResponse)
            },
        )

        val response = api.links().getLinks()
        response shouldBe mockResponse
    }

    @Test
    fun `getLinks passes parameters correctly`() = runTest {
        val mockResponse = SearchResponse.fixture(data = listOf(Link.fixture()))

        val api = getUmamiApiInstance(
            "/api/links" to { request ->
                request.url.encodedPath shouldBe "/api/links"
                request.url.parameters["search"] shouldBe "test"
                request.url.parameters["page"] shouldBe "2"
                request.url.parameters["pageSize"] shouldBe "20"
                respond(mockResponse)
            },
        )

        api.links().getLinks(search = "test", page = 2, pageSize = 20)
    }

    @Test
    fun `getLink returns link`() = runTest {
        val linkId = "link-id"
        val mockLink = Link.fixture(id = linkId)

        val api = getUmamiApiInstance(
            "/api/links/$linkId" to { request ->
                request.url.encodedPath shouldBe "/api/links/$linkId"
                respond(mockLink)
            },
        )

        val response = api.links().getLink(linkId)
        response shouldBe mockLink
    }

    @Test
    fun `updateLink updates link`() = runTest {
        val linkId = "link-id"
        val mockLink = Link.fixture(id = linkId)

        val api = getUmamiApiInstance(
            "/api/links/$linkId" to { request ->
                request.url.encodedPath shouldBe "/api/links/$linkId"
                respond(mockLink)
            },
        )

        val response = api.links().updateLink(
            linkId = linkId,
            name = mockLink.name,
            url = mockLink.url,
            slug = mockLink.slug,
        )
        response shouldBe mockLink
    }

    @Test
    fun `createLink creates link`() = runTest {
        val mockLink = Link.fixture()

        val api = getUmamiApiInstance(
            "/api/links" to { request ->
                request.url.encodedPath shouldBe "/api/links"
                respond(mockLink)
            },
        )

        val response = api.links().createLink(
            name = mockLink.name,
            url = mockLink.url,
            slug = mockLink.slug,
        )
        response shouldBe mockLink
    }

    @Test
    fun `createLink throws IllegalArgumentException for invalid URL`() = runTest {
        val api = getUmamiApiInstance() // No specific mock needed for client-side validation

        val invalidUrl = "not-a-valid-url"
        val exception = shouldThrow<IllegalArgumentException> {
            api.links().createLink(
                name = "test-link",
                url = invalidUrl,
                slug = "test-slug",
            )
        }
        exception.message shouldBe "Invalid URL format: $invalidUrl"
    }

    @Test
    fun `updateLink throws IllegalArgumentException for invalid URL`() = runTest {
        val api = getUmamiApiInstance() // No specific mock needed for client-side validation

        val linkId = "some-link-id"
        val invalidUrl = "not-a-valid-url"
        val exception = shouldThrow<IllegalArgumentException> {
            api.links().updateLink(
                linkId = linkId,
                name = "test-link",
                url = invalidUrl,
                slug = "test-slug",
            )
        }
        exception.message shouldBe "Invalid URL format: $invalidUrl"
    }

    @Test
    fun `deleteLink deletes link`() = runTest {
        val linkId = "link-id"

        val api = getUmamiApiInstance(
            "/api/links/$linkId" to { request ->
                request.url.encodedPath shouldBe "/api/links/$linkId"
                respond(Unit)
            },
        )

        api.links().deleteLink(linkId)
    }
}
