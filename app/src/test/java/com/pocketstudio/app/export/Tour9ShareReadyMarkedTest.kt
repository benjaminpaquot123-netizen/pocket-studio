package com.pocketstudio.app.export

import android.app.Application
import android.media.MediaFormat
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File
import java.time.Duration

/**
 * Tour 9 (T19, blocker, seat e, Pro, de, phone360 130 %, M4A): the share made the M4A, yet the tuto's last step « Partage
 * ton morceau » never ticked (no « Bravo »): only the share sheet's collector marked the Guide's « Prêt à partager ? », and
 * nothing did when that collector did not take the files (the sheet not composed, Android's menu that could not open).
 * SHARE-1 replaces that rule: a cancelled share must not tick it, so the export alone (no share menu, no app picked)
 * leaves « Prêt à partager ? » and the tuto's « share » step open; the share sheet ticks it once an app is picked.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9ShareReadyMarkedTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun clear() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            assertTrue(what, System.currentTimeMillis() < end)
            idle(); Thread.sleep(10)
        }
    }

    private fun shareWithNoSheet(format: ExportFormat) {
        val passThrough = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addEncoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, passThrough))
        val id = "t9-share-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Partage", song = listOf(SongPart(0), SongPart(0))))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("the project never opened") { vm.project.value.name == "Partage" }
        vm.guide
        NativeEngine.sink = BenchEngine()
        // No share sheet composed: nobody collects vm.shareRequests (the seat's silent path).
        vm.shareSong(format)
        until("the share never ended (${vm.export.value})") {
            !vm.export.value.running && (vm.export.value.files.isNotEmpty() || vm.export.value.error != null)
        }
        idle()
        assertNull("no error", vm.export.value.error)
        val project = vm.project.value
        assertTrue("$format: the Guide's « Prêt à partager ? » still open with no app picked", project.guide.statusOf(TutoChecks.SHARED_CARD) != GuideStatus.DONE)
        val target = TutoTarget.of("techno")!!
        val share = TutoCourse.of("techno")!!.chapters.flatMap { it.steps }.single { it.id == "share" }
        assertFalse("$format: the tuto's « share » step not ticked by the export alone", TutoChecks.done(share, project, target))
    }

    @Test
    fun anM4aExportAloneLeavesTheShareStepOpen() = shareWithNoSheet(ExportFormat.M4a)

    @Test
    fun aWavExportAloneLeavesTheShareStepOpen() = shareWithNoSheet(ExportFormat.Wav)
}
