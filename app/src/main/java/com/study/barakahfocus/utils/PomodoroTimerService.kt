package com.study.barakahfocus.utils

import android.app.*
import android.content.Intent
import android.os.*
import androidx.core.app.NotificationCompat
import com.study.barakahfocus.BarakahFocusApp
import com.study.barakahfocus.R
import com.study.barakahfocus.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@AndroidEntryPoint
class PomodoroTimerService : Service() {
    @Inject lateinit var soundManager: SoundManager

    inner class TimerBinder : Binder() { fun get() = this@PomodoroTimerService }
    private val binder = TimerBinder()

    private var cdTimer: CountDownTimer? = null
    private val _remaining  = MutableStateFlow(DEFAULT_FOCUS_MS)
    private val _running    = MutableStateFlow(false)
    private val _type       = MutableStateFlow(FOCUS)
    private val _sessionNum = MutableStateFlow(1)
    private val _completed  = MutableStateFlow(false)

    val remaining:   StateFlow<Long>    = _remaining
    val running:     StateFlow<Boolean> = _running
    val sessionType: StateFlow<String>  = _type
    val sessionNum:  StateFlow<Int>     = _sessionNum
    val completed:   StateFlow<Boolean> = _completed

    var totalMs   = DEFAULT_FOCUS_MS
    var leftMs    = DEFAULT_FOCUS_MS
    var soundRes  = R.raw.alarm_chime

    companion object {
        const val FOCUS        = "FOCUS"
        const val SHORT_BREAK  = "SHORT_BREAK"
        const val LONG_BREAK   = "LONG_BREAK"
        val DEFAULT_FOCUS_MS   = 25 * 60 * 1000L
        val DEFAULT_SHORT_MS   = 5  * 60 * 1000L
        val DEFAULT_LONG_MS    = 15 * 60 * 1000L
        const val NOTIF_ID     = 1001
    }

    override fun onBind(i: Intent?): IBinder = binder
    override fun onCreate() { super.onCreate(); startForeground(NOTIF_ID, buildNotif("Ready 🎯")) }

    fun start(ms: Long) { cdTimer?.cancel(); totalMs = ms; leftMs = ms; _running.value = true; _completed.value = false; tick() }
    fun pause()  { cdTimer?.cancel(); _running.value = false }
    fun resume() { if (leftMs > 0 && !_running.value) { _running.value = true; tick() } }
    fun reset()  { cdTimer?.cancel(); leftMs = totalMs; _remaining.value = totalMs; _running.value = false }
    fun skip()   { cdTimer?.cancel(); finish() }

    private fun tick() {
        cdTimer = object : CountDownTimer(leftMs, 500) {
            override fun onTick(ms: Long) { leftMs = ms; _remaining.value = ms; updateNotif(fmt(ms)) }
            override fun onFinish() = finish()
        }.start()
    }

    private fun finish() {
        _running.value = false; _remaining.value = 0; _completed.value = true
        // Vibrate
        (getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            ?.vibrate(VibrationEffect.createWaveform(longArrayOf(0,300,150,300,150,300), -1))
        soundManager.play(soundRes)
        // Auto-advance
        val n = _sessionNum.value
        _type.value = when (_type.value) {
            FOCUS -> if (n % 4 == 0) LONG_BREAK else SHORT_BREAK
            else  -> FOCUS.also { _sessionNum.value = n + 1 }
        }
        updateNotif("Session done! 🎉")
    }

    private fun fmt(ms: Long) = "%02d:%02d".format(ms / 60000, (ms % 60000) / 1000)

    private fun buildNotif(text: String): Notification {
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, BarakahFocusApp.CHANNEL_TIMER)
            .setContentTitle("BarakahFocus").setContentText(text)
            .setSmallIcon(R.drawable.ic_timer).setContentIntent(pi).setOngoing(true).build()
    }

    private fun updateNotif(text: String) {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, buildNotif(text))
    }
}
