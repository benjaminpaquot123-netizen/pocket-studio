package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.fillAtEnd
import com.pocketstudio.model.slotLoopSteps
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * CHERCHE-18, zone « rythme »: ● while the song plays, in a part that carries on inside its loops (cut by a fill,
 * a crash or « Couper la partie »). Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePriseApresCoupeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val inst = SongPart.inst(0)

    /** A four bar melody and four bars of drums, their part once, its last bar cut off by « Fill à la fin ». */
    private fun withFill(): RhythmViewModel {
        val vm = fresh()
        vm.session.edit { p -> p.copy(drums = p.drums.withSteps(64), synthNotes = p.synthNotes.copy(steps = 64), song = listOf(SongPart(0, bars = 4))).fillAtEnd(0) }
        assertEquals("the fill takes the last bar", 2, vm.project.value.song.size)
        assertEquals("the melody carries on at its fourth bar", 3, vm.project.value.song[1].fromBars(inst))
        return vm
    }

    private fun fresh(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    /** The engine on part [index] since song step [at]: every track's loop began where the part says (setSlotOffset). */
    private fun RhythmViewModel.swapped(index: Int, at: Int) {
        val p = project.value
        songPartSwappedForTest(index, IntArray(LiveSlots.COUNT * 3) { i ->
            when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> at - p.song[index].fromBars(LiveSlots.key(i / 3)) * p.stepsPerBar }
        })
    }

    private fun RhythmViewModel.playNote(from: Double, to: Double) {
        recordPositionForTest = from
        recordNoteOn(60, 0.8f)
        recordPositionForTest = to
        recordNoteOff(60)
    }

    @Test
    fun aNotePlayedOverTheFillIsWrittenInTheBarHeard() {
        val vm = withFill()
        vm.toggleRecord()
        vm.swapped(0, 0)
        vm.swapped(1, 48)
        vm.playNote(2.0, 4.0)
        assertEquals("bar 4 of the melody", listOf(Note(50 * 24, 48, 60, 0.8f)), vm.project.value.allScenes[0].synthNotes.notes)
    }

    @Test
    fun control_aNotePlayedBeforeTheFillIsWrittenInTheBarHeard() {
        val vm = withFill()
        vm.toggleRecord()
        vm.swapped(0, 0)
        vm.playNote(18.0, 20.0)
        assertEquals("bar 2 of the melody", listOf(Note(18 * 24, 48, 60, 0.8f)), vm.project.value.allScenes[0].synthNotes.notes)
    }

    @Test
    fun aPadHitInAPartThatCarriesOnIsWrittenInTheBarHeard() {
        val vm = fresh()
        vm.session.edit { p -> p.copy(drums = p.drums.withSteps(64), song = listOf(SongPart(0, bars = 1), SongPart(0, bars = 3, from = mapOf(SongPart.DRUMS to 1)))) }
        val lane = (0 until 16).first { l -> vm.project.value.drums.lanes[l].hits.isEmpty() }
        vm.toggleRecord()
        vm.swapped(0, 0)
        vm.swapped(1, 16)
        vm.recordPositionForTest = 2.0
        vm.hitPad(lane)
        assertEquals("bar 2 of the drums", setOf(18), vm.project.value.allScenes[0].drums.lanes[lane].hits.keys)
    }

    /** The assistant's own song: a piece that carries on inside a melody's loop, no gesture from the user. */
    @Test
    fun aNotePlayedOverTheAssistantsSongIsWrittenInTheBarHeard() {
        val style = StarterWizard.style("retro_techno")!!
        val made = StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, StarterWizard.Mood.Dark,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
        val vm = fresh()
        vm.session.edit { made }
        val p = vm.project.value
        val id = p.tracks.first().id
        val key = SongPart.inst(id)
        fun offset(i: Int) = p.song[i].fromBars(key) * p.stepsPerBar % p.slotLoopSteps(key, p.song[i].sceneFor(key))
        val index = p.song.indices.first { p.song[it].plays(key) && offset(it) != 0 }
        val scene = p.song[index].sceneFor(key)
        fun notes() = vm.project.value.allScenes[scene].trackNotes[id]!!.notes
        vm.selectTrack(id)
        vm.toggleRecord()
        vm.swapped(index, 64)
        // A pitch the melody does not use, so that nothing already written is replaced.
        val before = notes().size
        vm.recordPositionForTest = 2.0
        vm.recordNoteOn(37, 0.8f)
        vm.recordPositionForTest = 4.0
        vm.recordNoteOff(37)
        assertEquals("one note written", before + 1, notes().size)
        assertEquals("the step of the melody heard", offset(index) + 2, notes().single { it.pitch == 37 }.start / 24)
    }
}
