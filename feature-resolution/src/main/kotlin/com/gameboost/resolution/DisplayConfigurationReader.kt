package com.gameboost.resolution

class DisplayConfigurationReader(
    private val executor: ShizukuCommandExecutor
) {
    fun read(): DisplayConfiguration {
        val sizeResult = executor.execute(listOf("wm", "size"))
        check(sizeResult.isSuccess) { "wm size failed: ${sizeResult.stderr}" }

        val densityResult = executor.execute(listOf("wm", "density"))
        check(densityResult.isSuccess) { "wm density failed: ${densityResult.stderr}" }

        val sizeText = sizeResult.stdout + "\n" + sizeResult.stderr
        val densityText = densityResult.stdout + "\n" + densityResult.stderr

        val physicalSize = parseSize(sizeText, "Physical size")
            ?: error("Physical display size was not reported by wm size")
        val sizeOverride = parseSize(sizeText, "Override size")
        val physicalDensity = parseDensity(densityText, "Physical density")
        val densityOverride = parseDensity(densityText, "Override density")

        return DisplayConfiguration(
            physicalSize = physicalSize,
            sizeOverride = sizeOverride,
            physicalDensityDpi = physicalDensity,
            densityOverrideDpi = densityOverride
        )
    }

    private fun parseSize(text: String, label: String): DisplaySize? {
        val match = Regex("""(?m)^\s*${Regex.escape(label)}:\s*(\d+)\s*x\s*(\d+)\s*$""")
            .find(text) ?: return null
        return DisplaySize(match.groupValues[1].toInt(), match.groupValues[2].toInt())
    }

    private fun parseDensity(text: String, label: String): Int? {
        val match = Regex("""(?m)^\s*${Regex.escape(label)}:\s*(\d+)\s*$""")
            .find(text) ?: return null
        return match.groupValues[1].toInt()
    }
}
