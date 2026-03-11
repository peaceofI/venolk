package com.study.barakahfocus.utils

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.study.barakahfocus.data.repository.AppRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RescheduleAlarmsWorker @AssistedInject constructor(
    @Assisted ctx: Context,
    @Assisted params: WorkerParameters,
    private val repo: AppRepository,
    private val scheduler: AlarmScheduler
) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result = try {
        repo.getEnabledAlarms().forEach {
            scheduler.scheduleAlarm(it.id, it.hour, it.minute, it.label, it.soundResName)
        }
        Result.success()
    } catch (e: Exception) { Result.retry() }
}
