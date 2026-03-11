package com.study.barakahfocus.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.study.barakahfocus.BarakahFocusApp
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(id: Long, hour: Int, minute: Int, label: String, sound: String) {
        val intent = Intent(ctx, AlarmReceiver::class.java).apply {
            action = BarakahFocusApp.ACTION_ALARM_RING
            putExtra("alarm_id", id); putExtra("alarm_label", label); putExtra("alarm_sound", sound)
        }
        val pi = pi(id.toInt(), intent)
        am.setAlarmClock(AlarmManager.AlarmClockInfo(nextMs(hour, minute), pi), pi)
    }

    fun cancel(id: Int) {
        val pi = PendingIntent.getBroadcast(ctx, id, Intent(ctx, AlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        pi?.let { am.cancel(it) }
    }

    private fun pi(code: Int, intent: Intent) = PendingIntent.getBroadcast(
        ctx, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun nextMs(h: Int, m: Int) = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
}
