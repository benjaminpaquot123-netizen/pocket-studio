package com.pocketstudio.app.coquille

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
 * Lot COQUILLE-6.
 * DIALOG-83: « Quand je touche un son gardé, mes réglages non sauvés ne sont pas écrasés sans me demander. »
 * DIALOG-90: « Quand le nom de son que je tape est déjà pris, l'appli propose de remplacer et garde mon nom tapé. »
 */
@RunWith(RobolectricTestRunner::class)
class Coquille6KeptSoundsTest {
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
        val id = "coquille6-${System.nanoTime()}"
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
    fun aKeptSoundAsksBeforeItReplacesHandTunedSettings() {
        val vm = open()
        vm.saveSynthFavorite("Gardé A")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "Gardé A" }
        // Tuned by hand, not kept: touching « Gardé A » asks, nothing changes yet.
        vm.setSynthParam(0, 0.83f)
        val tuned = vm.project.value.track(1).synth
        vm.applySynthFavorite(a)
        assertEquals("my tuned sound stays until I say so", tuned, vm.project.value.track(1).synth)
        val ask = vm.keptAsk.value
        assertEquals("Gardé A", ask?.name)
        // « Annuler »: still mine.
        vm.dismissKeptAsk()
        assertNull(vm.keptAsk.value)
        assertEquals(tuned, vm.project.value.track(1).synth)
        // « Remplacer »: the kept sound on.
        vm.applySynthFavorite(a)
        vm.confirmKeptAsk()
        assertNull(vm.keptAsk.value)
        assertEquals(vm.favorites.value.synth[a].sound, vm.project.value.track(1).synth.sanitized())
        // Not tuned since: no question.
        vm.selectTrack(2)
        waitUntil("track 2 shown") { vm.selectedTrack.value == 2 }
        vm.applySynthFavorite(a)
        assertNull("nothing of mine to lose: no question", vm.keptAsk.value)
        assertEquals(vm.favorites.value.synth[a].sound, vm.project.value.track(2).synth.sanitized())
    }

    @Test
    fun aKeptSoundAsksBeforeItReplacesHandTunedPlaits() {
        val vm = open()
        vm.applyPlaits(vm.project.value.track(1).plaits.copy(model = 2))
        vm.savePlaitsFavorite("Plaits A")
        val a = vm.favorites.value.plaits.indexOfFirst { it.name == "Plaits A" }
        vm.setPlaitsParam(1, 0.77f)  // 1 = harmonics (0 is not a knob)
        val tuned = vm.project.value.track(1).plaits
        vm.applyPlaitsFavorite(a)
        assertEquals(tuned, vm.project.value.track(1).plaits)
        assertEquals("Plaits A", vm.keptAsk.value?.name)
        vm.confirmKeptAsk()
        assertEquals(vm.favorites.value.plaits[a].sound, vm.project.value.track(1).plaits.sanitized())
        // applyPlaits plays a short preview 30 ms later: let it run while the silent sink is in place.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
    }

    @Test
    fun aNameTakenOffersToReplaceAndKeepsWhatITyped() {
        val vm = open()
        vm.saveSynthFavorite("Ma basse")
        val first = vm.favorites.value.synth.first { it.name == "Ma basse" }
        vm.setSynthParam(0, 0.41f)
        val mine = vm.project.value.track(1).synth.sanitized()
        assertNotEquals(first.sound, mine)
        val count = vm.favorites.value.synth.size
        vm.saveSynthFavorite("  Ma basse ")
        val clash = vm.keptNameClash.value
        assertEquals("my typed name kept", "Ma basse", clash?.name)
        assertEquals("nothing kept yet", count, vm.favorites.value.synth.size)
        // « Remplacer »: one « Ma basse », my sound now.
        vm.resolveKeptNameClash("Ma basse")
        assertNull(vm.keptNameClash.value)
        assertEquals(1, vm.favorites.value.synth.count { it.name == "Ma basse" })
        assertEquals(count, vm.favorites.value.synth.size)
        assertEquals(mine, vm.favorites.value.synth.first { it.name == "Ma basse" }.sound)
        // Another name typed in the same box: kept under it.
        vm.setSynthParam(0, 0.12f)
        vm.saveSynthFavorite("Ma basse")
        assertEquals("Ma basse", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("Ma basse 2")
        assertTrue(vm.favorites.value.synth.any { it.name == "Ma basse 2" })
        assertEquals(1, vm.favorites.value.synth.count { it.name == "Ma basse" })
        // A rename to a taken name: asked, typed name kept; « Remplacer » leaves one of that name.
        val i = vm.favorites.value.synth.indexOfFirst { it.name == "Ma basse 2" }
        val renamed = vm.favorites.value.synth[i].sound
        vm.renameSynthFavorite(i, "Ma basse")
        assertEquals("Ma basse", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("Ma basse")
        assertEquals(1, vm.favorites.value.synth.count { it.name == "Ma basse" })
        assertEquals(renamed, vm.favorites.value.synth.first { it.name == "Ma basse" }.sound)
        assertTrue(vm.favorites.value.synth.none { it.name == "Ma basse 2" })
    }

    @Test
    fun anotherTakenNameTypedInTheBoxReplacesNothingAndAsksAgain() {
        val vm = open()
        vm.saveSynthFavorite("A")
        vm.setSynthParam(0, 0.31f)
        vm.saveSynthFavorite("B")
        val b = vm.favorites.value.synth.first { it.name == "B" }.sound
        vm.setSynthParam(0, 0.62f)
        vm.saveSynthFavorite("A")
        assertEquals("A", vm.keptNameClash.value?.name)
        val count = vm.favorites.value.synth.size
        // The button reads « Garder » for « B »: B is not overwritten, the app asks about B.
        vm.resolveKeptNameClash("B")
        assertEquals(b, vm.favorites.value.synth.first { it.name == "B" }.sound)
        assertEquals(count, vm.favorites.value.synth.size)
        assertEquals("B", vm.keptNameClash.value?.name)
        vm.dismissKeptNameClash()
        // Same for a rename of A to C typed over « B »: B stays.
        vm.saveSynthFavorite("C")
        val a = vm.favorites.value.synth.indexOfFirst { it.name == "A" }
        vm.renameSynthFavorite(a, "C")
        assertEquals("C", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("B")
        assertEquals(b, vm.favorites.value.synth.first { it.name == "B" }.sound)
        assertTrue(vm.favorites.value.synth.any { it.name == "A" })
        assertEquals("B", vm.keptNameClash.value?.name)
    }
}
