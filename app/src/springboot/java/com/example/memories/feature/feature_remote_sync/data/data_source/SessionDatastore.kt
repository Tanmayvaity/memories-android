package com.example.memories.feature.feature_remote_sync.data.data_source

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.memories.feature.feature_remote_sync.domain.model.RemoteUserData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** The signed-in user, with the password that Basic auth needs on every request. */
class Session(
    val user: RemoteUserData,
    val password: String,
)

class SessionDatastore(
    private val context: Context,
    private val passwordCipher: PasswordCipher,
) {
    /** Null when nobody is signed in, or when the saved password can't be decrypted. */
    val session: Flow<Session?> = context.datastore.data
        .map { it.toSession() }
        .flowOn(Dispatchers.IO)

    suspend fun save(user: RemoteUserData, password: String) {
        context.datastore.edit { preferences ->
            preferences.clear()
            preferences[UID] = user.uid
            preferences[PASSWORD] = passwordCipher.encrypt(password)
            user.email?.let { preferences[EMAIL] = it }
            preferences.setProfile(user)
        }
    }

    /** Updates the names, unless [user] signed out while the request was running. */
    suspend fun updateProfile(user: RemoteUserData) {
        context.datastore.edit { preferences ->
            if (preferences[UID] == user.uid) preferences.setProfile(user)
        }
    }

    suspend fun clear() {
        context.datastore.edit { it.clear() }
    }

    private fun MutablePreferences.setProfile(user: RemoteUserData) {
        user.displayName?.let { this[DISPLAY_NAME] = it } ?: remove(DISPLAY_NAME)
        user.username?.let { this[USERNAME] = it } ?: remove(USERNAME)
    }

    private fun Preferences.toSession(): Session? {
        val uid = this[UID] ?: return null
        val password = this[PASSWORD]?.let(passwordCipher::decrypt) ?: return null
        return Session(
            user = RemoteUserData(
                uid = uid,
                email = this[EMAIL],
                displayName = this[DISPLAY_NAME],
                username = this[USERNAME],
            ),
            password = password,
        )
    }

    private companion object {
        val Context.datastore: DataStore<Preferences> by preferencesDataStore(name = "session")
        val UID = stringPreferencesKey("uid")
        val EMAIL = stringPreferencesKey("email")
        val PASSWORD = stringPreferencesKey("password")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val USERNAME = stringPreferencesKey("username")
    }
}
