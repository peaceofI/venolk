package com.study.barakahfocus.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.study.barakahfocus.BarakahFocusApp
import com.study.barakahfocus.R
import com.study.barakahfocus.ui.alarm.AlarmRingActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var soundManager: SoundManager

    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            BarakahFocusApp.ACTION_ALARM_RING -> {
                ctx.startActivity(Intent(ctx, AlarmRingActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtras(intent)
                })
            }
            BarakahFocusApp.ACTION_PRAYER_ALARM -> {
                val name = intent.getStringExtra("prayer_name") ?: "Prayer"
                notify(ctx, "🕌 Prayer Time", "It's time for $name", BarakahFocusApp.CHANNEL_PRAYER, name.hashCode())
            }
            BarakahFocusApp.ACTION_TASK_REMINDER -> {
                val title = intent.getStringExtra("task_title") ?: "Task"
                notify(ctx, "📋 Task Due", "\"$title\" is due soon!", BarakahFocusApp.CHANNEL_ROUTINE, title.hashCode())
            }
            BarakahFocusApp.ACTION_FLASHCARD_REMINDER -> {
                notify(ctx, "🃏 Review Time!", "You have flashcards due for review", BarakahFocusApp.CHANNEL_ROUTINE, 9001)
            }
        }
    }

    private fun notify(ctx: Context, title: String, body: String, channel: String, id: Int) {
        val n = NotificationCompat.Builder(ctx, channel)
            .setContentTitle(title).setContentText(body)
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(ctx).notify(id, n) }
    }
}
