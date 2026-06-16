package com.example.backgroundvideorecorder

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

class VideoRecordingWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE_RECORDING = "com.example.backgroundvideorecorder.TOGGLE_RECORDING"
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        if (intent.action == ACTION_TOGGLE_RECORDING) {
            if (VideoRecordingService.isRecording) {
                val stopIntent = Intent(context, VideoRecordingService::class.java)
                stopIntent.action = VideoRecordingService.ACTION_STOP_RECORDING
                context.startService(stopIntent)
            } else {
                val startIntent = Intent(context, VideoRecordingService::class.java)
                startIntent.action = VideoRecordingService.ACTION_START_RECORDING
                ContextCompat.startForegroundService(context, startIntent)
            }
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, VideoRecordingWidget::class.java)
            )
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_video_recording)
        
        // Create intent to toggle recording
        val intent = Intent(context, VideoRecordingWidget::class.java)
        intent.action = ACTION_TOGGLE_RECORDING
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        views.setOnClickPendingIntent(R.id.widget_button, pendingIntent)
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
