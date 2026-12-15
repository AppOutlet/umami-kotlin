package dev.appoutlet.kombu.data.auth

import dev.appoutlet.kombu.core.testing.respond
import dev.appoutlet.kombu.core.umami.AuthSessionStore
import dev.appoutlet.kombu.core.umami.KSafeHeaders
import dev.appoutlet.kombu.data.auth.model.AuthSession
import dev.appoutlet.kombu.data.auth.model.AuthType
import dev.appoutlet.kombu.data.auth.model.fixture
import dev.appoutlet.umami.api.BaseUrl
import dev.appoutlet.umami.api.UmamiApi
import dev.appoutlet.umami.domain.Session
import dev.appoutlet.umami.domain.fixture
import dev.mokkery.MockMode
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class AuthRepositoryTest {

    private val mockAuthSessionStore = mock<AuthSessionStore>(mode = MockMode.autoUnit)
    private val mockKSafeHeaders = mock<KSafeHeaders>(mode = MockMode.autoUnit)
    private val repository = AuthRepository(mockAuthSessionStore, mockKSafeHeaders)

    @Test
    fun `should persist a cloud session with the api key`() = runTest {
        val expectedSession = Session.fixture()
        val expectedAuthSession = AuthSession.fixture(instanceUrl = null)
        val apiKey = requireNotNull(expectedAuthSession.apiKey)
        val api = UmamiApi {
            httpClientEngine = MockEngine { request ->
                request.url.encodedPath shouldBe "/v1/me"
                request.headers["x-umami-api-key"] shouldBe apiKey
                respond(expectedSession)
            }
        }

        val session = repository.signInToCloud(api, apiKey)

        session shouldBe expectedSession
        verifySuspend(exactly(1)) {
            mockAuthSessionStore.save(expectedAuthSession)
        }
    }

    @Test
    fun `should persist a self hosted session with the instance url`() = runTest {
        val expectedSession = Session.fixture()
        val expectedAuthSession = AuthSession.fixture(
            authType = AuthType.SELF_HOSTED,
            apiKey = null,
        )
        val instanceUrl = requireNotNull(expectedAuthSession.instanceUrl)
        val api = UmamiApi {
            httpClientEngine = MockEngine { request ->
                request.url.encodedPath shouldBe "/api/auth/login"
                respond(expectedSession)
            }
            baseUrl = BaseUrl.SelfHosted(instanceUrl)
        }

        val session = repository.signInToSelfHosted(api, instanceUrl, "you@example.com", "secret")

        session shouldBe expectedSession
        verifySuspend(exactly(1)) {
            mockAuthSessionStore.save(expectedAuthSession)
        }
    }

    @Test
    fun `should clear both the stored session and the stored headers`() = runTest {
        repository.clearStoredAuthSession()

        verifySuspend(exactly(1)) { mockAuthSessionStore.clear() }
        verifySuspend(exactly(1)) { mockKSafeHeaders.clear() }
    }
}
