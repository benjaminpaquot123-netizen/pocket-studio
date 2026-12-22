package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: what an action forgets on its way (a sound, a take, a passage). Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeOublisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun pass(ms: Long) {
        repeat((ms / 50).toInt()) { Thread.sleep(5); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
    }

    /** Pad 1 plays a.wav; one session takes it off (and saves); [again]: the project is then opened once more. */
    private fun soundInTheCopyBefore(again: Boolean): Boolean {
        File(app.filesDir, "projects").deleteRecursively()
        val first = RhythmViewModel(app)
        val id = first.projectId
        val catalog = projectCatalog(app)
        val samples = File(catalog.store.folder(id), "samples").apply { mkdirs() }
        FloatWav.write(File(samples, "a.wav"), Pcm(FloatArray(9600) { 0.2f }, 2, 48_000))
        catalog.store.save(id, Project(name = "Essai", drums = DrumPattern().withSample(0, PadSample("a.wav", "Voix")).toggle(0, 0)))
        val session = RhythmViewModel(app)
        assertEquals("the pad has its sound", setOf("a.wav"), session.project.value.sampleFiles)
        pass(500)
        session.session.edit { p -> p.copy(drums = p.drums.withSample(0, null)) }
        runBlocking { session.flushNow() }
        if (again) { RhythmViewModel(app); pass(1500) }
        val copy = catalog.restoreOpening(id, "Essai (avant la séance)")
        assertEquals("the copy names the sound", setOf("a.wav"), catalog.store.load(copy)!!.sampleFiles)
        return File(catalog.store.folder(copy), "samples/a.wav").isFile
    }

    /** Control: copied before the project is opened again, the copy has its sound. */
    @Test
    fun control_theCopyBeforeTheSessionHasItsSound() = assertTrue(soundInTheCopyBefore(again = false))

    /** The project opened once more (the app starts on it): the copy still has the sound taken off. */
    @Test
    fun theCopyBeforeTheSessionKeepsItsSoundOnceTheProjectWasOpenedAgain() = assertTrue("a.wav is in the copy", soundInTheCopyBefore(again = true))

    /** A « Intro » and « Drop » with a hit, « Vide » between them. */
    private fun threeParts(shown: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p ->
            val a = p.copy(drums = DrumPattern().toggle(0, 0)).sanitized().renameScene(0, "Intro")
            val b = a.switchScene(1).renameScene(1, "Vide")
            b.switchScene(2).let { it.copy(drums = it.drums.toggle(1, 4)) }.sanitized().renameScene(2, "Drop").switchScene(shown)
        }
        return vm
    }

    private fun RhythmViewModel.shown() = project.value.allScenes[project.value.scene].label

    /** Control: a part moved then undone while « Drop » plays: « Drop » stays. */
    @Test
    fun control_undoingAMoveKeepsThePartPlaying() {
        val vm = threeParts(2)
        vm.playingForTest = true
        vm.moveScene(0, 1)
        assertEquals("Drop", vm.shown())
        vm.undo()
        assertEquals("Drop", vm.shown())
    }

    /** « Vide » shown and taken out while stopped, « Drop » then played, then Annuler: « Drop » still plays and shows. */
    @Test
    fun undoingARemovedEmptyPartKeepsThePartPlaying() {
        val vm = threeParts(1)
        vm.removeEmptyScene(1)
        // The part heard takes the screen while playing without a step of its own.
        vm.session.editQuietly { p -> p.switchScene(p.allScenes.indexOfFirst { it.label == "Drop" }) }
        vm.playingForTest = true
        assertEquals("Drop", vm.shown())
        vm.undo()
        assertEquals(3, vm.project.value.allScenes.size)
        assertEquals("Drop", vm.shown())
    }

    /** « Dupliquer » a part: the copy must not land on a part that holds a Remix passage. */
    @Test
    fun aCopyDoesNotLandOnARemixPassage() {
        val vm = threeParts(0)
        vm.session.edit { p -> p.copy(remix = p.remix.copy(cells = listOf(RemixCell(scene = 1, file = "voix.wav", name = "Voix")))).sanitized() }
        vm.duplicateScene()
        val here = vm.project.value.scene
        assertNull("the copy (part $here) plays a passage of another part", vm.project.value.remix.cells.firstOrNull { it.scene == here })
    }
}
