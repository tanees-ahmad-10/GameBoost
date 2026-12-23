package com.gameboost

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.gameboost.clear.BulkStopManager
import com.gameboost.shizuku.BoundShizukuCommandExecutor
import com.gameboost.shizuku.IResolutionService
import com.gameboost.shizuku.ResolutionUserService
import rikka.shizuku.Shizuku
import java.util.concurrent.Executors

class AutomaticGameModeService : Service() {
 private val handler = Handler(Looper.getMainLooper())
 private val worker = Executors.newSingleThreadExecutor()
 private var target: String? = null
 private var foregroundPackage: String? = null
 private var lastActive = false
 private var service: IResolutionService? = null
 private var bound = false
 private var cleanupRunning = false
 private var cleanedThisSession = false
 private var permissionRequested = false
 private val executor by lazy { BoundShizukuCommandExecutor { service } }
 private val serviceArgs by lazy { Shizuku.UserServiceArgs(ComponentName(packageName, ResolutionUserService::class.java.name)).daemon(false).processNameSuffix("automode").debuggable(BuildConfig.DEBUG).version(BuildConfig.VERSION_CODE) }
 private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, result -> if (code == REQUEST_SHIZUKU && result == PackageManager.PERMISSION_GRANTED) bindShizukuService() else if (code == REQUEST_SHIZUKU) postStatus("Game detected; automatic cleanup needs Shizuku permission") }
 private val binderListener = Shizuku.OnBinderReceivedListener { handler.post { connectShizukuIfAllowed() } }
 private val connection = object : ServiceConnection {
  override fun onServiceConnected(name: ComponentName, binder: IBinder) { service = IResolutionService.Stub.asInterface(binder); postStatus("Shizuku ready · waiting for game") }
  override fun onServiceDisconnected(name: ComponentName) { service = null; bound = false; postStatus("Shizuku disconnected · automatic cleanup unavailable") }
 }
 private val poll = object : Runnable { override fun run() { detect(); handler.postDelayed(this, 1500L) } }
 override fun onCreate() { super.onCreate(); createChannel(); Shizuku.addRequestPermissionResultListener(permissionListener); Shizuku.addBinderReceivedListenerSticky(binderListener) }
 override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
  target = intent?.getStringExtra(EXTRA_PACKAGE) ?: getSharedPreferences(AutomaticGameModeActivity.PREFS, 0).getString(AutomaticGameModeActivity.KEY_PACKAGE, null)
  if (target.isNullOrBlank()) { stopSelf(); return START_NOT_STICKY }
  startForeground(ID, notification("Waiting for selected game…"))
  connectShizukuIfAllowed(); handler.removeCallbacks(poll); handler.post(poll); return START_STICKY
 }
 override fun onBind(intent: Intent?): IBinder? = null
 override fun onDestroy() { handler.removeCallbacks(poll); Shizuku.removeRequestPermissionResultListener(permissionListener); Shizuku.removeBinderReceivedListener(binderListener); if (bound) runCatching { Shizuku.unbindUserService(serviceArgs, connection, true) }; worker.shutdown(); super.onDestroy() }
 private fun connectShizukuIfAllowed() {
  val enabled = getSharedPreferences(AutomaticGameModeActivity.PREFS, 0).getBoolean(AutomaticGameModeActivity.KEY_AUTO_CLEAN, false)
  if (!enabled || bound || service != null) return
  try {
   if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) bindShizukuService()
   else if (!permissionRequested) { permissionRequested = true; Shizuku.requestPermission(REQUEST_SHIZUKU) }
  } catch (_: Throwable) { postStatus("Shizuku unavailable · game detection remains active") }
 }
 private fun bindShizukuService() { if (bound) return; try { bound = true; Shizuku.bindUserService(serviceArgs, connection) } catch (t: Throwable) { bound = false; postStatus("Shizuku connection failed: ${t.message}") } }
 private fun detect() {
  val pkg = target ?: return
  try {
   val manager = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
   val events = manager.queryEvents(System.currentTimeMillis() - 4000L, System.currentTimeMillis())
   val event = UsageEvents.Event(); var current = foregroundPackage
   while (events.hasNextEvent()) { events.getNextEvent(event); val fg = event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND || (Build.VERSION.SDK_INT >= 29 && event.eventType == UsageEvents.Event.ACTIVITY_RESUMED); val bg = event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND || (Build.VERSION.SDK_INT >= 29 && event.eventType == UsageEvents.Event.ACTIVITY_PAUSED); if (fg) current = event.packageName; if (bg && current == event.packageName) current = null }
   foregroundPackage = current
   val active = current == pkg
   if (active && !lastActive) { cleanedThisSession = false; val appName = appLabel(pkg); postStatus("$appName detected · preparing gaming session"); maybeCleanup(pkg) }
   if (!active && lastActive) { cleanedThisSession = false; postStatus("Game session ended · waiting for next launch") }
   lastActive = active
  } catch (_: SecurityException) { postStatus("Usage Access missing — open GameBoost settings") } catch (_: Throwable) { }
 }
 private fun maybeCleanup(gamePackage: String) {
  val prefs = getSharedPreferences(AutomaticGameModeActivity.PREFS, 0)
  if (!prefs.getBoolean(AutomaticGameModeActivity.KEY_AUTO_CLEAN, false)) { postStatus("${appLabel(gamePackage)} detected · automatic cleanup is off"); return }
  if (cleanedThisSession || cleanupRunning) return
  if (service == null) { connectShizukuIfAllowed(); postStatus("${appLabel(gamePackage)} detected · waiting for Shizuku"); return }
  cleanupRunning = true
  worker.execute {
   val exclusions = getSharedPreferences("ram_exclusions", 0).getStringSet("packages", emptySet()) ?: emptySet()
   val result = runCatching { BulkStopManager(executor, BulkStopManager.DEFAULT_PROTECTED_PACKAGES + exclusions).clear(gamePackage) }
   handler.post {
    cleanupRunning = false
    if (result.isSuccess) { val r = result.getOrThrow(); if (r.completed) cleanedThisSession = true; postStatus("Auto cleanup ${if (r.completed) "finished" else "incomplete"} · stopped ${r.stoppedPackages} · skipped ${r.skippedPackages} · errors ${r.failedPackages.size}") }
    else postStatus("Auto cleanup failed: ${result.exceptionOrNull()?.message ?: "unknown error"}")
   }
  }
 }
 private fun appLabel(pkg: String): String = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Throwable) { pkg }
 private fun postStatus(message: String) { getSystemService(NotificationManager::class.java).notify(ID, notification(message)) }
 private fun createChannel() { if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL, "Automatic Game Mode", NotificationManager.IMPORTANCE_LOW).apply { description = "Game detection and optional one-time session cleanup" }) }
 private fun notification(message: String): Notification { val pending = PendingIntent.getActivity(this, 0, Intent(this, AutomaticGameModeActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)); val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL) else @Suppress("DEPRECATION") Notification.Builder(this); return builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("GameBoost · Automatic Game Mode").setContentText(message).setContentIntent(pending).setOngoing(true).build() }
 companion object { const val EXTRA_PACKAGE = "selected_game_package"; private const val CHANNEL = "automatic_game_mode"; private const val ID = 7103; private const val REQUEST_SHIZUKU = 7105 }
}