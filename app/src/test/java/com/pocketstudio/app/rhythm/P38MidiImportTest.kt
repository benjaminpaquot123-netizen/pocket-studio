package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** What importing another program's MIDI file says, and where its notes go (S-21-2, S-t1804-5, S-91-3, S-58-6). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class P38MidiImportTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "p38-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private class Played(val channel: Int, val pitch: Int, val tick: Int)

    /** A file of another program: one track, 96 ticks a beat, each note 6 ticks long. */
    private fun midi(vararg notes: Played): Uri {
        val body = ByteArrayOutputStream()
        var last = 0
        notes.flatMap { listOf(Triple(it.tick, 0x90 or it.channel, it.pitch), Triple(it.tick + 6, 0x80 or it.channel, it.pitch)) }
            .sortedWith(compareBy({ it.first }, { it.second })).forEach { (tick, status, pitch) ->
                val delta = tick - last
                last = tick
                if (delta > 127) body.write(0x80 or (delta shr 7))
                body.write(delta and 0x7F)
                body.write(status); body.write(pitch); body.write(100)
            }
        body.write(byteArrayOf(0, 0xFF.toByte(), 0x2F, 0))
        val track = body.toByteArray()
        val file = File(app.cacheDir, "p38.mid")
        file.writeBytes(
            "MThd".toByteArray() + byteArrayOf(0, 0, 0, 6, 0, 0, 0, 1, 0, 96) +
                "MTrk".toByteArray() + byteArrayOf(0, 0, (track.size shr 8).toByte(), track.size.toByte()) + track,
        )
        return Uri.fromFile(file)
    }

    private fun hats(vararg ticks: Int) = ticks.map { Played(9, 42, it) }.toTypedArray()

    private fun RhythmViewModel.said(uri: Uri): String {
        val before = project.value
        importMidi(uri)
        waitUntil("nothing was imported") { project.value != before }
        pass(200)
        return listOfNotNull(done.value, notice.value).joinToString(" ")
    }

    /** Imports [uri] and does [meanwhile] while its file is still being read: the reading waits for it, however fast the disk. */
    private fun RhythmViewModel.importWhile(uri: Uri, meanwhile: () -> Unit) {
        val touched = CountDownLatch(1)
        shadowOf(app.contentResolver).registerInputStreamSupplier(uri) {
            check(touched.await(30, TimeUnit.SECONDS)) { "the file was read before the track was touched" }
            File(uri.path!!).inputStream()
        }
        importMidi(uri)
        try { meanwhile() } finally { touched.countDown() }
    }

    /** S-21-2: « Je supprime la piste visée pendant un import MIDI : les notes ne vont pas sur une autre piste. » */
    @Test
    fun theTrackDeletedMeanwhileTakesNoOther() {
        val two = Project(synthNotes = NoteClip(16, listOf(Note(0, 96, 60)))).addTrack("Deux")!!
        val vm = open(two)
        val id = two.tracks.single().id
        vm.selectTrack(id)
        vm.importWhile(midi(Played(0, 72, 0), Played(0, 74, 96))) { vm.deleteTrack(id) }
        val left = vm.project.value
        val gone = tr("La piste a été supprimée entre-temps : rien n'a changé.")
        waitUntil("nothing was said") { vm.notice.value != null }
        pass(200)
        assertEquals(gone, vm.notice.value)
        assertEquals(left, vm.project.value)
    }

    /** S-21-2: its number given to a new track meanwhile, that one is not the track asked for either. */
    @Test
    fun aNewTrackUnderItsNumberTakesNothing() {
        val two = Project(synthNotes = NoteClip(16, listOf(Note(0, 96, 60)))).addTrack("Deux")!!
        val vm = open(two)
        val id = two.tracks.single().id
        vm.selectTrack(id)
        vm.importWhile(midi(Played(0, 72, 0), Played(0, 74, 96))) {
            vm.deleteTrack(id)
            vm.addTrack()
        }
        assertEquals("the case needs the same number", id, vm.project.value.tracks.single().id)
        waitUntil("the track gone was never said") { vm.notice.value == tr("La piste a été supprimée entre-temps : rien n'a changé.") }
        pass(200)
        assertTrue(vm.project.value.track(id).notes.notes.isEmpty())
        assertEquals(listOf(60), vm.project.value.synthNotes.notes.map { it.pitch })
    }

    /** S-t1804-5: « J'importe un MIDI : le nombre de notes annoncé compte aussi deux coups tombés sur le même pas. » */
    @Test
    fun twoHitsOnOneStepAreBothCounted() {
        val said = open(Project()).said(midi(*hats(0, 96, 100, 192)))
        assertTrue("said: « $said »", "4 notes" in said)
    }

    /** S-91-3: « J'importe un MIDI swingué : le swing du projet suit, ou l'appli me dit qu'il n'a pas changé. » Played by hand, never twice as late. */
    @Test
    fun aSwingPlayedByHandIsSaidNotTaken() {
        val vm = open(Project(swing = 0.2))
        val late = listOf(7, 10, 8, 12, 9, 11, 6, 10)
        val said = vm.said(midi(*hats(*IntArray(16) { it * 24 + if (it % 2 == 1) late[it / 2] else it % 3 })))
        assertEquals(0.2, vm.project.value.swing, 1e-9)
        assertTrue("said: « $said »", tr("Le swing du morceau n'a pas changé.") in said)
    }

    /** Green control: nothing about the swing for a file without one. */
    @Test
    fun control_nothingIsSaidOfTheSwingOfAStraightBeat() {
        val said = open(Project()).said(midi(*hats(*IntArray(16) { it * 24 + it % 3 })))
        assertFalse("said: « $said »", "swing" in said)
    }

    /** S-58-6, repaired before this lot: « Des notes de 808 qui n'ont pas trouvé de place à l'import me sont annoncées. » */
    @Test
    fun theNotesWithoutATrackAreSaid() {
        val full = generateSequence(Project()) { it.addTrack("x") }.last()
        val said = open(full).said(midi(Played(0, 60, 0), Played(10, 36, 0), Played(10, 36, 96)))
        assertTrue("said: « $said »", tr("Canaux sans piste libre : %d.", 1) in said)
    }
}
