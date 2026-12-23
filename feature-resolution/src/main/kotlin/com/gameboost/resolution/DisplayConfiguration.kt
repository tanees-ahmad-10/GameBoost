package com.gameboost.resolution

data class DisplaySize(val width: Int, val height: Int) {
    init {
        require(width > 0 && height > 0)
    }

    override fun toString(): String = "${width}x${height}"
}

data class DisplayConfiguration(
    val physicalSize: DisplaySize,
    val sizeOverride: DisplaySize?,
    val physicalDensityDpi: Int?,
    val densityOverrideDpi: Int?
) {
    val effectiveSize: DisplaySize get() = sizeOverride ?: physicalSize
}

data class DisplayConfigurationSnapshot(
    val physicalSize: DisplaySize,
    val originalSizeOverride: DisplaySize?,
    val physicalDensityDpi: Int?,
    val originalDensityOverrideDpi: Int?
)

data class CommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String = ""
) {
    val isSuccess: Boolean get() = exitCode == 0
}

interface ShizukuCommandExecutor {
    /** Runs one allow-listed command and returns its exit code and output. */
    fun execute(command: List<String>): CommandResult
}

interface DisplaySnapshotStore {
    fun read(): DisplayConfigurationSnapshot?
    /** Must durably persist before returning. */
    fun write(snapshot: DisplayConfigurationSnapshot)
    fun clear()
}

enum class ResolutionStatus {
    DISABLED,
    APPLYING,
    ACTIVE,
    RESTORING,
    RESTORED,
    RECOVERY_REQUIRED,
    FAILED
}

data class ResolutionResult(
    val status: ResolutionStatus,
    val message: String,
    val configuration: DisplayConfiguration? = null
)
