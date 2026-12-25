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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82KeptSoundsTest {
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

    private val piano = InstrumentChoice(0, 0, "Piano à queue", "generaluser")
    private fun name() = vm.project.value.track(0).name

    /** A name typed by hand is never replaced, whatever sound comes. */
    @Test
    fun control_aNameTypedStays() {
        vm.renameTrack(0, "Zorglub à moi")
        vm.use808(0)
        vm.selectInstrument(piano)
        vm.applySynthPreset(SoundLibrary.SYNTH[0].sound, name = SoundLibrary.SYNTH[0].name)
        vm.applyPlaits(SoundLibrary.PLAITS[0].sound, SoundLibrary.PLAITS[0].name)
        assertEquals("Zorglub à moi", name())
    }

    /** The instrument left, the track still has the name the app gave it: the next sound's replaces it. */
    @Test
    fun aTrackNamedByAPianoSinceLeftTakesTheNextSoundsName() {
        vm.selectInstrument(piano)
        assertEquals("Piano à queue", name())
        vm.selectInstrument(null)
        assertEquals("nothing chosen: the name stays", "Piano à queue", name())
        vm.applySynthPreset(SoundLibrary.SYNTH[0].sound, name = SoundLibrary.SYNTH[0].name)
        assertEquals(SoundLibrary.SYNTH[0].name, name())
    }

    /** The kept sound deleted, the app opened again: the track it named still follows its next sound. */
    @Test
    fun aDeletedKeptSoundsNameIsStillTheAppsAfterReopening() {
        vm.savePlaitsFavorite("Zorglub")
        vm.applyPlaitsFavorite(0, confirmed = true)
        assertEquals("Zorglub", name())
        vm.deletePlaitsFavorite(0)
        vm.flush()
        idle(500)
        val again = RhythmViewModel(app)
        repeat(40) { if (again.project.value.track(0).name != "Zorglub") idle(100) }
        assertEquals("the project came back", "Zorglub", again.project.value.track(0).name)
        again.use808(0)
        assertEquals(TrackKind.Bass808.trackName, again.project.value.track(0).name)
    }

    private companion object {
        const val SYNTH_NOTE_ON = 16
    }
}
