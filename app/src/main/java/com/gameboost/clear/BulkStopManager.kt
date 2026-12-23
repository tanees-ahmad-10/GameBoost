package com.gameboost.clear

import com.gameboost.resolution.ShizukuCommandExecutor

enum class FailureCategory {
    PERMISSION_DENIED,
    PROTECTED_SYSTEM_PACKAGE,
    PACKAGE_UNAVAILABLE,
    ALREADY_STOPPED,
    COMMAND_EXECUTION_ERROR,
    OTHER
}

data class PackageDiagnostic(
    val packageName: String,
    val command: String,
    val category: FailureCategory,
    val exitCode: Int?,
    val output: String,
    val error: String
)

data class ClearRamResult(
    val scannedPackages: Int,
    val stoppedPackages: Int,
    val skippedPackages: Int,
    val alreadyStoppedPackages: Int,
    val diagnostics: List<PackageDiagnostic>,
    val selectedWasRunning: Boolean,
    val completed: Boolean
) {
    val failedPackages: List<String>
        get() = diagnostics.filter { it.category != FailureCategory.ALREADY_STOPPED }
            .map { it.packageName }
}

class BulkStopManager(
    private val executor: ShizukuCommandExecutor,
    private val protectedPackages: Set<String> = DEFAULT_PROTECTED_PACKAGES
) {
    fun clear(selectedPackage: String): ClearRamResult {
        require(validPackage(selectedPackage)) { "Invalid selected package name" }

        // Register the selected package in the privileged service too. The service
        // independently rejects force-stop commands for this package and PUBG Global.
        val protectResult = executor.execute(listOf("protect-game", selectedPackage))
        check(protectResult.exitCode == 0) {
            "Could not install selected-game protection: ${protectResult.stderr} ${protectResult.stdout}"
        }

        val listed = executor.execute(listOf("pm", "list", "packages"))
        check(listed.exitCode == 0) {
            "Could not list installed packages: ${listed.stderr} ${listed.stdout}"
        }
        val systemListed = executor.execute(listOf("pm", "list", "packages", "-s"))
        check(systemListed.exitCode == 0) {
            "Could not identify system packages safely: ${systemListed.stderr} ${systemListed.stdout}"
        }

        val packages = parsePackages(listed.stdout)
        val systemPackages = parsePackages(systemListed.stdout).toSet()
        val selectedWasRunning = isRunning(selectedPackage)
        var stopped = 0
        var skipped = 0
        var alreadyStopped = 0
        val diagnostics = mutableListOf<PackageDiagnostic>()
        var completed = true

        for (pkg in packages) {
            // Re-check the exact selected identity immediately before any possible
            // force-stop. Also protect PUBG Global even when another game is selected.
            if (pkg == selectedPackage || pkg == PUBG_GLOBAL_PACKAGE ||
                isProtected(pkg) || pkg in systemPackages
            ) {
                skipped++
                continue
            }

            if (pkg == selectedPackage || pkg == PUBG_GLOBAL_PACKAGE) {
                skipped++
                continue
            }

            val command = listOf("am", "force-stop", "--user", "0", pkg)
            val result = try {
                if (selectedWasRunning && !isRunning(selectedPackage)) {
                    completed = false
                    diagnostics += PackageDiagnostic(
                        selectedPackage, "pidof $selectedPackage",
                        FailureCategory.COMMAND_EXECUTION_ERROR, null, "",
                        "Selected game process disappeared during cleanup; remaining operations aborted."
                    )
                    break
                }

                // First avoid unnecessary force-stop calls for packages without a process.
                val processCheck = executor.execute(listOf("pidof", pkg))
                if (processCheck.exitCode != 0 && processCheck.stderr.isNotBlank()) {
                    val category = categorize(processCheck.stderr)
                    diagnostics += PackageDiagnostic(
                        pkg, "pidof $pkg", category, processCheck.exitCode,
                        processCheck.stdout, processCheck.stderr
                    )
                    if (category == FailureCategory.COMMAND_EXECUTION_ERROR) completed = false
                    if (!completed) break
                    continue
                }
                if (processCheck.exitCode != 0 || processCheck.stdout.isBlank()) {
                    alreadyStopped++
                    diagnostics += PackageDiagnostic(
                        pkg, "pidof $pkg", FailureCategory.ALREADY_STOPPED,
                        processCheck.exitCode, processCheck.stdout, processCheck.stderr
                    )
                    continue
                }

                // Re-verify exact package identity immediately before force-stop.
                check(pkg != selectedPackage && pkg != PUBG_GLOBAL_PACKAGE) {
                    "Protected game package rejected"
                }
                executor.execute(command)
            } catch (t: Throwable) {
                completed = false
                diagnostics += PackageDiagnostic(
                    pkg, command.joinToString(" "), FailureCategory.COMMAND_EXECUTION_ERROR,
                    null, "", t.message ?: t.javaClass.simpleName
                )
                break
            }

            if (result.exitCode == 0) {
                stopped++
            } else {
                val category = categorize(result.stderr.ifBlank { result.stdout })
                diagnostics += PackageDiagnostic(
                    pkg, command.joinToString(" "), category,
                    result.exitCode, result.stdout, result.stderr
                )
                if (category == FailureCategory.COMMAND_EXECUTION_ERROR) {
                    completed = false
                    break
                }
            }
        }

        return ClearRamResult(
            scannedPackages = packages.size,
            stoppedPackages = stopped,
            skippedPackages = skipped,
            alreadyStoppedPackages = alreadyStopped,
            diagnostics = diagnostics,
            selectedWasRunning = selectedWasRunning,
            completed = completed
        )
    }

    private fun isRunning(pkg: String): Boolean = try {
        val result = executor.execute(listOf("pidof", pkg))
        result.exitCode == 0 && result.stdout.isNotBlank()
    } catch (_: Throwable) {
        false
    }

    private fun isProtected(pkg: String): Boolean =
        pkg in protectedPackages ||
            pkg == "com.gameboost" ||
            pkg == "moe.shizuku.privileged.api" ||
            pkg == PUBG_GLOBAL_PACKAGE ||
            pkg == "com.tencent.iglite" ||
            pkg == "com.pubg.krmobile" ||
            pkg == "com.vng.pubgmobile" ||
            pkg == "com.rekoo.pubgm" ||
            pkg.startsWith("com.android.") ||
            pkg.startsWith("com.oneplus.") ||
            pkg.startsWith("com.qualcomm.") ||
            pkg.startsWith("com.qti.")

    private fun categorize(message: String): FailureCategory {
        val value = message.lowercase()
        return when {
            "permission denial" in value || "permission denied" in value ||
                "not allowed" in value || "securityexception" in value ->
                FailureCategory.PERMISSION_DENIED
            "unknown package" in value || "package not found" in value ||
                "not installed" in value || "does not exist" in value ->
                FailureCategory.PACKAGE_UNAVAILABLE
            "already stopped" in value || "not running" in value ->
                FailureCategory.ALREADY_STOPPED
            "remoteexception" in value || "binder has died" in value ||
                "shizuku service is not connected" in value ->
                FailureCategory.COMMAND_EXECUTION_ERROR
            else -> FailureCategory.OTHER
        }
    }

    private fun parsePackages(output: String): List<String> =
        output.lineSequence().map { it.trim() }
            .filter { it.startsWith("package:") }
            .map { it.removePrefix("package:").trim() }
            .filter { validPackage(it) }
            .distinct().toList()

    private fun validPackage(value: String): Boolean =
        value.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))

    companion object {
        const val PUBG_GLOBAL_PACKAGE = "com.tencent.ig"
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
            "com.google.android.gsf",
            "com.google.android.ext.services",
            "com.google.android.ext.shared",
            "com.google.android.packageinstaller",
            "com.google.android.webview",
            "com.oneplus.security",
            "com.oneplus.opbackup"
        )
    }
}
