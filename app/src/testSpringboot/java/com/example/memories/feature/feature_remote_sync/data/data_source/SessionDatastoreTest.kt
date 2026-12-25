package com.example.memories.feature.feature_remote_sync.data.data_source

import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SessionDatastoreTest {

    private val cipher = mockk<PasswordCipher> {
        every { encrypt(any()) } answers { firstArg() }
        every { decrypt(any()) } answers { firstArg() }
    }
    private val datastore = SessionDatastore(RuntimeEnvironment.getApplication(), cipher)

    @After
    fun tearDown() = runBlocking { datastore.clear() }

    @Test
    fun updateProfile_changesTheNamesAndKeepsThePassword() = runBlocking {
        datastore.save(USER, "password1")

        datastore.updateProfile(USER.copy(displayName = "Ana B", username = "ana.b"))

        val session = datastore.session.first()
        assertEquals(USER.copy(displayName = "Ana B", username = "ana.b"), session?.user)
        assertEquals("password1", session?.password)
    }

    @Test
    fun updateProfile_afterSignOut_doesNotSignBackIn() = runBlocking {
        datastore.save(USER, "password1")
        datastore.clear()

        datastore.updateProfile(USER.copy(username = "ana.b"))

        assertNull(datastore.session.first())
    }

    @Test
    fun updateProfile_ofAnotherUser_changesNothing() = runBlocking {
        datastore.save(USER, "password1")

        datastore.updateProfile(USER.copy(uid = "id-2", username = "ana.b"))

        assertEquals(USER, datastore.session.first()?.user)
    }

    private companion object {
        val USER = RemoteUserData(uid = "id-1", email = "ana@example.com", displayName = "ana")
    }
}
