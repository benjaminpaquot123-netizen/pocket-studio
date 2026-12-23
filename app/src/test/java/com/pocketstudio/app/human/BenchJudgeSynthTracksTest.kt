package com.pocketstudio.app.human

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Tour 18 (JUGE-PISTES): « Le juge compte les pistes de synthé du projet que le testeur a ouvert. » The facts the judge
 * reads (etat/resume.json, synth_tracks) held the notes of the part shown only: a tester who wrote in part A and ended on
 * an empty part B had « aucune piste de synthé avec des notes ».
 */
@RunWith(RobolectricTestRunner::class)
class BenchJudgeSynthTracksTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun theNotesOfEveryPartAreCountedNotOnlyThePartShown() {
        val melody = NoteClip(notes = listOf(Note(start = 0, length = 24, pitch = 60), Note(start = 48, length = 24, pitch = 64)))
        val start = Project(name = "Deux parties", tracks = listOf(InstrumentTrack(1, "Basse")))
        val blank = start.allScenes.single()
        val written = blank.copy(synthNotes = melody, trackNotes = mapOf(1 to melody))
        // Part B, empty, is the one shown at the end.
        val project = start.copy(scenes = listOf(written, blank), scene = 1)
        ProjectStore(File(app.filesDir, "projects")).save("p1", project)

        val seat = File(app.cacheDir, "seat-judge").apply { deleteRecursively(); mkdirs() }
        SeatState.save(app, null, seat, emptyList())

        val tracks = JSONObject(File(seat, "etat/resume.json").readText()).getJSONArray("projects").getJSONObject(0).getJSONArray("synth_tracks")
        val notes = (0 until tracks.length()).associate { tracks.getJSONObject(it).let { t -> t.getString("name") to t.getInt("notes") } }
        assertEquals("both synth tracks of part A are counted", mapOf(start.synthTrackName to 2, "Basse" to 2), notes)
    }
}
