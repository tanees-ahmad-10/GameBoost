package com.gameboost
import android.app.Activity
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.gameboost.shizuku.BoundShizukuCommandExecutor
import com.gameboost.shizuku.IResolutionService
import com.gameboost.shizuku.ResolutionUserService
import rikka.shizuku.Shizuku
import java.util.concurrent.Executors

class MemoryCacheActivity : Activity() {
 private val worker = Executors.newSingleThreadExecutor()
 private var service: IResolutionService? = null
 private var bound = false
 private lateinit var status: TextView
 private lateinit var trimButton: Button
 private lateinit var appList: LinearLayout
 private val checks = linkedMapOf<String, CheckBox>()
 private val executor by lazy { BoundShizukuCommandExecutor { service } }
 private val args by lazy { Shizuku.UserServiceArgs(ComponentName(packageName, ResolutionUserService::class.java.name)).daemon(false).processNameSuffix("memorycache").debuggable(BuildConfig.DEBUG).version(BuildConfig.VERSION_CODE) }
 private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, result -> if (code == 7104 && result == PackageManager.PERMISSION_GRANTED) bindService() else if (code == 7104) status.text = "Shizuku permission denied." }
 private val connection = object : ServiceConnection {
  override fun onServiceConnected(name: ComponentName, binder: IBinder) { service = IResolutionService.Stub.asInterface(binder); runOnUiThread { status.text = "Shizuku connected. Cache trim is available."; trimButton.isEnabled = true } }
  override fun onServiceDisconnected(name: ComponentName) { service = null; runOnUiThread { status.text = "Shizuku disconnected."; trimButton.isEnabled = false } }
 }
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); buildUi(); loadApps(); Shizuku.addRequestPermissionResultListener(permissionListener); try { if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) bindService() else Shizuku.requestPermission(7104) } catch (t: Throwable) { status.text = "Shizuku unavailable: ${t.message}" } }
 override fun onDestroy() { Shizuku.removeRequestPermissionResultListener(permissionListener); if (bound) runCatching { Shizuku.unbindUserService(args, connection, true) }; worker.shutdown(); super.onDestroy() }
 private fun bindService() { if (bound) return; try { bound = true; Shizuku.bindUserService(args, connection) } catch (t: Throwable) { bound = false; status.text = "Shizuku connection failed: ${t.message}" } }
 private fun buildUi() {
  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,24,24,24); setBackgroundColor(0xFF101114.toInt()) }
  val scroll = ScrollView(this); val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
  body.addView(TextView(this).apply { text = "RAM & Cache Manager"; textSize = 25f; setTextColor(0xFFF2F2F2.toInt()) })
  body.addView(TextView(this).apply { text = "Select apps to exclude from Clear RAM. Built-in system and PUBG protections cannot be disabled."; textSize = 14f; setTextColor(0xFFCCCCCC.toInt()); setPadding(0,12,0,12) })
  body.addView(Button(this).apply { text = "Save App Exclusions"; setOnClickListener { saveExclusions() } })
  body.addView(TextView(this).apply { text = "Launchable apps (checked apps are excluded)"; textSize = 17f; setTextColor(0xFFFFFFFF.toInt()); setPadding(0,16,0,8) })
  body.addView(TextView(this).apply { text = "This is an app list, not a live inventory of cached processes."; textSize = 13f; setTextColor(0xFFBBBBBB.toInt()) })
  appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; body.addView(appList)
  trimButton = Button(this).apply { text = "Trim Application Caches"; isEnabled = false; setOnClickListener { trimCaches() } }; body.addView(trimButton)
  body.addView(TextView(this).apply { text = "Requests Android Package Manager to trim recreatable app cache files. It does not directly clear Linux RAM or guarantee extra free memory."; textSize = 13f; setTextColor(0xFFBBBBBB.toInt()) })
  status = TextView(this).apply { text = "Waiting for Shizuku…"; textSize = 14f; setTextColor(0xFFFFFFFF.toInt()); setPadding(0,12,0,12) }; body.addView(status)
  scroll.addView(body); root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f)); setContentView(root)
 }
 private fun loadApps() { val saved = getSharedPreferences("ram_exclusions", MODE_PRIVATE).getStringSet("packages", emptySet()) ?: emptySet(); val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA).filter { packageManager.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }.sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }; apps.forEach { info -> val pkg = info.packageName; val box = CheckBox(this).apply { text = "${packageManager.getApplicationLabel(info)} ($pkg)"; isChecked = pkg in saved; setTextColor(0xFFEAEAEA.toInt()) }; checks[pkg] = box; appList.addView(box) } }
 private fun saveExclusions() { val selected = checks.filterValues { it.isChecked }.keys.toSet(); getSharedPreferences("ram_exclusions", MODE_PRIVATE).edit().putStringSet("packages", selected).apply(); status.text = "Saved ${selected.size} app exclusion(s). They apply to the next Clear RAM operation." }
 private fun trimCaches() { trimButton.isEnabled = false; status.text = "Requesting Android cache trim…"; worker.execute { val result = runCatching { executor.execute(listOf("pm","trim-caches","3G")) }; runOnUiThread { trimButton.isEnabled = service != null; status.text = if (result.isSuccess) { val r = result.getOrThrow(); if (r.exitCode == 0) "Android Package Manager accepted the cache-trim request. ${r.stdout}" else "Cache trim failed (exit ${r.exitCode}): ${r.stderr}" } else "Cache trim unavailable: ${result.exceptionOrNull()?.message}" } } }
}