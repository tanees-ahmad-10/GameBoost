package com.gameboost.resolution

import android.content.Context

/** Synchronous commit is intentional: the snapshot must reach disk before wm size is changed. */
class SharedPreferencesSnapshotStore(context: Context) : DisplaySnapshotStore {
    private val preferences = context.getSharedPreferences("display_recovery", Context.MODE_PRIVATE)

    override fun read(): DisplayConfigurationSnapshot? {
        if (!preferences.getBoolean(KEY_PRESENT, false)) return null
        val physicalWidth = preferences.getInt(KEY_PHYSICAL_WIDTH, -1)
        val physicalHeight = preferences.getInt(KEY_PHYSICAL_HEIGHT, -1)
        check(physicalWidth > 0 && physicalHeight > 0) {
            "Saved display snapshot is corrupt; refusing to overwrite recovery data"
        }
        val hasOverride = preferences.getBoolean(KEY_SIZE_OVERRIDE, false)
        val override = if (hasOverride) {
            val width = preferences.getInt(KEY_OVERRIDE_WIDTH, -1)
            val height = preferences.getInt(KEY_OVERRIDE_HEIGHT, -1)
            check(width > 0 && height > 0) {
                "Saved size override is corrupt; refusing to overwrite recovery data"
            }
            DisplaySize(width, height)
        } else null

        return DisplayConfigurationSnapshot(
            physicalSize = DisplaySize(physicalWidth, physicalHeight),
            originalSizeOverride = override,
            physicalDensityDpi = preferences.getInt(KEY_PHYSICAL_DENSITY, -1).takeIf { it > 0 },
            originalDensityOverrideDpi = preferences.getInt(KEY_DENSITY_OVERRIDE, -1).takeIf { it > 0 }
        )
    }

    override fun write(snapshot: DisplayConfigurationSnapshot) {
        val committed = preferences.edit()
            .putBoolean(KEY_PRESENT, true)
            .putInt(KEY_PHYSICAL_WIDTH, snapshot.physicalSize.width)
            .putInt(KEY_PHYSICAL_HEIGHT, snapshot.physicalSize.height)
            .putBoolean(KEY_SIZE_OVERRIDE, snapshot.originalSizeOverride != null)
            .putInt(KEY_OVERRIDE_WIDTH, snapshot.originalSizeOverride?.width ?: -1)
            .putInt(KEY_OVERRIDE_HEIGHT, snapshot.originalSizeOverride?.height ?: -1)
            .putInt(KEY_PHYSICAL_DENSITY, snapshot.physicalDensityDpi ?: -1)
            .putInt(KEY_DENSITY_OVERRIDE, snapshot.originalDensityOverrideDpi ?: -1)
            .commit()
        check(committed) { "Could not persist display recovery snapshot" }
    }

    override fun clear() {
        check(preferences.edit().clear().commit()) { "Could not clear restored display snapshot" }
    }

    private companion object {
        const val KEY_PRESENT = "snapshot_present"
        const val KEY_PHYSICAL_WIDTH = "physical_width"
        const val KEY_PHYSICAL_HEIGHT = "physical_height"
        const val KEY_SIZE_OVERRIDE = "has_size_override"
        const val KEY_OVERRIDE_WIDTH = "override_width"
        const val KEY_OVERRIDE_HEIGHT = "override_height"
        const val KEY_PHYSICAL_DENSITY = "physical_density"
        const val KEY_DENSITY_OVERRIDE = "density_override"
    }
}
