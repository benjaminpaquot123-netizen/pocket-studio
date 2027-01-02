package com.pocketstudio.app.session

import com.pocketstudio.app.ui.playPosition
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongLength
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.songBars
import org.junit.Assert.assertEquals
import org.junit.Test

/** SEA-69: « Le nombre de mesures est le même sur Structure, la Ligne du temps, la bande de lecture et « Mes projets ». » */
class RepMorceauBarsTest {

    private fun structure(p: Project): Int {
        val ui = SessionScreenUi(
            scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = p.scene, pending = null, song = p.song, songIndex = -1,
            playing = false, tempoBpm = p.tempoBpm, beatsPerBar = p.beatsPerBar, partSteps = p.song.map { p.partSteps(it) },
        )
        // The Structure's own total, and its clock's (the steps of its parts).
        assertEquals(ui.song.sumOf { ui.barsOf(it) } * ui.stepsPerBar, ui.partLengths.sum())
        return ui.song.sumOf { ui.barsOf(it) }
    }

    @Test
    fun oneCountOnEveryScreen() {
        var seen = 0
        for (beats in Project.MIN_BEATS..Project.MAX_BEATS) for (steps in listOf(12, 16, 20, 32, 48, 64)) {
            val base = Project(drums = DrumPattern(steps = steps).toggle(0, 0), synthNotes = NoteClip(steps, listOf(Note(0, 24, 60))))
                .copy(beatsPerBar = beats).sanitized().copySceneTo(1)
            val songs = listOf(
                listOf(SongPart(0, 1)), listOf(SongPart(0, 3), SongPart(1, 4)),
                listOf(SongPart(0, 1, bars = 3), SongPart(1, 2), SongPart(0, 1, bars = 5)),
            )
            for (song in songs) {
                val p = base.copy(song = song).sanitized()
                val counts = listOf(
                    "Structure" to structure(p), "Ligne du temps" to p.songBars, "Mes projets" to SongLength.of(p).bars,
                    "bande de lecture" to playPosition(p, playing = true, songIndex = 0, bar = 0, playFrom = 0, loopPart = false)!!.bars,
                )
                assertEquals("$beats/4, $steps steps, ${p.song}: $counts", 1, counts.map { it.second }.toSet().size)
                seen++
            }
        }
        assertEquals(true, seen > 30)
    }
}
