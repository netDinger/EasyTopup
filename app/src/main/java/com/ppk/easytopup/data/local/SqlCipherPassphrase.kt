package com.ppk.easytopup.data.local

import android.content.Context
import android.content.SharedPreferences
import java.security.SecureRandom

object SqlCipherPassphrase {
    private const val PREFS = "qt_db_secure"
    private const val KEY = "passphrase"

    fun getOrCreate(context: Context): ByteArray {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY, null)
        if (existing != null) {
            return existing.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        }
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString(KEY, bytes.joinToString("") { "%02x".format(it) }).apply()
        return bytes
    }
}
