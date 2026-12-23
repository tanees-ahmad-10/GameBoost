package com.gameboost.clear

import com.gameboost.resolution.CommandResult
import com.gameboost.resolution.ShizukuCommandExecutor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BulkStopManagerTest {
    @Test
    fun selectedGameAndPubgAreNeverForceStopped() {
        val shell = FakeShell(
            packages = listOf("com.tencent.ig", "com.example.game", "com.example.chat"),
            running = setOf("com.tencent.ig", "com.example.game", "com.example.chat")
        )
        val result = BulkStopManager(shell).clear("com.example.game")

        assertFalse(shell.commands.any { it == listOf("am", "force-stop", "--user", "0", "com.tencent.ig") })
        assertFalse(shell.commands.any { it == listOf("am", "force-stop", "--user", "0", "com.example.game") })
        assertTrue(shell.commands.any { it == listOf("am", "force-stop", "--user", "0", "com.example.chat") })
        assertEquals(2, result.skippedPackages)
    }

    @Test
    fun systemPackagesAreSkippedAndAlreadyStoppedIsNotFailure() {
        val shell = FakeShell(
            packages = listOf("com.android.systemui", "com.example.stopped"),
            systemPackages = setOf("com.android.systemui"),
            running = emptySet()
        )
        val result = BulkStopManager(shell).clear("com.example.game")

        assertEquals(1, result.skippedPackages)
        assertEquals(1, result.alreadyStoppedPackages)
        assertTrue(result.failedPackages.isEmpty())
        assertFalse(shell.commands.any { it.firstOrNull() == "am" })
    }

    @Test
    fun capturesPermissionFailureDetails() {
        val shell = FakeShell(
            packages = listOf("com.example.denied"),
            running = setOf("com.example.denied"),
            forceStopFailure = "Permission Denial: not allowed"
        )
        val result = BulkStopManager(shell).clear("com.example.game")
        val failure = result.diagnostics.single()

        assertEquals(FailureCategory.PERMISSION_DENIED, failure.category)
        assertEquals("com.example.denied", failure.packageName)
        assertTrue(failure.command.contains("am force-stop"))
        assertTrue(failure.error.contains("Permission Denial"))
        assertEquals(1, result.failedPackages.size)
    }

    private class FakeShell(
        private val packages: List<String>,
        private val systemPackages: Set<String> = emptySet(),
        private val running: Set<String>,
        private val forceStopFailure: String? = null
    ) : ShizukuCommandExecutor {
        val commands = mutableListOf<List<String>>()

        override fun execute(command: List<String>): CommandResult {
            commands += command
            return when {
                command.firstOrNull() == "protect-game" -> CommandResult(0, "protected")
                command == listOf("pm", "list", "packages") ->
                    CommandResult(0, packages.joinToString("\n", postfix = "\n") { "package:$it" })
                command == listOf("pm", "list", "packages", "-s") ->
                    CommandResult(0, systemPackages.joinToString("\n", postfix = "\n") { "package:$it" })
                command.firstOrNull() == "pidof" -> {
                    val pkg = command[1]
                    if (pkg in running) CommandResult(0, "1234") else CommandResult(1, "")
                }
                command.firstOrNull() == "am" && forceStopFailure != null ->
                    CommandResult(1, "", forceStopFailure)
                command.firstOrNull() == "am" -> CommandResult(0, "")
                else -> CommandResult(1, "", "Unsupported command")
            }
        }
    }
}
