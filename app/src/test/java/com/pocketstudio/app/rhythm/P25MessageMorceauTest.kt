package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** V2-314: « Je lance tout le morceau comme demandé : le message disparaît. » */
@RunWith(RobolectricTestRunner::class)
class P25MessageMorceauTest {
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

    private val asked get() = tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau.")

    private fun song() = open(Project(song = listOf(SongPart(0), SongPart(0)), drums = DrumPattern().toggle(0, 0)))

    @Test
    fun playingTheWholeSongTakesTheMessageAway() {
        val vm = song()
        vm._notice.value = asked
        vm.toggleWholeSong()
        assertTrue("witness: the song plays", vm.transport.value.playing)
        assertNull(vm.notice.value)
        vm.stop()
        pass(500)
    }

    /** Any other message stays until it is closed. */
    @Test
    fun control_anotherMessageStays() {
        val vm = song()
        vm._notice.value = "Autre chose"
        vm.toggleWholeSong()
        assertEquals("Autre chose", vm.notice.value)
        vm.stop()
        pass(500)
    }
}
