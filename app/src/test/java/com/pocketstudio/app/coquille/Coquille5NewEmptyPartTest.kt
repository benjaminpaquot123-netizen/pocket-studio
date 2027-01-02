package com.pocketstudio.app.coquille

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot COQUILLE-5, DIALOG-35: « Quand j'ajoute une nouvelle partie vide, elle a un nom lisible, elle est vraiment vide,
 * la boucle ne s'allume pas et l'éditeur passe dessus. »
 */
@RunWith(RobolectricTestRunner::class)
class Coquille5NewEmptyPartTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** A song of two parts (Couplet on A, Refrain on B), both with a hit; an empty slot C keeps an old name. */
    private fun song(engine: Boolean): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        if (engine) NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.toggleHit(0, 0)
        vm.session.edit { it.copySceneTo(1) }
        val p = vm.project.value
        val bars = (p.sceneSteps(0) / p.stepsPerBar).coerceAtLeast(1)
        vm.session.edit {
            it.copy(song = listOf(SongPart(0, bars = bars), SongPart(1, bars = bars))).switchScene(2).switchScene(0)
                .renameScene(0, "Couplet").renameScene(1, "Refrain").renameScene(2, "Refrain")
        }
        return vm
    }

    private fun assertNewEmptyPart(vm: RhythmViewModel, before: Int, where: String) {
        val p = vm.project.value
        val made = p.song.map { it.scene }.last()
        assertEquals("$where: a new part in the song", before + 1, p.song.size)
        assertEquals("$where: the editor shows the new part", made, p.scene)
        val scene = p.allScenes[made]
        assertTrue("$where: the new part is really empty", scene.isEmpty)
        val label = scene.label
        assertTrue("$where: the new part has a name (« $label »)", label.isNotBlank())
        val others = p.allScenes.indices.filter { it != made }.map { p.allScenes[it].label }
        assertFalse("$where: « $label » is another part's name too ($others)", label in others)
        assertTrue("$where: « $label » reads as a section name", label.substringBeforeLast(' ') in Scene.SECTIONS || label in Scene.SECTIONS)
        assertFalse("$where: « ⟳ Partie » went on by itself", vm.loopPart.value)
    }

    @Test
    fun anEmptyPartAddedStoppedIsNamedEmptyAndShown() {
        val vm = song(engine = false)
        val before = vm.project.value.song.size
        vm.newSongPart(copy = false)
        assertNewEmptyPart(vm, before, "stopped")
    }

    @Test
    fun anEmptyPartAddedWhileTheSongPlaysIsShownAtOnceWithoutTheLoop() {
        val vm = song(engine = true)
        vm.toggleWholeSong()
        assertTrue(vm.transport.value.playing)
        assertTrue("the song plays", vm.sessionUi.value.songIndex >= 0)
        val before = vm.project.value.song.size
        vm.newSongPart(copy = false)
        assertNewEmptyPart(vm, before, "playing")
        assertTrue("the song plays on", vm.transport.value.playing && vm.sessionUi.value.songIndex >= 0)
        // Review: « Suivre » (no switch in Simple mode) comes back once ▶ stops.
        vm.togglePlay()
        assertFalse(vm.transport.value.playing)
        assertTrue("« Suivre » is on again after ■", vm.followSong.value)
    }
}
