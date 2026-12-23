package com.gameboost

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.BufferedReader
import java.io.FileReader
import java.util.Locale

/** Read-only live device monitor. No privileged tuning or thermal overrides. */
class GamingMonitorActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var ramValue: TextView
    private lateinit var ramBar: TextView
    private lateinit var cpuValue: TextView
    private lateinit var batteryValue: TextView
    private lateinit var temperatureValue: TextView
    private lateinit var currentValue: TextView
    private lateinit var uptimeValue: TextView
    private var previousCpu: LongArray? = null

    private val refreshTask = object : Runnable {
        override fun run() {
            refreshMetrics()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refreshMetrics()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        super.onPause()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 24)
            setBackgroundColor(0xFF101114.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 20)
        }
        fun heading(value: String, size: Float = 19f): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(0xFFF2F2F2.toInt())
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 14, 0, 6)
            }
        fun value(initial: String): TextView =
            TextView(this).apply {
                text = initial
                textSize = 16f
                setTextColor(0xFFBFC5CE.toInt())
                setPadding(0, 4, 0, 10)
            }

        content.addView(heading("Gaming Monitor", 27f))
        content.addView(value("Live read-only device statistics · refreshes every second").apply {
            textSize = 13f
        })
        content.addView(heading("RAM"))
        ramValue = value("Reading memory...")
        content.addView(ramValue)
        ramBar = value("[----------] 0%")
        content.addView(ramBar)
        content.addView(heading("CPU"))
        cpuValue = value("Waiting for CPU sample...")
        content.addView(cpuValue)
        content.addView(heading("Battery"))
        batteryValue = value("Reading battery...")
        temperatureValue = value("Battery temperature: --")
        currentValue = value("Battery current: --")
        content.addView(batteryValue)
        content.addView(temperatureValue)
        content.addView(currentValue)
        content.addView(heading("GPU / Frame rate"))
        content.addView(value("GPU frequency: Not exposed to ordinary apps on this device."))
        content.addView(value("Live FPS: Not available through a reliable public Android API."))
        content.addView(heading("Session"))
        uptimeValue = value("--")
        content.addView(uptimeValue)
        content.addView(value("Values are observational. GameBoost does not change CPU/GPU clocks or disable thermal protection.").apply {
            textSize = 13f
        })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)
    }

    private fun refreshMetrics() {
        val memory = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        memory.getMemoryInfo(info)
        val total = info.totalMem.coerceAtLeast(1L)
        val available = info.availMem.coerceIn(0L, total)
        val used = total - available
        val percent = ((used * 100.0) / total).toInt().coerceIn(0, 100)
        ramValue.text = "Used: ${formatBytes(used)} / ${formatBytes(total)} · Available: ${formatBytes(available)}"
        val filled = (percent / 10).coerceIn(0, 10)
        ramBar.text = "[${"█".repeat(filled)}${"░".repeat(10 - filled)}] ${percent}% used"

        val cpu = readCpuCounters()
        val old = previousCpu
        if (cpu != null && old != null) {
            val totalDelta = cpu[0] - old[0]
            val idleDelta = cpu[1] - old[1]
            val usage = if (totalDelta > 0) {
                ((totalDelta - idleDelta).coerceAtLeast(0) * 100.0 / totalDelta).coerceIn(0.0, 100.0)
            } else null
            cpuValue.text = usage?.let { String.format(Locale.US, "Overall CPU utilization: %.1f%%", it) }
                ?: "CPU utilization: sampling..."
        } else {
            cpuValue.text = "Overall CPU utilization: sampling..."
        }
        previousCpu = cpu

        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (batteryIntent != null) {
            val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            batteryValue.text = "Level: ${if (level >= 0) (level * 100 / scale).toString() + "%" else "Unavailable"} · ${if (charging) "Charging" else "Not charging"}"
            val temp = batteryIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            temperatureValue.text = if (temp != Int.MIN_VALUE) {
                String.format(Locale.US, "Battery temperature: %.1f °C", temp / 10.0)
            } else "Battery temperature: unavailable"
        } else {
            batteryValue.text = "Battery information unavailable"
            temperatureValue.text = "Battery temperature: unavailable"
        }
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val currentMicroAmps = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        currentValue.text = if (currentMicroAmps != Int.MIN_VALUE && currentMicroAmps != 0) {
            String.format(Locale.US, "Battery current: %.0f mA (signed; device-reported)", currentMicroAmps / 1000.0)
        } else "Battery current: unavailable on this device"
        uptimeValue.text = "Device uptime: ${formatDuration(android.os.SystemClock.elapsedRealtime() / 1000L)}"
    }

    private fun readCpuCounters(): LongArray? = try {
        BufferedReader(FileReader("/proc/stat")).use { reader ->
            val line = reader.readLine() ?: return null
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.firstOrNull() != "cpu" || parts.size < 5) return null
            val values = parts.drop(1).map { it.toLong() }
            val idle = values[3] + (values.getOrNull(4) ?: 0L)
            longArrayOf(values.sum(), idle)
        }
    } catch (_: Exception) {
        null
    }

    private fun formatBytes(bytes: Long): String =
        String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))

    private fun formatDuration(seconds: Long): String =
        "${seconds / 3600}h ${(seconds % 3600) / 60}m"
}
