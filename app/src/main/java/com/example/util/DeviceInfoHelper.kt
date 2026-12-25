package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.util.Locale

data class DeviceIdentity(
    val deviceId: String,
    val deviceInfo: String
)

object DeviceInfoHelper {

    private const val FALLBACK_PREFS = "b_integ_device_fallback"
    private const val KEY_FALLBACK_ID = "fallback_device_id"

    @SuppressLint("HardwareIds")
    fun getDeviceIdentity(context: Context): DeviceIdentity {
        val rawAndroidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull()?.trim().orEmpty()

        val validAndroidId = rawAndroidId.isNotEmpty() &&
            !rawAndroidId.equals("9774d56d682e549c", ignoreCase = true)

        val deviceId = if (validAndroidId) {
            "and_" + sha256Hex("binteg:$rawAndroidId").take(24)
        } else {
            val prefs = context.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_FALLBACK_ID, null)?.trim().orEmpty()
            if (saved.isNotEmpty()) {
                saved
            } else {
                val created = "and_" + sha256Hex("fallback:${Build.FINGERPRINT}:${java.util.UUID.randomUUID()}").take(24)
                prefs.edit().putString(KEY_FALLBACK_ID, created).apply()
                created
            }
        }

        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        val model = Build.MODEL.orEmpty().trim()
        val displayModel = when {
            model.isEmpty() && manufacturer.isEmpty() -> "Perangkat Android"
            manufacturer.isEmpty() -> model
            model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
        val osVersion = Build.VERSION.RELEASE.orEmpty().trim()
        val deviceInfo = if (osVersion.isNotEmpty()) {
            "$displayModel (Android $osVersion)"
        } else {
            displayModel
        }

        return DeviceIdentity(
            deviceId = deviceId,
            deviceInfo = deviceInfo.take(120)
        )
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            val v = b.toInt() and 0xFF
            sb.append("0123456789abcdef"[v ushr 4])
            sb.append("0123456789abcdef"[v and 0x0F])
        }
        return sb.toString()
    }
}
