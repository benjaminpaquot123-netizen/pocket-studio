package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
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

/** CHERCHE-18, zone « rythme »: the next part borrows a track of the part on screen, and that track is edited while the song plays. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeAttenteTest {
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
        val id = "c18-attente-${System.nanoTime()}"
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

    /** Two scenes of one bar, played as [song]. */
    private fun project(song: List<SongPart>): Project {
        val base = Project()
        val a = Scene("A", drums = base.drums.toggle(0, 0).toggle(1, 4))
        val b = Scene("B", drums = base.drums.toggle(0, 0).toggle(1, 8))
        return base.copy(drums = a.drums, scenes = listOf(a, b), song = song)
    }

    /** « rester sur ma partie »: a hit added to A during its turn; the steps the next part is armed again with, null when its old copy still waits. */
    private fun armedAfterAHit(vararg song: SongPart): Int? {
        val engine = Recorder()
        val vm = playing(engine, project(song.toList()))
        vm.setFollowSong(false)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        engine.posts.clear()
        val before = vm.project.value.drums
        vm.toggleStep(2)
        repeat(6) { idle(50) }
        assertTrue("the hit is in A", vm.project.value.drums != before)
        assertEquals("the song goes on, no loop", false, vm.loopPart.value)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        val told = engine.posts.toList()
        vm.togglePlay(); idle(300)
        return told.lastOrNull { it[0] == 40 }?.get(2)?.toInt()  // CMD_ARM_SCENE_SWAP
    }

    /** Control: A comes back right after itself, its waiting copy gets the hit. */
    @Test
    fun control_theSamePartNextGetsTheHit() {
        assertEquals(16, armedAfterAHit(SongPart(0), SongPart(0)))
    }

    /** B next, with the drums of A (« Changer de partie… » on its drums). */
    @Test
    fun aNextPartWithTheDrumsOfThisOneGetsTheHit() {
        assertEquals("the next part is sent again, with the hit", 16, armedAfterAHit(SongPart(0), SongPart(1, play = mapOf(SongPart.DRUMS to 0))))
    }
}
