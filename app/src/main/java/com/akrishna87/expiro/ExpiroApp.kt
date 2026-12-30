package com.akrishna87.expiro

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import com.akrishna87.expiro.data.AppDatabase
import com.akrishna87.expiro.data.SettingsStore
import com.akrishna87.expiro.work.Notifications
import com.akrishna87.expiro.work.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ExpiroApp : Application() {
    val db by lazy { AppDatabase.create(this) }
    val settings by lazy { SettingsStore(this) }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        CoroutineScope(Dispatchers.Default).launch {
            // KEEP: this also runs when WorkManager starts the app for the daily check, which must not be moved.
            ReminderScheduler.schedule(
                this@ExpiroApp, settings.reminderTime.first(), ExistingPeriodicWorkPolicy.KEEP,
            )
        }
    }
}
