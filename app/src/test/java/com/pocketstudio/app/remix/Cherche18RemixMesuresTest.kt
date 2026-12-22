package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scale
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongPlace
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone remix (red tests, nothing repaired): a passage of N bars makes a song of N bars; the empty 303 takes the song's key. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMesuresTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() = com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-mesures-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        }
        return vm
    }

    private fun song(bpm: Double, firstBeat: Double) =
        StemSet(File(app.filesDir, "stems/passage"), "Ma chanson", 200.0, 1L, SongInfo(bpm = bpm, firstBeat = firstBeat, root = 5, minor = true))

    /** « Seulement un passage », « 8 mesures », in an empty project: how many bars the song it makes has. */
    private fun barsOfEight(bpm: Double, firstBeat: Double, fromBar: Int, beatsPerBar: Int = 4): Int {
        val vm = open(Project(beatsPerBar = beatsPerBar))
        vm.useSong(song(bpm, firstBeat), null, SongImport(takeTempo = true, setKey = true, place = SongPlace.Passage, fromBar = fromBar, bars = 8))
        return vm.project.value.song.single().bars!!
    }

    @Test
    fun eightBarsAt110MakeASongOfEightBars() = assertEquals(8, barsOfEight(110.0, 0.0, fromBar = 8))

    @Test
    fun eightBarsMakeASongOfEightBarsWhateverTheTempo() {
        val wrong = (80..175).filter { barsOf(it.toDouble()) != 8 }
        assertTrue("not 8 bars at ${wrong.size} tempos of 96: $wrong", wrong.isEmpty())
    }

    private var shared: RhythmViewModel? = null
    private fun barsOf(bpm: Double): Int {
        val vm = shared ?: open(Project()).also { shared = it }
        vm.useSong(song(bpm, 0.37), null, SongImport(takeTempo = true, setKey = true, place = SongPlace.Passage, fromBar = 8, bars = 8))
        return vm.project.value.song.single().bars!!.also { vm.undo() }
    }

    @Test
    fun control_eightBarsAt120MakeASongOfEightBars() = assertEquals(8, barsOfEight(120.0, 0.0, fromBar = 8))

    @Test
    fun inThreeBeatsABarEightBarsMakeASongOfEightBars() = assertEquals(8, barsOfEight(120.0, 0.0, fromBar = 0, beatsPerBar = 3))

    @Test
    fun theEmpty303StartsFromTheSongsKey() {
        val vm = open(Project())
        vm.useSong(song(120.0, 0.0), null, SongImport(takeTempo = true, setKey = true))
        assertEquals(5, vm.project.value.harmony.root)
        assertEquals("the empty 303's base note", 5, vm.project.value.acid.root % 12)
    }

    @Test
    fun theEmpty303StartsFromTheSongsKeyFromHome() {
        val p = RemixFromHome.projectFor(song(120.0, 0.0), RemixWay.Build)
        assertEquals(5, p.harmony.root)
        assertEquals("the empty 303's base note", 5, p.acid.root % 12)
    }

    @Test
    fun control_theEmpty303StartsFromTheKeyChosenByHand() {
        val vm = open(Project())
        vm.setHarmony(Harmony(5, Scale.Minor))
        assertEquals(5, vm.project.value.acid.root % 12)
    }
}
