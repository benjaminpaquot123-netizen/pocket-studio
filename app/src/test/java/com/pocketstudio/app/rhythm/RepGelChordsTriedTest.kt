package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.model.ChordTrack
import com.pocketstudio.model.DrumArrangement
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** REP-GEL, S-59-1: a shared crash written apart by chords only tried is one again once they are left. Green before the correction too. */
@RunWith(RobolectricTestRunner::class)
class RepGelChordsTriedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun song(): Project {
        val style = StarterWizard.style("trap")!!
        val p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }).sanitized()
        val lane = StudioDrums.LANE_808
        val (one, two) = p.song.map { it.scene }.distinct().filter { p.allScenes[it].drums.lanes[lane].hits.isNotEmpty() }.take(2)
        val copy = p.allScenes[one].let { s ->
            s.copy(label = DrumArrangement.CRASH_LABEL, chords = emptyList(), drums = s.drums.copy(steps = p.stepsPerBar, lanes = s.drums.lanes.mapIndexed { i, l ->
                l.copy(length = 0, hits = if (i == lane) mapOf(0 to Hit(0.9f)) else emptyMap()) }))
        }
        val play = mapOf(SongPart.DRUMS to p.allScenes.size)
        // One bar each: a progression gives them two different chords.
        return p.copy(scenes = p.allScenes.map { it.copy(chords = emptyList()) } + copy, song = listOf(SongPart(one, play = play), SongPart(two, play = play, from = mapOf(SongPart.inst(0) to 1)))).sanitized()
    }

    @Test
    fun control_chordsTriedThenLeftLeaveOneCrash() {
        val vm = screens.open { RhythmViewModel(app) }
        vm.session.edit { song() }
        val before = vm.project.value
        vm.tryProgression(Progression.Pop)
        assertTrue("the try wrote the crash apart", vm.project.value.allScenes.size > before.allScenes.size)
        // Something else changes meanwhile: it stays, the chords and their crash go.
        vm.session.edit { it.copy(tempoBpm = before.tempoBpm + 1) }
        vm.cancelChords()
        val after = vm.project.value
        assertEquals(before.song, after.song)
        assertEquals(before.allScenes.size, after.allScenes.size)
        assertEquals(before.allScenes, after.allScenes)
        assertEquals(before.tempoBpm + 1, after.tempoBpm, 0.0)
        assertEquals(before.mixer, after.mixer)
        assertEquals(before.automation, after.automation)
        assertEquals(before.metreBefore, after.metreBefore)
        assertEquals(ChordTrack.chordsOf(before, 0), ChordTrack.chordsOf(after, 0))
    }
}
