package com.pocketstudio.app.coquille

import com.pocketstudio.model.SynthPatch.Companion.OSC2_DETUNE
import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot COQUILLE-7, the two rests of COQUILLE-6.
 * a: « Après une annulation qui rend des réglages synthé/Plaits non gardés, toucher un son gardé redemande avant d'écraser. »
 * b: « “Remplacer” au renommage d'un son gardé peut s'annuler (le son remplacé revient). »
 */
@RunWith(RobolectricTestRunner::class)
class Coquille7KeptSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun end() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        val p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!.addTrack("Lead")!!
        val id = "coquille7-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == p.tracks.size }
        vm.selectTrack(1)
        waitUntil("track 1 shown") { vm.selectedTrack.value == 1 }
        return vm
    }

    @Test
    fun anUndoThatBringsBackMyTunedSynthAsksAgain() {
        val vm = open()
        vm.saveSynthFavorite("Gardé A")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "Gardé A" }
        vm.setSynthParam(0, 0.83f)
        val tuned = vm.project.value.track(1).synth
        vm.applySynthFavorite(a)
        vm.confirmKeptAsk()
        assertEquals(vm.favorites.value.synth[a].sound, vm.project.value.track(1).synth.sanitized())
        vm.undo()
        assertEquals("the undo brings my tuned sound back", tuned, vm.project.value.track(1).synth)
        vm.applySynthFavorite(a)
        assertEquals("asked again before it goes", "Gardé A", vm.keptAsk.value?.name)
        assertEquals(tuned, vm.project.value.track(1).synth)
    }

    @Test
    fun anUndoToAnEarlierTuningAsksToo() {
        val vm = open()
        vm.saveSynthFavorite("Gardé A")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "Gardé A" }
        vm.setSynthParam(0, 0.83f)
        val first = vm.project.value.track(1).synth
        vm.setSynthParam(3, 0.21f)
        vm.undo()
        assertEquals("back to my first tuning", first, vm.project.value.track(1).synth)
        vm.applySynthFavorite(a)
        assertEquals("Gardé A", vm.keptAsk.value?.name)
        assertEquals(first, vm.project.value.track(1).synth)
    }

    @Test
    fun anUndoThatBringsBackMyTunedPlaitsAsksAgain() {
        val vm = open()
        vm.applyPlaits(vm.project.value.track(1).plaits.copy(model = 2))
        vm.savePlaitsFavorite("Plaits A")
        val a = vm.favorites.value.plaits.indexOfFirst { it.name == "Plaits A" }
        vm.setPlaitsParam(1, 0.77f)
        val tuned = vm.project.value.track(1).plaits
        vm.applyPlaitsFavorite(a)
        vm.confirmKeptAsk()
        vm.undo()
        assertEquals(tuned, vm.project.value.track(1).plaits)
        vm.applyPlaitsFavorite(a)
        assertEquals("Plaits A", vm.keptAsk.value?.name)
        assertEquals(tuned, vm.project.value.track(1).plaits)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
    }

    @Test
    fun aRenameThatReplacesCanBeUndone() {
        val vm = open()
        vm.saveSynthFavorite("A")
        val soundA = vm.favorites.value.synth.first { it.name == "A" }.sound
        vm.setSynthParam(0, 0.31f)
        vm.saveSynthFavorite("B")
        val soundB = vm.favorites.value.synth.first { it.name == "B" }.sound
        assertNotEquals(soundA, soundB)
        val before = vm.favorites.value
        vm.renameSynthFavorite(vm.favorites.value.synth.indexOfFirst { it.name == "B" }, "A")
        assertEquals("A", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("A")
        assertEquals(soundB, vm.favorites.value.synth.single { it.name == "A" }.sound)
        assertTrue("« Annuler » offered with the « renommé » notice", vm.canUndoFavoriteDelete)
        vm.undoFavoriteDelete()
        assertEquals("the replaced sound comes back", soundA, vm.favorites.value.synth.single { it.name == "A" }.sound)
        assertEquals(soundB, vm.favorites.value.synth.single { it.name == "B" }.sound)
        assertEquals(before.synth, vm.favorites.value.synth)
    }

    @Test
    fun aLongDragDoesNotForgetMyEarlierTuning() {
        val vm = open()
        vm.saveSynthFavorite("Gardé A")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "Gardé A" }
        vm.setSynthParam(0, 0.83f)
        val first = vm.project.value.track(1).synth
        for (k in 1..60) vm.setSynthParam(OSC2_DETUNE, k / 61f)
        assertEquals("one drag, one undo step: the 60 ticks were all different", 0.98f, vm.project.value.track(1).synth.get(OSC2_DETUNE), 0.01f)
        vm.undo()
        assertEquals("back to my first tuning", first, vm.project.value.track(1).synth)
        vm.applySynthFavorite(a)
        assertEquals("Gardé A", vm.keptAsk.value?.name)
    }

    @Test
    fun aKeptSoundOverAnotherKeptSoundStillDoesNotAsk() {
        val vm = open()
        vm.setSynthParam(0, 0.83f)
        vm.saveSynthFavorite("Gardé A")
        vm.setSynthParam(0, 0.12f)
        vm.saveSynthFavorite("Gardé B")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "Gardé A" }
        vm.applySynthFavorite(a)
        assertEquals(null, vm.keptAsk.value)
        assertEquals(vm.favorites.value.synth[a].sound, vm.project.value.track(1).synth.sanitized())
    }
}
