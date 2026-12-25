package com.example.memories.feature.feature_remote_sync.data.remote

import com.example.memories.feature.feature_remote_sync.data.data_source.Session
import com.example.memories.feature.feature_remote_sync.data.data_source.SessionDatastore
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class BasicAuthInterceptorTest {

    private val server = MockWebServer()
    private val sessionDatastore = mockk<SessionDatastore>()
    private val client = OkHttpClient.Builder()
        .addInterceptor(BasicAuthInterceptor(sessionDatastore))
        .build()

    @Before
    fun setUp() {
        server.start()
        server.enqueue(MockResponse())
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun signedIn_addsTheSavedCredentials() {
        signedInAs("ana@example.com", "password1")

        assertEquals(basicCredentials("ana@example.com", "password1"), sentAuthorization())
    }

    @Test
    fun signedOut_addsNothing() {
        every { sessionDatastore.session } returns flowOf(null)

        assertNull(sentAuthorization())
    }

    @Test
    fun requestWithItsOwnCredentials_keepsThem() {
        signedInAs("ana@example.com", "password1")

        assertEquals("Basic typed", sentAuthorization(header = "Basic typed"))
    }

    private fun signedInAs(email: String, password: String) {
        val user = RemoteUserData(uid = "id-1", email = email, displayName = null)
        every { sessionDatastore.session } returns flowOf(Session(user, password))
    }

    private fun sentAuthorization(header: String? = null): String? {
        val request = Request.Builder().url(server.url("/api/me"))
        header?.let { request.header("Authorization", it) }
        client.newCall(request.build()).execute().close()
        return server.takeRequest().getHeader("Authorization")
    }
}
