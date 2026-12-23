package com.gameboost

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class AutomaticGameModeService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var target: String? = null
    private var foregroundPackage: String? = null
    private var lastActive = false
    private val poll = object : Runnable {
        override fun run() { detect(); handler.postDelayed(this, 1500L) }
    }
    override fun onCreate() { super.onCreate(); createChannel() }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        target = intent?.getStringExtra(EXTRA_PACKAGE) ?: getSharedPreferences(AutomaticGameModeActivity.PREFS, 0).getString(AutomaticGameModeActivity.KEY_PACKAGE, null)
        if (target.isNullOrBlank()) { stopSelf(); return START_NOT_STICKY }
        startForeground(ID, notification("Waiting for selected game…"))
        handler.removeCallbacks(poll); handler.post(poll); return START_STICKY
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { handler.removeCallbacks(poll); super.onDestroy() }
    private fun detect() {
        val pkg = target ?: return
        try {
            val manager = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
            val events = manager.queryEvents(System.currentTimeMillis() - 4000L, System.currentTimeMillis())
            val event = UsageEvents.Event()
            var current = foregroundPackage
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val fg = event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND || (Build.VERSION.SDK_INT >= 29 && event.eventType == UsageEvents.Event.ACTIVITY_RESUMED)
                val bg = event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND || (Build.VERSION.SDK_INT >= 29 && event.eventType == UsageEvents.Event.ACTIVITY_PAUSED)
                if (fg) current = event.packageName
                if (bg && current == event.packageName) current = null
            }
            foregroundPackage = current
            val active = current == pkg
            if (active != lastActive) {
                lastActive = active
                val appName = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Throwable) { pkg }
                getSystemService(NotificationManager::class.java).notify(ID, notification(if (active) "$appName gaming session detected" else "Waiting for $appName"))
            }
        } catch (_: SecurityException) {
            getSystemService(NotificationManager::class.java).notify(ID, notification("Usage Access missing — open GameBoost settings"))
        } catch (_: Throwable) { }
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Automatic Game Mode", NotificationManager.IMPORTANCE_LOW).apply { description = "Selected game foreground detection" })
    }
    private fun notification(message: String): Notification {
        val pending = PendingIntent.getActivity(this, 0, Intent(this, AutomaticGameModeActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL) else @Suppress("DEPRECATION") Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("GameBoost · Automatic Game Mode")
            .setContentText(message).setContentIntent(pending).setOngoing(true).build()
    }
    companion object { const val EXTRA_PACKAGE = "selected_game_package"; private const val CHANNEL = "automatic_game_mode"; private const val ID = 7103 }
}
