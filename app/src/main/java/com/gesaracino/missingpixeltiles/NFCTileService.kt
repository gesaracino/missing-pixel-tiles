package com.gesaracino.missingpixeltiles

import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.nfc.NfcAdapter
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import androidx.core.content.ContextCompat

class NFCTileService : TileService() {
    private val tag: String = "NFCTileService"
    private val broadcastReceiver: BroadcastReceiver = NFCBroadcastReceiver()

    private inner class NFCBroadcastReceiver : BroadcastReceiver() {
        private val tag: String = "NFCBroadcastReceiver"

        override fun onReceive(context: Context, intent: Intent) {
            Log.d(tag, "onReceive(Context, Intent); Received intent with action: ${intent.action}" )
            if (NfcAdapter.ACTION_ADAPTER_STATE_CHANGED == intent.action) {
                this@NFCTileService.updateTile()
            }
        }
    }

    private fun updateTile(adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(this)) {
        Log.d(tag, "updateTile(NfcAdapter?); Updating tile")
        updateTile(adapter?.isEnabled)
    }

    private fun updateTile(state: Int, subtitleResourceId: Int) {
        Log.d(tag, "updateTile(Int, Int); Updating tile with state: $state, subtitleResourceId: $subtitleResourceId")
        qsTile?.apply {
            this.state = state
            this.subtitle = getText(subtitleResourceId)
            updateTile()
        }
    }

    private fun updateTile(state: Boolean?) {
        Log.d(tag, "updateTile(Boolean?); Updating tile with adapter state: $state")
        when (state) {
            true -> {
                updateTile(Tile.STATE_ACTIVE, R.string.nfc_tile_subtitle_active)
            }
            false -> {
                updateTile(Tile.STATE_INACTIVE, R.string.nfc_tile_subtitle_inactive)
            }
            else -> {
                updateTile(Tile.STATE_UNAVAILABLE, R.string.nfc_tile_subtitle_unavailable)
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        Log.d(tag, "onStartListening(); Registering broadcast receiver")
        ContextCompat.registerReceiver(
            this,
            broadcastReceiver,
            IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
        updateTile()
    }

    override fun onStopListening() {
        Log.d(tag, "onStopListening(); Unregistering broadcast receiver")
        try {
            unregisterReceiver(this.broadcastReceiver)
        } catch (e: IllegalArgumentException) {
            Log.w(tag, "onStopListening(); Failed to unregister broadcast receiver", e)
        }
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            if (checkSelfPermission(WRITE_SECURE_SETTINGS) == PERMISSION_GRANTED) {
                val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(this)
                adapter?.apply {
                    val state: Boolean = isEnabled
                    val methodName = if (state) "disable" else "enable"
                    Log.d(tag, "onClick(); Invoking NfcAdapter::$methodName()")

                    try {
                        val result = NfcAdapter::class.java.getMethod(methodName).invoke(adapter)
                        Log.d(tag, "onClick(); NfcAdapter::$methodName() returned $result")

                        if (result is Boolean && result) {
                            updateTile(!state)
                        }
                    } catch (e: Exception) {
                        Log.e(tag, "onClick(); Failed to invoke NfcAdapter::$methodName()", e)
                    }
                }
            } else {
                Log.d(tag, "onClick(); Opening NFC settings")
                val i = Intent(Settings.ACTION_NFC_SETTINGS)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val pi = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE)
                startActivityAndCollapse(pi)
            }
        }
    }
}