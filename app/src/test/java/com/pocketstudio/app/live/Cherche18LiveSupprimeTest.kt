package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** CHERCHE-18, zone live: an empty brick taken out while the song plays, then Annuler and Rétablir. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveSupprimeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var last: RhythmViewModel? = null

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun quiet() {
        last?.playingForTest = false
        last?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun onRow(step: Int) = IntArray(LiveSlots.COUNT * 3) { i -> when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> step } }

    /** « Intro », « Vide » (empty), « Drop »; the song Intro, Drop; Drop is heard, « Vide » is shown. */
    private fun dropHeardWhileTheEmptyBrickIsShown(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        last = vm
        vm.session.edit { p ->
            val a = p.copy(drums = p.drums.toggle(0, 0)).sanitized().renameScene(0, "Intro")
            val b = a.switchScene(1).renameScene(1, "Vide")
            val c = b.switchScene(2).let { it.copy(drums = it.drums.toggle(1, 4)) }.sanitized().renameScene(2, "Drop")
            c.switchScene(0).copy(song = listOf(SongPart(0), SongPart(2))).sanitized()
        }
        vm.playingForTest = true
        vm.setFollowSong(false)
        vm.selectScene(1)
        vm.songPartSwappedForTest(1, onRow(16))
        assertEquals("Drop is heard", 1, vm.sessionUi.value.songIndex)
        return vm
    }

    @Test
    fun undoingTheRemovalOfAnEmptyBrickKeepsTheSongGoing() {
        val vm = dropHeardWhileTheEmptyBrickIsShown()
        vm.removeEmptyScene(1)
        assertEquals("the removal keeps the place", 1, vm.sessionUi.value.songIndex)
        vm.undo()
        assertEquals("Drop", vm.project.value.allScenes[2].label)
        assertEquals("the song still plays its second part", 1, vm.sessionUi.value.songIndex)
    }

    @Test
    fun removingItKeepsTheSongGoing() {
        val vm = dropHeardWhileTheEmptyBrickIsShown()
        vm.removeEmptyScene(1)
        assertEquals(1, vm.sessionUi.value.songIndex)
    }

    /** Witness: the same undo after a brick moved keeps the place. */
    @Test
    fun undoingAMoveKeepsTheSongGoing() {
        val vm = dropHeardWhileTheEmptyBrickIsShown()
        vm.moveScene(1, 3)
        vm.undo()
        assertEquals(1, vm.sessionUi.value.songIndex)
    }
}
