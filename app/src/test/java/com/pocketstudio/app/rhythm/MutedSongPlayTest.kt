package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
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

/**
 * RESTES-D, REV-23: « Une piste coupée, morceau lancé : elle reste muette jusqu'au bout. »
 * The song plays over three parts with no touch: a track switched off (in the parts, or its strip in Mix)
 * never comes back at a part change.
 */
@RunWith(RobolectricTestRunner::class)
class MutedSongPlayTest {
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
        val id = "muted-song-${System.nanoTime()}"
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

    /** Three parts of 16 steps at 120 BPM (2 s each): 5 s in, the song is in its third part. */
    private fun playThrough(vm: RhythmViewModel) {
        repeat(50) { idle(100) }
        assertTrue("the song still plays", vm.transport.value.playing)
        assertEquals("the song reached its third part", 2, vm.sessionUi.value.songIndex)
    }

    @Test
    fun drumsMutedInThePartsStaySilentOverTheWholeSong() {
        val engine = Recorder()
        val base = Project()
        val p = base.copy(drums = base.drums.toggle(0, 0).toggle(0, 8))
            .copy(song = List(3) { SongPart(0, muted = setOf(SongPart.DRUMS)) })
        val vm = playing(engine, p)
        playThrough(vm)
        // CMD_SET_DRUM_HIT (10): velocity in value. The part changes did push the drum pattern (the check below means something).
        assertTrue("a part change pushed the drums", engine.posts.any { it[0] == 10 })
        val heard = engine.posts.filter { it[0] == 10 && (it[1] as Float) > 0f }
        assertTrue("the muted drums get no hit at a part change: $heard", heard.isEmpty())
        vm.togglePlay(); idle(300)
    }

    @Test
    fun aStripMutedInMixStaysMutedOverTheWholeSong() {
        val engine = Recorder()
        val base = Project()
        val ch = Mixer.padChannel(0)
        val muted = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = true) else c })
        val p = base.copy(drums = base.drums.toggle(0, 0).toggle(0, 8), mixer = muted).copy(song = List(3) { SongPart(0) })
        val vm = playing(engine, p)
        playThrough(vm)
        // CMD_CHANNEL_MUTE (22): 0 in value gives the strip its sound back.
        val unmuted = engine.posts.filter { it[0] == 22 && it[2] == ch && (it[1] as Float) == 0f }
        assertTrue("the muted strip is never unmuted at a part change: $unmuted", unmuted.isEmpty())
        assertTrue("still muted in the project", vm.project.value.mixer.channels[ch].mute)
        vm.togglePlay(); idle(300)
    }
}
