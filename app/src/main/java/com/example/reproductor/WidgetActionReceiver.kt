package com.example.reproductor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.appwidget.AppWidgetManager
import android.content.ComponentName

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val player = PlayerActivity.player
        val action = intent.action

        when (action) {
            "ACTION_PLAY_PAUSE" -> {
                player?.let { if (it.isPlaying) it.pause() else it.play() }
            }
            "ACTION_NEXT" -> PlayerActivity.instance?.nextSong()
            "ACTION_PREV" -> PlayerActivity.instance?.prevSong()
            "ACTION_STOP" -> {
                player?.stop()
                player?.seekTo(0)
            }
        }


        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, PlayerWidget::class.java))
        for (id in ids) {
            PlayerWidget.updateAppWidget(context, manager, id)
        }
    }
}
