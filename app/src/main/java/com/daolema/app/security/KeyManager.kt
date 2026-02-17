package com.daolema.app.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

object KeyManager {
    private const val KEY_ALIAS = "daolema_db_key"
    private const val PREFS_NAME = "secure_prefs"

    fun getOrCreatePassphrase(context: Context): ByteArray {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        val prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        val existing = prefs.getString(KEY_ALIAS, null)
        return if (existing != null) {
            Base64.decode(existing, Base64.DEFAULT)
        } else {
            val newKey = ByteArray(32)
            SecureRandom().nextBytes(newKey)
            prefs.edit()
                .putString(KEY_ALIAS, Base64.encodeToString(newKey, Base64.DEFAULT))
                .apply()
            newKey
        }
    }
}
