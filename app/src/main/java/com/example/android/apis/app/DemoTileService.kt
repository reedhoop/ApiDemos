/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.apis.app

import android.content.ComponentName
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.android.apis.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A working Quick Settings Tile Service that demonstrates the TileService API.
 *
 * This tile acts as a "Smart Light" toggle - when tapped, it switches between
 * STATE_ACTIVE (light on) and STATE_INACTIVE (light off).
 *
 * Key APIs demonstrated:
 * - [TileService] lifecycle methods
 * - [Tile] state management (STATE_ACTIVE, STATE_INACTIVE)
 * - Updating tile icon, label, and state via [qsTile]
 * - Communication with Activity via [TileEventLogger] singleton
 *
 * Manifest requirements:
 * - Must declare BIND_QUICK_SETTINGS_TILE permission
 * - Must have QS_TILE intent-filter
 * - Must set android:icon and android:label
 */
class DemoTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        TileEventLogger.log("onTileAdded: Tile was added by user")
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        TileEventLogger.log("onTileRemoved: Tile was removed by user")
    }

    override fun onStartListening() {
        super.onStartListening()
        TileEventLogger.log("onStartListening: Tile became visible")
        updateTile()
    }

    override fun onStopListening() {
        super.onStopListening()
        TileEventLogger.log("onStopListening: Tile went off screen")
    }

    override fun onClick() {
        super.onClick()
        TileEventLogger.log("onClick: User tapped the tile")

        // Toggle the state
        val isCurrentlyActive = TileEventLogger.isTileActive
        TileEventLogger.isTileActive = !isCurrentlyActive
        TileEventLogger.log(
            if (!isCurrentlyActive) "State changed: INACTIVE → ACTIVE" else "State changed: ACTIVE → INACTIVE"
        )
        updateTile()
    }

    override fun onDestroy() {
        super.onDestroy()
        TileEventLogger.log("onDestroy: Service is being destroyed")
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val isActive = TileEventLogger.isTileActive

        if (isActive) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = getString(R.string.app_tile_smart_light_on)
            tile.icon = Icon.createWithResource(this, R.drawable.ic_qs_demo_tile)
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = getString(R.string.app_tile_smart_light_off)
            tile.icon = Icon.createWithResource(this, R.drawable.ic_qs_demo_tile)
        }
        tile.updateTile()
    }

    companion object {
        /**
         * Request that this tile service's tile enter the listening state.
         * Useful for updating the tile's appearance from the Activity.
         */
        fun requestListening(context: android.content.Context) {
            requestListeningState(
                context,
                ComponentName(context, DemoTileService::class.java)
            )
        }
    }
}

/**
 * Shared singleton to communicate tile events between [DemoTileService]
 * and [QuickSettingsTileDemo] Activity.
 */
object TileEventLogger {

    /** Whether the tile is currently in the ACTIVE state. */
    var isTileActive: Boolean = false

    /** List of timestamped event log entries. */
    private val _events = mutableListOf<TileEvent>()
    val events: List<TileEvent> get() = _events.toList()

    /** Maximum number of events to keep. */
    private const val MAX_EVENTS = 50

    /** Log a tile lifecycle event with the current timestamp. */
    fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        synchronized(_events) {
            _events.add(0, TileEvent(timestamp, message))
            if (_events.size > MAX_EVENTS) {
                _events.removeAt(_events.size - 1)
            }
        }
    }

    /** Clear all logged events. */
    fun clear() {
        synchronized(_events) {
            _events.clear()
        }
    }
}

/**
 * A single tile event entry with timestamp and message.
 */
data class TileEvent(
    val timestamp: String,
    val message: String
)
