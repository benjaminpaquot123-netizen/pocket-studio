package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-89 (C18-rythme-128, 129, 135): the sounds the user keeps (« Garder ce son », « Favoris »). */
@RunWith(RobolectricTestRunner::class)
class C18t89KeptSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val blocked = File(app.filesDir, "favorites.json.tmp")
    private lateinit var vm: RhythmViewModel

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var played = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L && type == SYNTH_NOTE_ON) played++ }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @Before
    fun open() {
        blocked.deleteRecursively()
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        while (vm.favorites.value.plaits.isNotEmpty()) vm.deletePlaitsFavorite(0)
        vm.dismissNotice()
        idle(300)
    }

    @After
    fun tearDown() {
        vm.flush()
        idle(300)  // a save still on its way would write in the folder being deleted
        NativeEngine.sink = null
        blocked.deleteRecursively()
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    private fun names() = vm.favorites.value.synth.map { it.name }

    private fun keep(name: String, resonance: Float) {
        vm.setSynthParam(SynthPatch.RESONANCE, resonance)
        vm.saveSynthFavorite(name)
    }

    private fun tuned(param: Int) {
        vm.setSynthParam(param, 0.1f)
        vm.saveSynthFavorite("Doux")
        vm.setSynthParam(param, 0.9f)
    }

    /** A sound kept, its « Coupure » turned from dark to bright, kept again under another name: two sounds. */
    @Test
    fun aSoundTurnedBrightIsKeptBesideTheDarkOne() {
        tuned(SynthPatch.CUTOFF)
        vm.saveSynthFavorite("Brillant")
        assertEquals("said: ${vm.notice.value}", listOf("Doux", "Brillant"), names())
    }

    /** The same tuning, then the kept sound touched: asked first, as for any other knob. */
    @Test
    fun aKeptSoundOverANewCutOffAsksFirst() {
        tuned(SynthPatch.CUTOFF)
        val mine = vm.project.value.track(0).synth
        vm.applySynthFavorite(0)
        assertEquals("the sound tuned by hand is still there", mine, vm.project.value.track(0).synth)
        assertNotNull(vm.keptAsk.value)
    }

    @Test
    fun control_aSoundWithAnotherResonanceIsKeptBesideTheFirst() {
        tuned(SynthPatch.RESONANCE)
        vm.saveSynthFavorite("Brillant")
        assertEquals(listOf("Doux", "Brillant"), names())
    }

    @Test
    fun control_aKeptSoundOverAnotherResonanceAsksFirst() {
        tuned(SynthPatch.RESONANCE)
        vm.applySynthFavorite(0)
        assertNotNull(vm.keptAsk.value)
    }

    /** « Garder ce son » on a track playing a real piano: said that it cannot, never another sound kept in its place. */
    @Test
    fun keepingAPianoNeverKeepsAnotherSound() {
        vm.useMultiInstrument("un-piano", "Piano", "Nappe", id = 0)
        vm.dismissNotice()
        vm.saveSynthFavorite("Mon piano")
        assertEquals("said: ${vm.notice.value}", emptyList<String>(), names())
        assertNotNull("said that it cannot be kept", vm.notice.value)
    }

    /** The same on a track playing the 808. */
    @Test
    fun keepingAn808NeverKeepsAnotherSound() {
        vm.use808(0)
        vm.dismissNotice()
        vm.saveSynthFavorite("Ma 808")
        assertEquals("said: ${vm.notice.value}", emptyList<String>(), names())
        assertNotNull("said that it cannot be kept", vm.notice.value)
    }

    /** A kept sound deleted, another renamed: « Annuler » on « Son renommé » undoes the renaming, or is not there. */
    @Test
    fun undoOnARenamingUndoesTheRenaming() {
        keep("A", 0.1f); keep("B", 0.9f)
        vm.deleteSynthFavorite(0)
        vm.renameSynthFavorite(0, "C")
        assertEquals("Son renommé : « C ».", vm.notice.value)
        if (vm.canUndoFavoriteDelete) {
            vm.undoFavoriteDelete()
            assertTrue("the renaming is still there: ${names()}", "C" !in names())
        }
    }

    @Test
    fun control_aRenamingAloneHasNoUndo() {
        keep("A", 0.1f); keep("B", 0.9f)
        vm.renameSynthFavorite(1, "C")
        assertEquals("Son renommé : « C ».", vm.notice.value)
        assertTrue(!vm.canUndoFavoriteDelete)
    }

    private companion object {
        const val SYNTH_NOTE_ON = 16
    }
}
