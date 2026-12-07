package com.example.offlinesync

import android.content.Context
import androidx.lifecycle.Observer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class NotesSyncSchedulerTest {
    private lateinit var context: Context
    private lateinit var workManager: WorkManager

    @Before fun initializeWorkManagerForTest() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder().setMinimumLoggingLevel(android.util.Log.DEBUG).build(),
            WorkManagerTestInitHelper.ExecutorsMode.LEGACY_OVERRIDE_WITH_SYNCHRONOUS_EXECUTORS,
        )
        workManager = WorkManager.getInstance(context)
    }

    @After fun cancelTestWork() {
        workManager.cancelAllWork().result.get(5, TimeUnit.SECONDS)
        WorkManagerTestInitHelper.closeWorkDatabase()
    }

    @Test fun accountQueueCarriesAccountAndWaitsForNetworkConstraint() {
        NotesSyncScheduler.enqueueDrain(context, "account-a")
        NotesSyncScheduler.enqueueDrain(context, "account-b")

        val infos = workManager.getWorkInfosByTag(NotesSyncScheduler.TAG_DRAIN)
            .get(5, TimeUnit.SECONDS)
        assertEquals(2, infos.size)
        assertEquals(setOf("account-a", "account-b"), infos.map {
            it.inputData.getString(NotesSyncWorker.KEY_ACCOUNT_ID)
        }.toSet())
        assertTrue(infos.all { it.state == WorkInfo.State.ENQUEUED })
        assertTrue(infos.all {
            it.constraints.requiredNetworkType == NetworkType.CONNECTED
        })
    }

    @Test fun cancellingOneAccountQueueLeavesOtherAccountsQueued() {
        NotesSyncScheduler.enqueueDrain(context, "account-a")
        NotesSyncScheduler.enqueueDrain(context, "account-b")

        NotesSyncScheduler.cancelDrain(context, "account-a").result.get(5, TimeUnit.SECONDS)

        val infos = workManager.getWorkInfosByTag(NotesSyncScheduler.TAG_DRAIN)
            .get(5, TimeUnit.SECONDS)
        val byAccount = infos.associateBy {
            it.inputData.getString(NotesSyncWorker.KEY_ACCOUNT_ID)
        }
        assertEquals(WorkInfo.State.CANCELLED, byAccount["account-a"]?.state)
        assertEquals(WorkInfo.State.ENQUEUED, byAccount["account-b"]?.state)
    }
    @Test fun testDriverReleasesNetworkConstrainedWorkerAndObservesRetry() {
        NotesSyncScheduler.enqueueDrain(context, "account-a")
        val info = workManager.getWorkInfosByTag(NotesSyncScheduler.TAG_DRAIN)
            .get(5, TimeUnit.SECONDS).single()
        assertEquals(WorkInfo.State.ENQUEUED, info.state)

        val completedAttempt = CountDownLatch(1)
        val observed = AtomicReference<WorkInfo>()
        val observer = Observer<WorkInfo?> { current ->
            if (current != null && current.runAttemptCount > 0) {
                observed.set(current)
                completedAttempt.countDown()
            }
        }
        val liveData = workManager.getWorkInfoByIdLiveData(info.id)
        liveData.observeForever(observer)
        try {
            val driver = WorkManagerTestInitHelper.getTestDriver(context)
            assertNotNull(driver)
            assertTrue(driver!!.setAllConstraintsMet(info.id))
            assertTrue(
                "Worker did not start after TestDriver satisfied its network constraint",
                completedAttempt.await(10, TimeUnit.SECONDS),
            )
            assertEquals("account-a", observed.get().inputData.getString(NotesSyncWorker.KEY_ACCOUNT_ID))
        } finally {
            liveData.removeObserver(observer)
        }
    }
}
