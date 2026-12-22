package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: what a track just made takes from the one it comes from. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeNouveauNeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun noEngine() {
        I18n.lang = Lang.FR
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** A song whose second track is called [name] and holds two notes; its id. */
    private fun open(name: String): Pair<RhythmViewModel, Int> {
        val p0 = Project().addTrack(name)!!
        val id = p0.tracks.last().id
        val t = p0.track(id)
        val p = p0.withTrack(t.copy(notes = t.notes.copy(notes = listOf(Note(0, 40, 2), Note(8, 43, 2)))))
        val file = "c18-ne-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(file, p.copy(name = file))
        CurrentProject.set(app, file)
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != file) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        assertEquals(2, vm.project.value.track(id).notes.notes.size)
        return vm to id
    }

    private fun notesOfTheCopyOnceTheOriginalIsEmptied(name: String): Int {
        val (vm, id) = open(name)
        val before = vm.project.value.tracks.map { it.id }.toSet()
        vm.duplicateTrack(id)
        val copy = vm.project.value.tracks.first { it.id !in before }.id
        assertEquals("the copy holds the notes", 2, vm.project.value.track(copy).notes.notes.size)
        vm.clearTrackNotes(id)
        assertEquals("the original is empty", 0, vm.project.value.track(id).notes.notes.size)
        return vm.project.value.track(copy).notes.notes.size
    }

    /** « Basse » duplicated, then emptied to play something else: the copy keeps the line. */
    @Test
    fun theCopyOfTheBassKeepsItsNotesWhenTheBassIsEmptied() = assertEquals(2, notesOfTheCopyOnceTheOriginalIsEmptied("Basse"))

    @Test
    fun control_theCopyOfALeadKeepsItsNotes() = assertEquals(2, notesOfTheCopyOnceTheOriginalIsEmptied("Lead"))

    private fun myMelodyIsMuted(mute: Boolean): Boolean {
        val (vm, id) = open("Lead")
        if (mute) vm.toggleMute(InstrumentTrack.mixerChannel(id))
        assertEquals(mute, vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(id)].mute)
        val mine = vm.simpleMelodyTrack()!!
        assertTrue(mine != id)
        return vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(mine)].mute
    }

    /** The song's melody muted to play one's own: « Ma mélodie » is heard. */
    @Test
    fun myMelodyIsHeardWhenTheSongsMelodyIsMuted() = assertFalse("« Ma mélodie » is born muted", myMelodyIsMuted(true))

    @Test
    fun control_myMelodyIsHeardWhenNothingIsMuted() = assertFalse(myMelodyIsMuted(false))

    /** An Acid house song (made by the assistant), called [name]: the melody written for it. */
    private fun writtenMelody(name: String): List<Note> {
        val (vm, _) = open("Lead")
        vm.session.edit { it.copy(style = "acid_house") }
        vm.renameProject(name)
        vm.addTrackOf(TrackKind.Melody, write = true)
        return vm.project.value.tracks.last().notes.notes
    }

    @Test
    fun control_theSameSongGetsTheSameMelody() = assertEquals(writtenMelody("Acid house"), writtenMelody("Acid house"))

    /** The project remembers its style: calling it otherwise does not turn its melodies into pop ones. */
    @Test
    fun aRenamedSongKeepsItsStyleForANewMelody() = assertEquals(writtenMelody("Acid house"), writtenMelody("Pour Lou"))

    private fun melodyTracksAfterRenaming(lang: Lang): Int {
        val (vm, _) = open("Lead")
        I18n.lang = lang
        val mine = vm.simpleMelodyTrack()!!
        // « Renommer », then OK: the field holds the name shown.
        vm.renameTrack(mine, DefaultNames.shown(vm.project.value.track(mine).name))
        val before = vm.project.value.tracks.size
        vm.simpleMelodyTrack()
        return vm.project.value.tracks.size - before
    }

    @Test
    fun control_inFrenchMyMelodyIsFoundAgain() = assertEquals(0, melodyTracksAfterRenaming(Lang.FR))

    @Test
    fun inEnglishMyMelodyIsFoundAgainAfterAnUntouchedRename() = assertEquals("a second « My melody »", 0, melodyTracksAfterRenaming(Lang.EN))
}
