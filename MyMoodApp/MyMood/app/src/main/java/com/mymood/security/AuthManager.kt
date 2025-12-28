package com.mymood.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import android.util.Base64

private val Context.authDataStore by preferencesDataStore(name = "auth_store")

class AuthManager(private val context: Context) {

    private val KEY_HAS_PASSWORD = booleanPreferencesKey("has_password")
    private val KEY_SALT_B64 = stringPreferencesKey("salt_b64")
    private val KEY_HASH_B64 = stringPreferencesKey("hash_b64")

    val hasPassword: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        prefs[KEY_HAS_PASSWORD] ?: false
    }

    suspend fun setPassword(password: CharArray) {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(password, salt)

        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP)

        context.authDataStore.edit { prefs ->
            prefs[KEY_HAS_PASSWORD] = true
            prefs[KEY_SALT_B64] = saltB64
            prefs[KEY_HASH_B64] = hashB64
        }
    }

    suspend fun verifyPassword(password: CharArray): Boolean {
        val prefs = context.authDataStore.data.first()
        val has = prefs[KEY_HAS_PASSWORD] ?: false
        if (!has) return false

        val saltB64 = prefs[KEY_SALT_B64] ?: return false
        val hashB64 = prefs[KEY_HASH_B64] ?: return false

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expected = Base64.decode(hashB64, Base64.NO_WRAP)

        val actual = PasswordHasher.hash(password, salt)
        return PasswordHasher.constantTimeEquals(expected, actual)
    }

    suspend fun clearPassword() {
        context.authDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
