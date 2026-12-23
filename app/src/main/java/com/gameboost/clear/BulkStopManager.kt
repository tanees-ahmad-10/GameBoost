package com.gameboost.clear

import com.gameboost.resolution.ShizukuCommandExecutor

data class ClearRamResult(
    val scannedPackages: Int,
    val stoppedPackages: Int,
    val skippedPackages: Int,
    val failedPackages: List<String>,
    val selectedWasRunning: Boolean
)

/**
 * Stops eligible installed packages through the Shizuku shell service.
 * Core Android, OnePlus, Qualcomm and Shizuku components are intentionally protected.
 */
class BulkStopManager(
    private val executor: ShizukuCommandExecutor,
    private val protectedPackages: Set<String> = DEFAULT_PROTECTED_PACKAGES
) {
    fun clear(selectedPackage: String): ClearRamResult {
        require(selectedPackage.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))) {
            "Invalid selected package name"
        }

        val listed = executor.execute(listOf("pm", "list", "packages"))
        check(listed.exitCode == 0) { "Could not list installed packages: ${listed.stderr}" }

        val packages = listed.stdout.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("package:") }
            .map { it.removePrefix("package:").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .toList()

        val selectedCheck = executor.execute(listOf("pidof", selectedPackage))
        val selectedWasRunning = selectedCheck.exitCode == 0 && selectedCheck.stdout.isNotBlank()
        var stopped = 0
        var skipped = 0
        val failed = mutableListOf<String>()

        for (pkg in packages) {
            if (pkg == selectedPackage || isProtected(pkg)) {
                skipped++
                continue
            }
            val result = runCatching {
                executor.execute(listOf("am", "force-stop", "--user", "0", pkg))
            }.getOrNull()
            if (result != null && result.exitCode == 0) stopped++ else failed += pkg
        }

        return ClearRamResult(
            scannedPackages = packages.size,
            stoppedPackages = stopped,
            skippedPackages = skipped,
            failedPackages = failed,
            selectedWasRunning = selectedWasRunning
        )
    }

    private fun isProtected(pkg: String): Boolean =
        pkg in protectedPackages ||
            pkg == "com.gameboost" ||
            pkg == "moe.shizuku.privileged.api" ||
            pkg.startsWith("com.oneplus.") ||
            pkg.startsWith("com.qualcomm.") ||
            pkg.startsWith("com.qti.")

    companion object {
        val DEFAULT_PROTECTED_PACKAGES = setOf(
            "android",
            "com.android.systemui",
            "com.android.phone",
            "com.android.server.telecom",
            "com.android.providers.telephony",
            "com.android.settings",
            "com.android.shell",
            "com.android.permissioncontroller",
            "com.google.android.permissioncontroller",
            "com.google.android.gms",
            "com.google.android.gsf"
        )
    }
}
