package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.songStepOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import kotlin.math.abs

/** Lot C18T-11 (C18-remix-113, 114, 115): a song brought in with its parts made bricks, as the sheet proposes it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t11SongEndTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(p: Project): RhythmViewModel {
        val id = "end-" + System.nanoTime()
        store.save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        val end = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != id) {
            check(System.currentTimeMillis() < end) { "the project never opened" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        }
        return vm
    }

    /** Four stems of [seconds] of a square wave, loud from 16 s to 64 s, soft around. */
    private fun song(seconds: Double): StemSet {
        val dir = File(app.filesDir, "stems/fin-" + System.nanoTime()).apply { mkdirs() }
        val rate = 44_100
        val frames = (seconds * rate).toInt()
        for (s in listOf("drums", "bass", "other", "vocals")) {
            val data = ByteBuffer.allocate(44 + frames * 4).order(ByteOrder.LITTLE_ENDIAN)
            data.put("RIFF".toByteArray()).putInt(36 + frames * 4).put("WAVEfmt ".toByteArray()).putInt(16)
                .putShort(3).putShort(1).putInt(rate).putInt(rate * 4).putShort(4).putShort(32)
                .put("data".toByteArray()).putInt(frames * 4)
            for (i in 0 until frames) {
                val loud = i / rate in 16 until 64
                data.putFloat((if (loud) 0.4f else 0.05f) * (if (i / 100 % 2 == 0) 1 else -1))
            }
            RandomAccessFile(File(dir, "$s.wav"), "rw").use { it.write(data.array()) }
        }
        return StemSet(dir, "Chanson", seconds, 1L, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    private val sections = listOf(SongSection("Intro", 0, 8, 0), SongSection("Refrain", 8, 32, 1), SongSection("Fin", 40, 8, 2))

    /** The song put into the project with what the sheet proposes, nothing touched. */
    private fun RhythmViewModel.bring(set: StemSet, parts: List<SongSection>) = apply {
        useSong(set, null, SongImport.defaults(project.value), parts)
    }

    @Test
    fun control_aSongEndingOnABarIsWhole() {
        val vm = open(Project(tempoBpm = 120.0)).bring(song(96.0), sections)
        assertEquals(3, vm.project.value.song.size)
        assertEquals("said: ${vm.notice.value}", 0, vm.project.value.remixOverrunSeconds())
    }

    /** 96.6 s: 48 bars and a third of one, as the app itself finds its parts. */
    @Test
    fun theEndOfASongWhosePartsBecameBricksIsNotCut() {
        val set = song(96.6)
        val found = SongEnergy.sections(set)
        assertTrue("the parts are found: $found", found.isNotEmpty())
        val vm = open(Project(tempoBpm = 120.0)).bring(set, found)
        assertTrue("bricks made: ${vm.project.value.song}", vm.project.value.song.isNotEmpty())
        val said = vm.notice.value
        assertTrue("said: $said", said == null || "sa fin sera coupée" !in said)
        assertEquals(0, vm.project.value.remixOverrunSeconds())
    }

    /** Three beats a bar: « Fin » is at 80 s of the song, step 640 at 120 BPM. */
    @Test
    fun inThreeBeatsABarTheBricksFallOnThePartsOfTheSong() {
        val vm = open(Project(tempoBpm = 120.0, beatsPerBar = 3)).bring(song(96.0), sections)
        val p = vm.project.value
        assertEquals("the parts: ${p.song}", 3, p.song.size)
        assertTrue("« Fin » starts at step ${p.songStepOf(2)}", abs(p.songStepOf(2) - 640) <= p.stepsPerBar)
    }

    @Test
    fun inThreeBeatsABarTheSongIsWhole() {
        val vm = open(Project(tempoBpm = 120.0, beatsPerBar = 3)).bring(song(96.0), sections)
        assertEquals("said: ${vm.notice.value}", 0, vm.project.value.remixOverrunSeconds())
    }

    /** 6:40 at 180 BPM: 300 bars, more than one part can hold, but the song's own parts hold them all. */
    @Test
    fun theSheetDoesNotAnnounceACutTheBricksAvoid() {
        val set = StemSet(File("x"), "Chanson", 400.0, 0L, SongInfo(bpm = 180.0, firstBeat = 0.0))
        val parts = listOf(SongSection("Intro", 0, 100, 0), SongSection("Refrain", 100, 100, 1), SongSection("Fin", 200, 100, 2))
        val vm = open(Project(tempoBpm = 120.0))
        val choice = SongImport.defaults(vm.project.value)
        val said = importNotes(set, vm.project.value, choice)
        vm.useSong(set, null, choice, parts)
        assertEquals("nothing is cut", 0, vm.project.value.remixOverrunSeconds())
        assertTrue("said: $said", said.none { "sera coupée" in it })
    }
}
