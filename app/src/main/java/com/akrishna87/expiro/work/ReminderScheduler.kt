package com.akrishna87.expiro.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val DAILY = "expiro_daily_check"
    private const val NOW = "expiro_check_now"

    /**
     * Makes the next daily check run at [time]. Later runs repeat 24 h after the previous one, so
     * [ExpiryCheckWorker] calls this again on every run to stay on the chosen time.
     */
    fun schedule(
        context: Context,
        time: LocalTime,
        policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.UPDATE,
    ) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(time)
        if (!next.isAfter(now)) next = next.plusDays(1)

        val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(1, TimeUnit.DAYS)
            .setNextScheduleTimeOverride(next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(DAILY, policy, request)
    }

    /** Immediate check, e.g. after adding an item or changing the reminder setting. */
    fun checkNow(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            NOW, ExistingWorkPolicy.REPLACE, OneTimeWorkRequestBuilder<ExpiryCheckWorker>().build(),
        )
    }
}
