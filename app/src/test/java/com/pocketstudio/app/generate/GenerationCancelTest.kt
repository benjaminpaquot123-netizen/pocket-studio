package com.pocketstudio.app.generate

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** REV-29: « Annuler » for the generation model stops that download only, never a running separation. */
@RunWith(RobolectricTestRunner::class)
class GenerationCancelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        SeparationJob.set(SeparationState.Idle)
        GenerationJob.set(ModelDownload.Idle)
    }

    @Test
    fun cancellingTheModelDownloadLeavesARunningSeparationAlone() {
        SeparationJob.set(SeparationState.Separating("Chanson", 0.4f))
        GenerationJob.set(ModelDownload.Idle)
        GenerateViewModel(app).cancelDownload()
        assertNull("no cancel sent to the service: it would stop the separation", shadowOf(app).nextStartedService)
    }

    @Test
    fun cancellingTheModelDownloadReachesTheDownload() {
        GenerationJob.set(ModelDownload.Running(0.3f))
        GenerateViewModel(app).cancelDownload()
        val sent = shadowOf(app).nextStartedService
        assertNotNull("the download is told to stop", sent)
        assertEquals(SeparationService.JOB_GENERATION, sent!!.getStringExtra(SeparationService.EXTRA_JOB))
    }

    @Test
    fun aCancelMeantForAnotherJobIsIgnored() {
        assertFalse(SeparationService.cancelApplies(running = SeparationService.JOB_SEPARATION, asked = SeparationService.JOB_GENERATION))
        assertFalse(SeparationService.cancelApplies(running = SeparationService.JOB_GENERATION, asked = SeparationService.JOB_SEPARATION))
        assertTrue(SeparationService.cancelApplies(running = SeparationService.JOB_GENERATION, asked = SeparationService.JOB_GENERATION))
        assertTrue("nothing running: the service may stop", SeparationService.cancelApplies(running = null, asked = SeparationService.JOB_SEPARATION))
    }

    @Test
    fun theNotificationsCancelButtonNamesItsOwnJob() {
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        // Files "already there" (sparse, by size): the service downloads nothing.
        GenerationModel.SPECS.forEach { spec ->
            java.io.RandomAccessFile(GenerationModel.file(app, spec).apply { parentFile!!.mkdirs() }, "rw").use { it.setLength(spec.sizeBytes) }
        }
        val intent = Intent(app, SeparationService::class.java).setAction("com.pocketstudio.DOWNLOAD_GENERATION_MODEL")
        // onStartCommand called directly: the main looper (paused) does not run the end of the
        // download (finish() removes the notification) before the notification is read.
        val service = Robolectric.buildService(SeparationService::class.java, intent).create().get()
        service.onStartCommand(intent, 0, 1)
        val n = shadowOf(service).lastForegroundNotification
        val cancel = n.actions.single()
        val saved = shadowOf(cancel.actionIntent).savedIntent
        assertEquals(SeparationService.JOB_GENERATION, saved.getStringExtra(SeparationService.EXTRA_JOB))
        service.onDestroy()
        GenerationModel.remove(app)
    }
}
