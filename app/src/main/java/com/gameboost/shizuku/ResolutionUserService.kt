package com.gameboost.shizuku

import android.os.RemoteException
import androidx.annotation.Keep
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/** Shizuku UserService; shell UID when Shizuku is ADB-backed. */
class ResolutionUserService : IResolutionService.Stub() {
    @Volatile private var selectedGamePackage: String? = null

    @Keep
    override fun execute(command: Array<out String>): String {
        if (command.isEmpty()) throw RemoteException("Empty command")

        if (command.size == 2 && command[0] == "protect-game") {
            val pkg = command[1]
            if (!validPackage(pkg)) throw RemoteException("Invalid protected game package")
            selectedGamePackage = pkg
            return "EXIT:0\nSelected game protected: $pkg"
        }

        val isForceStop = command.size == 5 && command[0] == "am" &&
            command[1] == "force-stop" && command[2] == "--user" &&
            command[3] == "0" && validPackage(command[4])

        if (isForceStop) {
            val target = command[4]
            // Enforce protection inside the privileged boundary, not only in UI logic.
            if (target in setOf(
                    "com.tencent.ig",
                    "com.tencent.iglite",
                    "com.pubg.krmobile",
                    "com.vng.pubgmobile",
                    "com.rekoo.pubgm"
                ) ||
                target == selectedGamePackage ||
                target == "com.gameboost" ||
                target == "moe.shizuku.privileged.api" ||
                target == "android" ||
                target == "com.android.systemui" ||
                target.startsWith("com.android.") ||
                target.startsWith("com.oneplus.") ||
                target.startsWith("com.qualcomm.") ||
                target.startsWith("com.qti.") ||
                target in setOf(
                    "com.google.android.gms",
                    "com.google.android.gsf",
                    "com.google.android.permissioncontroller",
                    "com.google.android.ext.services",
                    "com.google.android.ext.shared",
                    "com.google.android.packageinstaller",
                    "com.google.android.webview"
                )
            ) {
                throw RemoteException("Protected package: $target")
            }
        }

        val allowed = when {
            command.size == 2 && command[0] == "wm" &&
                command[1] in setOf("size", "density") -> true
            command.size == 3 && command[0] == "wm" &&
                command[1] == "size" &&
                (command[2] == "reset" || command[2].matches(Regex("\\d+x\\d+"))) -> true
            command.size == 3 && command[0] == "pm" &&
                command[1] == "list" && command[2] == "packages" -> true
            command.size == 4 && command[0] == "pm" &&
                command[1] == "list" && command[2] == "packages" &&
                command[3] == "-s" -> true
            command.size == 2 && command[0] == "pidof" && validPackage(command[1]) -> true
            isForceStop -> true
            command.size == 3 && command[0] == "pm" && command[1] == "trim-caches" &&
                command[2].matches(Regex("[1-9][0-9]{0,2}[KMG]")) -> true
            else -> false
        }
        if (!allowed) throw RemoteException("Command not allowed")

        return try {
            val process = ProcessBuilder(command.toList())
                .redirectErrorStream(true)
                .start()
            val output = ByteArrayOutputStream()
            process.inputStream.use { input -> input.copyTo(output) }
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                throw RemoteException("Command timed out: ${command.joinToString(" ")}")
            }
            "EXIT:${process.exitValue()}\n${output.toString(Charsets.UTF_8.name())}"
        } catch (e: RemoteException) {
            throw e
        } catch (e: Exception) {
            throw RemoteException(e.message ?: "Command execution failed")
        }
    }

    private fun validPackage(value: String): Boolean =
        value.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))

    override fun destroy() { System.exit(0) }
}
