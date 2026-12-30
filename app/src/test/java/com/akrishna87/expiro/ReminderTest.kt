package com.akrishna87.expiro

import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.akrishna87.expiro.data.Item
import com.akrishna87.expiro.work.ExpiryCheckWorker
import com.akrishna87.expiro.work.ReminderScheduler
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReminderTest {
    private val app: ExpiroApp = ApplicationProvider.getApplicationContext()
    private val notifications = shadowOf(app.getSystemService(NotificationManager::class.java))

    @Before fun setUp() = WorkManagerTestInitHelper.initializeTestWorkManager(app)

    private fun check() = runBlocking {
        val result = TestListenableWorkerBuilder<ExpiryCheckWorker>(app).build().doWork()
        assertEquals(ListenableWorker.Result.success(), result)
    }

    private fun nextRun(): LocalTime {
        val info = WorkManager.getInstance(app).getWorkInfosForUniqueWork("expiro_daily_check").get().single()
        return Instant.ofEpochMilli(info.nextScheduleTimeMillis).atZone(ZoneId.systemDefault()).toLocalTime()
    }

    @Test fun reminderIsKeptUntilNotificationsAreAllowed() = runBlocking {
        val dao = app.db.itemDao()
        val id = dao.insert(
            Item(name = "Milk", quantity = 1, weight = 1.0, unit = "l", expiryEpochDay = LocalDate.now().toEpochDay()),
        )
        notifications.setNotificationsEnabled(false)
        check()
        assertEquals(0, dao.getById(id)!!.notifiedStage)

        notifications.setNotificationsEnabled(true)
        check()
        assertEquals(2, dao.getById(id)!!.notifiedStage)
        assertEquals(1, notifications.size())
    }

    @Test fun changedReminderTimeIsUsedAndSurvivesTheDailyRun() = runBlocking {
        ReminderScheduler.schedule(app, LocalTime.of(9, 0))
        assertEquals(LocalTime.of(9, 0), nextRun())

        app.settings.setReminderTime(LocalTime.of(18, 30))
        ReminderScheduler.schedule(app, LocalTime.of(18, 30))
        assertEquals(LocalTime.of(18, 30), nextRun())

        check()
        assertEquals(LocalTime.of(18, 30), nextRun())
    }
}
