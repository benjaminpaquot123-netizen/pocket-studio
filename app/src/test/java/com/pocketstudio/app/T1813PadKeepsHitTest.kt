package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** Lot T18-13, V2-144: « Je pose un autre son sur un pad en « Coup » à 70 % : il reste en « Coup » à 70 %, ou un mot dit ce qui change. » */
@RunWith(RobolectricTestRunner::class)
class T1813PadKeepsHitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun unplug() {
        NativeEngine.sink = null
    }

    private fun tone(seconds: Double) =
        Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220.0 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    private fun opened(): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "t1813-hit-" + System.nanoTime()
        ProjectStore(java.io.File(app.filesDir, "projects")).save(id, Project(name = "Fiche", tempoBpm = 120.0, padLive = PadLiveSet(home = true)).sanitized())
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun put(vm: RhythmViewModel, name: String, seconds: Double, bpm: Double = 0.0, oneShot: Boolean = false) {
        vm.placeOnLivePad(0, tone(seconds), name, bpm, oneShot)
        val end = System.currentTimeMillis() + 30_000
        while (!(vm.project.value.live.at(0)?.name == name && vm.sampleTask.value == SampleTask.Idle)) {
            check(System.currentTimeMillis() < end) { "« $name » never came: ${vm.sampleTask.value}" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    @Test
    fun anotherSoundOnAHitAt70StaysAHitAt70() {
        val vm = opened()
        put(vm, "Clap", 0.3, oneShot = true)
        vm.setLiveOneShot(0, true)
        vm.setLiveGain(0, 0.7f)
        // A loop of the library, with its tempo: it neither becomes a loop nor moves the project's tempo.
        put(vm, "Boucle", 4.0, bpm = 90.0)
        val loop = vm.project.value.live.at(0)!!
        assertTrue("still « Coup »: $loop", loop.oneShot)
        assertEquals("still at 70 %", 0.7f, loop.gain, 1e-4f)
        assertEquals("the song's tempo", 120.0, vm.project.value.tempoBpm, 1e-6)
        // A sound of no known tempo.
        put(vm, "Voix", 1.0)
        assertTrue(vm.project.value.live.at(0)!!.oneShot)
        assertEquals(0.7f, vm.project.value.live.at(0)!!.gain, 1e-4f)
    }

    @Test
    fun aLoopPadStillTakesALoop() {
        val vm = opened()
        put(vm, "Basse", 4.0, bpm = 120.0)
        put(vm, "Boucle", 4.0, bpm = 120.0)
        assertFalse(vm.project.value.live.at(0)!!.oneShot)
        assertEquals(120.0, vm.project.value.live.at(0)!!.bpm, 1e-6)
    }
}
