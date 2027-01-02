package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-89 (C18-rythme-312): a kept sound replaced by another can be brought back. */
@RunWith(RobolectricTestRunner::class)
class C18t89KeptReplacedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()
    private var opened: RhythmViewModel? = null

    @After
    fun tearDown() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18o-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        opened = vm
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(50)
        }
        idle(300)
        return vm
    }

    /** « Ma basse » kept, then another sound: [again] keeps it over « Ma basse », or renames another kept sound to it. */
    private fun replaced(byRename: Boolean) {
        val vm = open(Project())
        vm.saveSynthFavorite("Ma basse")
        val first = vm.favorites.value.synth.single { it.name == "Ma basse" }.sound
        vm.setSynthParam(0, if (first.with(0, 0.41f) == first) 0.73f else 0.41f)
        vm.saveSynthFavorite(if (byRename) "Autre basse" else "Ma basse")
        if (byRename) vm.renameSynthFavorite(vm.favorites.value.synth.indexOfFirst { it.name == "Autre basse" }, "Ma basse")
        assertEquals("the app asks", "Ma basse", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("Ma basse")
        assertFalse("replaced", first == vm.favorites.value.synth.single { it.name == "Ma basse" }.sound)
        assertTrue("no « Annuler » after « Remplacer »: the first sound is lost", vm.canUndoFavoriteDelete)
        vm.undoFavoriteDelete()
        assertEquals(first, vm.favorites.value.synth.single { it.name == "Ma basse" }.sound)
    }

    @Test
    fun aKeptSoundReplacedByAnotherCanBeBroughtBack() = replaced(byRename = false)

    @Test
    fun control_aKeptSoundReplacedByARenameCanBeBroughtBack() = replaced(byRename = true)

}
