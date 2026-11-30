package de.still.bedside

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class StillServerService : Service() {
    private var server: StillServer? = null

    override fun onCreate() {
        super.onCreate()
        val channelId = "still_local_sync"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(channelId, "Still Verbindung", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setContentTitle("Still ist verbunden")
            .setContentText("Lokale Synchronisierung im WLAN ist aktiv.")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .build()
        startForeground(8765, notification)

        val code = getSharedPreferences("still", MODE_PRIVATE).getString("pair_code", null)
        if (code != null) {
            try {
                server = StillServer(this, code).also { it.start() }
            } catch (_: Exception) {
                stopSelf()
            }
        } else {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        server?.stop()
        server = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
