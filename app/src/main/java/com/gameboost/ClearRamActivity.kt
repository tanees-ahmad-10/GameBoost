package com.gameboost

import android.app.Activity
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import com.gameboost.clear.BulkStopManager
import com.gameboost.shizuku.BoundShizukuCommandExecutor
import com.gameboost.shizuku.IResolutionService
import com.gameboost.shizuku.ResolutionUserService
import rikka.shizuku.Shizuku
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class ClearRamActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private var userService: IResolutionService? = null
    private var serviceBound = false
    private lateinit var spinner: Spinner
    private lateinit var clearButton: Button
    private lateinit var status: TextView
    private lateinit var ramUsageBar: ProgressBar
    private lateinit var ramUsageText: TextView
    private val ramHandler = Handler(Looper.getMainLooper())
    private val ramRefresh = object : Runnable {
        override fun run() { updateRamUsage(); ramHandler.postDelayed(this, 1000L) }
    }
    private val executor by lazy { BoundShizukuCommandExecutor { userService } }
    private val manager by lazy {
        val exclusions = getSharedPreferences("ram_exclusions", MODE_PRIVATE).getStringSet("packages", emptySet()) ?: emptySet()
        BulkStopManager(executor, BulkStopManager.DEFAULT_PROTECTED_PACKAGES + exclusions)
    }

    private data class AppChoice(val label: String, val packageName: String) {
        override fun toString(): String = "$label  ($packageName)"
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_SHIZUKU && grantResult == PackageManager.PERMISSION_GRANTED) {
                bindService()
            } else if (requestCode == REQUEST_SHIZUKU) {
                showStatus("Shizuku permission denied.")
            }
        }

    private val binderListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread { requestPermissionIfNeeded() }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            userService = IResolutionService.Stub.asInterface(binder)
            runOnUiThread {
                clearButton.isEnabled = true
                showStatus("Shizuku connected. Select a game, then tap Clear RAM.")
            }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            userService = null
            runOnUiThread {
                clearButton.isEnabled = false
                showStatus("Shizuku disconnected. Clear RAM is unavailable.")
            }
        }
    }

    private val serviceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(packageName, ResolutionUserService::class.java.name)
        ).daemon(false)
            .processNameSuffix("clear")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        loadLaunchableApps()
        ramHandler.post(ramRefresh)
        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        requestPermissionIfNeeded()
    }

    override fun onDestroy() {
        ramHandler.removeCallbacks(ramRefresh)
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        if (serviceBound) runCatching { Shizuku.unbindUserService(serviceArgs, serviceConnection, true) }
        worker.shutdown()
        super.onDestroy()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 28)
            setBackgroundColor(0xFF101114.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun text(value: String, size: Float, bold: Boolean = false) =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(0xFFF2F2F2.toInt())
                if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 12, 0, 12)
            }

        content.addView(text("Clear RAM", 26f, true))
        content.addView(text("Select the game to keep. Other eligible packages will be force-stopped through Shizuku.", 15f))
        spinner = Spinner(this)
        content.addView(spinner, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        clearButton = Button(this).apply {
            text = "Clear RAM"
            isEnabled = false
            setOnClickListener { clearPackages() }
        }
        content.addView(clearButton)
        content.addView(text("Live RAM Usage", 18f, true))
        ramUsageText = text("Reading memory…", 14f)
        content.addView(ramUsageText)
        ramUsageBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progressTintList = android.content.res.ColorStateList.valueOf(0xFF20C997.toInt())
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0xFF34363B.toInt())
        }
        content.addView(ramUsageBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 14).apply { topMargin = 4; bottomMargin = 12 })
        status = text("Waiting for Shizuku...", 14f)
        content.addView(status)
        content.addView(text(
            "Protected: GameBoost, Shizuku, selected game, Android core services, and OnePlus/Qualcomm services. Force-stop can interrupt notifications and background work in other apps.",
            13f
        ))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)
    }

    private fun loadLaunchableApps() {
        val choices = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .mapNotNull { info ->
                val launchIntent = packageManager.getLaunchIntentForPackage(info.packageName)
                    ?: return@mapNotNull null
                if (info.packageName == packageName) return@mapNotNull null
                val label = packageManager.getApplicationLabel(info).toString()
                AppChoice(label, info.packageName)
            }
            .sortedBy { it.label.lowercase() }
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
    }

    private fun requestPermissionIfNeeded() {
        try {
            if (Shizuku.isPreV11()) {
                showStatus("Shizuku v11 or newer is required.")
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) bindService()
            else Shizuku.requestPermission(REQUEST_SHIZUKU)
        } catch (t: Throwable) {
            showStatus("Shizuku unavailable: ${t.message}")
        }
    }

    private fun bindService() {
        if (serviceBound) return
        try {
            serviceBound = true
            Shizuku.bindUserService(serviceArgs, serviceConnection)
        } catch (t: Throwable) {
            serviceBound = false
            showStatus("Could not connect to Shizuku: ${t.message}")
        }
    }

    private fun updateRamUsage() {
        try {
            val values = File("/proc/meminfo").readLines().mapNotNull { line ->
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size >= 2) parts[0].removeSuffix(":") to parts[1].toLongOrNull() else null
            }.toMap()
            val totalKb = values["MemTotal"] ?: return
            val availableKb = values["MemAvailable"] ?: return
            if (totalKb <= 0L) return
            val usedKb = (totalKb - availableKb).coerceAtLeast(0L)
            val usedTenthsPercent = (usedKb * 1000L / totalKb).toInt().coerceIn(0, 1000)
            ramUsageBar.progress = usedTenthsPercent
            ramUsageText.text = String.format(Locale.US,
                "Used: %.2f GB (%.1f%%)   Available: %.2f GB   Total: %.2f GB",
                usedKb / 1048576.0, usedTenthsPercent / 10.0, availableKb / 1048576.0, totalKb / 1048576.0)
        } catch (t: Throwable) {
            ramUsageText.text = "Live RAM unavailable: ${t.message ?: "read failed"}"
        }
    }

    private fun clearPackages() {
        val choice = spinner.selectedItem as? AppChoice ?: run {
            showStatus("Choose a game first.")
            return
        }
        clearButton.isEnabled = false
        showStatus("Scanning packages and stopping eligible apps...")
        worker.execute {
            val result = runCatching { manager.clear(choice.packageName) }
            runOnUiThread {
                clearButton.isEnabled = userService != null
                if (result.isFailure) {
                    showStatus("Clear RAM failed: ${result.exceptionOrNull()?.message}")
                    return@runOnUiThread
                }
                val report = result.getOrThrow()
                val logFile = writeDiagnostics(choice.packageName, report)
                val failures = report.diagnostics.filter {
                    it.category != com.gameboost.clear.FailureCategory.ALREADY_STOPPED
                }
                val categorySummary = failures.groupingBy { it.category }.eachCount()
                    .entries.joinToString { "${it.key}=${it.value}" }
                showStatus(
                    "Scanned: ${report.scannedPackages} | Stopped: ${report.stoppedPackages} | Protected/skipped: ${report.skippedPackages} | Already stopped: ${report.alreadyStoppedPackages} | Failed: ${failures.size} | Complete: ${report.completed}\n${categorySummary}\nLog: ${logFile.absolutePath}"
                )
                // Never launch the game after a partial/aborted cleanup. If it was
                // already running, no launch intent is sent and its package is guarded
                // again inside the Shizuku service.
                if (report.completed && !report.selectedWasRunning) {
                    val intent = packageManager.getLaunchIntentForPackage(choice.packageName)
                    if (intent != null) {
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    } else {
                        showStatus("Cleanup finished, but the selected app has no launch intent. Log: ${logFile.absolutePath}")
                    }
                }
            }
        }
    }

    private fun writeDiagnostics(
        selectedPackage: String,
        report: com.gameboost.clear.ClearRamResult
    ): File {
        val file = File(filesDir, "clear-ram-diagnostics.log")
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val lines = buildString {
            appendLine("=== Clear RAM $timestamp ===")
            appendLine("Selected: $selectedPackage")
            appendLine("Scanned=${report.scannedPackages}, stopped=${report.stoppedPackages}, skipped=${report.skippedPackages}, alreadyStopped=${report.alreadyStoppedPackages}, completed=${report.completed}")
            report.diagnostics.forEach { item ->
                appendLine("[${item.category}] package=${item.packageName}")
                appendLine("COMMAND: ${item.command}")
                appendLine("EXIT: ${item.exitCode}")
                appendLine("OUTPUT: ${item.output}")
                appendLine("ERROR: ${item.error}")
            }
            appendLine()
        }
        file.appendText(lines)
        return file
    }

    private fun showStatus(message: String) {
        if (::status.isInitialized) status.text = message
    }

    companion object { private const val REQUEST_SHIZUKU = 7102 }
}
