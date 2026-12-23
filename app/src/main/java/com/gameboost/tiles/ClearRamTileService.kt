package com.gameboost.tiles

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.gameboost.ClearRamActivity

/**
 * Opens the existing Clear RAM screen. Cleanup remains user-confirmed there,
 * because the selected game is currently held by that screen and must be protected.
 */
class ClearRamTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            label = "Clear RAM"
            subtitle = "Open cleanup"
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, ClearRamActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivityAndCollapse(intent)
    }
}
