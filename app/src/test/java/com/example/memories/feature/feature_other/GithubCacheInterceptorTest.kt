package com.example.memories.feature.feature_other

import com.example.memories.feature.feature_other.data.remote.GithubCacheInterceptor
import com.example.memories.feature.feature_other.data.remote.GithubService
import com.example.memories.feature.feature_other.data.repository.GithubServiceImpl
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import okhttp3.Cache
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.Date
import java.util.concurrent.TimeUnit

class GithubCacheInterceptorTest {

    @get:Rule
    val cacheDir = TemporaryFolder()

    private val server = MockWebServer()
    private lateinit var service: GithubServiceImpl

    @Before
    fun setUp() {
        server.start()
        val client = OkHttpClient.Builder()
            .cache(Cache(cacheDir.root, maxSize = 1024L * 1024L))
            .addInterceptor(GithubCacheInterceptor())
            .build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubService::class.java)
        service = GithubServiceImpl(api)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun profileIsReusedWithinTheHour() = runTest {
        server.enqueue(profile("first", minutesOld = 30))

        service.getUserInfo()

        assertEquals("first", service.getUserInfo().login)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun profileIsFetchedAgainAfterTheHour() = runTest {
        server.enqueue(profile("first", minutesOld = 90))
        server.enqueue(profile("second"))

        service.getUserInfo()

        assertEquals("second", service.getUserInfo().login)
    }

    @Test
    fun forceRefreshSkipsTheSavedProfileAndReplacesIt() = runTest {
        server.enqueue(profile("first"))
        server.enqueue(profile("second"))

        service.getUserInfo()

        assertEquals("second", service.getUserInfo(forceRefresh = true).login)
        assertEquals("second", service.getUserInfo().login)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun savedProfileIsUsedWhenTheNetworkFails() = runTest {
        server.enqueue(profile("first", minutesOld = 90))
        service.getUserInfo()
        server.shutdown()

        assertEquals("first", service.getUserInfo().login)
        assertEquals("first", service.getUserInfo(forceRefresh = true).login)
    }

    @Test
    fun networkErrorIsThrownWhenNothingIsSaved() {
        server.shutdown()

        assertThrows(IOException::class.java) {
            runBlocking { service.getUserInfo() }
        }
    }

    // Same caching headers GitHub sends.
    private fun profile(login: String, minutesOld: Long = 0): MockResponse {
        val sentAt = Date(System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(minutesOld))
        val headers = Headers.Builder()
            .set("Date", sentAt)
            .set("Cache-Control", "public, max-age=60, s-maxage=60")
            .build()
        return MockResponse()
            .setHeaders(headers)
            .setBody("""{"id": 1, "login": "$login"}""")
    }
}
