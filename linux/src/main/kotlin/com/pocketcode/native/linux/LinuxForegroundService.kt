package com.pocketcode.native.linux

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pocketcode.native.R

/**
 * Foreground service that keeps the Linux/proot environment alive while
 * terminal sessions are running. Required because Android 12+ kills
 * background processes aggressively (phantom-process killer).
 */
class LinuxForegroundService : Service() {

    private val CHANNEL_ID = "pocketcode_linux_channel"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Linux environment running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()

        ServiceCompat.startForeground(
            this,
            FOREGROUND_SERVICE_ID,
            notification,
            ServiceCompat.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pocket Code Linux",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Keeps the Linux environment alive"
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val FOREGROUND_SERVICE_ID = 1001
    }
}
