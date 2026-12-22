package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** T15-R2 (lot REP-COUPE): cutting the song of the open project mutes none of its parts. */
@RunWith(RobolectricTestRunner::class)
class RepCoupeSongKeepsPlayingTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        CutShelfStore.forget()
        File(app.filesDir, "atelier").deleteRecursively()
    }

    @After
    fun tearDown() {
        CutShelfStore.forget()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    @Test
    fun cuttingTheProjectsSongMutesNothing() {
        val id = "rep-coupe-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(tempoBpm = 120.0).sanitized().copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        val dir = StemStore.dirFor(app, "repA").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val song = StemStore.commit(dir, "Chanson A", 30.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        vm.useSong(song)
        val heard = List(4) { false }
        assertEquals(heard, vm.project.value.remix.stems.map { it.mute })
        val m = openCutModel(StemBoardUi(song.id, song.name, 30L * BOARD_RATE, 120.0, 0.0, vm.boardPeaks), vm.stemBoard).apply { mode = AutoCut.Phrases }
        val before = vm.project.value
        m.cursor = 500_000
        assertTrue(m.cutHere())
        vm.closeApart()
        val after = vm.project.value
        assertEquals("the cut muted parts", heard, after.remix.stems.map { it.mute })
        assertEquals("the cut changed the song's sound", before.remix.stems, after.remix.stems)
        assertEquals("the cut changed another part of the project", before.copy(remix = after.remix, songCuts = after.songCuts), after)
    }
}
