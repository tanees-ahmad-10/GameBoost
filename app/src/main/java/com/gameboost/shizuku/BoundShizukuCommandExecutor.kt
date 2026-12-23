package com.gameboost.shizuku

import com.gameboost.resolution.CommandResult
import com.gameboost.resolution.ShizukuCommandExecutor

/** Adapter for the AIDL UserService. */
class BoundShizukuCommandExecutor(
    private val serviceProvider: () -> IResolutionService?
) : ShizukuCommandExecutor {
    override fun execute(command: List<String>): CommandResult {
        val service = serviceProvider() ?: error("Shizuku service is not connected")
        val response = service.execute(command.toTypedArray())
        val firstLine = response.substringBefore('\n')
        val exitCode = firstLine.removePrefix("EXIT:").toIntOrNull()
            ?: error("Unexpected Shizuku command response: $response")
        val output = response.substringAfter('\n', "")
        return CommandResult(exitCode, output, if (exitCode == 0) "" else output)
    }
}
