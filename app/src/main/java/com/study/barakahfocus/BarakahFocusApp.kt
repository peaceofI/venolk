package com.study.barakahfocus

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BarakahFocusApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(NotificationManager::class.java)
        listOf(
            NotificationChannel(CHANNEL_TIMER,   "Study Timer",      NotificationManager.IMPORTANCE_LOW),
            NotificationChannel(CHANNEL_PRAYER,  "Prayer Times",     NotificationManager.IMPORTANCE_HIGH),
            NotificationChannel(CHANNEL_ROUTINE, "Routines & Tasks", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_ALARM,   "Alarms",           NotificationManager.IMPORTANCE_MAX)
        ).forEach { nm.createNotificationChannel(it) }
    }

    companion object {
        const val CHANNEL_TIMER   = "ch_timer"
        const val CHANNEL_PRAYER  = "ch_prayer"
        const val CHANNEL_ROUTINE = "ch_routine"
        const val CHANNEL_ALARM   = "ch_alarm"

        const val ACTION_ALARM_RING         = "com.study.barakahfocus.ALARM_RING"
        const val ACTION_PRAYER_ALARM       = "com.study.barakahfocus.PRAYER_ALARM"
        const val ACTION_ROUTINE_ALARM      = "com.study.barakahfocus.ROUTINE_ALARM"
        const val ACTION_TASK_REMINDER      = "com.study.barakahfocus.TASK_REMINDER"
        const val ACTION_FLASHCARD_REMINDER = "com.study.barakahfocus.FLASHCARD_REMINDER"
    }
}
