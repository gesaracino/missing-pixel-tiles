package com.gesaracino.missingpixeltiles

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.RemoteViews

open class SoundWidgetProvider protected constructor(private val layoutId: Int) : AppWidgetProvider() {
    constructor() : this(R.layout.sound_widget)

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        val views = RemoteViews(context.packageName, layoutId)
        views.bindAction(context, R.id.sound_widget_silent, AudioManager.RINGER_MODE_SILENT)
        views.bindAction(context, R.id.sound_widget_vibrate, AudioManager.RINGER_MODE_VIBRATE)
        views.bindAction(context, R.id.sound_widget_normal, AudioManager.RINGER_MODE_NORMAL)
        views.bindAction(context, R.id.sound_widget_volume)
        manager.updateAppWidget(widgetIds, views)
    }

    private fun RemoteViews.bindAction(context: Context, buttonId: Int, ringerMode: Int? = null) {
        val intent = Intent(context, SoundWidgetActionActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (ringerMode != null) intent.putExtra(AudioManager.EXTRA_RINGER_MODE, ringerMode)

        val action = PendingIntent.getActivity(context, buttonId, intent, PendingIntent.FLAG_IMMUTABLE)
        setOnClickPendingIntent(buttonId, action)
    }
}

class VerticalSoundWidgetProvider : SoundWidgetProvider(R.layout.sound_widget_vertical)
