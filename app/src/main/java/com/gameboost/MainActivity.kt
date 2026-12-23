package com.gameboost

import android.app.Activity
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import com.gameboost.resolution.DisplayConfigurationReader
import com.gameboost.resolution.ResolutionScalingManager
import com.gameboost.resolution.ResolutionStatus
import com.gameboost.resolution.SharedPreferencesSnapshotStore
import com.gameboost.shizuku.BoundShizukuCommandExecutor
import com.gameboost.shizuku.IResolutionService
import com.gameboost.shizuku.ResolutionUserService
import rikka.shizuku.Shizuku
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private var userService: IResolutionService? = null
    private var serviceBound = false
    private var operationRunning = false

    private lateinit var statusText: TextView
    private lateinit var originalText: TextView
    private lateinit var currentText: TextView
    private lateinit var shizukuText: TextView
    private lateinit var enableSwitch: Switch
    private lateinit var restoreButton: Button

    private val store by lazy { SharedPreferencesSnapshotStore(this) }
    private val executor by lazy { BoundShizukuCommandExecutor { userService } }
    private val manager by lazy { ResolutionScalingManager(executor, store) }

    private val requestPermissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_SHIZUKU && grantResult == PackageManager.PERMISSION_GRANTED) {
                bindResolutionService()
            } else if (requestCode == REQUEST_SHIZUKU) {
                showStatus("Shizuku permission denied.")
            }
        }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread { updateShizukuStatus(); requestShizukuPermissionIfNeeded() }
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        runOnUiThread {
            userService = null
            serviceBound = false
            shizukuText.text = "Shizuku disconnected. Recovery snapshot is preserved."
            showStatus("Shizuku disconnected. Reconnect Shizuku, then restore the original display.")
            setControlsEnabled(false)
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            userService = IResolutionService.Stub.asInterface(binder)
            runOnUiThread {
                shizukuText.text = "Shizuku service connected (UID ${runCatching { Shizuku.getUid() }.getOrNull() ?: "unknown"})."
                setControlsEnabled(true)
                refreshDisplay()
            }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            userService = null
            serviceBound = false
            runOnUiThread {
                shizukuText.text = "Shizuku service disconnected."
                setControlsEnabled(false)
                if (hasRecoverySnapshot()) showStatus("Recovery required: saved original display configuration is retained.")
            }
        }
    }

    private val serviceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(packageName, ResolutionUserService::class.java.name)
        ).daemon(false)
            .processNameSuffix("resolution")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(requestPermissionListener)
        updateShizukuStatus()
        requestShizukuPermissionIfNeeded()
        if (hasRecoverySnapshot()) {
            showStatus("Recovery snapshot found. Restore the original display if scaling was interrupted.")
            enableSwitch.isChecked = true
        } else if (runCatching { store.read() }.isFailure) {
            showStatus("Recovery data is unreadable. Display changes are blocked to protect the saved state.")
        }
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(requestPermissionListener)
        if (serviceBound) {
            runCatching { Shizuku.unbindUserService(serviceArgs, serviceConnection, true) }
        }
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
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 24)
        }
        fun text(value: String, size: Float = 16f, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = value
                textSize = size
                setTextColor(0xFFF2F2F2.toInt())
                if (bold) typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 12, 0, 12)
            }

        content.addView(text("GameBoost", 28f, true))
        val clearRamButton = Button(this).apply {
            text = "Open Clear RAM"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, ClearRamActivity::class.java)) }
        }
        content.addView(clearRamButton)
        val memoryCacheButton = Button(this).apply {
            text = "RAM & Cache Manager"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, MemoryCacheActivity::class.java)) }
        }
        content.addView(memoryCacheButton)
        val monitorButton = Button(this).apply {
            text = "Open Gaming Monitor"
            setOnClickListener {
                startActivity(android.content.Intent(this@MainActivity, GamingMonitorActivity::class.java))
            }
        }
        content.addView(monitorButton)
        val autoModeButton = Button(this).apply {
            text = "Automatic Game Mode"
            setOnClickListener { startActivity(android.content.Intent(this@MainActivity, AutomaticGameModeActivity::class.java)) }
        }
        content.addView(autoModeButton)
        content.addView(text("Resolution Scaling", 20f, true))
        content.addView(text("Optional logical display-size scaling. This does not guarantee a 75% PUBG 3D render resolution."))
        shizukuText = text("Checking Shizuku...")
        content.addView(shizukuText)

        enableSwitch = Switch(this).apply {
            text = "Enable Resolution Scaling (75%)"
            setTextColor(0xFFF2F2F2.toInt())
            textSize = 16f
            setPadding(0, 18, 0, 18)
            isEnabled = false
            setOnCheckedChangeListener { _, checked ->
                if (!operationRunning && userService != null) runOperation(checked)
            }
        }
        content.addView(enableSwitch)

        originalText = text("Original Resolution: detecting...")
        currentText = text("Current Resolution: detecting...")
        content.addView(originalText)
        content.addView(currentText)

        restoreButton = Button(this).apply {
            text = "Restore Original Display"
            isEnabled = false
            setOnClickListener {
                enableSwitch.isChecked = false
                if (!operationRunning) runOperation(false)
            }
        }
        content.addView(restoreButton)

        statusText = text("Ready.")
        content.addView(statusText)
        content.addView(text("Density, font scale, refresh rate and accessibility settings are not intentionally modified."))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(root)
    }

    private fun requestShizukuPermissionIfNeeded() {
        try {
            if (Shizuku.isPreV11()) {
                showStatus("Shizuku v11 or newer is required.")
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                bindResolutionService()
            } else {
                Shizuku.requestPermission(REQUEST_SHIZUKU)
            }
        } catch (t: Throwable) {
            showStatus("Shizuku unavailable: ${t.message}")
        }
    }

    private fun bindResolutionService() {
        try {
            if (Shizuku.getVersion() < 11) {
                showStatus("Shizuku UserService API v11 or newer is required.")
                return
            }
            if (!serviceBound) {
                serviceBound = true
                Shizuku.bindUserService(serviceArgs, serviceConnection)
            }
        } catch (t: Throwable) {
            serviceBound = false
            showStatus("Could not connect to Shizuku: ${t.message}")
        }
    }

    private fun updateShizukuStatus() {
        shizukuText.text = if (runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)) {
            "Shizuku permission granted; connecting..."
        } else {
            "Shizuku permission required."
        }
    }

    private fun refreshDisplay() {
        if (userService == null) return
        worker.execute {
            try {
                val config = DisplayConfigurationReader(executor).read()
                runOnUiThread {
                    val saved = runCatching { store.read() }.getOrNull()
                    val original = saved?.originalSizeOverride ?: saved?.physicalSize ?: config.sizeOverride ?: config.physicalSize
                    originalText.text = "Original Resolution: $original"
                    currentText.text = "Current Resolution: ${config.effectiveSize} | Density override: ${config.densityOverrideDpi ?: "none"}"
                    restoreButton.isEnabled = saved != null && !operationRunning
                    if (saved == null) enableSwitch.isChecked = false
                }
            } catch (t: Throwable) {
                runOnUiThread { showStatus("Display query failed: ${t.message}") }
            }
        }
    }

    private fun runOperation(enable: Boolean) {
        if (operationRunning) return
        operationRunning = true
        setControlsEnabled(false)
        showStatus(if (enable) "Applying resolution..." else "Restoring original resolution...")
        worker.execute {
            val result = runCatching { if (enable) manager.enable() else manager.disable() }
            runOnUiThread {
                operationRunning = false
                if (result.isSuccess) {
                    val value = result.getOrThrow()
                    showStatus(value.message)
                    enableSwitch.isChecked = value.status == ResolutionStatus.ACTIVE
                } else {
                    showStatus("Failed to ${if (enable) "apply" else "restore"}: ${result.exceptionOrNull()?.message}")
                    enableSwitch.isChecked = hasRecoverySnapshot()
                }
                setControlsEnabled(userService != null)
                refreshDisplay()
            }
        }
    }

    private fun setControlsEnabled(enabled: Boolean) {
        enableSwitch.isEnabled = enabled && !operationRunning
        restoreButton.isEnabled = enabled && !operationRunning && hasRecoverySnapshot()
    }

    private fun hasRecoverySnapshot(): Boolean =
        runCatching { store.read() != null }.getOrDefault(true)

    private fun showStatus(message: String) {
        if (::statusText.isInitialized) statusText.text = message
    }

    companion object {
        private const val REQUEST_SHIZUKU = 7101
    }
}
