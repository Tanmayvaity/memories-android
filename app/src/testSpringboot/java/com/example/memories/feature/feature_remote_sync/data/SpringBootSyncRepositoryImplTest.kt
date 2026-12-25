package com.example.memories.feature.feature_remote_sync.data

import com.example.memories.feature.feature_remote_sync.data.data_source.Session
import com.example.memories.feature.feature_remote_sync.data.data_source.SessionDatastore
import com.example.memories.feature.feature_remote_sync.data.remote.AuthService
import com.example.memories.feature.feature_remote_sync.domain.model.AuthResult
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import com.example.memories.feature.feature_remote_sync.domain.model.UsernameResult
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.Credentials
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class SpringBootSyncRepositoryImplTest {

    private val server = MockWebServer()
    private val session = mockk<SessionDatastore>(relaxed = true)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var service: AuthService
    private lateinit var repository: SpringBootSyncRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthService::class.java)
        repository = SpringBootSyncRepositoryImpl(service, session, scope)
    }

    @After
    fun tearDown() {
        scope.cancel()
        server.shutdown()
    }

    @Test
    fun signIn_sendsBasicAuthAndSavesTheUser() = runTest {
        respond(200, USER_JSON)

        val result = repository.signInWithEmailAndPassword(" ana@example.com ", "pässword1")

        assertEquals(AuthResult.Success(USER), result)
        val request = server.takeRequest()
        assertEquals("POST /api/login HTTP/1.1", request.requestLine)
        assertEquals(
            Credentials.basic("ana@example.com", "pässword1", Charsets.UTF_8),
            request.getHeader("Authorization"),
        )
        coVerify { session.save(USER, "pässword1") }
    }

    @Test
    fun signIn_unauthorized_isInvalidCredentialsAndSavesNothing() = runTest {
        respond(401, errorJson(401, "Authentication required"))

        assertEquals(
            AuthResult.InvalidCredentials,
            repository.signInWithEmailAndPassword("ana@example.com", "wrong-password"),
        )
        coVerify(exactly = 0) { session.save(any(), any()) }
    }

    @Test
    fun signIn_databaseDown_showsTheServerMessage() = runTest {
        respond(503, errorJson(503, "Service temporarily unavailable"))

        val result = repository.signInWithEmailAndPassword("ana@example.com", "password1")

        assertEquals("Service temporarily unavailable", (result as AuthResult.Unknown).cause.message)
    }

    @Test
    fun signIn_serverUnreachable_isNoNetwork() = runTest {
        server.shutdown()

        assertEquals(
            AuthResult.NoNetwork,
            repository.signInWithEmailAndPassword("ana@example.com", "password1"),
        )
    }

    @Test
    fun register_postsTheBodyAndSavesTheUser() = runTest {
        respond(201, USER_JSON)

        val result = repository.createUserWithEmailAndPassword("ana@example.com", "password1")

        assertEquals(AuthResult.Success(USER), result)
        val request = server.takeRequest()
        assertEquals("POST /api/register HTTP/1.1", request.requestLine)
        assertEquals(
            """{"email":"ana@example.com","password":"password1"}""",
            request.body.readUtf8(),
        )
        coVerify { session.save(USER, "password1") }
    }

    @Test
    fun register_conflict_isEmailAlreadyInUse() = runTest {
        respond(409, errorJson(409, "Email is already registered"))

        assertEquals(
            AuthResult.EmailAlreadyInUse,
            repository.createUserWithEmailAndPassword("ana@example.com", "password1"),
        )
    }

    @Test
    fun register_emailRejected_isInvalidEmail() = runTest {
        respond(400, errorJson(400, "Validation failed", """{"email":"email must be a valid address"}"""))

        assertEquals(
            AuthResult.InvalidEmail,
            repository.createUserWithEmailAndPassword("ana@example", "password1"),
        )
    }

    @Test
    fun register_passwordRejected_showsTheServerMessage() = runTest {
        respond(400, errorJson(400, "Validation failed", """{"password":"password must be 8-72 characters"}"""))

        val result = repository.createUserWithEmailAndPassword("ana@example.com", "p".repeat(73))

        assertEquals("password must be 8-72 characters", (result as AuthResult.Unknown).cause.message)
    }

    @Test
    fun signOut_clearsTheSessionAndCallsTheServer() = runTest {
        respond(204, "")

        repository.signOut()

        coVerify { session.clear() }
        val request = server.takeRequest(5, TimeUnit.SECONDS)
        assertEquals("POST /api/logout HTTP/1.1", request?.requestLine)
    }

    @Test
    fun logout_acceptsTheEmpty204() = runTest {
        respond(204, "")

        service.logout()
    }

    @Test
    fun signOut_serverUnreachable_stillClearsTheSession() = runTest {
        server.shutdown()

        repository.signOut()

        coVerify { session.clear() }
    }

    @Test
    fun savedSession_isTheCurrentUser() = runTest {
        every { session.session } returns flowOf(Session(USER, "password1"))

        assertEquals(USER, repository.getCurrentUser())
        assertTrue(repository.isUserLoggedIn())
    }

    @Test
    fun getProfile_readsTheServerAndUpdatesTheSession() = runTest {
        respond(200, NAMED_USER_JSON)

        assertEquals(NAMED_USER, repository.getProfile("id-1"))

        assertEquals("GET /api/me HTTP/1.1", server.takeRequest().requestLine)
        coVerify { session.updateProfile(NAMED_USER) }
    }

    @Test
    fun getProfile_ofAnotherUser_isNull() = runTest {
        respond(200, NAMED_USER_JSON)

        assertNull(repository.getProfile("id-2"))
    }

    @Test
    fun isUsernameAvailable_asksTheServer() = runTest {
        respond(200, """{"available":true}""")
        respond(200, """{"available":false}""")

        assertTrue(repository.isUsernameAvailable("ana.b", "id-1"))
        assertFalse(repository.isUsernameAvailable("ana", "id-1"))

        assertEquals("GET /api/usernames/ana.b/availability HTTP/1.1", server.takeRequest().requestLine)
    }

    @Test
    fun claimUsername_patchesBothNamesAndUpdatesTheSession() = runTest {
        respond(200, NAMED_USER_JSON)

        assertEquals(
            UsernameResult.Success("Ana B"),
            repository.claimUsername("id-1", "ana.b", "Ana B"),
        )

        val request = server.takeRequest()
        assertEquals("PATCH /api/me HTTP/1.1", request.requestLine)
        assertEquals("""{"username":"ana.b","displayName":"Ana B"}""", request.body.readUtf8())
        coVerify { session.updateProfile(NAMED_USER) }
    }

    @Test
    fun claimUsername_withoutDisplayName_leavesItOutOfTheRequest() = runTest {
        respond(200, NAMED_USER_JSON)

        repository.claimUsername("id-1", "ana.b", null)

        assertEquals("""{"username":"ana.b"}""", server.takeRequest().body.readUtf8())
    }

    @Test
    fun claimUsername_failures_areMappedAndSaveNothing() = runTest {
        respond(409, errorJson(409, "Username is already taken"))
        respond(400, errorJson(400, "Validation failed", """{"username":"invalid"}"""))
        respond(503, errorJson(503, "Service temporarily unavailable"))

        assertEquals(UsernameResult.Taken, repository.claimUsername("id-1", "ana", null))
        assertEquals(UsernameResult.Invalid, repository.claimUsername("id-1", "ana", null))
        assertTrue(repository.claimUsername("id-1", "ana", null) is UsernameResult.Unknown)
        coVerify(exactly = 0) { session.updateProfile(any()) }
    }

    @Test
    fun claimUsername_serverUnreachable_isNoNetwork() = runTest {
        server.shutdown()

        assertEquals(UsernameResult.NoNetwork, repository.claimUsername("id-1", "ana", null))
    }

    @Test
    fun updateDisplayName_alreadySaved_sendsNothing() = runTest {
        every { session.session } returns flowOf(Session(USER, "password1"))

        repository.updateDisplayName("ana")

        assertEquals(0, server.requestCount)
    }

    @Test
    fun updateDisplayName_changed_patchesOnlyTheDisplayName() = runTest {
        every { session.session } returns flowOf(Session(USER, "password1"))
        respond(200, NAMED_USER_JSON)

        repository.updateDisplayName("Ana B")

        assertEquals("""{"displayName":"Ana B"}""", server.takeRequest().body.readUtf8())
    }

    private fun respond(code: Int, body: String) =
        server.enqueue(MockResponse().setResponseCode(code).setBody(body))

    private fun errorJson(status: Int, message: String, fieldErrors: String = "{}") =
        """{"status":$status,"error":"Error","message":"$message","fieldErrors":$fieldErrors}"""

    private companion object {
        val USER = RemoteUserData(uid = "id-1", email = "ana@example.com", displayName = "ana")
        const val USER_JSON =
            """{"id":"id-1","email":"ana@example.com","username":null,"displayName":"ana"}"""
        val NAMED_USER = USER.copy(displayName = "Ana B", username = "ana.b")
        const val NAMED_USER_JSON =
            """{"id":"id-1","email":"ana@example.com","username":"ana.b","displayName":"Ana B"}"""
    }
}
