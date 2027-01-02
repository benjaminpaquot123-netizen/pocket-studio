package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lot F43, LP-02: « Quand je change un son de pad dans sa fiche, le pad porte le nouveau son et l'historique note le
 * changement. » A pad's « Changer le son » (its sheet, then the library) on a pad that already sounds: the pad wears the
 * new sound, and the change is one undo step (« Annuler » brings the old sound back, « Rétablir » the new one).
 */
@RunWith(RobolectricTestRunner::class)
class F43PadSoundChangeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() {
        com.pocketstudio.engine.NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun tone(seconds: Double, hz: Double) =
        Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * hz * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    @Test
    fun aPadsNewSoundIsWornAndOneUndoStep() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "f43-sound-" + System.nanoTime()
        store.save(id, Project(name = "Fiche", tempoBpm = 120.0).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        for (pad in listOf(0, 17)) {
            assertTrue(vm.placeOnLivePad(pad, tone(0.3, 220.0), "Ancien", oneShot = true))
            until("the first sound never reached pad $pad") { vm.project.value.live.at(pad)?.name == "Ancien" && vm.sampleTask.value == SampleTask.Idle }
            val old = vm.project.value.live.at(pad)!!
            // Its sheet's « Changer le son »: another sound from the library.
            assertTrue(vm.placeOnLivePad(pad, tone(0.3, 440.0), "Nouveau", oneShot = true))
            until("the new sound never reached pad $pad") { vm.project.value.live.at(pad)?.name == "Nouveau" && vm.sampleTask.value == SampleTask.Idle }
            val now = vm.project.value.live.at(pad)!!
            assertTrue("pad $pad: still the old sound's file", now.file != old.file)
            vm.undo()
            assertEquals("pad $pad: « Annuler » does not bring the old sound back", "Ancien", vm.project.value.live.at(pad)?.name)
            assertEquals(old.file, vm.project.value.live.at(pad)?.file)
            vm.redo()
            assertEquals("pad $pad: « Rétablir » does not bring the new sound back", "Nouveau", vm.project.value.live.at(pad)?.name)
        }
    }
}
