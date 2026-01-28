package com.haardik.crisisbridge.util

import android.util.Log
import com.haardik.crisisbridge.ui.logs.LogsBus
import java.text.SimpleDateFormat
import java.util.*

/**
 * Centralized logger for the app.
 * Logs to Logcat and UI log screen.
 */
object Logger {

    private val formatter =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun mesh(message: String) {
        log(Constants.LOG_TAG_MESH, message)
    }

    fun gateway(message: String) {
        log(Constants.LOG_TAG_GATEWAY, message)
    }

    fun discovery(message: String) {
        log(Constants.LOG_TAG_DISCOVERY, message)
    }

    fun connection(message: String) {
        log(Constants.LOG_TAG_CONNECTION, message)
    }

    private fun log(tag: String, message: String) {
        val timestamped =
            "[${formatter.format(Date())}] $message"

        Log.d(tag, timestamped)
        LogsBus.emit("$tag: $message")
    }
}
