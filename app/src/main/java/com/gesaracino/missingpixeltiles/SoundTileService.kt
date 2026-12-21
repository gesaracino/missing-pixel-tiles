package com.gesaracino.missingpixeltiles

import android.app.Dialog
import android.content.DialogInterface
import android.media.AudioManager
import android.media.AudioManager.ADJUST_SAME
import android.media.AudioManager.FLAG_SHOW_UI
import android.service.quicksettings.TileService
import android.util.Log
import android.view.Window.FEATURE_NO_TITLE
import android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND

class SoundTileService : TileService() {
    private val tag: String = "SoundTileService"

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            Log.d(tag, "onClick(): Opening sound settings")
            getSystemService(AudioManager::class.java).adjustVolume(ADJUST_SAME, FLAG_SHOW_UI)
            // Showing the dialog asks SystemUI to collapse Quick Settings.
            Dialog(this).apply {
                requestWindowFeature(FEATURE_NO_TITLE)
                window?.apply {
                    clearFlags(FLAG_DIM_BEHIND)
                    setBackgroundDrawableResource(android.R.color.transparent)
                }
                setOnShowListener(DialogInterface::dismiss)
            }.runCatching(::showDialog)
        }
    }
}
