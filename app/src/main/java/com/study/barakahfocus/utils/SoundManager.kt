package com.study.barakahfocus.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import androidx.annotation.RawRes
import com.study.barakahfocus.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundManager @Inject constructor(@ApplicationContext private val ctx: Context) {
    private var player: MediaPlayer? = null

    val soundMap = mapOf(
        "alarm_bell"      to R.raw.alarm_bell,
        "alarm_ding"      to R.raw.alarm_ding,
        "alarm_xylophone" to R.raw.alarm_xylophone,
        "alarm_birds"     to R.raw.alarm_birds,
        "alarm_piano"     to R.raw.alarm_piano,
        "alarm_chime"     to R.raw.alarm_chime,
        "nasheed_soft"    to R.raw.nasheed_soft,
        "quran_fatiha"    to R.raw.quran_fatiha,
        "prayer_makkah"   to R.raw.prayer_makkah,
        "prayer_madinah"  to R.raw.prayer_madinah,
        "level_up"        to R.raw.level_up
    )

    val soundLabels = listOf(
        "Bell Chime" to "alarm_chime",
        "Bell"       to "alarm_bell",
        "Ding"       to "alarm_ding",
        "Xylophone"  to "alarm_xylophone",
        "Birds"      to "alarm_birds",
        "Piano"      to "alarm_piano",
        "Nasheed"    to "nasheed_soft",
        "Quran: Fatiha" to "quran_fatiha",
        "Azan: Makkah"  to "prayer_makkah",
        "Azan: Madinah" to "prayer_madinah"
    )

    fun getRes(name: String): Int = soundMap[name] ?: R.raw.alarm_chime

    fun play(@RawRes res: Int) { stop(); runCatching { player = MediaPlayer.create(ctx, res)?.apply { start() } } }
    fun stop() { runCatching { player?.apply { if (isPlaying) stop(); release() } }; player = null }

    fun playAlarm(@RawRes res: Int) {
        stop()
        runCatching {
            player = MediaPlayer.create(ctx, res)?.apply {
                isLooping = true
                setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                start()
            }
        }
    }

    fun playDefaultRingtone() {
        stop()
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                setDataSource(ctx, uri); isLooping = true; prepare(); start()
            }
        }
    }
}
