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
import android.text.TextUtils
import android.util.Log
import androidx.core.content.ContextCompat

class NFCTileService : TileService() {
    private val tag: String = "NFCTileService"

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) return

            val adapterState = intent.getIntExtra(NfcAdapter.EXTRA_ADAPTER_STATE, -1)
            updateAdapterState(if (adapterState == -1) readAdapterState() else adapterState)
        }
    }

    // The public snapshot returns an enabled flag. Transition states arrive via broadcasts.
    private fun readAdapterState(): Int? = when (NfcAdapter.getDefaultAdapter(this)?.isEnabled) {
        true -> NfcAdapter.STATE_ON
        false -> NfcAdapter.STATE_OFF
        null -> null
    }

    private fun updateTile(state: Int, subtitleResourceId: Int) {
        val tile = qsTile ?: return
        val subtitle = getText(subtitleResourceId)
        if (tile.state == state && TextUtils.equals(tile.subtitle, subtitle)) return

        tile.state = state
        tile.subtitle = subtitle
        tile.updateTile()
    }

    private fun updateAdapterState(adapterState: Int?) {
        when (adapterState) {
            NfcAdapter.STATE_ON -> updateTile(Tile.STATE_ACTIVE, R.string.nfc_tile_subtitle_active)
            NfcAdapter.STATE_OFF -> updateTile(Tile.STATE_INACTIVE, R.string.nfc_tile_subtitle_inactive)
            NfcAdapter.STATE_TURNING_ON ->
                updateTile(Tile.STATE_UNAVAILABLE, R.string.nfc_tile_subtitle_turning_on)
            NfcAdapter.STATE_TURNING_OFF ->
                updateTile(Tile.STATE_UNAVAILABLE, R.string.nfc_tile_subtitle_turning_off)
            else -> updateTile(Tile.STATE_UNAVAILABLE, R.string.nfc_tile_subtitle_unavailable)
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
        updateAdapterState(readAdapterState())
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
            if (checkSelfPermission(WRITE_SECURE_SETTINGS) != PERMISSION_GRANTED) {
                val intent = Intent(Settings.ACTION_NFC_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
                startActivityAndCollapse(pendingIntent)
                return@unlockAndRun
            }

            val adapter = NfcAdapter.getDefaultAdapter(this) ?: return@unlockAndRun
            try {
                val accepted = if (adapter.isEnabled) adapter.disable() else adapter.enable()
                if (!accepted) Log.w(tag, "NFC adapter declined the toggle request")
            } catch (e: RuntimeException) {
                Log.e(tag, "Failed to request an NFC state change", e)
            }
        }
    }
}
