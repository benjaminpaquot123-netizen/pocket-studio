package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the song plays, and an edit that touches the next part has to reach it. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeParcoursTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, with every command posted kept as (type, value, a, b). */
    private class Recorder(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val posts = java.util.concurrent.ConcurrentLinkedQueue<List<Number>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            posts += listOf(type, value, a, b)
            bench.post(target, type, value, a, b)
        }
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** [p] opened, the whole song started, the posts of the start forgotten. */
    private fun playing(engine: Recorder, p: Project): RhythmViewModel {
        NativeEngine.sink = engine
        val id = "c18-parcours-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != p.song.size) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.toggleWholeSong()
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(300)
        assertTrue("the song plays", vm.transport.value.playing)
        engine.posts.clear()
        return vm
    }

    /** Two parts of one bar: drums in both, the 303 and the first track in the second only. */
    private fun twoParts(): Project {
        val base = Project()
        val a = Scene("A", drums = base.drums.toggle(0, 0).toggle(1, 4))
        val b = Scene(
            "B",
            drums = base.drums.toggle(0, 0).toggle(1, 8),
            acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) }),
            synthNotes = NoteClip(steps = 16, notes = listOf(Note(0, 96, 60))),
        )
        return base.copy(drums = a.drums, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1)))
    }

    /** What the engine is told between [edit], made in the first part, and the second part's first steps. */
    private fun after(follow: Boolean = true, edit: (RhythmViewModel) -> Unit): List<List<Number>> {
        val engine = Recorder()
        val vm = playing(engine, twoParts())
        if (!follow) vm.setFollowSong(false)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        edit(vm)
        repeat(4) { idle(50) }
        assertEquals("the song goes on, no loop", false, vm.loopPart.value)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        val told = engine.posts.toList()
        vm.togglePlay(); idle(300)
        return told
    }

    /** CMD_ARM_SCENE_SWAP (40): the next part sent again, after that many steps; null: the old copy still waits. */
    private fun List<List<Number>>.armed(): Int? = lastOrNull { it[0] == 40 }?.get(2)?.toInt()

    /** Control: another scene chosen for the next part reaches the engine at once. */
    @Test
    fun control_aNextPartChangedReachesTheEngine() {
        assertEquals(16, after { it.setPartScene(1, SongPart.DRUMS, 0) }.armed())
    }

    @Test
    fun aNewMetreReachesTheNextPart() {
        assertEquals("the next part is sent again, after a bar of 12 steps", 12, after(follow = false) { it.setBeatsPerBar(3) }.armed())
    }

    @Test
    fun theAcidLineRemovedIsGoneFromTheNextPart() {
        assertEquals("the next part is sent again, without the 303", 16, after { it.removeAcidLine() }.armed())
    }

    @Test
    fun theFirstTrackRemovedIsGoneFromTheNextPart() {
        assertEquals("the next part is sent again, without the first track", 16, after { it.removeFirstTrack() }.armed())
    }
}
