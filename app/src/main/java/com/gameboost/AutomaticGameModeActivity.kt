package com.gameboost

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView

class AutomaticGameModeActivity : Activity() {
 private lateinit var apps: Spinner
 private lateinit var status: TextView
 private lateinit var start: Button
 private lateinit var stop: Button
 private lateinit var autoClean: CheckBox
 private data class Choice(val label: String, val pkg: String) { override fun toString() = "$label ($pkg)" }
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root = LinearLayout(this).apply { orientation = 1; setPadding(28,28,28,24); setBackgroundColor(0xFF101114.toInt()) }
  val scroll = ScrollView(this); val content = LinearLayout(this).apply { orientation = 1 }
  fun label(s: String, size: Float = 16f) = TextView(this).apply { text = s; textSize = size; setTextColor(0xFFF2F2F2.toInt()); setPadding(0,12,0,12) }
  content.addView(label("Automatic Game Mode", 26f))
  content.addView(label("Select a game. GameBoost detects when it enters the foreground. Optional automatic cleanup runs once per gaming session through Shizuku."))
  apps = Spinner(this); content.addView(apps)
  val list = packageManager.getInstalledApplications(0).mapNotNull { a -> if (a.packageName == packageName || packageManager.getLaunchIntentForPackage(a.packageName) == null) null else Choice(packageManager.getApplicationLabel(a).toString(), a.packageName) }.sortedBy { it.label.lowercase() }
  apps.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list)
  val saved = getSharedPreferences(PREFS, 0).getString(KEY_PACKAGE, null); list.indexOfFirst { it.pkg == saved }.takeIf { it >= 0 }?.let { apps.setSelection(it) }
  content.addView(Button(this).apply { text = "Grant Usage Access"; setOnClickListener { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) } })
  autoClean = CheckBox(this).apply { text = "Automatically Clear RAM when game starts"; setTextColor(0xFFF2F2F2.toInt()); isChecked = getSharedPreferences(PREFS, 0).getBoolean(KEY_AUTO_CLEAN, false); setPadding(0,16,0,16); setOnCheckedChangeListener { _, checked -> getSharedPreferences(PREFS, 0).edit().putBoolean(KEY_AUTO_CLEAN, checked).apply() } }; content.addView(autoClean)
  content.addView(label("When enabled, GameBoost performs one Clear RAM pass at the start of each detected session. Your saved exclusions and built-in protected packages are respected. Force-stopping apps can interrupt their notifications or background work.", 13f))
  start = Button(this).apply { text = "Enable Automatic Game Mode"; setOnClickListener { enableMode() } }; content.addView(start)
  stop = Button(this).apply { text = "Disable Automatic Game Mode"; setOnClickListener { stopService(Intent(this@AutomaticGameModeActivity, AutomaticGameModeService::class.java)); getSharedPreferences(PREFS, 0).edit().putBoolean(KEY_ENABLED, false).apply(); refresh() } }; content.addView(stop)
  status = label("Checking Usage Access…"); content.addView(status)
  content.addView(label("Usage Access is granted manually in Android Settings. Detection and cleanup controls stay on-device.", 13f))
  scroll.addView(content); root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)); setContentView(root); refresh()
 }
 private fun hasAccess(): Boolean = try { val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager; @Suppress("DEPRECATION") ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED } catch (_: Throwable) { false }
 private fun enableMode() {
  if (!hasAccess()) { status.text = "Grant Usage Access to GameBoost in Settings, then return."; startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); return }
  val choice = apps.selectedItem as? Choice ?: run { status.text = "Select a game."; return }
  getSharedPreferences(PREFS, 0).edit().putString(KEY_PACKAGE, choice.pkg).putBoolean(KEY_ENABLED, true).apply()
  try { startForegroundService(Intent(this, AutomaticGameModeService::class.java).putExtra(AutomaticGameModeService.EXTRA_PACKAGE, choice.pkg)); status.text = "Monitoring enabled for ${choice.label}" } catch (t: Throwable) { getSharedPreferences(PREFS, 0).edit().putBoolean(KEY_ENABLED, false).apply(); status.text = "Could not start monitoring: ${t.message ?: "unknown error"}" }
  refresh()
 }
 override fun onResume() { super.onResume(); refresh() }
 private fun refresh() { val enabled = getSharedPreferences(PREFS, 0).getBoolean(KEY_ENABLED, false); status.text = if (!hasAccess()) "Usage Access permission is required." else if (enabled) "Automatic detection is enabled." else "Automatic detection is disabled."; start.isEnabled = !enabled; stop.isEnabled = enabled }
 companion object { const val PREFS = "automatic_game_mode"; const val KEY_PACKAGE = "selected_game_package"; const val KEY_ENABLED = "enabled"; const val KEY_AUTO_CLEAN = "automatic_ram_cleanup" }
}