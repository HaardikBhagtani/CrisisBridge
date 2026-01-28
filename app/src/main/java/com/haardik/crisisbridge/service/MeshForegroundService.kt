package com.haardik.crisisbridge.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.haardik.crisisbridge.R
import com.haardik.crisisbridge.mesh.ServiceLocator
import com.haardik.crisisbridge.util.Constants
import com.haardik.crisisbridge.util.Logger

/**
 * Foreground service that keeps the mesh network alive.
 */
class MeshForegroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        Logger.mesh("MeshForegroundService.onCreate() CALLED")
        createNotificationChannel()
        startForeground(Constants.NOTIFICATION_ID, buildNotification())

        ServiceLocator.init(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        ServiceLocator.destroy(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ----------------------------------------------------
    // Notification helpers
    // ----------------------------------------------------

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, Constants.CHANNEL_ID)
            .setContentTitle("Crisis Bridge Active")
            .setContentText("Off-grid emergency mesh is running")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.CHANNEL_ID,
                "Crisis Mesh Network",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the off-grid emergency mesh active"
            }

            val manager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
