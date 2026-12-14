package ru.offer.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.serialization.encodeToString

/** Keeps the signed-in session between app launches. */
interface SessionStore {
    fun read(): Auth?

    /** Saves [auth], or forgets the session when it is null. */
    fun write(auth: Auth?)
}

/**
 * Stores the session in SharedPreferences, encrypted with AES-GCM. The key lives in Android
 * Keystore and never leaves it, so a copied preferences file is useless on another device.
 */
class KeystoreSessionStore(context: Context) : SessionStore {
    private val prefs = context.getSharedPreferences(LocalStore.SETTINGS, Context.MODE_PRIVATE)

    override fun read(): Auth? =
        runCatching {
                val stored = prefs.getString(PREF_AUTH, null) ?: return null
                val bytes = Base64.decode(stored, Base64.NO_WRAP)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    key(),
                    GCMParameterSpec(GCM_TAG_BITS, bytes, 0, GCM_IV_BYTES),
                )
                val json = String(cipher.doFinal(bytes, GCM_IV_BYTES, bytes.size - GCM_IV_BYTES))
                WireJson.decodeFromString<Auth>(json)
            }
            .getOrNull()

    override fun write(auth: Auth?) {
        if (auth == null) {
            prefs.edit().remove(PREF_AUTH).apply()
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.iv + cipher.doFinal(WireJson.encodeToString(auth).toByteArray())
        prefs.edit().putString(PREF_AUTH, Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()
    }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let {
            return it
        }
        val spec =
            KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "offer-session"
        const val PREF_AUTH = "auth"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_BYTES = 12
        const val GCM_TAG_BITS = 128
    }
}
