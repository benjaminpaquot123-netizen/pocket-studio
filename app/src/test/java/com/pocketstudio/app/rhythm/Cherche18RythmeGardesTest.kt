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

/** CHERCHE-18, zone « rythme »: the sounds the user keeps (« Garder ce son », « Favoris »). Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeGardesTest {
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
    }

    /** The same on a track playing the 808. */
    @Test
    fun keepingAn808NeverKeepsAnotherSound() {
        vm.use808(0)
        vm.dismissNotice()
        vm.saveSynthFavorite("Ma 808")
        assertEquals("said: ${vm.notice.value}", emptyList<String>(), names())
    }

    /** Storage full: a sound that could not be written is never said kept. */
    @Test
    fun aSoundThatCouldNotBeWrittenIsNotSaidKept() {
        assertTrue(blocked.mkdirs())
        vm.saveSynthFavorite("A")
        idle(1_000)
        val said = vm.notice.value
        val later = RhythmViewModel(app)
        idle(300)
        assertTrue("said « $said », and the next launch has ${later.favorites.value.synth.map { it.name }}",
            later.favorites.value.synth.any { it.name == "A" } || said?.startsWith("Son gardé") != true)
    }

    @Test
    fun control_aKeptSoundIsThereAtTheNextLaunch() {
        vm.saveSynthFavorite("A")
        idle(1_000)
        val later = RhythmViewModel(app)
        idle(300)
        assertEquals(listOf("A"), later.favorites.value.synth.map { it.name })
    }

    /** Stopped, how many notes [touch] plays. */
    private fun heard(touch: () -> Unit): Int {
        NativeEngine.sink = sink
        vm.selectSynthEngine(InstrumentTrack.ENGINE_PLAITS)
        vm.savePlaitsFavorite("P")
        idle(500)
        sink.played = 0
        touch()
        idle(500)
        return sink.played
    }

    /** A kept Plaits sound touched while stopped is heard, as the library's and as a kept synth sound. */
    @Test
    fun aKeptPlaitsSoundIsHeardWhenTouched() = assertTrue(heard { vm.applyPlaitsFavorite(0) } > 0)

    @Test
    fun control_aPlaitsSoundOfTheLibraryIsHeardWhenTouched() =
        assertTrue(heard { vm.applyPlaits(SoundLibrary.PLAITS[0].sound, SoundLibrary.PLAITS[0].name) } > 0)

    /** A track the app named after its sound, put on the 808: it no longer has the old sound's name. */
    @Test
    fun aTrackPutOnThe808LosesTheOldSoundsName() {
        val sound = SoundLibrary.SYNTH[0]
        vm.applySynthPreset(sound.sound, name = sound.name)
        assertEquals("the app named it", sound.name, vm.project.value.track(0).name)
        vm.use808(0)
        assertTrue("still « ${vm.project.value.track(0).name} »", vm.project.value.track(0).name != sound.name)
    }

    @Test
    fun control_aTrackPutOnAPianoTakesItsName() {
        val sound = SoundLibrary.SYNTH[0]
        vm.applySynthPreset(sound.sound, name = sound.name)
        vm.useMultiInstrument("un-piano", "Piano", "Nappe", id = 0)
        assertEquals("Piano", vm.project.value.track(0).name)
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

    private fun link(count: Int) {
        val targets = (0 until 6).flatMap { ch -> (0 until 6).map { AutoTarget(AutoTarget.INSERT_PARAM, ch, it / 3, it % 3) } }
        for (k in 0 until count) {
            vm.learn(targets[k])
            vm.midiControl(0, 70 + k, 64)
        }
    }

    /** One controller knob too many: the link is made, or it is said that it is not. */
    @Test
    fun theThirtyThirdKnobIsLinkedOrSaidRefused() {
        link(MidiMapping.MAX + 1)
        assertTrue("neither linked nor said", vm.project.value.midiMap.any { it.controller == 70 + MidiMapping.MAX } || vm.notice.value != null)
    }

    @Test
    fun control_theThirtySecondKnobIsLinked() {
        link(MidiMapping.MAX)
        assertTrue(vm.project.value.midiMap.any { it.controller == 70 + MidiMapping.MAX - 1 })
    }

    private companion object {
        const val SYNTH_NOTE_ON = 16
    }
}
