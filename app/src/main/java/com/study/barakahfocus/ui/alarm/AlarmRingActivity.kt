package com.study.barakahfocus.ui.alarm

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.study.barakahfocus.R
import com.study.barakahfocus.databinding.ActivityAlarmRingBinding
import com.study.barakahfocus.utils.SoundManager
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class AlarmRingActivity : AppCompatActivity() {
    private lateinit var b: ActivityAlarmRingBinding
    @Inject lateinit var soundManager: SoundManager
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        b = ActivityAlarmRingBinding.inflate(layoutInflater)
        setContentView(b.root)

        val label  = intent.getStringExtra("alarm_label") ?: "Alarm"
        val sound  = intent.getStringExtra("alarm_sound") ?: "alarm_bell"
        val snooze = intent.getIntExtra("snooze_minutes", 5)

        b.tvAlarmLabel.text = label
        b.tvAlarmTime.text  = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        b.ivAlarmIcon.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pulse))

        soundManager.playAlarm(soundManager.getRes(sound))

        b.btnDismiss.setOnClickListener { soundManager.stop(); finish() }
        b.btnSnooze.setOnClickListener {
            soundManager.stop()
            b.tvAlarmLabel.text  = "Snoozed $snooze min"
            b.btnSnooze.isEnabled = false
            handler.postDelayed({ finish() }, 2000)
        }
    }

    override fun onDestroy() { super.onDestroy(); soundManager.stop(); handler.removeCallbacksAndMessages(null) }
}
