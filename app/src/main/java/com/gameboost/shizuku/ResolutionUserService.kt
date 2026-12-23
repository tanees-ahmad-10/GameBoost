package com.gameboost.shizuku

import android.os.RemoteException
import androidx.annotation.Keep
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/** Shizuku UserService; shell UID when Shizuku is ADB-backed. */
class ResolutionUserService : IResolutionService.Stub() {
    @Keep
    override fun execute(command: Array<out String>): String {
        if (command.isEmpty()) throw RemoteException("Empty command")
        val allowed = when {
            command.size == 2 && command[0] == "wm" &&
                command[1] in setOf("size", "density") -> true
            command.size == 3 && command[0] == "wm" &&
                command[1] == "size" &&
                (command[2] == "reset" || command[2].matches(Regex("\\d+x\\d+"))) -> true
            command.size == 3 && command[0] == "pm" && command[1] == "list" && command[2] == "packages" -> true
            command.size == 2 && command[0] == "pidof" &&
                command[1].matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) -> true
            command.size == 5 && command[0] == "am" &&
                command[1] == "force-stop" && command[2] == "--user" &&
                command[3] == "0" &&
                command[4].matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) -> true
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
                throw RemoteException("Command timed out")
            }
            "EXIT:${process.exitValue()}\n${output.toString(Charsets.UTF_8.name())}"
        } catch (e: RemoteException) {
            throw e
        } catch (e: Exception) {
            throw RemoteException(e.message ?: "Command execution failed")
        }
    }

    override fun destroy() { System.exit(0) }
}
