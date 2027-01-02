package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-live-10: « J'annule le son qui a calé le tempo : le bandeau du tempo s'en va avec lui. » */
@RunWith(RobolectricTestRunner::class)
class P25BandeauTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "p25-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    private fun tone(s: Double) = com.pocketstudio.app.audio.Pcm(
        FloatArray((s * 48_000).toInt() * 2) { i -> (0.3 * kotlin.math.sin(2 * Math.PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000,
    )

    @Test
    fun theTempoBannerGoesWithTheSoundUndone() {
        val vm = open(Project())
        assertTrue(vm.placeOnLivePad(0, tone(8 * 60.0 / 113), "Boucle", known = 113.0))
        val until = System.currentTimeMillis() + 30_000
        while (vm.project.value.live.clips[0] == null) {
            assertTrue("the loop never reached the pad", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        assertNotNull("witness: the banner shows", vm.tempoSet.value)
        vm.undo()
        assertNull("the sound is gone", vm.project.value.live.clips[0])
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
        assertNull("the banner stays", vm.tempoSet.value)
    }
}
