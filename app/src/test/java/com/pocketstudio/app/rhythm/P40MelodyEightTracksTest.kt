package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * P-40, N-t1804-1: « À huit pistes, ma prise va dans une piste « Mélodie » coupée au Mix : je l'entends, et ses notes ne
 * suivent pas les accords, comme sur une piste neuve. »
 */
@RunWith(RobolectricTestRunner::class)
class P40MelodyEightTracksTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Eight tracks, the last one « Mélodie », empty (or with [notes]), muted at the mixer and following the chords. */
    private fun full(notes: NoteClip? = null): Pair<RhythmViewModel, Int> {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        var p = Project()
        while (true) p = p.addTrack("Basse") ?: break
        val id = p.tracks.last().id
        val t = p.track(id)
        p = p.withTrack(t.copy(name = "Mélodie", followChords = true, notes = notes ?: t.notes))
        val ch = InstrumentTrack.mixerChannel(id)
        p = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = true) else c }))
        vm.session.edit { p }
        check(vm.project.value.instrumentTracks.size == 8)
        vm.selectTrack(id)
        return vm to id
    }

    private fun RhythmViewModel.muted(id: Int) = project.value.mixer.channels[InstrumentTrack.mixerChannel(id)].mute

    @Test
    fun myTakeIsHeardAndDoesNotFollowTheChords() {
        val (vm, id) = full()
        assertEquals(id, vm.simpleMelodyTrack())
        assertFalse("still muted at the mixer", vm.muted(id))
        assertFalse("still follows the chords", vm.project.value.track(id).followChords != false)
    }

    /** One « Annuler » takes it all back. */
    @Test
    fun controlOneUndo() {
        val (vm, id) = full()
        val before = vm.project.value
        vm.simpleMelodyTrack()
        if (vm.project.value != before) vm.undo()
        assertTrue(vm.muted(id))
        assertTrue(vm.project.value.track(id).followChords != false)
    }

    /** Refused (it holds notes): nothing moves. */
    @Test
    fun controlAMelodyWithNotesIsLeftAsItIs() {
        val (vm, id) = full(NoteClip(16, listOf(Note(0, 24, 60))))
        val before = vm.project.value
        assertNull(vm.simpleMelodyTrack())
        assertEquals(before, vm.project.value)
        assertTrue(vm.muted(id))
    }

    /** Already heard and free of the chords: chosen again, the song and its « Annuler » stay as they are. */
    @Test
    fun controlChosenTwiceChangesNothingTheSecondTime() {
        val (vm, id) = full()
        vm.simpleMelodyTrack()
        val once = vm.project.value
        assertEquals(id, vm.simpleMelodyTrack())
        assertEquals(once, vm.project.value)
        vm.undo()
        assertTrue(vm.muted(id))
    }
}
