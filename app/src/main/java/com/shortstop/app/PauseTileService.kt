package com.shortstop.app

import android.content.SharedPreferences
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import java.time.LocalDateTime

class PauseTileService : TileService() {
    private val handler = Handler(Looper.getMainLooper())
    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener {
        _, _ -> refresh()
    }
    private var listening = false
    private val tick = Runnable { refresh() }

    override fun onStartListening() {
        super.onStartListening()
        listening = true
        shortStopPreferences.registerOnSharedPreferenceChangeListener(preferenceListener)
        refresh()
    }

    override fun onClick() {
        super.onClick()
        if (LocalStatus.remainingPauseMs(this) > 0 || canPause()) LocalStatus.togglePause(this)
        refresh()
    }

    override fun onStopListening() {
        stopRefreshing()
        super.onStopListening()
    }

    override fun onDestroy() {
        stopRefreshing()
        super.onDestroy()
    }

    private fun stopRefreshing() {
        listening = false
        handler.removeCallbacks(tick)
        shortStopPreferences.unregisterOnSharedPreferenceChangeListener(preferenceListener)
    }

    private fun canPause() = hasAccessibilityAccess() && BlockTarget.entries.any { it.isEnabled(this) }

    private fun refresh() {
        if (!listening) return
        val tile = qsTile ?: return
        val remaining = LocalStatus.remainingPauseMs(this)
        val now = LocalDateTime.now()
        val (status, state) = when {
            remaining > 0 -> R.string.tile_paused to Tile.STATE_INACTIVE
            !canPause() -> R.string.tile_off to Tile.STATE_UNAVAILABLE
            BlockTarget.entries.none { it.isScheduledNow(this, now) } -> R.string.tile_scheduled to Tile.STATE_INACTIVE
            else -> R.string.tile_active to Tile.STATE_ACTIVE
        }
        if (Build.VERSION.SDK_INT >= 29) {
            tile.label = getString(R.string.app_name)
            tile.subtitle = getString(status)
        } else {
            tile.label = getString(R.string.tile_status_label, getString(status))
        }
        tile.contentDescription = getString(R.string.tile_status_label, getString(status))
        tile.state = state
        tile.updateTile()
        handler.removeCallbacks(tick)
        // Update at pause expiry or at the next minute (when schedules can change).
        val toNextMinute = 60_000 - System.currentTimeMillis() % 60_000
        handler.postDelayed(tick, if (remaining > 0) minOf(remaining, toNextMinute) else toNextMinute)
    }
}
