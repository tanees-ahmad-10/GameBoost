package com.gameboost.resolution

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ResolutionScalingManagerTest {
    @Test
    fun applies75PercentAndRestoresNoOverride() {
        val shell = FakeDisplayShell()
        val store = MemorySnapshotStore()
        val manager = ResolutionScalingManager(shell, store)

        val applied = manager.enable()
        assertEquals(ResolutionStatus.ACTIVE, applied.status)
        assertEquals(DisplaySize(810, 1800), shell.current().effectiveSize)
        assertEquals(450, shell.current().physicalDensityDpi)
        assertNull(shell.current().densityOverrideDpi)
        assertNotNull(store.read())

        val restored = manager.disable()
        assertEquals(ResolutionStatus.RESTORED, restored.status)
        assertNull(shell.current().sizeOverride)
        assertNull(store.read())
        assertEquals(0, shell.densityWriteCount)
    }

    @Test
    fun restoresPreviouslyExistingSizeOverride() {
        val shell = FakeDisplayShell(initialOverride = DisplaySize(1000, 2200))
        val store = MemorySnapshotStore()
        val manager = ResolutionScalingManager(shell, store)

        assertEquals(ResolutionStatus.ACTIVE, manager.enable().status)
        assertEquals(DisplaySize(810, 1800), shell.current().effectiveSize)

        assertEquals(ResolutionStatus.RESTORED, manager.disable().status)
        assertEquals(DisplaySize(1000, 2200), shell.current().sizeOverride)
        assertEquals(0, shell.densityWriteCount)
    }

    @Test
    fun repeatedEnableDoesNotReplaceOriginalSnapshot() {
        val shell = FakeDisplayShell(initialOverride = DisplaySize(1000, 2200))
        val store = MemorySnapshotStore()
        val manager = ResolutionScalingManager(shell, store)

        assertEquals(ResolutionStatus.ACTIVE, manager.enable().status)
        val original = store.read()
        assertEquals(ResolutionStatus.ACTIVE, manager.enable().status)
        assertEquals(original, store.read())
    }

    private class MemorySnapshotStore : DisplaySnapshotStore {
        private var snapshot: DisplayConfigurationSnapshot? = null
        override fun read() = snapshot
        override fun write(snapshot: DisplayConfigurationSnapshot) { this.snapshot = snapshot }
        override fun clear() { snapshot = null }
    }

    private class FakeDisplayShell(
        initialOverride: DisplaySize? = null
    ) : ShizukuCommandExecutor {
        private var sizeOverride: DisplaySize? = initialOverride
        var densityWriteCount = 0
            private set

        override fun execute(command: List<String>): CommandResult {
            require(command.firstOrNull() == "wm")
            return when {
                command.size == 2 && command[1] == "size" -> {
                    val override = sizeOverride?.let { "\nOverride size: $it" } ?: ""
                    CommandResult(0, "Physical size: 1080x2400$override")
                }
                command.size == 2 && command[1] == "density" -> {
                    CommandResult(0, "Physical density: 450")
                }
                command.size == 3 && command[1] == "size" && command[2] == "reset" -> {
                    sizeOverride = null
                    CommandResult(0, "")
                }
                command.size == 3 && command[1] == "size" -> {
                    val parts = command[2].split("x")
                    sizeOverride = DisplaySize(parts[0].toInt(), parts[1].toInt())
                    CommandResult(0, "")
                }
                command.size == 3 && command[1] == "density" -> {
                    densityWriteCount++
                    CommandResult(0, "")
                }
                else -> CommandResult(1, "", "Unsupported test command")
            }
        }

        fun current(): DisplayConfiguration = DisplayConfiguration(
            physicalSize = DisplaySize(1080, 2400),
            sizeOverride = sizeOverride,
            physicalDensityDpi = 450,
            densityOverrideDpi = null
        )
    }
}
