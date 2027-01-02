package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertTrue
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** What the tests of this lot share: a project saved, opened and heard by an engine that only notes what it is told. */
abstract class RepRestesPistesBase {
    protected val app: Application = ApplicationProvider.getApplicationContext()

    internal class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        var from: Int? = null
        var inSong = false
        var mark: Pair<Int, Int>? = null
        /** Curve points sent to what plays now (those of the part waiting are not kept). */
        val points = ArrayList<Float>()
        private var staging = false
        val playing get() = strips.playing
        fun heardPad(lane: Int) = strips.heardPad(lane)
        fun heardTrack(ch: Int) = strips.heardTrack(ch)
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == AloneListenVmTest.TRANSPORT) {
                from = b.takeIf { value > 0.5f }
                inSong = value > 0.5f && b >= 0
            }
            if (target == 0L && type == 75) mark = (a to value.toInt()).takeIf { a > 0 }  // CMD_MARK_SONG
            if (target == 0L && type == 40 && a < 0 && b == 3) inSong = false  // CMD_ARM_SCENE_SWAP, out of the song
            if (target == 0L && type == 39) staging = value > 0.5f  // CMD_STAGING
            if (target == 0L && type == 38 && !staging) points += value  // CMD_AUTOMATION_POINT
            strips.post(target, type, value, a, b)
        }
    }

    internal val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    protected fun pass(ms: Long = 100) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    protected fun open(p: Project): RhythmViewModel {
        val id = "rrp-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        pass()
        return vm
    }

    protected fun end(vm: RhythmViewModel) {
        vm.stop()
        pass(500)
    }
}
