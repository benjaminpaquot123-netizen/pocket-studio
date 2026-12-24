package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** C18T-86: messages that outlive what they speak of. */
@RunWith(RobolectricTestRunner::class)
class C18t86BandeauxTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun open(p: Project): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18-notes-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun until(what: String, ready: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ready()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun tone(seconds: Double) = Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    /** An empty project at 120 whose first loop, at 113, has just set the tempo: the banner shows. */
    private fun loopSetTheTempo(): RhythmViewModel {
        val vm = open(Project(name = "Vide"))
        assertTrue(vm.placeOnLivePad(0, tone(8 * 60.0 / 113), "Boucle", known = 113.0))
        until("the loop never reached the pad") { vm.project.value.live.clips[0] != null }
        assertNotNull("no banner", vm.tempoSet.value)
        assertEquals(113.0, vm.project.value.tempoBpm, 0.0)
        return vm
    }

    @Test
    fun control_theBannerGivesTheTempoBeforeBack() {
        val vm = loopSetTheTempo()
        vm.undoTempoSet()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
    }

    @Test
    fun aTempoChosenSinceIsNotTakenAwayByTheBanner() {
        val vm = loopSetTheTempo()
        vm.beginTempoSheet()
        vm.setSheetTempo(100.0)
        assertEquals(100.0, vm.project.value.tempoBpm, 0.0)
        vm.undoTempoSet()
        assertEquals("the tempo chosen by hand after the banner", 100.0, vm.project.value.tempoBpm, 0.0)
    }
}
