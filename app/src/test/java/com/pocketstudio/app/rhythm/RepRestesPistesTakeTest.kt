package com.pocketstudio.app.rhythm

import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** S06 and V2-056: what a take of notes says and writes. */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesTakeTest : RepRestesPistesBase() {
    private val full = NoteClip(256, (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) })

    /** Four keys during the count-in, then one in a loop holding [clip]. */
    private fun afterTheCountIn(clip: NoteClip): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> p.copy(synthNotes = clip) } }
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        vm.recordTake(TakeSource.KEYS)
        for (i in 0 until 4) { at(-12.0 + i); vm.synthNoteOn(50 + i); at(-11.5 + i); vm.synthNoteOff(50 + i) }
        at(3.0); vm.synthNoteOn(72)
        at(6.0); vm.synthNoteOff(72)
        vm.recordTake(TakeSource.KEYS)
        return vm
    }

    private val words get() = tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", NoteClip.MAX_NOTES)

    /** « Je joue une note dans une boucle pleine : l'appli me le dit », keys touched too early or not. */
    @Test
    fun theFullLoopIsSaidAfterFourKeysTooEarly() = assertEquals(words, afterTheCountIn(full).notice.value)

    @Test
    fun control_theSameTakeWithRoomDoesNotSayIt() = assertTrue(afterTheCountIn(NoteClip(256)).notice.value != words)

    private val beat = DrumPattern().toggle(0, 0)

    /** Eight tracks, the last an empty melody of mine, and a song A then B. */
    private fun eightTracks(): Pair<RhythmViewModel, Int> {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        var p = Project(drums = beat)
        while (true) p = p.addTrack("Basse") ?: break
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(name = "Mélodie"))
        vm.session.edit { p.copy(scenes = listOf(Scene("A", drums = beat), Scene("B", drums = beat)), scene = 0, song = listOf(SongPart(0), SongPart(1))) }
        vm.selectTrack(id)
        return vm to id
    }

    private fun sing(vm: RhythmViewModel, touch: () -> Unit) {
        touch()
        vm.recordPositionForTest = 0.0; vm.playedClockForTest = 0.0; vm.synthNoteOn(64)
        vm.recordPositionForTest = 2.0; vm.playedClockForTest = 2.0; vm.synthNoteOff(64)
        touch()
    }

    /** « Ma mélodie enregistrée joue dans les parties où elle n'a rien », on my own melody track too. */
    @Test
    fun aMelodyTakeOnMyOwnTrackPlaysInTheOtherParts() {
        val (vm, id) = eightTracks()
        sing(vm) { vm.recordMelodyTake() }
        assertEquals(listOf(64), vm.project.value.track(id).notes.notes.map { it.pitch }.distinct())
        assertEquals("part B plays it", 0, vm.project.value.song[1].sceneFor(SongPart.inst(id)))
    }

    /** An ordinary take stays in its part. */
    @Test
    fun control_anOrdinaryTakeStaysInItsPart() {
        val (vm, id) = eightTracks()
        vm.playingForTest = true
        sing(vm) { vm.recordTake(TakeSource.KEYS) }
        assertEquals(listOf(64), vm.project.value.track(id).notes.notes.map { it.pitch }.distinct())
        assertEquals(1, vm.project.value.song[1].sceneFor(SongPart.inst(id)))
    }
}
