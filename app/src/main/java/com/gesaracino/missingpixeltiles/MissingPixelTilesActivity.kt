package com.gesaracino.missingpixeltiles

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.net.toUri


class MissingPixelTilesActivity : ComponentActivity() {
    private val tag: String = "MissingPixelTilesActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val componentName : ComponentName? = intent.extras?.get(Intent.EXTRA_COMPONENT_NAME) as? ComponentName
        Log.d(tag, "onCreate(): Component name: ${componentName?.className}")

        val i : Intent = Intent()
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        when (componentName?.className) {
            NFCTileService::class.qualifiedName -> {
                i.setAction(Settings.ACTION_NFC_SETTINGS)
            }
            SoundTileService::class.qualifiedName -> {
                i.setAction(Settings.Panel.ACTION_VOLUME)
            }
            else -> {
                i.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                i.addCategory(Intent.CATEGORY_DEFAULT)
                i.setData("package:$packageName".toUri())
            }
        }

        startActivity(i)
        finish()
    }
}