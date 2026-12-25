package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V2-056: « À huit pistes, ma piste « Mélodie » vide choisie, je touche ● : la prise s'écrit dedans, sans refus. » */
@RunWith(RobolectricTestRunner::class)
class T1804MelodyEightTracksTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val riff = NoteClip(16, listOf(Note(0, 24, 60)))

    /** Eight tracks, the last one « Mélodie »; its id. */
    private fun full(change: (Project, Int) -> Project = { p, _ -> p }): Pair<RhythmViewModel, Int> {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        var p = Project()
        while (true) p = p.addTrack("Basse") ?: break
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(name = "Mélodie"))
        vm.session.edit { change(p, id) }
        check(vm.project.value.instrumentTracks.size == 8) { "mise en place" }
        vm.selectTrack(id)
        return vm to id
    }

    @Test
    fun theTakeGoesOnMyEmptyMelody() {
        val (vm, id) = full()
        assertEquals(id, vm.simpleMelodyTrack())
        assertNull("refused: ${vm.notice.value}", vm.notice.value)
    }

    @Test
    fun theTakeIsWrittenThere() {
        val (vm, id) = full()
        vm.recordMelodyTake()
        vm.recordPositionForTest = 0.0; vm.playedClockForTest = 0.0; vm.synthNoteOn(64)
        vm.recordPositionForTest = 2.0; vm.playedClockForTest = 2.0; vm.synthNoteOff(64)
        vm.recordMelodyTake()
        assertEquals(listOf(64), vm.project.value.track(id).notes.notes.map { it.pitch }.distinct())
    }

    /** Never a take over the riff: a melody with notes is left alone, and the refusal says why. */
    @Test
    fun control_aMelodyWithNotesIsNeverWrittenOver() {
        val (vm, id) = full { p, id -> p.withTrack(p.track(id).copy(notes = riff)) }
        assertNull(vm.simpleMelodyTrack())
        assertNotNull(vm.notice.value)
        assertEquals(riff.notes, vm.project.value.track(id).notes.notes)
    }

    /** Its notes may be in another part than the one shown. */
    @Test
    fun control_noteInAnotherPartCountsToo() {
        val (vm, _) = full { p, id -> p.copy(scenes = listOf(Scene("A"), Scene("B", trackNotes = mapOf(id to riff))), scene = 0) }
        assertNull(vm.simpleMelodyTrack())
        assertNotNull(vm.notice.value)
    }
}
