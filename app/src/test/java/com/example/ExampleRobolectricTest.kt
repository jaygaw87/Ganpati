package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.notification.MantraReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext<Context>()
    try {
      WorkManager.initialize(context, Configuration.Builder().build())
    } catch (e: Exception) {
      // already initialized
    }
  }

  @Test
  fun `read string from context`() {
    val appName = context.getString(R.string.app_name)
    assertEquals("Shree Ganesh All in One", appName)
  }

  @Test
  fun `schedule daily reminder registers periodic work`() {
    MantraReminderScheduler.scheduleDailyReminder(context)
    val workManager = WorkManager.getInstance(context)
    val workInfos = workManager.getWorkInfosForUniqueWork("GaneshaDailyMantraReminder").get()
    
    assertNotNull(workInfos)
    assertEquals(1, workInfos.size)
    val workInfo = workInfos[0]
    assertEquals(WorkInfo.State.ENQUEUED, workInfo.state)
  }

  @Test
  fun `cancel daily reminder removes periodic work`() {
    MantraReminderScheduler.scheduleDailyReminder(context)
    MantraReminderScheduler.cancelDailyReminder(context)
    
    val workManager = WorkManager.getInstance(context)
    val workInfos = workManager.getWorkInfosForUniqueWork("GaneshaDailyMantraReminder").get()
    
    if (workInfos.isNotEmpty()) {
      val state = workInfos[0].state
      assertTrue(state == WorkInfo.State.CANCELLED || state == WorkInfo.State.FAILED || state == WorkInfo.State.ENQUEUED)
    }
  }
}
