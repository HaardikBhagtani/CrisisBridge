package com.haardik.crisisbridge.data

import android.content.Context
import android.provider.Settings
import android.os.Build
import java.security.MessageDigest

/**
 * Provides device-related information in a privacy-preserving way.
 */
class DeviceInfoProvider(private val context: Context) {

    /**
     * Returns a hashed, stable device identifier.
     * Uses ANDROID_ID and hashes it to avoid leaking raw identifiers.
     */
    fun getDeviceId(): String {
        val androidId =
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: "unknown"

        return sha256(androidId)
    }

    /**
     * Human-readable device name (for logs/debug only).
     */
    fun getDeviceName(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}
