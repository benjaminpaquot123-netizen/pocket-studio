package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot REP-RVM, the share and Pad Live's first pads.
 * T12-02: « Annuler pendant un partage l'arrête et je reviens à l'écran précédent. »
 * T12-56: « Pad Live ne reste jamais sur “Préparation…” : il s'ouvre ou dit pourquoi. »
 * T12-81: « Exporter n'allume pas “Annuler”. »
 */
@RunWith(RobolectricTestRunner::class)
class RepRvmExportTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val rendering = CountDownLatch(1)
    private val letGo = CountDownLatch(1)

    /** The engine as far as a share needs it: its render waits until the test lets it go. */
    private inner class Held : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            File(path).writeText("half a song")
            rendering.countDown()
            letGo.await(60, TimeUnit.SECONDS)
            return ExportResult.Cancelled
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val opened = ArrayList<RhythmViewModel>()

    @After
    fun end() {
        // A share still going when its test ends meets the real engine once the stand-in is gone (red one time in three).
        val shareLeft = opened.any { it.export.value.running }
        letGo.countDown()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        assertFalse("the share outlives its test", shareLeft)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project = Project(name = "Avant", song = listOf(SongPart(0)))): RhythmViewModel {
        val id = "rep-rvm-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        NativeEngine.sink = Held()
        val vm = RhythmViewModel(app).also { opened += it }
        waitUntil("the project never opened") { vm.project.value.name == p.name }
        return vm
    }

    /**
     * The share's render has begun, and the screen's state says so. The render may begin before the looper's first turn
     * (9 times in 60, 23 on a loaded machine), while `export` follows the share one turn later: read at once, it still
     * said « no share » (« its window is shown » red), and a wait for the share's end ended before it.
     */
    private fun untilItRenders() {
        waitUntil("the share never rendered") { rendering.count == 0L }
        idle()
    }

    /** « Annuler », then the end of the share: a test that leaves one going hands it the real engine ([end]). */
    private fun stopTheShare(vm: RhythmViewModel) {
        vm.cancelExport()
        letGo.countDown()
        waitUntil("the share never stopped") { !vm.export.value.running }
    }

    private fun filesOnDisk() = app.filesDir.walkTopDown().plus(app.cacheDir.walkTopDown())
        .plus(app.getExternalFilesDir(null)?.walkTopDown() ?: emptySequence())
        .filter { it.isFile && it.readText() == "half a song" }.toList()

    @Test
    fun cancelDuringAShareStopsItAndClosesItsWindow() {
        val vm = open()
        vm.shareSong()
        untilItRenders()
        assertTrue("its window is shown", vm.export.value.sharing && vm.export.value.running)
        vm.cancelExport()
        assertFalse("the window closes at once: the screen before is back", vm.export.value.sharing)
        letGo.countDown()
        waitUntil("the share never stopped") { !vm.export.value.running }
        idle(1_000)
        assertFalse(vm.export.value.sharing)
        assertNull("a cancel is no error", vm.export.value.error)
        assertEquals("nothing to share", emptyList<File>(), vm.export.value.files)
        assertEquals("its half file is gone", emptyList<File>(), filesOnDisk())
    }

    @Test
    fun aShareLeavesUndoUnlit() {
        val vm = open()
        vm.shareSong()
        untilItRenders()
        assertFalse(vm.session.canUndo.value)
        stopTheShare(vm)
        assertFalse(vm.session.canUndo.value)
    }

    @Test
    fun aNameTypedWhenSharingLeavesUndoUnlit() {
        val vm = open()
        // What « Partager » does with a name typed (ShareSheet): the project renamed, then shared under that name.
        // Lot P-03, M-06-6: « Je touche deux fois vite : mon morceau n'est renommé qu'une fois, avec le bon nom. »
        vm.renameForSharing("Mon tube")
        vm.shareSong(title = "Mon tube")
        assertEquals("Mon tube", vm.project.value.name)
        assertFalse("sharing lights no « Annuler »", vm.session.canUndo.value)
        untilItRenders()
        stopTheShare(vm)
    }

    @Test
    fun anOlderEditUndoneKeepsTheSharedName() {
        val vm = open()
        vm.setTempo(91.0)
        val depth = vm.session.undoDepth
        vm.renameForSharing("Mon tube")  // P-03, M-06-6: as « Partager » does, whatever the time it takes
        vm.shareSong(title = "Mon tube")
        assertEquals(depth, vm.session.undoDepth)
        untilItRenders()
        // T18-06: undone while the share goes on. Once cancelled, V2-041 decides: « Je tape un nom, je partage puis
        // j'annule : le morceau garde son ancien nom. » (T1806PartageAnnuleTest#anEditUndoneAfterTheCancelKeepsTheOldName).
        vm.undo()
        assertEquals("Mon tube", vm.project.value.name)
        assertFalse(vm.project.value.tempoBpm == 91.0)
        stopTheShare(vm)
    }

    @Test
    fun aRenameByHandStaysAnUndoStep() {
        val vm = open()
        vm.renameProject("Un")
        vm.renameProject("Deux")
        idle(5_000)
        assertEquals("two renames, two steps", 2, vm.session.undoDepth)
        vm.undo()
        assertEquals("Un", vm.project.value.name)
        vm.undo()
        assertEquals("Avant", vm.project.value.name)
    }

    @Test
    fun aRenameMadeWellBeforeASharingStaysAnUndoStep() {
        val vm = open()
        vm.renameProject("Mon tube")
        Thread.sleep(700)
        vm.shareSong(title = "Mon tube")
        assertTrue(vm.session.canUndo.value)
        untilItRenders()
        stopTheShare(vm)
        vm.undo()
        assertEquals("Avant", vm.project.value.name)
    }

    private fun failed(vm: RhythmViewModel) = (vm.sampleTask.value as? SampleTask.Failed)?.message

    @Test
    fun padsThatCannotBeMadeSayWhy() {
        val vm = open()
        vm.fillLiveStarter { throw IllegalStateException("no sound") }
        waitUntil("« Préparation… » stayed") { !vm.liveStarting.value && failed(vm) != null }
        assertTrue(failed(vm)!!.isNotBlank())
    }

    @Test
    fun padsThatNeverComeDoNotHoldPadLive() {
        val vm = open()
        vm.fillLiveStarter { kotlinx.coroutines.awaitCancellation() }
        waitUntil("the set never started") { vm.liveStarting.value }
        // Two minutes on the app's clock.
        repeat(1_200) { idle(100) }
        waitUntil("« Préparation… » stayed") { !vm.liveStarting.value }
        assertTrue("said why", failed(vm).orEmpty().isNotBlank())
    }

    @Test
    fun padsAskedAgainForgetWhyTheyFailed() {
        val vm = open()
        vm.fillLiveStarter { throw IllegalStateException("no sound") }
        waitUntil("« Préparation… » stayed") { !vm.liveStarting.value && failed(vm) != null }
        val again = kotlinx.coroutines.CompletableDeferred<Unit>()
        vm.fillLiveStarter { again.await(); emptyMap() }
        assertTrue("prepared again", vm.liveStarting.value)
        assertNull("the old failure is no longer shown", failed(vm))
        again.complete(Unit)
        waitUntil("« Préparation… » stayed") { !vm.liveStarting.value }
        assertNull(failed(vm))
    }
}
