package com.gameboost.tiles

import android.content.Intent
import android.service.quicksettings.TileService
import com.gameboost.GamingMonitorActivity

/** Quick Settings shortcut to the read-only live Gaming Monitor. */
class GamingMonitorTileService : TileService() {
    override fun onClick() {
        super.onClick()
        val intent = Intent(this, GamingMonitorActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivityAndCollapse(intent)
    }
}
