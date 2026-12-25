package com.example.memories.feature.feature_remote_sync.data.data_source

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDatastoreTest {

    private val cipher = PasswordCipher()
    private val datastore = SessionDatastore(ApplicationProvider.getApplicationContext(), cipher)
    private val user = RemoteUserData(uid = "id-1", email = "ana@example.com", displayName = "ana")

    @After
    fun tearDown() = runTest { datastore.clear() }

    @Test
    fun save_returnsTheUserAndPassword() = runTest {
        datastore.save(user, "pässword1")

        val session = datastore.session.first()
        assertEquals(user, session?.user)
        assertEquals("pässword1", session?.password)
    }

    @Test
    fun clear_removesTheSession() = runTest {
        datastore.save(user, "password1")
        datastore.clear()

        assertNull(datastore.session.first())
    }

    @Test
    fun encrypt_hidesThePassword_andUnreadableTextIsNull() {
        assertFalse("password1" in cipher.encrypt("password1"))
        assertNull(cipher.decrypt("not encrypted by us"))
    }
}
