package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** V1-159: « L'assistant crée mon morceau : la lecture démarre à la mesure 1, ou un mot dit pourquoi elle part ailleurs. » */
@RunWith(RobolectricTestRunner::class)
class P25DepartAvantDropTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "p25-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    /** Twelve times the first scene, « Montée », then [last], on bar 14. */
    private fun song(last: String): RhythmViewModel = open(Project()).apply {
        toggleHit(0, 0)
        duplicateScene()
        toggleHit(0, 4)
        duplicateScene()
        toggleHit(0, 8)
        renameScene(1, "Montée")
        renameScene(2, last)
        selectScene(0)
        repeat(12) { addSongPart(0) }
        addSongPart(1)
        addSongPart(2)
        dismissNotice()
    }

    /** Started a few bars before the Drop: the bar and the reason are said. */
    @Test
    fun aStartBeforeTheDropIsSaid() {
        val vm = song("Drop")
        val start = FirstListen.startPart(vm.project.value)
        assertTrue("witness: not from bar 1", start > 0)
        val bar = vm.project.value.songStepOf(start) / vm.project.value.stepsPerBar + 1
        vm.listenFromDrop()
        val said = vm.notice.value.orEmpty()
        assertTrue("« $said » does not say bar $bar", Regex("""\b$bar\b""").containsMatchIn(said))
        assertTrue("« $said » does not say why", "Drop" in said)
        vm.stop()
        pass(500)
    }

    /** From bar 1: nothing to explain. */
    @Test
    fun control_aStartOnBarOneSaysNothing() {
        val vm = song("Couplet")
        assertEquals(0, FirstListen.startPart(vm.project.value))
        vm.listenFromDrop()
        assertNull(vm.notice.value)
        vm.stop()
        pass(500)
    }
}
