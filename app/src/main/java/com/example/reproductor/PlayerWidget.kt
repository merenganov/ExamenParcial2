package com.example.reproductor

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class PlayerWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_player)


            val title = PlayerActivity.currentSongTitle ?: "Song Title"
            val artist = PlayerActivity.currentSongArtist ?: "Artist"
            val imageResId = PlayerActivity.currentSongImage ?: R.drawable.ic_launcher_foreground
            val isPlaying = PlayerActivity.player?.isPlaying == true


            views.setTextViewText(R.id.tvWidgetTitle, title)
            views.setTextViewText(R.id.tvWidgetArtist, artist)
            views.setImageViewResource(R.id.imgWidgetCover, imageResId)


            val playPauseIcon =
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            views.setImageViewResource(R.id.btnWidgetPlayPause, playPauseIcon)


            val openAppIntent = Intent(context, PlayerActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)


            val prevIntent = Intent(context, WidgetActionReceiver::class.java).apply {
                action = "ACTION_PREV"
            }
            val playPauseIntent = Intent(context, WidgetActionReceiver::class.java).apply {
                action = "ACTION_PLAY_PAUSE"
            }
            val stopIntent = Intent(context, WidgetActionReceiver::class.java).apply {
                action = "ACTION_STOP"
            }
            val nextIntent = Intent(context, WidgetActionReceiver::class.java).apply {
                action = "ACTION_NEXT"
            }

            val prevPendingIntent = PendingIntent.getBroadcast(
                context, 1, prevIntent, PendingIntent.FLAG_IMMUTABLE
            )
            val playPausePendingIntent = PendingIntent.getBroadcast(
                context, 2, playPauseIntent, PendingIntent.FLAG_IMMUTABLE
            )
            val stopPendingIntent = PendingIntent.getBroadcast(
                context, 3, stopIntent, PendingIntent.FLAG_IMMUTABLE
            )
            val nextPendingIntent = PendingIntent.getBroadcast(
                context, 4, nextIntent, PendingIntent.FLAG_IMMUTABLE
            )


            views.setOnClickPendingIntent(R.id.btnWidgetPrev, prevPendingIntent)
            views.setOnClickPendingIntent(R.id.btnWidgetPlayPause, playPausePendingIntent)
            views.setOnClickPendingIntent(R.id.btnWidgetStop, stopPendingIntent)
            views.setOnClickPendingIntent(R.id.btnWidgetNext, nextPendingIntent)


            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
