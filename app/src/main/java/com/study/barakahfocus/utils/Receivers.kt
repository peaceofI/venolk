package com.study.barakahfocus.utils

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.study.barakahfocus.BarakahFocusApp
import com.study.barakahfocus.R

// =================== ALARM RECEIVER ===================
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.study.barakahfocus.PRAYER_ALARM" -> {
                val prayerName = intent.getStringExtra("prayer_name") ?: "Prayer"
                showNotification(context, "🕌 Prayer Time", "It's time for $prayerName",
                    BarakahFocusApp.CHANNEL_PRAYER, 2000)
            }
            "com.study.barakahfocus.ROUTINE_ALARM" -> {
                val routineName = intent.getStringExtra("routine_name") ?: "Routine"
                showNotification(context, "⏰ Routine Reminder", "Time for: $routineName",
                    BarakahFocusApp.CHANNEL_ROUTINE, 3000)
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String,
                                  channel: String, notifId: Int) {
        val notification = NotificationCompat.Builder(context, channel)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }
}

// =================== FOCUS MODE ACCESSIBILITY SERVICE ===================
class FocusModeAccessibilityService : AccessibilityService() {

    companion object {
        var isFocusModeActive = false
        var blockedApps = mutableSetOf<String>()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isFocusModeActive) return
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName in blockedApps) {
            // Show blocking overlay by launching our app's focus screen
            val intent = Intent(this, com.study.barakahfocus.ui.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("show_focus_block", true)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
