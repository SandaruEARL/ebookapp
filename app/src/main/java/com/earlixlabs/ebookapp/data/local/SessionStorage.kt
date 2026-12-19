package com.earlixlabs.ebookapp.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.earlixlabs.ebookapp.domain.model.Session
import com.earlixlabs.ebookapp.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps the signed-in user and tokens on the device. Every value is encrypted with an
 * AES-GCM key that lives in the Android Keystore (it never leaves the secure hardware/OS).
 * If a value cannot be decrypted (e.g. restored onto a new phone), the user is simply a guest.
 */
class SessionStorage(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<Session> = _session.asStateFlow()

    val accessToken: String? get() = secure(ACCESS)
    val refreshToken: String? get() = secure(REFRESH)

    var guestChosen: Boolean
        get() = prefs.getBoolean(GUEST, false)
        set(value) = prefs.edit().putBoolean(GUEST, value).apply()

    @Synchronized
    fun save(accessToken: String, refreshToken: String, user: User) {
        prefs.edit()
            .putString(ACCESS, encrypt(accessToken))
            .putString(REFRESH, encrypt(refreshToken))
            .putString(USER_ID, encrypt(user.id.toString()))
            .putString(USER_EMAIL, encrypt(user.email))
            .commit()
        _session.value = Session.LoggedIn(user)
    }

    /** Used after a token refresh: the user stays the same. */
    @Synchronized
    fun updateTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(ACCESS, encrypt(accessToken))
            .putString(REFRESH, encrypt(refreshToken))
            .commit()
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove(ACCESS).remove(REFRESH).remove(USER_ID).remove(USER_EMAIL).commit()
        _session.value = Session.Guest
    }

    private fun readSession(): Session {
        val id = secure(USER_ID)?.toLongOrNull()
        val email = secure(USER_EMAIL)
        return if (id != null && email != null && secure(REFRESH) != null) {
            Session.LoggedIn(User(id, email))
        } else {
            Session.Guest
        }
    }

    private fun secure(key: String): String? = prefs.getString(key, null)?.let(::decrypt)

    // ---- Keystore AES-GCM ----

    private fun key(): SecretKey {
        val store = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key()) }
        val bytes = cipher.iv + cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun decrypt(stored: String): String? = try {
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes, 0, IV_SIZE))
        }
        String(cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE), Charsets.UTF_8)
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val ACCESS = "access"
        const val REFRESH = "refresh"
        const val USER_ID = "user_id"
        const val USER_EMAIL = "user_email"
        const val GUEST = "guest_chosen"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "ebookapp_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
    }
}
