package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import com.pocketstudio.app.record.TakeSource
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V2-056, the rest: « une prise de mélodie sur la première piste joue aussi dans les autres parties. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesFilTakeTest : RepRestesPistesBase() {
    private val beat = DrumPattern().toggle(0, 0)

    /** Eight tracks, the first an empty melody of mine with a sound I chose, and a song A then B. */
    private fun melodyOnTheFirstTrack(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        var p = Project(drums = beat, synthTrackName = "Mélodie")
        while (true) p = p.addTrack("Basse") ?: break
        vm.session.edit { p.copy(scenes = listOf(Scene("A", drums = beat), Scene("B", drums = beat)), scene = 0, song = listOf(SongPart(0), SongPart(1))) }
        vm.selectTrack(0)
        val chosen = com.pocketstudio.model.SoundLibrary.SYNTH.last()
        vm.applySynthPreset(chosen.sound, name = chosen.name)
        return vm
    }

    private fun sing(vm: RhythmViewModel, touch: () -> Unit) {
        touch()
        vm.recordPositionForTest = 0.0; vm.playedClockForTest = 0.0; vm.synthNoteOn(64)
        vm.recordPositionForTest = 2.0; vm.playedClockForTest = 2.0; vm.synthNoteOff(64)
        touch()
    }

    private fun RhythmViewModel.sung() = project.value.track(0).notes.notes.map { it.pitch }.distinct()

    @Test
    fun aMelodyTakeOnTheFirstTrackPlaysInTheOtherParts() {
        val vm = melodyOnTheFirstTrack()
        sing(vm) { vm.recordMelodyTake() }
        assertEquals(listOf(64), vm.sung())
        assertEquals("part B plays it", 0, vm.project.value.song[1].sceneFor(SongPart.inst(0)))
    }

    /** An ordinary take stays in its part. */
    @Test
    fun control_anOrdinaryTakeStaysInItsPart() {
        val vm = melodyOnTheFirstTrack()
        vm.playingForTest = true
        sing(vm) { vm.recordTake(TakeSource.KEYS) }
        assertEquals(listOf(64), vm.sung())
        assertEquals(1, vm.project.value.song[1].sceneFor(SongPart.inst(0)))
    }
}
