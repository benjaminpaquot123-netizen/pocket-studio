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
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-89: what the lot must not break around the kept sounds and « Ma mélodie ». */
@RunWith(RobolectricTestRunner::class)
class C18t89LimitsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var played = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        while (vm.favorites.value.plaits.isNotEmpty()) vm.deletePlaitsFavorite(0)
        idle(300)
    }

    @After
    fun tearDown() {
        idle(3_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Lots P-41 and REP-PAQUET-56, S-21-5: « gardé » is said once the sound is written, on another thread: waited for, never skipped. */
    private fun waitUntil(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!done()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(20)
            Thread.sleep(5)
        }
    }

    private fun strip() = vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(0)]

    /** A compressor and a send on the first track's strip, or nothing at all. */
    private fun effects(on: Boolean) = vm.session.edit { p ->
        val at = InstrumentTrack.mixerChannel(0)
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            if (i != at) c
            else if (on) c.copy(inserts = listOf(Insert(EffectType.COMPRESSOR.ordinal, EffectType.COMPRESSOR.defaults)) + c.inserts.drop(1), sends = listOf(0.3f, 0f))
            else Channel(volume = c.volume, pan = c.pan)
        })).sanitized()
    }

    private fun synthKept(name: String) = vm.applySynthFavorite(vm.favorites.value.synth.indexOfFirst { it.name == name }, confirmed = true)
    private fun plaitsKept(name: String) = vm.applyPlaitsFavorite(vm.favorites.value.plaits.indexOfFirst { it.name == name }, confirmed = true)

    private fun sound() = vm.project.value.track(0).synth

    /** A sound kept before the « kept without effects » mark: whether it had some is not known, those set by hand stay. */
    @Test
    fun anOldKeptSoundLeavesTheEffectsSetByHand() {
        effects(false)
        vm.saveSynthFavorite("Vieux")
        vm.editFavorites { f -> f.copy(synth = f.synth.map { NamedSound(it.name, it.category, it.sound) }) }
        effects(true)
        val mine = strip().keptFx()
        assertNotNull(mine)
        synthKept("Vieux")
        assertEquals(mine, strip().keptFx())
    }

    /** The volume and the place stay the track's, and one « Annuler » gives back the sound and its effects. */
    @Test
    fun aSoundKeptDryLeavesTheVolumeAndComesOffInOneStep() {
        effects(false)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.77f)
        vm.saveSynthFavorite("Sec")
        vm.setSynthParam(SynthPatch.RESONANCE, 0.21f)
        effects(true)
        vm.session.edit { p ->
            val at = InstrumentTrack.mixerChannel(0)
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == at) c.copy(volume = 0.42f, pan = -0.3f) else c }))
        }
        val before = sound() to strip()
        synthKept("Sec")
        assertNull(strip().keptFx())
        assertEquals(0.42f, strip().volume, 1e-4f)
        assertEquals(-0.3f, strip().pan, 1e-4f)
        vm.undo()
        assertEquals(before, sound() to strip())
    }

    /** « Remplacer » on a Plaits sound and on a 303 one: « Annuler » gives the first back. */
    @Test
    fun aPlaitsOrA303SoundReplacedCanBeBroughtBack() {
        vm.selectSynthEngine(1)
        vm.applyPlaits(SoundLibrary.PLAITS[0].sound)
        vm.savePlaitsFavorite("Mien")
        val plaits = vm.favorites.value.plaits.single().sound
        vm.applyPlaits(SoundLibrary.PLAITS[3].sound)
        vm.savePlaitsFavorite("Mien")
        vm.resolveKeptNameClash("Mien")
        assertNotEquals(plaits, vm.favorites.value.plaits.single().sound)
        waitUntil("« Annuler » is offered with « gardé »") { vm.favoritesBackWith(vm.notice.value) }
        vm.undoFavoriteDelete()
        assertEquals(plaits, vm.favorites.value.plaits.single().sound)

        while (vm.favorites.value.acid.isNotEmpty()) vm.deleteAcidFavorite(0)
        vm.applyAcidSound(SoundLibrary.ACID[0].sound)
        vm.saveAcidFavorite("Mien")
        val acid = vm.favorites.value.acid.single().sound
        vm.applyAcidSound(SoundLibrary.ACID[3].sound)
        vm.saveAcidFavorite("Mien")
        vm.resolveKeptNameClash("Mien")
        assertNotEquals(acid, vm.favorites.value.acid.single().sound)
        vm.undoFavoriteDelete()
        assertEquals(acid, vm.favorites.value.acid.single().sound)
    }

    /** A sound deleted, then another thing said: its « Annuler » is not offered with words that are not its own. */
    @Test
    fun undoIsNotOfferedWithAnotherNotice() {
        vm.saveSynthFavorite("A")
        vm.deleteSynthFavorite(0)
        assertTrue(vm.favoritesBackWith(vm.notice.value))
        vm.setSynthParam(SynthPatch.RESONANCE, 0.33f)
        vm.saveSynthFavorite("B")
        assertFalse(vm.favoritesBackWith(vm.notice.value))
    }

    /** A sound kept before the mark, kept again from a track without effects: it now says so, and takes them off. */
    @Test
    fun anOldSoundKeptAgainDryTakesTheEffectsOff() {
        effects(false)
        vm.saveSynthFavorite("Vieux")
        vm.editFavorites { f -> f.copy(synth = f.synth.map { NamedSound(it.name, it.category, it.sound) }) }
        vm.saveSynthFavorite("Encore")
        assertEquals(listOf("Vieux"), vm.favorites.value.synth.map { it.name })
        effects(true)
        synthKept("Vieux")
        assertNull(strip().keptFx())
    }

    /** « A » replaced, then a 303 sound kept as « A » too: the same words, but this « Annuler » is not theirs. */
    @Test
    fun undoIsNotOfferedWithTheSameWordsSaidOfAnotherSound() {
        while (vm.favorites.value.acid.isNotEmpty()) vm.deleteAcidFavorite(0)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.22f)
        vm.saveSynthFavorite("A")
        vm.setSynthParam(SynthPatch.RESONANCE, 0.77f)
        vm.saveSynthFavorite("A")
        vm.resolveKeptNameClash("A")
        waitUntil("« Annuler » is offered with « gardé »") { vm.favoritesBackWith(vm.notice.value) }
        val said = vm.notice.value
        vm.saveAcidFavorite("A")
        assertEquals("A", vm.favorites.value.acid.single().name)
        assertFalse(vm.favoritesBackWith(vm.notice.value))
        // Once the 303 sound is written, its own word is said: the same words, and still not its « Annuler ».
        waitUntil("the 303 sound is written") { vm.favoritesFile.load().favorites.acid.any { it.name == "A" } }
        idle(200)
        assertEquals("the same words", said, vm.notice.value)
        assertTrue("« Annuler » still exists, of the sound replaced", vm.canUndoFavoriteDelete)
        assertFalse(vm.favoritesBackWith(vm.notice.value))
    }

    /** One knob turned on two sounds: two tunings, the first still asks once « Annuler » gave it back. */
    @Test
    fun a303TuningGivenBackByUndoStillAsks() {
        vm.saveAcidFavorite("Mon acide")
        val i = vm.favorites.value.acid.indexOfFirst { it.name == "Mon acide" }
        vm.setAcidSound(1, 0.13f)
        val mine = vm.project.value.acid.sound
        vm.applyAcidSound(SoundLibrary.ACID[3].sound)
        vm.setAcidSound(1, 0.71f)
        repeat(2) { vm.undo() }
        assertEquals(mine, vm.project.value.acid.sound)
        vm.applyAcidFavorite(i)
        assertNotNull(vm.keptAsk.value)
    }

    /** « Remplacer » in the 303's question: the kept sound goes on. */
    @Test
    fun the303sQuestionAnsweredPutsTheKeptSoundOn() {
        vm.saveAcidFavorite("Mon acide")
        val i = vm.favorites.value.acid.indexOfFirst { it.name == "Mon acide" }
        vm.setAcidSound(1, if (vm.project.value.acid.sound.values()[1] > 0.5f) 0.11f else 0.87f)
        vm.applyAcidFavorite(i)
        assertNotNull(vm.keptAsk.value)
        vm.confirmKeptAsk()
        assertNull(vm.keptAsk.value)
        assertEquals(vm.favorites.value.acid[i].sound, vm.project.value.acid.sound)
    }

    /** A General MIDI piano over the Plaits engine: the Plaits sound under it, not heard, is not kept in its place. */
    @Test
    fun keepingAPianoOverPlaitsKeepsNothing() {
        vm.selectSynthEngine(1)
        vm.session.edit { it.copy(instrument = com.pocketstudio.model.InstrumentChoice(0, 0, "Piano")) }
        vm.dismissNotice()
        vm.savePlaitsFavorite("Mon piano")
        assertTrue(vm.favorites.value.plaits.isEmpty())
        assertNotNull(vm.notice.value)
    }

    private fun takeFrom(pick: (() -> Unit)?): Boolean {
        vm.session.edit { it.copy(synthTrackName = "Mélodie") }
        val lead = vm.session.edit { p -> SimpleMelody.add(p, null, null)!! }.let { SimpleMelody.trackOf(vm.project.value)!! }
        vm.session.edit { p -> p.copy(synth = SoundLibrary.SYNTH[5].sound) }
        val was = vm.project.value.track(lead).synth
        assertNotEquals(was, sound())
        vm.selectTrack(0)
        pick?.invoke()
        vm.simpleMelodyTrack()
        val now = vm.project.value.track(lead)
        return now.synth == vm.project.value.track(0).synth && now.engine == vm.project.value.track(0).engine
    }

    /** The first track as the song opened it, its sound chosen by nobody: « Ma mélodie » keeps its own. */
    @Test
    fun aFirstTracksSoundNobodyChoseIsNotGiven() = assertFalse(takeFrom(null))

    @Test
    fun aFirstTracksSoundTunedByHandIsGiven() = assertTrue(takeFrom { vm.setSynthParam(SynthPatch.RESONANCE, 0.66f) })

    /** Chosen, then undone: it is no longer the one chosen. */
    @Test
    fun aFirstTracksSoundChosenThenUndoneIsNotGiven() =
        assertFalse(takeFrom { vm.applySynthPreset(SoundLibrary.SYNTH[9].sound, name = SoundLibrary.SYNTH[9].name); vm.undo() })
}
