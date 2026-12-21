package com.gesaracino.missingpixeltiles

import android.app.Activity
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast

class SoundWidgetActionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val audioManager = getSystemService(AudioManager::class.java)
            when (val mode = intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, -1)) {
                AudioManager.RINGER_MODE_SILENT,
                AudioManager.RINGER_MODE_VIBRATE,
                AudioManager.RINGER_MODE_NORMAL ->
                    setRingerMode(audioManager, mode)
                else -> audioManager.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            }
        } finally {
            finish()
        }
    }

    private fun setRingerMode(audioManager: AudioManager, mode: Int) {
        val notificationManager = getSystemService(NotificationManager::class.java)
        val selectingSilent = mode == AudioManager.RINGER_MODE_SILENT
        if (selectingSilent && !notificationManager.isNotificationPolicyAccessGranted) {
            requestNotificationPolicyAccess()
            return
        }

        val startingMode = audioManager.ringerMode
        val needsNormalFirst = selectingSilent && when (startingMode) {
            // Android can preserve vibration when an app requests Silent directly from Vibrate.
            AudioManager.RINGER_MODE_VIBRATE -> true
            AudioManager.RINGER_MODE_SILENT ->
                notificationManager.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL
            else -> false
        }

        val blockedByPolicy = try {
            if (needsNormalFirst) audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            if (!needsNormalFirst || audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                audioManager.ringerMode = mode
                if (audioManager.ringerMode == mode) return
            }
            false
        } catch (_: SecurityException) {
            !notificationManager.isNotificationPolicyAccessGranted
        }

        if (needsNormalFirst && audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
            try {
                audioManager.ringerMode = startingMode
            } catch (exception: SecurityException) {
                Log.w("SoundWidgetAction", "Couldn’t restore the previous ringer mode", exception)
            }
        }
        if (blockedByPolicy) {
            requestNotificationPolicyAccess()
        } else {
            Toast.makeText(this, R.string.sound_widget_mode_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestNotificationPolicyAccess() {
        val message = try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            R.string.sound_widget_dnd_access
        } catch (_: ActivityNotFoundException) {
            R.string.sound_widget_mode_failed
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
