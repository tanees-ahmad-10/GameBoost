package com.gameboost.resolution

/**
 * Core resolution state machine. The Android app supplies a durable snapshot store
 * and a Shizuku-backed command executor. Only wm size is modified; density is read
 * before and after each change to detect unexpected changes.
 */
class ResolutionScalingManager(
    private val executor: ShizukuCommandExecutor,
    private val store: DisplaySnapshotStore,
    private val reader: DisplayConfigurationReader = DisplayConfigurationReader(executor),
    private val scalePercent: Int = 75
) {
    private val lock = Any()

    init {
        require(scalePercent in 50..100)
    }

    fun currentConfiguration(): DisplayConfiguration = reader.read()

    fun enable(): ResolutionResult = synchronized(lock) {
        try {
            val existingSnapshot = store.read()
            val before = reader.read()

            // Never replace the original snapshot on repeated activation.
            if (existingSnapshot != null) {
                val target = scaledSize(existingSnapshot.physicalSize)
                val current = reader.read()
                if (current.effectiveSize == target &&
                    current.physicalDensityDpi == existingSnapshot.physicalDensityDpi &&
                    current.densityOverrideDpi == existingSnapshot.originalDensityOverrideDpi) {
                    return@synchronized ResolutionResult(
                        ResolutionStatus.ACTIVE, "Resolution scaling active.", current
                    )
                }
                return@synchronized ResolutionResult(
                    ResolutionStatus.RECOVERY_REQUIRED,
                    "An earlier display snapshot exists. Restore it before applying another change.",
                    current
                )
            }

            val snapshot = DisplayConfigurationSnapshot(
                physicalSize = before.physicalSize,
                originalSizeOverride = before.sizeOverride,
                physicalDensityDpi = before.physicalDensityDpi,
                originalDensityOverrideDpi = before.densityOverrideDpi
            )
            store.write(snapshot)

            val target = scaledSize(snapshot.physicalSize)
            val apply = executor.execute(listOf("wm", "size", target.toString()))
            if (!apply.isSuccess) {
                return@synchronized rollbackAfterApplyFailure(snapshot, "Failed to apply resolution: ${apply.stderr}")
            }

            val after = reader.read()
            if (after.effectiveSize != target ||
                after.physicalDensityDpi != snapshot.physicalDensityDpi ||
                after.densityOverrideDpi != snapshot.originalDensityOverrideDpi) {
                return@synchronized rollbackAfterApplyFailure(
                    snapshot, "Display verification failed; original configuration recovery is required."
                )
            }

            ResolutionResult(ResolutionStatus.ACTIVE, "Resolution scaling active.", after)
        } catch (t: Throwable) {
            val recoveryExists = runCatching { store.read() != null }.getOrDefault(true)
            ResolutionResult(
                if (recoveryExists) ResolutionStatus.RECOVERY_REQUIRED else ResolutionStatus.FAILED,
                "Failed to apply resolution: ${t.message}"
            )
        }
    }

    fun disable(): ResolutionResult = synchronized(lock) {
        val snapshot = try {
            store.read()
        } catch (t: Throwable) {
            return@synchronized ResolutionResult(
                ResolutionStatus.RECOVERY_REQUIRED,
                "Saved recovery data cannot be read safely: ${t.message}"
            )
        } ?: return@synchronized ResolutionResult(
            ResolutionStatus.DISABLED, "No saved display configuration; nothing to restore."
        )

        try {
            val command = if (snapshot.originalSizeOverride == null) {
                listOf("wm", "size", "reset")
            } else {
                listOf("wm", "size", snapshot.originalSizeOverride.toString())
            }
            val result = executor.execute(command)
            if (!result.isSuccess) {
                return@synchronized ResolutionResult(
                    ResolutionStatus.RECOVERY_REQUIRED,
                    "Failed to restore original resolution: ${result.stderr}"
                )
            }

            val restored = reader.read()
            val sizeMatches = restored.sizeOverride == snapshot.originalSizeOverride
            val densityMatches =
                restored.physicalDensityDpi == snapshot.physicalDensityDpi &&
                restored.densityOverrideDpi == snapshot.originalDensityOverrideDpi

            if (!sizeMatches || !densityMatches) {
                return@synchronized ResolutionResult(
                    ResolutionStatus.RECOVERY_REQUIRED,
                    "Restoration verification failed. Saved recovery data was retained.",
                    restored
                )
            }

            store.clear()
            ResolutionResult(ResolutionStatus.RESTORED, "Original resolution restored.", restored)
        } catch (t: Throwable) {
            ResolutionResult(
                ResolutionStatus.RECOVERY_REQUIRED,
                "Restore failed; saved recovery data was retained: ${t.message}"
            )
        }
    }

    private fun rollbackAfterApplyFailure(
        snapshot: DisplayConfigurationSnapshot,
        reason: String
    ): ResolutionResult {
        return try {
            val rollback = if (snapshot.originalSizeOverride == null) {
                executor.execute(listOf("wm", "size", "reset"))
            } else {
                executor.execute(listOf("wm", "size", snapshot.originalSizeOverride.toString()))
            }
            if (!rollback.isSuccess) {
                ResolutionResult(
                    ResolutionStatus.RECOVERY_REQUIRED,
                    "$reason Rollback also failed: ${rollback.stderr}"
                )
            } else {
                val restored = reader.read()
                if (restored.sizeOverride == snapshot.originalSizeOverride &&
                    restored.physicalDensityDpi == snapshot.physicalDensityDpi &&
                    restored.densityOverrideDpi == snapshot.originalDensityOverrideDpi) {
                    store.clear()
                    ResolutionResult(ResolutionStatus.FAILED, "$reason Original display configuration was restored.", restored)
                } else {
                    ResolutionResult(
                        ResolutionStatus.RECOVERY_REQUIRED,
                        "$reason Rollback could not be verified; recovery data was retained.",
                        restored
                    )
                }
            }
        } catch (t: Throwable) {
            ResolutionResult(
                ResolutionStatus.RECOVERY_REQUIRED,
                "$reason Rollback failed: ${t.message}"
            )
        }
    }

    private fun scaledSize(native: DisplaySize): DisplaySize {
        fun scale(value: Int): Int {
            val raw = value * scalePercent / 100.0
            return (raw.toInt() / 2) * 2
        }
        return DisplaySize(scale(native.width), scale(native.height))
    }
}
